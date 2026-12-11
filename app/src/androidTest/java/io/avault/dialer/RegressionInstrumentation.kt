package io.avault.dialer

import android.app.Instrumentation
import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.os.Build
import android.os.Bundle
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.data.call.CallLogEntry
import io.avault.dialer.data.call.CallLogRepository
import io.avault.dialer.system.export.AudioExportFormat
import io.avault.dialer.system.export.AudioExporter
import io.avault.dialer.system.security.AppLockManager
import io.avault.dialer.system.security.VaultEncryptionManager as Vault
import io.avault.dialer.system.storage.HierarchicalStorageManager
import java.io.File
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject

/** Destructive fixtures are restricted to an explicitly opted-in, disposable emulator. */
class RegressionInstrumentation : Instrumentation() {
    private var optedIn = false
    private var showcase = false
    override fun onCreate(arguments: Bundle?) {
        optedIn = arguments?.getString("fixture") == "AVault-isolated-QA"
        showcase = arguments?.getString("showcase") == "true"
        super.onCreate(arguments)
        start()
    }

    override fun onStart() {
        val results = JSONArray()
        val report = Bundle()
        try {
            check(optedIn && Build.HARDWARE in listOf("ranchu", "goldfish")) { "Disposable emulator required" }
            val ctx = targetContext
            val prefs = AppPreferences(ctx)
            val root = File(ctx.filesDir, "regression-fixtures").apply { mkdirs() }
            fun pass(name: String, assertion: Boolean) {
                check(assertion) { name }
                results.put(name)
            }
            pass("Private recording directory", HierarchicalStorageManager.getBaseRecordingsDirectory(ctx).canonicalPath.startsWith(ctx.filesDir.canonicalPath + "/"))
            val source = File(root, "plain.bin").apply { writeBytes(ByteArray(70001) { (it % 251).toByte() }) }
            val vault = File(root, "plain.bin.vault")
            val decoded = File(root, "decoded.bin")
            pass("AES-GCM round trip", Vault.encryptFile(source, vault) && Vault.decryptFile(vault, decoded) && source.readBytes().contentEquals(decoded.readBytes()))
            val blocked = File(root, "directory.vault").apply { mkdirs() }
            pass("Failed rename preserves source and reports failure", !Vault.encryptFile(source, blocked) && source.length() == 70001L && blocked.isDirectory)
            val corrupt = File(root, "corrupt.vault").apply { writeBytes(vault.readBytes().also { it[it.lastIndex] = (it.last().toInt() xor 1).toByte() }) }
            decoded.writeText("previous output")
            pass("Tampered GCM rejected without replacing destination", !Vault.decryptFile(corrupt, decoded) && decoded.readText() == "previous output")
            val longName = File(root, "語".repeat(76) + ".ogg.vault")
            pass("Long UTF-8 filenames allow encrypted staging", Vault.encryptFile(source, longName) &&
                Vault.decryptFile(longName, decoded) && decoded.readBytes().contentEquals(source.readBytes()))
            pass("No partial decryption files", root.listFiles()!!.none { it.extension == "tmp" })
            pass("Startup cleanup preserves active playback and a lock invalidates in-flight decryption",
                checkPlaybackPurge(ctx, vault))

            // PIN checking must fail closed when no app PIN exists.
            prefs.setAppLockPinHash("")
            prefs.setAppLockPinSalt("")
            pass("Absent PIN cannot authenticate", !AppLockManager.verifyPin(ctx, "1234"))
            AppLockManager.setPin(ctx, "2468")
            pass("PIN accepts correct digits and rejects wrong digits", AppLockManager.verifyPin(ctx, "2468") && !AppLockManager.verifyPin(ctx, "1357"))
            prefs.setAppLockPinSalt("invalid")
            pass("Damaged PIN salt fails closed", !AppLockManager.verifyPin(ctx, "2468"))
            AppLockManager.setPin(ctx, "")

            val repository = CallLogRepository.getInstance(ctx)
            check(repository.getAll().isEmpty()) { "Use a fresh emulator app installation" }
            val entry = CallLogEntry(id = "regression-index", contactName = "AVault QA", phoneNumberOrSource = "5550102", appType = "Cellular", timestamp = 1, durationSeconds = 1, filePath = source.absolutePath, fileSize = source.length(), isBookmarked = true)
            repository.add(entry)
            val index = File(ctx.filesDir, "call_logs.json")
            pass("Index encrypted at rest", Vault.isEncrypted(index))
            source.delete()
            pass("Temporarily missing audio retains its index entry", CallLogRepository.getInstance(ctx).also { it.refreshSync() }.getAll().size == 1)
            source.writeText("recoverable plaintext")
            prefs.setEncryptionEnabled(true)
            pass("Legacy encryption updates index and preserves bookmark", Vault.encryptExistingRecordings(ctx) == 1 && repository.getAll().single().let { it.isBookmarked && it.filePath != source.absolutePath && Vault.isEncrypted(it.getEffectiveFile()) } && !source.exists())
            val old = File(root, "expired.ogg").apply { writeText("expired fixture") }
            repository.add(entry.copy(id = "regression-expired", filePath = old.absolutePath, isBookmarked = false))
            pass("Retention excludes bookmarked recordings", repository.purgeExpiredRecordings(7) == 1 && !old.exists() && repository.getAll().single().isBookmarked)
            val savedIndex = index.readBytes()
            val damaged = "damaged index".toByteArray()
            index.writeBytes(damaged)
            val unreadable = CallLogRepository.getInstance(ctx).also { it.refreshSync() }
            pass("Unreadable index cannot be overwritten", runCatching { unreadable.add(entry) }.isFailure && index.readBytes().contentEquals(damaged))
            index.writeBytes(savedIndex)
            repository.refreshSync()
            repository.delete("regression-index")
            checkVaultDurability(ctx, repository, root, index, entry, ::pass)
            pass("Concurrent migration and repository writes finish without deadlock or lost records/bookmarks", checkConcurrentMigration(ctx, repository, root))

            runBlocking {
                for (fixture in listOf("mono.ogg", "stereo.ogg", "aac.m4a", "adts.aac")) {
                    val original = File(root, fixture).apply { writeBytes(File("/data/local/tmp/avault-$fixture").readBytes()) }
                    val encrypted = File(root, "$fixture.vault")
                    check(Vault.encryptFile(original, encrypted))
                    for (format in AudioExportFormat.entries) {
                        val export = AudioExporter.prepare(ctx, encrypted, format)
                        pass("$fixture $format uses a clean filename", export.file.name == "${File(fixture).nameWithoutExtension}.${export.file.extension}")
                        val extractor = MediaExtractor()
                        try {
                            extractor.setDataSource(export.file.absolutePath)
                            val audio = (0 until extractor.trackCount).map { extractor.getTrackFormat(it) }.first { it.getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true }
                            pass("$fixture to $format has real audio track", audio.getLong(MediaFormat.KEY_DURATION) > 500_000L)
                            if (format == AudioExportFormat.ORIGINAL) pass("$fixture original is byte-identical", export.file.readBytes().contentEquals(original.readBytes()))
                            if (fixture == "adts.aac" && format == AudioExportFormat.ORIGINAL) pass("Raw AAC retains ADTS container", export.file.extension == "aac" && export.mimeType == "audio/aac")
                            if (format == AudioExportFormat.MP3) pass("$fixture MP3 is MPEG audio", audio.getString(MediaFormat.KEY_MIME) == "audio/mpeg")
                            if (format == AudioExportFormat.WAV) pass("$fixture WAV has RIFF header", export.file.inputStream().use { String(it.readNBytes(4)) } == "RIFF")
                            File(ctx.filesDir, "qa-exports").apply { mkdirs() }.let { export.file.copyTo(File(it, "$fixture-${format.name}.${export.file.extension}"), overwrite = true) }
                        } finally { extractor.release(); export.file.parentFile?.deleteRecursively() }
                    }
                    pass("$fixture vault unchanged after all exports", Vault.decryptFile(encrypted, decoded) && decoded.readBytes().contentEquals(original.readBytes()))
                    encrypted.delete()
                    original.delete()
                }
                pass("Damaged vault export fails closed", runCatching { AudioExporter.prepare(ctx, corrupt, AudioExportFormat.MP3) }.isFailure)
                val work = File(ctx.cacheDir, "export_work")
                pass("Failed exports leave no plaintext", work.walkTopDown().none { it.isFile })
                val interrupted = File(work, "previous-process/session/source.audio")
                interrupted.parentFile!!.mkdirs()
                interrupted.writeText("discard immediately")
                val recent = File(ctx.cacheDir, "shared_audio/finished/track.ogg")
                recent.parentFile!!.mkdirs()
                recent.writeText("valid recipient grant")
                AudioExporter.cleanupExpiredExports(ctx)
                pass("Crash cleanup removes private work while preserving recent shares", !interrupted.exists() && recent.isFile)
                recent.parentFile!!.deleteRecursively()
            }
            root.deleteRecursively()
            if (showcase) {
                val sample = File(HierarchicalStorageManager.getBaseRecordingsDirectory(ctx), "sample.ogg")
                File("/data/local/tmp/avault-mono.ogg").copyTo(sample, overwrite = true)
                val encrypted = File(sample.path + ".vault")
                check(Vault.encryptFile(sample, encrypted))
                sample.delete()
                repository.add(CallLogEntry(id = "visual-qa-only", contactName = "Alex Morgan", phoneNumberOrSource = "5550102", appType = "Cellular", timestamp = System.currentTimeMillis(), durationSeconds = 1, filePath = encrypted.path, fileSize = encrypted.length()))
            }
            report.putString("result", "PASS (${results.length()} assertions)")
            File(ctx.filesDir, "regression-results.json").writeText(JSONObject().put("passed", results).toString(2))
            finish(-1, report)
        } catch (error: Throwable) {
            report.putString("result", "FAIL after ${results.length()} checks: ${error.stackTraceToString()}")
            finish(0, report)
        }
    }

    private fun checkPlaybackPurge(ctx: Context, vault: File): Boolean {
        val cache = File(ctx.cacheDir, "secure_playback").apply { mkdirs() }
        val stale = File(cache, "playback_previous.ogg").apply { writeText("expired") }
        val prefs = AppPreferences.getInstance(ctx)
        val wasEnabled = prefs.isAppLockEnabled()
        val wasUnlocked = AppLockManager.isUnlocked.value
        try {
            prefs.setAppLockEnabled(true)
            AppLockManager.unlock()
            val active = checkNotNull(Vault.decryptToTempPlaybackFile(ctx, vault))
            Vault.cleanupStaleTempFiles(ctx)
            check(!stale.exists() && active.isFile)
            var result: Result<File?>? = null
            val pending = thread(start = false, isDaemon = true, name = "AVault-QA-playback") {
                result = runCatching { Vault.decryptToTempPlaybackFile(ctx, vault) }
            }
            // Hold the key monitor to force a lock between playback admission and
            // creation of its temporary output. A quick unlock must not revive it.
            synchronized(Vault) {
                pending.start()
                val deadline = android.os.SystemClock.elapsedRealtime() + 2_000L
                while (pending.state != Thread.State.BLOCKED && android.os.SystemClock.elapsedRealtime() < deadline) {
                    Thread.sleep(5)
                }
                check(pending.state == Thread.State.BLOCKED)
                AppLockManager.lock()
                Vault.clearTempPlayback(ctx)
                check(!active.exists() && Vault.decryptToTempPlaybackFile(ctx, vault) == null)
                AppLockManager.unlock()
            }
            pending.join(5_000)
            return !pending.isAlive && checkNotNull(result).getOrThrow() == null && cache.listFiles()!!.isEmpty()
        } finally {
            Vault.clearTempPlayback(ctx)
            prefs.setAppLockEnabled(wasEnabled)
            if (wasUnlocked) AppLockManager.unlock() else AppLockManager.lock()
        }
    }

    private fun checkVaultDurability(
        ctx: Context,
        repository: CallLogRepository,
        root: File,
        index: File,
        template: CallLogEntry,
        pass: (String, Boolean) -> Unit,
    ) {
        check(repository.getAll().isEmpty())
        val original = File(root, "shared.ogg").apply { writeText("one source") }
        val owner = template.copy(id = "owner", filePath = original.path, fileSize = original.length())
        val alias = owner.copy(id = "alias", isBookmarked = false)
        repository.add(owner)
        repository.add(alias)
        pass("Shared plaintext is migrated once", Vault.encryptExistingRecordings(ctx) == 1 && !original.exists())
        repository.refreshSync()
        val migrated = repository.getAll()
        val encrypted = migrated.first().getEffectiveFile()
        pass("All owners survive migration", migrated.size == 2 && migrated.all { it.getEffectiveFile() == encrypted } &&
            Vault.isEncrypted(encrypted) && migrated.single { it.id == owner.id }.isBookmarked)
        val reviewed = migrated.single { it.id == alias.id }
        check(repository.toggleBookmark(alias.id))
        pass("A new bookmark invalidates a stale delete confirmation", !repository.deleteIfUnchanged(reviewed) && encrypted.exists())
        pass("Deleting an alias preserves bookmarked audio", repository.delete(alias.id) && encrypted.isFile &&
            repository.getAll().single().id == owner.id)

        // Refuse the first AtomicFile write with a nonempty directory at its staging path.
        val saved = index.readBytes()
        val obstacle = File(index.path + ".new")
        check(obstacle.mkdir())
        File(obstacle, "occupied").writeText("fixture")
        try {
            pass("Failed delete journal preserves audio and metadata",
                !runCatching { repository.delete(owner.id) }.getOrDefault(false) &&
                    encrypted.isFile && saved.contentEquals(index.readBytes()) && repository.getAll().single().isBookmarked)
            pass("Failed bookmark write does not publish uncommitted state",
                runCatching { repository.toggleBookmark(owner.id) }.isFailure &&
                    saved.contentEquals(index.readBytes()) && repository.entriesFlow.value.single().isBookmarked)
        } finally {
            obstacle.deleteRecursively()
        }
        val completed = File(HierarchicalStorageManager.getBaseRecordingsDirectory(ctx), "interrupted.ogg.vault")
        check(Vault.encryptFile(File(root, "plain.bin").apply { writeText("finalized audio") }, completed))
        val finalized = template.copy(id = "completed", filePath = completed.path, fileSize = completed.length())
        check(obstacle.mkdir())
        File(obstacle, "occupied").writeText("fixture")
        try {
            pass("Failed index write keeps the completed recording private and unpublished",
                runCatching { repository.addCompleted(finalized) }.isFailure &&
                    repository.entriesFlow.value.single().id == owner.id && completed.isFile)
            repository.refreshSync()
            pass("A blocked recovery retry keeps the existing Vault readable",
                repository.getAll().single().let { it.id == owner.id && it.isBookmarked && it.getEffectiveFile().isFile } &&
                    saved.contentEquals(index.readBytes()) && completed.isFile)
        } finally {
            obstacle.deleteRecursively()
        }
        val receipt = File(ctx.noBackupFilesDir, "pending-recordings").listFiles()!!.single { it.extension == "pending" }
        val encryptedReceipt = receipt.readBytes()
        pass("Recovery metadata is encrypted", Vault.isEncrypted(receipt))
        check(repository.delete(owner.id))
        pass("Last owner deletion frees space while the recovery receipt remains pending",
            !encrypted.exists() && receipt.isFile && completed.isFile)
        repository.refreshSync()
        pass("Reload restores a completed recording after an interrupted save",
            repository.getAll() == listOf(finalized) && !receipt.exists())
        check(!repository.toggleBookmark(finalized.id))
        receipt.writeBytes(encryptedReceipt)
        repository.refreshSync()
        pass("Replaying a completed save preserves the latest bookmark without duplicating audio",
            repository.getAll() == listOf(finalized.copy(isBookmarked = false)) && !receipt.exists())
        check(repository.delete(finalized.id))
        receipt.writeBytes(encryptedReceipt)
        repository.refreshSync()
        pass("An old recording receipt cannot revive deleted audio",
            repository.getAll().isEmpty() && !completed.exists() && !receipt.exists())

        fun pending(id: String, file: File) = JSONObject()
            .put("id", id).put("filePath", file.path).put("cleanupPath", file.path)
            .put("timestamp", 1L)
        val offline = File(root, "offline/recording.ogg")
        val remaining = File(root, "remaining.ogg").apply { writeText("still present") }
        val journal = JSONArray()
            .put(pending("gone", File(root, "already-deleted.ogg")))
            .put(pending("duplicate", offline))
            .put(pending("duplicate", remaining))
        index.writeBytes(Vault.encryptString(journal.toString()))
        repository.refreshSync()
        val recovered = repository.getAll()
        pass("Recovery removes only completed deletions and repairs duplicate IDs",
            recovered.map { it.filePath }.toSet() == setOf(offline.path, remaining.path) &&
                recovered.map { it.id }.distinct().size == 2)
        repository.refreshSync()
        pass("Repaired identities persist across reloads", repository.getAll() == recovered)
        check(offline.parentFile!!.mkdirs())
        recovered.forEach { check(repository.delete(it.id)) }
        check(repository.getAll().isEmpty())
    }

    /**
     * Exercise the actual lock-order regression: a writer holds the repository
     * monitor as migration attempts to read it, then writes the encrypted index.
     * Migration must not hold the key manager's monitor while waiting for that
     * repository lock. Before the migrationLock fix these two threads deadlock.
     */
    private fun checkConcurrentMigration(ctx: Context, repository: CallLogRepository, root: File): Boolean {
        val fixtureId = "regression-concurrent-${System.nanoTime()}"
        val entries = (0..3).map { i ->
            val file = File(root, "$fixtureId-$i.ogg").apply {
                writeBytes(ByteArray(128 * 1024) { ((it + i) % 251).toByte() })
            }
            CallLogEntry(
                id = "$fixtureId-$i", contactName = "Concurrent QA $i",
                phoneNumberOrSource = "555019$i", appType = "Cellular",
                timestamp = System.currentTimeMillis(), durationSeconds = 1,
                filePath = file.absolutePath, fileSize = file.length(),
                isBookmarked = i == 0
            )
        }
        repository.add(entries[0])
        repository.add(entries[1])
        val repositoryHeld = CountDownLatch(1)
        val migrationAttempted = CountDownLatch(1)
        val errors = ConcurrentLinkedQueue<Throwable>()
        val migration = thread(start = false, isDaemon = true, name = "AVault-QA-migration") {
            try {
                check(repositoryHeld.await(2, TimeUnit.SECONDS)) { "Writer did not acquire repository lock" }
                migrationAttempted.countDown()
                Vault.encryptExistingRecordings(ctx)
            } catch (error: Throwable) { errors.add(error) }
        }
        val writer = thread(start = false, isDaemon = true, name = "AVault-QA-index-writer") {
            try {
                synchronized(repository) {
                    repositoryHeld.countDown()
                    check(migrationAttempted.await(2, TimeUnit.SECONDS)) { "Migration did not start" }
                    val waitingDeadline = android.os.SystemClock.elapsedRealtime() + 2_000L
                    while (migration.state != Thread.State.BLOCKED && android.os.SystemClock.elapsedRealtime() < waitingDeadline) {
                        Thread.sleep(5)
                    }
                    check(migration.state == Thread.State.BLOCKED) { "Migration did not reach the held repository monitor" }
                    // Reentrant repo writes need the Keystore key monitor. This
                    // succeeds only when migration has not inverted the lock order.
                    repository.add(entries[2])
                    check(repository.toggleBookmark(entries[1].id))
                    check(repository.toggleBookmark(entries[2].id))
                }
                repository.add(entries[3])
                repeat(3) {
                    check(!repository.toggleBookmark(entries[2].id))
                    check(repository.toggleBookmark(entries[2].id))
                }
            } catch (error: Throwable) { errors.add(error) }
        }
        val deadline = android.os.SystemClock.elapsedRealtime() + 10_000L
        writer.start()
        migration.start()
        try {
            for (worker in listOf(writer, migration)) {
                val remaining = deadline - android.os.SystemClock.elapsedRealtime()
                if (remaining > 0) worker.join(remaining)
            }
            check(!writer.isAlive && !migration.isAlive) { "Concurrent migration/index writes exceeded 10 seconds (possible deadlock)" }
            check(errors.isEmpty()) { "Concurrent operation failed: ${errors.firstOrNull()?.stackTraceToString()}" }
            val actual = repository.getAll().filter { it.id.startsWith(fixtureId) }
            check(actual.map { it.id }.toSet() == entries.map { it.id }.toSet()) { "Concurrent write lost or duplicated fixture entries" }
            check(actual.all { it.isBookmarked == (it.id != entries[3].id) }) { "Migration overwrote a concurrent bookmark change" }
            // A newly added record may arrive after migration's initial snapshot.
            // A follow-up migration must secure it without changing any bookmarks.
            Vault.encryptExistingRecordings(ctx)
            val reloaded = CallLogRepository.getInstance(ctx).also { it.refreshSync() }.getAll().filter { it.id.startsWith(fixtureId) }
            check(reloaded.size == entries.size && reloaded.all { Vault.isEncrypted(it.getEffectiveFile()) }) { "Concurrent fixtures did not persist as encrypted records" }
            check(reloaded.all { it.isBookmarked == (it.id != entries[3].id) }) { "Persisted bookmark state changed" }
            return true
        } finally {
            // Never block trying to clean up a failed deadlock reproduction. Its
            // daemon workers remain confined to the opted-in disposable process.
            if (!writer.isAlive && !migration.isAlive) {
                entries.forEach { entry -> repository.delete(entry.id) }
                entries.forEach { entry -> File(entry.filePath).delete() }
            }
        }
    }
}
