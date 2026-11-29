<div lang="de" dir="ltr">

<p align="center">
  <a href="https://arpanjot-coding.github.io/AVault/de/">
    <img src="../docs/assets/social-card.jpg" alt="AVault — Bewahre das Gespräch. Behalte die Kontrolle. Ein privater Audiotresor für Android." width="100%">
  </a>
</p>

<h1 align="center">AVault</h1>
<!-- README_LANGUAGES_START -->
<p align="center">
  <a href="../README.md" lang="en"><bdi>English</bdi></a> ·
  <a href="README.es.md" lang="es"><bdi>Español</bdi></a> ·
  <a href="README.fr.md" lang="fr"><bdi>Français</bdi></a> ·
  <a href="README.it.md" lang="it"><bdi>Italiano</bdi></a> ·
  <strong><bdi>Deutsch</bdi></strong> ·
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
  <a href="README.tr.md" lang="tr"><bdi>Türkçe</bdi></a> ·
  <a href="README.bn.md" lang="bn"><bdi>বাংলা</bdi></a> ·
  <a href="README.ur.md" lang="ur"><bdi>اردو</bdi></a> ·
  <a href="README.fa.md" lang="fa"><bdi>فارسی</bdi></a>
</p>
<!-- README_LANGUAGES_END -->
<p align="center">Ein privater Ort für deine Gespräche.</p>
<p align="center">
  <a href="https://arpanjot-coding.github.io/AVault/de/">Website</a> ·
  <a href="https://github.com/arpanjot-coding/AVault/releases/latest">Herunterladen</a> ·
  <a href="../docs/configuration.md">Einrichtung und Konfiguration</a> ·
  <a href="../SECURITY.md">Sicherheit</a>
</p>

AVault ist ein kostenloser, quelloffener Anrufrekorder und verschlüsselter Audiotresor für Android. Ordne deine Aufnahmen, finde ein Gespräch schnell wieder und entscheide, was in deiner Bibliothek bleibt.

> **Vorgesehene Nutzung:** rechtmäßige Forschung, Bildung und einwilligungsbasierte Evaluierung auf Geräten und bei Gesprächen, zu deren Aufzeichnung du berechtigt bist. AVault holt keine Einwilligung ein und stellt nicht für dich fest, ob eine rechtliche Erlaubnis vorliegt. Die Software wird im vorliegenden Zustand bereitgestellt, vorbehaltlich der geltenden Lizenzhinweise und zwingender gesetzlicher Vorschriften. Lies vor der Nutzung den [Hinweis zu Nutzung, Gewährleistung und Haftung](../DISCLAIMER.md).

Die App verwendet **Shizuku** für Systemzugriff ohne Root. Sie lässt sich auf **Android 11 (API 30) und neuer** installieren; die Aufnahmeunterstützung hängt vom Telefon, der Android-Version, der Audioquelle und der Anruf-App ab. Erstelle eine Testaufnahme, bevor du dich auf deine Einrichtung verlässt.

<a id="a-look-inside"></a>
## Ein Blick in die App

<p align="center">
  <img src="../docs/assets/library.webp" alt="AVault-Bibliothek mit Beispielaufnahmen, Suche, Filtern und Lesezeichen" width="29%">
  &nbsp;
  <img src="../docs/assets/lock.webp" alt="PIN-Sperrbildschirm von AVault" width="29%">
  &nbsp;
  <img src="../docs/assets/settings.webp" alt="Nach Kategorien gruppierte AVault-Einstellungen" width="29%">
</p>
<p align="center"><sub>Echte Bildschirmansichten der Android-App. Kontakte und Aufnahmen sind beispielhafte Daten zur Veranschaulichung.</sub></p>

<a id="contents"></a>
## Inhalt

- [Funktionen](#features)
- [Installation und Shizuku-Einrichtung](#get-started)
- [Konfigurationsreferenz](#configuration-reference)
- [Funktionsweise der Anwendung](#how-the-application-works)
- [Verschlüsselungsformat und Schlüsselverwaltung](#encryption-format-and-key-management)
- [Grenzen von Datenschutz und Sicherheit](#privacy-accurately-described)
- [Aus dem Quellcode bauen](#build-from-source)
- [Fehlerbehebung](#troubleshooting)
- [Validierung und Kompatibilität](#validation-and-compatibility)
- [Website und Übersetzungen](#website-and-product-images)
- [Verantwortungsvolle Nutzung, Gewährleistung und Haftung](#responsible-use-warranty-and-liability)
- [Lizenzhinweise](#licensing-notes)

<a id="features"></a>
## Funktionen

<!-- APP_FEATURES_START -->
- **Sprache.** Benutzeroberfläche und Benachrichtigungen in 20 Sprachen.
- **Aufnahmen manuell starten.** Tippe während eines eingehenden oder ausgehenden Anrufs in der AVault-Benachrichtigung auf Starten. Übersprungene Anrufe erzeugen keine Aufnahme.
- **Aufnahme exportieren (Original-Audio / MP3 / WAV).** Wähle ein Audioformat. Die exportierte Kopie ist unverschlüsselt; deine Aufnahme bleibt im Tresor.
<!-- APP_FEATURES_END -->

- **Eine geordnete Bibliothek.** Suche nach Kontakt, Telefonnummer oder App, mit Filtern für Telefonanrufe, unterstützte Anruf-Apps und gespeicherte Aufnahmen.
- **Verschlüsseltes Audio.** Wenn aktiviert, verschlüsselt AES-256-GCM die Aufnahmen mit Schlüsseln, die Android Keystore verwaltet. Die Hardwareabsicherung hängt vom Gerät ab.
- **App-Sperre.** Schütze den Zugriff mit einer eigenen PIN oder unterstützter biometrischer/Geräteauthentifizierung. Konfiguriere die automatische Sperre und den Bildschirmschutz.
- **Deine Aufbewahrungsregeln.** Wähle einen Zeitraum für die automatische Löschung oder lasse sie ausgeschaltet. Lesezeichen nehmen Aufnahmen von der automatischen Bereinigung aus.
- **Wiedergabe und Teilen.** Höre Aufnahmen in der App an oder teile ausdrücklich eine Audiokopie mit einer anderen App.
- **Eine durchdachte Oberfläche.** Eine gut lesbare Bibliothek, gruppierte Einstellungen und Unterstützung für die vorhandenen Einstellungen zu hellen, dunklen und dynamischen Farben.
- **Hochformat auf Telefonen.** Bibliothek, Einstellungen, Einrichtung und Sperrbildschirm bleiben aufrecht, wenn du das Telefon drehst. Der Dialog zum Löschen von Aufnahmen verwendet dieselbe Ausrichtung.

<a id="get-started"></a>
## Erste Schritte

1. Lade eine APK von [GitHub Releases](https://github.com/arpanjot-coding/AVault/releases/latest) herunter und installiere sie auf deinem Telefon.
2. Installiere [Shizuku](https://shizuku.rikka.app/) und folge der [Einrichtungsanleitung](https://shizuku.rikka.app/guide/setup/), um den Dienst über drahtloses Debugging oder ADB zu starten.
3. Öffne AVault, lies den Hinweis beim ersten Start und folge der Berechtigungscheckliste. Autorisiere AVault in Shizuku.
4. Wähle Aufnahmeregeln, Verschlüsselung, App-Sperre und Aufbewahrungseinstellungen. Erstelle eine Testaufnahme und prüfe beide Seiten des Gesprächs.

Nach einem Neustart des Telefons muss Shizuku möglicherweise erneut gestartet werden. Anruf-Apps von Drittanbietern können die Aufnahme einschränken oder stumme/einseitige Aufnahmen erzeugen. Siehe die [Konfigurationsanleitung](../docs/configuration.md) und die [Anleitung zur Fehlerbehebung](../docs/troubleshooting.md).

<a id="wireless-debugging"></a>
### Drahtloses Debugging

Verwende den Kopplungsablauf von Shizuku auf einem unterstützten Android-Gerät. Verbinde dich mit einem vertrauenswürdigen WLAN, aktiviere die Entwickleroptionen und drahtloses Debugging und folge dann den Kopplungsanweisungen in Shizuku. Starte den Dienst und autorisiere AVault, wenn du dazu aufgefordert wirst. Veröffentliche weder einen Kopplungscode noch Verbindungsdaten für das Debugging.

<a id="usb--adb"></a>
### USB / ADB

Aktiviere USB-Debugging und bestätige den Computer auf deinem Telefon. Prüfe, dass ADB das gewünschte Gerät als `device` aufführt, nicht als `unauthorized` oder `offline`:

```sh
adb devices -l
```

Nach der Installation von Shizuku lautet der dokumentierte USB-Startbefehl:

```sh
adb shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh
```

Verwende die aktuellen Anweisungen der Shizuku-App, wenn der Startpfad abweicht. Die Autorisierung bleibt eine Entscheidung auf dem Gerät. Wenn mehrere Geräte angeschlossen sind, verwende `adb -s DEVICE_SERIAL ...` für Installation und Diagnose.

<a id="updating-an-existing-vault"></a>
### Einen vorhandenen Tresor aktualisieren

Installiere eine kompatible APK über die aktuelle Installation. Bewahre die vorhandenen App-Daten und den Signaturschlüssel auf. Deinstallation, Löschen des Speichers oder Verlust des Keystore-Zugriffs können verschlüsselte Aufnahmen unwiederbringlich machen. Die App-PIN ist kein unabhängiger Wiederherstellungsschlüssel für den Audioverschlüsselungsschlüssel.

<a id="configuration-reference"></a>
## Konfigurationsreferenz

Die Einstellungen sind nach Aufgaben gruppiert, damit Aufnahmeregeln und Datenschutzeinstellungen leichter zu finden sind.

<a id="recording"></a>
### Aufnahme

- Wähle die unterstützte Methode zur Anruferkennung. InCallService und die Erkennung des Telefonstatus haben unterschiedliche Berechtigungsanforderungen.
- Schalte die automatische Aufnahme für eingehende und ausgehende Anrufe aus, damit auf ein Tippen auf **Starten** in der AVault-Benachrichtigung gewartet wird. Die Aufnahme beginnt beim Tippen und wird beim Auflegen gespeichert. Übersprungene Anrufe erzeugen keine Aufnahmen.
- Konfiguriere die automatische Aufnahme für eingehende und ausgehende Anrufe getrennt.
- Schließe anonyme Anrufer, internationale Anrufe und ausgewählte Kontakte ein oder aus, sofern der gewählte Modus die erforderlichen Informationen liefert.
- Aktiviere die Aufnahme von Drittanbieteranrufen erst, nachdem du die jeweilige Anruf-App getestet hast. Die Integration mit Android Telecom garantiert nicht, dass beide Audiorichtungen erfasst werden können.
- Wähle Benachrichtigungen nach Anrufen, Vibration, Ausgabeformat und weitere Aufnahmeeinstellungen.

Die Identität des Anrufers kann verspätet oder gar nicht verfügbar sein. Filter hängen von den Informationen ab, die Android und die Anruf-App bereitstellen; sie sind kein Mechanismus zur Einhaltung rechtlicher Vorschriften.

<a id="audio"></a>
### Audio

Die Aufnahme-Engine bietet Opus- und AAC-Encoderfamilien, abhängig von den vom Gerät bereitgestellten Codecs. Wähle eine unterstützte Quelle, einen Codec, eine Bitrate und eine Kanalkonfiguration. Niedrigere Bitraten verkleinern Dateien, können aber die Qualität verringern oder sich je nach Encoder unterschiedlich verhalten. Aufnahmen mit getrennten Kanälen hängen vom ausgewählten Erfassungsweg und Codec ab.

Ändere jeweils nur eine Audioeinstellung und prüfe eine kurze, autorisierte Aufnahme vor einer längeren Sitzung. Stille auf einer Seite ist ein zu untersuchendes Kompatibilitätsproblem und kein Beleg für eine erfolgreiche Aufnahme in beide Richtungen.

<a id="privacy"></a>
### Datenschutz

- Aktiviere die App-Sperre und richte eine eigene vierstellige PIN ein.
- Wähle die unterstützte biometrische/Geräteauthentifizierung und das Zeitlimit für die automatische Sperre.
- Aktiviere die Aufnahmeverschlüsselung und die Datenschutzoption für Bildschirm und zuletzt verwendete Apps.
- Prüfe die Shizuku-Verbindungsoptionen und erteile nur die Berechtigungen, die deine Konfiguration benötigt.

App-PIN und Biometrie sind alternative Zugriffsmethoden; AVault verlangt sie nicht gemeinsam als Mehrfaktorauthentifizierung. Die PIN schützt den Zugang zur Oberfläche, statt den Aufnahmeschlüssel abzuleiten.

<a id="storage"></a>
### Speicher

Automatisches Löschen ist optional. Verfügbare Aufbewahrungszeiträume sind **7, 14, 30, 60, 90, 180 und 365 Tage**. Mit Lesezeichen versehene Aufnahmen sind von der automatischen Bereinigung ausgenommen, unabhängig davon, ob automatisches Löschen gerade aktiviert ist. Ein Lesezeichen verhindert keine manuelle Löschung und schützt nicht vor Verlust von Geräte- oder App-Daten.

Die Bereinigung kann beim App-Start und über die Aktion in den Einstellungen ausgeführt werden. Betrachte den gewählten Zeitraum nicht als garantierte Löschfrist in Echtzeit. Die Löschung ist eine gewöhnliche Dateientfernung, keine zertifizierte Datenbereinigung von Flash-Speicher.

<a id="appearance-and-advanced"></a>
### Darstellung und erweiterte Einstellungen

Wähle über die Darstellungseinstellungen helle, dunkle, System- oder unterstützte dynamische Farben. Erweiterte Einstellungen enthalten Diagnosefunktionen und Projektinformationen. Diagnoseprotokolle können sensible Angaben enthalten: Prüfe und schwärze sie, bevor du einen Bericht teilst.

<a id="how-the-application-works"></a>
## Funktionsweise der Anwendung

AVault ist eine Android-Anwendung mit Kotlin / Jetpack Compose, Material 3-Komponenten und einer separaten Integration mit einem privilegierten Shell-Dienst.

1. **Anruferkennung:** InCallService oder ein Empfänger für den Telefonstatus meldet Änderungen des Anrufstatus.
2. **Entscheidung:** RecordingDecisionEngine wendet die konfigurierten Aufnahmeregeln und die verfügbaren Anruferinformationen an.
3. **Erfassung:** RecordingForegroundService koordiniert die Aufnahme über den Shizuku-Shell-Dienst und den ausgewählten Audioerfassungsweg.
4. **Kodierung:** Der gewählte Android-Medienencoder erzeugt eine Audiodatei. Die Aufnahme hängt vom Verhalten der Plattform und der Anruf-App ab.
5. **Abschluss:** Bei aktivierter Verschlüsselung versucht der Dienst, die fertige Audiodatei in einen `.vault`-Container zu verschlüsseln und das Original zu entfernen. Während der Erfassung oder bei einem Verschlüsselungsfehler können unverschlüsselte Daten vorhanden sein; dies ist kein direkt verschlüsselter Datenstrom vom Mikrofon.
6. **Indizierung:** CallLogRepository speichert den Aufnahmeindex dauerhaft und veröffentlicht Bibliotheksaktualisierungen für die Oberfläche.
7. **Wiedergabe / Export:** Die Oberfläche fordert zur Wiedergabe oder zum ausdrücklichen Teilen eine temporäre Entschlüsselung an. Diese temporären Kopien haben einen anderen Schutz und eine andere Lebensdauer als das verschlüsselte Original.

Wichtige Quellcodebereiche:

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

Die Stubs des versteckten Frameworks erfüllen Referenzen zur Kompilierungszeit; das eigentliche Android-Framework liefert die Implementierungen zur Laufzeit. Der Screenshot-Build hat eine eigene Anwendungs-ID und aktualisiert den normalen Tresor nicht.

<a id="encryption-format-and-key-management"></a>
## Verschlüsselungsformat und Schlüsselverwaltung

Das aktuelle `.vault`-Format wird von [VaultEncryptionManager](../app/src/main/java/com/kitsumed/shizucallrecorder/system/security/VaultEncryptionManager.kt) implementiert:

- **Bytes 0–7:** acht Byte langer ASCII-Header `AVAULT01`.
- **Bytes 8–19:** zufälliger Initialisierungsvektor mit 12 Byte.
- **Verbleibende Bytes:** AES-GCM-Geheimtext, gefolgt vom 128-Bit-Authentifizierungstag.
- **Verschlüsselungsverfahren:** `AES/GCM/NoPadding`, mit einem 256-Bit-AES-Schlüssel.
- **Schlüsselanbieter:** `AndroidKeyStore`, Alias `AVaultMasterEncryptionKey`.

Authentifizierungsfehler werden von der kryptografischen Implementierung gemeldet. Eine Dateiendung oder ein erkannter Header allein beweist nicht, dass eine Datei gültig oder entschlüsselbar ist. Eine `.vault`-Datei ist keine portable, passwortgeschützte Sicherung; zur Entschlüsselung ist der zugehörige Geräte-/App-Keystore-Schlüssel erforderlich.

Die App verlangt StrongBox nicht und bestätigt es auch nicht unabhängig. Die Hardwareabsicherung hängt vom Gerät ab. Sie verspricht keinen Schutz vor einem kompromittierten Betriebssystem, einem kompromittierten App-Prozess, privilegiertem Debugging-Zugriff oder einer Person, die eine entsperrte Sitzung verwenden kann.

App-PIN-Hashes verwenden **PBKDF2-HMAC-SHA256**, ein zufälliges Salt mit 16 Byte, **150,000 Iterationen** und einen abgeleiteten 256-Bit-Wert. Ältere SHA-256-Hashes werden nach erfolgreicher Überprüfung aktualisiert. Fehlversuche lösen eine von der Anwendung verwaltete Wartezeit aus; es handelt sich nicht um eine hardwareseitig erzwungene exponentielle Sperre. Siehe [AppLockManager](../app/src/main/java/com/kitsumed/shizucallrecorder/system/security/AppLockManager.kt).

<a id="privacy-accurately-described"></a>
## Datenschutz, präzise beschrieben

Der Tresor schützt gespeichertes Audio; er verspricht keinen Schutz vor jeder Bedrohung. Bei der Wiedergabe wird Audio in eine temporäre Datei im privaten App-Cache entschlüsselt. Beim Teilen entsteht eine entschlüsselte Kopie für die empfangende App. Eine geteilte Kopie liegt außerhalb des Tresorschutzes.

Die App-Sperre kontrolliert den Zugriff auf die AVault-Oberfläche. Der Verschlüsselungsschlüssel wird separat über Android Keystore verwaltet und nicht aus deiner App-PIN abgeleitet. Ein kompromittiertes oder entsperrtes Gerät kann diese Schutzmaßnahmen schwächen. Das Löschen einer Datei garantiert keine forensisch sichere Löschung auf Flash-Speicher.

Lies [SECURITY.md](../SECURITY.md) für Implementierungsdetails und Einschränkungen. Zeichne nur auf, wenn du über die erforderliche Erlaubnis und Einwilligung verfügst.

<a id="build-from-source"></a>
## Aus dem Quellcode bauen

Verwende JDK 17 oder neuer, Android SDK Platform 37 und die standardmäßigen Android-SDK-Build-Tools. Die Stubs des versteckten Frameworks sind in diesem Repository enthalten; ein zusätzlicher Klon ist nicht erforderlich.

```sh
git clone https://github.com/arpanjot-coding/AVault.git
cd AVault
```

Setze `ANDROID_HOME` auf dein SDK oder füge den Pfad als `sdk.dir` in einer nicht versionierten Datei `local.properties` hinzu. Der Gradle-Wrapper lädt die festgelegte Gradle-Version herunter und prüft die konfigurierte SHA-256-Prüfsumme.

Unter macOS / Linux:

```sh
./gradlew assembleDebug
```

Unter Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

Die APK wird unter `app/build/outputs/apk/debug/app-debug.apk` geschrieben.

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Das Aktualisieren einer vorhandenen Installation erfordert denselben Signaturschlüssel. Deinstalliere keinen bestehenden Tresor, um eine abweichende Signatur zu umgehen: Dadurch werden die App-Daten und ihre Keystore-Schlüssel entfernt. Offizielle Release-Builds benötigen die Release-Signaturdaten des Projekts; ein lokaler Debug-Build verwendet einen Entwicklungsschlüssel.

<a id="troubleshooting"></a>
## Fehlerbehebung

<a id="the-phone-is-not-detected"></a>
### Das Telefon wird nicht erkannt

Prüfe das USB-Kabel, die USB-Debugging-Einstellung und die Computerautorisierung auf dem Gerät. `adb devices -l` muss die gewünschte Seriennummer als verbunden anzeigen. Ein Offline-Emulator ist ein separates Ziel; wähle ausdrücklich das physische Telefon, wenn beide aufgeführt sind.

<a id="shizuku-is-not-available"></a>
### Shizuku ist nicht verfügbar

Öffne Shizuku und prüfe, dass der Dienst läuft. Starte ihn nach einem Geräteneustart bei Bedarf erneut, kehre zu AVault zurück und autorisiere die Verbindung. Der Verbindungsstatus der Bibliothek wird bei der Rückkehr und bei Änderungen der Binder-Verbindung aktualisiert.

<a id="a-recording-is-silent-or-one-sided"></a>
### Eine Aufnahme ist stumm oder einseitig

Prüfe Android-Version, Gerätemodell, Anruf-App, Erkennungsmodus, Erfassungsquelle und Codec. Versuche eine andere unterstützte Erfassungskonfiguration und einen kurzen Anruf mit Erlaubnis. Beschränkungen von Android und Drittanbieter-Apps können eine funktionierende Konfiguration verhindern.

<a id="a-recording-will-not-play"></a>
### Eine Aufnahme lässt sich nicht abspielen

Bewahre das verschlüsselte Original auf. Prüfe, dass es zur aktuellen Installation und zum aktuellen Keystore-Schlüssel gehört. Eine beschädigte Datei, eine unvollständige Aufnahme, ein fehlender Schlüssel oder ein nicht unterstütztes Medienformat können die Wiedergabe verhindern. Lösche den Tresor oder den App-Speicher nicht als vermeintlich schnelle Fehlerbehebung.

<a id="the-recording-is-missing-from-a-filter"></a>
### Eine Aufnahme fehlt in einem Filter

Wähle Alle und lösche den Suchbegriff. Gespeichert zeigt Lesezeichen an und ist unabhängig davon, ob die automatische Aufbewahrung aktiviert ist. Prüfe, ob eine Aufnahme ohne Lesezeichen unter die gewählte Aufbewahrungsrichtlinie fiel.

<a id="an-apk-will-not-update"></a>
### Eine APK lässt sich nicht aktualisieren

Eine abweichende Signatur erfordert einen mit dem ursprünglichen Schlüssel signierten Build. Ein höherer Versionscode kann eine andere Signaturidentität nicht übergehen. Lasse die aktuelle App installiert, während du das Build-/Signaturproblem behebst.

<a id="reporting-a-bug"></a>
### Einen Fehler melden

Gib AVault-Version, Android-Version, Gerätemodell, Anruf-App, gewählte Erfassungs-/Erkennungskonfiguration und reproduzierbare Schritte an. Verwende nach Möglichkeit synthetische Daten. Hänge keine echten Aufnahmen, ungeschwärzten Telefonnummern, Debugging-Zugangsdaten oder Keystore-Daten an eine öffentliche Fehlermeldung an.

Weitere Einzelheiten findest du unter [Fehlerbehebung](../docs/troubleshooting.md) und [Support](../docs/SUPPORT.md).

<a id="validation-and-compatibility"></a>
## Validierung und Kompatibilität

Die Überarbeitung 2.0.1 wurde mit der festgelegten Gradle-Toolchain gebaut und auf einem **Samsung Galaxy A26, Android 16 / API 36** über einen bestehenden Tresor installiert. Manuelle Oberflächenprüfungen verwendeten eine isolierte Beispiel-App und umfassten PIN-Entsperrung, Namenssuche, den Filter Gespeichert, die Navigation zu Datenschutz/Speicher und die helle/dunkle Darstellung.

Die Website wurde bei Desktop- und Telefonbreiten geprüft, einschließlich von rechts nach links verlaufender und nichtlateinischer Schriften. Die generierten Seiten werden auf vollständige Übersetzungen, funktionierende lokale Ressourcen, kanonische URLs je Sprache, wechselseitige Sprachalternativen und eine Sitemap mit 20 Sprachen geprüft.

Diese Prüfungen belegen keine Kompatibilität mit jedem Android-Telefon oder jeder Anruf-App. **Bei dieser Überarbeitung wurde kein Test zur Audioerfassung eines echten Anrufs durchgeführt.** Es wird weder ein unabhängiges Sicherheitsaudit noch eine rechtliche Zertifizierung oder Empfehlung professioneller Kunden behauptet. Die herunterladbare APK ist ausdrücklich ein mit Debug-Schlüssel signierter Entwicklungsbuild.

<a id="website-and-product-images"></a>
## Website und Produktbilder

Die Produktseite ist eine statische Website in `docs/`, veröffentlicht über GitHub Pages. Sie bietet 20 Sprachen mit eigenen crawlbaren URLs, übersetzten Inhalten und Metadaten sowie wechselseitigen Sprachlinks. Arabisch, Persisch und Urdu verwenden Layouts von rechts nach links. Die öffentliche GitHub-API aktualisiert die Sternezahl; bei Nichtverfügbarkeit wird eine datierte statische Momentaufnahme verwendet.

Die README ist auf Englisch, Spanisch, Französisch, Italienisch, Deutsch, Arabisch, vereinfachtem Chinesisch, Thai, Filipino, Vietnamesisch, Russisch, Japanisch, Hindi, Portugiesisch, Indonesisch, Koreanisch, Türkisch, Bengalisch, Urdu und Persisch verfügbar. Verwende die Sprachlinks oben auf dieser Seite. Die Übersetzungen liegen unter `translations/README.<language>.md` und verlinken auf die passende Produktseite.

Bearbeite `tools/site-template.html` und `docs/locales/*.json` und generiere die Seiten anschließend mit `python tools/build_website.py` neu. Es wird nur die Python-Standardbibliothek verwendet; Ressourcen und Systemschriften sind lokal.

```sh
python -m http.server 4173 --directory docs
```

Öffne `http://localhost:4173`. Die Suchmetadaten enthalten eine kanonische URL, eine Open-Graph-/Twitter-Karte, strukturierte SoftwareApplication-Daten, Sitemap und robots-Datei. Halte den kanonischen Ursprung und die URLs der Social-Media-Bilder aufeinander abgestimmt, falls sich die öffentliche Domain ändert.

Für reproduzierbare Produktaufnahmen erstellt `assembleScreenshots` eine isolierte Beispiel-App mit der Anwendungs-ID `.screenshots`. Sie aktualisiert den installierten Tresor nicht und verwendet erzeugte Stille sowie fiktive Kontakte. Starte `com.kitsumed.shizucallrecorder.screenshots.ScreenshotActivity` mit einem String-Extra `screen` mit dem Wert `library`, `lock` oder `settings`. Die ausschließlich für das Beispiel vorgesehene PIN lautet `2468`. Diese Ausgabe dient Produktbildern und manuellen Oberflächenprüfungen, nicht der täglichen Aufnahme.

<a id="contribute"></a>
## Mitwirken

Fehlermeldungen, reproduzierbare Kompatibilitätsberichte und gezielte Pull Requests sind willkommen. Lies vor dem Mitwirken [CONTRIBUTING.md](../CONTRIBUTING.md). Nutze bei Sicherheitsproblemen die [private Meldung von Sicherheitslücken](https://github.com/arpanjot-coding/AVault/security/advisories/new), sofern verfügbar, statt sensible Einzelheiten in einem öffentlichen Issue zu veröffentlichen.

<a id="responsible-use-warranty-and-liability"></a>
## Verantwortungsvolle Nutzung, Gewährleistung und Haftung

AVault wird vorrangig für **rechtmäßige Forschung, Bildung und einwilligungsbasierte Evaluierung** angeboten. Nutze es nur auf Geräten, Konten und bei Gesprächen, auf die du zugreifen und die du aufzeichnen darfst. Hole vor der Aufnahme alle erforderlichen Einwilligungen der Beteiligten ein und erteile erforderliche Hinweise; die App übernimmt dies nicht für dich.

Verwende es nicht für rechtswidriges Abhören, verdeckte Überwachung ohne rechtliche Befugnis, Belästigung, Stalking, unbefugten Zugriff oder rechtswidriges Sammeln/Offenlegen von Aufnahmen. Die Bezeichnung als Forschung begründet keine Aufnahmeberechtigung. Du bleibst für deinen Einsatz, Berechtigungen, Aufnahmeentscheidungen, Aufbewahrung, Sicherheit und Weitergabe verantwortlich.

Software und Dokumentation werden im vorliegenden Zustand bereitgestellt, ohne Zusage von Eignung, Genauigkeit, unterbrechungsfreiem Betrieb, Vollständigkeit der Aufnahmen, Rechtmäßigkeit oder Sicherheit gegen jede Bedrohung. Soweit nach geltendem Recht und den maßgeblichen Lizenzen zulässig, schließen Autoren, Mitwirkende und Vertriebspartner Gewährleistung und Haftung aus, die sich aus Nutzung, Unmöglichkeit der Nutzung, Datenverlust, Offenlegung oder Missbrauch ergeben. Diese Hinweise schließen keine Rechte oder Haftung aus, die gesetzlich nicht ausgeschlossen werden dürfen, und ändern keine ausdrückliche schriftliche Garantie.

Lies die vollständige [DISCLAIMER.md](../DISCLAIMER.md). Diese Hinweise beschreiben die vorgesehene Nutzung und ordnen Verantwortung zu; sie garantieren keine Haftungsfreiheit und ergänzen bestehende Open-Source-Lizenzgewährungen nicht um eine Beschränkung auf Forschungszwecke.

<a id="licensing-notes"></a>
## Lizenzhinweise

Das Repository enthält derzeit eine [MIT-Lizenzdatei LICENSE](../LICENSE), während viele Quelldateien Hinweise auf **GPL-3.0-or-later** enthalten. Der für eine Datei geltende Hinweis, die Lizenzierung ihres Upstream-Codes und ihrer Abhängigkeiten müssen beachtet werden; die Datei auf oberster Ebene ist nicht als Aufhebung dieser Pflichten zu verstehen. Der [Standardtext der GPL v3](../LICENSES/GPL-3.0-or-later.txt) liegt den bestehenden Quellcodehinweisen bei.

Diese Überarbeitung bewahrt die ursprüngliche Lizenzdatei und die Quellcodehinweise. Sie klärt keine Urheberrechte und lizenziert die kombinierte Anwendung nicht neu. Eine Klarstellung des Maintainers zur repositoryweiten Lizenzdarstellung bleibt erforderlich, bevor das gesamte Projekt unter einer einzigen Lizenz dargestellt wird. Sowohl der [MIT-Referenztext](https://opensource.org/license/mit) als auch der [GPL-v3-Referenztext](https://opensource.org/license/gpl-3.0) enthalten Bestimmungen zu Gewährleistung und Haftung, vorbehaltlich des geltenden Rechts.

</div>
