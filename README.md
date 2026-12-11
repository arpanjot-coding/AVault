# AVault

Make calls, find contacts and keep recordings on your Android phone. **AVault** is the dialler and recording Vault. **AVault Helper** is an optional companion for recording on compatible devices.

[**Download AVault**](https://www.humnod.com/products/avault#downloads) · [**Get AVault Helper**](https://www.humnod.com/products/avault/helper) · [**Setup and troubleshooting**](docs/SETUP.md)

| Android 11 or later | Choose this if you want to… |
| --- | --- |
| [AVault 2.2.0 · build 49](https://www.humnod.com/products/avault#downloads) | Make and receive calls, search Recents, manage contacts or play saved audio. |
| [AVault Helper 1.0.13 · build 14](https://www.humnod.com/products/avault/helper) | Add recording support and detect compatible app calls. Install the direct AVault APK from HumNod first. |

> **Moving from GitHub 2.1.0?** AVault 2.2.0 installs alongside the old app. Your recordings stay in the old Vault. [Export and play back your files](docs/SETUP.md#moving-from-github-210) before uninstalling it. Turn off automatic recording in the old app to avoid recording twice.

**Already on HumNod 2.2.0?** Install the matching APKs over your existing apps. **Using Google Play?** This Helper release pairs with the direct HumNod build. [Protect your recordings before switching sources](docs/SETUP.md#updating-safely).

## Your phone and your Vault

<p align="center">
  <img src="docs/assets/current/recents.png" width="30%" alt="Recents with search, filters and a play button beside each recorded phone call">
  <img src="docs/assets/current/call.png" width="30%" alt="An active phone call with pause and stop recording controls above the keypad and mute buttons">
  <img src="docs/assets/current/vault.png" width="30%" alt="Vault with Helper connected, showing phone and app recordings and a bookmark">
</p>

*Screens from a test device with simulated calls.*

- **Recents** shows your phone history. Filter calls beside Search, tap a row to see actions or press Play when a recording is available.
- **Keypad** and **Contacts** let you dial a number, find a saved contact and start a call.
- **Vault** brings phone and app recordings together. Search by name, number or app. Bookmark a recording to keep it through automatic cleanup, or export a copy as original audio, MP3 or WAV.

## Set up recording

1. Open AVault and review the privacy notice. Choose AVault as your **default Phone app** to sync phone history and handle supported SIM calls. Choose **Continue without recording** if you only want the dialler.
2. For recording, allow microphone access and notifications. In **Vault → Settings → Recording**, choose manual recording or review the automatic incoming and outgoing call settings.
3. For Helper support, [pair over Wi-Fi or USB](docs/SETUP.md#connect-avault-helper). Return to **Vault** and look for **AVault Helper connected**.
4. For calls in other apps, [check the separate detection and recording controls](docs/SETUP.md#calls-in-other-apps). Saved app calls appear in **Vault** only.

Tell everyone on the call and get their consent before recording. Follow the rules that apply where you and the other participants are. Try a short call with permission and listen back. Android, the calling app and your audio setup can limit capture to one side or prevent it altogether.

[Privacy notice](https://www.humnod.com/products/avault/privacy) · [Terms](https://www.humnod.com/products/avault/terms) · [Responsible use and disclaimer](DISCLAIMER.md)

## Build and contribute

Use JDK 17, Android SDK Platform 37 and Android SDK Build Tools. Set `ANDROID_HOME` to your SDK directory or configure `sdk.dir` in a local `local.properties` file. From the repository root, run the Gradle wrapper. On Windows, replace `./gradlew` with `.\gradlew.bat`.

```sh
./gradlew :app:assembleDebug :helper:assembleDebug
./gradlew :app:testDebugUnitTest :helper:testDebugUnitTest :core-common:testDebugUnitTest
```

Find the development APKs in `app/build/outputs/apk/debug/` and `helper/build/outputs/apk/debug/`. Use a separate test device or emulator. Development signing keys differ from the published keys.

The [dialler](app/), [Helper](helper/), [shared code](core-common/) and [interface between the apps](bridge-aidl/) are in this repository. Release builds use the other app’s signing certificate fingerprint for verification. Set `AVAULT_PINNED_HELPER_SHA256` and `AVAULT_PINNED_DIALER_SHA256` for your own signing certificates and use `-PstrictReleasePins=true` to require both pins when building the pair. Keep private signing material outside the repository.

[Report an issue](https://github.com/arpanjot-coding/AVault/issues/new/choose) · [Contributing](CONTRIBUTING.md) · [Report a security issue privately](SECURITY.md)

## Licences

The repository includes an [MIT licence](LICENSE). Many source files carry [GPL-3.0-or-later](LICENSES/GPL-3.0-or-later.txt) notices. Preserve the applicable copyright, source and licence notices for each component, including the [third-party notices](THIRD_PARTY_NOTICES.md). The top-level licence does not replace those obligations. See the [disclaimer](DISCLAIMER.md) for intended use and warranty terms.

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
