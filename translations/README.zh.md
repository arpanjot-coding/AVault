<div lang="zh" dir="ltr">

<p align="center">
  <a href="https://arpanjot-coding.github.io/AVault/zh/">
    <img src="../docs/assets/social-card.jpg" alt="AVault — 留住通话，让它属于你。Android 私密音频保险库。" width="100%">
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
  <strong><bdi>简体中文</bdi></strong> ·
  <a href="README.th.md" lang="th"><bdi>ไทย</bdi></a> ·
  <a href="README.tl.md" lang="tl"><bdi>Filipino</bdi></a> ·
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
<p align="center">为你的对话留一处私密空间。</p>
<p align="center">
  <a href="https://arpanjot-coding.github.io/AVault/zh/">网站</a> ·
  <a href="https://github.com/arpanjot-coding/AVault/releases/latest">下载</a> ·
  <a href="../docs/configuration.md">安装与配置</a> ·
  <a href="../SECURITY.md">安全</a>
</p>

AVault 是一款免费、开源的 Android 通话录音工具和加密音频保险库。让录音井然有序，快速找到对话，并自行决定在录音库中保留哪些内容。

> **预期用途：** 在你有权录音的设备和对话中，开展合法研究、教育以及基于同意的评估。AVault 不会代你取得同意或判断法律许可。本软件按原样提供，受适用的许可声明及法律上不得排除的规定约束。使用前请阅读[使用、保证与责任免责声明](../DISCLAIMER.md)。

应用使用 **Shizuku**，无需 root 即可访问系统。可安装于 **Android 11（API 30）及更高版本**；是否支持录音取决于手机、Android 版本、音频来源和通话应用。在依赖此配置之前，请先进行测试录音。

<a id="a-look-inside"></a>
## 应用一览

<p align="center">
  <img src="../docs/assets/library.webp" alt="AVault 录音库，包含示例录音、搜索、筛选和书签" width="29%">
  &nbsp;
  <img src="../docs/assets/lock.webp" alt="AVault PIN 锁定界面" width="29%">
  &nbsp;
  <img src="../docs/assets/settings.webp" alt="按类别分组的 AVault 设置" width="29%">
</p>
<p align="center"><sub>真实的 Android 应用界面。联系人和录音均为用于展示的示例数据。</sub></p>

<a id="contents"></a>
## 目录

- [功能](#features)
- [安装与 Shizuku 设置](#get-started)
- [配置参考](#configuration-reference)
- [应用工作原理](#how-the-application-works)
- [加密格式与密钥管理](#encryption-format-and-key-management)
- [隐私和安全边界](#privacy-accurately-described)
- [从源码构建](#build-from-source)
- [故障排查](#troubleshooting)
- [验证与兼容性](#validation-and-compatibility)
- [网站与翻译](#website-and-product-images)
- [负责任的使用、保证与责任](#responsible-use-warranty-and-liability)
- [许可说明](#licensing-notes)

<a id="features"></a>
## 功能

<!-- APP_FEATURES_START -->
- **选择语言/Change Language.** 界面和通知支持20种语言。
- **手动开始录音.** 在呼入或呼出通话期间，点击AVault通知中的“开始”。跳过的通话不会生成录音。
- **导出录音 (原始音频 / MP3 / WAV).** 选择音频格式。导出的副本不加密；原录音仍保留在保险库中。
<!-- APP_FEATURES_END -->

- **井然有序的录音库。** 按联系人、电话号码或应用搜索，并按电话通话、受支持的通话应用和已保存的录音筛选。
- **加密音频。** 启用后使用 AES-256-GCM 加密录音，密钥由 Android Keystore 管理。是否有硬件支持取决于设备。
- **应用锁。** 使用专用 PIN 或受支持的生物识别/设备身份验证保护访问。可配置自动锁定和屏幕隐私。
- **自行制定保留规则。** 选择自动删除期限，或保持关闭自动删除。添加书签的录音不会被自动清理。
- **播放与分享。** 在应用内收听，或主动将音频副本分享给其他应用。
- **精心设计的界面。** 清晰易读的录音库、分组设置，并支持现有的浅色、深色及动态配色偏好。
- **手机上保持竖屏。** 转动手机时，录音库、设置、初始设置及锁定界面仍保持竖屏。删除录音对话框也使用相同方向。

<a id="get-started"></a>
## 开始使用

1. 从 [GitHub Releases](https://github.com/arpanjot-coding/AVault/releases/latest) 下载 APK 并安装到手机上。
2. 安装 [Shizuku](https://shizuku.rikka.app/)，按照其[设置指南](https://shizuku.rikka.app/guide/setup/)，通过无线调试或 ADB 启动服务。
3. 打开 AVault，阅读首次运行提示，并按照权限清单操作。在 Shizuku 中授权 AVault。
4. 选择录音规则、加密、应用锁及保留设置。进行测试录音，检查对话双方的声音。

手机重启后，可能需要重新启动 Shizuku。第三方通话应用可能限制录音，或导致单向/无声音频。请参阅[配置指南](../docs/configuration.md)和[故障排查指南](../docs/troubleshooting.md)。

<a id="wireless-debugging"></a>
### 无线调试

在受支持的 Android 设备上使用 Shizuku 的配对流程。连接可信的 Wi-Fi 网络，启用开发者选项和无线调试，然后按照 Shizuku 中的配对说明操作。启动其服务，并在提示时授权 AVault。不要公开配对码或调试连接详情。

<a id="usb--adb"></a>
### USB / ADB

启用 USB 调试，并在手机上批准该计算机。确认 ADB 将目标设备列为 `device`，而非 `unauthorized` 或 `offline`：

```sh
adb devices -l
```

安装 Shizuku 后，其文档中的 USB 启动命令为：

```sh
adb shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh
```

如果启动路径不同，请遵循 Shizuku 应用中的当前说明。授权始终由设备端决定。连接多台设备时，安装和诊断请使用 `adb -s DEVICE_SERIAL ...`。

<a id="updating-an-existing-vault"></a>
### 更新现有保险库

在当前安装之上安装兼容的 APK。保留现有应用数据和签名密钥。卸载、清除存储空间或失去 Keystore 访问权限，可能导致加密录音无法恢复。应用 PIN 不是音频加密密钥的独立恢复密钥。

<a id="configuration-reference"></a>
## 配置参考

设置按任务分组，便于查找录音规则和隐私控制。

<a id="recording"></a>
### 录音

- 选择受支持的通话检测方式。InCallService 与电话状态检测需要不同权限。
- 关闭来电和去电自动录音后，需要点击 AVault 通知中的 **Start（开始）**。点击时开始录音，挂断时保存。跳过的通话不会生成录音。
- 分别配置来电和去电的自动录音。
- 如果所选模式提供必要信息，可包含或排除匿名来电者、跨国通话及选定联系人。
- 只有在测试了具体通话应用之后，才启用第三方通话录制。与 Android Telecom 集成并不保证能够录制双向音频。
- 选择通话后通知、振动、输出格式及其他录音偏好。

来电身份信息可能延迟或无法获得。筛选取决于 Android 和通话应用提供的信息；它并非法律合规机制。

<a id="audio"></a>
### 音频

录音引擎提供 Opus 和 AAC 系列编码器，具体取决于设备开放的编解码器。请选择受支持的音源、编解码器、比特率和声道配置。降低比特率可减小文件大小，但可能降低质量，或因编码器不同而表现不同。分声道录音取决于所选的采集路径和编解码器。

每次只更改一项音频设置，并在长时间录音前，验证一段已获授权的短录音。一侧无声属于需要调查的兼容性问题，不能证明双向采集成功。

<a id="privacy"></a>
### 隐私

- 启用应用锁，设置专用的四位 PIN。
- 选择受支持的生物识别/设备身份验证，以及自动锁定超时。
- 启用录音加密和屏幕/最近任务隐私选项。
- 检查 Shizuku 连接选项，仅授予当前配置所需权限。

应用 PIN 与生物识别是可替代的访问方式；AVault 不要求将两者组合为多因素身份验证。PIN 用于限制界面访问，并不用来派生录音密钥。

<a id="storage"></a>
### 存储

自动删除为可选功能。可用保留期限为 **7、14、30、60、90、180 和 365 天**。无论当前是否启用自动删除，添加书签的录音都不会被自动清理。书签不能防止手动删除，也不能防止设备/应用数据丢失。

清理可在应用启动时运行，也可通过设置操作执行。不要将所选期限视为保证实时执行的删除截止时间。删除是普通文件移除，不是经认证的闪存数据清除。

<a id="appearance-and-advanced"></a>
### 外观与高级设置

通过外观控制选择浅色、深色、跟随系统或受支持的动态配色。高级设置包含诊断功能和项目信息。诊断日志可能含有敏感详情：分享报告前请检查并遮盖敏感信息。

<a id="how-the-application-works"></a>
## 应用工作原理

AVault 是使用 Kotlin / Jetpack Compose 编写的 Android 应用，采用 Material 3 组件，并单独集成特权 shell 服务。

1. **通话检测：** InCallService 或电话状态接收器报告通话状态变化。
2. **决策：** RecordingDecisionEngine 应用配置的录音规则及可用来电信息。
3. **采集：** RecordingForegroundService 通过 Shizuku shell 服务和所选音频采集路径协调录音。
4. **编码：** 所选 Android 媒体编码器生成音频文件。录音取决于平台及通话应用的行为。
5. **收尾：** 启用加密时，服务尝试将完成的音频文件加密为 `.vault` 容器，并删除原文件。采集期间或加密失败时可能存在明文；这不是直接从麦克风进行加密流式录制。
6. **索引：** CallLogRepository 持久保存录音索引，并向界面发布录音库更新。
7. **播放/导出：** 界面请求临时解密，以供播放或主动分享。这些临时副本的保护方式和存续时间与加密原文件不同。

主要源码区域：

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

隐藏框架桩满足编译时引用需求；运行时实现由真正的 Android 框架提供。截图构建使用独立的应用 ID，不会更新常规保险库。

<a id="encryption-format-and-key-management"></a>
## 加密格式与密钥管理

当前 `.vault` 格式由 [VaultEncryptionManager](../app/src/main/java/com/kitsumed/shizucallrecorder/system/security/VaultEncryptionManager.kt) 实现：

- **字节 0–7：** 八字节 ASCII 文件头 `AVAULT01`。
- **字节 8–19：** 12 字节随机初始化向量。
- **其余字节：** AES-GCM 密文，后接 128 位身份验证标签。
- **加密算法：** `AES/GCM/NoPadding`，使用 256 位 AES 密钥。
- **密钥提供程序：** `AndroidKeyStore`，别名为 `AVaultMasterEncryptionKey`。

身份验证失败由密码学实现报告。仅凭文件扩展名或识别到的文件头，不能证明文件有效或可解密。`.vault` 文件不是可移植的密码保护备份；解密需要关联设备/应用的 Keystore 密钥。

应用不要求 StrongBox，也不独立证明其存在。硬件支持取决于设备。它不承诺抵御已被入侵的操作系统、已被入侵的应用进程、特权调试访问，或能够使用已解锁会话的人。

应用 PIN 哈希使用 **PBKDF2-HMAC-SHA256**、随机 16 字节盐、**150,000 次迭代**及 256 位派生值。旧版 SHA-256 哈希在验证成功后升级。失败尝试会触发应用管理的超时；这不是硬件强制执行的指数递增锁定。请参阅 [AppLockManager](../app/src/main/java/com/kitsumed/shizucallrecorder/system/security/AppLockManager.kt)。

<a id="privacy-accurately-described"></a>
## 准确说明隐私保护

保险库保护已存储的音频；并不承诺防范所有威胁。播放时，音频会解密为应用私有缓存中的临时文件。分享时，为接收应用创建解密副本。分享出去的副本不在保险库的保护范围内。

应用锁控制 AVault 界面的访问。其加密密钥通过 Android Keystore 单独管理，不由应用 PIN 派生。已被入侵或已解锁的设备可能削弱这些保护。删除文件不保证在闪存上实现取证意义上的彻底擦除。

实现详情和限制请阅读 [SECURITY.md](../SECURITY.md)。只有获得适当许可和同意后才能录音。

<a id="build-from-source"></a>
## 从源码构建

使用 JDK 17 或更高版本、Android SDK Platform 37 以及标准 Android SDK 构建工具。仓库已包含隐藏框架桩；无需额外克隆。

```sh
git clone https://github.com/arpanjot-coding/AVault.git
cd AVault
```

将 `ANDROID_HOME` 设置为 SDK 路径，或将其路径以 `sdk.dir` 写入不受版本控制的 `local.properties` 文件。Gradle wrapper 会下载固定的 Gradle 版本，并验证配置的 SHA-256 校验和。

在 macOS / Linux 上：

```sh
./gradlew assembleDebug
```

在 Windows PowerShell 上：

```powershell
.\gradlew.bat assembleDebug
```

APK 输出到 `app/build/outputs/apk/debug/app-debug.apk`。

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

更新现有安装需要相同的签名密钥。不要通过卸载现有保险库来绕过签名不匹配：这会移除应用数据及其 Keystore 密钥。正式发布构建需要项目的发布签名凭据；本地调试构建使用开发密钥。

<a id="troubleshooting"></a>
## 故障排查

<a id="the-phone-is-not-detected"></a>
### 未检测到手机

检查 USB 线缆、USB 调试开关及手机上的计算机授权。`adb devices -l` 必须显示目标序列号处于连接状态。离线模拟器是另一个目标；两者都列出时，请明确选择实体手机。

<a id="shizuku-is-not-available"></a>
### Shizuku 不可用

打开 Shizuku，确认服务正在运行。设备重启后如有需要则重新启动服务，再返回 AVault 授权连接。返回录音库及 Binder 连接发生变化时，连接状态会刷新。

<a id="a-recording-is-silent-or-one-sided"></a>
### 录音无声或只有单侧声音

核实 Android 版本、设备型号、通话应用、检测模式、采集音源及编解码器。尝试其他受支持的采集配置，并进行获准的短通话。Android 和第三方应用限制可能导致无法找到可用配置。

<a id="a-recording-will-not-play"></a>
### 录音无法播放

保留加密原文件。确认它属于当前安装及 Keystore 密钥。文件损坏、录音不完整、密钥缺失或媒体不受支持都可能阻止播放。不要将删除保险库或清除应用存储作为排障捷径。

<a id="the-recording-is-missing-from-a-filter"></a>
### 筛选结果中找不到录音

选择 All（全部）并清空搜索。Saved（已保存）显示添加书签的录音，与是否启用自动保留无关。检查未添加书签的录音是否符合所选保留策略的清理条件。

<a id="an-apk-will-not-update"></a>
### APK 无法更新

签名不匹配时，需要使用原密钥签名的构建。更高版本代码无法覆盖不同的签名身份。解决构建/签名问题期间，请保留当前应用安装。

<a id="reporting-a-bug"></a>
### 报告错误

请提供 AVault 版本、Android 版本、设备型号、通话应用、选定的采集/检测配置及复现步骤。尽可能使用合成数据。不要在公开问题中附上真实录音、未遮盖的电话号码、调试凭据或 Keystore 材料。

更多详情请参阅[故障排查](../docs/troubleshooting.md)和[支持](../docs/SUPPORT.md)。

<a id="validation-and-compatibility"></a>
## 验证与兼容性

2.0.1 更新使用固定的 Gradle 工具链构建，并在 **Samsung Galaxy A26、Android 16 / API 36** 上覆盖安装到现有保险库。手动界面检查使用独立的示例应用，涵盖 PIN 解锁、姓名搜索、Saved 筛选、隐私/存储导航及浅色/深色外观。

网站已在桌面和手机宽度下检查，包括从右向左及非拉丁文字。生成页面会检查翻译完整性、本地资源可用性、各语言规范网址、互相对应的替代语言链接，以及 20 种语言的网站地图。

这些检查不能证明兼容所有 Android 手机或通话应用。**此次更新期间未进行真实通话音频采集测试。** 不声称已取得独立安全审计、法律认证或专业客户背书。可下载的 APK 明确属于使用调试签名的开发构建。

<a id="website-and-product-images"></a>
## 网站与产品图片

产品页面是位于 `docs/` 的静态站点，通过 GitHub Pages 发布。它提供 20 种语言，具有独立可抓取的网址、翻译的内容与元数据，以及互相对应的语言链接。阿拉伯语、波斯语和乌尔都语使用从右向左布局。公开 GitHub API 用于刷新星标数；不可用时显示带日期的静态快照。

README 提供英语、西班牙语、法语、意大利语、德语、阿拉伯语、简体中文、泰语、菲律宾语、越南语、俄语、日语、印地语、葡萄牙语、印度尼西亚语、韩语、土耳其语、孟加拉语、乌尔都语和波斯语版本。请使用本页顶部的语言链接。译文位于 `translations/README.<language>.md`，并链接到相应产品页面。

编辑 `tools/site-template.html` 和 `docs/locales/*.json`，然后运行 `python tools/build_website.py` 重新生成页面。它仅使用 Python 标准库；资源和系统字体均为本地资源。

```sh
python -m http.server 4173 --directory docs
```

打开 `http://localhost:4173`。搜索元数据包含规范网址、Open Graph / Twitter 卡片、SoftwareApplication 结构化数据、网站地图和 robots 文件。公开域名变更时，请同步调整规范源站和社交分享图片网址。

为获得可复现的产品截图，`assembleScreenshots` 会构建一个使用 `.screenshots` 应用 ID 的独立示例应用。它不会更新已安装的保险库，使用生成的静音和虚构联系人。启动 `com.kitsumed.shizucallrecorder.screenshots.ScreenshotActivity`，并传入 `screen` 字符串 extra，值为 `library`、`lock` 或 `settings`。仅用于示例的 PIN 是 `2468`。此版本用于产品图片和手动界面检查，不用于日常录音。

<a id="contribute"></a>
## 参与贡献

欢迎提交问题、可复现的兼容性报告及目标明确的拉取请求。贡献前请阅读 [CONTRIBUTING.md](../CONTRIBUTING.md)。对于安全问题，如可用，请使用[私密漏洞报告](https://github.com/arpanjot-coding/AVault/security/advisories/new)，不要在公开问题中披露敏感详情。

<a id="responsible-use-warranty-and-liability"></a>
## 负责任的使用、保证与责任

AVault 主要面向**合法研究、教育以及基于同意的评估**。仅可在你获准访问和录制的设备、账户及对话中使用。录音前，请取得所有必要的参与者同意并履行告知义务；应用不会代你完成这些工作。

不得用于非法截听、未经合法授权的隐蔽监视、骚扰、跟踪、未授权访问，或非法收集/披露录音。标注为研究并不赋予录音许可。部署、权限、录音选择、保留、安全及分享仍由你负责。

软件及文档按原样提供，不承诺适用性、准确性、运行不中断、录音完整性、法律合规性或抵御所有威胁的安全性。在适用法律及相关许可允许的范围内，作者、贡献者和分发者不承担因使用、无法使用、数据丢失、披露或滥用而产生的保证义务与责任。这些声明不排除法律上不得排除的权利或责任，也不更改明确的书面保证。

请阅读完整的 [DISCLAIMER.md](../DISCLAIMER.md)。这些声明描述预期用途并划分责任；它们不保证免于承担法律责任，也不会在现有开源许可授权中增加仅限研究用途的限制。

<a id="licensing-notes"></a>
## 许可说明

仓库目前包含 [MIT LICENSE 文件](../LICENSE)，而许多源文件包含 **GPL-3.0-or-later** 声明。必须遵守各文件适用的声明、上游许可及依赖项许可；不能将顶层文件理解为免除了这些义务。仓库附有[标准 GPL v3 文本](../LICENSES/GPL-3.0-or-later.txt)，以配合现有源码声明。

此次更新保留原始许可文件和源码声明。它没有解决著作权归属问题，也没有为组合后的应用重新授权。在将整个项目描述为采用单一许可之前，仍需维护者澄清整个仓库的许可呈现方式。[MIT 参考文本](https://opensource.org/license/mit)与 [GPL v3 参考文本](https://opensource.org/license/gpl-3.0)均包含保证/责任条款，并受适用法律约束。

</div>
