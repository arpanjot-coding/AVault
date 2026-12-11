# Recording and storage

[Setup and permissions](SETUP.md) · [Troubleshooting](troubleshooting.md) · [Support](SUPPORT.md)

## Choose when to record

Get permission from everyone involved before recording. Make a short, agreed test call and play it back before relying on any configuration.

- **Phone calls.** Set AVault as the default Phone app to handle mobile calls. Check the incoming and outgoing recording switches separately. With **Start recordings manually** enabled, tap **Start** in the call notification. Skipping that step leaves no recording.
- **Calls in other apps.** Pair the [companion app](https://www.humnod.com/products/avault/helper). Check **Automatically record app calls** in AVault and **App call detection (VoIP)** in Helper. On Android 14 or later, review notification access under **Calls in other apps** in Helper. To opt in to starts from those notifications, turn on **Record detected calls automatically**. [Review the call rules](SETUP.md#calls-in-other-apps) before turning it on. Android may still require you to tap to start. Detection and audio capture vary by device and calling app.
- **Finding a call.** Use Recents for phone call history. Look in the Vault for saved recordings, including those from other apps. Opening a recent call and finding no playback action can simply mean there is no matching recording.

## Protect recordings

Check the app lock and encryption settings separately. A PIN controls access to the app. The Android Keystore protects the encryption key on that installation. A PIN cannot recover a lost key.

Check the retention period before enabling automatic cleanup. Export anything you need to keep before clearing app data, uninstalling, switching installation sources or changing devices.

In the Vault, open the recording’s options and choose **Export audio**. Original audio keeps the recorded format. MP3 is widely supported, and WAV uses more space. Exported copies are unencrypted. Choose a trusted destination, then open the exported file to check it.
