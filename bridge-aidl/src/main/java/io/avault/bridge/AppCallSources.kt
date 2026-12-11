package io.avault.bridge

/** Notification sources recognised by Helper and excluded from the phone history. */
object AppCallSources {
    val packages: Set<String> = setOf(
        "com.whatsapp", "com.whatsapp.w4b", "com.viber.voip", "org.thoughtcrime.securesms",
        "org.telegram.messenger", "org.telegram.messenger.web", "com.microsoft.teams", "com.skype.raider",
    )
}
