<div lang="ja" dir="ltr">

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
  <a href="https://www.humnod.com/products/avault">ウェブサイト</a> ·
  <a href="https://www.humnod.com/products/avault#downloads">ダウンロード</a> ·
  <a href="../docs/SETUP.md">導入と設定</a> ·
  <a href="../SECURITY.md">セキュリティ</a>
</p>

AVault は、無料でオープンソースの Android 通話録音アプリ兼暗号化音声保管庫です。録音を整理し、必要な会話をすばやく見つけ、ライブラリに残す内容を自分で選べます。

> **想定用途：** 録音する権限を持つ端末や会話で行う、適法な研究、教育、同意に基づく評価。AVault が代わりに同意を取得したり、法的な許可を判断したりすることはありません。本ソフトウェアは、適用されるライセンス表示と法律上排除できない規定に従い、現状のまま提供されます。使用前に[使用、保証、責任に関する免責事項](../DISCLAIMER.md)をお読みください。

**Android 11+** · [AVault 2.2.0 (49)](https://www.humnod.com/products/avault#downloads) · [AVault Helper 1.0.13 (14)](https://www.humnod.com/products/avault/helper)

<a id="a-look-inside"></a>
## アプリの画面

<p align="center">
  <img src="../docs/assets/current/recents.png" alt="AVault · Recents" width="30%">
  <img src="../docs/assets/current/call.png" alt="AVault · Call" width="30%">
  <img src="../docs/assets/current/vault.png" alt="AVault · Vault" width="30%">
</p>

<a id="contents"></a>
## 目次

- [機能](#features)
- [インストールと AVault Helper の設定](#get-started)
- [設定リファレンス](#configuration-reference)
- [暗号化形式と鍵管理](#encryption-format-and-key-management)
- [プライバシーとセキュリティの範囲](#privacy-accurately-described)
- [ソースからのビルド](#build-from-source)
- [トラブルシューティング](#troubleshooting)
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

1. HumNod から [AVault](https://www.humnod.com/products/avault#downloads) をインストールし、デフォルトの電話アプリに設定します。通話の前に自動録音の設定を確認し、参加者全員の同意を得てください。
2. 録音する場合は、同じ端末に HumNod から [AVault Helper](https://www.humnod.com/products/avault/helper) もインストールし、画面の案内に従って Wi-Fi または USB でペア設定します。他のアプリでの通話の録音は保管庫にのみ表示されます。端末やアプリによっては音声を取得できないため、全員の同意を得て録音を試してください。

[Wi-Fi / USB](../docs/SETUP.md#connect-avault-helper) · [AVault Helper · VoIP](../docs/SETUP.md#calls-in-other-apps)

<a id="updating-an-existing-vault"></a>
### 既存の保管庫の更新

現在のインストールに対応する APK を上書きインストールします。既存のアプリデータと署名鍵を保持してください。アンインストール、ストレージの消去、Keystore へのアクセス喪失により、暗号化された録音を復元できなくなる場合があります。アプリの PIN は、音声暗号鍵を独立して復元するための鍵ではありません。

<a id="configuration-reference"></a>
## 設定リファレンス

録音ルールやプライバシー設定を見つけやすいように、設定は作業別にまとめられています。

<a id="recording"></a>
### 録音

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
- AVault Helper の接続設定を確認し、構成に必要な権限だけを許可します。

アプリ PIN と生体認証は、どちらかを選べるアクセス手段です。AVault は多要素認証として両方を要求しません。PIN は画面へのアクセスを制御し、録音の鍵の導出には使いません。

<a id="storage"></a>
### ストレージ

自動削除は任意です。選べる保存期間は **7、14、30、60、90、180、365 日**です。自動削除が現在有効かどうかにかかわらず、ブックマークした録音は自動クリーンアップの対象外です。ブックマークは手動削除や端末・アプリデータの喪失を防ぎません。

クリーンアップは、アプリ起動時と設定内の操作から実行できます。選んだ期間を、リアルタイムの削除を保証する期限と考えないでください。削除は通常のファイル削除であり、フラッシュストレージの認証済みデータ消去ではありません。

<a id="appearance-and-advanced"></a>
### 外観と詳細設定

外観設定でライト、ダーク、システム連動、対応するダイナミックカラーを選べます。詳細設定には診断機能とプロジェクト情報があります。診断ログには機密情報が含まれる場合があるため、報告を共有する前に確認し、伏せてください。

<a id="encryption-format-and-key-management"></a>
## 暗号化形式と鍵管理

現在の `.vault` 形式は [VaultEncryptionManager](../app/src/main/java/io/avault/dialer/system/security/VaultEncryptionManager.kt) で実装されています。

- **バイト 0–7：** 8 バイトの ASCII ヘッダー `AVAULT01`。
- **バイト 8–19：** 12 バイトのランダムな初期化ベクトル。
- **残りのバイト：** AES-GCM 暗号文と、その後に続く 128 ビットの認証タグ。
- **暗号方式：** `AES/GCM/NoPadding`、256 ビット AES 鍵を使用。
- **鍵プロバイダー：** `AndroidKeyStore`、エイリアスは `AVaultMasterEncryptionKey`。

認証失敗は暗号実装が報告します。拡張子や認識可能なヘッダーだけでは、ファイルが有効で復号可能とは判断できません。`.vault` ファイルは、持ち運びできるパスワード保護バックアップではありません。復号には、関連付けられた端末・アプリの Keystore 鍵が必要です。

アプリは StrongBox を必須とせず、独自の証明も行いません。ハードウェアによる保護は端末に依存します。侵害された OS、侵害されたアプリプロセス、特権デバッグアクセス、ロック解除済みのセッションを使える人への保護は保証しません。

アプリ PIN のハッシュには **PBKDF2-HMAC-SHA256**、ランダムな 16 バイトのソルト、**150,000 回の反復**、256 ビットの導出値を使います。旧式の SHA-256 ハッシュは認証成功後に更新されます。失敗した試行ではアプリが管理する待機時間が発生しますが、ハードウェアが強制する指数的なロックアウトではありません。[AppLockManager](../app/src/main/java/io/avault/dialer/system/security/AppLockManager.kt) を参照してください。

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
./gradlew :app:assembleDebug :helper:assembleDebug
```

Windows PowerShell の場合：

```powershell
.\gradlew.bat :app:assembleDebug :helper:assembleDebug
```

- AVault · `app/build/outputs/apk/debug/`
- AVault Helper · `helper/build/outputs/apk/debug/`

既存インストールの更新には同じ署名鍵が必要です。署名の不一致を回避するために既存の保管庫をアンインストールしないでください。アプリデータと Keystore 鍵が削除されます。公式リリースビルドにはプロジェクトのリリース署名情報が必要で、ローカルのデバッグビルドは開発用鍵を使います。

<a id="troubleshooting"></a>
## トラブルシューティング

<a id="the-phone-is-not-detected"></a>
### 端末が検出されない

USB ケーブル、USB デバッグの設定、端末上でのコンピューターの許可を確認してください。`adb devices -l` で対象のシリアル番号が接続済みと表示される必要があります。オフラインのエミュレーターは別の対象です。両方が表示される場合、実機を明示的に選んでください。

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
