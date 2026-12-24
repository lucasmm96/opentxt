# Segurança dos dados (Data safety)

Onde: **Política e programas → Conteúdo do app → Segurança dos dados**.

Análise baseada no código em `main` (`7d9c77d`), revista em 24/12/2026 contra o
código da 0.2.0, e na política publicada em
`https://lucasmm96.github.io/opentxt/privacy/`. Definições oficiais em
`sources.md`.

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
não o OpenTxt — o aplicativo não tem permissão de internet.

### 1.8. Ausência de transmissão própria

- Nenhuma permissão de acesso a dados, e nenhuma `INTERNET`. A única
  `uses-permission` do manifesto mesclado é
  `io.github.lucasmm96.opentxt.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, de
  nível de assinatura, acrescentada automaticamente pelas bibliotecas AndroidX;
  ela não dá acesso a nenhum dado nem à rede.
- Zero ocorrências de `googleapis`, `firebase`, `crashlytics`, `admob`,
  `analytics`, `okhttp` ou `retrofit` no DEX de release.
- 126 bibliotecas na metadata de dependências do AAB
  (`BUNDLE-METADATA/com.android.tools.build.libraries/dependencies.pb`), todas
  AndroidX, kotlinx ou utilitárias transitivas (`okio`, `listenablefuture`,
  `jspecify`); nenhuma é SDK de anúncios, de análise ou de rede. As que não são
  usadas são removidas do DEX pelo R8. Ver a nota de medição em `sources.md`.
- Nenhum `WebView`, nenhum cliente HTTP.

---

## 2. Tipos de dados que podem estar envolvidos

Pela taxonomia do formulário:

| Tipo da Play | Onde aparece no OpenTxt | Sai do aparelho pelo app? |
|---|---|---|
| **Files and docs** — "arquivos ou documentos do usuário, ou informações sobre eles, como nomes de arquivo" | Conteúdo do documento lido/gravado; **nome do arquivo** guardado na lista de recentes | **Não** pelo aplicativo (ver seção 4) |
| App activity | — | Não |
| Personal info, location, contacts, messages, photos, financial, health, device ID | Não há qualquer acesso | Não |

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

### Coleta — **provavelmente não**

A definição oficial é: *"Collect means transmitting data from your app off a
user's device"*. O OpenTxt não transmite: não tem permissão `INTERNET`, não tem
código de rede — a varredura do `classes.dex` de release não encontrou nenhuma
classe `java.net.*`, `javax.net.*`, `android.net.http.*`, `okhttp3.*` ou
`com.google.*` — e não empacota nenhum SDK de coleta. O que existe é leitura e
gravação em um provedor de documentos escolhido pelo usuário, por IPC.

A resposta é **provavelmente** "não", e não "não" com certeza, por causa da
orientação oficial sobre armazenamento em nuvem. A FAQ do Google para esse caso
começa por reconhecer que a resposta **depende da implementação**:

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
análise completa está na **seção 8**, e é ela que sustenta a recomendação.

### Compartilhamento — **Não**

*"Sharing refers to transferring user data collected from your app to a third
party."* A resposta se sustenta por **dois fundamentos independentes**, cada um
suficiente por si:

1. **Não há dado coletado pelo aplicativo.** O compartilhamento pressupõe dado
   coletado; não havendo coleta, não há o que compartilhar.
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

| Pergunta do formulário | Resposta recomendada |
|---|---|
| O app coleta ou compartilha algum dos tipos de dados de usuário exigidos? | **Não** — recomendação **provavelmente correta**; ver seção 8 |
| Tipos de dados (localização, informações pessoais, financeiras, saúde, mensagens, fotos e vídeos, **arquivos e documentos**, contatos, atividade no app, atividade na Web, desempenho do app, ID do dispositivo ou outros) | **Nenhum marcado** |
| Finalidades, coleta opcional ou obrigatória, processamento efêmero | Não se aplica (não há coleta) |
| Os dados coletados são criptografados em trânsito? | Não se aplica |
| O usuário pode solicitar a exclusão dos dados? | Não se aplica |
| URL da política de privacidade | `https://lucasmm96.github.io/opentxt/privacy/` |

A resposta "Não" à primeira pergunta é uma **recomendação qualificada**, e não
uma certeza: é a leitura sustentada pela definição principal de coleta, pela
ausência de qualquer capacidade de rede no aplicativo e pela coerência com a
política publicada — mas a orientação oficial sobre armazenamento em nuvem não
resolve este caso de forma inequívoca (**seção 8**). Enquanto não houver
esclarecimento do Google Play, é esta a resposta a preencher.

Consequência prática: com "Não" na primeira pergunta, a ficha pública exibirá
**"Nenhum dado coletado"** e **"Nenhum dado compartilhado"**.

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
que o aplicativo não transmite dados.

---

## 7. Justificativa técnica, item a item

| Resposta | Evidência |
|---|---|
| Nenhuma coleta | Manifesto sem permissões; sem `INTERNET`; DEX sem SDK de coleta; nenhum cliente HTTP |
| Nenhum compartilhamento | Sem `ACTION_SEND`, sem `createChooser`, sem API de compartilhamento no código |
| Files and docs não é coletado | O conteúdo é lido e gravado localmente via `ContentResolver`; não há upload para servidor do desenvolvedor |
| Processamento local | DataStore privado, SharedPreferences privado e memória; `allowBackup="false"` e regras de extração excluem tudo |
| Nome de arquivo | Guardado em `recent_files` **apenas no aparelho**; não é transmitido |
| Concessão persistente de URI | `takePersistableUriPermission` — é permissão de acesso, não coleta de dado |
| Link da política | `ACTION_VIEW` para o navegador externo; o app não abre conexão |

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

A política diz, na seção 6, que o aplicativo não envia dados a servidores do
desenvolvedor nem a ferramentas de análise, publicidade ou rastreamento, e que,
ao salvar em um provedor externo escolhido pelo usuário, o conteúdo gravado é
entregue ao provedor responsável por aquele arquivo. É exatamente o que esta
análise conclui. **Qualquer resposta diferente de "Não coleta / Não compartilha"
exigiria revisar a política antes.**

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
