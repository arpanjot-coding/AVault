<div lang="fr" dir="ltr">

<p align="center">
  <a href="https://arpanjot-coding.github.io/AVault/fr/">
    <img src="../docs/assets/social-card.jpg" alt="AVault — Gardez l'appel. Gardez-en le contrôle. Un coffre audio privé pour Android." width="100%">
  </a>
</p>

<h1 align="center">AVault</h1>
<!-- README_LANGUAGES_START -->
<p align="center">
  <a href="../README.md" lang="en"><bdi>English</bdi></a> ·
  <a href="README.es.md" lang="es"><bdi>Español</bdi></a> ·
  <strong><bdi>Français</bdi></strong> ·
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
  <a href="README.ko.md" lang="ko"><bdi>한국어</bdi></a> ·
  <a href="README.tr.md" lang="tr"><bdi>Türkçe</bdi></a> ·
  <a href="README.bn.md" lang="bn"><bdi>বাংলা</bdi></a> ·
  <a href="README.ur.md" lang="ur"><bdi>اردو</bdi></a> ·
  <a href="README.fa.md" lang="fa"><bdi>فارسی</bdi></a>
</p>
<!-- README_LANGUAGES_END -->
<p align="center">Un espace privé pour vos conversations.</p>
<p align="center">
  <a href="https://arpanjot-coding.github.io/AVault/fr/">Site web</a> ·
  <a href="https://github.com/arpanjot-coding/AVault/releases/latest">Télécharger</a> ·
  <a href="../docs/configuration.md">Installation et configuration</a> ·
  <a href="../SECURITY.md">Sécurité</a>
</p>

AVault est un enregistreur d'appels Android et un coffre audio chiffré, gratuit et open source. Organisez vos enregistrements, retrouvez rapidement une conversation et choisissez ce qui reste dans votre bibliothèque.

> **Utilisation prévue :** recherche légale, enseignement et évaluation fondée sur le consentement, sur des appareils et pour des conversations que vous êtes autorisé à enregistrer. AVault ne recueille pas le consentement et ne détermine pas à votre place si vous disposez d'une autorisation légale. Le logiciel est fourni en l'état, sous réserve des mentions de licence applicables et des dispositions légales auxquelles il ne peut être dérogé. Lisez l'[avertissement relatif à l'utilisation, aux garanties et à la responsabilité](../DISCLAIMER.md) avant utilisation.

L'application utilise **Shizuku** pour accéder au système sans root. Elle s'installe sur **Android 11 (API 30) et versions ultérieures** ; la prise en charge de l'enregistrement dépend du téléphone, de la version d'Android, de la source audio et de l'application d'appel. Faites un enregistrement d'essai avant de vous fier à votre configuration.

<a id="a-look-inside"></a>
## Aperçu de l'application

<p align="center">
  <img src="../docs/assets/library.webp" alt="Bibliothèque AVault avec des enregistrements d'exemple, une recherche, des filtres et des favoris" width="29%">
  &nbsp;
  <img src="../docs/assets/lock.webp" alt="Écran de verrouillage AVault par code PIN" width="29%">
  &nbsp;
  <img src="../docs/assets/settings.webp" alt="Paramètres AVault regroupés par catégorie" width="29%">
</p>
<p align="center"><sub>Écrans réels de l'application Android. Les contacts et les enregistrements sont des données d'exemple à titre illustratif.</sub></p>

<a id="contents"></a>
## Sommaire

- [Fonctionnalités](#features)
- [Installation et configuration de Shizuku](#get-started)
- [Référence de configuration](#configuration-reference)
- [Fonctionnement de l'application](#how-the-application-works)
- [Format de chiffrement et gestion des clés](#encryption-format-and-key-management)
- [Limites de confidentialité et de sécurité](#privacy-accurately-described)
- [Compiler à partir des sources](#build-from-source)
- [Dépannage](#troubleshooting)
- [Validation et compatibilité](#validation-and-compatibility)
- [Site web et traductions](#website-and-product-images)
- [Utilisation responsable, garanties et responsabilité](#responsible-use-warranty-and-liability)
- [Notes sur les licences](#licensing-notes)

<a id="features"></a>
## Fonctionnalités

<!-- APP_FEATURES_START -->
- **Langue.** Interface et notifications en 20 langues.
- **Démarrer les enregistrements manuellement.** Touchez Démarrer dans la notification AVault pendant un appel entrant ou sortant. Les appels ignorés ne créent aucun enregistrement.
- **Exporter l’enregistrement (Audio d’origine / MP3 / WAV).** Choisissez un format audio. La copie exportée n’est pas chiffrée ; votre enregistrement reste dans le coffre.
<!-- APP_FEATURES_END -->

- **Une bibliothèque organisée.** Recherchez par contact, numéro de téléphone ou application, avec des filtres pour les appels téléphoniques, les applications d'appel prises en charge et les enregistrements sauvegardés.
- **Audio chiffré.** AES-256-GCM chiffre les enregistrements lorsque l'option est activée, avec des clés gérées par Android Keystore. La protection matérielle dépend de l'appareil.
- **Verrouillage de l'application.** Protégez l'accès avec un code PIN dédié ou une authentification biométrique/de l'appareil prise en charge. Configurez le verrouillage automatique et la confidentialité de l'écran.
- **Vos règles de conservation.** Choisissez un délai de suppression automatique ou laissez celle-ci désactivée. Les favoris excluent les enregistrements du nettoyage automatique.
- **Lecture et partage.** Écoutez dans l'application ou partagez explicitement une copie audio avec une autre application.
- **Une interface soignée.** Une bibliothèque lisible, des paramètres regroupés et la prise en charge des préférences existantes de couleurs claires, sombres et dynamiques.
- **Mode portrait sur téléphone.** La bibliothèque, les paramètres, la configuration initiale et l'écran de verrouillage restent verticaux lorsque vous tournez le téléphone. La boîte de dialogue de suppression des enregistrements utilise la même orientation.

<a id="get-started"></a>
## Premiers pas

1. Téléchargez un APK depuis [GitHub Releases](https://github.com/arpanjot-coding/AVault/releases/latest) et installez-le sur votre téléphone.
2. Installez [Shizuku](https://shizuku.rikka.app/) et suivez son [guide de configuration](https://shizuku.rikka.app/guide/setup/) pour démarrer le service via le débogage sans fil ou ADB.
3. Ouvrez AVault, lisez l'avis de premier lancement et suivez la liste des autorisations. Autorisez AVault dans Shizuku.
4. Choisissez vos règles d'enregistrement, le chiffrement, le verrouillage de l'application et les paramètres de conservation. Faites un enregistrement d'essai et vérifiez les deux côtés de la conversation.

Il peut être nécessaire de relancer Shizuku après un redémarrage du téléphone. Les applications d'appel tierces peuvent restreindre l'enregistrement ou produire un son silencieux ou unilatéral. Consultez le [guide de configuration](../docs/configuration.md) et le [guide de dépannage](../docs/troubleshooting.md).

<a id="wireless-debugging"></a>
### Débogage sans fil

Utilisez la procédure d'association de Shizuku sur un appareil Android compatible. Connectez-vous à un réseau Wi-Fi de confiance, activez les options pour les développeurs et le débogage sans fil, puis suivez les instructions d'association dans Shizuku. Démarrez son service et autorisez AVault lorsque cela vous est demandé. Ne publiez pas de code d'association ni de détails de connexion de débogage.

<a id="usb--adb"></a>
### USB / ADB

Activez le débogage USB et approuvez l'ordinateur sur votre téléphone. Vérifiez qu'ADB affiche l'appareil voulu avec l'état `device`, et non `unauthorized` ou `offline` :

```sh
adb devices -l
```

Après l'installation de Shizuku, sa commande documentée de démarrage par USB est :

```sh
adb shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh
```

Suivez les instructions actuelles de l'application Shizuku si le chemin de démarrage diffère. L'autorisation reste une décision prise sur l'appareil. Lorsque plusieurs appareils sont connectés, utilisez `adb -s DEVICE_SERIAL ...` pour l'installation et le diagnostic.

<a id="updating-an-existing-vault"></a>
### Mettre à jour un coffre existant

Installez un APK compatible par-dessus l'installation actuelle. Conservez les données existantes de l'application et la clé de signature. Désinstaller l'application, effacer son stockage ou perdre l'accès à Keystore peut rendre les enregistrements chiffrés irrécupérables. Le code PIN de l'application n'est pas une clé de récupération indépendante de la clé de chiffrement audio.

<a id="configuration-reference"></a>
## Référence de configuration

Les paramètres sont regroupés par tâche pour faciliter la recherche des règles d'enregistrement et des contrôles de confidentialité.

<a id="recording"></a>
### Enregistrement

- Sélectionnez la méthode de détection d'appels prise en charge. InCallService et la détection de l'état du téléphone exigent des autorisations différentes.
- Désactivez l'enregistrement automatique des appels entrants et sortants pour attendre un appui sur **Démarrer** dans la notification AVault. L'enregistrement commence à cet appui et est sauvegardé à la fin de l'appel. Les appels ignorés ne créent pas d'enregistrements.
- Configurez séparément l'enregistrement automatique des appels entrants et sortants.
- Incluez ou excluez les appelants anonymes, les appels internationaux et certains contacts lorsque le mode choisi fournit les informations nécessaires.
- N'activez la capture d'appels tiers qu'après avoir testé l'application d'appel concernée. L'intégration à Android Telecom ne garantit pas la capture des deux directions audio.
- Choisissez les notifications après appel, les vibrations, le format de sortie et les autres préférences d'enregistrement.

L'identité de l'appelant peut être disponible tardivement ou ne pas l'être. Les filtres dépendent des informations fournies par Android et l'application d'appel ; ils ne constituent pas un mécanisme de conformité légale.

<a id="audio"></a>
### Audio

Le moteur d'enregistrement propose des encodeurs Opus et de la famille AAC, sous réserve des codecs exposés par l'appareil. Choisissez une source, un codec, un débit et une configuration de canaux pris en charge. Un débit plus faible réduit la taille des fichiers, mais peut diminuer la qualité ou se comporter différemment selon l'encodeur. L'enregistrement sur des canaux séparés dépend du chemin de capture et du codec sélectionnés.

Modifiez un seul paramètre audio à la fois et vérifiez un court enregistrement autorisé avant une session plus longue. Le silence d'un côté est un problème de compatibilité à examiner, pas la preuve d'une capture bidirectionnelle réussie.

<a id="privacy"></a>
### Confidentialité

- Activez le verrouillage de l'application et configurez un code PIN dédié à quatre chiffres.
- Choisissez l'authentification biométrique/de l'appareil prise en charge et le délai de verrouillage automatique.
- Activez le chiffrement des enregistrements et l'option de confidentialité de l'écran et des applications récentes.
- Vérifiez les options de connexion Shizuku et n'accordez que les autorisations nécessaires à votre configuration.

Le code PIN de l'application et la biométrie sont des méthodes d'accès alternatives ; AVault ne les exige pas ensemble comme authentification multifacteur. Le code PIN contrôle l'accès à l'interface plutôt que de dériver la clé d'enregistrement.

<a id="storage"></a>
### Stockage

La suppression automatique est facultative. Les durées de conservation disponibles sont de **7, 14, 30, 60, 90, 180 et 365 jours**. Les enregistrements marqués comme favoris sont exclus du nettoyage automatique, que la suppression automatique soit activée ou non. Un favori n'empêche pas la suppression manuelle et ne protège pas contre la perte de données de l'appareil ou de l'application.

Le nettoyage peut s'exécuter au démarrage de l'application et via l'action des paramètres. Ne considérez pas la durée sélectionnée comme une échéance de suppression garantie en temps réel. La suppression est un effacement ordinaire de fichiers, pas un assainissement certifié du stockage flash.

<a id="appearance-and-advanced"></a>
### Apparence et paramètres avancés

Choisissez les couleurs claires, sombres, du système ou dynamiques prises en charge dans les contrôles d'apparence. Les paramètres avancés contiennent des fonctions de diagnostic et les informations du projet. Les journaux de diagnostic peuvent contenir des détails sensibles : examinez-les et masquez ces informations avant de partager un rapport.

<a id="how-the-application-works"></a>
## Fonctionnement de l'application

AVault est une application Android Kotlin / Jetpack Compose, avec des composants Material 3 et une intégration distincte à un service shell privilégié.

1. **Détection d'appels :** InCallService ou un récepteur de l'état du téléphone signale les changements d'état des appels.
2. **Décision :** RecordingDecisionEngine applique les règles d'enregistrement configurées et les informations disponibles sur l'appelant.
3. **Capture :** RecordingForegroundService coordonne l'enregistrement via le service shell Shizuku et le chemin de capture audio choisi.
4. **Encodage :** L'encodeur multimédia Android choisi produit un fichier audio. L'enregistrement dépend du comportement de la plateforme et de l'application d'appel.
5. **Finalisation :** Lorsque le chiffrement est activé, le service tente de chiffrer le fichier audio terminé dans un conteneur `.vault` et de supprimer l'original. Des données en clair peuvent exister pendant la capture ou en cas d'échec du chiffrement ; il ne s'agit pas d'un flux directement chiffré depuis le microphone.
6. **Indexation :** CallLogRepository conserve l'index des enregistrements et publie les mises à jour de la bibliothèque dans l'interface.
7. **Lecture / exportation :** L'interface demande un déchiffrement temporaire pour la lecture ou le partage explicite. Ces copies temporaires ont une protection et une durée de vie différentes de l'original chiffré.

Principales zones du code source :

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

Les stubs du framework caché satisfont les références à la compilation ; le véritable framework Android fournit les implémentations à l'exécution. La version de captures d'écran possède un identifiant d'application distinct et ne met pas à jour le coffre normal.

<a id="encryption-format-and-key-management"></a>
## Format de chiffrement et gestion des clés

Le format `.vault` actuel est implémenté par [VaultEncryptionManager](../app/src/main/java/com/kitsumed/shizucallrecorder/system/security/VaultEncryptionManager.kt) :

- **Octets 0–7 :** en-tête ASCII de huit octets `AVAULT01`.
- **Octets 8–19 :** vecteur d'initialisation aléatoire de 12 octets.
- **Octets restants :** texte chiffré AES-GCM suivi de son tag d'authentification de 128 bits.
- **Algorithme :** `AES/GCM/NoPadding`, avec une clé AES de 256 bits.
- **Fournisseur de clés :** `AndroidKeyStore`, alias `AVaultMasterEncryptionKey`.

Les échecs d'authentification sont signalés par l'implémentation cryptographique. Une extension de fichier ou un en-tête reconnu ne prouve pas à lui seul qu'un fichier est valide ou déchiffrable. Un fichier `.vault` n'est pas une sauvegarde portable protégée par mot de passe ; son déchiffrement nécessite la clé Keystore associée à l'appareil et à l'application.

L'application n'exige pas StrongBox et n'atteste pas indépendamment sa présence. La protection matérielle dépend de l'appareil. Elle ne promet pas de protection contre un système d'exploitation compromis, un processus d'application compromis, un accès de débogage privilégié ou une personne pouvant utiliser une session déverrouillée.

Les empreintes des codes PIN utilisent **PBKDF2-HMAC-SHA256**, un sel aléatoire de 16 octets, **150,000 itérations** et une valeur dérivée de 256 bits. Les anciennes empreintes SHA-256 sont mises à niveau après une vérification réussie. Les tentatives échouées déclenchent une temporisation gérée par l'application ; ce n'est pas un blocage exponentiel imposé par le matériel. Voir [AppLockManager](../app/src/main/java/com/kitsumed/shizucallrecorder/system/security/AppLockManager.kt).

<a id="privacy-accurately-described"></a>
## La confidentialité, décrite avec précision

Le coffre protège l'audio stocké ; il ne promet pas une protection contre toutes les menaces. La lecture déchiffre l'audio dans un fichier temporaire du cache privé de l'application. Le partage crée une copie déchiffrée pour l'application destinataire. Une copie partagée sort de la protection du coffre.

Le verrouillage de l'application contrôle l'accès à l'interface AVault. Sa clé de chiffrement est gérée séparément par Android Keystore et n'est pas dérivée de votre code PIN. Un appareil compromis ou déverrouillé peut affaiblir ces protections. La suppression d'un fichier ne garantit pas un effacement résistant à l'analyse forensique sur un stockage flash.

Lisez [SECURITY.md](../SECURITY.md) pour connaître les détails et les limites de l'implémentation. N'enregistrez que lorsque vous disposez des autorisations et du consentement appropriés.

<a id="build-from-source"></a>
## Compiler à partir des sources

Utilisez JDK 17 ou ultérieur, Android SDK Platform 37 et les outils de compilation standard du SDK Android. Les stubs du framework caché sont inclus dans ce dépôt ; aucun clonage supplémentaire n'est nécessaire.

```sh
git clone https://github.com/arpanjot-coding/AVault.git
cd AVault
```

Définissez `ANDROID_HOME` vers votre SDK, ou ajoutez son chemin sous `sdk.dir` dans un fichier `local.properties` non suivi. Le wrapper Gradle télécharge la version de Gradle fixée et vérifie la somme de contrôle SHA-256 configurée.

Sur macOS / Linux :

```sh
./gradlew assembleDebug
```

Sur Windows PowerShell :

```powershell
.\gradlew.bat assembleDebug
```

L'APK est écrit dans `app/build/outputs/apk/debug/app-debug.apk`.

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

La mise à jour d'une installation existante exige la même clé de signature. Ne désinstallez pas un coffre existant pour contourner une différence de signature : cela supprime les données de l'application et ses clés Keystore. Les versions officielles nécessitent les identifiants de signature de publication du projet ; une compilation locale de débogage utilise une clé de développement.

<a id="troubleshooting"></a>
## Dépannage

<a id="the-phone-is-not-detected"></a>
### Le téléphone n'est pas détecté

Vérifiez le câble USB, l'activation du débogage USB et l'autorisation de l'ordinateur sur l'appareil. `adb devices -l` doit afficher le numéro de série voulu comme connecté. Un émulateur hors ligne est une cible distincte ; sélectionnez explicitement le téléphone physique lorsque les deux apparaissent.

<a id="shizuku-is-not-available"></a>
### Shizuku n'est pas disponible

Ouvrez Shizuku et confirmez que son service fonctionne. Relancez-le après un redémarrage de l'appareil si nécessaire, puis revenez dans AVault et autorisez la connexion. L'état de connexion de la bibliothèque est actualisé au retour et lors des changements de connexion Binder.

<a id="a-recording-is-silent-or-one-sided"></a>
### Un enregistrement est silencieux ou unilatéral

Vérifiez la version d'Android, le modèle de l'appareil, l'application d'appel, le mode de détection, la source de capture et le codec. Essayez une autre configuration de capture prise en charge et un appel court avec autorisation. Les restrictions d'Android et des applications tierces peuvent empêcher toute configuration fonctionnelle.

<a id="a-recording-will-not-play"></a>
### Un enregistrement ne se lit pas

Conservez l'original chiffré. Vérifiez qu'il appartient à l'installation et à la clé Keystore actuelles. Un fichier corrompu, un enregistrement incomplet, une clé manquante ou un média non pris en charge peuvent empêcher la lecture. Ne supprimez pas le coffre et n'effacez pas le stockage de l'application pour tenter de résoudre rapidement le problème.

<a id="the-recording-is-missing-from-a-filter"></a>
### Un enregistrement manque dans un filtre

Choisissez Tous et effacez la recherche. Sauvegardés affiche les favoris ; ce filtre est indépendant de l'activation de la conservation automatique. Vérifiez si un enregistrement sans favori était concerné par la politique de conservation choisie.

<a id="an-apk-will-not-update"></a>
### Un APK refuse de se mettre à jour

Une différence de signature nécessite une version signée avec la clé d'origine. Un code de version supérieur ne peut pas remplacer une identité de signature différente. Gardez l'application actuelle installée pendant la résolution du problème de compilation ou de signature.

<a id="reporting-a-bug"></a>
### Signaler un bug

Indiquez la version d'AVault, la version d'Android, le modèle de l'appareil, l'application d'appel, la configuration de capture/détection choisie et les étapes reproductibles. Utilisez des données synthétiques si possible. Ne joignez pas d'enregistrements réels, de numéros de téléphone non masqués, d'identifiants de débogage ou de données Keystore à un signalement public.

Vous trouverez davantage de détails dans le [dépannage](../docs/troubleshooting.md) et l'[assistance](../docs/SUPPORT.md).

<a id="validation-and-compatibility"></a>
## Validation et compatibilité

La mise à jour 2.0.1 a été compilée avec la chaîne d'outils Gradle fixée et installée par-dessus un coffre existant sur un **Samsung Galaxy A26, Android 16 / API 36**. Les vérifications manuelles de l'interface utilisaient une application d'exemple isolée et couvraient le déverrouillage PIN, la recherche par nom, le filtre Sauvegardés, la navigation Confidentialité/Stockage et l'apparence claire/sombre.

Le site web a été vérifié aux largeurs d'écran d'ordinateur et de téléphone, y compris les écritures de droite à gauche et non latines. Les pages générées sont vérifiées pour l'exhaustivité des traductions, le fonctionnement des ressources locales, les URL canoniques par langue, les variantes linguistiques réciproques et un plan de site de 20 langues.

Ces vérifications n'établissent pas une compatibilité avec tous les téléphones Android ou toutes les applications d'appel. **Aucun test de capture audio d'un appel réel n'a été effectué pendant cette mise à jour.** Aucun audit de sécurité indépendant, aucune certification juridique ni aucune recommandation de clients professionnels ne sont revendiqués. L'APK téléchargeable est explicitement une version de développement signée pour le débogage.

<a id="website-and-product-images"></a>
## Site web et images du produit

La page du produit est un site statique dans `docs/`, publié via GitHub Pages. Elle propose 20 langues avec des URL distinctes explorables, des contenus et métadonnées traduits et des liens réciproques entre langues. L'arabe, le persan et l'ourdou utilisent une mise en page de droite à gauche. L'API publique GitHub actualise le nombre d'étoiles, avec un instantané statique daté lorsqu'elle n'est pas disponible.

Le README est disponible en anglais, espagnol, français, italien, allemand, arabe, chinois simplifié, thaï, filipino, vietnamien, russe, japonais, hindi, portugais, indonésien, coréen, turc, bengali, ourdou et persan. Utilisez les liens de langue en haut de cette page. Les traductions se trouvent dans `translations/README.<language>.md` et pointent vers la page du produit correspondante.

Modifiez `tools/site-template.html` et `docs/locales/*.json`, puis régénérez les pages avec `python tools/build_website.py`. Seule la bibliothèque standard Python est utilisée ; les ressources et polices système sont locales.

```sh
python -m http.server 4173 --directory docs
```

Ouvrez `http://localhost:4173`. Les métadonnées de recherche comprennent une URL canonique, une carte Open Graph / Twitter, des données structurées SoftwareApplication, un plan de site et un fichier robots. Maintenez la cohérence de l'origine canonique et des URL d'images sociales si le domaine public change.

Pour des prises de vue reproductibles, `assembleScreenshots` compile une application d'exemple isolée avec l'identifiant d'application `.screenshots`. Elle ne met pas à jour le coffre installé et utilise du silence généré ainsi que des contacts fictifs. Lancez `com.kitsumed.shizucallrecorder.screenshots.ScreenshotActivity` avec un extra de type chaîne `screen` valant `library`, `lock` ou `settings`. Le code PIN réservé à l'exemple est `2468`. Cette édition sert aux images du produit et aux vérifications manuelles de l'interface, pas à l'enregistrement quotidien.

<a id="contribute"></a>
## Contribuer

Les signalements, les rapports de compatibilité reproductibles et les pull requests ciblées sont bienvenus. Lisez [CONTRIBUTING.md](../CONTRIBUTING.md) avant de contribuer. Pour un problème de sécurité, utilisez le [signalement privé de vulnérabilités](https://github.com/arpanjot-coding/AVault/security/advisories/new) lorsqu'il est disponible plutôt que de publier des détails sensibles dans un ticket.

<a id="responsible-use-warranty-and-liability"></a>
## Utilisation responsable, garanties et responsabilité

AVault est présenté principalement pour la **recherche légale, l'enseignement et l'évaluation fondée sur le consentement**. Utilisez-le uniquement sur des appareils, comptes et conversations auxquels vous êtes autorisé à accéder et que vous êtes autorisé à enregistrer. Recueillez tout consentement requis des participants et fournissez les avis nécessaires avant l'enregistrement ; l'application ne le fait pas pour vous.

Ne l'utilisez pas pour des interceptions illégales, une surveillance dissimulée sans autorisation légale, du harcèlement, de la traque, un accès non autorisé ou la collecte/divulgation illicite d'enregistrements. Qualifier une activité de recherche n'accorde pas le droit d'enregistrer. Vous restez responsable de votre déploiement, des autorisations, des choix d'enregistrement, de la conservation, de la sécurité et du partage.

Le logiciel et la documentation sont fournis en l'état, sans promesse d'adéquation, d'exactitude, de fonctionnement ininterrompu, d'exhaustivité des enregistrements, de conformité légale ou de sécurité contre toute menace. Dans la mesure permise par le droit applicable et les licences régissant le logiciel, les auteurs, contributeurs et distributeurs excluent les garanties et la responsabilité résultant de l'utilisation, de l'impossibilité d'utilisation, de la perte de données, de la divulgation ou de l'utilisation abusive. Rien dans ces avis n'exclut des droits ou responsabilités qui ne peuvent légalement être exclus, ni ne modifie une garantie écrite expresse.

Lisez l'intégralité de [DISCLAIMER.md](../DISCLAIMER.md). Ces avis décrivent l'utilisation prévue et répartissent les responsabilités ; ils ne garantissent pas une immunité de responsabilité et n'ajoutent pas de restriction réservant l'usage à la recherche aux droits déjà accordés par les licences open source.

<a id="licensing-notes"></a>
## Notes sur les licences

Le dépôt comprend actuellement un [fichier LICENSE MIT](../LICENSE), tandis que de nombreux fichiers source contiennent des mentions **GPL-3.0-or-later**. La mention applicable à un fichier, les licences de son code amont et celles de ses dépendances doivent être respectées ; le fichier de premier niveau ne doit pas être interprété comme supprimant ces obligations. Le [texte standard GPL v3](../LICENSES/GPL-3.0-or-later.txt) est inclus pour accompagner les mentions existantes du code source.

Cette mise à jour conserve le fichier de licence original et les mentions du code source. Elle ne résout pas la titularité du droit d'auteur et ne change pas la licence de l'application combinée. Une clarification par le mainteneur de la présentation des licences à l'échelle du dépôt reste nécessaire avant de présenter l'ensemble du projet sous une licence unique. Le [texte de référence MIT](https://opensource.org/license/mit) comme le [texte de référence GPL v3](https://opensource.org/license/gpl-3.0) contiennent des dispositions de garantie et de responsabilité, sous réserve du droit applicable.

</div>
