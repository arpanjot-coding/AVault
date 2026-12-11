package io.avault.dialer.review

import io.avault.core.AVaultContract

/** Settings and the prompt share a destination, never a callback into the review schedule. */
internal fun launchPlayListing(packageName: String, launch: (String) -> Unit): Boolean {
    if (packageName != AVaultContract.APP_PACKAGE) return false
    return runCatching { launch("https://play.google.com/store/apps/details?id=$packageName") }.isSuccess
}

/** Usage only. Calls, recording saves, timers and onboarding never start a visit. */
internal const val REVIEW_WEEK_MS = 7L * 24 * 60 * 60 * 1_000

internal data class ReviewHistory(
    val firstOpenAt: Long? = null,
    val snoozeUntil: Long = 0,
    val lastOfferedId: String? = null,
    val rated: Boolean = false,
) {
    fun shouldOffer(id: String, now: Long): Boolean {
        val start = firstOpenAt ?: return false
        return !rated && now >= start && now - start >= REVIEW_WEEK_MS &&
            now >= snoozeUntil && id != lastOfferedId
    }
}

internal interface ReviewStore {
    var history: ReviewHistory
}

/** One foreground event, consumed even if a call or another screen takes precedence. Main thread only. */
internal class ReviewVisit(private val id: String) {
    private var consumed = false
    private var showing = false

    val pending: Boolean get() = !consumed

    fun skip() {
        consumed = true
    }

    fun begin(store: ReviewStore, now: Long, idle: () -> Boolean): Boolean {
        if (consumed) return false
        consumed = true
        val history = store.history
        if (history.firstOpenAt == null) {
            store.history = history.copy(firstOpenAt = now)
            return false
        }
        if (!history.shouldOffer(id, now) || !idle()) return false
        // Before presenting, so even an incoming call or process death respects the cap.
        store.history = history.copy(lastOfferedId = id, snoozeUntil = now + REVIEW_WEEK_MS)
        showing = true
        return true
    }

    fun finish(store: ReviewStore, now: Long, openListing: (() -> Boolean)? = null) {
        if (!showing) return
        showing = false
        val opened = openListing?.invoke() == true
        val history = store.history
        store.history = if (opened) history.copy(rated = true)
        else history.copy(snoozeUntil = now + REVIEW_WEEK_MS)
    }
}
