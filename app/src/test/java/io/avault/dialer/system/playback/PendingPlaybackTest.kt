package io.avault.dialer.system.playback

import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PendingPlaybackTest {
    @Test
    fun cancelledIoCleansOnlyItsOwnResources() = runBlocking {
        val first = File.createTempFile("audio-first", ".ogg")
        val next = File.createTempFile("audio-next", ".ogg")
        val acquired = CompletableDeferred<Unit>()
        val released = mutableListOf<String>()
        try {
            val job = launch {
                val pending = PendingPlayback<String> { released += it }
                try {
                    withContext(Dispatchers.IO) {
                        pending.temporaryFile = first
                        pending.player = "first"
                        acquired.complete(Unit)
                        CompletableDeferred<Unit>().await()
                    }
                } finally {
                    pending.close()
                }
            }
            acquired.await()
            job.cancelAndJoin()
            assertFalse(first.exists())
            assertTrue(next.exists())
            assertEquals(listOf("first"), released)
        } finally {
            first.delete()
            next.delete()
        }
        Unit
    }

    @Test
    fun successfulHandoffAndFailedPrepareHaveDifferentOwners() {
        val released = mutableListOf<String>()
        val setup = PendingPlayback<String> { released += it }
        setup.player = "playing"
        setup.handoff()
        setup.close()
        val failed = PendingPlayback<String> { released += it }
        failed.player = "failed"
        failed.close()
        failed.close()
        assertEquals(listOf("failed"), released)
    }
}
