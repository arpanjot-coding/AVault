<div lang="ko" dir="ltr">

<p align="center">
  <a href="https://arpanjot-coding.github.io/AVault/ko/">
    <img src="../docs/assets/social-card.jpg" alt="AVault — 통화를 간직하세요. 내 것으로 지키세요. Android용 비공개 오디오 보관함." width="100%">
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
  <a href="README.vi.md" lang="vi"><bdi>Tiếng Việt</bdi></a> ·
  <a href="README.ru.md" lang="ru"><bdi>Русский</bdi></a> ·
  <a href="README.ja.md" lang="ja"><bdi>日本語</bdi></a> ·
  <a href="README.hi.md" lang="hi"><bdi>हिन्दी</bdi></a> ·
  <a href="README.pt.md" lang="pt"><bdi>Português</bdi></a> ·
  <a href="README.id.md" lang="id"><bdi>Bahasa Indonesia</bdi></a> ·
  <strong><bdi>한국어</bdi></strong> ·
  <a href="README.tr.md" lang="tr"><bdi>Türkçe</bdi></a> ·
  <a href="README.bn.md" lang="bn"><bdi>বাংলা</bdi></a> ·
  <a href="README.ur.md" lang="ur"><bdi>اردو</bdi></a> ·
  <a href="README.fa.md" lang="fa"><bdi>فارسی</bdi></a>
</p>
<!-- README_LANGUAGES_END -->
<p align="center">대화를 위한 사적인 공간.</p>
<p align="center">
  <a href="https://arpanjot-coding.github.io/AVault/ko/">웹사이트</a> ·
  <a href="https://github.com/arpanjot-coding/AVault/releases/latest">다운로드</a> ·
  <a href="../docs/configuration.md">설치 및 설정</a> ·
  <a href="../SECURITY.md">보안</a>
</p>

AVault는 무료 오픈 소스 Android 통화 녹음기이자 암호화된 오디오 보관함입니다. 녹음을 정리하고, 필요한 대화를 빠르게 찾고, 라이브러리에 남길 내용을 직접 선택하세요.

> **사용 목적:** 녹음 권한이 있는 기기와 대화에서 수행하는 합법적 연구, 교육, 동의에 기반한 평가입니다. AVault는 사용자를 대신해 동의를 얻거나 법적 허용 여부를 판단하지 않습니다. 소프트웨어는 해당 라이선스 고지와 법적으로 배제할 수 없는 법규에 따라 있는 그대로 제공됩니다. 사용 전에 [사용, 보증 및 책임 면책 고지](../DISCLAIMER.md)를 읽으세요.

앱은 **Shizuku**를 통해 루팅 없이 시스템에 접근합니다. **Android 11(API 30) 이상**에 설치할 수 있으며, 녹음 지원은 휴대전화, Android 버전, 오디오 소스, 통화 앱에 따라 다릅니다. 설정에 의존하기 전에 테스트 녹음을 해 보세요.

<a id="a-look-inside"></a>
## 앱 둘러보기

<p align="center">
  <img src="../docs/assets/library.webp" alt="예시 녹음, 검색, 필터, 북마크가 있는 AVault 라이브러리" width="29%">
  &nbsp;
  <img src="../docs/assets/lock.webp" alt="AVault PIN 잠금 화면" width="29%">
  &nbsp;
  <img src="../docs/assets/settings.webp" alt="범주별로 그룹화된 AVault 설정" width="29%">
</p>
<p align="center"><sub>실제 Android 앱 화면입니다. 연락처와 녹음은 설명을 위한 예시 데이터입니다.</sub></p>

<a id="contents"></a>
## 목차

- [기능](#features)
- [설치 및 Shizuku 설정](#get-started)
- [설정 참고 자료](#configuration-reference)
- [앱 작동 방식](#how-the-application-works)
- [암호화 형식 및 키 관리](#encryption-format-and-key-management)
- [개인정보 보호와 보안의 범위](#privacy-accurately-described)
- [소스에서 빌드](#build-from-source)
- [문제 해결](#troubleshooting)
- [검증 및 호환성](#validation-and-compatibility)
- [웹사이트 및 번역](#website-and-product-images)
- [책임 있는 사용, 보증 및 책임](#responsible-use-warranty-and-liability)
- [라이선스 안내](#licensing-notes)

<a id="features"></a>
## 기능

<!-- APP_FEATURES_START -->
- **언어.** 인터페이스와 알림이 20개 언어를 지원합니다.
- **수동으로 녹음 시작.** 수신 또는 발신 통화 중 AVault 알림에서 시작을 누르세요. 시작하지 않은 통화는 녹음 파일을 만들지 않습니다.
- **녹음 내보내기 (원본 오디오 / MP3 / WAV).** 오디오 형식을 선택하세요. 내보낸 사본은 암호화되지 않으며 원본 녹음은 보관함에 남습니다.
<!-- APP_FEATURES_END -->

- **정돈된 라이브러리.** 연락처, 전화번호, 앱으로 검색하고 전화 통화, 지원되는 통화 앱, 저장한 녹음으로 필터링할 수 있습니다.
- **오디오 암호화.** 켜면 AES-256-GCM으로 녹음을 암호화하며 키는 Android Keystore에서 관리합니다. 하드웨어 보호 여부는 기기에 따라 다릅니다.
- **앱 잠금.** 전용 PIN 또는 지원되는 생체 인증/기기 인증으로 접근을 보호하세요. 자동 잠금과 화면 개인정보 보호를 설정할 수 있습니다.
- **직접 정하는 보관 규칙.** 자동 삭제 기간을 선택하거나 자동 삭제를 꺼 둘 수 있습니다. 북마크가 있는 녹음은 자동 정리에서 제외됩니다.
- **재생 및 공유.** 앱 안에서 듣거나 직접 선택하여 다른 앱에 오디오 사본을 공유할 수 있습니다.
- **사용을 고려한 인터페이스.** 읽기 쉬운 라이브러리와 그룹화된 설정을 제공하며, 기존의 밝은 테마, 어두운 테마, 동적 색상 설정을 지원합니다.
- **휴대전화에서는 세로 방향 유지.** 휴대전화를 돌려도 라이브러리, 설정, 초기 설정, 잠금 화면은 세로 방향을 유지합니다. 녹음 삭제 대화상자도 같은 방향을 사용합니다.

<a id="get-started"></a>
## 시작하기

1. [GitHub Releases](https://github.com/arpanjot-coding/AVault/releases/latest)에서 APK를 다운로드하여 휴대전화에 설치하세요.
2. [Shizuku](https://shizuku.rikka.app/)를 설치하고 [설정 가이드](https://shizuku.rikka.app/guide/setup/)에 따라 무선 디버깅 또는 ADB로 서비스를 시작하세요.
3. AVault를 열고 최초 실행 고지를 읽은 뒤 권한 체크리스트를 따르세요. Shizuku에서 AVault를 허용하세요.
4. 녹음 규칙, 암호화, 앱 잠금, 보관 설정을 선택하세요. 테스트 녹음을 하고 대화 양쪽의 음성을 확인하세요.

휴대전화를 재시작하면 Shizuku를 다시 시작해야 할 수 있습니다. 타사 통화 앱은 녹음을 제한하거나 한쪽 소리만 녹음되게 하거나 무음이 되게 할 수 있습니다. [설정 가이드](../docs/configuration.md)와 [문제 해결 가이드](../docs/troubleshooting.md)를 참고하세요.

<a id="wireless-debugging"></a>
### 무선 디버깅

지원되는 Android 기기에서 Shizuku의 페어링 절차를 사용하세요. 신뢰할 수 있는 Wi-Fi에 연결하고 개발자 옵션과 무선 디버깅을 켠 다음 Shizuku의 페어링 안내를 따르세요. 서비스를 시작하고 요청이 표시되면 AVault를 허용하세요. 페어링 코드나 디버깅 연결 정보를 공개하지 마세요.

<a id="usb--adb"></a>
### USB / ADB

USB 디버깅을 켜고 휴대전화에서 컴퓨터를 승인하세요. ADB에서 대상 기기가 `unauthorized` 또는 `offline`이 아닌 `device`로 표시되는지 확인하세요.

```sh
adb devices -l
```

Shizuku를 설치한 뒤 문서에 안내된 USB 시작 명령은 다음과 같습니다.

```sh
adb shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh
```

시작 경로가 다르면 Shizuku 앱의 현재 안내를 따르세요. 권한 부여는 여전히 기기에서 결정합니다. 여러 기기가 연결되어 있으면 설치 및 진단에 `adb -s DEVICE_SERIAL ...`를 사용하세요.

<a id="updating-an-existing-vault"></a>
### 기존 보관함 업데이트

현재 설치 위에 호환되는 APK를 설치하세요. 기존 앱 데이터와 서명 키를 유지하세요. 앱 제거, 저장소 삭제, Keystore 접근 상실로 암호화된 녹음을 복구할 수 없게 될 수 있습니다. 앱 PIN은 오디오 암호화 키의 독립적인 복구 키가 아닙니다.

<a id="configuration-reference"></a>
## 설정 참고 자료

녹음 규칙과 개인정보 보호 설정을 쉽게 찾도록 작업별로 설정을 묶었습니다.

<a id="recording"></a>
### 녹음

- 지원되는 통화 감지 방식을 선택하세요. InCallService와 전화 상태 감지는 필요한 권한이 다릅니다.
- 수신 및 발신 통화의 자동 녹음을 끄면 AVault 알림에서 **Start(시작)**를 누를 때까지 기다립니다. 누르면 녹음이 시작되고 통화를 마치면 저장됩니다. 건너뛴 통화는 녹음 파일을 만들지 않습니다.
- 수신 및 발신 자동 녹음을 각각 설정하세요.
- 선택한 모드에서 필요한 정보를 제공하는 경우 익명 발신자, 국가 간 통화, 선택한 연락처를 포함하거나 제외할 수 있습니다.
- 특정 통화 앱을 테스트한 뒤에만 타사 통화 녹음을 켜세요. Android Telecom과의 연동은 양방향 오디오 녹음을 보장하지 않습니다.
- 통화 후 알림, 진동, 출력 형식 등 녹음 환경설정을 선택하세요.

발신자 정보는 늦게 제공되거나 없을 수 있습니다. 필터는 Android와 통화 앱이 공개하는 정보에 의존하며, 법규 준수 수단이 아닙니다.

<a id="audio"></a>
### 오디오

녹음 엔진은 기기가 제공하는 코덱에 따라 Opus 및 AAC 계열 인코더를 제공합니다. 지원되는 소스, 코덱, 비트레이트, 채널 구성을 선택하세요. 낮은 비트레이트는 파일 크기를 줄이지만 품질이 낮아지거나 인코더에 따라 다르게 작동할 수 있습니다. 채널 분리 녹음은 선택한 캡처 경로와 코덱에 따라 달라집니다.

오디오 설정은 한 번에 하나씩 바꾸고, 긴 녹음 전에 허가받은 짧은 녹음을 확인하세요. 한쪽이 무음인 현상은 조사해야 할 호환성 문제이며, 양방향 녹음에 성공했다는 증거가 아닙니다.

<a id="privacy"></a>
### 개인정보 보호

- 앱 잠금을 켜고 전용 4자리 PIN을 설정하세요.
- 지원되는 생체 인증/기기 인증과 자동 잠금 대기 시간을 선택하세요.
- 녹음 암호화와 화면/최근 앱 개인정보 보호 옵션을 켜세요.
- Shizuku 연결 옵션을 검토하고 설정에 필요한 권한만 부여하세요.

앱 PIN과 생체 인증은 서로 대체할 수 있는 접근 방법입니다. AVault는 다중 요소 인증으로 두 가지를 함께 요구하지 않습니다. PIN은 인터페이스 접근을 제한하며 녹음 키를 파생하는 데 쓰이지 않습니다.

<a id="storage"></a>
### 저장소

자동 삭제는 선택 사항입니다. 보관 기간은 **7, 14, 30, 60, 90, 180, 365일** 중 선택할 수 있습니다. 북마크가 있는 녹음은 현재 자동 삭제 사용 여부와 관계없이 자동 정리에서 제외됩니다. 북마크는 수동 삭제를 막거나 기기/앱 데이터 손실을 방지하지 않습니다.

정리는 앱을 시작할 때나 설정의 작업을 통해 실행할 수 있습니다. 선택한 기간을 실시간 삭제가 보장되는 마감 시점으로 보지 마세요. 삭제는 일반적인 파일 제거이며, 인증된 플래시 저장소 데이터 완전 삭제가 아닙니다.

<a id="appearance-and-advanced"></a>
### 모양 및 고급 설정

모양 설정에서 밝게, 어둡게, 시스템 설정 또는 지원되는 동적 색상을 선택하세요. 고급 설정에는 진단 기능과 프로젝트 정보가 있습니다. 진단 로그에 민감한 내용이 있을 수 있으므로 보고서를 공유하기 전에 확인하고 가리세요.

<a id="how-the-application-works"></a>
## 앱 작동 방식

AVault는 Kotlin / Jetpack Compose로 만든 Android 앱으로, Material 3 구성요소와 별도의 권한 있는 셸 서비스 연동을 사용합니다.

1. **통화 감지:** InCallService 또는 전화 상태 수신기가 통화 상태 변화를 보고합니다.
2. **결정:** RecordingDecisionEngine이 설정된 녹음 규칙과 사용 가능한 발신자 정보를 적용합니다.
3. **캡처:** RecordingForegroundService가 Shizuku 셸 서비스와 선택한 오디오 캡처 경로를 통해 녹음을 조정합니다.
4. **인코딩:** 선택한 Android 미디어 인코더가 오디오 파일을 만듭니다. 녹음은 플랫폼과 통화 앱의 동작에 따라 달라집니다.
5. **마무리:** 암호화가 켜져 있으면 서비스는 완료된 오디오 파일을 `.vault` 컨테이너로 암호화하고 원본을 제거하려고 시도합니다. 캡처 중이나 암호화 실패 시 평문 데이터가 존재할 수 있습니다. 마이크에서 직접 암호화 스트리밍하는 방식이 아닙니다.
6. **인덱싱:** CallLogRepository가 녹음 인덱스를 영구 저장하고 라이브러리 업데이트를 UI에 전달합니다.
7. **재생/내보내기:** UI가 재생 또는 명시적인 공유를 위해 임시 복호화를 요청합니다. 임시 사본의 보호 방식과 수명은 암호화된 원본과 다릅니다.

주요 소스 영역:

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

숨겨진 프레임워크 스텁은 컴파일 시 참조를 충족하며, 실제 Android 프레임워크가 런타임 구현을 제공합니다. 스크린샷 빌드에는 별도의 애플리케이션 ID가 있으며 일반 보관함을 업데이트하지 않습니다.

<a id="encryption-format-and-key-management"></a>
## 암호화 형식 및 키 관리

현재 `.vault` 형식은 [VaultEncryptionManager](../app/src/main/java/com/kitsumed/shizucallrecorder/system/security/VaultEncryptionManager.kt)에서 구현합니다.

- **바이트 0–7:** 8바이트 ASCII 헤더 `AVAULT01`.
- **바이트 8–19:** 12바이트 무작위 초기화 벡터.
- **나머지 바이트:** AES-GCM 암호문 뒤에 128비트 인증 태그가 붙습니다.
- **암호 방식:** 256비트 AES 키를 사용하는 `AES/GCM/NoPadding`.
- **키 공급자:** `AndroidKeyStore`, 별칭 `AVaultMasterEncryptionKey`.

인증 실패는 암호화 구현에서 보고합니다. 파일 확장자나 인식 가능한 헤더만으로 파일이 유효하거나 복호화 가능하다고 증명할 수 없습니다. `.vault` 파일은 휴대 가능한 암호 보호 백업이 아니며, 복호화에는 해당 기기/앱의 Keystore 키가 필요합니다.

앱은 StrongBox를 요구하거나 독립적으로 증명하지 않습니다. 하드웨어 보호는 기기에 따라 다릅니다. 손상된 OS, 침해된 앱 프로세스, 권한 있는 디버깅 접근, 잠금 해제된 세션을 사용할 수 있는 사람에 대한 보호를 약속하지 않습니다.

앱 PIN 해시는 **PBKDF2-HMAC-SHA256**, 무작위 16바이트 솔트, **150,000회 반복**, 256비트 파생값을 사용합니다. 기존 SHA-256 해시는 검증 성공 후 업그레이드됩니다. 실패한 시도는 앱에서 관리하는 대기 시간을 발생시키며, 하드웨어가 강제하는 지수적 잠금은 아닙니다. [AppLockManager](../app/src/main/java/com/kitsumed/shizucallrecorder/system/security/AppLockManager.kt)를 참고하세요.

<a id="privacy-accurately-described"></a>
## 개인정보 보호의 정확한 설명

보관함은 저장된 오디오를 보호하지만 모든 위협에 대한 보호를 약속하지 않습니다. 재생 시 앱의 비공개 캐시에 있는 임시 파일로 오디오를 복호화합니다. 공유 시 수신 앱을 위한 복호화된 사본을 만듭니다. 공유된 사본은 보관함의 보호 범위 밖에 있습니다.

앱 잠금은 AVault 인터페이스 접근을 제어합니다. 암호화 키는 Android Keystore를 통해 별도로 관리하며 앱 PIN에서 파생하지 않습니다. 침해되었거나 잠금이 해제된 기기는 이러한 보호를 약화시킬 수 있습니다. 파일 삭제는 플래시 저장소에서 포렌식 복구가 불가능한 삭제를 보장하지 않습니다.

구현 세부 사항과 한계는 [SECURITY.md](../SECURITY.md)를 읽으세요. 적절한 허가와 동의를 받은 경우에만 녹음하세요.

<a id="build-from-source"></a>
## 소스에서 빌드

JDK 17 이상, Android SDK Platform 37, 표준 Android SDK 빌드 도구를 사용하세요. 숨겨진 프레임워크 스텁은 저장소에 포함되어 있으므로 추가 복제가 필요하지 않습니다.

```sh
git clone https://github.com/arpanjot-coding/AVault.git
cd AVault
```

`ANDROID_HOME`을 SDK로 설정하거나 추적하지 않는 `local.properties` 파일에 `sdk.dir`로 경로를 추가하세요. Gradle wrapper는 고정된 Gradle 버전을 다운로드하고 설정된 SHA-256 체크섬을 검증합니다.

macOS / Linux에서:

```sh
./gradlew assembleDebug
```

Windows PowerShell에서:

```powershell
.\gradlew.bat assembleDebug
```

APK는 `app/build/outputs/apk/debug/app-debug.apk`에 기록됩니다.

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

기존 설치를 업데이트하려면 같은 서명 키가 필요합니다. 서명 불일치를 우회하려고 기존 보관함을 제거하지 마세요. 앱 데이터와 Keystore 키가 삭제됩니다. 공식 릴리스 빌드는 프로젝트의 릴리스 서명 자격 증명이 필요하며, 로컬 디버그 빌드는 개발 키를 사용합니다.

<a id="troubleshooting"></a>
## 문제 해결

<a id="the-phone-is-not-detected"></a>
### 휴대전화가 감지되지 않음

USB 케이블, USB 디버깅 스위치, 기기에서의 컴퓨터 승인을 확인하세요. `adb devices -l`에 대상 일련번호가 연결된 상태로 표시되어야 합니다. 오프라인 에뮬레이터는 별도 대상이므로 둘 다 표시되면 실제 휴대전화를 명시적으로 선택하세요.

<a id="shizuku-is-not-available"></a>
### Shizuku를 사용할 수 없음

Shizuku를 열고 서비스가 실행 중인지 확인하세요. 기기를 재부팅한 뒤 필요하면 다시 시작하고 AVault로 돌아와 연결을 허용하세요. 라이브러리의 연결 상태는 돌아왔을 때와 Binder 연결이 바뀔 때 새로 고쳐집니다.

<a id="a-recording-is-silent-or-one-sided"></a>
### 녹음이 무음이거나 한쪽만 들림

Android 버전, 기기 모델, 통화 앱, 감지 모드, 캡처 소스, 코덱을 확인하세요. 지원되는 다른 캡처 설정으로 허가받은 짧은 통화를 시도하세요. Android와 타사 앱의 제한으로 작동하는 설정이 없을 수도 있습니다.

<a id="a-recording-will-not-play"></a>
### 녹음이 재생되지 않음

암호화된 원본을 보관하세요. 현재 설치 및 Keystore 키에 해당하는지 확인하세요. 손상된 파일, 불완전한 녹음, 키 누락, 지원되지 않는 미디어 때문에 재생되지 않을 수 있습니다. 문제 해결의 지름길로 보관함을 삭제하거나 앱 저장소를 비우지 마세요.

<a id="the-recording-is-missing-from-a-filter"></a>
### 필터에서 녹음이 보이지 않음

All(전체)을 선택하고 검색어를 지우세요. Saved(저장됨)는 북마크를 표시하며 자동 보관 설정과는 별개입니다. 북마크가 없는 녹음이 선택한 보관 정책의 적용 대상이었는지 확인하세요.

<a id="an-apk-will-not-update"></a>
### APK가 업데이트되지 않음

서명이 일치하지 않으면 원래 키로 서명한 빌드가 필요합니다. 더 높은 버전 코드로 다른 서명 신원을 덮어쓸 수 없습니다. 빌드/서명 문제를 해결하는 동안 현재 앱을 설치된 상태로 유지하세요.

<a id="reporting-a-bug"></a>
### 버그 보고

AVault 버전, Android 버전, 기기 모델, 통화 앱, 선택한 캡처/감지 설정, 재현 단계를 포함하세요. 가능하면 합성 데이터를 사용하세요. 공개 이슈에 실제 녹음, 가리지 않은 전화번호, 디버깅 자격 증명, Keystore 자료를 첨부하지 마세요.

자세한 내용은 [문제 해결](../docs/troubleshooting.md)과 [지원](../docs/SUPPORT.md)을 참고하세요.

<a id="validation-and-compatibility"></a>
## 검증 및 호환성

2.0.1 개정판은 고정된 Gradle 도구 모음으로 빌드했고 **Samsung Galaxy A26, Android 16 / API 36**의 기존 보관함 위에 설치했습니다. 수동 UI 검사는 분리된 예시 앱으로 수행했으며 PIN 잠금 해제, 이름 검색, Saved 필터, 개인정보 보호/저장소 탐색, 밝은/어두운 모양을 확인했습니다.

웹사이트는 데스크톱과 휴대전화 너비에서 오른쪽에서 왼쪽으로 쓰는 문자와 비라틴 문자를 포함해 확인했습니다. 생성한 페이지는 번역 완전성, 로컬 자산 작동, 언어별 대표 URL, 상호 대체 언어 링크, 20개 언어 사이트맵을 검사합니다.

이러한 검사로 모든 Android 휴대전화나 통화 앱과의 호환성을 입증하지는 않습니다. **이번 개정에서는 실제 통화 오디오 캡처 테스트를 수행하지 않았습니다.** 독립적인 보안 감사, 법적 인증, 전문 고객의 추천을 주장하지 않습니다. 다운로드 가능한 APK는 디버그 서명을 사용한 개발 빌드임을 명시합니다.

<a id="website-and-product-images"></a>
## 웹사이트 및 제품 이미지

제품 페이지는 `docs/`의 정적 사이트이며 GitHub Pages로 게시됩니다. 20개 언어마다 크롤링 가능한 별도 URL, 번역된 콘텐츠와 메타데이터, 상호 언어 링크가 있습니다. 아랍어, 페르시아어, 우르두어는 오른쪽에서 왼쪽으로 배치합니다. 공개 GitHub API로 스타 수를 갱신하며 사용할 수 없으면 날짜가 표시된 정적 스냅샷을 사용합니다.

README는 영어, 스페인어, 프랑스어, 이탈리아어, 독일어, 아랍어, 중국어 간체, 태국어, 필리핀어, 베트남어, 러시아어, 일본어, 힌디어, 포르투갈어, 인도네시아어, 한국어, 터키어, 벵골어, 우르두어, 페르시아어로 제공됩니다. 페이지 상단의 언어 링크를 사용하세요. 번역은 `translations/README.<language>.md`에 있으며 해당 제품 페이지로 연결됩니다.

`tools/site-template.html`과 `docs/locales/*.json`을 편집한 다음 `python tools/build_website.py`로 페이지를 다시 생성하세요. Python 표준 라이브러리만 사용하며 자산과 시스템 글꼴은 로컬에 있습니다.

```sh
python -m http.server 4173 --directory docs
```

`http://localhost:4173`을 여세요. 검색 메타데이터에는 대표 URL, Open Graph / Twitter 카드, SoftwareApplication 구조화 데이터, 사이트맵, robots 파일이 포함됩니다. 공개 도메인을 바꾸면 대표 원본과 소셜 이미지 URL도 일치하도록 유지하세요.

재현 가능한 제품 촬영을 위해 `assembleScreenshots`는 `.screenshots` 애플리케이션 ID를 사용하는 독립된 예시 앱을 빌드합니다. 설치된 보관함을 업데이트하지 않으며 생성한 무음 오디오와 가상 연락처를 사용합니다. `screen` 문자열 extra에 `library`, `lock`, `settings` 중 하나를 지정하여 `com.kitsumed.shizucallrecorder.screenshots.ScreenshotActivity`를 실행하세요. 예시 전용 PIN은 `2468`입니다. 이 버전은 제품 이미지와 수동 UI 검사용이며 일상적인 녹음용이 아닙니다.

<a id="contribute"></a>
## 기여

이슈, 재현 가능한 호환성 보고, 목적이 명확한 풀 리퀘스트를 환영합니다. 기여 전에 [CONTRIBUTING.md](../CONTRIBUTING.md)를 읽으세요. 보안 문제는 공개 이슈에 민감한 정보를 올리는 대신 가능하면 [비공개 취약점 보고](https://github.com/arpanjot-coding/AVault/security/advisories/new)를 사용하세요.

<a id="responsible-use-warranty-and-liability"></a>
## 책임 있는 사용, 보증 및 책임

AVault는 주로 **합법적 연구, 교육, 동의에 기반한 평가**를 위해 제공됩니다. 접근 및 녹음 권한이 있는 기기, 계정, 대화에서만 사용하세요. 녹음 전에 필요한 참가자 동의를 얻고 고지 의무를 이행하세요. 앱이 대신 수행하지 않습니다.

불법 감청, 법적 권한 없는 은밀한 감시, 괴롭힘, 스토킹, 무단 접근, 녹음의 불법 수집/공개에 사용하지 마세요. 연구라는 이름만으로 녹음 권한이 생기지 않습니다. 배포, 권한, 녹음 선택, 보관, 보안, 공유에 대한 책임은 사용자에게 있습니다.

소프트웨어와 문서는 있는 그대로 제공되며 적합성, 정확성, 중단 없는 작동, 녹음 완전성, 법규 준수, 모든 위협에 대한 보안을 약속하지 않습니다. 관련 법률과 적용 라이선스가 허용하는 범위에서 작성자, 기여자, 배포자는 사용, 사용 불가, 데이터 손실, 공개, 오용으로 발생한 보증과 책임을 부인합니다. 이러한 고지는 법적으로 배제할 수 없는 권리나 책임을 배제하지 않으며 명시적인 서면 보증을 변경하지 않습니다.

[DISCLAIMER.md](../DISCLAIMER.md) 전문을 읽으세요. 이 고지는 사용 목적과 책임 배분을 설명하며, 책임 면제를 보장하거나 기존 오픈 소스 라이선스의 허가에 연구 전용 제한을 추가하지 않습니다.

<a id="licensing-notes"></a>
## 라이선스 안내

저장소에는 현재 [MIT LICENSE 파일](../LICENSE)이 포함되어 있지만 많은 소스 파일에는 **GPL-3.0-or-later** 고지가 있습니다. 각 파일에 적용되는 고지, 상위 소스의 라이선스, 의존성 조건을 존중해야 하며 최상위 파일이 이러한 의무를 없앤다고 해석해서는 안 됩니다. 기존 소스 고지와 함께 제공하기 위해 [표준 GPL v3 전문](../LICENSES/GPL-3.0-or-later.txt)을 포함했습니다.

이번 개정은 원래 라이선스 파일과 소스 고지를 보존합니다. 저작권 소유권을 해결하거나 결합된 앱의 라이선스를 변경하지 않습니다. 전체 프로젝트를 단일 라이선스로 표현하려면 저장소 전체의 라이선스 표기에 대한 관리자의 설명이 여전히 필요합니다. [MIT 참고 전문](https://opensource.org/license/mit)과 [GPL v3 참고 전문](https://opensource.org/license/gpl-3.0)에는 모두 관련 법률에 따른 보증/책임 조항이 있습니다.

</div>
