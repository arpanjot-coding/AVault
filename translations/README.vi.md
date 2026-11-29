<div lang="vi" dir="ltr">

<p align="center">
  <a href="https://arpanjot-coding.github.io/AVault/vi/">
    <img src="../docs/assets/social-card.jpg" alt="AVault — Giữ lại cuộc gọi. Giữ cho riêng bạn. Kho âm thanh riêng tư cho Android." width="100%">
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
  <a href="README.tl.md" lang="tl"><bdi>Filipino</bdi></a> ·
  <strong><bdi>Tiếng Việt</bdi></strong> ·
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
<p align="center">Không gian riêng tư cho những cuộc trò chuyện của bạn.</p>
<p align="center">
  <a href="https://arpanjot-coding.github.io/AVault/vi/">Trang web</a> ·
  <a href="https://github.com/arpanjot-coding/AVault/releases/latest">Tải xuống</a> ·
  <a href="../docs/configuration.md">Thiết lập và cấu hình</a> ·
  <a href="../SECURITY.md">Bảo mật</a>
</p>

AVault là ứng dụng ghi âm cuộc gọi và kho âm thanh mã hóa miễn phí, mã nguồn mở cho Android. Sắp xếp bản ghi, nhanh chóng tìm lại cuộc trò chuyện và tự chọn nội dung được giữ trong thư viện.

> **Mục đích sử dụng:** nghiên cứu, giáo dục và đánh giá dựa trên sự đồng ý một cách hợp pháp, trên các thiết bị và cuộc trò chuyện mà bạn được phép ghi âm. AVault không xin sự đồng ý hay xác định quyền ghi âm hợp pháp thay bạn. Phần mềm được cung cấp theo hiện trạng, tuân theo các thông báo giấy phép hiện hành và quy định pháp luật không thể loại trừ. Đọc [tuyên bố miễn trừ về sử dụng, bảo hành và trách nhiệm](../DISCLAIMER.md) trước khi dùng.

Ứng dụng dùng **Shizuku** để truy cập hệ thống mà không cần root. Có thể cài trên **Android 11 (API 30) trở lên**; khả năng ghi âm phụ thuộc vào điện thoại, phiên bản Android, nguồn âm thanh và ứng dụng gọi điện. Hãy ghi âm thử trước khi tin cậy vào cấu hình của bạn.

<a id="a-look-inside"></a>
## Bên trong ứng dụng

<p align="center">
  <img src="../docs/assets/library.webp" alt="Thư viện AVault với bản ghi mẫu, tìm kiếm, bộ lọc và dấu trang" width="29%">
  &nbsp;
  <img src="../docs/assets/lock.webp" alt="Màn hình khóa PIN của AVault" width="29%">
  &nbsp;
  <img src="../docs/assets/settings.webp" alt="Cài đặt AVault được nhóm theo danh mục" width="29%">
</p>
<p align="center"><sub>Màn hình thực tế của ứng dụng Android. Danh bạ và bản ghi là dữ liệu mẫu minh họa.</sub></p>

<a id="contents"></a>
## Mục lục

- [Tính năng](#features)
- [Cài đặt và thiết lập Shizuku](#get-started)
- [Tham khảo cấu hình](#configuration-reference)
- [Cách ứng dụng hoạt động](#how-the-application-works)
- [Định dạng mã hóa và quản lý khóa](#encryption-format-and-key-management)
- [Giới hạn về quyền riêng tư và bảo mật](#privacy-accurately-described)
- [Biên dịch từ mã nguồn](#build-from-source)
- [Khắc phục sự cố](#troubleshooting)
- [Kiểm chứng và tương thích](#validation-and-compatibility)
- [Trang web và bản dịch](#website-and-product-images)
- [Sử dụng có trách nhiệm, bảo hành và trách nhiệm pháp lý](#responsible-use-warranty-and-liability)
- [Lưu ý về giấy phép](#licensing-notes)

<a id="features"></a>
## Tính năng

<!-- APP_FEATURES_START -->
- **Ngôn ngữ.** Giao diện và thông báo bằng 20 ngôn ngữ.
- **Bắt đầu ghi âm thủ công.** Chạm Bắt đầu trong thông báo AVault khi có cuộc gọi đến hoặc đi. Cuộc gọi bị bỏ qua sẽ không tạo bản ghi.
- **Xuất bản ghi (Âm thanh gốc / MP3 / WAV).** Chọn định dạng âm thanh. Bản sao xuất ra không được mã hóa; bản ghi gốc vẫn ở trong kho.
<!-- APP_FEATURES_END -->

- **Thư viện gọn gàng.** Tìm theo liên hệ, số điện thoại hoặc ứng dụng, cùng các bộ lọc cho cuộc gọi điện thoại, ứng dụng gọi điện được hỗ trợ và bản ghi đã lưu.
- **Âm thanh mã hóa.** Khi bật, AES-256-GCM mã hóa bản ghi với khóa do Android Keystore quản lý. Khả năng bảo vệ bằng phần cứng tùy thiết bị.
- **Khóa ứng dụng.** Bảo vệ truy cập bằng PIN riêng hoặc xác thực sinh trắc học/thiết bị được hỗ trợ. Cấu hình tự động khóa và quyền riêng tư màn hình.
- **Quy tắc lưu giữ của bạn.** Chọn thời hạn tự động xóa hoặc để tính năng này tắt. Bản ghi có dấu trang được loại khỏi quá trình dọn dẹp tự động.
- **Phát và chia sẻ.** Nghe trong ứng dụng hoặc chủ động chia sẻ bản sao âm thanh với ứng dụng khác.
- **Giao diện được chăm chút.** Thư viện dễ đọc, cài đặt theo nhóm và hỗ trợ các tùy chọn sáng, tối, màu động hiện có.
- **Dọc trên điện thoại.** Thư viện, cài đặt, thiết lập và màn hình khóa giữ hướng dọc khi bạn xoay điện thoại. Hộp thoại xóa bản ghi dùng cùng hướng này.

<a id="get-started"></a>
## Bắt đầu

1. Tải APK từ [GitHub Releases](https://github.com/arpanjot-coding/AVault/releases/latest) và cài lên điện thoại.
2. Cài [Shizuku](https://shizuku.rikka.app/) và làm theo [hướng dẫn thiết lập](https://shizuku.rikka.app/guide/setup/) để khởi động dịch vụ qua gỡ lỗi không dây hoặc ADB.
3. Mở AVault, đọc thông báo lần đầu chạy và làm theo danh sách kiểm tra quyền. Cho phép AVault trong Shizuku.
4. Chọn quy tắc ghi âm, mã hóa, khóa ứng dụng và cài đặt lưu giữ. Ghi âm thử và kiểm tra âm thanh của cả hai bên.

Có thể cần khởi động lại Shizuku sau khi điện thoại khởi động lại. Ứng dụng gọi điện bên thứ ba có thể hạn chế ghi âm hoặc tạo âm thanh chỉ một phía/không có tiếng. Xem [hướng dẫn cấu hình](../docs/configuration.md) và [hướng dẫn khắc phục sự cố](../docs/troubleshooting.md).

<a id="wireless-debugging"></a>
### Gỡ lỗi không dây

Dùng quy trình ghép nối của Shizuku trên thiết bị Android được hỗ trợ. Kết nối Wi-Fi đáng tin cậy, bật Tùy chọn nhà phát triển và Gỡ lỗi không dây, rồi làm theo hướng dẫn ghép nối trong Shizuku. Khởi động dịch vụ và cho phép AVault khi được hỏi. Không công khai mã ghép nối hay chi tiết kết nối gỡ lỗi.

<a id="usb--adb"></a>
### USB / ADB

Bật gỡ lỗi USB và chấp thuận máy tính trên điện thoại. Xác nhận ADB liệt kê thiết bị cần dùng là `device`, không phải `unauthorized` hay `offline`:

```sh
adb devices -l
```

Sau khi cài Shizuku, lệnh khởi động USB trong tài liệu là:

```sh
adb shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh
```

Dùng hướng dẫn hiện tại trong ứng dụng Shizuku nếu đường dẫn khởi động khác. Việc cấp phép vẫn do người dùng quyết định trên thiết bị. Khi kết nối nhiều thiết bị, dùng `adb -s DEVICE_SERIAL ...` để cài đặt và chẩn đoán.

<a id="updating-an-existing-vault"></a>
### Cập nhật kho hiện có

Cài APK tương thích đè lên bản hiện tại. Giữ nguyên dữ liệu ứng dụng và khóa ký hiện có. Gỡ cài đặt, xóa bộ nhớ hoặc mất quyền truy cập Keystore có thể khiến bản ghi mã hóa không thể khôi phục. PIN ứng dụng không phải khóa khôi phục độc lập cho khóa mã hóa âm thanh.

<a id="configuration-reference"></a>
## Tham khảo cấu hình

Cài đặt được nhóm theo tác vụ để dễ tìm quy tắc ghi âm và tùy chọn quyền riêng tư.

<a id="recording"></a>
### Ghi âm

- Chọn phương thức phát hiện cuộc gọi được hỗ trợ. InCallService và phát hiện trạng thái điện thoại có yêu cầu quyền khác nhau.
- Tắt ghi âm tự động cho cuộc gọi đến và đi để đợi thao tác chạm **Start (Bắt đầu)** trên thông báo AVault. Ghi âm bắt đầu khi chạm và được lưu khi cúp máy. Cuộc gọi bỏ qua không tạo bản ghi.
- Cấu hình ghi âm tự động cuộc gọi đến và đi riêng biệt.
- Bao gồm hoặc loại trừ người gọi ẩn danh, cuộc gọi xuyên quốc gia và liên hệ được chọn khi chế độ đang dùng cung cấp đủ thông tin.
- Chỉ bật thu âm cuộc gọi bên thứ ba sau khi thử ứng dụng gọi điện cụ thể. Tích hợp Android Telecom không đảm bảo thu được âm thanh hai chiều.
- Chọn thông báo sau cuộc gọi, rung, định dạng đầu ra và tùy chọn ghi âm khác.

Danh tính người gọi có thể đến muộn hoặc không có. Bộ lọc phụ thuộc vào thông tin Android và ứng dụng gọi điện cung cấp; đây không phải cơ chế tuân thủ pháp luật.

<a id="audio"></a>
### Âm thanh

Bộ máy ghi âm cung cấp bộ mã hóa Opus và dòng AAC, tùy codec thiết bị cho phép. Chọn nguồn, codec, tốc độ bit và cấu hình kênh được hỗ trợ. Tốc độ bit thấp giảm kích thước tệp nhưng có thể giảm chất lượng hoặc hoạt động khác nhau giữa các bộ mã hóa. Ghi âm tách kênh phụ thuộc vào đường thu âm và codec đã chọn.

Chỉ đổi một cài đặt âm thanh mỗi lần và kiểm tra bản ghi ngắn đã được cho phép trước phiên dài hơn. Im lặng ở một phía là vấn đề tương thích cần tìm hiểu, không phải bằng chứng đã thu âm hai chiều thành công.

<a id="privacy"></a>
### Quyền riêng tư

- Bật khóa ứng dụng và đặt PIN riêng gồm bốn chữ số.
- Chọn xác thực sinh trắc học/thiết bị được hỗ trợ và thời gian chờ tự động khóa.
- Bật mã hóa bản ghi và tùy chọn riêng tư cho màn hình/ứng dụng gần đây.
- Xem lại tùy chọn kết nối Shizuku và chỉ cấp quyền cần cho cấu hình.

PIN ứng dụng và sinh trắc học là các cách truy cập thay thế nhau; AVault không yêu cầu dùng cả hai như xác thực đa yếu tố. PIN chặn truy cập giao diện, không dùng để dẫn xuất khóa bản ghi.

<a id="storage"></a>
### Lưu trữ

Tự động xóa là tùy chọn. Các thời hạn lưu giữ là **7, 14, 30, 60, 90, 180 và 365 ngày**. Bản ghi có dấu trang không bị dọn dẹp tự động, dù tính năng tự động xóa đang bật hay tắt. Dấu trang không ngăn xóa thủ công hoặc bảo vệ khỏi mất dữ liệu thiết bị/ứng dụng.

Dọn dẹp có thể chạy khi ứng dụng khởi động và qua thao tác trong cài đặt. Không xem thời hạn đã chọn là hạn chót xóa theo thời gian thực được đảm bảo. Xóa chỉ là loại bỏ tệp thông thường, không phải làm sạch bộ nhớ flash được chứng nhận.

<a id="appearance-and-advanced"></a>
### Giao diện và Nâng cao

Chọn sáng, tối, theo hệ thống hoặc màu động được hỗ trợ trong phần giao diện. Cài đặt nâng cao gồm chức năng chẩn đoán và thông tin dự án. Nhật ký chẩn đoán có thể chứa chi tiết nhạy cảm: kiểm tra và che thông tin trước khi chia sẻ báo cáo.

<a id="how-the-application-works"></a>
## Cách ứng dụng hoạt động

AVault là ứng dụng Android viết bằng Kotlin / Jetpack Compose, dùng thành phần Material 3 và tích hợp riêng một dịch vụ shell đặc quyền.

1. **Phát hiện cuộc gọi:** InCallService hoặc bộ nhận trạng thái điện thoại báo thay đổi trạng thái cuộc gọi.
2. **Quyết định:** RecordingDecisionEngine áp dụng quy tắc ghi âm đã cấu hình và thông tin người gọi có sẵn.
3. **Thu âm:** RecordingForegroundService phối hợp ghi âm qua dịch vụ shell Shizuku và đường thu âm được chọn.
4. **Mã hóa âm thanh:** Bộ mã hóa đa phương tiện Android đã chọn tạo tệp âm thanh. Ghi âm tùy thuộc vào hành vi nền tảng và ứng dụng gọi điện.
5. **Hoàn tất:** Khi bật mã hóa, dịch vụ cố gắng mã hóa tệp âm thanh đã hoàn thành vào vùng chứa `.vault` và xóa bản gốc. Dữ liệu rõ có thể tồn tại lúc thu âm hoặc khi mã hóa thất bại; đây không phải truyền luồng mã hóa trực tiếp từ micrô.
6. **Lập chỉ mục:** CallLogRepository lưu bền chỉ mục bản ghi và gửi cập nhật thư viện tới UI.
7. **Phát/xuất:** UI yêu cầu giải mã tạm thời để phát hoặc chia sẻ có chủ đích. Những bản sao tạm thời có cách bảo vệ và thời gian tồn tại khác bản gốc mã hóa.

Các khu vực mã nguồn chính:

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

Các stub của framework ẩn đáp ứng tham chiếu khi biên dịch; framework Android thực cung cấp triển khai khi chạy. Bản dựng chụp màn hình có ID ứng dụng riêng và không cập nhật kho thông thường.

<a id="encryption-format-and-key-management"></a>
## Định dạng mã hóa và quản lý khóa

Định dạng `.vault` hiện tại được triển khai bởi [VaultEncryptionManager](../app/src/main/java/com/kitsumed/shizucallrecorder/system/security/VaultEncryptionManager.kt):

- **Byte 0–7:** phần đầu ASCII tám byte `AVAULT01`.
- **Byte 8–19:** vectơ khởi tạo ngẫu nhiên 12 byte.
- **Các byte còn lại:** bản mã AES-GCM theo sau bởi thẻ xác thực 128 bit.
- **Thuật toán:** `AES/GCM/NoPadding`, với khóa AES 256 bit.
- **Nhà cung cấp khóa:** `AndroidKeyStore`, bí danh `AVaultMasterEncryptionKey`.

Triển khai mật mã báo lỗi xác thực. Chỉ đuôi tệp hay phần đầu được nhận diện không chứng minh tệp hợp lệ hoặc giải mã được. Tệp `.vault` không phải bản sao lưu di động được bảo vệ bằng mật khẩu; giải mã cần khóa Keystore của thiết bị/ứng dụng liên quan.

Ứng dụng không bắt buộc hoặc tự xác thực StrongBox một cách độc lập. Bảo vệ bằng phần cứng tùy thiết bị. Không cam kết chống lại OS bị xâm nhập, tiến trình ứng dụng bị xâm nhập, quyền truy cập gỡ lỗi đặc quyền hoặc người có thể sử dụng phiên đã mở khóa.

Hàm băm PIN ứng dụng dùng **PBKDF2-HMAC-SHA256**, salt ngẫu nhiên 16 byte, **150,000 vòng lặp** và giá trị dẫn xuất 256 bit. Hàm băm SHA-256 cũ được nâng cấp sau khi xác minh thành công. Thử sai kích hoạt thời gian chờ do ứng dụng quản lý; đây không phải khóa theo cấp số nhân do phần cứng cưỡng chế. Xem [AppLockManager](../app/src/main/java/com/kitsumed/shizucallrecorder/system/security/AppLockManager.kt).

<a id="privacy-accurately-described"></a>
## Mô tả chính xác về quyền riêng tư

Kho bảo vệ âm thanh đã lưu; không cam kết bảo vệ trước mọi mối đe dọa. Khi phát, âm thanh được giải mã thành tệp tạm trong bộ nhớ đệm riêng của ứng dụng. Khi chia sẻ, bản sao đã giải mã được tạo cho ứng dụng nhận. Bản sao được chia sẻ nằm ngoài sự bảo vệ của kho.

Khóa ứng dụng kiểm soát truy cập giao diện AVault. Khóa mã hóa được quản lý riêng qua Android Keystore, không dẫn xuất từ PIN ứng dụng. Thiết bị bị xâm nhập hoặc đang mở khóa có thể làm yếu các biện pháp này. Xóa tệp không đảm bảo xóa sạch về mặt pháp chứng trên bộ nhớ flash.

Đọc [SECURITY.md](../SECURITY.md) để biết chi tiết triển khai và giới hạn. Chỉ ghi âm khi có quyền và sự đồng ý phù hợp.

<a id="build-from-source"></a>
## Biên dịch từ mã nguồn

Dùng JDK 17 trở lên, Android SDK Platform 37 và công cụ biên dịch Android SDK tiêu chuẩn. Stub của framework ẩn đã có trong kho mã; không cần clone thêm.

```sh
git clone https://github.com/arpanjot-coding/AVault.git
cd AVault
```

Đặt `ANDROID_HOME` trỏ tới SDK, hoặc thêm đường dẫn dưới tên `sdk.dir` trong tệp `local.properties` không được theo dõi phiên bản. Gradle wrapper tải phiên bản Gradle đã ghim và kiểm tra tổng kiểm SHA-256 đã cấu hình.

Trên macOS / Linux:

```sh
./gradlew assembleDebug
```

Trên Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

APK được ghi vào `app/build/outputs/apk/debug/app-debug.apk`.

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Cập nhật bản cài hiện có cần cùng khóa ký. Không gỡ kho hiện có để lách lỗi chữ ký không khớp: thao tác đó xóa dữ liệu ứng dụng và các khóa Keystore. Bản dựng phát hành chính thức cần thông tin xác thực ký phát hành của dự án; bản dựng debug cục bộ dùng khóa phát triển.

<a id="troubleshooting"></a>
## Khắc phục sự cố

<a id="the-phone-is-not-detected"></a>
### Không phát hiện điện thoại

Kiểm tra cáp USB, công tắc gỡ lỗi USB và cấp phép máy tính trên thiết bị. `adb devices -l` phải hiển thị số sê-ri cần dùng ở trạng thái kết nối. Trình giả lập ngoại tuyến là mục tiêu khác; chọn rõ điện thoại thật khi cả hai đều được liệt kê.

<a id="shizuku-is-not-available"></a>
### Shizuku không khả dụng

Mở Shizuku và xác nhận dịch vụ đang chạy. Khởi động lại sau khi thiết bị khởi động lại nếu cần, rồi trở về AVault và cho phép kết nối. Trạng thái kết nối trong thư viện được làm mới khi quay lại và khi kết nối Binder thay đổi.

<a id="a-recording-is-silent-or-one-sided"></a>
### Bản ghi im lặng hoặc chỉ có một phía

Kiểm tra phiên bản Android, mẫu thiết bị, ứng dụng gọi điện, chế độ phát hiện, nguồn thu và codec. Thử cấu hình thu khác được hỗ trợ với cuộc gọi ngắn đã được cho phép. Hạn chế của Android và ứng dụng bên thứ ba có thể khiến không có cấu hình hoạt động.

<a id="a-recording-will-not-play"></a>
### Không phát được bản ghi

Giữ bản gốc mã hóa. Xác nhận nó thuộc bản cài và khóa Keystore hiện tại. Tệp hỏng, bản ghi chưa hoàn tất, thiếu khóa hoặc phương tiện không hỗ trợ có thể ngăn phát. Không xóa kho hoặc xóa bộ nhớ ứng dụng để khắc phục nhanh.

<a id="the-recording-is-missing-from-a-filter"></a>
### Không thấy bản ghi trong bộ lọc

Chọn All (Tất cả) và xóa truy vấn tìm kiếm. Saved (Đã lưu) hiển thị dấu trang, độc lập với việc bật lưu giữ tự động. Kiểm tra xem bản ghi không có dấu trang có thuộc diện xử lý của chính sách lưu giữ đã chọn không.

<a id="an-apk-will-not-update"></a>
### APK không cập nhật được

Chữ ký không khớp cần bản dựng được ký bằng khóa gốc. Mã phiên bản cao hơn không thể thay thế danh tính ký khác. Giữ nguyên ứng dụng hiện tại trong khi giải quyết vấn đề biên dịch/ký.

<a id="reporting-a-bug"></a>
### Báo lỗi

Cung cấp phiên bản AVault, phiên bản Android, mẫu thiết bị, ứng dụng gọi điện, cấu hình thu/phát hiện đã chọn và bước tái hiện. Dùng dữ liệu tổng hợp khi có thể. Không đính kèm bản ghi thật, số điện thoại chưa che, thông tin xác thực gỡ lỗi hoặc tài liệu Keystore vào vấn đề công khai.

Xem thêm ở [khắc phục sự cố](../docs/troubleshooting.md) và [hỗ trợ](../docs/SUPPORT.md).

<a id="validation-and-compatibility"></a>
## Kiểm chứng và tương thích

Bản làm mới 2.0.1 được biên dịch bằng bộ công cụ Gradle đã ghim và cài đè kho hiện có trên **Samsung Galaxy A26, Android 16 / API 36**. Kiểm tra UI thủ công dùng ứng dụng mẫu độc lập, bao gồm mở khóa PIN, tìm tên, lọc Saved, điều hướng Quyền riêng tư/Lưu trữ và giao diện sáng/tối.

Trang web được kiểm tra ở chiều rộng máy tính và điện thoại, gồm chữ viết từ phải sang trái và không dùng bảng chữ Latin. Các trang được tạo được kiểm tra về bản dịch đầy đủ, tài nguyên cục bộ hoạt động, URL chuẩn cho từng ngôn ngữ, liên kết ngôn ngữ thay thế hai chiều và sơ đồ trang 20 ngôn ngữ.

Các kiểm tra này không chứng minh tương thích với mọi điện thoại Android hay ứng dụng gọi điện. **Không thực hiện kiểm thử thu âm cuộc gọi trực tiếp trong lần làm mới này.** Không tuyên bố có kiểm toán bảo mật độc lập, chứng nhận pháp lý hay sự tán thành của khách hàng chuyên nghiệp. APK tải xuống được ghi rõ là bản dựng phát triển ký bằng khóa debug.

<a id="website-and-product-images"></a>
## Trang web và hình ảnh sản phẩm

Trang sản phẩm là trang tĩnh trong `docs/`, xuất bản qua GitHub Pages. Có 20 ngôn ngữ với URL riêng có thể thu thập dữ liệu, nội dung và siêu dữ liệu đã dịch, cùng liên kết ngôn ngữ hai chiều. Tiếng Ả Rập, Ba Tư và Urdu dùng bố cục từ phải sang trái. GitHub API công khai cập nhật số sao, hoặc dùng ảnh chụp dữ liệu tĩnh có ngày khi API không khả dụng.

README có tiếng Anh, Tây Ban Nha, Pháp, Ý, Đức, Ả Rập, Trung giản thể, Thái, Filipino, Việt, Nga, Nhật, Hindi, Bồ Đào Nha, Indonesia, Hàn, Thổ Nhĩ Kỳ, Bengal, Urdu và Ba Tư. Dùng liên kết ngôn ngữ ở đầu trang. Bản dịch nằm trong `translations/README.<language>.md` và liên kết tới trang sản phẩm tương ứng.

Sửa `tools/site-template.html` và `docs/locales/*.json`, rồi tạo lại trang bằng `python tools/build_website.py`. Chỉ dùng thư viện chuẩn Python; tài nguyên và phông hệ thống đều cục bộ.

```sh
python -m http.server 4173 --directory docs
```

Mở `http://localhost:4173`. Siêu dữ liệu tìm kiếm gồm URL chuẩn, thẻ Open Graph / Twitter, dữ liệu có cấu trúc SoftwareApplication, sơ đồ trang và tệp robots. Giữ nguồn gốc URL chuẩn và URL ảnh mạng xã hội đồng bộ nếu tên miền công khai thay đổi.

Để chụp ảnh có thể tái tạo, `assembleScreenshots` biên dịch ứng dụng mẫu độc lập với ID `.screenshots`. Nó không cập nhật kho đã cài và dùng âm thanh im lặng được tạo cùng liên hệ giả tưởng. Khởi chạy `com.kitsumed.shizucallrecorder.screenshots.ScreenshotActivity` với extra chuỗi `screen` là `library`, `lock` hoặc `settings`. PIN chỉ dành cho mẫu là `2468`. Bản này dùng cho ảnh sản phẩm và kiểm tra UI thủ công, không dùng ghi âm hằng ngày.

<a id="contribute"></a>
## Đóng góp

Hoan nghênh báo lỗi, báo cáo tương thích có thể tái hiện và pull request tập trung. Đọc [CONTRIBUTING.md](../CONTRIBUTING.md) trước khi đóng góp. Với vấn đề bảo mật, dùng [báo cáo lỗ hổng riêng tư](https://github.com/arpanjot-coding/AVault/security/advisories/new) nếu có, thay vì công khai chi tiết nhạy cảm trong issue.

<a id="responsible-use-warranty-and-liability"></a>
## Sử dụng có trách nhiệm, bảo hành và trách nhiệm pháp lý

AVault được giới thiệu chủ yếu cho **nghiên cứu, giáo dục và đánh giá dựa trên sự đồng ý một cách hợp pháp**. Chỉ dùng trên thiết bị, tài khoản và cuộc trò chuyện mà bạn được phép truy cập và ghi âm. Xin mọi sự đồng ý cần thiết của người tham gia và thực hiện thông báo bắt buộc trước khi ghi; ứng dụng không làm thay bạn.

Không dùng để nghe lén bất hợp pháp, giám sát bí mật khi chưa được cho phép hợp pháp, quấy rối, đeo bám, truy cập trái phép hoặc thu thập/tiết lộ bản ghi bất hợp pháp. Gắn nhãn nghiên cứu không tạo ra quyền ghi âm. Bạn vẫn chịu trách nhiệm về triển khai, quyền, lựa chọn ghi âm, lưu giữ, bảo mật và chia sẻ.

Phần mềm và tài liệu được cung cấp theo hiện trạng, không cam kết về sự phù hợp, chính xác, hoạt động không gián đoạn, tính đầy đủ của bản ghi, tuân thủ pháp luật hay an toàn trước mọi đe dọa. Trong phạm vi pháp luật áp dụng và giấy phép chi phối cho phép, tác giả, người đóng góp và bên phân phối từ chối bảo hành và trách nhiệm phát sinh do sử dụng, không thể sử dụng, mất dữ liệu, tiết lộ hoặc lạm dụng. Không nội dung nào loại trừ quyền hay trách nhiệm không được pháp luật cho phép loại trừ, hoặc thay đổi bảo hành rõ ràng bằng văn bản.

Đọc toàn bộ [DISCLAIMER.md](../DISCLAIMER.md). Các thông báo mô tả mục đích sử dụng và phân định trách nhiệm; không đảm bảo miễn trách nhiệm hoặc thêm hạn chế chỉ dùng nghiên cứu vào các quyền đã cấp theo giấy phép mã nguồn mở hiện có.

<a id="licensing-notes"></a>
## Lưu ý về giấy phép

Kho mã hiện có [tệp MIT LICENSE](../LICENSE), trong khi nhiều tệp nguồn có thông báo **GPL-3.0-or-later**. Phải tôn trọng thông báo áp dụng cho mỗi tệp, giấy phép thượng nguồn và phần phụ thuộc; không nên hiểu tệp cấp cao nhất là loại bỏ nghĩa vụ đó. [Văn bản GPL v3 tiêu chuẩn](../LICENSES/GPL-3.0-or-later.txt) được đính kèm cùng các thông báo nguồn hiện có.

Lần làm mới này giữ nguyên tệp giấy phép và thông báo nguồn gốc. Không giải quyết quyền sở hữu bản quyền hay cấp lại giấy phép cho ứng dụng kết hợp. Vẫn cần người bảo trì làm rõ cách trình bày giấy phép toàn kho trước khi mô tả cả dự án dưới một giấy phép duy nhất. Cả [văn bản tham khảo MIT](https://opensource.org/license/mit) và [văn bản tham khảo GPL v3](https://opensource.org/license/gpl-3.0) đều có điều khoản bảo hành/trách nhiệm, tùy pháp luật áp dụng.

</div>
