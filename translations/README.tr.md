<div lang="tr" dir="ltr">

<p align="center">
  <a href="https://arpanjot-coding.github.io/AVault/tr/">
    <img src="../docs/assets/social-card.jpg" alt="AVault — Görüşmeyi saklayın. Kontrolü elinizde tutun. Android için özel bir ses kasası." width="100%">
  </a>
</p>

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
  <a href="README.tl.md" lang="tl"><bdi>Filipino</bdi></a> ·
  <a href="README.vi.md" lang="vi"><bdi>Tiếng Việt</bdi></a> ·
  <a href="README.ru.md" lang="ru"><bdi>Русский</bdi></a> ·
  <a href="README.ja.md" lang="ja"><bdi>日本語</bdi></a> ·
  <a href="README.hi.md" lang="hi"><bdi>हिन्दी</bdi></a> ·
  <a href="README.pt.md" lang="pt"><bdi>Português</bdi></a> ·
  <a href="README.id.md" lang="id"><bdi>Bahasa Indonesia</bdi></a> ·
  <a href="README.ko.md" lang="ko"><bdi>한국어</bdi></a> ·
  <strong><bdi>Türkçe</bdi></strong> ·
  <a href="README.bn.md" lang="bn"><bdi>বাংলা</bdi></a> ·
  <a href="README.ur.md" lang="ur"><bdi>اردو</bdi></a> ·
  <a href="README.fa.md" lang="fa"><bdi>فارسی</bdi></a>
</p>
<!-- README_LANGUAGES_END -->
<p align="center">Görüşmeleriniz için özel bir yer.</p>
<p align="center">
  <a href="https://arpanjot-coding.github.io/AVault/tr/">Web sitesi</a> ·
  <a href="https://github.com/arpanjot-coding/AVault/releases/latest">İndir</a> ·
  <a href="../docs/configuration.md">Kurulum ve yapılandırma</a> ·
  <a href="../SECURITY.md">Güvenlik</a>
</p>

AVault, Android için ücretsiz ve açık kaynaklı bir çağrı kaydedici ve şifreli ses kasasıdır. Kayıtları düzenli tutun, bir görüşmeyi hızlıca bulun ve kitaplığınızda nelerin kalacağını seçin.

> **Kullanım amacı:** kaydetmeye yetkili olduğunuz cihazlarda ve görüşmelerde hukuka uygun araştırma, eğitim ve rızaya dayalı değerlendirme. AVault sizin yerinize rıza almaz veya yasal izniniz olup olmadığını belirlemez. Yazılım, geçerli lisans bildirimlerine ve uygulanması bertaraf edilemeyen hukuk kurallarına tabi olarak olduğu gibi sunulur. Kullanmadan önce [kullanım, garanti ve sorumluluk reddi bildirimini](../DISCLAIMER.md) okuyun.

Uygulama, root olmadan sistem erişimi için **Shizuku** kullanır. **Android 11 (API 30) ve sonraki sürümlere** yüklenebilir; kayıt desteği telefonunuza, Android sürümüne, ses kaynağına ve arama uygulamasına bağlıdır. Kurulumunuza güvenmeden önce bir test kaydı yapın.

<a id="a-look-inside"></a>
## Uygulamaya bir bakış

<p align="center">
  <img src="../docs/assets/library.webp" alt="Örnek kayıtlar, arama, filtreler ve yer imleriyle AVault kitaplığı" width="29%">
  &nbsp;
  <img src="../docs/assets/lock.webp" alt="AVault PIN kilit ekranı" width="29%">
  &nbsp;
  <img src="../docs/assets/settings.webp" alt="Kategoriye göre gruplanmış AVault ayarları" width="29%">
</p>
<p align="center"><sub>Android uygulamasının gerçek ekranlarıdır. Kişiler ve kayıtlar açıklama amaçlı örnek verilerdir.</sub></p>

<a id="contents"></a>
## İçindekiler

- [Özellikler](#features)
- [Yükleme ve Shizuku kurulumu](#get-started)
- [Yapılandırma başvurusu](#configuration-reference)
- [Uygulama nasıl çalışır?](#how-the-application-works)
- [Şifreleme biçimi ve anahtar yönetimi](#encryption-format-and-key-management)
- [Gizlilik ve güvenlik sınırları](#privacy-accurately-described)
- [Kaynak koddan derleme](#build-from-source)
- [Sorun giderme](#troubleshooting)
- [Doğrulama ve uyumluluk](#validation-and-compatibility)
- [Web sitesi ve çeviriler](#website-and-product-images)
- [Sorumlu kullanım, garanti ve sorumluluk](#responsible-use-warranty-and-liability)
- [Lisans notları](#licensing-notes)

<a id="features"></a>
## Özellikler

<!-- APP_FEATURES_START -->
- **Dil.** Arayüz ve bildirimler 20 dilde.
- **Kayıtları elle başlat.** Gelen veya giden bir arama sırasında AVault bildirimindeki Başlat’a dokunun. Atlanan aramalar için kayıt oluşturulmaz.
- **Kaydı dışa aktar (Özgün ses / MP3 / WAV).** Bir ses biçimi seçin. Dışa aktarılan kopya şifrelenmez; kaydınız kasada kalır.
<!-- APP_FEATURES_END -->

- **Düzenli bir kitaplık.** Telefon çağrıları, desteklenen arama uygulamaları ve kaydedilmiş kayıtlar için filtrelerle kişiye, telefon numarasına veya uygulamaya göre arayın.
- **Şifreli ses.** Etkinleştirildiğinde AES-256-GCM, Android Keystore tarafından yönetilen anahtarlarla kayıtları şifreler. Donanım desteği cihaza bağlıdır.
- **Uygulama kilidi.** Erişimi ayrı bir PIN veya desteklenen biyometrik/cihaz kimlik doğrulamasıyla koruyun. Otomatik kilitlemeyi ve ekran gizliliğini yapılandırın.
- **Sizin saklama kurallarınız.** Bir otomatik silme süresi seçin veya otomatik silmeyi kapalı tutun. Yer imleri, kayıtları otomatik temizlemenin dışında bırakır.
- **Oynatma ve paylaşma.** Uygulama içinde dinleyin veya açıkça seçerek başka bir uygulamayla ses kopyası paylaşın.
- **Özenli bir arayüz.** Okunaklı kitaplık, gruplandırılmış ayarlar ve mevcut açık, koyu ve dinamik renk tercihlerinin desteği.
- **Telefonlarda dikey görünüm.** Telefonu çevirdiğinizde kitaplık, ayarlar, kurulum ve kilit ekranı dik kalır. Kayıt silme iletişim kutusu da aynı yönü kullanır.

<a id="get-started"></a>
## Başlangıç

1. [GitHub Releases](https://github.com/arpanjot-coding/AVault/releases/latest) üzerinden bir APK indirin ve telefonunuza yükleyin.
2. [Shizuku](https://shizuku.rikka.app/) uygulamasını yükleyin ve hizmeti kablosuz hata ayıklama veya ADB ile başlatmak için [kurulum kılavuzunu](https://shizuku.rikka.app/guide/setup/) izleyin.
3. AVault'u açın, ilk çalıştırma bildirimini okuyun ve izin kontrol listesini izleyin. Shizuku'da AVault'a yetki verin.
4. Kayıt kurallarınızı, şifrelemeyi, uygulama kilidini ve saklama ayarlarını seçin. Bir test kaydı yapın ve görüşmenin iki tarafını da kontrol edin.

Telefon yeniden başlatıldıktan sonra Shizuku'yu tekrar başlatmanız gerekebilir. Üçüncü taraf arama uygulamaları kaydı kısıtlayabilir veya tek taraflı/sessiz ses üretebilir. [Yapılandırma kılavuzuna](../docs/configuration.md) ve [sorun giderme kılavuzuna](../docs/troubleshooting.md) bakın.

<a id="wireless-debugging"></a>
### Kablosuz hata ayıklama

Desteklenen bir Android cihazda Shizuku'nun eşleştirme akışını kullanın. Güvenilir bir Wi-Fi ağına bağlanın, Geliştirici seçeneklerini ve Kablosuz hata ayıklamayı etkinleştirin, ardından Shizuku'daki eşleştirme talimatlarını izleyin. Hizmeti başlatın ve istendiğinde AVault'a yetki verin. Eşleştirme kodunu veya hata ayıklama bağlantısının ayrıntılarını yayımlamayın.

<a id="usb--adb"></a>
### USB / ADB

USB hata ayıklamayı etkinleştirin ve telefonda bilgisayarı onaylayın. ADB'nin hedef cihazı `unauthorized` veya `offline` yerine `device` olarak listelediğini doğrulayın:

```sh
adb devices -l
```

Shizuku yüklendikten sonra belgelenmiş USB başlatma komutu şöyledir:

```sh
adb shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh
```

Başlatma yolu farklıysa Shizuku uygulamasının güncel talimatlarını kullanın. Yetkilendirme, cihaz üzerinde verilen bir karar olmaya devam eder. Birden çok cihaz bağlıysa yükleme ve tanılama için `adb -s DEVICE_SERIAL ...` kullanın.

<a id="updating-an-existing-vault"></a>
### Mevcut bir kasayı güncelleme

Geçerli yüklemenin üzerine uyumlu bir APK yükleyin. Mevcut uygulama verilerini ve imzalama anahtarını koruyun. Uygulamayı kaldırmak, depolamayı temizlemek veya Keystore erişimini kaybetmek şifreli kayıtları kurtarılamaz hâle getirebilir. Uygulamanın PIN'i, ses şifreleme anahtarı için bağımsız bir kurtarma anahtarı değildir.

<a id="configuration-reference"></a>
## Yapılandırma başvurusu

Kayıt kurallarının ve gizlilik denetimlerinin daha kolay bulunması için ayarlar göreve göre gruplanır.

<a id="recording"></a>
### Kayıt

- Desteklenen çağrı algılama yöntemini seçin. InCallService ile telefon durumu algılamasının izin gereksinimleri farklıdır.
- AVault bildirimindeki **Başlat** düğmesine dokunmayı beklemek için gelen ve giden çağrıların otomatik kaydını kapatın. Kayıt, dokunduğunuzda başlar ve çağrı sonlandırıldığında kaydedilir. Atlanan çağrılar kayıt oluşturmaz.
- Gelen ve giden çağrıların otomatik kaydını ayrı ayrı yapılandırın.
- Seçilen mod gerekli bilgiyi sağlıyorsa anonim arayanları, uluslararası çağrıları ve seçilen kişileri dahil edin veya hariç tutun.
- Üçüncü taraf çağrı yakalamayı yalnızca ilgili arama uygulamasını test ettikten sonra etkinleştirin. Android Telecom entegrasyonu, sesin iki yönünün de yakalanabileceğini garanti etmez.
- Çağrı sonrası bildirimleri, titreşimi, çıktı biçimini ve diğer kayıt tercihlerini seçin.

Arayanın kimliği gecikebilir veya kullanılamayabilir. Filtreler Android'in ve arama uygulamasının sunduğu bilgilere bağlıdır; hukuka uygunluk sağlama mekanizması değildir.

<a id="audio"></a>
### Ses

Kayıt motoru, cihazın sunduğu codec'lere bağlı olarak Opus ve AAC ailesi kodlayıcılar sunar. Desteklenen bir kaynak, codec, bit hızı ve kanal yapılandırması seçin. Daha düşük bit hızları dosya boyutunu azaltır ancak kaliteyi düşürebilir veya farklı kodlayıcılarda farklı davranabilir. Ayrı kanallı kayıt, seçilen yakalama yoluna ve codec'e bağlıdır.

Her seferinde tek bir ses ayarını değiştirin ve daha uzun bir oturumdan önce kısa, izinli bir kaydı doğrulayın. Bir taraftaki sessizlik, incelenmesi gereken bir uyumluluk sorunudur; başarılı iki yönlü yakalamanın kanıtı değildir.

<a id="privacy"></a>
### Gizlilik

- Uygulama kilidini etkinleştirin ve ayrı, dört haneli bir PIN belirleyin.
- Desteklenen biyometrik/cihaz kimlik doğrulamasını ve otomatik kilitleme zaman aşımını seçin.
- Kayıt şifrelemeyi ve ekran/son uygulamalar gizlilik seçeneğini etkinleştirin.
- Shizuku bağlantı seçeneklerini gözden geçirin ve yalnızca yapılandırmanızın gerektirdiği izinleri verin.

Uygulama PIN'i ve biyometri alternatif erişim yöntemleridir; AVault bunları çok faktörlü kimlik doğrulama olarak birlikte zorunlu tutmaz. PIN, kayıt anahtarını türetmek yerine arayüze erişimi denetler.

<a id="storage"></a>
### Depolama

Otomatik silme isteğe bağlıdır. Kullanılabilir saklama süreleri **7, 14, 30, 60, 90, 180 ve 365 gündür**. Yer imi eklenen kayıtlar, otomatik silme o anda etkin olsun veya olmasın, otomatik temizlemeye dahil edilmez. Yer imi, elle silmeyi önlemez veya cihaz/uygulama verilerinin kaybına karşı korumaz.

Temizleme, uygulama başlatıldığında ve ayarlardaki işlem aracılığıyla çalışabilir. Seçilen süreyi, gerçek zamanlı olarak garanti edilen bir silme son tarihi olarak değerlendirmeyin. Silme, olağan dosya kaldırma işlemidir; flash depolamanın sertifikalı veri arındırması değildir.

<a id="appearance-and-advanced"></a>
### Görünüm ve gelişmiş ayarlar

Görünüm denetimleriyle açık, koyu, sistem veya desteklenen dinamik renkleri seçin. Gelişmiş ayarlarda tanılama işlevleri ve proje bilgileri bulunur. Tanılama günlükleri hassas ayrıntılar içerebilir: rapor paylaşmadan önce bunları inceleyin ve hassas bilgileri gizleyin.

<a id="how-the-application-works"></a>
## Uygulama nasıl çalışır?

AVault, Material 3 bileşenlerine ve ayrı bir ayrıcalıklı kabuk hizmeti entegrasyonuna sahip, Kotlin / Jetpack Compose ile geliştirilmiş bir Android uygulamasıdır.

1. **Çağrı algılama:** InCallService veya telefon durumu alıcısı, çağrı durumundaki değişiklikleri bildirir.
2. **Karar:** RecordingDecisionEngine, yapılandırılan kayıt kurallarını ve kullanılabilir arayan bilgilerini uygular.
3. **Yakalama:** RecordingForegroundService, Shizuku kabuk hizmeti ve seçilen ses yakalama yolu üzerinden kaydı koordine eder.
4. **Kodlama:** Seçilen Android medya kodlayıcısı bir ses dosyası üretir. Kayıt, platformun ve arama uygulamasının davranışına bağlıdır.
5. **Sonlandırma:** Şifreleme etkinse hizmet, tamamlanan ses dosyasını bir `.vault` kapsayıcısına şifrelemeyi ve orijinali kaldırmayı dener. Yakalama sırasında veya şifreleme başarısız olduğunda şifrelenmemiş veriler bulunabilir; bu, mikrofondan doğrudan şifreli akış değildir.
6. **Dizinleme:** CallLogRepository kayıt dizinini kalıcı olarak saklar ve kitaplık güncellemelerini arayüze iletir.
7. **Oynatma / dışa aktarma:** Arayüz, oynatma veya açıkça seçilen paylaşım için geçici şifre çözme ister. Bu geçici kopyaların koruması ve ömrü, şifreli orijinalden farklıdır.

Kaynak kodun başlıca bölümleri:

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

Gizli framework tür taslakları derleme zamanı başvurularını karşılar; çalışma zamanı uygulamalarını gerçek Android framework'ü sağlar. Ekran görüntüsü derlemesinin uygulama kimliği farklıdır ve normal kasayı güncellemez.

<a id="encryption-format-and-key-management"></a>
## Şifreleme biçimi ve anahtar yönetimi

Geçerli `.vault` biçimi [VaultEncryptionManager](../app/src/main/java/com/kitsumed/shizucallrecorder/system/security/VaultEncryptionManager.kt) tarafından uygulanır:

- **Bayt 0–7:** sekiz baytlık ASCII başlığı `AVAULT01`.
- **Bayt 8–19:** 12 baytlık rastgele başlatma vektörü.
- **Kalan baytlar:** AES-GCM şifreli metni ve ardından 128 bitlik kimlik doğrulama etiketi.
- **Şifreleme algoritması:** 256 bit AES anahtarıyla `AES/GCM/NoPadding`.
- **Anahtar sağlayıcısı:** `AndroidKeyStore`, takma ad `AVaultMasterEncryptionKey`.

Kimlik doğrulama hataları kriptografik uygulama tarafından bildirilir. Dosya uzantısı veya tanınan bir başlık, tek başına dosyanın geçerli ya da şifresinin çözülebilir olduğunu kanıtlamaz. `.vault` dosyası taşınabilir, parolayla korunan bir yedek değildir; şifre çözme, ilişkili cihaz/uygulama Keystore anahtarını gerektirir.

Uygulama StrongBox gerektirmez veya varlığını bağımsız olarak doğrulamaz. Donanım desteği cihaza bağlıdır. Güvenliği ihlal edilmiş bir işletim sistemine, güvenliği ihlal edilmiş uygulama sürecine, ayrıcalıklı hata ayıklama erişimine veya kilidi açık bir oturumu kullanabilen birine karşı koruma sözü vermez.

Uygulama PIN'inin özetleri, **PBKDF2-HMAC-SHA256**, rastgele 16 baytlık salt, **150,000 yineleme** ve 256 bitlik türetilmiş değer kullanır. Eski SHA-256 özetleri başarılı doğrulamadan sonra yükseltilir. Başarısız denemeler, uygulamanın yönettiği bir bekleme süresini tetikler; bu, donanım tarafından uygulanan üstel bir kilitleme değildir. [AppLockManager](../app/src/main/java/com/kitsumed/shizucallrecorder/system/security/AppLockManager.kt) bölümüne bakın.

<a id="privacy-accurately-described"></a>
## Gizliliğin doğru tanımı

Kasa, saklanan sesi korur; her tehdide karşı koruma sözü vermez. Oynatma, sesi uygulamanın özel önbelleğinde geçici bir dosyaya çözer. Paylaşma, alıcı uygulama için şifresi çözülmüş bir kopya oluşturur. Paylaşılan kopya kasanın koruması dışındadır.

Uygulama kilidi, AVault arayüzüne erişimi denetler. Şifreleme anahtarı Android Keystore üzerinden ayrı olarak yönetilir ve uygulama PIN'inizden türetilmez. Güvenliği ihlal edilmiş veya kilidi açık bir cihaz bu korumaları zayıflatabilir. Dosya silmek, flash depolamada adli yöntemlerle kurtarılamayacak biçimde silmeyi garanti etmez.

Uygulama ayrıntıları ve sınırlamalar için [SECURITY.md](../SECURITY.md) dosyasını okuyun. Yalnızca uygun izin ve rızaya sahip olduğunuzda kayıt yapın.

<a id="build-from-source"></a>
## Kaynak koddan derleme

JDK 17 veya sonraki sürümünü, Android SDK Platform 37'yi ve standart Android SDK derleme araçlarını kullanın. Gizli framework tür taslakları bu depoya dahildir; ek bir klonlama gerekmez.

```sh
git clone https://github.com/arpanjot-coding/AVault.git
cd AVault
```

`ANDROID_HOME` değişkenini SDK'nıza ayarlayın veya sürüm kontrolünde izlenmeyen bir `local.properties` dosyasına yolunu `sdk.dir` olarak ekleyin. Gradle sarmalayıcısı sabitlenmiş Gradle sürümünü indirir ve yapılandırılmış SHA-256 sağlama toplamını doğrular.

macOS / Linux üzerinde:

```sh
./gradlew assembleDebug
```

Windows PowerShell üzerinde:

```powershell
.\gradlew.bat assembleDebug
```

APK, `app/build/outputs/apk/debug/app-debug.apk` yoluna yazılır.

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Mevcut bir yüklemeyi güncellemek aynı imzalama anahtarını gerektirir. İmza uyuşmazlığını aşmak için mevcut kasayı kaldırmayın: bu, uygulamanın verilerini ve Keystore anahtarlarını kaldırır. Resmî sürüm derlemeleri projenin sürüm imzalama kimlik bilgilerini gerektirir; yerel hata ayıklama derlemesi bir geliştirme anahtarı kullanır.

<a id="troubleshooting"></a>
## Sorun giderme

<a id="the-phone-is-not-detected"></a>
### Telefon algılanmıyor

USB kablosunu, USB hata ayıklama anahtarını ve cihazdaki bilgisayar yetkilendirmesini kontrol edin. `adb devices -l`, hedef seri numarasını bağlı olarak göstermelidir. Çevrimdışı emülatör ayrı bir hedeftir; ikisi de listeleniyorsa fiziksel telefonu açıkça seçin.

<a id="shizuku-is-not-available"></a>
### Shizuku kullanılamıyor

Shizuku'yu açın ve hizmetinin çalıştığını doğrulayın. Gerekirse cihaz yeniden başlatıldıktan sonra hizmeti tekrar başlatın, ardından AVault'a dönün ve bağlantıya yetki verin. Kitaplığın bağlantı durumu, geri dönüldüğünde ve Binder bağlantısı değiştiğinde yenilenir.

<a id="a-recording-is-silent-or-one-sided"></a>
### Kayıt sessiz veya tek taraflı

Android sürümünü, cihaz modelini, arama uygulamasını, algılama modunu, yakalama kaynağını ve codec'i doğrulayın. Desteklenen başka bir yakalama yapılandırmasını ve izin alınmış kısa bir çağrıyı deneyin. Android ve üçüncü taraf uygulama kısıtlamaları çalışan bir yapılandırmayı engelleyebilir.

<a id="a-recording-will-not-play"></a>
### Kayıt oynatılamıyor

Şifreli orijinali saklayın. Geçerli yüklemeye ve Keystore anahtarına ait olduğunu doğrulayın. Bozuk dosya, tamamlanmamış kayıt, eksik anahtar veya desteklenmeyen medya oynatmayı engelleyebilir. Sorun gidermede kestirme yol olarak kasayı silmeyin veya uygulama depolamasını temizlemeyin.

<a id="the-recording-is-missing-from-a-filter"></a>
### Kayıt bir filtrede görünmüyor

Tümü'nü seçin ve arama sorgusunu temizleyin. Kaydedilenler, yer imlerini gösterir; otomatik saklamanın etkin olup olmamasından bağımsızdır. Yer imi olmayan bir kaydın seçilen saklama politikasının kapsamına girip girmediğini kontrol edin.

<a id="an-apk-will-not-update"></a>
### APK güncellenmiyor

İmza uyuşmazlığı, orijinal anahtarla imzalanmış bir derleme gerektirir. Daha yüksek sürüm kodu, farklı bir imzalama kimliğini geçersiz kılamaz. Derleme/imzalama sorununu çözerken geçerli uygulamayı yüklü tutun.

<a id="reporting-a-bug"></a>
### Hata bildirme

AVault sürümünü, Android sürümünü, cihaz modelini, arama uygulamasını, seçilen yakalama/algılama yapılandırmasını ve yeniden oluşturulabilir adımları ekleyin. Mümkün olduğunda yapay veriler kullanın. Herkese açık bir hata kaydına gerçek kayıtlar, gizlenmemiş telefon numaraları, hata ayıklama kimlik bilgileri veya Keystore verileri eklemeyin.

Daha fazla ayrıntı [sorun giderme](../docs/troubleshooting.md) ve [destek](../docs/SUPPORT.md) sayfalarındadır.

<a id="validation-and-compatibility"></a>
## Doğrulama ve uyumluluk

2.0.1 yenilemesi, sabitlenmiş Gradle araç zinciriyle derlendi ve **Samsung Galaxy A26, Android 16 / API 36** üzerinde mevcut bir kasanın üzerine yüklendi. Elle yapılan arayüz kontrollerinde yalıtılmış bir örnek uygulama kullanıldı; PIN ile kilit açma, ada göre arama, Kaydedilenler filtresi, Gizlilik/Depolama gezinmesi ve açık/koyu görünüm kontrol edildi.

Web sitesi, sağdan sola ve Latin alfabesi dışındaki yazılar dahil, masaüstü ve telefon genişliklerinde kontrol edildi. Üretilen sayfalar; eksiksiz çeviriler, çalışan yerel varlıklar, dile özel kanonik URL'ler, karşılıklı dil alternatifleri ve 20 dilli site haritası açısından kontrol edilir.

Bu kontroller her Android telefon veya arama uygulamasıyla uyumluluğu kanıtlamaz. **Bu yenileme sırasında canlı çağrı sesi yakalama testi yapılmadı.** Bağımsız güvenlik denetimi, yasal sertifikasyon veya profesyonel müşteri onayı iddia edilmez. İndirilebilir APK açıkça hata ayıklama anahtarıyla imzalanmış bir geliştirme derlemesidir.

<a id="website-and-product-images"></a>
## Web sitesi ve ürün görselleri

Ürün sayfası, `docs/` dizininde bulunan ve GitHub Pages aracılığıyla yayımlanan statik bir sitedir. Ayrı ve taranabilir URL'ler, çevrilmiş içerik ve meta veriler ve karşılıklı dil bağlantılarıyla 20 dili vardır. Arapça, Farsça ve Urduca sağdan sola düzen kullanır. Herkese açık GitHub API'si yıldız sayısını yeniler; kullanılamadığında tarihli, statik bir anlık görüntü kullanılır.

README; İngilizce, İspanyolca, Fransızca, İtalyanca, Almanca, Arapça, Basitleştirilmiş Çince, Tayca, Filipince, Vietnamca, Rusça, Japonca, Hintçe, Portekizce, Endonezce, Korece, Türkçe, Bengalce, Urduca ve Farsça olarak sunulur. Bu sayfanın üstündeki dil bağlantılarını kullanın. Çeviriler `translations/README.<language>.md` konumundadır ve ilgili ürün sayfasına bağlantı verir.

`tools/site-template.html` ve `docs/locales/*.json` dosyalarını düzenleyin, ardından sayfaları `python tools/build_website.py` ile yeniden üretin. Yalnızca Python standart kitaplığı kullanılır; varlıklar ve sistem yazı tipleri yereldir.

```sh
python -m http.server 4173 --directory docs
```

`http://localhost:4173` adresini açın. Arama meta verileri; kanonik URL, Open Graph / Twitter kartı, SoftwareApplication yapılandırılmış verileri, site haritası ve robots dosyası içerir. Herkese açık alan adı değişirse kanonik kaynağı ve sosyal görsel URL'lerini birbiriyle uyumlu tutun.

Tekrarlanabilir ürün görselleri için `assembleScreenshots`, `.screenshots` uygulama kimliğine sahip yalıtılmış bir örnek uygulama derler. Yüklü kasayı güncellemez; üretilmiş sessizlik ve kurgusal kişiler kullanır. `com.kitsumed.shizucallrecorder.screenshots.ScreenshotActivity` etkinliğini, `library`, `lock` veya `settings` değerlerinden birini taşıyan `screen` dize extrası ile başlatın. Yalnızca örnek uygulamaya ait PIN `2468` değeridir. Bu sürüm, ürün görselleri ve elle arayüz kontrolleri içindir; günlük kayıt için değildir.

<a id="contribute"></a>
## Katkıda bulunma

Hata kayıtları, yeniden oluşturulabilir uyumluluk raporları ve odaklı pull request'ler memnuniyetle karşılanır. Katkıda bulunmadan önce [CONTRIBUTING.md](../CONTRIBUTING.md) dosyasını okuyun. Güvenlik sorunu için, hassas ayrıntıları bir hata kaydında yayımlamak yerine kullanılabiliyorsa [özel güvenlik açığı bildirimini](https://github.com/arpanjot-coding/AVault/security/advisories/new) kullanın.

<a id="responsible-use-warranty-and-liability"></a>
## Sorumlu kullanım, garanti ve sorumluluk

AVault öncelikle **hukuka uygun araştırma, eğitim ve rızaya dayalı değerlendirme** için sunulur. Yalnızca erişmeye ve kaydetmeye yetkili olduğunuz cihazlarda, hesaplarda ve görüşmelerde kullanın. Kayıttan önce gereken katılımcı rızasını alın ve gerekli bildirimleri yapın; uygulama bunları sizin yerinize yapmaz.

Hukuka aykırı dinleme, yasal yetki olmadan gizli gözetim, taciz, ısrarlı takip, yetkisiz erişim veya kayıtların hukuka aykırı toplanması/ifşası için kullanmayın. Bir faaliyete araştırma adı vermek kayıt izni sağlamaz. Dağıtımınızdan, izinlerden, kayıt seçimlerinden, saklamadan, güvenlikten ve paylaşmadan siz sorumlu olmaya devam edersiniz.

Yazılım ve belgeler; amaca uygunluk, doğruluk, kesintisiz çalışma, kayıtların eksiksizliği, hukuka uygunluk veya her tehdide karşı güvenlik sözü olmadan, olduğu gibi sunulur. Geçerli hukukun ve tabi olunan lisansların izin verdiği ölçüde yazarlar, katkıda bulunanlar ve dağıtıcılar; kullanım, kullanamama, veri kaybı, ifşa veya kötüye kullanımdan doğan garanti ve sorumluluğu reddeder. Bu bildirimlerdeki hiçbir hüküm, hukuken hariç tutulamayacak hak veya sorumlulukları hariç tutmaz ya da açık yazılı bir garantiyi değiştirmez.

[DISCLAIMER.md](../DISCLAIMER.md) dosyasının tamamını okuyun. Bu bildirimler kullanım amacını açıklar ve sorumluluğu dağıtır; sorumluluktan muafiyet garantisi vermez veya mevcut açık kaynak lisanslarının verdiği haklara yalnızca araştırma amaçlı kullanım kısıtlaması eklemez.

<a id="licensing-notes"></a>
## Lisans notları

Depo şu anda bir [MIT LICENSE dosyası](../LICENSE) içerirken birçok kaynak dosyasında **GPL-3.0-or-later** bildirimleri bulunur. Her dosyanın geçerli bildirimi, üst kaynak kodunun lisansları ve bağımlılıkları gözetilmelidir; en üst düzey dosya bu yükümlülükleri ortadan kaldırıyor şeklinde okunmamalıdır. Mevcut kaynak bildirimlerine eşlik etmesi için [standart GPL v3 metni](../LICENSES/GPL-3.0-or-later.txt) eklenmiştir.

Bu yenileme, orijinal lisans dosyasını ve kaynak bildirimlerini korur. Telif hakkı sahipliğini çözmez veya birleşik uygulamayı yeniden lisanslamaz. Tüm projeyi tek bir lisans altında sunmadan önce, depo genelindeki lisans sunumu hakkında bakım sorumlusunun açıklaması hâlâ gereklidir. Hem [MIT başvuru metni](https://opensource.org/license/mit) hem de [GPL v3 başvuru metni](https://opensource.org/license/gpl-3.0), geçerli hukuka tabi garanti/sorumluluk hükümleri içerir.

</div>
