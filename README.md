<p align="center">
  <a href="https://www.humnod.com/products/avault"><img src="docs/assets/current/avault-banner.svg" width="100%" alt="AVault by HumNod"></a>
</p>

<h1 align="center">AVault · Android dialler and call recorder</h1>

<p align="center">An open-source call recording app for Android 11 and later.<br>Make calls, find recent conversations and keep recordings on your phone.</p>

<p align="center">
  <a href="https://www.humnod.com/products/avault#downloads"><img src="docs/assets/current/get-avault.svg" width="136" height="44" alt="Download AVault"></a>&nbsp;
  <a href="https://www.humnod.com/products/avault/helper"><img src="docs/assets/current/get-helper.svg" width="136" height="44" alt="Download AVault Helper"></a>
</p>

<p align="center">
  <a href="docs/SETUP.md">Setup</a> ·
  <a href="https://www.humnod.com/products/avault#guides">Recording guides</a> ·
  <a href="#frequently-asked-questions">FAQ</a> ·
  <a href="#updating">Updates</a> ·
  <a href="https://github.com/arpanjot-coding/AVault/releases/latest">Releases</a> ·
  <a href="#languages">Languages</a>
</p>

<p align="center">
  <img src="docs/assets/current/recents.png" width="30%" alt="Recents with search, call filters and playback controls">
  &nbsp;
  <img src="docs/assets/current/call.png" width="30%" alt="Active phone call with keypad, mute, pause and stop controls">
  &nbsp;
  <img src="docs/assets/current/vault.png" width="30%" alt="Vault with Helper connected, a bookmarked call and app recordings">
</p>

<p align="center"><sub>Recents, in-call controls and Vault on a test device with simulated calls.</sub></p>

## Get started

Install AVault for calls and contacts. For call recording on supported devices, install the matching AVault Helper on the same phone.

> Get everyone’s consent before recording and follow local rules. Incoming and outgoing phone calls are set to record automatically on a fresh installation. Review those settings before your first call.

1. **Set up AVault 2.2.0 (build 49).** Choose AVault as your default Phone app to handle SIM calls and see your call history. For the dialler alone, choose **Continue without recording**.
2. **Connect Helper 1.0.13 (build 14).** Use the two direct downloads above. [Pair over Wi-Fi or USB](docs/SETUP.md#connect-avault-helper), then look for **AVault Helper connected** in Vault.
3. **Choose when to record.** In **Vault → Settings → Recording**, review the incoming and outgoing switches. Choose **Start recordings manually** to decide on each call.
4. **[Test both sides of a call](https://www.humnod.com/blog/test-android-call-recorder).** Make a short call with permission, hang up and play it in Vault. Listen for both voices using the headset or speaker setup you normally use.

## Find a recording

For a **phone call**, filter **Recents** by call type and tap **Play** beside a recorded call. For a **call from another app**, go straight to **Vault**. App recordings stay out of Recents.

In Vault, search by name, number or app. Bookmark recordings to keep them through automatic cleanup. To [save a separate audio file](https://www.humnod.com/blog/export-call-recordings-android), choose **Options → Export audio** and select the original format, MP3 or WAV. Exported copies are unencrypted.

## Frequently asked questions

### Can AVault record WhatsApp, Signal and Telegram calls?

It depends on the phone, Android version and calling app. Some apps report active calls to Android. On Android 14 and later, Helper can also detect supported calls through notifications if you grant notification access. **Record detected calls automatically** is off by default. Android may still ask you to start recording during a call.

Detection alone cannot guarantee usable audio. A file may be silent or contain only one voice. [Set up app call detection](docs/SETUP.md#calls-in-other-apps) and [check what to try if a WhatsApp call is missed](https://www.humnod.com/blog/whatsapp-call-not-detected).

### Why is Helper disconnected after a restart?

Restarting the phone can stop Helper’s recording component. Open Helper, tap **Start Helper** if prompted and check the connection in Vault. [Follow the restart steps for Wi-Fi or USB](https://www.humnod.com/blog/avault-helper-disconnected).

### How do I keep my call recordings private?

New recordings stay in AVault’s private app storage. In **Vault → Settings → Privacy**, enable **App Lock Protection** to restrict access and **Encrypt new recordings** to protect future audio. Choose **Encrypt existing recordings** separately for earlier calls. [Check how encryption, playback and sharing work](SECURITY.md).

## Updating

- For **HumNod direct downloads**, install both APKs over your existing copies. Reopen Helper and check the connection in Vault.
- If you use **GitHub 2.1.0**, the new app installs separately. Your recordings stay in the old app. [Export and check your audio](docs/SETUP.md#moving-from-github-210) before uninstalling it, and turn off automatic recording there to avoid duplicates.
- Pairing the **Google Play** build with this Helper is unverified. [Back up your recordings](docs/SETUP.md#switching-installation-sources) before switching sources. Uninstalling AVault removes its private recordings and encryption keys.

## Help and privacy

[Troubleshoot a connection](docs/SETUP.md#troubleshooting) · [Report an issue](https://github.com/arpanjot-coding/AVault/issues/new/choose) · [Report a security issue privately](SECURITY.md)

Include the phone model, Android version, both app versions and the steps that led to the problem. Keep recordings, phone numbers, pairing codes and private logs out of public reports.

[Privacy notice](https://www.humnod.com/products/avault/privacy) · [Terms](https://www.humnod.com/products/avault/terms) · [Responsible use](DISCLAIMER.md)

## Development

[Dialler](app/) · [Helper](helper/) · [Shared code](core-common/) · [App communication](bridge-aidl/) · [Contributing](CONTRIBUTING.md)

<details>
<summary><strong>Build and test both apps</strong></summary>

Install JDK 17, Android SDK Platform 37 and Android SDK Build Tools. Set `ANDROID_HOME` to your SDK directory or set `sdk.dir` in a local `local.properties` file. Run these commands from the repository root. On Windows, replace `./gradlew` with `.\gradlew.bat`.

```sh
./gradlew :app:assembleDebug :helper:assembleDebug
./gradlew :app:testDebugUnitTest :helper:testDebugUnitTest :core-common:testDebugUnitTest
```

Find the development APKs in `app/build/outputs/apk/debug/` and `helper/build/outputs/apk/debug/`. Use a separate test device or emulator. Development signing keys differ from the published keys.

Each release app checks the other app’s signing certificate. Set `AVAULT_PINNED_HELPER_SHA256` and `AVAULT_PINNED_DIALER_SHA256` to your certificate fingerprints and pass `-PstrictReleasePins=true` to require both pins. Keep private signing material outside the repository.

</details>

### Licences

The repository includes an [MIT licence](LICENSE). Many source files carry [GPL-3.0-or-later](LICENSES/GPL-3.0-or-later.txt) notices. Preserve the applicable copyright, source and licence notices for each component, including the [third-party notices](THIRD_PARTY_NOTICES.md). The top-level licence does not replace those obligations.

## Languages

<!-- README_LANGUAGES_START -->
<p align="center">
  <strong><bdi>English</bdi></strong> ·
  <a href="translations/README.es.md" lang="es"><bdi>Español</bdi></a> ·
  <a href="translations/README.fr.md" lang="fr"><bdi>Français</bdi></a> ·
  <a href="translations/README.it.md" lang="it"><bdi>Italiano</bdi></a> ·
  <a href="translations/README.de.md" lang="de"><bdi>Deutsch</bdi></a> ·
  <a href="translations/README.ar.md" lang="ar"><bdi>العربية</bdi></a> ·
  <a href="translations/README.zh.md" lang="zh"><bdi>简体中文</bdi></a> ·
  <a href="translations/README.th.md" lang="th"><bdi>ไทย</bdi></a> ·
  <a href="translations/README.tl.md" lang="tl"><bdi>Filipino</bdi></a> ·
  <a href="translations/README.vi.md" lang="vi"><bdi>Tiếng Việt</bdi></a> ·
  <a href="translations/README.ru.md" lang="ru"><bdi>Русский</bdi></a> ·
  <a href="translations/README.ja.md" lang="ja"><bdi>日本語</bdi></a> ·
  <a href="translations/README.hi.md" lang="hi"><bdi>हिन्दी</bdi></a> ·
  <a href="translations/README.pt.md" lang="pt"><bdi>Português</bdi></a> ·
  <a href="translations/README.id.md" lang="id"><bdi>Bahasa Indonesia</bdi></a> ·
  <a href="translations/README.ko.md" lang="ko"><bdi>한국어</bdi></a> ·
  <a href="translations/README.tr.md" lang="tr"><bdi>Türkçe</bdi></a> ·
  <a href="translations/README.bn.md" lang="bn"><bdi>বাংলা</bdi></a> ·
  <a href="translations/README.ur.md" lang="ur"><bdi>اردو</bdi></a> ·
  <a href="translations/README.fa.md" lang="fa"><bdi>فارسی</bdi></a>
</p>
<!-- README_LANGUAGES_END -->
