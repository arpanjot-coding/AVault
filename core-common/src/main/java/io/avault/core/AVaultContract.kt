package io.avault.core

/**
 * Shared IPC identifiers, package constants, and actions used between AVault (:app) and AVault Helper (:helper).
 */
object AVaultContract {
    const val APP_PACKAGE = "io.avault.dialer"
    const val APP_SCREENSHOTS_PACKAGE = "io.avault.dialer.screenshots"
    const val HELPER_PACKAGE = "io.avault.helper"

    const val ACTION_BIND_HELPER_BRIDGE = "io.avault.helper.ACTION_BIND_BRIDGE"
    const val HELPER_BINDER_AUTHORITY = "io.avault.helper.binder"
    const val METHOD_PUBLISH_SHELL_BINDER = "publish_shell_binder"
    const val KEY_SHELL_BINDER = "shell_binder"
    const val KEY_ENGINE_PID = "engine_pid"
    const val KEY_LAUNCH_SECRET = "launch_secret"

    const val ACTION_VOIP_CALL_EVENT = "io.avault.dialer.ACTION_VOIP_CALL_EVENT"
    const val EXTRA_VOIP_CALL_EVENT = "extra_voip_call_event"
}
