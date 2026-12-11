# Set up AVault and AVault Helper

[Get AVault from HumNod](https://www.humnod.com/products/avault#downloads) · [Get Helper](https://www.humnod.com/products/avault/helper) · [Troubleshooting](#troubleshooting)

This guide covers **AVault 2.2.0 (49)** and **AVault Helper 1.0.13 (14)** on Android 11 or later. You can use the dialler and Contacts without Helper. For recording support, use the two matching direct APKs from HumNod.

> **Upgrading from GitHub 2.1.0?** [Save your recordings first](#moving-from-github-210). The new app installs separately and cannot open the old Vault.

## Set up the dialler

1. Install **AVault** first. If Android asks whether your browser or file manager may install apps, check the download came from HumNod. You can revoke that permission after installation.
2. Open AVault, read the privacy notice and choose **Agree and continue** if you accept it.
3. On **Access**, select **Set Default** and choose **AVault** in Android’s Phone app picker for phone history and supported SIM call recording. Allow the phone and call log permissions to make calls and see Recents. Allow Contacts to see saved names.
4. Choose **Continue without recording** to use the dialler alone. For recording, allow microphone access and notifications, then continue to **Optional recording setup**. If you skipped this step, open **Vault → Settings → Recording → Setup & Helper Guide**.

**Before your first call**, open **Vault → Settings → Recording**. Automatic incoming and outgoing recording are on by default on a fresh installation. Choose **Start recordings manually** if you want to decide on each call. This disables the automatic switches. Tell everyone and obtain consent before recording.

## Connect AVault Helper

Install [AVault Helper](https://www.humnod.com/products/avault/helper) on the same phone. Open it and choose one of the following methods. Both use Android debugging access to start Helper on your device. Only pair on a trusted network or with your own trusted computer.

### On the phone over Wi-Fi

1. Follow **Turn on Developer mode**. Open **About phone**, find **Build number** (on Samsung, under **Software information**) and tap it seven times. Unlock the phone if asked.
2. Connect to Wi-Fi. Allow Helper’s pairing notifications and local network access if prompted. In **Developer options**, turn on **Wireless debugging** and return to Helper.
3. Tap **Start pairing**. In Android’s **Wireless debugging** screen, tap **Pair device with pairing code**. Leave the six-digit code visible.
4. Swipe down, choose **Enter 6-digit code** in Helper’s notification and send the code. If the notification is unavailable, use **Enter code in the app** with Android Settings and Helper in split screen.
5. Return to Helper and tap **Start Helper** if prompted.

### With a computer over USB

1. Install Android SDK Platform Tools on your computer so the `adb` command is available. Enable **USB debugging** in the phone’s Developer options, connect a data cable and approve your trusted computer on the phone.
2. In Helper, choose **Pairing with a computer instead?** Use **Copy command** and transfer the command privately to your computer. Run it in a terminal. The command is for this phone, works once and expires after 15 minutes.
3. If it expires, choose **New command**. Never post a pairing code, command, screenshot of the command or debugging credentials in a support request.

### Check the connection

<img src="assets/current/helper.png" alt="AVault Helper showing Helper running, Open AVault, Restart automatically and App call detection" width="225">

When Helper shows **Helper running**, tap **Open AVault**. In **Vault**, check for **AVault Helper connected**. You can also check **Settings → Advanced → Helper Bridge Status** and confirm **Use AVault Helper when installed** is on.

**Restart automatically** is optional and off by default. Enabling it may turn wireless debugging back on after a restart or update. If it is off, reopen Helper after a restart or update and repeat your chosen start method if needed.

## Calls in other apps

Some apps share active calls with Android. On **Android 14 and later**, Helper can also recognise ongoing call notifications from WhatsApp, WhatsApp Business, Signal, Telegram, Viber, Microsoft Teams and Skype. Availability depends on the installed app, its notifications and your phone. An app being recognised does not guarantee that Android supplies usable audio.

1. In **AVault → Vault → Settings → Recording**, turn off **Start recordings manually** if you want automatic recording. Check **Automatically record app calls** and your incoming and outgoing call rules. Allow AVault to display notifications so you can see prompts and recording controls.
2. In **AVault Helper → Automatic Options**, check **App call detection (VoIP)**. This is on by default.
3. On Android 14 or later, open **Calls in other apps** and choose **Allow notification access** if you want detection from call notifications. This is separate from permission to display pairing notifications. Review the Android access prompt before granting it.
4. To opt in to automatic starts from these notifications, turn on **Record detected calls automatically** in Helper. This switch is off by default. Android may still ask you to tap **Start recording this call** during an active call.

If a notification leaves out the number or direction, AVault checks both incoming and outgoing rules. Restrictions on anonymous, international or selected calls can require a manual start. Keep your preferred exclusions and check for a prompt.

After hanging up, open **Vault** and look for the app name and caller, when available. AVault keeps these recordings out of the phone’s **Recents**. On Android 11–13, the extra notification controls are unavailable. Detection depends on the call information shared with Android.

## Check a recording

Try one short call with everyone’s permission. On a phone call, use the recording controls to start, pause, resume or stop. Wait for saving to finish and open **Vault**. Play the result and listen for both voices. Repeat this check for any calling app, headset or audio route you depend on.

Under **Settings → Privacy**, review **App Lock Protection** and **Encrypt new recordings**. Use **Encrypt existing recordings** separately for earlier audio. Under **Settings → Storage**, review automatic cleanup. Bookmarks protect recordings from automatic cleanup only.

## Updating safely

**Already using the direct HumNod 2.2.0 build?** Install each newer APK over its matching installed app. Open Helper, check it is running and verify the connection in AVault.

### Moving from GitHub 2.1.0

Android treats GitHub 2.1.0 (`com.kitsumed.shizucallrecorder`) and HumNod 2.2.0 (`io.avault.dialer`) as separate apps. Your recordings do not transfer automatically.

1. In the old app, turn on **Settings → Recording → Start recordings manually** to prevent both apps recording the same call.
2. In the old app, tap the three dots beside each recording you want to keep. Choose **Export audio → Original audio → Save file** and select a private folder outside the app.
3. Open each exported file in another audio player and check it plays before uninstalling the old app or clearing its data. These unencrypted files are separate copies you can play outside AVault.

### Switching installation sources

If Android reports a signing conflict, stop before uninstalling. Google Play and direct APKs can have different signing keys. In **Vault**, open the recording’s **Options → Export audio**, choose **Original audio**, **MP3** or **WAV**, then **Save file**. Verify each file plays outside AVault. Exported copies are unencrypted. Keep them somewhere private.

Uninstalling AVault or clearing its data removes private recordings and their encryption keys. A bookmark cannot prevent this.

## Troubleshooting

| What you see | What to check |
| --- | --- |
| No caller names or missing Recents | Confirm the default Phone app, Contacts and Call Log permissions. A withheld number may have no name to show. |
| Pairing fails | Keep the code window open, confirm Wi-Fi and Wireless debugging are on and try a fresh code. Use the computer option if wireless pairing is unavailable. |
| Helper runs but AVault is disconnected | Check that both apps are the current HumNod direct builds. Open **Settings → Advanced** in AVault and check Helper status. Restart Helper after an update if needed. |
| The automatic switches are unavailable | Check **Start recordings manually** in AVault. In Helper, check Android version, detection and notification access. |
| A call was detected but no recording appeared | Check microphone and notification permissions in AVault, call exclusions and the active-call prompt. Avoid simultaneous calls during the test. Look in Vault for app calls. |
| The audio is silent or one-sided | Play the file to check. Try a consented test without a headset. Device and app restrictions can prevent capture even when Helper is connected. |

If the issue persists, [report the problem](https://github.com/arpanjot-coding/AVault/issues/new/choose) with your phone model, Android version, both app versions, call type and steps to reproduce it. Omit names, phone numbers, recordings, pairing details and private logs. Use the [security reporting process](../SECURITY.md) for a vulnerability.

[Back to AVault](../README.md) · [Privacy](https://www.humnod.com/products/avault/privacy) · [Terms](https://www.humnod.com/products/avault/terms) · [Disclaimer](../DISCLAIMER.md)
