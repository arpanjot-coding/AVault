<div lang="it" dir="ltr">

<p align="center">
  <a href="https://arpanjot-coding.github.io/AVault/it/">
    <img src="../docs/assets/social-card.jpg" alt="AVault — Conserva la chiamata. Mantienine il controllo. Una cassaforte audio privata per Android." width="100%">
  </a>
</p>

<h1 align="center">AVault</h1>
<!-- README_LANGUAGES_START -->
<p align="center">
  <a href="../README.md" lang="en"><bdi>English</bdi></a> ·
  <a href="README.es.md" lang="es"><bdi>Español</bdi></a> ·
  <a href="README.fr.md" lang="fr"><bdi>Français</bdi></a> ·
  <strong><bdi>Italiano</bdi></strong> ·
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
  <a href="README.tr.md" lang="tr"><bdi>Türkçe</bdi></a> ·
  <a href="README.bn.md" lang="bn"><bdi>বাংলা</bdi></a> ·
  <a href="README.ur.md" lang="ur"><bdi>اردو</bdi></a> ·
  <a href="README.fa.md" lang="fa"><bdi>فارسی</bdi></a>
</p>
<!-- README_LANGUAGES_END -->
<p align="center">Uno spazio privato per le tue conversazioni.</p>
<p align="center">
  <a href="https://arpanjot-coding.github.io/AVault/it/">Sito web</a> ·
  <a href="https://github.com/arpanjot-coding/AVault/releases/latest">Scarica</a> ·
  <a href="../docs/configuration.md">Installazione e configurazione</a> ·
  <a href="../SECURITY.md">Sicurezza</a>
</p>

AVault è un registratore di chiamate Android e una cassaforte audio crittografata, gratuito e open source. Tieni in ordine le registrazioni, trova rapidamente una conversazione e scegli cosa conservare nella tua libreria.

> **Uso previsto:** ricerca lecita, istruzione e valutazione basata sul consenso, su dispositivi e conversazioni che sei autorizzato a registrare. AVault non ottiene il consenso e non stabilisce per te se hai un'autorizzazione legale. Il software è fornito così com'è, nel rispetto degli avvisi di licenza applicabili e delle norme inderogabili. Leggi l'[avvertenza su uso, garanzie e responsabilità](../DISCLAIMER.md) prima dell'uso.

L'app usa **Shizuku** per accedere al sistema senza root. Si installa su **Android 11 (API 30) e versioni successive**; il supporto alla registrazione dipende dal telefono, dalla versione di Android, dalla sorgente audio e dall'app di chiamata. Esegui una registrazione di prova prima di fare affidamento sulla tua configurazione.

<a id="a-look-inside"></a>
## Uno sguardo all'interno

<p align="center">
  <img src="../docs/assets/library.webp" alt="Libreria AVault con registrazioni di esempio, ricerca, filtri e segnalibri" width="29%">
  &nbsp;
  <img src="../docs/assets/lock.webp" alt="Schermata di blocco con PIN di AVault" width="29%">
  &nbsp;
  <img src="../docs/assets/settings.webp" alt="Impostazioni AVault raggruppate per categoria" width="29%">
</p>
<p align="center"><sub>Schermate reali dell'app Android. Contatti e registrazioni sono dati di esempio a scopo illustrativo.</sub></p>

<a id="contents"></a>
## Indice

- [Funzionalità](#features)
- [Installazione e configurazione di Shizuku](#get-started)
- [Riferimento per la configurazione](#configuration-reference)
- [Come funziona l'applicazione](#how-the-application-works)
- [Formato di crittografia e gestione delle chiavi](#encryption-format-and-key-management)
- [Limiti di privacy e sicurezza](#privacy-accurately-described)
- [Compilare dal codice sorgente](#build-from-source)
- [Risoluzione dei problemi](#troubleshooting)
- [Verifica e compatibilità](#validation-and-compatibility)
- [Sito web e traduzioni](#website-and-product-images)
- [Uso responsabile, garanzie e responsabilità](#responsible-use-warranty-and-liability)
- [Note sulle licenze](#licensing-notes)

<a id="features"></a>
## Funzionalità

<!-- APP_FEATURES_START -->
- **Lingua.** Interfaccia e notifiche in 20 lingue.
- **Avvia le registrazioni manualmente.** Tocca Avvia nella notifica di AVault durante una chiamata in entrata o in uscita. Le chiamate ignorate non creano registrazioni.
- **Esporta registrazione (Audio originale / MP3 / WAV).** Scegli un formato audio. La copia esportata non è crittografata; la registrazione resta nella cassaforte.
<!-- APP_FEATURES_END -->

- **Una libreria ordinata.** Cerca per contatto, numero di telefono o app, con filtri per chiamate telefoniche, app di chiamata supportate e registrazioni salvate.
- **Audio crittografato.** AES-256-GCM crittografa le registrazioni quando attivato, con chiavi gestite da Android Keystore. Il supporto hardware dipende dal dispositivo.
- **Blocco dell'app.** Proteggi l'accesso con un PIN dedicato o con l'autenticazione biometrica/del dispositivo supportata. Configura il blocco automatico e la privacy dello schermo.
- **Le tue regole di conservazione.** Scegli un periodo di eliminazione automatica oppure lasciala disattivata. I segnalibri escludono le registrazioni dalla pulizia automatica.
- **Riproduzione e condivisione.** Ascolta nell'app o condividi esplicitamente una copia audio con un'altra app.
- **Un'interfaccia curata.** Una libreria leggibile, impostazioni raggruppate e supporto per le preferenze esistenti di colori chiari, scuri e dinamici.
- **Orientamento verticale sui telefoni.** Libreria, impostazioni, configurazione iniziale e schermata di blocco restano verticali quando ruoti il telefono. La finestra di eliminazione delle registrazioni usa lo stesso orientamento.

<a id="get-started"></a>
## Per iniziare

1. Scarica un APK da [GitHub Releases](https://github.com/arpanjot-coding/AVault/releases/latest) e installalo sul telefono.
2. Installa [Shizuku](https://shizuku.rikka.app/) e segui la sua [guida alla configurazione](https://shizuku.rikka.app/guide/setup/) per avviare il servizio tramite debug wireless o ADB.
3. Apri AVault, leggi l'avviso al primo avvio e segui l'elenco delle autorizzazioni. Autorizza AVault in Shizuku.
4. Scegli le regole di registrazione, la crittografia, il blocco dell'app e le impostazioni di conservazione. Esegui una registrazione di prova e verifica entrambi i lati della conversazione.

Potrebbe essere necessario riavviare Shizuku dopo un riavvio del telefono. Le app di chiamata di terze parti possono limitare la registrazione o produrre audio silenzioso o da un solo lato. Consulta la [guida alla configurazione](../docs/configuration.md) e la [guida alla risoluzione dei problemi](../docs/troubleshooting.md).

<a id="wireless-debugging"></a>
### Debug wireless

Usa la procedura di abbinamento di Shizuku su un dispositivo Android supportato. Collegati a una rete Wi-Fi attendibile, attiva le Opzioni sviluppatore e il Debug wireless, poi segui le istruzioni di abbinamento in Shizuku. Avvia il servizio e autorizza AVault quando richiesto. Non pubblicare codici di abbinamento o dettagli delle connessioni di debug.

<a id="usb--adb"></a>
### USB / ADB

Attiva il debug USB e approva il computer sul telefono. Verifica che ADB elenchi il dispositivo desiderato come `device`, non come `unauthorized` o `offline`:

```sh
adb devices -l
```

Dopo aver installato Shizuku, il suo comando documentato di avvio USB è:

```sh
adb shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh
```

Usa le istruzioni aggiornate dell'app Shizuku se il percorso di avvio è diverso. L'autorizzazione resta una decisione sul dispositivo. Quando sono collegati più dispositivi, usa `adb -s DEVICE_SERIAL ...` per installazione e diagnostica.

<a id="updating-an-existing-vault"></a>
### Aggiornare una cassaforte esistente

Installa un APK compatibile sopra l'installazione attuale. Conserva i dati esistenti dell'app e la chiave di firma. Disinstallare l'app, cancellarne lo spazio di archiviazione o perdere l'accesso a Keystore può rendere irrecuperabili le registrazioni crittografate. Il PIN dell'app non è una chiave di recupero indipendente per la chiave di crittografia audio.

<a id="configuration-reference"></a>
## Riferimento per la configurazione

Le impostazioni sono raggruppate per attività per trovare più facilmente le regole di registrazione e i controlli di privacy.

<a id="recording"></a>
### Registrazione

- Seleziona il metodo di rilevamento delle chiamate supportato. InCallService e il rilevamento dello stato del telefono richiedono autorizzazioni diverse.
- Disattiva la registrazione automatica per le chiamate in entrata e in uscita per attendere un tocco su **Avvia** nella notifica di AVault. La registrazione inizia al tocco e viene salvata alla chiusura della chiamata. Le chiamate ignorate non creano registrazioni.
- Configura separatamente la registrazione automatica in entrata e in uscita.
- Includi o escludi chiamanti anonimi, chiamate internazionali e contatti selezionati quando la modalità scelta fornisce le informazioni necessarie.
- Attiva l'acquisizione di chiamate di terze parti solo dopo aver provato l'app di chiamata specifica. L'integrazione con Android Telecom non garantisce la cattura dell'audio in entrambe le direzioni.
- Scegli le notifiche dopo le chiamate, la vibrazione, il formato di uscita e le altre preferenze di registrazione.

L'identità del chiamante può arrivare in ritardo o non essere disponibile. I filtri dipendono dalle informazioni esposte da Android e dall'app di chiamata; non sono un meccanismo di conformità legale.

<a id="audio"></a>
### Audio

Il motore di registrazione offre codificatori Opus e della famiglia AAC, in base ai codec esposti dal dispositivo. Scegli sorgente, codec, bitrate e configurazione dei canali supportati. Bitrate più bassi riducono le dimensioni dei file, ma possono ridurre la qualità o comportarsi diversamente tra codificatori. La registrazione a canali separati dipende dal percorso di acquisizione e dal codec selezionati.

Modifica un'impostazione audio alla volta e verifica una breve registrazione autorizzata prima di una sessione più lunga. Il silenzio da un lato è un problema di compatibilità da esaminare, non la prova di una corretta acquisizione bidirezionale.

<a id="privacy"></a>
### Privacy

- Attiva il blocco dell'app e configura un PIN dedicato di quattro cifre.
- Scegli l'autenticazione biometrica/del dispositivo supportata e il tempo di blocco automatico.
- Attiva la crittografia delle registrazioni e l'opzione di privacy dello schermo e delle app recenti.
- Controlla le opzioni di connessione Shizuku e concedi solo le autorizzazioni necessarie alla tua configurazione.

Il PIN dell'app e la biometria sono metodi di accesso alternativi; AVault non li richiede insieme come autenticazione a più fattori. Il PIN controlla l'accesso all'interfaccia anziché derivare la chiave di registrazione.

<a id="storage"></a>
### Archiviazione

L'eliminazione automatica è facoltativa. I periodi di conservazione disponibili sono **7, 14, 30, 60, 90, 180 e 365 giorni**. Le registrazioni con segnalibro sono escluse dalla pulizia automatica, indipendentemente dall'attivazione dell'eliminazione automatica. Un segnalibro non impedisce l'eliminazione manuale e non protegge dalla perdita dei dati del dispositivo o dell'app.

La pulizia può essere eseguita all'avvio dell'app e tramite l'azione nelle impostazioni. Non considerare il periodo selezionato una scadenza di eliminazione garantita in tempo reale. L'eliminazione è una normale rimozione di file, non una bonifica certificata della memoria flash.

<a id="appearance-and-advanced"></a>
### Aspetto e impostazioni avanzate

Scegli colori chiari, scuri, di sistema o dinamici supportati tramite i controlli dell'aspetto. Le impostazioni avanzate contengono funzioni diagnostiche e informazioni sul progetto. I log diagnostici possono contenere dettagli sensibili: esaminali e oscurali prima di condividere un rapporto.

<a id="how-the-application-works"></a>
## Come funziona l'applicazione

AVault è un'applicazione Android Kotlin / Jetpack Compose, con componenti Material 3 e un'integrazione separata con un servizio shell privilegiato.

1. **Rilevamento delle chiamate:** InCallService o un ricevitore dello stato del telefono segnala i cambiamenti di stato delle chiamate.
2. **Decisione:** RecordingDecisionEngine applica le regole di registrazione configurate e le informazioni disponibili sul chiamante.
3. **Acquisizione:** RecordingForegroundService coordina la registrazione tramite il servizio shell Shizuku e il percorso di acquisizione audio selezionato.
4. **Codifica:** Il codificatore multimediale Android selezionato produce un file audio. La registrazione dipende dal comportamento della piattaforma e dell'app di chiamata.
5. **Finalizzazione:** Quando la crittografia è attiva, il servizio tenta di crittografare il file audio completato in un contenitore `.vault` e rimuovere l'originale. Possono esistere dati in chiaro durante l'acquisizione o se la crittografia fallisce; non è uno streaming crittografato direttamente dal microfono.
6. **Indicizzazione:** CallLogRepository salva in modo persistente l'indice delle registrazioni e pubblica gli aggiornamenti della libreria nell'interfaccia.
7. **Riproduzione / esportazione:** L'interfaccia richiede una decrittografia temporanea per la riproduzione o la condivisione esplicita. Tali copie temporanee hanno protezione e durata diverse dall'originale crittografato.

Aree principali del codice sorgente:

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

Gli stub del framework nascosto soddisfano i riferimenti in fase di compilazione; il vero framework Android fornisce le implementazioni in esecuzione. La build per le schermate ha un ID applicazione distinto e non aggiorna la cassaforte normale.

<a id="encryption-format-and-key-management"></a>
## Formato di crittografia e gestione delle chiavi

Il formato `.vault` attuale è implementato da [VaultEncryptionManager](../app/src/main/java/com/kitsumed/shizucallrecorder/system/security/VaultEncryptionManager.kt):

- **Byte 0–7:** intestazione ASCII di otto byte `AVAULT01`.
- **Byte 8–19:** vettore di inizializzazione casuale di 12 byte.
- **Byte rimanenti:** testo cifrato AES-GCM seguito dal tag di autenticazione di 128 bit.
- **Cifrario:** `AES/GCM/NoPadding`, con una chiave AES di 256 bit.
- **Provider delle chiavi:** `AndroidKeyStore`, alias `AVaultMasterEncryptionKey`.

Gli errori di autenticazione sono segnalati dall'implementazione crittografica. Un'estensione di file o un'intestazione riconosciuta, da sole, non dimostrano che un file sia valido o decrittografabile. Un file `.vault` non è un backup portabile protetto da password; la decrittografia richiede la chiave Keystore associata al dispositivo e all'app.

L'app non richiede né attesta in modo indipendente StrongBox. Il supporto hardware dipende dal dispositivo. Non promette protezione da un sistema operativo compromesso, un processo dell'app compromesso, accesso di debug privilegiato o qualcuno che possa usare una sessione sbloccata.

Gli hash del PIN dell'app usano **PBKDF2-HMAC-SHA256**, un salt casuale di 16 byte, **150,000 iterazioni** e un valore derivato di 256 bit. Gli hash SHA-256 precedenti vengono aggiornati dopo una verifica riuscita. I tentativi falliti attivano un tempo di attesa gestito dall'app; non è un blocco esponenziale imposto dall'hardware. Vedi [AppLockManager](../app/src/main/java/com/kitsumed/shizucallrecorder/system/security/AppLockManager.kt).

<a id="privacy-accurately-described"></a>
## La privacy, descritta con precisione

La cassaforte protegge l'audio archiviato; non promette protezione contro ogni minaccia. La riproduzione decrittografa l'audio in un file temporaneo nella cache privata dell'app. La condivisione crea una copia decrittografata per l'app ricevente. Una copia condivisa è al di fuori della protezione della cassaforte.

Il blocco dell'app controlla l'accesso all'interfaccia di AVault. La chiave di crittografia è gestita separatamente tramite Android Keystore e non deriva dal PIN dell'app. Un dispositivo compromesso o sbloccato può indebolire queste protezioni. Eliminare un file non garantisce una cancellazione forense sulla memoria flash.

Leggi [SECURITY.md](../SECURITY.md) per dettagli e limiti dell'implementazione. Registra solo quando hai autorizzazioni e consenso adeguati.

<a id="build-from-source"></a>
## Compilare dal codice sorgente

Usa JDK 17 o successivo, Android SDK Platform 37 e gli strumenti di compilazione standard dell'Android SDK. Gli stub del framework nascosto sono inclusi in questo repository; non serve clonare altro.

```sh
git clone https://github.com/arpanjot-coding/AVault.git
cd AVault
```

Imposta `ANDROID_HOME` sul tuo SDK oppure aggiungi il suo percorso come `sdk.dir` in un file `local.properties` non tracciato. Il wrapper Gradle scarica la versione fissata di Gradle e verifica il checksum SHA-256 configurato.

Su macOS / Linux:

```sh
./gradlew assembleDebug
```

Su Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

L'APK viene scritto in `app/build/outputs/apk/debug/app-debug.apk`.

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

L'aggiornamento di un'installazione esistente richiede la stessa chiave di firma. Non disinstallare una cassaforte esistente per aggirare una firma non corrispondente: questo rimuove i dati dell'app e le sue chiavi Keystore. Le build ufficiali di rilascio richiedono le credenziali di firma di rilascio del progetto; una build locale di debug usa una chiave di sviluppo.

<a id="troubleshooting"></a>
## Risoluzione dei problemi

<a id="the-phone-is-not-detected"></a>
### Il telefono non viene rilevato

Controlla il cavo USB, l'attivazione del debug USB e l'autorizzazione del computer sul dispositivo. `adb devices -l` deve mostrare come collegato il numero di serie desiderato. Un emulatore offline è una destinazione separata; seleziona esplicitamente il telefono fisico quando sono elencati entrambi.

<a id="shizuku-is-not-available"></a>
### Shizuku non è disponibile

Apri Shizuku e verifica che il servizio sia in esecuzione. Riavvialo dopo un riavvio del dispositivo se necessario, poi torna ad AVault e autorizza la connessione. Lo stato di connessione della libreria si aggiorna al ritorno e quando cambia la connessione Binder.

<a id="a-recording-is-silent-or-one-sided"></a>
### Una registrazione è silenziosa o da un solo lato

Verifica versione di Android, modello del dispositivo, app di chiamata, modalità di rilevamento, sorgente di acquisizione e codec. Prova un'altra configurazione di acquisizione supportata e una breve chiamata autorizzata. Le restrizioni di Android e delle app di terze parti possono impedire una configurazione funzionante.

<a id="a-recording-will-not-play"></a>
### Una registrazione non viene riprodotta

Conserva l'originale crittografato. Verifica che appartenga all'installazione e alla chiave Keystore attuali. Un file danneggiato, una registrazione incompleta, una chiave mancante o un formato multimediale non supportato possono impedire la riproduzione. Non eliminare la cassaforte o cancellare lo spazio di archiviazione dell'app come scorciatoia per risolvere il problema.

<a id="the-recording-is-missing-from-a-filter"></a>
### Una registrazione non compare in un filtro

Scegli Tutte e cancella la ricerca. Salvate mostra i segnalibri ed è indipendente dall'attivazione della conservazione automatica. Verifica se una registrazione senza segnalibro rientrava nei criteri della politica di conservazione selezionata.

<a id="an-apk-will-not-update"></a>
### Un APK non si aggiorna

Una firma non corrispondente richiede una build firmata con la chiave originale. Un codice di versione superiore non può sostituire un'identità di firma diversa. Mantieni installata l'app attuale mentre risolvi il problema di compilazione o firma.

<a id="reporting-a-bug"></a>
### Segnalare un bug

Includi versione di AVault, versione di Android, modello del dispositivo, app di chiamata, configurazione di acquisizione/rilevamento selezionata e passaggi riproducibili. Usa dati sintetici dove possibile. Non allegare registrazioni reali, numeri di telefono non oscurati, credenziali di debug o materiale Keystore a una segnalazione pubblica.

Ulteriori dettagli sono disponibili in [risoluzione dei problemi](../docs/troubleshooting.md) e [assistenza](../docs/SUPPORT.md).

<a id="validation-and-compatibility"></a>
## Verifica e compatibilità

L'aggiornamento 2.0.1 è stato compilato con la toolchain Gradle fissata e installato sopra una cassaforte esistente su un **Samsung Galaxy A26, Android 16 / API 36**. I controlli manuali dell'interfaccia hanno usato un'app di esempio isolata e coperto sblocco con PIN, ricerca per nome, filtro Salvate, navigazione Privacy/Archiviazione e aspetto chiaro/scuro.

Il sito web è stato controllato a larghezze desktop e telefono, comprese le scritture da destra a sinistra e non latine. Si verifica che le pagine generate abbiano traduzioni complete, risorse locali funzionanti, URL canonici per lingua, alternative linguistiche reciproche e una sitemap di 20 lingue.

Questi controlli non dimostrano la compatibilità con ogni telefono Android o app di chiamata. **Durante questo aggiornamento non è stato eseguito un test di acquisizione audio di una chiamata dal vivo.** Non si dichiara alcun audit di sicurezza indipendente, certificazione legale o approvazione da parte di clienti professionali. L'APK scaricabile è esplicitamente una build di sviluppo firmata per il debug.

<a id="website-and-product-images"></a>
## Sito web e immagini del prodotto

La pagina del prodotto è un sito statico in `docs/`, pubblicato tramite GitHub Pages. Offre 20 lingue con URL separati accessibili ai crawler, contenuti e metadati tradotti e collegamenti linguistici reciproci. Arabo, persiano e urdu usano layout da destra a sinistra. L'API pubblica di GitHub aggiorna il conteggio delle stelle, con un'istantanea statica datata quando non è disponibile.

Il README è disponibile in inglese, spagnolo, francese, italiano, tedesco, arabo, cinese semplificato, thailandese, filippino, vietnamita, russo, giapponese, hindi, portoghese, indonesiano, coreano, turco, bengalese, urdu e persiano. Usa i collegamenti delle lingue in cima a questa pagina. Le traduzioni sono in `translations/README.<language>.md` e rimandano alla pagina del prodotto corrispondente.

Modifica `tools/site-template.html` e `docs/locales/*.json`, poi rigenera le pagine con `python tools/build_website.py`. Usa soltanto la libreria standard di Python; risorse e font di sistema sono locali.

```sh
python -m http.server 4173 --directory docs
```

Apri `http://localhost:4173`. I metadati per i motori di ricerca includono un URL canonico, una scheda Open Graph / Twitter, dati strutturati SoftwareApplication, sitemap e file robots. Mantieni allineati l'origine canonica e gli URL delle immagini social se il dominio pubblico cambia.

Per immagini riproducibili, `assembleScreenshots` compila un'app di esempio isolata con l'ID applicazione `.screenshots`. Non aggiorna la cassaforte installata e usa silenzio generato e contatti fittizi. Avvia `com.kitsumed.shizucallrecorder.screenshots.ScreenshotActivity` con un extra stringa `screen` di valore `library`, `lock` o `settings`. Il PIN esclusivo dell'esempio è `2468`. Questa edizione serve per immagini del prodotto e controlli manuali dell'interfaccia, non per la registrazione quotidiana.

<a id="contribute"></a>
## Contribuire

Sono benvenuti segnalazioni, rapporti di compatibilità riproducibili e pull request mirate. Leggi [CONTRIBUTING.md](../CONTRIBUTING.md) prima di contribuire. Per problemi di sicurezza, usa la [segnalazione privata delle vulnerabilità](https://github.com/arpanjot-coding/AVault/security/advisories/new), quando disponibile, invece di pubblicare dettagli sensibili in una segnalazione.

<a id="responsible-use-warranty-and-liability"></a>
## Uso responsabile, garanzie e responsabilità

AVault è presentato principalmente per **ricerca lecita, istruzione e valutazione basata sul consenso**. Usalo soltanto su dispositivi, account e conversazioni cui sei autorizzato ad accedere e che sei autorizzato a registrare. Ottieni il consenso dei partecipanti e fornisci gli avvisi richiesti prima della registrazione; l'app non lo fa per te.

Non usarlo per intercettazioni illecite, sorveglianza occulta senza autorizzazione legale, molestie, stalking, accesso non autorizzato o raccolta/divulgazione illecita di registrazioni. Definire un'attività come ricerca non conferisce il permesso di registrare. Resti responsabile di distribuzione, autorizzazioni, scelte di registrazione, conservazione, sicurezza e condivisione.

Il software e la documentazione sono forniti così come sono, senza promesse di idoneità, accuratezza, funzionamento ininterrotto, completezza delle registrazioni, conformità legale o sicurezza contro ogni minaccia. Nella misura consentita dalla legge applicabile e dalle licenze che disciplinano il software, autori, collaboratori e distributori escludono garanzie e responsabilità derivanti da uso, impossibilità di utilizzo, perdita di dati, divulgazione o uso improprio. Nulla in questi avvisi esclude diritti o responsabilità che non possono essere legalmente esclusi, né modifica una garanzia scritta espressa.

Leggi il [DISCLAIMER.md](../DISCLAIMER.md) completo. Questi avvisi descrivono l'uso previsto e attribuiscono responsabilità; non garantiscono immunità dalla responsabilità e non aggiungono una restrizione all'uso esclusivo per ricerca alle concessioni delle licenze open source esistenti.

<a id="licensing-notes"></a>
## Note sulle licenze

Il repository include attualmente un [file LICENSE MIT](../LICENSE), mentre molti file sorgente contengono avvisi **GPL-3.0-or-later**. Devono essere rispettati l'avviso applicabile a ogni file, le licenze del suo codice di origine e le dipendenze; il file al livello principale non va interpretato come una rimozione di tali obblighi. Il [testo standard GPL v3](../LICENSES/GPL-3.0-or-later.txt) è incluso per accompagnare gli avvisi esistenti nei sorgenti.

Questo aggiornamento conserva il file di licenza originale e gli avvisi dei sorgenti. Non risolve la titolarità del diritto d'autore e non cambia la licenza dell'applicazione combinata. Prima di presentare l'intero progetto sotto un'unica licenza, resta necessario un chiarimento del manutentore sulla presentazione delle licenze nell'intero repository. Sia il [testo di riferimento MIT](https://opensource.org/license/mit) sia il [testo di riferimento GPL v3](https://opensource.org/license/gpl-3.0) contengono disposizioni su garanzie e responsabilità, soggette alla legge applicabile.

</div>
