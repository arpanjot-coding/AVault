package io.avault.bridge;

oneway interface ILogCallback {
    void onLogEvent(String level, String tag, String message, String throwableStackTrace);
}
