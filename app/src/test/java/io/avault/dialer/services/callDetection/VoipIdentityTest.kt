package io.avault.dialer.services.callDetection

import io.avault.bridge.model.VoipCallEvent
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VoipIdentityTest {
    private val event = VoipCallEvent("t1", "example.calls", null, "caller", true, true, true, 100L)

    @Test fun independentObserversCanReportOneCall() {
        assertTrue(sameAppCall(event, event.copy(eventId = "h1")))
        assertTrue(sameAppCall(event, event.copy(rawHandle = null)))
    }

    @Test fun unrelatedOrUnidentifiedCallersStaySeparate() {
        assertFalse(sameAppCall(event, event.copy(packageName = "other.calls")))
        assertFalse(sameAppCall(event, event.copy(isIncoming = false)))
        assertFalse(sameAppCall(event, event.copy(eventId = "h1", rawHandle = "other")))
        assertFalse(sameAppCall(event, event.copy(eventId = "h1", rawHandle = null)))
    }

    @Test fun telecomIdentityMatchesWithoutCallerNumbersAndDistinguishesRepeatCalls() {
        val report = event.copy(eventId = "telecom:12", rawHandle = null)
        assertTrue(sameAppCall(report, report.copy(rawHandle = "caller")))
        assertFalse(sameAppCall(report.copy(rawHandle = "caller"), report.copy(eventId = "telecom:13", rawHandle = "caller")))
        val olderAndroid = event.copy(eventId = "created:100:local")
        val helperReport = olderAndroid.copy(eventId = "created:100:helper")
        assertTrue(sameAppCall(olderAndroid, helperReport.copy(rawHandle = null)))
        assertFalse(sameAppCall(olderAndroid, helperReport.copy(rawHandle = "another caller")))
        assertFalse(sameAppCall(olderAndroid, helperReport.copy(eventId = "created:101:helper")))
    }
}
