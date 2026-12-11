package io.avault.helper.voip

import android.app.Notification
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HelperCallNotificationTest {
    @Test fun modeLossClosesManualAndAutomaticCallsEvenWithoutNotificationRemoval() {
        val tracker = NoticeAudioTracker()
        tracker.observe("manual")
        tracker.observe("manual")
        tracker.observe("automatic")
        tracker.observe("timed-out-prompt-with-late-audio")
        tracker.observe("removed")
        tracker.forget("removed")
        assertEquals(setOf("manual", "automatic", "timed-out-prompt-with-late-audio"), tracker.onAudioEnded().toSet())
        assertTrue(tracker.onAudioEnded().isEmpty())
    }

    @Test fun oldAudioCannotEndANewPromptReusingTheNotificationKey() {
        val tracker = NoticeAudioTracker()
        tracker.observe("reused")
        tracker.forget("reused")
        assertTrue(tracker.onAudioEnded().isEmpty())
        tracker.observe("reused")
        assertEquals(listOf("reused"), tracker.onAudioEnded())
    }

    @Test fun automaticCaptureRequiresFreshCallWithCommunicationAudioAndConsent() {
        assertEquals(NoticeAction.PROMPT, noticeAction(false, true, true, false))
        assertEquals(NoticeAction.PROMPT, noticeAction(true, false, true, false))
        assertEquals(NoticeAction.WAIT, noticeAction(true, true, false, false))
        assertEquals(NoticeAction.PROMPT, noticeAction(true, true, false, true))
        assertEquals(NoticeAction.AUTOMATIC, noticeAction(true, true, true, false))
    }

    @Test fun structuredNameIsOptionalAndBounded() {
        assertNull(callPersonName(null))
        assertNull(callPersonName("\n\t"))
        assertEquals("Ada Lovelace", callPersonName(" Ada\n\tLovelace "))
        assertEquals("李 明", callPersonName("李 明"))
        assertEquals(100, callPersonName("A".repeat(120))?.length)
    }

    @Test fun acceptsOngoingCallStyleFromSupportedApps() {
        for (app in listOf("com.whatsapp", "com.whatsapp.w4b", "com.microsoft.teams", "com.skype.raider", "com.viber.voip", "org.thoughtcrime.securesms", "org.telegram.messenger")) {
            assertTrue(isSupportedOngoingCallNotice(app, Notification.CATEGORY_CALL, Notification.CallStyle.CALL_TYPE_ONGOING))
        }
    }

    @Test fun frameworkCallStyleCanOmitCategoryButMessagesNeverQualify() {
        val ongoing = Notification.CallStyle.CALL_TYPE_ONGOING
        assertTrue(isSupportedOngoingCallNotice("org.telegram.messenger.web", null, ongoing, callStyle = true))
        assertFalse(isSupportedOngoingCallNotice("org.telegram.messenger.web", null, ongoing))
        assertFalse(isSupportedOngoingCallNotice("org.telegram.messenger.web", Notification.CATEGORY_MESSAGE, ongoing, true))
        assertFalse(isSupportedOngoingCallNotice("org.telegram.messenger.web", null, Notification.CallStyle.CALL_TYPE_INCOMING, true))
    }

    @Test fun rejectsRingingAndOrdinaryNotificationsEvenFromASupportedApp() {
        assertFalse(isSupportedOngoingCallNotice("com.whatsapp", Notification.CATEGORY_CALL, Notification.CallStyle.CALL_TYPE_INCOMING))
        assertFalse(isSupportedOngoingCallNotice("com.whatsapp", Notification.CATEGORY_MESSAGE, Notification.CallStyle.CALL_TYPE_ONGOING))
        assertFalse(isSupportedOngoingCallNotice("com.example.unknown", Notification.CATEGORY_CALL, Notification.CallStyle.CALL_TYPE_ONGOING))
    }
}
