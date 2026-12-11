# Troubleshooting AVault and Helper

[Setup guide](SETUP.md) · [Recording options](configuration.md) · [Get support](SUPPORT.md)

## Helper is installed but disconnected

1. Open both apps after an update or restart. Check whether Helper is running. If offered, tap **Start Helper**.
2. Check that the two APKs come from the [same HumNod release](https://www.humnod.com/products/avault#downloads). Google Play and direct builds may have different signing certificates.
3. For wireless setup, use a trusted Wi-Fi network. Keep Android’s pairing-code screen open while entering the six digits in the Helper notification. Request a new code if it expires.
4. For USB setup, approve only your own computer and use a fresh command from Helper. Commands are single-use and expire after 15 minutes. Never post the command or pairing code.

## A call is missing

- **Mobile call.** Check the default Phone app, the recording preference for that call direction and any caller filters. In manual mode, recording starts only when you tap **Start**.
- **App call.** Check Helper’s connection and [the app-call settings](SETUP.md#calls-in-other-apps). On Android 14 or later, also check notification access in Helper. Look in the Vault and clear any active search or filter. Calls in other apps do not create phone history entries in AVault.
- **Silent or one-sided audio.** A detected call does not guarantee access to the audio. Test with consent on the same phone, calling app and audio route. If the problem persists, include those details in your report.

## An APK will not install or a recording will not play

Keep the existing installation and its data. Android can reject an update with a different signature or a lower version code. Return to the original installation source. Clearing storage or uninstalling can destroy the keys for encrypted files. Export important recordings while the original installation still works.

If a problem persists, [report it with redacted details](SUPPORT.md).
