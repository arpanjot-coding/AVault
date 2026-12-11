package io.avault.dialer.services

import io.avault.bridge.model.VoipCallEvent
import io.avault.dialer.data.call.CallDirection
import io.avault.dialer.services.callDetection.canHandOffNotice
import io.avault.dialer.services.callDetection.noticesMatchTarget
import io.avault.dialer.services.callDetection.NoticeStartPermits
import io.avault.dialer.system.storage.HierarchicalStorageManager
import org.junit.Assert.*
import org.junit.Test

class AppCallNoticeTest {
    private val notice = VoipCallEvent("notice", "com.whatsapp", "Morgan Test", null, false, true, true, 1000L)

    @Test fun delayedBlockedOrReplayedNoticesCannotAuthoriseAutomaticCapture() {
        val permits = NoticeStartPermits()
        permits.update(notice, automatic = true, firstObservation = true)
        assertTrue(permits.consume(notice, 1_350L))
        assertFalse(permits.consume(notice, 1_351L))
        permits.update(notice, automatic = true, firstObservation = true)
        assertFalse(permits.consume(notice, 16_001L))
        permits.update(notice, automatic = true, firstObservation = true)
        permits.clear() // Detection disabled or a managed call is already present.
        permits.update(notice, automatic = true, firstObservation = false)
        assertFalse(permits.consume(notice, 1_500L))
        permits.update(notice, automatic = true, firstObservation = true)
        permits.update(notice.copy(isActive = false), automatic = false, firstObservation = false)
        assertFalse(permits.consume(notice, 1_501L))
    }

    @Test fun callerConflictBlocksANewStartAsWellAsAHandoff() {
        val verified = notice.copy(eventId = "telecom:123", callerName = "Other caller")
        assertFalse(noticesMatchTarget(listOf(notice), verified))
        assertFalse(noticesMatchTarget(listOf(verified), notice))
        assertFalse(noticesMatchTarget(listOf(notice, verified), notice))
        assertTrue(noticesMatchTarget(emptyList(), verified))
        assertTrue(noticesMatchTarget(listOf(notice), verified.copy(callerName = " morgan TEST ")))
        assertTrue(noticesMatchTarget(listOf(notice), verified.copy(callerName = null)))
    }

    @Test fun noticeNamesAreVaultMetadataAndNeverInventAPhoneNumberOrDirection() {
        val data = noticeMetadata(notice.copy(rawHandle = "ignored", isIncoming = true))
        assertTrue(data.isThirdPartyCall)
        assertEquals(CallDirection.UNKNOWN, data.direction)
        assertEquals("", data.getBestNumber())
        assertEquals("Morgan Test", data.callerName)
        assertNull(noticeMetadata(notice.copy(callerName = "  ")).callerName)
        assertEquals("WhatsApp", HierarchicalStorageManager.resolveAppType(data))
    }

    @Test fun onlyUnrestrictedOptedInCallsCanStartAutomatically() {
        assertTrue(shouldStartAppNotice(true, false, true, true, false, false, false))
        assertFalse(shouldStartAppNotice(false, false, true, true, false, false, false))
        assertFalse(shouldStartAppNotice(true, true, true, true, false, false, false))
        assertFalse(shouldStartAppNotice(true, false, false, true, false, false, false))
        assertFalse(shouldStartAppNotice(true, false, true, false, false, false, false))
        assertFalse(shouldStartAppNotice(true, false, true, true, true, false, false))
        assertFalse(shouldStartAppNotice(true, false, true, true, false, true, false))
        assertFalse(shouldStartAppNotice(true, false, true, true, false, false, true))
    }

    @Test fun lateTelecomReportOnlyTakesOverTheSameUnambiguousCall() {
        val verified = notice.copy(eventId = "telecom:123", isIncoming = true)
        val ids = setOf(notice.eventId)
        assertTrue(canHandOffNotice(ids, listOf(notice), verified))
        assertFalse(canHandOffNotice(ids, listOf(notice), verified.copy(callerName = "Other")))
        assertFalse(canHandOffNotice(ids, listOf(notice), verified.copy(packageName = "other.app")))
        assertFalse(canHandOffNotice(ids, listOf(notice, notice.copy(eventId = "2")), verified))
        assertFalse(canHandOffNotice(ids, emptyList(), verified))
        assertFalse(canHandOffNotice(emptySet(), listOf(notice), verified))
    }
}
