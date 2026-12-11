<div lang="es" dir="ltr">

<h1 align="center">
  <a href="https://www.humnod.com/products/avault"><img src="../docs/assets/current/avault-banner.svg" width="100%" alt="AVault · HumNod"></a>
</h1>

<!-- README_LANGUAGES_START -->
<p align="center">
  <a href="../README.md" lang="en"><bdi>English</bdi></a> ·
  <strong><bdi>Español</bdi></strong> ·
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
  <a href="README.ko.md" lang="ko"><bdi>한국어</bdi></a> ·
  <a href="README.tr.md" lang="tr"><bdi>Türkçe</bdi></a> ·
  <a href="README.bn.md" lang="bn"><bdi>বাংলা</bdi></a> ·
  <a href="README.ur.md" lang="ur"><bdi>اردو</bdi></a> ·
  <a href="README.fa.md" lang="fa"><bdi>فارسی</bdi></a>
</p>
<!-- README_LANGUAGES_END -->
<p align="center">Un lugar privado para tus conversaciones.</p>
<p align="center">
  <a href="https://www.humnod.com/products/avault">Sitio web</a> ·
  <a href="https://www.humnod.com/products/avault#downloads">Descargar</a> ·
  <a href="../docs/SETUP.md">Instalación y configuración</a> ·
  <a href="../SECURITY.md">Seguridad</a>
</p>

AVault es un grabador de llamadas para Android y una bóveda de audio cifrada, gratuito y de código abierto. Organiza tus grabaciones, encuentra una conversación rápidamente y elige qué conservar en tu biblioteca.

> **Uso previsto:** investigación lícita, educación y evaluación basada en el consentimiento, en dispositivos y conversaciones que tengas autorización para grabar. AVault no obtiene el consentimiento ni determina por ti si tienes permiso legal. El software se proporciona tal cual, sujeto a los avisos de licencia aplicables y a las disposiciones legales que no pueden excluirse. Lee el [aviso sobre uso, garantías y responsabilidad](../DISCLAIMER.md) antes de usarlo.

**Android 11+** · [AVault 2.2.0 (49)](https://www.humnod.com/products/avault#downloads) · [AVault Helper 1.0.13 (14)](https://www.humnod.com/products/avault/helper)

<a id="a-look-inside"></a>
## Un vistazo al interior

<p align="center">
  <img src="../docs/assets/current/recents.png" alt="AVault · Recents" width="30%">
  <img src="../docs/assets/current/call.png" alt="AVault · Call" width="30%">
  <img src="../docs/assets/current/vault.png" alt="AVault · Vault" width="30%">
</p>

<a id="contents"></a>
## Índice

- [Funciones](#features)
- [Instalación y configuración de AVault Helper](#get-started)
- [Referencia de configuración](#configuration-reference)
- [Formato de cifrado y gestión de claves](#encryption-format-and-key-management)
- [Límites de privacidad y seguridad](#privacy-accurately-described)
- [Compilar desde el código fuente](#build-from-source)
- [Solución de problemas](#troubleshooting)
- [Uso responsable, garantías y responsabilidad](#responsible-use-warranty-and-liability)
- [Notas sobre licencias](#licensing-notes)

<a id="features"></a>
## Funciones

<!-- APP_FEATURES_START -->
- **Idioma.** Interfaz y notificaciones en 20 idiomas.
- **Iniciar grabaciones manualmente.** Toca Iniciar en la notificación de AVault durante una llamada entrante o saliente. Las llamadas omitidas no crean grabaciones.
- **Exportar grabación (Audio original / MP3 / WAV).** Elige un formato de audio. La copia exportada no está cifrada; la grabación permanece en la bóveda.
<!-- APP_FEATURES_END -->

- **Una biblioteca organizada.** Busca por contacto, número de teléfono o aplicación, con filtros para llamadas telefónicas, aplicaciones de llamadas compatibles y grabaciones guardadas.
- **Audio cifrado.** AES-256-GCM cifra las grabaciones cuando está habilitado, con claves gestionadas por Android Keystore. El respaldo por hardware depende del dispositivo.
- **Bloqueo de la aplicación.** Protege el acceso con un PIN dedicado o con autenticación biométrica o del dispositivo compatible. Configura el bloqueo automático y la privacidad de pantalla.
- **Tus reglas de conservación.** Elige un período de eliminación automática o mantenla desactivada. Los marcadores excluyen las grabaciones de la limpieza automática.
- **Reproducción y uso compartido.** Escucha dentro de la aplicación o comparte expresamente una copia de audio con otra aplicación.
- **Una interfaz cuidada.** Una biblioteca legible, ajustes agrupados y compatibilidad con las preferencias existentes de colores claros, oscuros y dinámicos.
- **Orientación vertical en teléfonos.** La biblioteca, los ajustes, la configuración inicial y la pantalla de bloqueo permanecen verticales al girar el teléfono. El diálogo de eliminación de grabaciones utiliza la misma orientación.

<a id="get-started"></a>
## Primeros pasos

1. Instala [AVault](https://www.humnod.com/products/avault#downloads) desde HumNod y elígela como aplicación de teléfono predeterminada. Antes de llamar, revisa la grabación automática y pide permiso a todos los participantes.
2. Si necesitas grabar, instala también [AVault Helper](https://www.humnod.com/products/avault/helper) desde HumNod en el mismo teléfono. Sigue las instrucciones para vincularlo por Wi-Fi o USB. Las grabaciones de llamadas de otras aplicaciones aparecen solo en la bóveda. Haz una prueba con permiso, ya que la captura de audio depende del dispositivo y de la aplicación.

[Wi-Fi / USB](../docs/SETUP.md#connect-avault-helper) · [AVault Helper · VoIP](../docs/SETUP.md#calls-in-other-apps)

<a id="updating-an-existing-vault"></a>
### Actualizar una bóveda existente

Instala un APK compatible sobre la instalación actual. Conserva los datos existentes de la aplicación y la clave de firma. Desinstalar, borrar el almacenamiento o perder el acceso a Keystore puede hacer que las grabaciones cifradas sean irrecuperables. El PIN de la aplicación no es una clave de recuperación independiente para la clave de cifrado de audio.

<a id="configuration-reference"></a>
## Referencia de configuración

Los ajustes están agrupados por tarea para facilitar la búsqueda de reglas de grabación y controles de privacidad.

<a id="recording"></a>
### Grabación

- Desactiva la grabación automática de llamadas entrantes y salientes para que espere a que pulses **Iniciar** en la notificación de AVault. La grabación comienza al pulsar y se guarda al colgar. Las llamadas omitidas no crean grabaciones.
- Configura por separado la grabación automática de llamadas entrantes y salientes.
- Incluye o excluye llamadas anónimas, llamadas internacionales y contactos seleccionados cuando el modo elegido proporcione la información necesaria.
- Habilita la captura de llamadas de terceros solo después de probar la aplicación de llamadas específica. La integración con Android Telecom no garantiza que puedan capturarse ambas direcciones del audio.
- Elige las notificaciones posteriores a las llamadas, la vibración, el formato de salida y otras preferencias de grabación.

La identidad de quien llama puede tardar en estar disponible o no estarlo. Los filtros dependen de la información que Android y la aplicación de llamadas expongan; no son un mecanismo de cumplimiento legal.

<a id="audio"></a>
### Audio

El motor de grabación ofrece codificadores Opus y de la familia AAC, sujetos a los códecs expuestos por el dispositivo. Elige una fuente, un códec, una tasa de bits y una configuración de canales compatibles. Las tasas de bits más bajas reducen el tamaño del archivo, pero pueden reducir la calidad o comportarse de forma diferente según el codificador. La grabación en canales separados depende de la ruta de captura y el códec seleccionados.

Cambia un ajuste de audio cada vez y verifica una grabación corta y autorizada antes de una sesión más larga. El silencio de un lado es un problema de compatibilidad que debe investigarse, no una prueba de captura bidireccional correcta.

<a id="privacy"></a>
### Privacidad

- Habilita el bloqueo de la aplicación y configura un PIN dedicado de cuatro dígitos.
- Elige la autenticación biométrica o del dispositivo compatible y el tiempo de espera del bloqueo automático.
- Habilita el cifrado de grabaciones y la opción de privacidad de pantalla y aplicaciones recientes.
- Revisa las opciones de conexión de AVault Helper y concede solo los permisos que necesite tu configuración.

El PIN de la aplicación y la biometría son métodos de acceso alternativos; AVault no los exige juntos como autenticación multifactor. El PIN controla el acceso a la interfaz, en lugar de derivar la clave de grabación.

<a id="storage"></a>
### Almacenamiento

La eliminación automática es opcional. Los períodos de conservación disponibles son **7, 14, 30, 60, 90, 180 y 365 días**. Las grabaciones con marcadores se excluyen de la limpieza automática, esté o no habilitada la eliminación automática. Un marcador no impide la eliminación manual ni protege contra la pérdida de datos del dispositivo o la aplicación.

La limpieza puede ejecutarse al iniciar la aplicación y mediante la acción de los ajustes. No consideres el período seleccionado como un plazo garantizado de eliminación en tiempo real. La eliminación consiste en un borrado ordinario de archivos, no en una sanitización certificada del almacenamiento flash.

<a id="appearance-and-advanced"></a>
### Apariencia y opciones avanzadas

Elige colores claros, oscuros, del sistema o dinámicos compatibles mediante los controles de apariencia. Los ajustes avanzados contienen funciones de diagnóstico e información del proyecto. Los registros de diagnóstico pueden contener datos sensibles: revísalos y ocúltalos antes de compartir un informe.

<a id="encryption-format-and-key-management"></a>
## Formato de cifrado y gestión de claves

El formato `.vault` actual está implementado en [VaultEncryptionManager](../app/src/main/java/io/avault/dialer/system/security/VaultEncryptionManager.kt):

- **Bytes 0–7:** cabecera ASCII de ocho bytes `AVAULT01`.
- **Bytes 8–19:** vector de inicialización aleatorio de 12 bytes.
- **Bytes restantes:** texto cifrado AES-GCM seguido de su etiqueta de autenticación de 128 bits.
- **Cifrado:** `AES/GCM/NoPadding`, con una clave AES de 256 bits.
- **Proveedor de claves:** `AndroidKeyStore`, alias `AVaultMasterEncryptionKey`.

Los fallos de autenticación los comunica la implementación criptográfica. Una extensión de archivo o una cabecera reconocida por sí solas no demuestran que el archivo sea válido o se pueda descifrar. Un archivo `.vault` no es una copia de seguridad portátil protegida con contraseña; el descifrado requiere la clave de Keystore del dispositivo y la aplicación asociados.

La aplicación no exige StrongBox ni certifica de forma independiente su presencia. El respaldo por hardware depende del dispositivo. No promete protección frente a un sistema operativo comprometido, un proceso de aplicación comprometido, acceso privilegiado de depuración o alguien que pueda utilizar una sesión desbloqueada.

Los hashes del PIN de la aplicación utilizan **PBKDF2-HMAC-SHA256**, una sal aleatoria de 16 bytes, **150,000 iteraciones** y un valor derivado de 256 bits. Los hashes SHA-256 antiguos se actualizan tras una verificación correcta. Los intentos fallidos activan una espera gestionada por la aplicación; no es un bloqueo exponencial impuesto por hardware. Consulta [AppLockManager](../app/src/main/java/io/avault/dialer/system/security/AppLockManager.kt).

<a id="privacy-accurately-described"></a>
## La privacidad, descrita con precisión

La bóveda protege el audio almacenado; no promete protección contra todas las amenazas. La reproducción descifra el audio en un archivo temporal de la caché privada de la aplicación. Compartir crea una copia descifrada para la aplicación receptora. Una copia compartida queda fuera de la protección de la bóveda.

El bloqueo de la aplicación controla el acceso a la interfaz de AVault. Su clave de cifrado se gestiona por separado mediante Android Keystore y no se deriva del PIN de la aplicación. Un dispositivo comprometido o desbloqueado puede debilitar estas protecciones. Eliminar un archivo no garantiza su borrado forense en almacenamiento flash.

Lee [SECURITY.md](../SECURITY.md) para conocer los detalles y las limitaciones de la implementación. Graba solo cuando tengas los permisos y el consentimiento adecuados.

<a id="build-from-source"></a>
## Compilar desde el código fuente

Usa JDK 17 o posterior, Android SDK Platform 37 y las herramientas de compilación estándar del Android SDK. Los stubs del framework oculto están incluidos en este repositorio; no hace falta clonar otro repositorio.

```sh
git clone https://github.com/arpanjot-coding/AVault.git
cd AVault
```

Configura `ANDROID_HOME` con tu SDK o añade su ruta como `sdk.dir` en un archivo `local.properties` no rastreado. El wrapper de Gradle descarga la versión fijada de Gradle y verifica su suma de comprobación SHA-256 configurada.

En macOS / Linux:

```sh
./gradlew :app:assembleDebug :helper:assembleDebug
```

En Windows PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug :helper:assembleDebug
```

- AVault · `app/build/outputs/apk/debug/`
- AVault Helper · `helper/build/outputs/apk/debug/`

Actualizar una instalación existente requiere la misma clave de firma. No desinstales una bóveda existente para eludir una discrepancia de firma: eso elimina los datos de la aplicación y sus claves de Keystore. Las compilaciones de versiones oficiales requieren las credenciales de firma de publicación del proyecto; una compilación local de depuración utiliza una clave de desarrollo.

<a id="troubleshooting"></a>
## Solución de problemas

<a id="the-phone-is-not-detected"></a>
### No se detecta el teléfono

Comprueba el cable USB, el interruptor de depuración USB y la autorización del ordenador en el dispositivo. `adb devices -l` debe mostrar el número de serie deseado como conectado. Un emulador sin conexión es un destino independiente; selecciona expresamente el teléfono físico cuando aparezcan ambos.

<a id="a-recording-is-silent-or-one-sided"></a>
### Una grabación es silenciosa o solo se oye un lado

Verifica la versión de Android, el modelo del dispositivo, la aplicación de llamadas, el modo de detección, la fuente de captura y el códec. Prueba otra configuración de captura compatible y una llamada corta con permiso. Las restricciones de Android y de las aplicaciones de terceros pueden impedir encontrar una configuración funcional.

<a id="a-recording-will-not-play"></a>
### Una grabación no se reproduce

Conserva el original cifrado. Confirma que pertenece a la instalación y a la clave de Keystore actuales. Un archivo dañado, una grabación incompleta, una clave ausente o un formato multimedia no compatible pueden impedir la reproducción. No elimines la bóveda ni borres el almacenamiento de la aplicación como atajo para resolver problemas.

<a id="the-recording-is-missing-from-a-filter"></a>
### Una grabación no aparece en un filtro

Elige Todas y borra la búsqueda. Guardadas muestra los marcadores y es independiente de que la conservación automática esté habilitada. Comprueba si una grabación sin marcador cumplía los criterios de la política de conservación seleccionada.

<a id="an-apk-will-not-update"></a>
### Un APK no se actualiza

Una discrepancia de firma requiere una compilación firmada con la clave original. Un código de versión superior no puede anular una identidad de firma diferente. Mantén instalada la aplicación actual mientras resuelves el problema de compilación o firma.

<a id="reporting-a-bug"></a>
### Informar de un error

Incluye la versión de AVault, la versión de Android, el modelo del dispositivo, la aplicación de llamadas, la configuración de captura y detección seleccionada y los pasos para reproducirlo. Usa datos sintéticos cuando sea posible. No adjuntes grabaciones reales, números de teléfono sin ocultar, credenciales de depuración ni material de Keystore a un informe público.

Encontrarás más información en [solución de problemas](../docs/troubleshooting.md) y [asistencia](../docs/SUPPORT.md).

<a id="contribute"></a>
## Contribuir

Se agradecen los informes de incidencias, los informes de compatibilidad reproducibles y las solicitudes de cambios específicas. Lee [CONTRIBUTING.md](../CONTRIBUTING.md) antes de contribuir. Para un problema de seguridad, utiliza los [informes privados de vulnerabilidades](https://github.com/arpanjot-coding/AVault/security/advisories/new) cuando estén disponibles, en lugar de publicar datos sensibles en una incidencia.

<a id="responsible-use-warranty-and-liability"></a>
## Uso responsable, garantías y responsabilidad

AVault se presenta principalmente para **investigación lícita, educación y evaluación basada en el consentimiento**. Úsalo solo en dispositivos, cuentas y conversaciones a los que tengas autorización para acceder y grabar. Obtén antes de grabar el consentimiento de los participantes y proporciona los avisos que se exijan; la aplicación no lo hace por ti.

No lo uses para interceptaciones ilícitas, vigilancia encubierta sin autorización legal, acoso, seguimiento acosador, acceso no autorizado ni recopilación o divulgación ilícita de grabaciones. Etiquetar una actividad como investigación no otorga permiso para grabar. Sigues siendo responsable de tu despliegue, permisos, decisiones de grabación, conservación, seguridad y uso compartido.

El software y la documentación se proporcionan tal cual, sin promesas de idoneidad, exactitud, funcionamiento ininterrumpido, integridad de las grabaciones, cumplimiento legal ni seguridad frente a todas las amenazas. En la medida permitida por la legislación aplicable y las licencias que rigen, los autores, colaboradores y distribuidores excluyen las garantías y la responsabilidad derivadas del uso, la imposibilidad de uso, la pérdida de datos, la divulgación o el uso indebido. Nada en estos avisos excluye derechos o responsabilidades que no puedan excluirse legalmente ni modifica una garantía escrita expresa.

Lee el [DISCLAIMER.md](../DISCLAIMER.md) completo. Estos avisos describen el uso previsto y asignan responsabilidades; no garantizan inmunidad frente a la responsabilidad ni añaden una restricción de uso exclusivo para investigación a las concesiones de licencias de código abierto existentes.

<a id="licensing-notes"></a>
## Notas sobre licencias

El repositorio incluye actualmente un [archivo LICENSE de MIT](../LICENSE), mientras que muchos archivos fuente contienen avisos **GPL-3.0-or-later**. Deben respetarse el aviso aplicable a cada archivo, las licencias de su código de origen y sus dependencias; el archivo de nivel superior no debe interpretarse como una eliminación de esas obligaciones. Se incluye el [texto estándar de GPL v3](../LICENSES/GPL-3.0-or-later.txt) para acompañar los avisos existentes en el código fuente.

Esta actualización conserva el archivo de licencia original y los avisos del código fuente. No resuelve la titularidad de los derechos de autor ni cambia la licencia de la aplicación combinada. Sigue siendo necesaria una aclaración del mantenedor sobre la presentación de licencias del repositorio antes de representar todo el proyecto bajo una sola licencia. Tanto el [texto de referencia de MIT](https://opensource.org/license/mit) como el [texto de referencia de GPL v3](https://opensource.org/license/gpl-3.0) contienen disposiciones sobre garantías y responsabilidad, sujetas a la legislación aplicable.

</div>
