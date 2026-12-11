/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later,
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.system.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.data.call.CallLogRepository
import io.avault.dialer.system.storage.HierarchicalStorageManager
import io.avault.dialer.utils.AppLogger
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.SecureRandom
import java.util.Arrays
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class VaultKeystoreUnavailableException(
    message: String,
    cause: Throwable? = null,
) : GeneralSecurityException(message, cause)

/**
 * VaultEncryptionManager provides hardware-backed AES-256-GCM encryption
 * for all recorded conversations and metadata so no unauthorized apps, media players,
 * file managers, or adb extraction can access audio or call logs on disk.
 */
object VaultEncryptionManager {

    private const val KEY_ALIAS = "AVaultMasterEncryptionKey"
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_LENGTH = 128
    private const val IV_SIZE = 12
    private val MAGIC_HEADER = "AVAULT01".toByteArray(Charsets.US_ASCII)
    private val KNOWN_AUDIO_EXTENSIONS = setOf("ogg", "opus", "m4a", "aac", "mp3", "wav", "flac", "3gp", "amr", "awb")

    const val VAULT_EXTENSION = "vault"

    @Volatile
    var keystoreUnavailable: Boolean = false
        private set

    private val secureRandom = SecureRandom()
    private val migrationLock = Any()
    private val temporaryPrefix = ".avault-${UUID.randomUUID()}-"
    private val playbackEpoch = AtomicLong()

    // A legal multibyte recording name may already be close to NAME_MAX. Keep
    // the staging name short and independent of the contact's name.
    private fun temporarySibling(file: File) =
        File(file.parentFile, "$temporaryPrefix${UUID.randomUUID()}.tmp")

    @Synchronized
    private fun getOrCreateSecretKey(): SecretKey {
        try {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }

            if (keyStore.containsAlias(KEY_ALIAS)) {
                // Never delete or regenerate KEY_ALIAS on transient/invalidated entry failures:
                // overwriting the alias would permanently destroy decryption access to existing .vault files.
                val entry = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
                    ?: throw VaultKeystoreUnavailableException("Existing vault key entry is unavailable")
                keystoreUnavailable = false
                return entry.secretKey
            }

            // Generate new 256-bit AES key in Android KeyStore (hardware-backed TEE when available)
            val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            val spec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(false) // Explicit SecureRandom 12-byte IV per operation
                .build()

            keyGenerator.init(spec)
            keystoreUnavailable = false
            return keyGenerator.generateKey()
        } catch (e: VaultKeystoreUnavailableException) {
            keystoreUnavailable = true
            AppLogger.e("Android KeyStore key entry unavailable", e)
            throw e
        } catch (e: KeyStoreException) {
            keystoreUnavailable = true
            AppLogger.e("Android KeyStore failure accessing vault key", e)
            throw VaultKeystoreUnavailableException("Vault key store is unavailable", e)
        } catch (e: GeneralSecurityException) {
            keystoreUnavailable = true
            AppLogger.e("Security error accessing vault key", e)
            throw VaultKeystoreUnavailableException("Vault encryption key unavailable", e)
        } catch (e: Exception) {
            keystoreUnavailable = true
            AppLogger.e("Unexpected failure loading vault key", e)
            throw VaultKeystoreUnavailableException("Vault encryption key unavailable", e)
        }
    }

    /**
     * Checks if a given file has the AVault encrypted header.
     */
    fun isEncrypted(file: File): Boolean {
        if (!file.exists() || file.length() < MAGIC_HEADER.size + IV_SIZE) return false
        return try {
            FileInputStream(file).use { input ->
                val header = ByteArray(MAGIC_HEADER.size)
                val read = input.read(header)
                read == MAGIC_HEADER.size && header.contentEquals(MAGIC_HEADER)
            }
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Checks if a byte buffer starts with the AVault encrypted header.
     */
    fun isEncryptedBytes(data: ByteArray): Boolean {
        if (data.size < MAGIC_HEADER.size + IV_SIZE) return false
        for (i in MAGIC_HEADER.indices) {
            if (data[i] != MAGIC_HEADER[i]) return false
        }
        return true
    }

    /**
     * Encrypts plaintext bytes using hardware-backed AES-256-GCM.
     * Output format: [MAGIC_HEADER (8 bytes)] + [IV (12 bytes)] + [Ciphertext + AuthTag]
     */
    fun encryptBytes(data: ByteArray): ByteArray {
        try {
            val key = getOrCreateSecretKey()
            val iv = ByteArray(IV_SIZE).also { secureRandom.nextBytes(it) }
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, iv))
            val ciphertext = cipher.doFinal(data)

            val result = ByteArray(MAGIC_HEADER.size + IV_SIZE + ciphertext.size)
            System.arraycopy(MAGIC_HEADER, 0, result, 0, MAGIC_HEADER.size)
            System.arraycopy(iv, 0, result, MAGIC_HEADER.size, IV_SIZE)
            System.arraycopy(ciphertext, 0, result, MAGIC_HEADER.size + IV_SIZE, ciphertext.size)
            return result
        } catch (e: VaultKeystoreUnavailableException) {
            throw e
        } catch (e: GeneralSecurityException) {
            keystoreUnavailable = true
            AppLogger.e("Byte encryption failed due to security/keystore error", e)
            throw VaultKeystoreUnavailableException("Encryption failed", e)
        }
    }

    /**
     * Decrypts ciphertext bytes encrypted with encryptBytes.
     */
    fun decryptBytes(encryptedData: ByteArray): ByteArray? {
        if (!isEncryptedBytes(encryptedData)) return null
        return try {
            val key = getOrCreateSecretKey()
            val iv = ByteArray(IV_SIZE)
            System.arraycopy(encryptedData, MAGIC_HEADER.size, iv, 0, IV_SIZE)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, iv))
            val offset = MAGIC_HEADER.size + IV_SIZE
            val length = encryptedData.size - offset
            cipher.doFinal(encryptedData, offset, length)
        } catch (e: Exception) {
            AppLogger.e("Decryption failed (${e.javaClass.simpleName})", e)
            null
        }
    }

    fun encryptString(plainText: String): ByteArray {
        return encryptBytes(plainText.toByteArray(Charsets.UTF_8))
    }

    fun decryptString(encryptedBytes: ByteArray): String? {
        val decrypted = decryptBytes(encryptedBytes) ?: return null
        return String(decrypted, Charsets.UTF_8)
    }

    /**
     * Encrypts a source audio file into AES-256-GCM ciphertext file.
     * Format: [MAGIC_HEADER (8 bytes)] + [IV (12 bytes)] + [Ciphertext + AuthTag]
     */
    fun encryptFile(sourceFile: File, destinationFile: File): Boolean {
        if (!sourceFile.exists() || sourceFile.length() == 0L) return false

        if (sourceFile.canonicalFile == destinationFile.canonicalFile) return false
        destinationFile.parentFile?.mkdirs()
        val tempDest = temporarySibling(destinationFile)
        val buffer = ByteArray(16 * 1024)
        return try {
            val key = getOrCreateSecretKey()
            val iv = ByteArray(IV_SIZE).also { secureRandom.nextBytes(it) }

            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, iv))

            destinationFile.parentFile?.mkdirs()

            FileInputStream(sourceFile).use { input ->
                FileOutputStream(tempDest).use { output ->
                    output.write(MAGIC_HEADER)
                    output.write(iv)

                    var bytesRead: Int
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        val encryptedBytes = cipher.update(buffer, 0, bytesRead)
                        if (encryptedBytes != null && encryptedBytes.isNotEmpty()) {
                            output.write(encryptedBytes)
                        }
                    }
                    val finalBytes = cipher.doFinal()
                    if (finalBytes != null && finalBytes.isNotEmpty()) {
                        output.write(finalBytes)
                    }
                    output.fd.sync()
                }
            }

            if (tempDest.exists() && tempDest.length() > MAGIC_HEADER.size + IV_SIZE) {
                // rename is the commit point; never delete the previous destination first.
                check(tempDest.renameTo(destinationFile)) { "Cannot commit encrypted recording" }
                destinationFile.isFile
            } else {
                false
            }
        } catch (e: Exception) {
            AppLogger.e("Recording encryption failed (${e.javaClass.simpleName})", e)
            false
        } finally {
            tempDest.delete()
            Arrays.fill(buffer, 0.toByte())
        }
    }

    /**
     * Decrypts an AVault encrypted file into destination plain audio file.
     */
    fun decryptFile(vaultFile: File, destinationFile: File): Boolean {
        if (!isEncrypted(vaultFile)) return false

        if (vaultFile.canonicalFile == destinationFile.canonicalFile) return false
        val tempDest = temporarySibling(destinationFile)
        val buffer = ByteArray(16 * 1024)
        return try {
            val key = getOrCreateSecretKey()

            FileInputStream(vaultFile).use { input ->
                val header = ByteArray(MAGIC_HEADER.size)
                if (input.read(header) != MAGIC_HEADER.size || !header.contentEquals(MAGIC_HEADER)) {
                    return false
                }

                val iv = ByteArray(IV_SIZE)
                if (input.read(iv) != IV_SIZE) {
                    return false
                }

                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, iv))

                destinationFile.parentFile?.mkdirs()

                FileOutputStream(tempDest).use { output ->
                    var bytesRead: Int
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        val decryptedBytes = cipher.update(buffer, 0, bytesRead)
                        if (decryptedBytes != null && decryptedBytes.isNotEmpty()) {
                            output.write(decryptedBytes)
                        }
                    }
                    val finalBytes = cipher.doFinal()
                    if (finalBytes != null && finalBytes.isNotEmpty()) {
                        output.write(finalBytes)
                    }
                    output.fd.sync()
                }
            }

            if (tempDest.exists() && tempDest.length() > 0) {
                check(tempDest.renameTo(destinationFile)) { "Cannot commit decrypted recording" }
                destinationFile.isFile
            } else {
                false
            }
        } catch (e: Exception) {
            AppLogger.e("Recording decryption failed (${e.javaClass.simpleName})", e)
            false
        } finally {
            tempDest.delete()
            Arrays.fill(buffer, 0.toByte())
        }
    }

    /**
     * Decrypts an encrypted recording into a transient internal cache file for MediaPlayer playback.
     */
    fun decryptToTempPlaybackFile(context: Context, vaultFile: File): File? {
        val epoch = playbackEpoch.get()
        val preferences = AppPreferences.getInstance(context)
        fun allowed() = playbackEpoch.get() == epoch &&
            vaultAccessAllowed(preferences.isAppLockEnabled(), AppLockManager.isUnlocked.value)
        if (!allowed()) return null
        val cacheDir = File(context.cacheDir, "secure_playback").apply { mkdirs() }
        val ext = resolvePlaybackExtension(vaultFile)
        val tempAudio = File(cacheDir, "$temporaryPrefix${UUID.randomUUID()}.$ext")
        var handedOff = false
        try {
            // A lock may have purged the cache while the Keystore was still busy.
            // Never publish a result from before the lock, even after a quick unlock.
            if (!decryptFile(vaultFile, tempAudio) || !allowed()) return null
            handedOff = true
            return tempAudio
        } finally {
            if (!handedOff) tempAudio.delete()
        }
    }

    internal fun resolvePlaybackExtension(vaultFile: File): String {
        val innerName = if (vaultFile.extension.equals(VAULT_EXTENSION, ignoreCase = true)) {
            vaultFile.nameWithoutExtension
        } else {
            vaultFile.name
        }
        val innerExt = File(innerName).extension.lowercase(Locale.ROOT)
        return if (innerExt in KNOWN_AUDIO_EXTENSIONS) innerExt else "ogg"
    }

    /**
     * Cleans up transient unencrypted playback files.
     */
    fun clearTempPlayback(context: Context, includeActive: Boolean = true) {
        if (includeActive) playbackEpoch.incrementAndGet()
        try {
            val cacheDir = File(context.cacheDir, "secure_playback")
            if (cacheDir.exists()) {
                cacheDir.listFiles()?.filter { includeActive || !it.name.startsWith(temporaryPrefix) }
                    ?.forEach { it.delete() }
            }
        } catch (_: Exception) {}
    }

    /**
     * Purges stale playback caches and orphaned .tmp files left behind after crashes or kills.
     */
    fun cleanupStaleTempFiles(context: Context) {
        clearTempPlayback(context, includeActive = false)
        fun staleTemp(file: File) = file.isFile && file.extension.equals("tmp", ignoreCase = true) &&
            !file.name.startsWith(temporaryPrefix)
        runCatching {
            val baseDir = HierarchicalStorageManager.getBaseRecordingsDirectory(context)
            baseDir.walkTopDown()
                .filter(::staleTemp)
                .forEach { runCatching { it.delete() } }
        }
        runCatching {
            context.filesDir.listFiles()
                ?.filter(::staleTemp)
                ?.forEach { runCatching { it.delete() } }
        }
        runCatching {
            context.cacheDir.walkTopDown()
                .filter(::staleTemp)
                .forEach { runCatching { it.delete() } }
        }
    }

    /**
     * Ensures a .nomedia file is present in the recordings directory so media scanners ignore it.
     */
    fun ensureNoMediaFile(context: Context) {
        try {
            val baseDir = HierarchicalStorageManager.getBaseRecordingsDirectory(context)
            val noMedia = File(baseDir, ".nomedia")
            if (!noMedia.exists()) {
                noMedia.createNewFile()
            }
        } catch (_: Exception) {}
    }

    /**
     * Scans storage for existing unencrypted recordings, encrypts them into .vault files,
     * securely removes the plain audio, and updates the repository.
     */
    fun encryptExistingRecordings(context: Context): Int = synchronized(migrationLock) {
        // Do not synchronize this entire migration on the key manager monitor.
        // Repository writes acquire the repository lock before obtaining a key;
        // sharing that monitor here would invert the lock order and deadlock.
        ensureNoMediaFile(context)
        var encryptedCount = 0
        try {
            val baseDir = HierarchicalStorageManager.getBaseRecordingsDirectory(context)
            val repository = CallLogRepository.getInstance(context)
            // Only indexed, finished recordings are eligible. Scanning directories can
            // encrypt/delete a file while the remote codec is still writing to it.
            for (entry in repository.getAll()) {
                if (!entry.hasSavedAudio || entry.filePath.isBlank()) continue
                val file = entry.getEffectiveFile()
                if (!file.isFile || isEncrypted(file) || file.extension.equals(VAULT_EXTENSION, true)) continue
                val sourceLength = file.length()
                val sourceModified = file.lastModified()
                val migrationDir = File(baseDir, "Migrated").apply { mkdirs() }
                val id = UUID.randomUUID()
                val name = "${id}_${file.name}.$VAULT_EXTENSION"
                val safeName = if (name.toByteArray().size <= 255) name
                    else "${id}.${resolvePlaybackExtension(file)}.$VAULT_EXTENSION"
                val vaultTarget = File(migrationDir, safeName)
                if (encryptFile(file, vaultTarget)) {
                    if (repository.commitMigration(entry, file, sourceLength, sourceModified, vaultTarget)) {
                        // Never count a migration as complete while the old plaintext remains.
                        if (!file.exists()) encryptedCount++
                    } else {
                        vaultTarget.delete()
                    }
                }
            }
        } catch (e: Exception) {
            AppLogger.e("Batch encryption of recordings encountered an error", e)
        }
        encryptedCount
    }
}
