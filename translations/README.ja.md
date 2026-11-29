<div lang="ja" dir="ltr">

<p align="center">
  <a href="https://arpanjot-coding.github.io/AVault/ja/">
    <img src="../docs/assets/social-card.jpg" alt="AVault — 通話を残す。自分の手元に。Android のプライベート音声保管庫。" width="100%">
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
  <strong><bdi>日本語</bdi></strong> ·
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
<p align="center">会話のための、プライベートな場所。</p>
<p align="center">
  <a href="https://arpanjot-coding.github.io/AVault/ja/">ウェブサイト</a> ·
  <a href="https://github.com/arpanjot-coding/AVault/releases/latest">ダウンロード</a> ·
  <a href="../docs/configuration.md">導入と設定</a> ·
  <a href="../SECURITY.md">セキュリティ</a>
</p>

AVault は、無料でオープンソースの Android 通話録音アプリ兼暗号化音声保管庫です。録音を整理し、必要な会話をすばやく見つけ、ライブラリに残す内容を自分で選べます。

> **想定用途：** 録音する権限を持つ端末や会話で行う、適法な研究、教育、同意に基づく評価。AVault が代わりに同意を取得したり、法的な許可を判断したりすることはありません。本ソフトウェアは、適用されるライセンス表示と法律上排除できない規定に従い、現状のまま提供されます。使用前に[使用、保証、責任に関する免責事項](../DISCLAIMER.md)をお読みください。

システムへのアクセスには **Shizuku** を使用し、root 化は不要です。**Android 11（API 30）以降**にインストールできます。録音への対応は、端末、Android のバージョン、音声ソース、通話アプリによって異なります。設定を実際の用途で使う前に、録音をテストしてください。

<a id="a-look-inside"></a>
## アプリの画面

<p align="center">
  <img src="../docs/assets/library.webp" alt="サンプル録音、検索、フィルター、ブックマークを表示した AVault ライブラリ" width="29%">
  &nbsp;
  <img src="../docs/assets/lock.webp" alt="AVault の PIN ロック画面" width="29%">
  &nbsp;
  <img src="../docs/assets/settings.webp" alt="カテゴリー別に整理された AVault の設定" width="29%">
</p>
<p align="center"><sub>実際の Android アプリ画面です。連絡先と録音は説明用のサンプルデータです。</sub></p>

<a id="contents"></a>
## 目次

- [機能](#features)
- [インストールと Shizuku の設定](#get-started)
- [設定リファレンス](#configuration-reference)
- [アプリの仕組み](#how-the-application-works)
- [暗号化形式と鍵管理](#encryption-format-and-key-management)
- [プライバシーとセキュリティの範囲](#privacy-accurately-described)
- [ソースからのビルド](#build-from-source)
- [トラブルシューティング](#troubleshooting)
- [検証と互換性](#validation-and-compatibility)
- [ウェブサイトと翻訳](#website-and-product-images)
- [責任ある使用、保証、責任](#responsible-use-warranty-and-liability)
- [ライセンスに関する注意](#licensing-notes)

<a id="features"></a>
## 機能

<!-- APP_FEATURES_START -->
- **言語.** インターフェースと通知は20言語に対応。
- **録音を手動で開始.** 着信または発信の通話中にAVaultの通知で「開始」をタップします。開始しなかった通話は録音されません。
- **録音を書き出す (元の音声 / MP3 / WAV).** 音声形式を選択してください。書き出すコピーは暗号化されません。元の録音は保管庫に残ります。
<!-- APP_FEATURES_END -->

- **整理されたライブラリ。** 連絡先、電話番号、アプリで検索し、電話通話、対応する通話アプリ、保存済みの録音で絞り込めます。
- **音声の暗号化。** 有効にすると AES-256-GCM で録音を暗号化し、Android Keystore で鍵を管理します。ハードウェアによる保護は端末に依存します。
- **アプリロック。** 専用 PIN または対応する生体認証・端末認証でアクセスを保護できます。自動ロックと画面のプライバシーを設定できます。
- **自分で決める保存ルール。** 自動削除の期間を選ぶか、自動削除を無効にできます。ブックマークした録音は自動クリーンアップの対象外になります。
- **再生と共有。** アプリ内で聴いたり、自分の操作で音声のコピーを別のアプリに共有したりできます。
- **使いやすさを考えた画面。** 見やすいライブラリ、グループ化された設定、既存のライト・ダーク・ダイナミックカラーの設定に対応します。
- **スマートフォンでは縦向き。** 端末を回転しても、ライブラリ、設定、初期設定、ロック画面は縦向きを維持します。録音削除のダイアログも同じ向きを使います。

<a id="get-started"></a>
## はじめに

1. [GitHub Releases](https://github.com/arpanjot-coding/AVault/releases/latest) から APK をダウンロードし、スマートフォンにインストールします。
2. [Shizuku](https://shizuku.rikka.app/) をインストールし、[セットアップガイド](https://shizuku.rikka.app/guide/setup/)に従ってワイヤレスデバッグまたは ADB でサービスを起動します。
3. AVault を開き、初回起動時の注意事項を読んで、権限のチェックリストに従います。Shizuku で AVault を許可します。
4. 録音ルール、暗号化、アプリロック、保存期間を設定します。テスト録音を行い、会話の双方の音声を確認してください。

端末を再起動すると、Shizuku の起動が再び必要になる場合があります。サードパーティーの通話アプリでは、録音の制限や片側のみの音声、無音が発生することがあります。[設定ガイド](../docs/configuration.md)と[トラブルシューティングガイド](../docs/troubleshooting.md)を参照してください。

<a id="wireless-debugging"></a>
### ワイヤレスデバッグ

対応する Android 端末で Shizuku のペア設定手順を使います。信頼できる Wi-Fi ネットワークに接続し、開発者向けオプションとワイヤレスデバッグを有効にして、Shizuku のペア設定の指示に従ってください。サービスを起動し、求められたら AVault を許可します。ペア設定コードやデバッグ接続の詳細を公開しないでください。

<a id="usb--adb"></a>
### USB / ADB

USB デバッグを有効にし、端末上でコンピューターを許可します。ADB が対象端末を `unauthorized` や `offline` ではなく、`device` と表示していることを確認します。

```sh
adb devices -l
```

Shizuku のインストール後、ドキュメントに記載された USB 起動コマンドは次のとおりです。

```sh
adb shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh
```

起動パスが異なる場合は、Shizuku アプリの最新の指示に従ってください。許可は引き続き端末上で判断します。複数の端末が接続されている場合は、インストールと診断で `adb -s DEVICE_SERIAL ...` を使ってください。

<a id="updating-an-existing-vault"></a>
### 既存の保管庫の更新

現在のインストールに対応する APK を上書きインストールします。既存のアプリデータと署名鍵を保持してください。アンインストール、ストレージの消去、Keystore へのアクセス喪失により、暗号化された録音を復元できなくなる場合があります。アプリの PIN は、音声暗号鍵を独立して復元するための鍵ではありません。

<a id="configuration-reference"></a>
## 設定リファレンス

録音ルールやプライバシー設定を見つけやすいように、設定は作業別にまとめられています。

<a id="recording"></a>
### 録音

- 対応する通話検出方法を選びます。InCallService と電話状態の検出では、必要な権限が異なります。
- 着信と発信の自動録音を無効にすると、AVault の通知で **Start（開始）** をタップするまで待機します。タップ時に録音を開始し、通話終了時に保存します。録音を開始しなかった通話は保存されません。
- 着信と発信の自動録音は個別に設定できます。
- 選んだモードで必要な情報が得られる場合、匿名の発信者、国をまたぐ通話、指定した連絡先を含めるか除外できます。
- サードパーティーの通話録音は、対象の通話アプリをテストした後に有効にしてください。Android Telecom との連携は、双方の音声を録音できることを保証しません。
- 通話後の通知、振動、出力形式などの録音設定を選びます。

発信者情報は遅れて届いたり、取得できなかったりする場合があります。フィルターは Android と通話アプリが提供する情報に依存し、法令遵守を保証する仕組みではありません。

<a id="audio"></a>
### 音声

録音エンジンは、端末が公開するコーデックに応じて Opus と AAC 系エンコーダーを提供します。対応するソース、コーデック、ビットレート、チャンネル構成を選んでください。低いビットレートはファイルを小さくしますが、音質を低下させたり、エンコーダーによって動作が異なったりする場合があります。チャンネル分離録音は、選んだ音声取得経路とコーデックに依存します。

音声設定は一度に一つずつ変更し、長い録音の前に、許可を得た短い録音で確認してください。片側の無音は調査すべき互換性の問題であり、双方向の録音が成功した証拠ではありません。

<a id="privacy"></a>
### プライバシー

- アプリロックを有効にして、専用の 4 桁 PIN を設定します。
- 対応する生体認証・端末認証と自動ロックまでの時間を選びます。
- 録音の暗号化と、画面・最近使ったアプリのプライバシーオプションを有効にします。
- Shizuku の接続設定を確認し、構成に必要な権限だけを許可します。

アプリ PIN と生体認証は、どちらかを選べるアクセス手段です。AVault は多要素認証として両方を要求しません。PIN は画面へのアクセスを制御し、録音の鍵の導出には使いません。

<a id="storage"></a>
### ストレージ

自動削除は任意です。選べる保存期間は **7、14、30、60、90、180、365 日**です。自動削除が現在有効かどうかにかかわらず、ブックマークした録音は自動クリーンアップの対象外です。ブックマークは手動削除や端末・アプリデータの喪失を防ぎません。

クリーンアップは、アプリ起動時と設定内の操作から実行できます。選んだ期間を、リアルタイムの削除を保証する期限と考えないでください。削除は通常のファイル削除であり、フラッシュストレージの認証済みデータ消去ではありません。

<a id="appearance-and-advanced"></a>
### 外観と詳細設定

外観設定でライト、ダーク、システム連動、対応するダイナミックカラーを選べます。詳細設定には診断機能とプロジェクト情報があります。診断ログには機密情報が含まれる場合があるため、報告を共有する前に確認し、伏せてください。

<a id="how-the-application-works"></a>
## アプリの仕組み

AVault は Kotlin / Jetpack Compose 製の Android アプリで、Material 3 コンポーネントと、独立した特権シェルサービス連携を備えています。

1. **通話検出：** InCallService または電話状態レシーバーが通話状態の変化を報告します。
2. **判断：** RecordingDecisionEngine が設定された録音ルールと利用可能な発信者情報を適用します。
3. **取得：** RecordingForegroundService が Shizuku シェルサービスと選択した音声取得経路を使って録音を調整します。
4. **エンコード：** 選択した Android メディアエンコーダーが音声ファイルを生成します。録音はプラットフォームと通話アプリの動作に依存します。
5. **完了処理：** 暗号化が有効な場合、サービスは完成した音声ファイルを `.vault` コンテナーに暗号化し、元のファイルを削除しようとします。録音中や暗号化失敗時には平文が存在する場合があります。マイクから直接暗号化ストリーミングを行う方式ではありません。
6. **索引作成：** CallLogRepository が録音の索引を永続化し、ライブラリの更新を UI に通知します。
7. **再生・書き出し：** UI が再生または明示的な共有のために一時復号を要求します。一時コピーの保護方法と存続期間は、暗号化された原本とは異なります。

主なソース領域：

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

非公開フレームワークのスタブはコンパイル時の参照を満たし、実行時の実装は実際の Android フレームワークが提供します。スクリーンショット用ビルドには別のアプリケーション ID があり、通常の保管庫を更新しません。

<a id="encryption-format-and-key-management"></a>
## 暗号化形式と鍵管理

現在の `.vault` 形式は [VaultEncryptionManager](../app/src/main/java/com/kitsumed/shizucallrecorder/system/security/VaultEncryptionManager.kt) で実装されています。

- **バイト 0–7：** 8 バイトの ASCII ヘッダー `AVAULT01`。
- **バイト 8–19：** 12 バイトのランダムな初期化ベクトル。
- **残りのバイト：** AES-GCM 暗号文と、その後に続く 128 ビットの認証タグ。
- **暗号方式：** `AES/GCM/NoPadding`、256 ビット AES 鍵を使用。
- **鍵プロバイダー：** `AndroidKeyStore`、エイリアスは `AVaultMasterEncryptionKey`。

認証失敗は暗号実装が報告します。拡張子や認識可能なヘッダーだけでは、ファイルが有効で復号可能とは判断できません。`.vault` ファイルは、持ち運びできるパスワード保護バックアップではありません。復号には、関連付けられた端末・アプリの Keystore 鍵が必要です。

アプリは StrongBox を必須とせず、独自の証明も行いません。ハードウェアによる保護は端末に依存します。侵害された OS、侵害されたアプリプロセス、特権デバッグアクセス、ロック解除済みのセッションを使える人への保護は保証しません。

アプリ PIN のハッシュには **PBKDF2-HMAC-SHA256**、ランダムな 16 バイトのソルト、**150,000 回の反復**、256 ビットの導出値を使います。旧式の SHA-256 ハッシュは認証成功後に更新されます。失敗した試行ではアプリが管理する待機時間が発生しますが、ハードウェアが強制する指数的なロックアウトではありません。[AppLockManager](../app/src/main/java/com/kitsumed/shizucallrecorder/system/security/AppLockManager.kt) を参照してください。

<a id="privacy-accurately-described"></a>
## プライバシーの正確な説明

保管庫は保存済みの音声を保護しますが、あらゆる脅威への保護を保証するものではありません。再生時はアプリのプライベートキャッシュ内の一時ファイルに復号します。共有時は受信側アプリのために復号済みのコピーを作成します。共有したコピーは保管庫の保護対象外です。

アプリロックは AVault の画面へのアクセスを制御します。暗号鍵は Android Keystore で別に管理され、アプリ PIN から導出されません。侵害された端末やロック解除済みの端末では、保護が弱まる場合があります。ファイル削除は、フラッシュストレージからのフォレンジック上の完全消去を保証しません。

実装の詳細と制約については [SECURITY.md](../SECURITY.md) をお読みください。適切な許可と同意がある場合だけ録音してください。

<a id="build-from-source"></a>
## ソースからのビルド

JDK 17 以降、Android SDK Platform 37、標準の Android SDK ビルドツールを使用します。非公開フレームワークのスタブはリポジトリに含まれており、追加のクローンは不要です。

```sh
git clone https://github.com/arpanjot-coding/AVault.git
cd AVault
```

`ANDROID_HOME` に SDK を設定するか、追跡対象外の `local.properties` ファイルに `sdk.dir` としてパスを記入します。Gradle wrapper は固定された Gradle バージョンをダウンロードし、設定された SHA-256 チェックサムを検証します。

macOS / Linux の場合：

```sh
./gradlew assembleDebug
```

Windows PowerShell の場合：

```powershell
.\gradlew.bat assembleDebug
```

APK の出力先は `app/build/outputs/apk/debug/app-debug.apk` です。

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

既存インストールの更新には同じ署名鍵が必要です。署名の不一致を回避するために既存の保管庫をアンインストールしないでください。アプリデータと Keystore 鍵が削除されます。公式リリースビルドにはプロジェクトのリリース署名情報が必要で、ローカルのデバッグビルドは開発用鍵を使います。

<a id="troubleshooting"></a>
## トラブルシューティング

<a id="the-phone-is-not-detected"></a>
### 端末が検出されない

USB ケーブル、USB デバッグの設定、端末上でのコンピューターの許可を確認してください。`adb devices -l` で対象のシリアル番号が接続済みと表示される必要があります。オフラインのエミュレーターは別の対象です。両方が表示される場合、実機を明示的に選んでください。

<a id="shizuku-is-not-available"></a>
### Shizuku が利用できない

Shizuku を開き、サービスが起動していることを確認します。端末の再起動後は必要に応じて再起動し、AVault に戻って接続を許可してください。ライブラリの接続状態は、戻ったときと Binder 接続の変化時に更新されます。

<a id="a-recording-is-silent-or-one-sided"></a>
### 録音が無音または片側だけ

Android のバージョン、端末モデル、通話アプリ、検出モード、取得ソース、コーデックを確認してください。別の対応する録音構成で、許可を得た短い通話を試します。Android やサードパーティーアプリの制限で、有効な構成が得られない場合もあります。

<a id="a-recording-will-not-play"></a>
### 録音を再生できない

暗号化された原本を保持してください。現在のインストールと Keystore 鍵に属するファイルかを確認します。破損、不完全な録音、鍵の喪失、非対応メディアが再生を妨げる場合があります。対処の近道として保管庫を削除したり、アプリのストレージを消去したりしないでください。

<a id="the-recording-is-missing-from-a-filter"></a>
### フィルターで録音が見つからない

All（すべて）を選んで検索を消去してください。Saved（保存済み）はブックマークを表示し、自動保存期間の設定とは独立しています。ブックマークしていない録音が、選択した保存ポリシーで削除対象になっていなかったか確認してください。

<a id="an-apk-will-not-update"></a>
### APK を更新できない

署名が一致しない場合、元の鍵で署名したビルドが必要です。バージョンコードを上げても別の署名者を上書きできません。ビルド・署名の問題を解決する間、現在のアプリはインストールしたままにしてください。

<a id="reporting-a-bug"></a>
### 不具合の報告

AVault のバージョン、Android のバージョン、端末モデル、通話アプリ、選択した取得・検出設定、再現手順を記載してください。可能な限り合成データを使います。実際の録音、伏せていない電話番号、デバッグ認証情報、Keystore の情報を公開の Issue に添付しないでください。

詳細は[トラブルシューティング](../docs/troubleshooting.md)と[サポート](../docs/SUPPORT.md)にあります。

<a id="validation-and-compatibility"></a>
## 検証と互換性

2.0.1 の更新版は固定された Gradle ツールチェーンでビルドし、**Samsung Galaxy A26、Android 16 / API 36** の既存の保管庫に上書きインストールしました。手動の UI 確認は独立したサンプルアプリで行い、PIN 解除、名前検索、Saved フィルター、プライバシー・ストレージへの移動、ライト・ダークの外観を確認しました。

ウェブサイトはデスクトップとスマートフォンの幅で、右から左の表記や非ラテン文字も含めて確認しました。生成ページでは、翻訳の完全性、ローカルアセットの動作、言語ごとの正規 URL、相互の言語代替リンク、20 言語のサイトマップを確認します。

この確認は、すべての Android 端末や通話アプリとの互換性を示すものではありません。**今回の更新では、実際の通話音声を取得するテストを実施していません。** 独立したセキュリティ監査、法的認証、専門顧客による推奨は主張していません。ダウンロードできる APK は、明示的にデバッグ署名の開発ビルドです。

<a id="website-and-product-images"></a>
## ウェブサイトと製品画像

製品ページは `docs/` の静的サイトで、GitHub Pages から公開されます。20 言語それぞれにクロール可能な独立 URL、翻訳済みコンテンツとメタデータ、相互の言語リンクがあります。アラビア語、ペルシア語、ウルドゥー語は右から左のレイアウトを使います。公開 GitHub API でスター数を更新し、利用できない場合は日付付きの静的スナップショットを表示します。

README には英語、スペイン語、フランス語、イタリア語、ドイツ語、アラビア語、簡体字中国語、タイ語、フィリピノ語、ベトナム語、ロシア語、日本語、ヒンディー語、ポルトガル語、インドネシア語、韓国語、トルコ語、ベンガル語、ウルドゥー語、ペルシア語があります。ページ上部の言語リンクを使ってください。翻訳は `translations/README.<language>.md` にあり、対応する製品ページにリンクします。

`tools/site-template.html` と `docs/locales/*.json` を編集し、`python tools/build_website.py` でページを再生成します。Python 標準ライブラリだけを使い、アセットとシステムフォントはローカルのものです。

```sh
python -m http.server 4173 --directory docs
```

`http://localhost:4173` を開きます。検索用メタデータには正規 URL、Open Graph / Twitter カード、SoftwareApplication 構造化データ、サイトマップ、robots ファイルが含まれます。公開ドメインを変更する場合は、正規オリジンとソーシャル画像の URL も一致させてください。

再現可能な撮影のため、`assembleScreenshots` は `.screenshots` アプリケーション ID の独立したサンプルアプリをビルドします。インストール済みの保管庫は更新せず、生成した無音と架空の連絡先を使います。`com.kitsumed.shizucallrecorder.screenshots.ScreenshotActivity` を、`screen` 文字列 extra に `library`、`lock`、`settings` のいずれかを指定して起動します。サンプル専用の PIN は `2468` です。この版は製品画像と手動 UI 確認用で、日常の録音用ではありません。

<a id="contribute"></a>
## 貢献

Issue、再現可能な互換性報告、目的を絞ったプルリクエストを歓迎します。貢献前に [CONTRIBUTING.md](../CONTRIBUTING.md) をお読みください。セキュリティの問題では、公開 Issue に機密情報を書く代わりに、利用できる場合は[非公開の脆弱性報告](https://github.com/arpanjot-coding/AVault/security/advisories/new)を使ってください。

<a id="responsible-use-warranty-and-liability"></a>
## 責任ある使用、保証、責任

AVault は主に**適法な研究、教育、同意に基づく評価**を目的として提供されます。アクセスと録音を許可された端末、アカウント、会話だけで使用してください。録音前に必要な参加者の同意を得て、必要な告知を行ってください。アプリはこれらを代行しません。

違法な傍受、法的許可のない隠れた監視、嫌がらせ、ストーカー行為、不正アクセス、録音の違法な収集・開示には使用しないでください。研究と呼ぶだけで録音の許可が得られるわけではありません。導入、許可、録音の選択、保存、安全性、共有は引き続き利用者の責任です。

ソフトウェアと文書は現状のまま提供され、適合性、正確性、無停止の動作、録音の完全性、法令遵守、あらゆる脅威への安全性を保証しません。適用法と該当ライセンスで認められる範囲で、著作者、貢献者、配布者は、使用、使用不能、データ喪失、開示、悪用に起因する保証および責任を否認します。これらの表示は、法律上排除できない権利や責任を排除せず、明示された書面による保証も変更しません。

[DISCLAIMER.md](../DISCLAIMER.md) 全文をお読みください。これらの表示は想定用途と責任分担を説明するもので、責任を免れることを保証したり、既存のオープンソースライセンスの許諾に研究専用という制限を加えたりするものではありません。

<a id="licensing-notes"></a>
## ライセンスに関する注意

リポジトリには現在 [MIT LICENSE ファイル](../LICENSE)が含まれていますが、多くのソースファイルには **GPL-3.0-or-later** の表示があります。ファイルに適用される表示、上流のライセンス、依存関係の条件を尊重する必要があり、最上位のファイルがそれらの義務を取り除くと解釈してはいけません。既存のソース表示に対応する[標準 GPL v3 本文](../LICENSES/GPL-3.0-or-later.txt)も含まれています。

今回の更新では元のライセンスファイルとソース表示を保持します。著作権の帰属を解決したり、組み合わせたアプリを再ライセンスしたりするものではありません。プロジェクト全体を単一のライセンスとして示すには、リポジトリ全体のライセンス表示についてメンテナーによる明確化がなお必要です。[MIT 参照本文](https://opensource.org/license/mit)と [GPL v3 参照本文](https://opensource.org/license/gpl-3.0)はいずれも、適用法に従う保証・責任の規定を含みます。

</div>
