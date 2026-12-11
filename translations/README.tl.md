<div lang="tl" dir="ltr">

<a id="avault"></a>
<h1 align="center">
  <a href="https://www.humnod.com/products/avault"><img src="../docs/assets/current/avault-banner.svg" width="100%" alt="AVault · HumNod"></a>
</h1>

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
  <a href="https://www.humnod.com/products/avault">Website</a> ·
  <a href="https://www.humnod.com/products/avault#downloads">I-download</a> ·
  <a href="../docs/SETUP.md">Pag-set up at configuration</a> ·
  <a href="../SECURITY.md">Seguridad</a>
</p>

Ang AVault ay isang libre at bukas ang source code na pang-record ng tawag sa Android at naka-encrypt na vault ng audio. Ayusin ang mga recording, mabilis na hanapin ang isang usapan, at piliin kung ano ang mananatili sa aklatan mo.

> **Layuning paggamit:** legal na pananaliksik, edukasyon at pagsusuring may pahintulot sa mga device at usapang awtorisado kang i-record. Hindi kumukuha ng pahintulot o nagpapasya sa legal na karapatan para sa iyo ang AVault. Ibinibigay ang software ayon sa kasalukuyang kalagayan, alinsunod sa naaangkop na mga abiso ng lisensya at batas na hindi maaaring isantabi. Basahin ang [pagtatatwa tungkol sa paggamit, garantiya at pananagutan](../DISCLAIMER.md) bago gamitin.

**Android 11+** · [AVault 2.2.0 (49)](https://www.humnod.com/products/avault#downloads) · [AVault Helper 1.0.13 (14)](https://www.humnod.com/products/avault/helper)

<a id="a-look-inside"></a>
## Silip sa loob

<p align="center">
  <img src="../docs/assets/current/recents.png" alt="AVault · Recents" width="30%">
  <img src="../docs/assets/current/call.png" alt="AVault · Call" width="30%">
  <img src="../docs/assets/current/vault.png" alt="AVault · Vault" width="30%">
</p>

<a id="contents"></a>
## Mga nilalaman

- [Mga tampok](#features)
- [Pag-install at pag-set up ng AVault Helper](#get-started)
- [Sanggunian sa configuration](#configuration-reference)
- [Format ng pag-encrypt at pamamahala ng key](#encryption-format-and-key-management)
- [Saklaw ng pagkapribado at seguridad](#privacy-accurately-described)
- [Buuin mula sa source code](#build-from-source)
- [Paglutas ng problema](#troubleshooting)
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

1. I-install ang [AVault](https://www.humnod.com/products/avault#downloads) mula sa HumNod at itakda ito bilang default na app para sa mga tawag. Bago tumawag, suriin ang mga setting ng awtomatikong pagre-record at humingi ng pahintulot sa lahat ng kasali.
2. Para makapag-record, i-install din ang [AVault Helper](https://www.humnod.com/products/avault/helper) mula sa HumNod sa parehong telepono. Sundin ang mga hakbang sa pagpapares gamit ang Wi-Fi o USB. Sa Vault lang makikita ang mga recording ng tawag mula sa ibang app. Depende sa device at app ang pagkuha ng audio, kaya subukan muna ito nang may pahintulot.

[Wi-Fi / USB](../docs/SETUP.md#connect-avault-helper) · [AVault Helper · VoIP](../docs/SETUP.md#calls-in-other-apps)

<a id="updating-an-existing-vault"></a>
### Pag-update ng umiiral na vault

Mag-install ng tugmang APK sa ibabaw ng kasalukuyang installation. Panatilihin ang umiiral na datos ng app at signing key. Ang pag-uninstall, pag-clear ng storage o pagkawala ng access sa Keystore ay maaaring magpawala ng kakayahang ibalik ang naka-encrypt na recording. Ang PIN ng app ay hindi hiwalay na recovery key para sa key ng pag-encrypt ng audio.

<a id="configuration-reference"></a>
## Sanggunian sa configuration

Nakagrupo ayon sa gawain ang mga setting para mas madaling mahanap ang tuntunin sa pag-record at kontrol sa pagkapribado.

<a id="recording"></a>
### Pag-record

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
- Suriin ang mga opsyon ng koneksiyon sa AVault Helper at ibigay lamang ang pahintulot na kailangan ng configuration.

Magkapalit na paraan ng pag-access ang PIN ng app at biometrics; hindi hinihingi ng AVault ang dalawa nang sabay bilang multi-factor authentication. Nililimitahan ng PIN ang interface at hindi ginagamit para bumuo ng recording key.

<a id="storage"></a>
### Storage

Opsyonal ang awtomatikong pagtanggal. Ang mga panahong maaaring piliin ay **7, 14, 30, 60, 90, 180 at 365 araw**. Hindi isinasama sa awtomatikong paglilinis ang naka-bookmark na recording, naka-on man o hindi ang awtomatikong pagtanggal. Hindi pinipigilan ng bookmark ang manwal na pagtanggal o pagkawala ng datos ng device/app.

Maaaring tumakbo ang paglilinis sa pagsisimula ng app at sa pamamagitan ng aksiyon sa mga setting. Huwag ituring na garantisadong real-time na takdang oras ng pagtanggal ang napiling panahon. Karaniwang pag-aalis ng file lamang ang pagtanggal, hindi sertipikadong paglilinis ng flash storage.

<a id="appearance-and-advanced"></a>
### Hitsura at Advanced

Pumili ng maliwanag, madilim, ayon sa sistema o suportadong dynamic na kulay sa mga kontrol ng hitsura. May diagnostic functions at impormasyon ng proyekto sa advanced settings. Maaaring may sensitibong detalye ang diagnostic logs: siyasatin at takpan ang mga ito bago magbahagi ng ulat.

<a id="encryption-format-and-key-management"></a>
## Format ng pag-encrypt at pamamahala ng key

Ipinapatupad ng [VaultEncryptionManager](../app/src/main/java/io/avault/dialer/system/security/VaultEncryptionManager.kt) ang kasalukuyang format na `.vault`:

- **Byte 0–7:** walong byte na ASCII header na `AVAULT01`.
- **Byte 8–19:** random na initialization vector na 12 byte.
- **Natitirang byte:** AES-GCM ciphertext na sinusundan ng 128-bit authentication tag nito.
- **Cipher:** `AES/GCM/NoPadding`, na may 256-bit AES key.
- **Tagapagbigay ng key:** `AndroidKeyStore`, na may alias na `AVaultMasterEncryptionKey`.

Iniuulat ng cryptographic implementation ang pagkabigo sa authentication. Hindi sapat ang extension o kilalang header para patunayang wasto o nade-decrypt ang file. Hindi isang naililipat na backup na may password ang `.vault` file; kailangan sa pag-decrypt ang kaugnay na Keystore key ng device/app.

Hindi hinihingi ng app ang StrongBox at hindi rin nito pinatutunayan nang hiwalay ang presensiya nito. Nakasalalay sa device ang proteksiyon ng hardware. Walang pangakong proteksiyon laban sa nakompromisong OS, nakompromisong proseso ng app, privileged debugging access o taong may kakayahang gumamit ng naka-unlock na session.

Gumagamit ang PIN hash ng app ng **PBKDF2-HMAC-SHA256**, random na 16-byte salt, **150,000 pag-ulit** at 256-bit derived value. Ina-upgrade ang lumang SHA-256 hash matapos ang matagumpay na pagpapatunay. Ang maling pagtatangka ay nagdudulot ng paghihintay na pinamamahalaan ng app; hindi ito hardware-enforced na exponential lockout. Tingnan ang [AppLockManager](../app/src/main/java/io/avault/dialer/system/security/AppLockManager.kt).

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
./gradlew :app:assembleDebug :helper:assembleDebug
```

Sa Windows PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug :helper:assembleDebug
```

- AVault · `app/build/outputs/apk/debug/`
- AVault Helper · `helper/build/outputs/apk/debug/`

Kailangan ang parehong signing key para i-update ang umiiral na installation. Huwag i-uninstall ang umiiral na vault para lusutan ang hindi tugmang lagda: mabubura nito ang datos ng app at mga Keystore key. Kailangan ng opisyal na release build ang release signing credentials ng proyekto; gumagamit ng development key ang lokal na debug build.

<a id="troubleshooting"></a>
## Paglutas ng problema

<a id="the-phone-is-not-detected"></a>
### Hindi natutukoy ang phone

Suriin ang USB cable, switch ng USB debugging at pahintulot sa computer sa device. Dapat ipakita ng `adb devices -l` na nakakonekta ang nilalayong serial. Hiwalay na target ang offline na emulator; tahasang piliin ang pisikal na phone kapag pareho silang nakalista.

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
