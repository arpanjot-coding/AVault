<h1 align="center">
  <a href="https://www.humnod.com/products/avault"><img src="docs/assets/current/avault-banner.svg" width="100%" alt="AVault by HumNod"></a>
</h1>

<p align="center"><strong>An Android dialler with a private vault for your call recordings.</strong></p>

<p align="center">
  <a href="https://www.humnod.com/products/avault#downloads"><img src="docs/assets/current/get-avault.svg" width="136" height="44" alt="Download AVault"></a>&nbsp;
  <a href="https://www.humnod.com/products/avault/helper"><img src="docs/assets/current/get-helper.svg" width="136" height="44" alt="Download AVault Helper"></a>
</p>

<p align="center">
  <a href="docs/SETUP.md">Setup</a> ·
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

**Android 11 or later.** Install AVault for calls and contacts. Add Helper for recording on supported devices.

1. **Set up AVault 2.2.0 (build 49).** Choose AVault as your default Phone app to handle SIM calls and see your call history. For the dialler alone, choose **Continue without recording**.
2. **Connect Helper 1.0.13 (build 14).** Use the two direct downloads above. [Pair over Wi-Fi or USB](docs/SETUP.md#connect-avault-helper), then look for **AVault Helper connected** in Vault.
3. **Choose when to record.** In **Vault → Settings → Recording**, review the incoming and outgoing switches. Both are on by default. Choose **Start recordings manually** to decide on each call.

> Get everyone’s consent before recording and follow local rules. Make a short test call with permission and listen for both voices. Some phones and apps restrict audio capture.

## Find a recording

For a **phone call**, filter **Recents** by call type and tap **Play** beside a recorded call. For a **call from another app**, go straight to **Vault**. App recordings stay out of Recents.

In Vault, search by name, number or app. Bookmark recordings to keep them through automatic cleanup, or export a copy in the original format, MP3 or WAV.

### Calls from other apps

On Android 14 and later, Helper can use notification access to detect calls in apps such as WhatsApp, Signal and Telegram. Automatic recording of calls detected this way is off by default. [Set up detection and recording](docs/SETUP.md#calls-in-other-apps).

## Updating

- **HumNod direct downloads** — Install both APKs over your existing copies. Reopen Helper and check the connection in Vault.
- **GitHub 2.1.0** — The new app installs separately. Your recordings stay in the old app. [Export and check your audio](docs/SETUP.md#moving-from-github-210) before uninstalling it, and turn off automatic recording there to avoid duplicates.
- **Google Play** — Pairing with this Helper build is unverified. [Back up your recordings](docs/SETUP.md#switching-installation-sources) before switching sources. Uninstalling AVault removes its private recordings and encryption keys.

## Help and privacy

[Troubleshoot a connection](docs/SETUP.md#troubleshooting) · [Report an issue](https://github.com/arpanjot-coding/AVault/issues/new/choose) · [Report a security issue privately](SECURITY.md)

Keep recordings, phone numbers and pairing codes out of public reports. Exported audio is unencrypted, so store those copies somewhere private.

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
