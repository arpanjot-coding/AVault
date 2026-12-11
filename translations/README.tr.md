<div lang="tr" dir="ltr">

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
  <a href="https://www.humnod.com/products/avault">Web sitesi</a> ·
  <a href="https://www.humnod.com/products/avault#downloads">İndir</a> ·
  <a href="../docs/SETUP.md">Kurulum ve yapılandırma</a> ·
  <a href="../SECURITY.md">Güvenlik</a>
</p>

AVault, Android için ücretsiz ve açık kaynaklı bir çağrı kaydedici ve şifreli ses kasasıdır. Kayıtları düzenli tutun, bir görüşmeyi hızlıca bulun ve kitaplığınızda nelerin kalacağını seçin.

> **Kullanım amacı:** kaydetmeye yetkili olduğunuz cihazlarda ve görüşmelerde hukuka uygun araştırma, eğitim ve rızaya dayalı değerlendirme. AVault sizin yerinize rıza almaz veya yasal izniniz olup olmadığını belirlemez. Yazılım, geçerli lisans bildirimlerine ve uygulanması bertaraf edilemeyen hukuk kurallarına tabi olarak olduğu gibi sunulur. Kullanmadan önce [kullanım, garanti ve sorumluluk reddi bildirimini](../DISCLAIMER.md) okuyun.

**Android 11+** · [AVault 2.2.0 (49)](https://www.humnod.com/products/avault#downloads) · [AVault Helper 1.0.13 (14)](https://www.humnod.com/products/avault/helper)

<a id="a-look-inside"></a>
## Uygulamaya bir bakış

<p align="center">
  <img src="../docs/assets/current/recents.png" alt="AVault · Recents" width="30%">
  <img src="../docs/assets/current/call.png" alt="AVault · Call" width="30%">
  <img src="../docs/assets/current/vault.png" alt="AVault · Vault" width="30%">
</p>

<a id="contents"></a>
## İçindekiler

- [Özellikler](#features)
- [Yükleme ve AVault Helper kurulumu](#get-started)
- [Yapılandırma başvurusu](#configuration-reference)
- [Şifreleme biçimi ve anahtar yönetimi](#encryption-format-and-key-management)
- [Gizlilik ve güvenlik sınırları](#privacy-accurately-described)
- [Kaynak koddan derleme](#build-from-source)
- [Sorun giderme](#troubleshooting)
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

1. [AVault](https://www.humnod.com/products/avault#downloads)’u HumNod üzerinden yükleyin ve varsayılan telefon uygulaması olarak ayarlayın. Aramadan önce otomatik kayıt ayarlarını kontrol edin ve görüşmeye katılan herkesin onayını alın.
2. Kayıt için aynı telefona HumNod üzerinden [AVault Helper](https://www.humnod.com/products/avault/helper)’ı da yükleyin. Wi-Fi veya USB ile eşleştirme adımlarını izleyin. Diğer uygulamalardaki aramaların kayıtları yalnızca kasada görünür. Sesin kaydedilip kaydedilememesi cihaza ve uygulamaya bağlıdır. Herkesin onayını alarak önce deneme yapın.

[Wi-Fi / USB](../docs/SETUP.md#connect-avault-helper) · [AVault Helper · VoIP](../docs/SETUP.md#calls-in-other-apps)

<a id="updating-an-existing-vault"></a>
### Mevcut bir kasayı güncelleme

Geçerli yüklemenin üzerine uyumlu bir APK yükleyin. Mevcut uygulama verilerini ve imzalama anahtarını koruyun. Uygulamayı kaldırmak, depolamayı temizlemek veya Keystore erişimini kaybetmek şifreli kayıtları kurtarılamaz hâle getirebilir. Uygulamanın PIN'i, ses şifreleme anahtarı için bağımsız bir kurtarma anahtarı değildir.

<a id="configuration-reference"></a>
## Yapılandırma başvurusu

Kayıt kurallarının ve gizlilik denetimlerinin daha kolay bulunması için ayarlar göreve göre gruplanır.

<a id="recording"></a>
### Kayıt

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
- AVault Helper bağlantı seçeneklerini gözden geçirin ve yalnızca yapılandırmanızın gerektirdiği izinleri verin.

Uygulama PIN'i ve biyometri alternatif erişim yöntemleridir; AVault bunları çok faktörlü kimlik doğrulama olarak birlikte zorunlu tutmaz. PIN, kayıt anahtarını türetmek yerine arayüze erişimi denetler.

<a id="storage"></a>
### Depolama

Otomatik silme isteğe bağlıdır. Kullanılabilir saklama süreleri **7, 14, 30, 60, 90, 180 ve 365 gündür**. Yer imi eklenen kayıtlar, otomatik silme o anda etkin olsun veya olmasın, otomatik temizlemeye dahil edilmez. Yer imi, elle silmeyi önlemez veya cihaz/uygulama verilerinin kaybına karşı korumaz.

Temizleme, uygulama başlatıldığında ve ayarlardaki işlem aracılığıyla çalışabilir. Seçilen süreyi, gerçek zamanlı olarak garanti edilen bir silme son tarihi olarak değerlendirmeyin. Silme, olağan dosya kaldırma işlemidir; flash depolamanın sertifikalı veri arındırması değildir.

<a id="appearance-and-advanced"></a>
### Görünüm ve gelişmiş ayarlar

Görünüm denetimleriyle açık, koyu, sistem veya desteklenen dinamik renkleri seçin. Gelişmiş ayarlarda tanılama işlevleri ve proje bilgileri bulunur. Tanılama günlükleri hassas ayrıntılar içerebilir: rapor paylaşmadan önce bunları inceleyin ve hassas bilgileri gizleyin.

<a id="encryption-format-and-key-management"></a>
## Şifreleme biçimi ve anahtar yönetimi

Geçerli `.vault` biçimi [VaultEncryptionManager](../app/src/main/java/io/avault/dialer/system/security/VaultEncryptionManager.kt) tarafından uygulanır:

- **Bayt 0–7:** sekiz baytlık ASCII başlığı `AVAULT01`.
- **Bayt 8–19:** 12 baytlık rastgele başlatma vektörü.
- **Kalan baytlar:** AES-GCM şifreli metni ve ardından 128 bitlik kimlik doğrulama etiketi.
- **Şifreleme algoritması:** 256 bit AES anahtarıyla `AES/GCM/NoPadding`.
- **Anahtar sağlayıcısı:** `AndroidKeyStore`, takma ad `AVaultMasterEncryptionKey`.

Kimlik doğrulama hataları kriptografik uygulama tarafından bildirilir. Dosya uzantısı veya tanınan bir başlık, tek başına dosyanın geçerli ya da şifresinin çözülebilir olduğunu kanıtlamaz. `.vault` dosyası taşınabilir, parolayla korunan bir yedek değildir; şifre çözme, ilişkili cihaz/uygulama Keystore anahtarını gerektirir.

Uygulama StrongBox gerektirmez veya varlığını bağımsız olarak doğrulamaz. Donanım desteği cihaza bağlıdır. Güvenliği ihlal edilmiş bir işletim sistemine, güvenliği ihlal edilmiş uygulama sürecine, ayrıcalıklı hata ayıklama erişimine veya kilidi açık bir oturumu kullanabilen birine karşı koruma sözü vermez.

Uygulama PIN'inin özetleri, **PBKDF2-HMAC-SHA256**, rastgele 16 baytlık salt, **150,000 yineleme** ve 256 bitlik türetilmiş değer kullanır. Eski SHA-256 özetleri başarılı doğrulamadan sonra yükseltilir. Başarısız denemeler, uygulamanın yönettiği bir bekleme süresini tetikler; bu, donanım tarafından uygulanan üstel bir kilitleme değildir. [AppLockManager](../app/src/main/java/io/avault/dialer/system/security/AppLockManager.kt) bölümüne bakın.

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
./gradlew :app:assembleDebug :helper:assembleDebug
```

Windows PowerShell üzerinde:

```powershell
.\gradlew.bat :app:assembleDebug :helper:assembleDebug
```

- AVault · `app/build/outputs/apk/debug/`
- AVault Helper · `helper/build/outputs/apk/debug/`

Mevcut bir yüklemeyi güncellemek aynı imzalama anahtarını gerektirir. İmza uyuşmazlığını aşmak için mevcut kasayı kaldırmayın: bu, uygulamanın verilerini ve Keystore anahtarlarını kaldırır. Resmî sürüm derlemeleri projenin sürüm imzalama kimlik bilgilerini gerektirir; yerel hata ayıklama derlemesi bir geliştirme anahtarı kullanır.

<a id="troubleshooting"></a>
## Sorun giderme

<a id="the-phone-is-not-detected"></a>
### Telefon algılanmıyor

USB kablosunu, USB hata ayıklama anahtarını ve cihazdaki bilgisayar yetkilendirmesini kontrol edin. `adb devices -l`, hedef seri numarasını bağlı olarak göstermelidir. Çevrimdışı emülatör ayrı bir hedeftir; ikisi de listeleniyorsa fiziksel telefonu açıkça seçin.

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
