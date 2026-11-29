<div lang="tl" dir="ltr">

<p align="center">
  <a href="https://arpanjot-coding.github.io/AVault/tl/">
    <img src="../docs/assets/social-card.jpg" alt="AVault — Itago ang tawag. Panatilihing iyo. Isang pribadong vault ng audio para sa Android." width="100%">
  </a>
</p>

<a id="avault"></a>
<h1 align="center">AVault</h1>
<!-- README_LANGUAGES_START -->
<p align="center">
  <a href="../README.md" lang="en"><bdi>English</bdi></a> ·
  <a href="README.es.md" lang="es"><bdi>Español</bdi></a> ·
  <a href="README.fr.md" lang="fr"><bdi>Français</bdi></a> ·
  <a href="README.it.md" lang="it"><bdi>Italiano</bdi></a> ·
  <a href="README.de.md" lang="de"><bdi>Deutsch</bdi></a> ·
  <a href="README.ar.md" lang="ar"><bdi>العربية</bdi></a> ·
  <a href="README.zh.md" lang="zh"><bdi>简体中文</bdi></a> ·
  <a href="README.th.md" lang="th"><bdi>ไทย</bdi></a> ·
  <strong><bdi>Filipino</bdi></strong> ·
  <a href="README.vi.md" lang="vi"><bdi>Tiếng Việt</bdi></a> ·
  <a href="README.ru.md" lang="ru"><bdi>Русский</bdi></a> ·
  <a href="README.ja.md" lang="ja"><bdi>日本語</bdi></a> ·
  <a href="README.hi.md" lang="hi"><bdi>हिन्दी</bdi></a> ·
  <a href="README.pt.md" lang="pt"><bdi>Português</bdi></a> ·
  <a href="README.id.md" lang="id"><bdi>Bahasa Indonesia</bdi></a> ·
  <a href="README.ko.md" lang="ko"><bdi>한국어</bdi></a> ·
  <a href="README.tr.md" lang="tr"><bdi>Türkçe</bdi></a> ·
  <a href="README.bn.md" lang="bn"><bdi>বাংলা</bdi></a> ·
  <a href="README.ur.md" lang="ur"><bdi>اردو</bdi></a> ·
  <a href="README.fa.md" lang="fa"><bdi>فارسی</bdi></a>
</p>
<!-- README_LANGUAGES_END -->
<p align="center">Isang pribadong lugar para sa mga usapan mo.</p>
<p align="center">
  <a href="https://arpanjot-coding.github.io/AVault/tl/">Website</a> ·
  <a href="https://github.com/arpanjot-coding/AVault/releases/latest">I-download</a> ·
  <a href="../docs/configuration.md">Pag-set up at configuration</a> ·
  <a href="../SECURITY.md">Seguridad</a>
</p>

Ang AVault ay isang libre at bukas ang source code na pang-record ng tawag sa Android at naka-encrypt na vault ng audio. Ayusin ang mga recording, mabilis na hanapin ang isang usapan, at piliin kung ano ang mananatili sa aklatan mo.

> **Layuning paggamit:** legal na pananaliksik, edukasyon at pagsusuring may pahintulot sa mga device at usapang awtorisado kang i-record. Hindi kumukuha ng pahintulot o nagpapasya sa legal na karapatan para sa iyo ang AVault. Ibinibigay ang software ayon sa kasalukuyang kalagayan, alinsunod sa naaangkop na mga abiso ng lisensya at batas na hindi maaaring isantabi. Basahin ang [pagtatatwa tungkol sa paggamit, garantiya at pananagutan](../DISCLAIMER.md) bago gamitin.

Gumagamit ang app ng **Shizuku** para ma-access ang sistema nang walang root. Mai-install ito sa **Android 11 (API 30) pataas**; nakasalalay ang suporta sa pag-record sa phone, bersyon ng Android, pinagmulan ng audio at app sa pagtawag. Gumawa ng pansubok na recording bago umasa sa iyong setup.

<a id="a-look-inside"></a>
## Silip sa loob

<p align="center">
  <img src="../docs/assets/library.webp" alt="Aklatan ng AVault na may mga halimbawang recording, paghahanap, filter at bookmark" width="29%">
  &nbsp;
  <img src="../docs/assets/lock.webp" alt="Screen ng PIN lock ng AVault" width="29%">
  &nbsp;
  <img src="../docs/assets/settings.webp" alt="Mga setting ng AVault na nakagrupo ayon sa kategorya" width="29%">
</p>
<p align="center"><sub>Mga aktuwal na screen ng Android app. Halimbawang datos lamang ang mga contact at recording.</sub></p>

<a id="contents"></a>
## Mga nilalaman

- [Mga tampok](#features)
- [Pag-install at pag-set up ng Shizuku](#get-started)
- [Sanggunian sa configuration](#configuration-reference)
- [Paano gumagana ang application](#how-the-application-works)
- [Format ng pag-encrypt at pamamahala ng key](#encryption-format-and-key-management)
- [Saklaw ng pagkapribado at seguridad](#privacy-accurately-described)
- [Buuin mula sa source code](#build-from-source)
- [Paglutas ng problema](#troubleshooting)
- [Pagpapatunay at pagiging tugma](#validation-and-compatibility)
- [Website at mga salin](#website-and-product-images)
- [Responsableng paggamit, garantiya at pananagutan](#responsible-use-warranty-and-liability)
- [Mga tala sa paglilisensya](#licensing-notes)

<a id="features"></a>
## Mga tampok

<!-- APP_FEATURES_START -->
- **Wika.** Interface at mga notification sa 20 wika.
- **Manu-manong simulan ang recording.** I-tap ang Simulan sa notification ng AVault habang may papasok o papalabas na tawag. Walang recording para sa mga nilaktawang tawag.
- **I-export ang recording (Orihinal na audio / MP3 / WAV).** Pumili ng format ng audio. Hindi naka-encrypt ang ie-export na kopya; mananatili ang recording sa vault.
<!-- APP_FEATURES_END -->

- **Maayos na aklatan.** Maghanap ayon sa contact, numero ng telepono o app, na may mga filter para sa tawag sa telepono, suportadong app sa pagtawag at naka-save na recording.
- **Naka-encrypt na audio.** Kapag pinagana, ini-encrypt ng AES-256-GCM ang mga recording gamit ang mga key na pinamamahalaan ng Android Keystore. Nakasalalay sa device ang proteksiyon ng hardware.
- **Lock ng app.** Protektahan ang pag-access gamit ang hiwalay na PIN o suportadong biometric/device authentication. Itakda ang awtomatikong pag-lock at pagkapribado ng screen.
- **Sarili mong tuntunin sa pag-iimbak.** Pumili ng panahon para sa awtomatikong pagtanggal o panatilihin itong naka-off. Hindi isinasama sa awtomatikong paglilinis ang naka-bookmark na recording.
- **Pag-play at pagbabahagi.** Makinig sa loob ng app o tahasang magbahagi ng kopya ng audio sa ibang app.
- **Maingat na dinisenyong interface.** Madaling basahing aklatan, nakagrupong mga setting, at suporta sa umiiral na light, dark at dynamic na pagpili ng kulay.
- **Patayo sa mga phone.** Nananatiling patayo ang aklatan, mga setting, setup at lock screen kapag inikot ang phone. Ganoon din ang dialog ng pagtanggal ng recording.

<a id="get-started"></a>
## Magsimula

1. Mag-download ng APK mula sa [GitHub Releases](https://github.com/arpanjot-coding/AVault/releases/latest) at i-install sa phone mo.
2. I-install ang [Shizuku](https://shizuku.rikka.app/) at sundin ang [gabay sa pag-set up](https://shizuku.rikka.app/guide/setup/) para simulan ang serbisyo gamit ang wireless debugging o ADB.
3. Buksan ang AVault, basahin ang abiso sa unang paggamit at sundin ang listahan ng mga pahintulot. Pahintulutan ang AVault sa Shizuku.
4. Piliin ang tuntunin sa pag-record, pag-encrypt, lock ng app at pag-iimbak. Gumawa ng pansubok na recording at suriin ang dalawang panig ng usapan.

Maaaring kailangang simulan muli ang Shizuku matapos mag-restart ang phone. Maaaring limitahan ng ibang app sa pagtawag ang pag-record o makagawa ng audio sa isang panig lamang/walang tunog. Tingnan ang [gabay sa configuration](../docs/configuration.md) at [gabay sa paglutas ng problema](../docs/troubleshooting.md).

<a id="wireless-debugging"></a>
### Wireless debugging

Gamitin ang proseso ng pagpapares ng Shizuku sa suportadong Android device. Kumonekta sa pinagkakatiwalaang Wi-Fi, paganahin ang Developer options at Wireless debugging, at sundin ang mga tagubilin ng Shizuku sa pagpapares. Simulan ang serbisyo at pahintulutan ang AVault kapag hiniling. Huwag ilathala ang pairing code o detalye ng debugging connection.

<a id="usb--adb"></a>
### USB / ADB

Paganahin ang USB debugging at aprubahan ang computer sa phone. Tiyaking inililista ng ADB ang nilalayong device bilang `device`, hindi `unauthorized` o `offline`:

```sh
adb devices -l
```

Pagkatapos i-install ang Shizuku, ito ang USB startup command na nasa dokumentasyon nito:

```sh
adb shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh
```

Gamitin ang kasalukuyang tagubilin sa Shizuku app kung iba ang startup path. Ang pahintulot ay nananatiling pasya sa mismong device. Kapag maraming nakakabit na device, gamitin ang `adb -s DEVICE_SERIAL ...` sa pag-install at pag-diagnose.

<a id="updating-an-existing-vault"></a>
### Pag-update ng umiiral na vault

Mag-install ng tugmang APK sa ibabaw ng kasalukuyang installation. Panatilihin ang umiiral na datos ng app at signing key. Ang pag-uninstall, pag-clear ng storage o pagkawala ng access sa Keystore ay maaaring magpawala ng kakayahang ibalik ang naka-encrypt na recording. Ang PIN ng app ay hindi hiwalay na recovery key para sa key ng pag-encrypt ng audio.

<a id="configuration-reference"></a>
## Sanggunian sa configuration

Nakagrupo ayon sa gawain ang mga setting para mas madaling mahanap ang tuntunin sa pag-record at kontrol sa pagkapribado.

<a id="recording"></a>
### Pag-record

- Piliin ang suportadong paraan ng pagtukoy sa tawag. Magkaiba ang kinakailangang pahintulot ng InCallService at pagtukoy sa estado ng phone.
- I-off ang awtomatikong pag-record para sa papasok at palabas na tawag upang maghintay ng pag-tap sa **Start (Simulan)** sa abiso ng AVault. Nagsisimula ang recording sa pag-tap at nase-save sa pagwawakas ng tawag. Walang recording ang mga nilaktawang tawag.
- Hiwalay na itakda ang awtomatikong pag-record ng papasok at palabas na tawag.
- Isama o ibukod ang di-kilalang tumatawag, tawag sa ibang bansa at piniling contact kung naibibigay ng napiling mode ang kinakailangang impormasyon.
- Paganahin lamang ang pagkuha ng tawag mula sa ibang app matapos subukan ang mismong app sa pagtawag. Hindi ginagarantiya ng integrasyon sa Android Telecom ang pagkuha ng audio sa dalawang direksiyon.
- Piliin ang abiso pagkatapos ng tawag, pag-vibrate, format ng output at iba pang setting sa pag-record.

Maaaring mahuli o hindi makuha ang pagkakakilanlan ng tumatawag. Nakasalalay ang mga filter sa impormasyong ibinibigay ng Android at app sa pagtawag; hindi ito mekanismo ng legal na pagsunod.

<a id="audio"></a>
### Audio

Nagbibigay ang recording engine ng Opus at mga encoder na kabilang sa AAC, depende sa codec na inilalantad ng device. Pumili ng suportadong source, codec, bitrate at configuration ng channel. Pinapaliit ng mababang bitrate ang file ngunit maaaring bumaba ang kalidad o magkaiba ang asal ng mga encoder. Nakasalalay ang magkahiwalay na channel ng pag-record sa napiling daanan ng pagkuha at codec.

Baguhin ang isang setting ng audio sa bawat pagkakataon at suriin ang isang maikli at pinahintulutang recording bago ang mas mahabang session. Ang kawalan ng tunog sa isang panig ay problema sa pagiging tugma na dapat siyasatin, hindi patunay ng matagumpay na pagkuha ng dalawang panig.

<a id="privacy"></a>
### Pagkapribado

- Paganahin ang lock ng app at itakda ang hiwalay na apat na digit na PIN.
- Piliin ang suportadong biometric/device authentication at oras bago awtomatikong mag-lock.
- Paganahin ang pag-encrypt ng recording at opsyon sa pagkapribado ng screen/recent apps.
- Suriin ang mga opsyon ng koneksiyon sa Shizuku at ibigay lamang ang pahintulot na kailangan ng configuration.

Magkapalit na paraan ng pag-access ang PIN ng app at biometrics; hindi hinihingi ng AVault ang dalawa nang sabay bilang multi-factor authentication. Nililimitahan ng PIN ang interface at hindi ginagamit para bumuo ng recording key.

<a id="storage"></a>
### Storage

Opsyonal ang awtomatikong pagtanggal. Ang mga panahong maaaring piliin ay **7, 14, 30, 60, 90, 180 at 365 araw**. Hindi isinasama sa awtomatikong paglilinis ang naka-bookmark na recording, naka-on man o hindi ang awtomatikong pagtanggal. Hindi pinipigilan ng bookmark ang manwal na pagtanggal o pagkawala ng datos ng device/app.

Maaaring tumakbo ang paglilinis sa pagsisimula ng app at sa pamamagitan ng aksiyon sa mga setting. Huwag ituring na garantisadong real-time na takdang oras ng pagtanggal ang napiling panahon. Karaniwang pag-aalis ng file lamang ang pagtanggal, hindi sertipikadong paglilinis ng flash storage.

<a id="appearance-and-advanced"></a>
### Hitsura at Advanced

Pumili ng maliwanag, madilim, ayon sa sistema o suportadong dynamic na kulay sa mga kontrol ng hitsura. May diagnostic functions at impormasyon ng proyekto sa advanced settings. Maaaring may sensitibong detalye ang diagnostic logs: siyasatin at takpan ang mga ito bago magbahagi ng ulat.

<a id="how-the-application-works"></a>
## Paano gumagana ang application

Ang AVault ay Android application na gumagamit ng Kotlin / Jetpack Compose, mga bahagi ng Material 3 at hiwalay na integrasyon sa privileged shell service.

1. **Pagtukoy sa tawag:** Iniuulat ng InCallService o phone-state receiver ang mga pagbabago sa estado ng tawag.
2. **Pagpapasya:** Inilalapat ng RecordingDecisionEngine ang itinakdang tuntunin sa pag-record at makukuhang impormasyon ng tumatawag.
3. **Pagkuha:** Pinag-uugnay ng RecordingForegroundService ang pag-record gamit ang shell service ng Shizuku at napiling daanan ng pagkuha ng audio.
4. **Pag-encode:** Gumagawa ng audio file ang napiling Android media encoder. Nakasalalay ang pag-record sa asal ng platform at app sa pagtawag.
5. **Pagtatapos:** Kapag pinagana ang pag-encrypt, sinusubukan ng serbisyo na i-encrypt ang natapos na audio file sa `.vault` container at alisin ang orihinal. Maaaring may hindi naka-encrypt na datos habang kumukuha o kapag pumalya ang pag-encrypt; hindi ito direktang naka-encrypt na streaming mula sa mikropono.
6. **Pag-index:** Permanenteng itinatago ng CallLogRepository ang index ng recording at ipinapadala ang mga update ng aklatan sa UI.
7. **Pag-play/pag-export:** Humihiling ang UI ng pansamantalang pag-decrypt para sa pag-play o tahasang pagbabahagi. Iba ang proteksiyon at haba ng pag-iral ng mga pansamantalang kopya kaysa sa naka-encrypt na orihinal.

Pangunahing bahagi ng source code:

```text
app/src/main/java/com/kitsumed/shizucallrecorder/
  data/                  Preferences, call index and recording models
  integrations/shizuku/  Binder connection and permission handling
  onboarding/            Setup and permission status
  services/              Call detection, foreground recording and shell capture
  system/security/       Keystore encryption and app lock
  system/storage/        Recording locations and shareable URIs
  ui/screens/            Library, settings, setup and lock screens
  ui/theme/              Colour and typography system
android-framework-hidden-stubs/
                         Compile-time Android framework type stubs
app/src/screenshots/     Isolated sample app for product photography
```

Tinutugunan ng hidden framework stubs ang mga reference habang nagko-compile; ang tunay na Android framework ang nagbibigay ng implementasyon habang tumatakbo. May sariling application ID ang screenshots build at hindi nito ina-update ang karaniwang vault.

<a id="encryption-format-and-key-management"></a>
## Format ng pag-encrypt at pamamahala ng key

Ipinapatupad ng [VaultEncryptionManager](../app/src/main/java/com/kitsumed/shizucallrecorder/system/security/VaultEncryptionManager.kt) ang kasalukuyang format na `.vault`:

- **Byte 0–7:** walong byte na ASCII header na `AVAULT01`.
- **Byte 8–19:** random na initialization vector na 12 byte.
- **Natitirang byte:** AES-GCM ciphertext na sinusundan ng 128-bit authentication tag nito.
- **Cipher:** `AES/GCM/NoPadding`, na may 256-bit AES key.
- **Tagapagbigay ng key:** `AndroidKeyStore`, na may alias na `AVaultMasterEncryptionKey`.

Iniuulat ng cryptographic implementation ang pagkabigo sa authentication. Hindi sapat ang extension o kilalang header para patunayang wasto o nade-decrypt ang file. Hindi isang naililipat na backup na may password ang `.vault` file; kailangan sa pag-decrypt ang kaugnay na Keystore key ng device/app.

Hindi hinihingi ng app ang StrongBox at hindi rin nito pinatutunayan nang hiwalay ang presensiya nito. Nakasalalay sa device ang proteksiyon ng hardware. Walang pangakong proteksiyon laban sa nakompromisong OS, nakompromisong proseso ng app, privileged debugging access o taong may kakayahang gumamit ng naka-unlock na session.

Gumagamit ang PIN hash ng app ng **PBKDF2-HMAC-SHA256**, random na 16-byte salt, **150,000 pag-ulit** at 256-bit derived value. Ina-upgrade ang lumang SHA-256 hash matapos ang matagumpay na pagpapatunay. Ang maling pagtatangka ay nagdudulot ng paghihintay na pinamamahalaan ng app; hindi ito hardware-enforced na exponential lockout. Tingnan ang [AppLockManager](../app/src/main/java/com/kitsumed/shizucallrecorder/system/security/AppLockManager.kt).

<a id="privacy-accurately-described"></a>
## Tumpak na paglalarawan ng pagkapribado

Pinoprotektahan ng vault ang nakaimbak na audio; hindi ito pangakong proteksiyon laban sa lahat ng banta. Dine-decrypt ang audio sa pansamantalang file sa pribadong cache ng app para i-play. Gumagawa ng na-decrypt na kopya para sa tatanggap na app kapag nagbabahagi. Nasa labas ng proteksiyon ng vault ang naibahaging kopya.

Kinokontrol ng lock ng app ang pag-access sa interface ng AVault. Hiwalay na pinamamahalaan sa Android Keystore ang encryption key nito at hindi ito binubuo mula sa PIN. Maaaring pahinain ng nakompromiso o naka-unlock na device ang proteksiyong ito. Hindi ginagarantiya ng pagtanggal ng file ang forensic erasure sa flash storage.

Basahin ang [SECURITY.md](../SECURITY.md) para sa detalye ng implementasyon at mga limitasyon. Mag-record lamang kapag may angkop na awtorisasyon at pahintulot.

<a id="build-from-source"></a>
## Buuin mula sa source code

Gamitin ang JDK 17 pataas, Android SDK Platform 37 at karaniwang Android SDK build tools. Kasama sa repository ang hidden framework stubs; walang kailangang dagdag na clone.

```sh
git clone https://github.com/arpanjot-coding/AVault.git
cd AVault
```

Itakda ang `ANDROID_HOME` sa SDK mo, o idagdag ang path nito bilang `sdk.dir` sa hindi sinusubaybayang `local.properties` file. Dina-download ng Gradle wrapper ang nakapirming bersyon ng Gradle at pinapatunayan ang itinakdang SHA-256 checksum nito.

Sa macOS / Linux:

```sh
./gradlew assembleDebug
```

Sa Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

Isinusulat ang APK sa `app/build/outputs/apk/debug/app-debug.apk`.

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Kailangan ang parehong signing key para i-update ang umiiral na installation. Huwag i-uninstall ang umiiral na vault para lusutan ang hindi tugmang lagda: mabubura nito ang datos ng app at mga Keystore key. Kailangan ng opisyal na release build ang release signing credentials ng proyekto; gumagamit ng development key ang lokal na debug build.

<a id="troubleshooting"></a>
## Paglutas ng problema

<a id="the-phone-is-not-detected"></a>
### Hindi natutukoy ang phone

Suriin ang USB cable, switch ng USB debugging at pahintulot sa computer sa device. Dapat ipakita ng `adb devices -l` na nakakonekta ang nilalayong serial. Hiwalay na target ang offline na emulator; tahasang piliin ang pisikal na phone kapag pareho silang nakalista.

<a id="shizuku-is-not-available"></a>
### Hindi available ang Shizuku

Buksan ang Shizuku at tiyaking tumatakbo ang serbisyo. Simulan itong muli matapos mag-reboot ang device kung kailangan, saka bumalik sa AVault at pahintulutan ang koneksiyon. Nire-refresh ang katayuan ng koneksiyon sa aklatan kapag bumalik at kapag nagbago ang Binder connection.

<a id="a-recording-is-silent-or-one-sided"></a>
### Tahimik o isang panig lang ang recording

Tiyakin ang bersyon ng Android, modelo ng device, app sa pagtawag, detection mode, pinagmulan ng audio at codec. Sumubok ng ibang suportadong configuration at maikling tawag na may pahintulot. Maaaring pumigil ang limitasyon ng Android at ibang app sa pagkakaroon ng gumaganang configuration.

<a id="a-recording-will-not-play"></a>
### Hindi ma-play ang recording

Itago ang naka-encrypt na orihinal. Tiyaking para ito sa kasalukuyang installation at Keystore key. Maaaring pumigil sa pag-play ang sirang file, hindi kumpletong recording, nawawalang key o hindi suportadong media. Huwag burahin ang vault o i-clear ang storage ng app bilang mabilisang solusyon.

<a id="the-recording-is-missing-from-a-filter"></a>
### Wala ang recording sa isang filter

Piliin ang All (Lahat) at alisin ang hinahanap na salita. Ipinapakita ng Saved (Naka-save) ang mga bookmark at hiwalay ito sa pagkaka-enable ng awtomatikong pag-iimbak. Suriin kung sakop ng napiling patakaran sa pag-iimbak ang recording na walang bookmark.

<a id="an-apk-will-not-update"></a>
### Hindi mag-update ang APK

Kailangan ng build na nilagdaan gamit ang orihinal na key kung hindi tugma ang lagda. Hindi kayang palitan ng mas mataas na version code ang ibang signing identity. Panatilihing naka-install ang kasalukuyang app habang nilulutas ang problema sa build/paglagda.

<a id="reporting-a-bug"></a>
### Pag-uulat ng bug

Isama ang bersyon ng AVault, bersyon ng Android, modelo ng device, app sa pagtawag, piniling capture/detection configuration at mga hakbang na mauulit. Gumamit ng gawa-gawang datos kung maaari. Huwag maglakip ng totoong recording, hindi tinakpang numero ng telepono, debugging credentials o Keystore material sa pampublikong issue.

May dagdag na detalye sa [paglutas ng problema](../docs/troubleshooting.md) at [suporta](../docs/SUPPORT.md).

<a id="validation-and-compatibility"></a>
## Pagpapatunay at pagiging tugma

Binuo ang 2.0.1 refresh gamit ang nakapirming Gradle toolchain at ini-install sa ibabaw ng umiiral na vault sa **Samsung Galaxy A26, Android 16 / API 36**. Gumamit ng hiwalay na sample app ang manwal na pagsusuri ng UI, na sumaklaw sa PIN unlock, paghahanap ng pangalan, Saved filtering, nabigasyon ng Privacy/Storage at maliwanag/madilim na hitsura.

Sinuri ang website sa lapad ng desktop at phone, kabilang ang pagsusulat mula kanan pakaliwa at mga di-Latin na titik. Sinusuri ang mga ginawang pahina para sa kumpletong salin, gumaganang lokal na asset, canonical URL ng bawat wika, magkabalikang alternatibong link ng wika at sitemap para sa 20 wika.

Hindi pinatutunayan ng mga ito ang pagiging tugma sa lahat ng Android phone o app sa pagtawag. **Walang isinagawang pagsusuri ng pagkuha ng audio sa aktuwal na tawag sa refresh na ito.** Walang inaangking independiyenteng security audit, legal na sertipikasyon o pag-endorso ng propesyonal na kliyente. Tahasang debug-signed development build ang mada-download na APK.

<a id="website-and-product-images"></a>
## Website at mga larawan ng produkto

Ang pahina ng produkto ay static site sa `docs/`, na inilalathala sa GitHub Pages. May 20 wika na may magkakahiwalay na URL na nababasa ng mga crawler, isinaling nilalaman at metadata, at magkabalikang link ng wika. Mula kanan pakaliwa ang layout ng Arabic, Persian at Urdu. Nire-refresh ng pampublikong GitHub API ang bilang ng bituin, at may static snapshot na may petsa kapag hindi ito available.

May README sa English, Spanish, French, Italian, German, Arabic, Simplified Chinese, Thai, Filipino, Vietnamese, Russian, Japanese, Hindi, Portuguese, Indonesian, Korean, Turkish, Bengali, Urdu at Persian. Gamitin ang mga link ng wika sa itaas ng pahina. Nasa `translations/README.<language>.md` ang mga salin at naka-link sa katugmang pahina ng produkto.

I-edit ang `tools/site-template.html` at `docs/locales/*.json`, saka gumawa muli ng mga pahina gamit ang `python tools/build_website.py`. Python standard library lamang ang ginagamit; lokal ang mga asset at system font.

```sh
python -m http.server 4173 --directory docs
```

Buksan ang `http://localhost:4173`. Kasama sa metadata para sa paghahanap ang canonical URL, Open Graph / Twitter card, SoftwareApplication structured data, sitemap at robots file. Panatilihing magkatugma ang canonical origin at URL ng social image kapag nagbago ang pampublikong domain.

Para sa mauulit na pagkuha ng larawan, gumagawa ang `assembleScreenshots` ng hiwalay na sample app na may application ID na `.screenshots`. Hindi nito ina-update ang naka-install na vault at gumagamit ito ng ginawang katahimikan at kathang-isip na contact. Ilunsad ang `com.kitsumed.shizucallrecorder.screenshots.ScreenshotActivity` na may string extra na `screen` na `library`, `lock` o `settings`. Ang PIN para sa sample lamang ay `2468`. Para sa larawan ng produkto at manwal na pagsusuri ng UI ang edisyong ito, hindi para sa araw-araw na pag-record.

<a id="contribute"></a>
## Mag-ambag

Tinatanggap ang mga issue, ulat ng pagiging tugma na mauulit at nakatuong pull request. Basahin ang [CONTRIBUTING.md](../CONTRIBUTING.md) bago mag-ambag. Para sa usaping seguridad, gamitin ang [pribadong pag-uulat ng kahinaan](https://github.com/arpanjot-coding/AVault/security/advisories/new) kapag available sa halip na maglathala ng sensitibong detalye sa issue.

<a id="responsible-use-warranty-and-liability"></a>
## Responsableng paggamit, garantiya at pananagutan

Pangunahing inihaharap ang AVault para sa **legal na pananaliksik, edukasyon at pagsusuring may pahintulot**. Gamitin lamang sa mga device, account at usapang awtorisado kang i-access at i-record. Kunin ang lahat ng kinakailangang pahintulot ng mga kalahok at ibigay ang nararapat na abiso bago mag-record; hindi ito ginagawa ng app para sa iyo.

Huwag gamitin para sa ilegal na pagharang ng komunikasyon, palihim na pagmamanman nang walang legal na awtorisasyon, panggigipit, paniniktik o stalking, hindi awtorisadong pag-access o ilegal na pagkuha/paglalantad ng recording. Hindi nagbibigay ng karapatang mag-record ang pagtawag ditong pananaliksik. Pananagutan mo pa rin ang deployment, pahintulot, pagpili ng ire-record, pag-iimbak, seguridad at pagbabahagi.

Ibinibigay ang software at dokumentasyon ayon sa kasalukuyang kalagayan, nang walang pangakong kaangkupan, katumpakan, tuloy-tuloy na operasyon, kumpletong recording, legal na pagsunod o seguridad laban sa lahat ng banta. Sa lawak na pinapayagan ng naaangkop na batas at mga lisensya, itinatatwa ng mga may-akda, nag-ambag at tagapamahagi ang garantiya at pananagutang dulot ng paggamit, kawalan ng kakayahang gumamit, pagkawala ng datos, paglalantad o maling paggamit. Walang abisong nag-aalis ng mga karapatan o pananagutang hindi legal na maibubukod, o nagbabago ng tahasang nakasulat na garantiya.

Basahin ang buong [DISCLAIMER.md](../DISCLAIMER.md). Inilalarawan ng mga abiso ang layuning paggamit at paghahati ng responsibilidad; hindi nito ginagarantiya ang kaligtasan sa pananagutan o nagdaragdag ng limitasyong para lang sa pananaliksik sa umiiral na mga pahintulot ng open-source na lisensya.

<a id="licensing-notes"></a>
## Mga tala sa paglilisensya

May [MIT LICENSE file](../LICENSE) ang repository sa kasalukuyan, samantalang may **GPL-3.0-or-later** na abiso sa maraming source file. Dapat sundin ang abisong naaangkop sa file, lisensya ng pinagmulan at mga dependency nito; hindi dapat unawaing inaalis ng file sa pinakamataas na antas ang mga obligasyong iyon. Kasama ang [karaniwang teksto ng GPL v3](../LICENSES/GPL-3.0-or-later.txt) para samahan ang umiiral na abiso sa source code.

Pinananatili ng refresh na ito ang orihinal na lisensya at mga abiso sa source code. Hindi nito nilulutas ang pagmamay-ari ng copyright o muling nililisensyahan ang pinagsamang application. Kailangan pa ring linawin ng maintainer ang paglalahad ng lisensya sa buong repository bago ilarawan ang buong proyekto sa iisang lisensya. Parehong may probisyon sa garantiya/pananagutan ang [sangguniang teksto ng MIT](https://opensource.org/license/mit) at [sangguniang teksto ng GPL v3](https://opensource.org/license/gpl-3.0), na saklaw ng naaangkop na batas.

</div>
