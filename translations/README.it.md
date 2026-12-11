<div lang="it" dir="ltr">

<h1 align="center">
  <a href="https://www.humnod.com/products/avault"><img src="../docs/assets/current/avault-banner.svg" width="100%" alt="AVault · HumNod"></a>
</h1>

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
  <a href="https://www.humnod.com/products/avault">Sito web</a> ·
  <a href="https://www.humnod.com/products/avault#downloads">Scarica</a> ·
  <a href="../docs/SETUP.md">Installazione e configurazione</a> ·
  <a href="../SECURITY.md">Sicurezza</a>
</p>

AVault è un registratore di chiamate Android e una cassaforte audio crittografata, gratuito e open source. Tieni in ordine le registrazioni, trova rapidamente una conversazione e scegli cosa conservare nella tua libreria.

> **Uso previsto:** ricerca lecita, istruzione e valutazione basata sul consenso, su dispositivi e conversazioni che sei autorizzato a registrare. AVault non ottiene il consenso e non stabilisce per te se hai un'autorizzazione legale. Il software è fornito così com'è, nel rispetto degli avvisi di licenza applicabili e delle norme inderogabili. Leggi l'[avvertenza su uso, garanzie e responsabilità](../DISCLAIMER.md) prima dell'uso.

**Android 11+** · [AVault 2.2.0 (49)](https://www.humnod.com/products/avault#downloads) · [AVault Helper 1.0.13 (14)](https://www.humnod.com/products/avault/helper)

<a id="a-look-inside"></a>
## Uno sguardo all'interno

<p align="center">
  <img src="../docs/assets/current/recents.png" alt="AVault · Recents" width="30%">
  <img src="../docs/assets/current/call.png" alt="AVault · Call" width="30%">
  <img src="../docs/assets/current/vault.png" alt="AVault · Vault" width="30%">
</p>

<a id="contents"></a>
## Indice

- [Funzionalità](#features)
- [Installazione e configurazione di AVault Helper](#get-started)
- [Riferimento per la configurazione](#configuration-reference)
- [Formato di crittografia e gestione delle chiavi](#encryption-format-and-key-management)
- [Limiti di privacy e sicurezza](#privacy-accurately-described)
- [Compilare dal codice sorgente](#build-from-source)
- [Risoluzione dei problemi](#troubleshooting)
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

1. Installa [AVault](https://www.humnod.com/products/avault#downloads) da HumNod e impostala come app Telefono predefinita. Prima di chiamare, controlla le impostazioni di registrazione automatica e chiedi il consenso a tutti i partecipanti.
2. Per registrare, installa anche [AVault Helper](https://www.humnod.com/products/avault/helper) da HumNod sullo stesso telefono. Segui la procedura di abbinamento tramite Wi-Fi o USB. Le registrazioni delle chiamate effettuate con altre app compaiono solo nella cassaforte. Fai una prova con il consenso di tutti, perché l’acquisizione audio dipende dal dispositivo e dall’app.

[Wi-Fi / USB](../docs/SETUP.md#connect-avault-helper) · [AVault Helper · VoIP](../docs/SETUP.md#calls-in-other-apps)

<a id="updating-an-existing-vault"></a>
### Aggiornare una cassaforte esistente

Installa un APK compatibile sopra l'installazione attuale. Conserva i dati esistenti dell'app e la chiave di firma. Disinstallare l'app, cancellarne lo spazio di archiviazione o perdere l'accesso a Keystore può rendere irrecuperabili le registrazioni crittografate. Il PIN dell'app non è una chiave di recupero indipendente per la chiave di crittografia audio.

<a id="configuration-reference"></a>
## Riferimento per la configurazione

Le impostazioni sono raggruppate per attività per trovare più facilmente le regole di registrazione e i controlli di privacy.

<a id="recording"></a>
### Registrazione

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
- Controlla le opzioni di connessione AVault Helper e concedi solo le autorizzazioni necessarie alla tua configurazione.

Il PIN dell'app e la biometria sono metodi di accesso alternativi; AVault non li richiede insieme come autenticazione a più fattori. Il PIN controlla l'accesso all'interfaccia anziché derivare la chiave di registrazione.

<a id="storage"></a>
### Archiviazione

L'eliminazione automatica è facoltativa. I periodi di conservazione disponibili sono **7, 14, 30, 60, 90, 180 e 365 giorni**. Le registrazioni con segnalibro sono escluse dalla pulizia automatica, indipendentemente dall'attivazione dell'eliminazione automatica. Un segnalibro non impedisce l'eliminazione manuale e non protegge dalla perdita dei dati del dispositivo o dell'app.

La pulizia può essere eseguita all'avvio dell'app e tramite l'azione nelle impostazioni. Non considerare il periodo selezionato una scadenza di eliminazione garantita in tempo reale. L'eliminazione è una normale rimozione di file, non una bonifica certificata della memoria flash.

<a id="appearance-and-advanced"></a>
### Aspetto e impostazioni avanzate

Scegli colori chiari, scuri, di sistema o dinamici supportati tramite i controlli dell'aspetto. Le impostazioni avanzate contengono funzioni diagnostiche e informazioni sul progetto. I log diagnostici possono contenere dettagli sensibili: esaminali e oscurali prima di condividere un rapporto.

<a id="encryption-format-and-key-management"></a>
## Formato di crittografia e gestione delle chiavi

Il formato `.vault` attuale è implementato da [VaultEncryptionManager](../app/src/main/java/io/avault/dialer/system/security/VaultEncryptionManager.kt):

- **Byte 0–7:** intestazione ASCII di otto byte `AVAULT01`.
- **Byte 8–19:** vettore di inizializzazione casuale di 12 byte.
- **Byte rimanenti:** testo cifrato AES-GCM seguito dal tag di autenticazione di 128 bit.
- **Cifrario:** `AES/GCM/NoPadding`, con una chiave AES di 256 bit.
- **Provider delle chiavi:** `AndroidKeyStore`, alias `AVaultMasterEncryptionKey`.

Gli errori di autenticazione sono segnalati dall'implementazione crittografica. Un'estensione di file o un'intestazione riconosciuta, da sole, non dimostrano che un file sia valido o decrittografabile. Un file `.vault` non è un backup portabile protetto da password; la decrittografia richiede la chiave Keystore associata al dispositivo e all'app.

L'app non richiede né attesta in modo indipendente StrongBox. Il supporto hardware dipende dal dispositivo. Non promette protezione da un sistema operativo compromesso, un processo dell'app compromesso, accesso di debug privilegiato o qualcuno che possa usare una sessione sbloccata.

Gli hash del PIN dell'app usano **PBKDF2-HMAC-SHA256**, un salt casuale di 16 byte, **150,000 iterazioni** e un valore derivato di 256 bit. Gli hash SHA-256 precedenti vengono aggiornati dopo una verifica riuscita. I tentativi falliti attivano un tempo di attesa gestito dall'app; non è un blocco esponenziale imposto dall'hardware. Vedi [AppLockManager](../app/src/main/java/io/avault/dialer/system/security/AppLockManager.kt).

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
./gradlew :app:assembleDebug :helper:assembleDebug
```

Su Windows PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug :helper:assembleDebug
```

- AVault · `app/build/outputs/apk/debug/`
- AVault Helper · `helper/build/outputs/apk/debug/`

L'aggiornamento di un'installazione esistente richiede la stessa chiave di firma. Non disinstallare una cassaforte esistente per aggirare una firma non corrispondente: questo rimuove i dati dell'app e le sue chiavi Keystore. Le build ufficiali di rilascio richiedono le credenziali di firma di rilascio del progetto; una build locale di debug usa una chiave di sviluppo.

<a id="troubleshooting"></a>
## Risoluzione dei problemi

<a id="the-phone-is-not-detected"></a>
### Il telefono non viene rilevato

Controlla il cavo USB, l'attivazione del debug USB e l'autorizzazione del computer sul dispositivo. `adb devices -l` deve mostrare come collegato il numero di serie desiderato. Un emulatore offline è una destinazione separata; seleziona esplicitamente il telefono fisico quando sono elencati entrambi.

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
