package io.avault.dialer

import android.app.Instrumentation
import android.app.Notification
import android.app.NotificationManager
import android.content.ContentValues
import android.os.Bundle
import android.provider.CallLog.Calls
import io.avault.bridge.model.VoipCallEvent
import io.avault.dialer.data.dialer.CallLogEditor
import io.avault.dialer.data.dialer.RecentsRepository
import io.avault.dialer.data.recording.RecordingAudioCheck
import io.avault.dialer.services.callDetection.VoipCallMonitor
import io.avault.dialer.services.recording.RecordingForegroundService
import io.avault.dialer.system.permissions.PermissionChecks
import io.avault.dialer.system.export.AudioExporter
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID

/** Checks the Android decoder and, when opted in, the live call-history provider. */
class AudioCheckInstrumentation : Instrumentation() {
    private var checkRecents = false
    private var checkAppCallPrompt = false

    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        checkRecents = arguments?.getString("checkRecents") == "true"
        checkAppCallPrompt = arguments?.getString("checkAppCallPrompt") == "true"
        start()
    }

    override fun onStart() {
        val report = Bundle()
        val dir = java.nio.file.Files.createTempDirectory(targetContext.cacheDir.toPath(), "audio-check-").toFile()
        try {
            runBlocking {
                val sample = File(dir, "sample.wav")
                for (amplitude in listOf(0, 4000)) {
                    val rate = 8000
                    val data = ByteBuffer.allocate(44 + rate * 2).order(ByteOrder.LITTLE_ENDIAN)
                    data.put("RIFF".toByteArray()).putInt(36 + rate * 2).put("WAVEfmt ".toByteArray())
                    data.putInt(16).putShort(1).putShort(1).putInt(rate).putInt(rate * 2)
                    data.putShort(2).putShort(16).put("data".toByteArray()).putInt(rate * 2)
                    repeat(rate) { i -> data.putShort((if (i % 20 < 10) amplitude else -amplitude).toShort()) }
                    sample.writeBytes(data.array())
                    val expected = if (amplitude == 0) RecordingAudioCheck.SILENT else RecordingAudioCheck.SIGNAL
                    check(AudioExporter.checkRecording(sample) == expected) { "Unexpected result for $expected" }
                }
                sample.writeText("damaged synthetic audio")
                check(AudioExporter.checkRecording(sample) == RecordingAudioCheck.UNVERIFIED)
                check(sample.readText() == "damaged synthetic audio")
                report.putString("checks", "PASS: silent audio, audible audio, unreadable retained")
                if (checkRecents) {
                    checkRecentsProvider()
                    report.putString("recents", "PASS: Android call-log change delivered and test row read and deleted")
                }
                if (checkAppCallPrompt) {
                    checkManualAppCallPrompt()
                    report.putString("appCallPrompt", "PASS: prompt appears without starting capture and clears when the call ends")
                }
            }
            finish(-1, report)
        } catch (e: Exception) {
            report.putString("failure", e.message)
            finish(0, report)
        } finally {
            dir.listFiles()?.forEach { it.delete() }
            dir.delete()
        }
    }

    private suspend fun checkManualAppCallPrompt() {
        check(PermissionChecks.hasNotificationPermission(targetContext)) { "AVault notification permission is required" }
        val notifications = checkNotNull(targetContext.getSystemService(NotificationManager::class.java))
        val title = targetContext.getString(R.string.incall_app_record_prompt, "WhatsApp")
        fun hasPrompt() = notifications.activeNotifications.any {
            it.notification.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() == title
        }
        val syntheticCall = VoipCallEvent(
            UUID.randomUUID().toString(), "com.whatsapp", null, null, false, true, true, System.currentTimeMillis(),
        )
        try {
            VoipCallMonitor.onAppCallNotice(targetContext, syntheticCall)
            withTimeout(5_000) { while (!hasPrompt()) delay(100) }
            check(!RecordingForegroundService.isRecordingRunning()) { "An app-call notice started capture without a tap" }
        } finally {
            VoipCallMonitor.onAppCallNotice(targetContext, syntheticCall.copy(isActive = false))
            withTimeout(5_000) { while (hasPrompt()) delay(100) }
        }
    }

    private suspend fun checkRecentsProvider() {
        val repository = RecentsRepository(targetContext)
        check(repository.hasCallLogPermission()) { "AVault needs the default Phone role and call-log permission" }
        val changed = CompletableDeferred<Unit>()
        val unregister = checkNotNull(repository.observeChanges { changed.complete(Unit) })
        val resolver = targetContext.contentResolver
        val timestamp = System.currentTimeMillis()
        val number = "+447700900184"
        try {
            val fixture = checkNotNull(resolver.insert(Calls.CONTENT_URI, ContentValues().apply {
                put(Calls.NUMBER, number)
                put(Calls.DATE, timestamp)
                put(Calls.DURATION, 0)
                put(Calls.TYPE, Calls.MISSED_TYPE)
                put(Calls.NEW, 0)
                put(Calls.IS_READ, 1)
                put(Calls.NUMBER_PRESENTATION, Calls.PRESENTATION_ALLOWED)
            }))
            val fixtureId = checkNotNull(fixture.lastPathSegment)
            try {
                withTimeout(5_000) { changed.await() }
                check(repository.loadSystemCalls().any {
                    it.id == fixtureId && it.number == number && it.timestampMs == timestamp
                }) { "AVault did not read the call-log change" }
                check(CallLogEditor.deleteCallEntry(targetContext, fixtureId).getOrThrow()) {
                    "AVault did not delete the test row"
                }
                check(repository.loadSystemCalls().none { it.id == fixtureId }) {
                    "Deleted test row is still in the call log"
                }
            } finally {
                resolver.delete(Calls.CONTENT_URI, "${Calls._ID} = ?", arrayOf(fixtureId))
            }
        } finally {
            unregister()
        }
    }
}
