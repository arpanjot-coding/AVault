<div lang="vi" dir="ltr">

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
  <a href="https://www.humnod.com/products/avault">Trang web</a> ·
  <a href="https://www.humnod.com/products/avault#downloads">Tải xuống</a> ·
  <a href="../docs/SETUP.md">Thiết lập và cấu hình</a> ·
  <a href="../SECURITY.md">Bảo mật</a>
</p>

AVault là ứng dụng ghi âm cuộc gọi và kho âm thanh mã hóa miễn phí, mã nguồn mở cho Android. Sắp xếp bản ghi, nhanh chóng tìm lại cuộc trò chuyện và tự chọn nội dung được giữ trong thư viện.

> **Mục đích sử dụng:** nghiên cứu, giáo dục và đánh giá dựa trên sự đồng ý một cách hợp pháp, trên các thiết bị và cuộc trò chuyện mà bạn được phép ghi âm. AVault không xin sự đồng ý hay xác định quyền ghi âm hợp pháp thay bạn. Phần mềm được cung cấp theo hiện trạng, tuân theo các thông báo giấy phép hiện hành và quy định pháp luật không thể loại trừ. Đọc [tuyên bố miễn trừ về sử dụng, bảo hành và trách nhiệm](../DISCLAIMER.md) trước khi dùng.

**Android 11+** · [AVault 2.2.0 (49)](https://www.humnod.com/products/avault#downloads) · [AVault Helper 1.0.13 (14)](https://www.humnod.com/products/avault/helper)

<a id="a-look-inside"></a>
## Bên trong ứng dụng

<p align="center">
  <img src="../docs/assets/current/recents.png" alt="AVault · Recents" width="30%">
  <img src="../docs/assets/current/call.png" alt="AVault · Call" width="30%">
  <img src="../docs/assets/current/vault.png" alt="AVault · Vault" width="30%">
</p>

<a id="contents"></a>
## Mục lục

- [Tính năng](#features)
- [Cài đặt và thiết lập AVault Helper](#get-started)
- [Tham khảo cấu hình](#configuration-reference)
- [Định dạng mã hóa và quản lý khóa](#encryption-format-and-key-management)
- [Giới hạn về quyền riêng tư và bảo mật](#privacy-accurately-described)
- [Biên dịch từ mã nguồn](#build-from-source)
- [Khắc phục sự cố](#troubleshooting)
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

1. Cài [AVault](https://www.humnod.com/products/avault#downloads) từ HumNod và đặt làm ứng dụng điện thoại mặc định. Trước khi gọi, hãy kiểm tra chế độ ghi âm tự động và xin phép tất cả những người tham gia.
2. Để ghi âm, hãy cài thêm [AVault Helper](https://www.humnod.com/products/avault/helper) từ HumNod trên cùng điện thoại rồi làm theo hướng dẫn ghép nối qua Wi-Fi hoặc USB. Bản ghi cuộc gọi từ các ứng dụng khác chỉ xuất hiện trong kho lưu trữ. Khả năng thu âm tuỳ thuộc vào thiết bị và ứng dụng, nên hãy xin phép rồi ghi thử.

[Wi-Fi / USB](../docs/SETUP.md#connect-avault-helper) · [AVault Helper · VoIP](../docs/SETUP.md#calls-in-other-apps)

<a id="updating-an-existing-vault"></a>
### Cập nhật kho hiện có

Cài APK tương thích đè lên bản hiện tại. Giữ nguyên dữ liệu ứng dụng và khóa ký hiện có. Gỡ cài đặt, xóa bộ nhớ hoặc mất quyền truy cập Keystore có thể khiến bản ghi mã hóa không thể khôi phục. PIN ứng dụng không phải khóa khôi phục độc lập cho khóa mã hóa âm thanh.

<a id="configuration-reference"></a>
## Tham khảo cấu hình

Cài đặt được nhóm theo tác vụ để dễ tìm quy tắc ghi âm và tùy chọn quyền riêng tư.

<a id="recording"></a>
### Ghi âm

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
- Xem lại tùy chọn kết nối AVault Helper và chỉ cấp quyền cần cho cấu hình.

PIN ứng dụng và sinh trắc học là các cách truy cập thay thế nhau; AVault không yêu cầu dùng cả hai như xác thực đa yếu tố. PIN chặn truy cập giao diện, không dùng để dẫn xuất khóa bản ghi.

<a id="storage"></a>
### Lưu trữ

Tự động xóa là tùy chọn. Các thời hạn lưu giữ là **7, 14, 30, 60, 90, 180 và 365 ngày**. Bản ghi có dấu trang không bị dọn dẹp tự động, dù tính năng tự động xóa đang bật hay tắt. Dấu trang không ngăn xóa thủ công hoặc bảo vệ khỏi mất dữ liệu thiết bị/ứng dụng.

Dọn dẹp có thể chạy khi ứng dụng khởi động và qua thao tác trong cài đặt. Không xem thời hạn đã chọn là hạn chót xóa theo thời gian thực được đảm bảo. Xóa chỉ là loại bỏ tệp thông thường, không phải làm sạch bộ nhớ flash được chứng nhận.

<a id="appearance-and-advanced"></a>
### Giao diện và Nâng cao

Chọn sáng, tối, theo hệ thống hoặc màu động được hỗ trợ trong phần giao diện. Cài đặt nâng cao gồm chức năng chẩn đoán và thông tin dự án. Nhật ký chẩn đoán có thể chứa chi tiết nhạy cảm: kiểm tra và che thông tin trước khi chia sẻ báo cáo.

<a id="encryption-format-and-key-management"></a>
## Định dạng mã hóa và quản lý khóa

Định dạng `.vault` hiện tại được triển khai bởi [VaultEncryptionManager](../app/src/main/java/io/avault/dialer/system/security/VaultEncryptionManager.kt):

- **Byte 0–7:** phần đầu ASCII tám byte `AVAULT01`.
- **Byte 8–19:** vectơ khởi tạo ngẫu nhiên 12 byte.
- **Các byte còn lại:** bản mã AES-GCM theo sau bởi thẻ xác thực 128 bit.
- **Thuật toán:** `AES/GCM/NoPadding`, với khóa AES 256 bit.
- **Nhà cung cấp khóa:** `AndroidKeyStore`, bí danh `AVaultMasterEncryptionKey`.

Triển khai mật mã báo lỗi xác thực. Chỉ đuôi tệp hay phần đầu được nhận diện không chứng minh tệp hợp lệ hoặc giải mã được. Tệp `.vault` không phải bản sao lưu di động được bảo vệ bằng mật khẩu; giải mã cần khóa Keystore của thiết bị/ứng dụng liên quan.

Ứng dụng không bắt buộc hoặc tự xác thực StrongBox một cách độc lập. Bảo vệ bằng phần cứng tùy thiết bị. Không cam kết chống lại OS bị xâm nhập, tiến trình ứng dụng bị xâm nhập, quyền truy cập gỡ lỗi đặc quyền hoặc người có thể sử dụng phiên đã mở khóa.

Hàm băm PIN ứng dụng dùng **PBKDF2-HMAC-SHA256**, salt ngẫu nhiên 16 byte, **150,000 vòng lặp** và giá trị dẫn xuất 256 bit. Hàm băm SHA-256 cũ được nâng cấp sau khi xác minh thành công. Thử sai kích hoạt thời gian chờ do ứng dụng quản lý; đây không phải khóa theo cấp số nhân do phần cứng cưỡng chế. Xem [AppLockManager](../app/src/main/java/io/avault/dialer/system/security/AppLockManager.kt).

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
./gradlew :app:assembleDebug :helper:assembleDebug
```

Trên Windows PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug :helper:assembleDebug
```

- AVault · `app/build/outputs/apk/debug/`
- AVault Helper · `helper/build/outputs/apk/debug/`

Cập nhật bản cài hiện có cần cùng khóa ký. Không gỡ kho hiện có để lách lỗi chữ ký không khớp: thao tác đó xóa dữ liệu ứng dụng và các khóa Keystore. Bản dựng phát hành chính thức cần thông tin xác thực ký phát hành của dự án; bản dựng debug cục bộ dùng khóa phát triển.

<a id="troubleshooting"></a>
## Khắc phục sự cố

<a id="the-phone-is-not-detected"></a>
### Không phát hiện điện thoại

Kiểm tra cáp USB, công tắc gỡ lỗi USB và cấp phép máy tính trên thiết bị. `adb devices -l` phải hiển thị số sê-ri cần dùng ở trạng thái kết nối. Trình giả lập ngoại tuyến là mục tiêu khác; chọn rõ điện thoại thật khi cả hai đều được liệt kê.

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
