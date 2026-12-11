package io.avault.dialer.review

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewVisitTest {
    private val first = 1_800_000_000_000L
    private val due = first + REVIEW_WEEK_MS
    private val store = object : ReviewStore {
        override var history = ReviewHistory(firstOpenAt = first)
    }

    @Test fun firstOpenStartsTheWeekAndTheClockCannotRearmThatVisit() {
        store.history = ReviewHistory()
        val visit = ReviewVisit("first")
        assertFalse(visit.begin(store, first) { error("No offer on initial open") })
        assertEquals(first, store.history.firstOpenAt)
        assertFalse(ReviewVisit("early").begin(store, due - 1) { error("Too early") })
        assertFalse(visit.begin(store, due) { true })
        assertNull(store.history.lastOfferedId)
        assertTrue(ReviewVisit("next").begin(store, due) { true })
        assertEquals(first, store.history.firstOpenAt)
    }

    @Test fun onboardingOrReplayCannotStampOrOfferAfterClosing() {
        store.history = ReviewHistory()
        val onboarding = ReviewVisit("setup")
        onboarding.skip()
        assertFalse(onboarding.begin(store, first) { true })
        assertNull(store.history.firstOpenAt)
        store.history = ReviewHistory(firstOpenAt = first)
        val replay = ReviewVisit("replay")
        replay.skip()
        assertFalse(replay.begin(store, due) { true })
        assertNull(store.history.lastOfferedId)
    }

    @Test fun aCallOrInteractionDiscardsTheEventInsteadOfInterruptingAfterwards() {
        val call = ReviewVisit("call")
        assertFalse(call.begin(store, due) { false })
        assertFalse(call.begin(store, due + 1) { true })
        val typing = ReviewVisit("typing")
        typing.skip()
        assertFalse(typing.begin(store, due + 2) { true })
        assertNull(store.history.lastOfferedId)
        assertTrue(ReviewVisit("clean").begin(store, due + 3) { true })
    }

    @Test fun showingAlreadyCapsAnotherVisitEvenIfTheProcessDies() {
        val visit = ReviewVisit("A")
        assertTrue(visit.begin(store, due) { true })
        assertEquals("A", store.history.lastOfferedId)
        assertEquals(due + REVIEW_WEEK_MS, store.history.snoozeUntil)
        assertFalse(visit.begin(store, due) { true })
        assertFalse(ReviewVisit("B").begin(store, due + REVIEW_WEEK_MS - 1) { true })
        assertFalse(ReviewVisit("A").begin(store, due + REVIEW_WEEK_MS) { true })
        assertTrue(ReviewVisit("C").begin(store, due + REVIEW_WEEK_MS) { true })
    }

    @Test fun laterAndBackSnoozeFromDismissalWithoutOpeningTheStore() {
        val visit = ReviewVisit("A")
        val dismissed = due + 60_000L
        assertTrue(visit.begin(store, due) { true })
        visit.finish(store, dismissed)
        visit.finish(store, dismissed + 1) { error("Duplicate tap") }
        assertFalse(store.history.rated)
        assertEquals(dismissed + REVIEW_WEEK_MS, store.history.snoozeUntil)
        assertFalse(ReviewVisit("B").begin(store, dismissed + REVIEW_WEEK_MS - 1) { true })
        assertTrue(ReviewVisit("C").begin(store, dismissed + REVIEW_WEEK_MS) { true })
    }

    @Test fun reviewOpensTheListingOnlyOnceAndStopsAutomaticPrompts() {
        var launches = 0
        val visit = ReviewVisit("A")
        assertTrue(visit.begin(store, due) { true })
        repeat(2) { visit.finish(store, due) { launches++; true } }
        assertEquals(1, launches)
        assertTrue(store.history.rated)
        assertFalse(ReviewVisit("B").begin(store, due + 12 * REVIEW_WEEK_MS) { true })
    }

    @Test fun unavailableListingKeepsTheWeeklyCapWithoutClaimingAReview() {
        val visit = ReviewVisit("A")
        assertTrue(visit.begin(store, due) { true })
        visit.finish(store, due) { false }
        assertFalse(store.history.rated)
        assertFalse(ReviewVisit("B").begin(store, due + 1) { true })
        assertTrue(ReviewVisit("C").begin(store, due + REVIEW_WEEK_MS) { true })
    }

    @Test fun settingsOpensTheDiallerListingWithoutChangingReviewHistory() {
        val original = store.history
        val urls = mutableListOf<String>()
        assertTrue(launchPlayListing("io.avault.dialer") { urls.add(it) })
        assertEquals(listOf("https://play.google.com/store/apps/details?id=io.avault.dialer"), urls)
        assertEquals(original, store.history)
        assertTrue(ReviewVisit("normal").begin(store, due) { true })
    }

    @Test fun unavailableAndUnlistedPackagesDoNotLaunchAnotherStoreFlow() {
        var attempts = 0
        assertFalse(launchPlayListing("io.avault.dialer.screenshots") { attempts++ })
        assertFalse(launchPlayListing("io.avault.helper") { attempts++ })
        assertEquals(0, attempts)
        assertFalse(launchPlayListing("io.avault.dialer") {
            attempts++
            error("No handler installed")
        })
        assertEquals(1, attempts)
    }

    @Test fun clockRollbackDoesNotBypassEitherWaitingPeriod() {
        assertFalse(ReviewVisit("early").begin(store, first - 1) { true })
        assertTrue(ReviewVisit("A").begin(store, due + REVIEW_WEEK_MS) { true })
        assertFalse(ReviewVisit("B").begin(store, due) { true })
    }
}
