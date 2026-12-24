# Segurança dos dados (Data safety)

Onde: **Política e programas → Conteúdo do app → Segurança dos dados**.

Análise baseada no código em `main` (`7d9c77d`), revista em 24/12/2026 contra o
código da 0.2.0, e na política publicada em
`https://lucasmm96.github.io/opentxt/privacy/`. Definições oficiais em
`sources.md`.

> **Revisão de 24/12/2026 para a 0.3.0:** esta versão introduz anúncios (Google
> AdMob) e, com eles, a permissão `INTERNET` e o uso do ID de publicidade. Os
> números de bibliotecas, DEX e ocorrências de `admob` citados abaixo eram
> verdadeiros até a 0.2.0 e estão marcados como **desatualizados** onde se
> aplica; a análise completa, com números remedidos no AAB novo, precisa ser
> refeita antes do próximo upload — ver a pendência em `sources.md`.

> **Leia antes de preencher:** a seção 8 registra uma ambiguidade real sobre o
> salvamento em provedores de nuvem. A resposta recomendada está na seção 6, mas
> a decisão é do responsável.

---

## 1. Resumo técnico dos fluxos de dados

### 1.1. Abrir um arquivo

`PersistableDocumentContracts.kt:22-32` dispara `ACTION_OPEN_DOCUMENT` com
`CATEGORY_OPENABLE`, tipo `*/*` e `EXTRA_MIME_TYPES` restringindo a arquivos de
texto. A URI devolvida pelo seletor do sistema é entregue a
`EditorViewModel.openDocument`, que:

1. chama `takePersistableUriPermission` com leitura e escrita
   (`EditorViewModel.kt:431`);
2. consulta `DISPLAY_NAME` e `SIZE` pelo `ContentResolver`;
3. lê o conteúdo com `openInputStream` e o decodifica em memória
   (`DocumentCodec.read`).

**O conteúdo vai do provedor para o processo do aplicativo.** O aplicativo não
copia o arquivo para o próprio armazenamento.

### 1.2. Salvar um arquivo

- Documento já aberto: grava na mesma URI com `openOutputStream(uri, "wt")`
  (`EditorViewModel.kt:386`).
- Documento novo, ou codificação não reconhecida: `ACTION_CREATE_DOCUMENT`
  (`PersistableDocumentContracts.kt:36-44`) deixa o usuário escolher onde criar.

Depois de gravar, o aplicativo **relê o arquivo e compara byte a byte** para
confirmar que a gravação ocorreu (`DocumentWriter.kt`).

### 1.3. Arquivos recebidos de outros aplicativos

O manifesto declara `ACTION_VIEW` e `ACTION_EDIT` para `content://` com
`text/*`, `application/json`, `application/xml` e `application/javascript`
(`AndroidManifest.xml:27-50`). O aplicativo recebe a URI, lê o arquivo e passa a
tratá-lo como documento atual — inclusive gravando nele ao salvar.

### 1.4. Concessões de URI

O aplicativo pede concessão **persistente** de leitura e escrita
(`FLAG_GRANT_PERSISTABLE_URI_PERMISSION`), para que a lista de recentes consiga
reabrir o arquivo depois. A concessão é administrada pelo Android e **não é
liberada** quando o usuário remove um item da lista de recentes — só termina com
a desinstalação ou com a revogação nas configurações do sistema.

### 1.5. Armazenamento local

Quatro itens, todos na área privada do aplicativo:

| Onde | Chave | Conteúdo |
|---|---|---|
| DataStore privado (`data/AppDataStore.kt`, arquivo `settings`) | `theme_mode` | `light`, `dark` ou `system` |
| DataStore privado, arquivo `settings` | `recent_files` | Até 10 registros JSON, cada um com **URI, nome do arquivo e data/hora do último acesso** |
| DataStore privado, arquivo `settings` | `has_seen_tutorial` | `true` depois que o tutorial de primeiro uso foi exibido (`data/OnboardingRepository.kt`) |
| **SharedPreferences** privado (`data/LanguageRepository.kt`, arquivo `language`) | `app_language` | `system`, `pt-BR`, `es` ou `en` |

A escolha de idioma é a **única** preferência guardada fora do DataStore, e a
exceção tem motivo: ela é lida de forma síncrona em `Activity.attachBaseContext`,
antes de os recursos da Activity existirem — uma leitura de DataStore ali
bloquearia a thread principal em I/O de disco na abertura do aplicativo.

Nada disso sai do aparelho, e tudo é excluído do backup do Google e da
transferência entre aparelhos (`allowBackup="false"` + regras de extração).

### 1.6. Conteúdo em memória

O texto em edição vive em `EditorState.text` e no `TextFieldState` do Compose, e
é espelhado no `SavedStateHandle` (até 100 000 caracteres) para sobreviver à
morte de processo. É memória, nunca disco.

### 1.7. Política de privacidade

A política é exibida **dentro do aplicativo**. O item "Política de privacidade"
do menu do editor e da tela de configurações empurra a tela `Screen.Privacy`
(`OpentxtApp.kt:96` e `OpentxtApp.kt:101`), renderizada por
`ui/privacy/PrivacyScreen.kt` a partir das strings de `values/privacy.xml` e das
traduções. Nenhuma conexão é aberta para mostrá-la.

O único ponto que sai do aplicativo é o link no rodapé da própria política, que
dispara `ACTION_VIEW` com a URL publicada (`PrivacyScreen.kt:270`) e só é
acionado por toque explícito do usuário. **Quem acessa a rede é o navegador**,
não o OpenTxt — a permissão `INTERNET` do aplicativo serve apenas a pedir e exibir
anúncios.

### 1.8. Uso de rede e publicidade (0.3.0 em diante)

**Até a 0.2.0**, esta seção afirmava corretamente que o app não tinha nenhuma
permissão de rede nem SDK de anúncios. **A partir da 0.3.0**, isso deixa de ser
verdade:

- O manifesto passa a declarar `android.permission.INTERNET` e
  `android.permission.ACCESS_NETWORK_STATE`, acrescentadas para que o SDK de
  anúncios possa solicitar e exibir anúncios.
- A biblioteca `com.google.android.gms:play-services-ads` mescla
  automaticamente ao manifesto a permissão de nível de assinatura
  `com.google.android.gms.permission.AD_ID`, usada para ler o ID de
  publicidade do aparelho.
- O app agora contém o Google Mobile Ads SDK (`com.google.android.gms.ads.*`),
  visível no DEX de release — o oposto do que a medição da 0.2.0 registrava
  (zero ocorrências de `admob`). A contagem de bibliotecas do AAB subiu de 126
  para 162, e o DEX descomprimido de 2,47 MiB para 5,91 MiB — as medições estão
  em `sources.md`.
- O app passa a ter um cliente HTTP, embutido no SDK de anúncios, usado
  exclusivamente para solicitar e exibir anúncios — não para nenhuma outra
  finalidade do editor, que continua funcionando inteiramente offline.
- Nenhum `WebView` próprio do app continua valendo; o SDK de anúncios pode usar
  um internamente para renderizar certos formatos de criativo, fora do
  controle do código do OpenTxt.

Ver `other-declarations.md` para a declaração de anúncios e de uso do ID de
publicidade, e a seção 8 abaixo (nova) para a análise de coleta.

---

## 2. Tipos de dados que podem estar envolvidos

Pela taxonomia do formulário:

| Tipo da Play | Onde aparece no OpenTxt | Sai do aparelho pelo app? |
|---|---|---|
| **Files and docs** — "arquivos ou documentos do usuário, ou informações sobre eles, como nomes de arquivo" | Conteúdo do documento lido/gravado; **nome do arquivo** guardado na lista de recentes | **Não** pelo aplicativo (ver seção 4) |
| **Device or other IDs** — identificador de publicidade (Advertising ID) | Lido pelo SDK do Google Mobile Ads (AdMob) para selecionar e medir anúncios; não lido nem usado por código próprio do OpenTxt | **Sim**, pelo SDK de anúncios — enviado ao Google. Novo a partir da 0.3.0; ver seção 8 |
| App activity | — | Não |
| Personal info, location, contacts, messages, photos, financial, health | Não há qualquer acesso pelo código do OpenTxt. O SDK de anúncios pode inferir localização aproximada a partir do endereço IP da requisição, não por permissão de localização do app (o app não a solicita) | Não, pelo código do OpenTxt; ver seção 8 para o que o SDK de anúncios processa |

---

## 3. Dados processados exclusivamente no dispositivo

Pela definição oficial, dado acessado pelo aplicativo que **é apenas processado
localmente e não é enviado para fora do aparelho não precisa ser declarado**:

- conteúdo dos documentos enquanto estão abertos (memória);
- preferência de tema;
- escolha de idioma da interface;
- se o tutorial de primeiro uso já foi exibido;
- lista de até dez arquivos recentes, incluindo nome e data;
- estado de sessão no `SavedStateHandle`.

---

## 4. Quando o conteúdo pode chegar a um provedor externo

O seletor do Android lista **provedores de documentos**, não pastas locais. Se o
usuário escolher um provedor com sincronização em nuvem (Google Drive, Dropbox,
OneDrive, armazenamento de fabricante), o arquivo que o OpenTxt grava é entregue
a esse provedor, que pode sincronizá-lo para os servidores dele.

Três pontos delimitam esse caso:

1. **A escolha é do usuário**, feita no seletor do sistema, com o provedor
   identificado na tela.
2. **O aplicativo não transmite nada.** Ele escreve bytes em um
   `ContentProvider` por IPC; não possui permissão de internet nem código de
   rede. O envio para fora do aparelho, se acontecer, é feito **pelo provedor**,
   sob os termos e a política de privacidade dele.
3. **O desenvolvedor não tem acesso** a esses dados em momento algum.

O mesmo vale na leitura: se o arquivo aberto estiver em nuvem, é o provedor que
o traz ao aparelho.

---

## 5. Análise: coleta, compartilhamento ou exceção

### Coleta — **sim, mas só o ID de publicidade**

A definição oficial é: *"Collect means transmitting data from your app off a
user's device"*. O código do OpenTxt não transmite nada: a varredura do
`classes.dex` de release não encontrou nenhuma classe `java.net.*`,
`javax.net.*`, `android.net.http.*` ou `okhttp3.*` no código do aplicativo, e o
conteúdo dos documentos nunca sai do aparelho. O que existe, além disso, é
leitura e gravação em um provedor de documentos escolhido pelo usuário, por IPC.

**A partir da 0.3.0**, porém, o aplicativo empacota o Google Mobile Ads SDK, que
transmite ao Google o identificador de publicidade e as informações de
dispositivo descritas na seção 1.8. É transmissão de dado para fora do aparelho,
ainda que feita pelo SDK de anúncios e não pelo código do editor — e é por isso
que a resposta à primeira pergunta do formulário passa a ser "Sim" (seção 6).

Uma segunda questão, independente dessa, é se a gravação em provedor de nuvem
conta como coleta. A FAQ do Google para esse caso começa por reconhecer que a
resposta **depende da implementação**:

> *"It depends on the particular implementation. If the user chooses to upload
> their data directly to their own external drive or cloud storage account [...]
> and this upload is governed by the external drive or cloud storage provider's
> terms of service and privacy policy, and your app never collects or accesses
> the data in question, then your app does not need to declare the collection of
> this data."*

São três condições, e a terceira — *"your app never collects or accesses the data
in question"* — **não é literalmente satisfeita pelo OpenTxt**: o aplicativo
acessa o dado, porque é ele que lê e grava os bytes. A FAQ parece redigida para
aplicativos que apenas encaminham o usuário a um serviço externo, e não para um
editor que produz o conteúdo e o escreve no provedor escolhido.

A dispensa, portanto, existe, mas não cobre este caso de forma inequívoca. A
análise completa está na **seção 8**, e é ela que sustenta a recomendação de
**não** marcar *Files and docs*.

### Compartilhamento — **sim, com o Google**

*"Sharing refers to transferring user data collected from your app to a third
party."* **A partir da 0.3.0 a resposta é "Sim"**: o ID de publicidade coletado
pelo SDK de anúncios é transferido ao Google, que é terceiro. É o que a seção 6
recomenda marcar.

Os dois fundamentos abaixo descrevem o **conteúdo dos documentos**, que continua
não sendo compartilhado pelo aplicativo:

1. **Não há dado do documento coletado pelo aplicativo.** O compartilhamento
   pressupõe dado coletado; não havendo coleta do conteúdo, não há o que
   compartilhar.
2. **A entrega ao provedor decorre de ação específica do usuário.** Ainda que se
   adotasse a leitura estrita e a gravação em nuvem fosse tratada como coleta, a
   transferência resultaria de uma **ação específica iniciada pelo usuário** — a
   escolha do provedor e do destino do documento, feita por ele no seletor do
   sistema — com expectativa razoável de que o arquivo seja gravado onde ele
   escolheu. É exatamente a hipótese que a própria Play lista como exceção à
   declaração de compartilhamento.

Vale registrar que a definição de compartilhamento **não exige servidor próprio**:
ela alcança expressamente transferências no mesmo aparelho para outros
aplicativos. O que sustenta a resposta aqui não é a ausência de servidores, e sim
a ausência de qualquer entrega de dado do usuário a outro aplicativo. A única
coisa que o OpenTxt entrega a outro app é a URL da política de privacidade, que
não contém dado do usuário.

### Processamento local — não é declarável

Os itens da seção 3 não entram no formulário.

---

## 6. Respostas recomendadas para o formulário

**A partir da 0.3.0 a resposta à primeira pergunta muda de "Não" para "Sim"**,
por causa do ID de publicidade processado pelo SDK de anúncios — é uma
mudança de fato, não de interpretação, diferente da ambiguidade discutida na
seção 8 (que trata apenas do conteúdo de documentos salvos em provedores de
nuvem).

| Pergunta do formulário | Resposta recomendada |
|---|---|
| O app coleta ou compartilha algum dos tipos de dados de usuário exigidos? | **Sim** |
| Tipos de dados — marcar | **Device or other IDs** (ID de publicidade) |
| Tipos de dados — não marcar | Localização, informações pessoais, financeiras, saúde, mensagens, fotos e vídeos, contatos, atividade no app, atividade na Web, desempenho do app. **Files and docs** continua **não** marcado — ver seção 8 para a ambiguidade específica desse tipo |
| Finalidade do ID de publicidade | **Advertising or marketing** |
| Coleta opcional ou obrigatória | Obrigatória para exibir anúncios; não há opção de usar o app com anúncios sem o SDK processar o ID |
| Os dados são processados de forma efêmera? | Não — a retenção é decidida pelo Google, não pelo OpenTxt |
| O dado é criptografado em trânsito? | **Sim** — o SDK do Google Mobile Ads usa HTTPS |
| O usuário pode solicitar a exclusão dos dados? | Não há um fluxo de exclusão do OpenTxt, porque o dado nunca chega ao desenvolvedor; o controle do usuário é o nativo do Android (seção 6 da política: redefinir ou desativar a personalização do ID de publicidade nas configurações) |
| URL da política de privacidade | `https://lucasmm96.github.io/opentxt/privacy/` |

Consequência prática: a ficha pública deixa de exibir "Nenhum dado coletado" e
passa a mostrar que o app coleta um ID de dispositivo e o compartilha com
terceiros, com a finalidade de publicidade — o selo correspondente ao uso de
um SDK de anúncios padrão. Isso é coerente com a declaração de "Contém
anúncios: Sim" em `other-declarations.md` e precisa estar refletido também na
política de privacidade publicada.

### Se a leitura estrita prevalecer (plano B)

Caso se decida que a gravação em provedor de nuvem conta como coleta, a
declaração mínima coerente seria:

| Campo | Valor |
|---|---|
| Tipo de dado | **Files and docs** |
| Coletado | Sim |
| Compartilhado | Não |
| Finalidade | **App functionality** (funcionalidade do app) |
| Opcional ou obrigatório | Opcional — só ocorre se o usuário salvar em um provedor externo |
| Processado efemeramente | Não (o arquivo é persistido, ainda que pelo provedor) |

Isso **não** deve ser preenchido por precaução sem decisão: declarar coleta
inexistente também é imprecisão, e contradiria a política publicada, que afirma
que o conteúdo dos documentos não é enviado ao desenvolvedor nem a terceiros.

---

## 7. Justificativa técnica, item a item

| Resposta | Evidência |
|---|---|
| Coleta — ID de publicidade | Empacota o Google Mobile Ads SDK (`play-services-ads`); manifesto com `INTERNET`; DEX contém as classes do SDK |
| Coleta — nenhuma do aplicativo | Nenhum cliente HTTP no código do editor; varredura do `classes.dex` sem `java.net.*`, `javax.net.*`, `android.net.http.*` ou `okhttp3.*` próprios |
| Compartilhamento — ID de publicidade | O SDK de anúncios transfere o ID de publicidade ao Google, terceiro |
| Compartilhamento — nenhum do aplicativo | Sem `ACTION_SEND`, sem `createChooser`, sem API de compartilhamento no código |
| Files and docs não é coletado | O conteúdo é lido e gravado localmente via `ContentResolver`; não há upload para servidor do desenvolvedor |
| Processamento local | DataStore privado, SharedPreferences privado e memória; `allowBackup="false"` e regras de extração excluem tudo |
| Nome de arquivo | Guardado em `recent_files` **apenas no aparelho**; não é transmitido |
| Concessão persistente de URI | `takePersistableUriPermission` — é permissão de acesso, não coleta de dado |
| Link da política | `ACTION_VIEW` para o navegador externo; quem abre a conexão é o navegador, não o app |

---

## 8. Ambiguidade que precisa de decisão

**O que é ambíguo.** A orientação oficial que dispensa declarar a gravação em
nuvem tem três condições, e a terceira não é literalmente satisfeita:

> *"...and your app never collects or accesses the data in question..."*

O OpenTxt **acessa** o dado — é ele que lê e grava os bytes. A orientação parece
pensada para aplicativos que apenas encaminham o usuário a um serviço externo,
não para um editor que produz o conteúdo e o escreve no provedor escolhido.

**Por que ainda assim a resposta é "Não".** A definição de coleta é sobre o
aplicativo transmitir dados para fora do aparelho. O OpenTxt não tem como
transmitir: não possui permissão de internet nem código de rede. A gravação
termina no `ContentProvider`; o que o provedor faz depois é processamento dele,
sob a conta e os termos do próprio usuário. A resposta também é coerente com o
que a política publicada afirma.

**Risco.** Um revisor que leia "transmitting data from your app off a user's
device" de forma a incluir a gravação em provedor sincronizado poderia discordar.

**Como obter clareza antes de preencher**

1. Abrir um caso no **suporte a políticas do Google Play** (Play Console →
   Ajuda → Fale conosco), descrevendo exatamente o fluxo: "o app grava o
   conteúdo em uma URI escolhida pelo usuário via `ACTION_CREATE_DOCUMENT`; o
   app não possui permissão de internet; parte dos provedores sincroniza em
   nuvem. Isso deve ser declarado como coleta de Files and docs?"
2. Registrar a resposta obtida neste arquivo, com data.
3. Só então preencher o formulário.

**Enquanto isso**, a recomendação é responder **"Não"**, por ser a leitura
sustentada pela definição principal, pela ausência de qualquer capacidade de
rede no aplicativo e pela coerência com a política já publicada.

---

## 9. Coerência com a política publicada

A política, na seção 6, descreve agora a publicidade do Google AdMob e o que
ela processa (ID de publicidade, dados gerais do aparelho, localização
aproximada por IP), ao lado da afirmação de que o aplicativo não envia dados a
servidores próprios por iniciativa própria, e de que, ao salvar em um provedor
externo escolhido pelo usuário, o conteúdo gravado é entregue ao provedor
responsável por aquele arquivo. A resposta **"Sim"** desta seção — limitada ao
ID de publicidade — é coerente com essa descrição: declarar a coleta feita pelo
SDK de anúncios no formulário não contradiz a política, desde que a política
mencione essa coleta, como passou a mencionar nesta revisão. **Qualquer
declaração de anúncios no formulário sem a política citar o parceiro de
publicidade seria a inconsistência a evitar.**

---

## 10. Notas regulatórias

### 10.1. Responsabilidade pela declaração

A documentação oficial é explícita quanto a quem responde pelo conteúdo do
formulário:

> *"You alone are responsible for making complete and accurate declarations in
> your app's store listing on Google Play."*

O Google revisa o aplicativo, mas não apura o tratamento de dados no lugar do
desenvolvedor. Duas consequências práticas:

- a decisão sobre a ambiguidade da seção 8 é do responsável pelo aplicativo, e
  não há validação prévia do Google que a corrija antes da publicação;
- as declarações precisam ser mantidas atualizadas — qualquer recurso futuro que
  passe a transmitir dados exige revisar o formulário.

Fonte: página de Segurança dos dados
(<https://support.google.com/googleplay/android-developer/answer/10787469>),
listada em `sources.md`.

### 10.2. LGPD e os metadados guardados no aparelho

A lista de arquivos recentes guarda, no aparelho, o **nome do arquivo**, o
endereço (URI) e a data do último acesso (`RecentFilesRepository.kt:57-59`).
Dependendo do contexto, um nome de arquivo pode constituir dado pessoal: nomes
como `declaracao-irpf-2026.txt` ou `contrato-joao.txt` identificam, ou ajudam a
identificar, uma pessoa.

O que se pode afirmar com base no código:

- esses metadados permanecem no armazenamento privado do aplicativo e **não são
  transmitidos** pelo OpenTxt a lugar nenhum;
- estão excluídos do backup do Google e da transferência entre aparelhos
  (`allowBackup="false"` e regras de extração);
- são apagados quando o usuário remove o item da lista, limpa os dados do
  aplicativo ou o desinstala.

O que **não** se afirma aqui: se, e em que medida, o desenvolvedor é controlador
desses dados para os fins da LGPD. Tratar dado que nunca chega ao desenvolvedor e
permanece sob controle do usuário é uma qualificação que depende de análise
jurídica. A política publicada já descreve esse tratamento de forma factual, e
esta nota apenas registra o ponto para validação — **sem emitir conclusão
jurídica**.
