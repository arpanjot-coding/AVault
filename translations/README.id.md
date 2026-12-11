<div lang="id" dir="ltr">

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
  <a href="README.tl.md" lang="tl"><bdi>Filipino</bdi></a> ·
  <a href="README.vi.md" lang="vi"><bdi>Tiếng Việt</bdi></a> ·
  <a href="README.ru.md" lang="ru"><bdi>Русский</bdi></a> ·
  <a href="README.ja.md" lang="ja"><bdi>日本語</bdi></a> ·
  <a href="README.hi.md" lang="hi"><bdi>हिन्दी</bdi></a> ·
  <a href="README.pt.md" lang="pt"><bdi>Português</bdi></a> ·
  <strong><bdi>Bahasa Indonesia</bdi></strong> ·
  <a href="README.ko.md" lang="ko"><bdi>한국어</bdi></a> ·
  <a href="README.tr.md" lang="tr"><bdi>Türkçe</bdi></a> ·
  <a href="README.bn.md" lang="bn"><bdi>বাংলা</bdi></a> ·
  <a href="README.ur.md" lang="ur"><bdi>اردو</bdi></a> ·
  <a href="README.fa.md" lang="fa"><bdi>فارسی</bdi></a>
</p>
<!-- README_LANGUAGES_END -->
<p align="center">Tempat privat untuk percakapan Anda.</p>
<p align="center">
  <a href="https://www.humnod.com/products/avault">Situs web</a> ·
  <a href="https://www.humnod.com/products/avault#downloads">Unduh</a> ·
  <a href="../docs/SETUP.md">Penyiapan dan konfigurasi</a> ·
  <a href="../SECURITY.md">Keamanan</a>
</p>

AVault adalah perekam panggilan Android dan brankas audio terenkripsi yang gratis dan bersumber terbuka. Atur rekaman, temukan percakapan dengan cepat, dan tentukan apa yang tetap tersimpan dalam pustaka Anda.

> **Tujuan penggunaan:** riset yang sah, pendidikan, dan evaluasi dengan persetujuan pada perangkat dan percakapan yang boleh Anda rekam. AVault tidak memperoleh persetujuan atau menentukan izin hukum untuk Anda. Perangkat lunak disediakan apa adanya, tunduk pada pemberitahuan lisensi yang berlaku dan hukum yang tidak dapat dikesampingkan. Baca [penafian penggunaan, jaminan, dan tanggung jawab](../DISCLAIMER.md) sebelum menggunakannya.

**Android 11+** · [AVault 2.2.0 (49)](https://www.humnod.com/products/avault#downloads) · [AVault Helper 1.0.13 (14)](https://www.humnod.com/products/avault/helper)

<a id="a-look-inside"></a>
## Tampilan aplikasi

<p align="center">
  <img src="../docs/assets/current/recents.png" alt="AVault · Recents" width="30%">
  <img src="../docs/assets/current/call.png" alt="AVault · Call" width="30%">
  <img src="../docs/assets/current/vault.png" alt="AVault · Vault" width="30%">
</p>

<a id="contents"></a>
## Daftar isi

- [Fitur](#features)
- [Pemasangan dan penyiapan AVault Helper](#get-started)
- [Referensi konfigurasi](#configuration-reference)
- [Format enkripsi dan pengelolaan kunci](#encryption-format-and-key-management)
- [Batas privasi dan keamanan](#privacy-accurately-described)
- [Membangun dari kode sumber](#build-from-source)
- [Pemecahan masalah](#troubleshooting)
- [Penggunaan bertanggung jawab, jaminan, dan tanggung jawab](#responsible-use-warranty-and-liability)
- [Catatan lisensi](#licensing-notes)

<a id="features"></a>
## Fitur

<!-- APP_FEATURES_START -->
- **Bahasa.** Antarmuka dan notifikasi dalam 20 bahasa.
- **Mulai merekam secara manual.** Ketuk Mulai di notifikasi AVault selama panggilan masuk atau keluar. Panggilan yang dilewati tidak membuat rekaman.
- **Ekspor rekaman (Audio asli / MP3 / WAV).** Pilih format audio. Salinan ekspor tidak dienkripsi; rekaman tetap berada di brankas.
<!-- APP_FEATURES_END -->

- **Pustaka yang teratur.** Cari berdasarkan kontak, nomor telepon, atau aplikasi, dengan filter untuk panggilan telepon, aplikasi panggilan yang didukung, dan rekaman tersimpan.
- **Audio terenkripsi.** Saat diaktifkan, AES-256-GCM mengenkripsi rekaman dengan kunci yang dikelola Android Keystore. Dukungan perangkat keras bergantung pada perangkat.
- **Kunci aplikasi.** Lindungi akses dengan PIN khusus atau autentikasi biometrik/perangkat yang didukung. Atur penguncian otomatis dan privasi layar.
- **Aturan penyimpanan Anda.** Pilih periode hapus otomatis atau biarkan tetap nonaktif. Penanda mengecualikan rekaman dari pembersihan otomatis.
- **Pemutaran dan berbagi.** Dengarkan di dalam aplikasi atau bagikan salinan audio ke aplikasi lain melalui tindakan Anda sendiri.
- **Antarmuka yang dirancang dengan saksama.** Pustaka yang mudah dibaca, pengaturan berkelompok, dan dukungan untuk preferensi warna terang, gelap, dan dinamis yang sudah tersedia.
- **Potret pada ponsel.** Pustaka, pengaturan, penyiapan, dan layar kunci tetap tegak saat ponsel diputar. Dialog penghapusan rekaman menggunakan orientasi yang sama.

<a id="get-started"></a>
## Mulai

1. Instal [AVault](https://www.humnod.com/products/avault#downloads) dari HumNod dan jadikan sebagai aplikasi telepon default. Sebelum menelepon, periksa pengaturan perekaman otomatis dan minta persetujuan semua peserta.
2. Untuk merekam, instal juga [AVault Helper](https://www.humnod.com/products/avault/helper) dari HumNod di ponsel yang sama. Ikuti petunjuk penyandingan melalui Wi-Fi atau USB. Rekaman panggilan dari aplikasi lain hanya muncul di brankas. Perekaman audio bergantung pada perangkat dan aplikasi, jadi lakukan uji coba dengan persetujuan semua peserta.

[Wi-Fi / USB](../docs/SETUP.md#connect-avault-helper) · [AVault Helper · VoIP](../docs/SETUP.md#calls-in-other-apps)

<a id="updating-an-existing-vault"></a>
### Memperbarui brankas yang ada

Pasang APK yang kompatibel di atas pemasangan saat ini. Pertahankan data aplikasi dan kunci penandatanganan yang ada. Menghapus aplikasi, mengosongkan penyimpanan, atau kehilangan akses Keystore dapat membuat rekaman terenkripsi tidak dapat dipulihkan. PIN aplikasi bukan kunci pemulihan mandiri untuk kunci enkripsi audio.

<a id="configuration-reference"></a>
## Referensi konfigurasi

Pengaturan dikelompokkan berdasarkan tugas agar aturan perekaman dan kontrol privasi lebih mudah ditemukan.

<a id="recording"></a>
### Perekaman

- Nonaktifkan perekaman otomatis untuk panggilan masuk dan keluar agar aplikasi menunggu ketukan pada **Start (Mulai)** di notifikasi AVault. Perekaman dimulai saat diketuk dan disimpan saat panggilan berakhir. Panggilan yang dilewati tidak menghasilkan rekaman.
- Atur perekaman otomatis panggilan masuk dan keluar secara terpisah.
- Sertakan atau kecualikan penelepon anonim, panggilan lintas negara, dan kontak tertentu jika mode yang dipilih menyediakan informasi yang diperlukan.
- Aktifkan perekaman panggilan pihak ketiga hanya setelah menguji aplikasi panggilan tersebut. Integrasi dengan Android Telecom tidak menjamin bahwa kedua arah audio dapat direkam.
- Pilih notifikasi setelah panggilan, getaran, format keluaran, dan preferensi perekaman lainnya.

Identitas penelepon dapat terlambat atau tidak tersedia. Filter bergantung pada informasi yang disediakan Android dan aplikasi panggilan; filter bukan mekanisme kepatuhan hukum.

<a id="audio"></a>
### Audio

Mesin perekaman menyediakan enkoder Opus dan keluarga AAC, bergantung pada codec yang disediakan perangkat. Pilih sumber, codec, bitrate, dan konfigurasi kanal yang didukung. Bitrate lebih rendah mengurangi ukuran berkas, tetapi dapat menurunkan kualitas atau berperilaku berbeda antar-enkoder. Perekaman kanal terpisah bergantung pada jalur pengambilan audio dan codec yang dipilih.

Ubah satu pengaturan audio setiap kali dan periksa rekaman singkat yang diizinkan sebelum sesi lebih panjang. Satu sisi tanpa suara adalah masalah kompatibilitas yang perlu diselidiki, bukan bukti keberhasilan perekaman dua arah.

<a id="privacy"></a>
### Privasi

- Aktifkan kunci aplikasi dan atur PIN khusus empat digit.
- Pilih autentikasi biometrik/perangkat yang didukung dan batas waktu kunci otomatis.
- Aktifkan enkripsi rekaman serta opsi privasi layar/aplikasi terbaru.
- Tinjau opsi koneksi AVault Helper dan berikan hanya izin yang dibutuhkan konfigurasi Anda.

PIN aplikasi dan biometrik merupakan metode akses alternatif; AVault tidak mewajibkan keduanya sebagai autentikasi multifaktor. PIN membatasi antarmuka, bukan menurunkan kunci perekaman.

<a id="storage"></a>
### Penyimpanan

Hapus otomatis bersifat opsional. Periode penyimpanan yang tersedia adalah **7, 14, 30, 60, 90, 180, dan 365 hari**. Rekaman bertanda dikecualikan dari pembersihan otomatis, baik hapus otomatis sedang aktif maupun tidak. Penanda tidak mencegah penghapusan manual atau melindungi dari kehilangan data perangkat/aplikasi.

Pembersihan dapat berjalan saat aplikasi dimulai dan melalui tindakan dalam pengaturan. Jangan anggap periode yang dipilih sebagai tenggat penghapusan waktu nyata yang dijamin. Penghapusan merupakan penghapusan berkas biasa, bukan sanitasi penyimpanan flash yang tersertifikasi.

<a id="appearance-and-advanced"></a>
### Tampilan dan Lanjutan

Pilih warna terang, gelap, sistem, atau dinamis yang didukung melalui kontrol tampilan. Pengaturan lanjutan berisi fungsi diagnostik dan informasi proyek. Log diagnostik dapat memuat detail sensitif: periksa dan samarkan sebelum membagikan laporan.

<a id="encryption-format-and-key-management"></a>
## Format enkripsi dan pengelolaan kunci

Format `.vault` saat ini diimplementasikan oleh [VaultEncryptionManager](../app/src/main/java/io/avault/dialer/system/security/VaultEncryptionManager.kt):

- **Byte 0–7:** header ASCII delapan byte `AVAULT01`.
- **Byte 8–19:** vektor inisialisasi acak 12 byte.
- **Byte lainnya:** teks sandi AES-GCM diikuti tag autentikasi 128 bit.
- **Sandi:** `AES/GCM/NoPadding`, dengan kunci AES 256 bit.
- **Penyedia kunci:** `AndroidKeyStore`, alias `AVaultMasterEncryptionKey`.

Kegagalan autentikasi dilaporkan oleh implementasi kriptografi. Ekstensi nama berkas atau header yang dikenal saja tidak membuktikan berkas valid atau dapat didekripsi. Berkas `.vault` bukan cadangan portabel berpassword; dekripsi memerlukan kunci Keystore perangkat/aplikasi terkait.

Aplikasi tidak mewajibkan atau mengesahkan StrongBox secara mandiri. Dukungan perangkat keras bergantung pada perangkat. Aplikasi tidak menjanjikan perlindungan dari OS yang disusupi, proses aplikasi yang disusupi, akses debug berhak istimewa, atau orang yang dapat memakai sesi yang tidak terkunci.

Hash PIN aplikasi memakai **PBKDF2-HMAC-SHA256**, salt acak 16 byte, **150,000 iterasi**, dan nilai turunan 256 bit. Hash SHA-256 lama diperbarui setelah verifikasi berhasil. Upaya gagal memicu waktu tunggu yang dikelola aplikasi; ini bukan penguncian eksponensial yang diberlakukan perangkat keras. Lihat [AppLockManager](../app/src/main/java/io/avault/dialer/system/security/AppLockManager.kt).

<a id="privacy-accurately-described"></a>
## Penjelasan privasi yang akurat

Brankas melindungi audio tersimpan; ini bukan janji perlindungan dari setiap ancaman. Pemutaran mendekripsi audio ke berkas sementara dalam cache privat aplikasi. Berbagi membuat salinan terdekripsi untuk aplikasi penerima. Salinan yang dibagikan berada di luar perlindungan brankas.

Kunci aplikasi mengendalikan akses ke antarmuka AVault. Kunci enkripsinya dikelola terpisah melalui Android Keystore dan tidak diturunkan dari PIN aplikasi. Perangkat yang disusupi atau tidak terkunci dapat melemahkan perlindungan ini. Menghapus berkas tidak menjamin penghapusan forensik pada penyimpanan flash.

Baca [SECURITY.md](../SECURITY.md) untuk detail implementasi dan keterbatasan. Rekam hanya dengan izin dan persetujuan yang sesuai.

<a id="build-from-source"></a>
## Membangun dari kode sumber

Gunakan JDK 17 atau lebih baru, Android SDK Platform 37, dan alat build Android SDK standar. Stub framework tersembunyi sudah disertakan dalam repositori; tidak perlu melakukan clone tambahan.

```sh
git clone https://github.com/arpanjot-coding/AVault.git
cd AVault
```

Atur `ANDROID_HOME` ke SDK Anda, atau tambahkan jalurnya sebagai `sdk.dir` dalam berkas `local.properties` yang tidak dilacak. Gradle wrapper mengunduh versi Gradle yang dipatok dan memverifikasi checksum SHA-256 yang dikonfigurasi.

Pada macOS / Linux:

```sh
./gradlew :app:assembleDebug :helper:assembleDebug
```

Pada Windows PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug :helper:assembleDebug
```

- AVault · `app/build/outputs/apk/debug/`
- AVault Helper · `helper/build/outputs/apk/debug/`

Memperbarui pemasangan yang ada memerlukan kunci penandatanganan yang sama. Jangan hapus brankas yang ada untuk mengatasi ketidakcocokan tanda tangan: tindakan itu menghapus data aplikasi dan kunci Keystore. Build rilis resmi memerlukan kredensial penandatanganan rilis proyek; build debug lokal memakai kunci pengembangan.

<a id="troubleshooting"></a>
## Pemecahan masalah

<a id="the-phone-is-not-detected"></a>
### Ponsel tidak terdeteksi

Periksa kabel USB, sakelar proses debug USB, dan otorisasi komputer pada perangkat. `adb devices -l` harus menampilkan nomor seri yang dimaksud sebagai terhubung. Emulator luring merupakan target terpisah; pilih ponsel fisik secara eksplisit jika keduanya tercantum.

<a id="a-recording-is-silent-or-one-sided"></a>
### Rekaman tanpa suara atau hanya satu sisi

Periksa versi Android, model perangkat, aplikasi panggilan, mode deteksi, sumber pengambilan, dan codec. Coba konfigurasi lain yang didukung dan panggilan singkat dengan izin. Pembatasan Android dan aplikasi pihak ketiga dapat mencegah konfigurasi yang berfungsi.

<a id="a-recording-will-not-play"></a>
### Rekaman tidak dapat diputar

Simpan berkas asli terenkripsi. Pastikan berkas terkait dengan pemasangan dan kunci Keystore saat ini. Berkas rusak, rekaman tidak lengkap, kunci hilang, atau media tidak didukung dapat mencegah pemutaran. Jangan menghapus brankas atau mengosongkan penyimpanan aplikasi sebagai jalan pintas pemecahan masalah.

<a id="the-recording-is-missing-from-a-filter"></a>
### Rekaman tidak muncul dalam filter

Pilih All (Semua) dan hapus kueri pencarian. Saved (Tersimpan) menampilkan penanda, terlepas dari aktif atau tidaknya retensi otomatis. Periksa apakah rekaman tanpa penanda memenuhi syarat kebijakan penyimpanan yang dipilih.

<a id="an-apk-will-not-update"></a>
### APK tidak dapat diperbarui

Ketidakcocokan tanda tangan memerlukan build yang ditandatangani dengan kunci asli. Kode versi lebih tinggi tidak dapat mengganti identitas penandatanganan yang berbeda. Pertahankan aplikasi saat ini tetap terpasang selama menyelesaikan masalah build/penandatanganan.

<a id="reporting-a-bug"></a>
### Melaporkan bug

Sertakan versi AVault, versi Android, model perangkat, aplikasi panggilan, konfigurasi pengambilan/deteksi yang dipilih, dan langkah yang dapat direproduksi. Gunakan data sintetis jika memungkinkan. Jangan lampirkan rekaman asli, nomor telepon yang belum disamarkan, kredensial debug, atau materi Keystore dalam laporan publik.

Detail lebih lanjut tersedia dalam [pemecahan masalah](../docs/troubleshooting.md) dan [dukungan](../docs/SUPPORT.md).

<a id="contribute"></a>
## Berkontribusi

Laporan masalah, laporan kompatibilitas yang dapat direproduksi, dan pull request terfokus dipersilakan. Baca [CONTRIBUTING.md](../CONTRIBUTING.md) sebelum berkontribusi. Untuk masalah keamanan, gunakan [pelaporan kerentanan privat](https://github.com/arpanjot-coding/AVault/security/advisories/new) jika tersedia, alih-alih memublikasikan detail sensitif dalam laporan masalah.

<a id="responsible-use-warranty-and-liability"></a>
## Penggunaan bertanggung jawab, jaminan, dan tanggung jawab

AVault terutama disediakan untuk **riset yang sah, pendidikan, dan evaluasi dengan persetujuan**. Gunakan hanya pada perangkat, akun, dan percakapan yang boleh Anda akses dan rekam. Dapatkan persetujuan peserta dan berikan pemberitahuan yang diwajibkan sebelum merekam; aplikasi tidak melakukannya untuk Anda.

Jangan gunakan untuk penyadapan ilegal, pengawasan terselubung tanpa otorisasi hukum, pelecehan, penguntitan, akses tanpa izin, atau pengumpulan/pengungkapan rekaman secara ilegal. Label riset tidak memberikan izin untuk merekam. Anda tetap bertanggung jawab atas penerapan, izin, pilihan perekaman, penyimpanan, keamanan, dan berbagi.

Perangkat lunak dan dokumentasi disediakan apa adanya, tanpa janji kesesuaian, keakuratan, operasi tanpa gangguan, kelengkapan rekaman, kepatuhan hukum, atau keamanan dari setiap ancaman. Sejauh diizinkan hukum yang berlaku dan lisensi yang mengatur, penulis, kontributor, dan distributor menyangkal jaminan dan tanggung jawab akibat penggunaan, ketidakmampuan menggunakan, kehilangan data, pengungkapan, atau penyalahgunaan. Tidak ada pemberitahuan yang mengecualikan hak atau kewajiban yang secara hukum tidak dapat dikecualikan, atau mengubah jaminan tertulis yang tegas.

Baca [DISCLAIMER.md](../DISCLAIMER.md) selengkapnya. Pemberitahuan ini menjelaskan tujuan penggunaan dan pembagian tanggung jawab; tidak menjamin kebebasan dari tanggung jawab atau menambahkan pembatasan khusus riset pada izin lisensi sumber terbuka yang ada.

<a id="licensing-notes"></a>
## Catatan lisensi

Repositori saat ini memuat [berkas MIT LICENSE](../LICENSE), sedangkan banyak berkas sumber memiliki pemberitahuan **GPL-3.0-or-later**. Pemberitahuan yang berlaku bagi setiap berkas, lisensi dari sumber asal, dan dependensinya harus dihormati; berkas tingkat atas tidak boleh dianggap menghapus kewajiban tersebut. [Teks standar GPL v3](../LICENSES/GPL-3.0-or-later.txt) disertakan untuk melengkapi pemberitahuan sumber yang ada.

Pembaruan ini mempertahankan berkas lisensi dan pemberitahuan sumber asli. Pembaruan tidak menyelesaikan kepemilikan hak cipta atau melisensikan ulang aplikasi gabungan. Klarifikasi pengelola tentang penyajian lisensi seluruh repositori masih diperlukan sebelum menyatakan seluruh proyek berlisensi tunggal. Baik [teks referensi MIT](https://opensource.org/license/mit) maupun [teks referensi GPL v3](https://opensource.org/license/gpl-3.0) memuat ketentuan jaminan/tanggung jawab, tunduk pada hukum yang berlaku.

</div>
