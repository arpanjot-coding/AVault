<div lang="pt" dir="ltr">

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
  <a href="README.ja.md" lang="ja"><bdi>日本語</bdi></a> ·
  <a href="README.hi.md" lang="hi"><bdi>हिन्दी</bdi></a> ·
  <strong><bdi>Português</bdi></strong> ·
  <a href="README.id.md" lang="id"><bdi>Bahasa Indonesia</bdi></a> ·
  <a href="README.ko.md" lang="ko"><bdi>한국어</bdi></a> ·
  <a href="README.tr.md" lang="tr"><bdi>Türkçe</bdi></a> ·
  <a href="README.bn.md" lang="bn"><bdi>বাংলা</bdi></a> ·
  <a href="README.ur.md" lang="ur"><bdi>اردو</bdi></a> ·
  <a href="README.fa.md" lang="fa"><bdi>فارسی</bdi></a>
</p>
<!-- README_LANGUAGES_END -->
<p align="center">Um lugar privado para suas conversas.</p>
<p align="center">
  <a href="https://www.humnod.com/products/avault">Site</a> ·
  <a href="https://www.humnod.com/products/avault#downloads">Baixar</a> ·
  <a href="../docs/SETUP.md">Instalação e configuração</a> ·
  <a href="../SECURITY.md">Segurança</a>
</p>

O AVault é um gravador de chamadas Android e cofre de áudio criptografado, gratuito e de código aberto. Mantenha as gravações organizadas, encontre uma conversa rapidamente e escolha o que fica na sua biblioteca.

> **Uso pretendido:** pesquisa lícita, educação e avaliação baseada em consentimento, em dispositivos e conversas que você tem autorização para gravar. O AVault não obtém consentimento nem determina por você se há permissão legal. O software é fornecido no estado em que se encontra, sujeito aos avisos de licença aplicáveis e às disposições legais que não podem ser afastadas. Leia o [aviso sobre uso, garantia e responsabilidade](../DISCLAIMER.md) antes de usar.

**Android 11+** · [AVault 2.2.0 (49)](https://www.humnod.com/products/avault#downloads) · [AVault Helper 1.0.13 (14)](https://www.humnod.com/products/avault/helper)

<a id="a-look-inside"></a>
## Uma olhada por dentro

<p align="center">
  <img src="../docs/assets/current/recents.png" alt="AVault · Recents" width="30%">
  <img src="../docs/assets/current/call.png" alt="AVault · Call" width="30%">
  <img src="../docs/assets/current/vault.png" alt="AVault · Vault" width="30%">
</p>

<a id="contents"></a>
## Conteúdo

- [Recursos](#features)
- [Instalação e configuração do AVault Helper](#get-started)
- [Referência de configuração](#configuration-reference)
- [Formato de criptografia e gerenciamento de chaves](#encryption-format-and-key-management)
- [Limites de privacidade e segurança](#privacy-accurately-described)
- [Compilar a partir do código-fonte](#build-from-source)
- [Solução de problemas](#troubleshooting)
- [Uso responsável, garantia e responsabilidade](#responsible-use-warranty-and-liability)
- [Notas de licenciamento](#licensing-notes)

<a id="features"></a>
## Recursos

<!-- APP_FEATURES_START -->
- **Linguagem.** Interface e notificações em 20 idiomas.
- **Iniciar gravações manualmente.** Toque em Iniciar na notificação do AVault durante uma chamada recebida ou efetuada. Chamadas ignoradas não geram gravações.
- **Exportar gravação (Áudio original / MP3 / WAV).** Escolha um formato de áudio. A cópia exportada não é criptografada; sua gravação permanece no cofre.
<!-- APP_FEATURES_END -->

- **Uma biblioteca organizada.** Busque por contato, número de telefone ou aplicativo, com filtros para chamadas telefônicas, aplicativos de chamadas compatíveis e gravações salvas.
- **Áudio criptografado.** Quando ativado, o AES-256-GCM criptografa as gravações com chaves gerenciadas pelo Android Keystore. O suporte de hardware depende do dispositivo.
- **Bloqueio do aplicativo.** Proteja o acesso com um PIN exclusivo ou autenticação biométrica/do dispositivo compatível. Configure o bloqueio automático e a privacidade da tela.
- **Suas regras de retenção.** Escolha um período de exclusão automática ou deixe-a desativada. Os favoritos excluem as gravações da limpeza automática.
- **Reprodução e compartilhamento.** Ouça dentro do aplicativo ou compartilhe explicitamente uma cópia de áudio com outro aplicativo.
- **Uma interface cuidadosa.** Uma biblioteca legível, configurações agrupadas e suporte às preferências existentes de cores claras, escuras e dinâmicas.
- **Orientação vertical em celulares.** A biblioteca, as configurações, a configuração inicial e a tela de bloqueio permanecem na vertical quando você gira o celular. A caixa de diálogo de exclusão de gravações usa a mesma orientação.

<a id="get-started"></a>
## Primeiros passos

1. Instale o [AVault](https://www.humnod.com/products/avault#downloads) pelo site da HumNod e defina-o como app de telefone padrão. Antes de ligar, confira as configurações de gravação automática e peça o consentimento de todos os participantes.
2. Para gravar, instale também o [AVault Helper](https://www.humnod.com/products/avault/helper) da HumNod no mesmo celular. Siga as instruções de pareamento por Wi-Fi ou USB. As gravações de chamadas de outros apps aparecem apenas no cofre. Como a captura de áudio varia conforme o aparelho e o app, faça um teste com o consentimento de todos.

[Wi-Fi / USB](../docs/SETUP.md#connect-avault-helper) · [AVault Helper · VoIP](../docs/SETUP.md#calls-in-other-apps)

<a id="updating-an-existing-vault"></a>
### Atualizar um cofre existente

Instale um APK compatível sobre a instalação atual. Preserve os dados existentes do aplicativo e a chave de assinatura. Desinstalar, limpar o armazenamento ou perder o acesso ao Keystore pode tornar as gravações criptografadas irrecuperáveis. O PIN do aplicativo não é uma chave de recuperação independente para a chave de criptografia do áudio.

<a id="configuration-reference"></a>
## Referência de configuração

As configurações são agrupadas por tarefa para facilitar a localização das regras de gravação e dos controles de privacidade.

<a id="recording"></a>
### Gravação

- Desative a gravação automática de chamadas recebidas e realizadas para aguardar um toque em **Iniciar** na notificação do AVault. A gravação começa ao tocar e é salva ao desligar. Chamadas ignoradas não criam gravações.
- Configure separadamente a gravação automática de chamadas recebidas e realizadas.
- Inclua ou exclua chamadas anônimas, internacionais e contatos selecionados quando o modo escolhido fornecer as informações necessárias.
- Ative a captura de chamadas de terceiros somente depois de testar o aplicativo de chamadas específico. A integração com o Android Telecom não garante a captura das duas direções do áudio.
- Escolha notificações após a chamada, vibração, formatação de saída e outras preferências de gravação.

A identidade de quem liga pode demorar a aparecer ou não estar disponível. Os filtros dependem das informações expostas pelo Android e pelo aplicativo de chamadas; não são um mecanismo de conformidade legal.

<a id="audio"></a>
### Áudio

O mecanismo de gravação oferece codificadores Opus e da família AAC, conforme os codecs expostos pelo dispositivo. Escolha uma fonte, codec, taxa de bits e configuração de canais compatíveis. Taxas de bits menores reduzem o tamanho do arquivo, mas podem diminuir a qualidade ou se comportar de forma diferente entre codificadores. A gravação em canais separados depende da rota de captura e do codec selecionados.

Altere uma configuração de áudio por vez e verifique uma gravação curta e autorizada antes de uma sessão mais longa. Silêncio de um lado é um problema de compatibilidade a investigar, não uma prova de captura bem-sucedida nas duas direções.

<a id="privacy"></a>
### Privacidade

- Ative o bloqueio do aplicativo e configure um PIN exclusivo de quatro dígitos.
- Escolha a autenticação biométrica/do dispositivo compatível e o tempo limite do bloqueio automático.
- Ative a criptografia de gravações e a opção de privacidade da tela e dos aplicativos recentes.
- Revise as opções de conexão do AVault Helper e conceda somente as permissões necessárias para sua configuração.

O PIN do aplicativo e a biometria são métodos alternativos de acesso; o AVault não os exige juntos como autenticação multifator. O PIN controla o acesso à interface, em vez de derivar a chave de gravação.

<a id="storage"></a>
### Armazenamento

A exclusão automática é opcional. Os períodos de retenção disponíveis são **7, 14, 30, 60, 90, 180 e 365 dias**. As gravações favoritas são excluídas da limpeza automática, independentemente de a exclusão automática estar ativada. Um favorito não impede a exclusão manual nem protege contra perda de dados do dispositivo ou do aplicativo.

A limpeza pode ocorrer ao iniciar o aplicativo e pela ação nas configurações. Não trate o período selecionado como um prazo garantido de exclusão em tempo real. A exclusão é uma remoção comum de arquivos, não uma sanitização certificada do armazenamento flash.

<a id="appearance-and-advanced"></a>
### Aparência e opções avançadas

Escolha cores claras, escuras, do sistema ou dinâmicas compatíveis nos controles de aparência. As configurações avançadas contêm funções de diagnóstico e informações do projeto. Os registros de diagnóstico podem conter detalhes sensíveis: examine e oculte esses dados antes de compartilhar um relatório.

<a id="encryption-format-and-key-management"></a>
## Formato de criptografia e gerenciamento de chaves

O formato `.vault` atual é implementado pelo [VaultEncryptionManager](../app/src/main/java/io/avault/dialer/system/security/VaultEncryptionManager.kt):

- **Bytes 0–7:** cabeçalho ASCII de oito bytes `AVAULT01`.
- **Bytes 8–19:** vetor de inicialização aleatório de 12 bytes.
- **Bytes restantes:** texto cifrado AES-GCM seguido de sua etiqueta de autenticação de 128 bits.
- **Cifra:** `AES/GCM/NoPadding`, com uma chave AES de 256 bits.
- **Provedor de chaves:** `AndroidKeyStore`, alias `AVaultMasterEncryptionKey`.

As falhas de autenticação são informadas pela implementação criptográfica. Uma extensão de arquivo ou um cabeçalho reconhecido, por si só, não comprova que o arquivo é válido ou pode ser descriptografado. Um arquivo `.vault` não é um backup portátil protegido por senha; a descriptografia exige a chave Keystore associada ao dispositivo e ao aplicativo.

O aplicativo não exige nem atesta de forma independente o StrongBox. O suporte de hardware depende do dispositivo. Ele não promete proteção contra um sistema operacional comprometido, um processo do aplicativo comprometido, acesso privilegiado de depuração ou alguém que possa usar uma sessão desbloqueada.

Os hashes do PIN do aplicativo usam **PBKDF2-HMAC-SHA256**, um salt aleatório de 16 bytes, **150,000 iterações** e um valor derivado de 256 bits. Hashes SHA-256 antigos são atualizados após uma verificação bem-sucedida. Tentativas malsucedidas acionam um tempo de espera gerenciado pelo aplicativo; não é um bloqueio exponencial imposto pelo hardware. Consulte o [AppLockManager](../app/src/main/java/io/avault/dialer/system/security/AppLockManager.kt).

<a id="privacy-accurately-described"></a>
## Privacidade, descrita com precisão

O cofre protege o áudio armazenado; não promete proteção contra todas as ameaças. A reprodução descriptografa o áudio em um arquivo temporário no cache privado do aplicativo. O compartilhamento cria uma cópia descriptografada para o aplicativo de destino. Uma cópia compartilhada fica fora da proteção do cofre.

O bloqueio do aplicativo controla o acesso à interface do AVault. A chave de criptografia é gerenciada separadamente pelo Android Keystore e não é derivada do PIN do aplicativo. Um dispositivo comprometido ou desbloqueado pode enfraquecer essas proteções. Excluir um arquivo não garante apagamento forense em armazenamento flash.

Leia [SECURITY.md](../SECURITY.md) para conhecer detalhes e limitações da implementação. Grave somente quando tiver as permissões e o consentimento adequados.

<a id="build-from-source"></a>
## Compilar a partir do código-fonte

Use JDK 17 ou posterior, Android SDK Platform 37 e as ferramentas de compilação padrão do Android SDK. Os stubs do framework oculto estão incluídos neste repositório; não é necessário clonar outro repositório.

```sh
git clone https://github.com/arpanjot-coding/AVault.git
cd AVault
```

Defina `ANDROID_HOME` como seu SDK ou adicione o caminho como `sdk.dir` em um arquivo `local.properties` não rastreado. O wrapper do Gradle baixa a versão fixada do Gradle e verifica sua soma de verificação SHA-256 configurada.

No macOS / Linux:

```sh
./gradlew :app:assembleDebug :helper:assembleDebug
```

No Windows PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug :helper:assembleDebug
```

- AVault · `app/build/outputs/apk/debug/`
- AVault Helper · `helper/build/outputs/apk/debug/`

Atualizar uma instalação existente exige a mesma chave de assinatura. Não desinstale um cofre existente para contornar uma incompatibilidade de assinatura: isso remove os dados do aplicativo e suas chaves Keystore. Compilações oficiais de lançamento exigem as credenciais de assinatura de lançamento do projeto; uma compilação local de depuração usa uma chave de desenvolvimento.

<a id="troubleshooting"></a>
## Solução de problemas

<a id="the-phone-is-not-detected"></a>
### O celular não é detectado

Confira o cabo USB, a opção de depuração USB e a autorização do computador no dispositivo. `adb devices -l` deve mostrar o número de série desejado como conectado. Um emulador offline é um destino separado; selecione explicitamente o celular físico quando os dois estiverem listados.

<a id="a-recording-is-silent-or-one-sided"></a>
### Uma gravação está silenciosa ou tem áudio de apenas um lado

Verifique a versão do Android, o modelo do dispositivo, o aplicativo de chamadas, o modo de detecção, a fonte de captura e o codec. Tente outra configuração de captura compatível e uma chamada curta com permissão. Restrições do Android e de aplicativos de terceiros podem impedir uma configuração funcional.

<a id="a-recording-will-not-play"></a>
### Uma gravação não é reproduzida

Guarde o original criptografado. Confirme que ele pertence à instalação e à chave Keystore atuais. Um arquivo corrompido, uma gravação incompleta, uma chave ausente ou mídia incompatível podem impedir a reprodução. Não exclua o cofre nem limpe o armazenamento do aplicativo como atalho para resolver problemas.

<a id="the-recording-is-missing-from-a-filter"></a>
### Uma gravação não aparece em um filtro

Escolha Todas e limpe a busca. Salvas mostra os favoritos; é independente de a retenção automática estar ativada. Verifique se uma gravação sem favorito estava sujeita à política de retenção selecionada.

<a id="an-apk-will-not-update"></a>
### Um APK não é atualizado

Uma incompatibilidade de assinatura exige uma compilação assinada com a chave original. Um código de versão maior não pode substituir uma identidade de assinatura diferente. Mantenha o aplicativo atual instalado enquanto resolve o problema de compilação ou assinatura.

<a id="reporting-a-bug"></a>
### Relatar um erro

Inclua a versão do AVault, a versão do Android, o modelo do dispositivo, o aplicativo de chamadas, a configuração de captura/detecção selecionada e etapas reproduzíveis. Use dados sintéticos quando possível. Não anexe gravações reais, números de telefone sem ocultação, credenciais de depuração ou material Keystore a um relato público.

Mais detalhes estão disponíveis em [solução de problemas](../docs/troubleshooting.md) e [suporte](../docs/SUPPORT.md).

<a id="contribute"></a>
## Contribuir

São bem-vindos relatos de problemas, relatórios reproduzíveis de compatibilidade e pull requests focados. Leia [CONTRIBUTING.md](../CONTRIBUTING.md) antes de contribuir. Para uma falha de segurança, use o [relato privado de vulnerabilidades](https://github.com/arpanjot-coding/AVault/security/advisories/new), quando disponível, em vez de publicar detalhes sensíveis em um relato.

<a id="responsible-use-warranty-and-liability"></a>
## Uso responsável, garantia e responsabilidade

O AVault é apresentado principalmente para **pesquisa lícita, educação e avaliação baseada em consentimento**. Use-o somente em dispositivos, contas e conversas que você tem autorização para acessar e gravar. Obtenha todo consentimento necessário dos participantes e forneça os avisos exigidos antes de gravar; o aplicativo não faz isso por você.

Não o use para interceptação ilícita, vigilância oculta sem autorização legal, assédio, perseguição, acesso não autorizado ou coleta/divulgação ilícita de gravações. Classificar uma atividade como pesquisa não estabelece permissão para gravar. Você continua responsável pela implantação, permissões, escolhas de gravação, retenção, segurança e compartilhamento.

O software e a documentação são fornecidos no estado em que se encontram, sem promessa de adequação, precisão, operação ininterrupta, completude das gravações, conformidade legal ou segurança contra todas as ameaças. Na medida permitida pela legislação aplicável e pelas licenças vigentes, os autores, colaboradores e distribuidores se eximem de garantias e de responsabilidade decorrentes do uso, da impossibilidade de uso, da perda de dados, da divulgação ou do uso indevido. Nada nestes avisos exclui direitos ou responsabilidades que não possam ser legalmente excluídos, nem altera uma garantia expressa por escrito.

Leia o [DISCLAIMER.md](../DISCLAIMER.md) completo. Esses avisos descrevem o uso pretendido e distribuem responsabilidades; não garantem imunidade à responsabilidade nem acrescentam uma restrição de uso exclusivo para pesquisa às concessões existentes das licenças de código aberto.

<a id="licensing-notes"></a>
## Notas de licenciamento

O repositório inclui atualmente um [arquivo LICENSE da MIT](../LICENSE), enquanto muitos arquivos-fonte contêm avisos **GPL-3.0-or-later**. O aviso aplicável a cada arquivo, o licenciamento de seu código de origem e as dependências devem ser respeitados; o arquivo na raiz não deve ser interpretado como remoção dessas obrigações. O [texto padrão da GPL v3](../LICENSES/GPL-3.0-or-later.txt) está incluído para acompanhar os avisos existentes no código-fonte.

Esta atualização preserva o arquivo de licença original e os avisos do código-fonte. Ela não resolve a titularidade dos direitos autorais nem altera a licença do aplicativo combinado. Ainda é necessário um esclarecimento do mantenedor sobre a apresentação do licenciamento em todo o repositório antes de representar o projeto inteiro sob uma única licença. Tanto o [texto de referência da MIT](https://opensource.org/license/mit) quanto o [texto de referência da GPL v3](https://opensource.org/license/gpl-3.0) contêm disposições de garantia e responsabilidade, sujeitas à legislação aplicável.

</div>
