package io.avault.core.logging

import android.util.Log

/**
 * Lightweight logger sink shared across :core-common audio components.
 * Both :app and :helper attach their own log sinks without coupling :core-common to preferences.
 */
object BridgeLogger {
    interface Sink {
        fun log(level: String, tag: String, message: String, throwable: Throwable? = null)
    }

    @Volatile
    var sink: Sink? = null

    fun v(tag: String, message: String, t: Throwable? = null) {
        sink?.log("V", tag, message, t) ?: Log.v(tag, message, t)
    }

    fun d(tag: String, message: String, t: Throwable? = null) {
        sink?.log("D", tag, message, t) ?: Log.d(tag, message, t)
    }

    fun i(tag: String, message: String, t: Throwable? = null) {
        sink?.log("I", tag, message, t) ?: Log.i(tag, message, t)
    }

    fun w(tag: String, message: String, t: Throwable? = null) {
        sink?.log("W", tag, message, t) ?: Log.w(tag, message, t)
    }

    fun e(tag: String, message: String, t: Throwable? = null) {
        sink?.log("E", tag, message, t) ?: Log.e(tag, message, t)
    }
}
