<div lang="fr" dir="ltr">

<h1 align="center">
  <a href="https://www.humnod.com/products/avault"><img src="../docs/assets/current/avault-banner.svg" width="100%" alt="AVault · HumNod"></a>
</h1>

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
  <a href="https://www.humnod.com/products/avault">Site web</a> ·
  <a href="https://www.humnod.com/products/avault#downloads">Télécharger</a> ·
  <a href="../docs/SETUP.md">Installation et configuration</a> ·
  <a href="../SECURITY.md">Sécurité</a>
</p>

AVault est un enregistreur d'appels Android et un coffre audio chiffré, gratuit et open source. Organisez vos enregistrements, retrouvez rapidement une conversation et choisissez ce qui reste dans votre bibliothèque.

> **Utilisation prévue :** recherche légale, enseignement et évaluation fondée sur le consentement, sur des appareils et pour des conversations que vous êtes autorisé à enregistrer. AVault ne recueille pas le consentement et ne détermine pas à votre place si vous disposez d'une autorisation légale. Le logiciel est fourni en l'état, sous réserve des mentions de licence applicables et des dispositions légales auxquelles il ne peut être dérogé. Lisez l'[avertissement relatif à l'utilisation, aux garanties et à la responsabilité](../DISCLAIMER.md) avant utilisation.

**Android 11+** · [AVault 2.2.0 (49)](https://www.humnod.com/products/avault#downloads) · [AVault Helper 1.0.13 (14)](https://www.humnod.com/products/avault/helper)

<a id="a-look-inside"></a>
## Aperçu de l'application

<p align="center">
  <img src="../docs/assets/current/recents.png" alt="AVault · Recents" width="30%">
  <img src="../docs/assets/current/call.png" alt="AVault · Call" width="30%">
  <img src="../docs/assets/current/vault.png" alt="AVault · Vault" width="30%">
</p>

<a id="contents"></a>
## Sommaire

- [Fonctionnalités](#features)
- [Installation et configuration d’AVault Helper](#get-started)
- [Référence de configuration](#configuration-reference)
- [Format de chiffrement et gestion des clés](#encryption-format-and-key-management)
- [Limites de confidentialité et de sécurité](#privacy-accurately-described)
- [Compiler à partir des sources](#build-from-source)
- [Dépannage](#troubleshooting)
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

1. Installez [AVault](https://www.humnod.com/products/avault#downloads) depuis HumNod et choisissez-la comme application de téléphone par défaut. Avant de passer un appel, vérifiez les réglages d’enregistrement automatique et obtenez l’accord de chaque participant.
2. Pour enregistrer, installez aussi [AVault Helper](https://www.humnod.com/products/avault/helper) depuis HumNod sur le même téléphone. Suivez les étapes d’association par Wi-Fi ou USB. Les enregistrements des appels passés dans d’autres applications apparaissent uniquement dans le coffre. Faites un essai avec l’accord des participants, car la capture audio varie selon l’appareil et l’application.

[Wi-Fi / USB](../docs/SETUP.md#connect-avault-helper) · [AVault Helper · VoIP](../docs/SETUP.md#calls-in-other-apps)

<a id="updating-an-existing-vault"></a>
### Mettre à jour un coffre existant

Installez un APK compatible par-dessus l'installation actuelle. Conservez les données existantes de l'application et la clé de signature. Désinstaller l'application, effacer son stockage ou perdre l'accès à Keystore peut rendre les enregistrements chiffrés irrécupérables. Le code PIN de l'application n'est pas une clé de récupération indépendante de la clé de chiffrement audio.

<a id="configuration-reference"></a>
## Référence de configuration

Les paramètres sont regroupés par tâche pour faciliter la recherche des règles d'enregistrement et des contrôles de confidentialité.

<a id="recording"></a>
### Enregistrement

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
- Vérifiez les options de connexion à AVault Helper et n'accordez que les autorisations nécessaires à votre configuration.

Le code PIN de l'application et la biométrie sont des méthodes d'accès alternatives ; AVault ne les exige pas ensemble comme authentification multifacteur. Le code PIN contrôle l'accès à l'interface plutôt que de dériver la clé d'enregistrement.

<a id="storage"></a>
### Stockage

La suppression automatique est facultative. Les durées de conservation disponibles sont de **7, 14, 30, 60, 90, 180 et 365 jours**. Les enregistrements marqués comme favoris sont exclus du nettoyage automatique, que la suppression automatique soit activée ou non. Un favori n'empêche pas la suppression manuelle et ne protège pas contre la perte de données de l'appareil ou de l'application.

Le nettoyage peut s'exécuter au démarrage de l'application et via l'action des paramètres. Ne considérez pas la durée sélectionnée comme une échéance de suppression garantie en temps réel. La suppression est un effacement ordinaire de fichiers, pas un assainissement certifié du stockage flash.

<a id="appearance-and-advanced"></a>
### Apparence et paramètres avancés

Choisissez les couleurs claires, sombres, du système ou dynamiques prises en charge dans les contrôles d'apparence. Les paramètres avancés contiennent des fonctions de diagnostic et les informations du projet. Les journaux de diagnostic peuvent contenir des détails sensibles : examinez-les et masquez ces informations avant de partager un rapport.

<a id="encryption-format-and-key-management"></a>
## Format de chiffrement et gestion des clés

Le format `.vault` actuel est implémenté par [VaultEncryptionManager](../app/src/main/java/io/avault/dialer/system/security/VaultEncryptionManager.kt) :

- **Octets 0–7 :** en-tête ASCII de huit octets `AVAULT01`.
- **Octets 8–19 :** vecteur d'initialisation aléatoire de 12 octets.
- **Octets restants :** texte chiffré AES-GCM suivi de son tag d'authentification de 128 bits.
- **Algorithme :** `AES/GCM/NoPadding`, avec une clé AES de 256 bits.
- **Fournisseur de clés :** `AndroidKeyStore`, alias `AVaultMasterEncryptionKey`.

Les échecs d'authentification sont signalés par l'implémentation cryptographique. Une extension de fichier ou un en-tête reconnu ne prouve pas à lui seul qu'un fichier est valide ou déchiffrable. Un fichier `.vault` n'est pas une sauvegarde portable protégée par mot de passe ; son déchiffrement nécessite la clé Keystore associée à l'appareil et à l'application.

L'application n'exige pas StrongBox et n'atteste pas indépendamment sa présence. La protection matérielle dépend de l'appareil. Elle ne promet pas de protection contre un système d'exploitation compromis, un processus d'application compromis, un accès de débogage privilégié ou une personne pouvant utiliser une session déverrouillée.

Les empreintes des codes PIN utilisent **PBKDF2-HMAC-SHA256**, un sel aléatoire de 16 octets, **150,000 itérations** et une valeur dérivée de 256 bits. Les anciennes empreintes SHA-256 sont mises à niveau après une vérification réussie. Les tentatives échouées déclenchent une temporisation gérée par l'application ; ce n'est pas un blocage exponentiel imposé par le matériel. Voir [AppLockManager](../app/src/main/java/io/avault/dialer/system/security/AppLockManager.kt).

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
./gradlew :app:assembleDebug :helper:assembleDebug
```

Sur Windows PowerShell :

```powershell
.\gradlew.bat :app:assembleDebug :helper:assembleDebug
```

- AVault · `app/build/outputs/apk/debug/`
- AVault Helper · `helper/build/outputs/apk/debug/`

La mise à jour d'une installation existante exige la même clé de signature. Ne désinstallez pas un coffre existant pour contourner une différence de signature : cela supprime les données de l'application et ses clés Keystore. Les versions officielles nécessitent les identifiants de signature de publication du projet ; une compilation locale de débogage utilise une clé de développement.

<a id="troubleshooting"></a>
## Dépannage

<a id="the-phone-is-not-detected"></a>
### Le téléphone n'est pas détecté

Vérifiez le câble USB, l'activation du débogage USB et l'autorisation de l'ordinateur sur l'appareil. `adb devices -l` doit afficher le numéro de série voulu comme connecté. Un émulateur hors ligne est une cible distincte ; sélectionnez explicitement le téléphone physique lorsque les deux apparaissent.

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
