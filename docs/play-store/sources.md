# Fontes consultadas

**Data da consulta: 03/12/2026.**

Os requisitos da Google Play mudam com o tempo. Antes de publicar, revalide as
páginas marcadas como obrigatórias — em especial as que têm prazo.

---

## Definições usadas em `data-safety.md`

**Segurança dos dados — seção do formulário**
<https://support.google.com/googleplay/android-developer/answer/10787469>
Consultada em 03/12/2026.

Trechos citados literalmente:

- Coleta: *"'Collect' means transmitting data from your app off a user's device."*
- Compartilhamento: *"'Sharing' refers to transferring user data collected from
  your app to a third party."*
- Processamento local: *"User data accessed by your app that is only processed
  locally on the user's device and not sent off device does not need to be
  disclosed."*
- Arquivos e documentos: *"'Files and docs' — A user's files or documents, or
  information about their files or documents such as file names."*
- Exceção de compartilhamento por ação do usuário: *"Transferring user data to a
  third party based on a specific user-initiated action, where the user
  reasonably expects the data to be shared, or based on a prominent in-app
  disclosure and consent."*
- Gravação em conta de nuvem do próprio usuário: *"If the user chooses to upload
  their data directly to their own external drive or cloud storage account (such
  as Google Drive, Dropbox, or similar services) and this upload is governed by
  the external drive or cloud storage provider's terms of service and privacy
  policy, and your app never collects or accesses the data in question, then your
  app does not need to declare the collection of this data."*

**Ponto que exige cuidado:** a exceção de ação iniciada pelo usuário vale para
**compartilhamento**, não para coleta. Isso está registrado na seção 8 de
`data-safety.md`.

---

## Anúncios (adicionado em 24/12/2026, para a 0.3.0)

**Declarar anúncios no app**
<https://support.google.com/googleplay/android-developer/answer/9857753>
Consultada em 24/12/2026.

**Como o AdMob/Google Mobile Ads SDK trata a Segurança dos dados**
<https://support.google.com/admob/answer/9681435>
Consultada em 24/12/2026. É a referência usada para declarar o ID de
publicidade (Advertising ID) como coletado e compartilhado com o Google, com
finalidade de publicidade, em `data-safety.md`.

**Política de ID de publicidade da Play**
<https://support.google.com/googleplay/android-developer/answer/13316080>
Consultada em 24/12/2026. Rege a permissão `AD_ID` mesclada automaticamente
pelo `play-services-ads` e a declaração correspondente no Play Console.

**Decisão registrada:** a distribuição deste app passa a **excluir o EEE, o
Reino Unido e a Suíça**, para não implementar agora o consentimento GDPR
(Google UMP) exigido antes de carregar anúncios nessas regiões. Revisar esta
nota se a distribuição for ampliada no futuro.

## Público-alvo

**Público-alvo e conteúdo**
<https://support.google.com/googleplay/android-developer/answer/9859655>
Consultada em 03/12/2026.

**Gerenciar configurações de público-alvo e conteúdo** (lista das faixas
etárias)
<https://support.google.com/googleplay/android-developer/answer/9867159>
Consultada em 03/12/2026.

---

## Classificação indicativa

**Classificações de conteúdo**
<https://support.google.com/googleplay/android-developer/answer/9898842>
Consultada em 03/12/2026.

O questionário é operado pela IARC e é dinâmico: a lista de perguntas varia
conforme as respostas anteriores e o país de distribuição. As perguntas de
`content-rating.md` foram derivadas das categorias do questionário e precisam ser
confirmadas no formulário real no momento do preenchimento.

---

## Privacidade

**Fornecer uma política de privacidade**
<https://support.google.com/googleplay/android-developer/answer/10144311>
Consultada em 03/12/2026.

Ponto **obrigatório**: a política é exigida para todos os aplicativos, inclusive
os que não acessam dados pessoais, e precisa estar tanto na ficha quanto dentro
do aplicativo.

---

## Teste fechado e conta

**Requisitos de teste para novas contas pessoais de desenvolvedor**
<https://support.google.com/googleplay/android-developer/answer/14151465>
Consultada em 03/12/2026.

**Regra:** contas **pessoais criadas após 13/11/2023** precisam de teste fechado
com **12 testadores opt-in por 14 dias contínuos** antes de solicitar acesso à
produção. Contas de organização e contas pessoais mais antigas estão fora dessa
exigência. **Não é possível determinar pelo repositório** se ela se aplica — ver
item 1 da seção 3 de `checklist.md`.

---

## Requisitos técnicos

| Assunto | Fonte | Consultada |
|---|---|---|
| Nível de API exigido | <https://support.google.com/googleplay/android-developer/answer/11926878> | 03/12/2026 |
| Mudanças de comportamento do Android 16 | <https://developer.android.com/about/versions/16/behavior-changes-16> | 03/12/2026 |
| Páginas de memória de 16 KB | <https://developer.android.com/guide/practices/page-sizes> | 03/12/2026 |
| Assinatura e Play App Signing | <https://developer.android.com/studio/publish/app-signing> | 03/12/2026 |

**Situação do OpenTxt em relação a esses requisitos** (verificada no AAB de
release, não presumida):

- `targetSdk` 36 — atende à exigência vigente para novos apps e atualizações.
- 16 KB — os 8 arquivos `.so` empacotados têm alinhamento de segmento `0x4000`.
- Formato AAB, assinado com a upload key; Play App Signing é aceito no Console.
- DEX descomprimido de 5,91 MB, abaixo do limite que aciona o requisito de
  otimização de fevereiro de 2027.

### Como esses números foram medidos

As medidas saem do AAB em disco,
`app/build/outputs/bundle/release/app-release.aab`, regerado em 24/12/2026 para a
0.3.0 e lido no mesmo dia:

| Medida | Valor | Como foi obtida |
|---|---|---|
| Arquivos `.so` | 8 | `base/lib/<abi>/` dentro do AAB — `libdatastore_shared_counter.so` e `libandroidx.graphics.path.so`, em quatro ABIs |
| DEX descomprimido | 6.201.904 bytes (5,91 MiB) | tamanho de `base/dex/classes.dex` dentro do AAB |
| Bibliotecas empacotadas | 162 | `BUNDLE-METADATA/com.android.tools.build.libraries/dependencies.pb` |

**Este é um artefato limpo da 0.3.0.** O manifesto diz `versionCode` 3 /
`versionName` 0.3.0, e o DEX já contém o Google Mobile Ads SDK — o oposto do que a
medição anterior registrava. O SDK de anúncios responde pela maior parte do
crescimento: o DEX passou de 2,47 MiB para 5,91 MiB, e as bibliotecas empacotadas
de 126 para 162.

Permissões no manifesto de release, conferidas com `aapt2 dump badging`:
`INTERNET` e `ACCESS_NETWORK_STATE`, declaradas pelo próprio app, mais `AD_ID`,
`ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`,
`ACCESS_ADSERVICES_TOPICS`, `WAKE_LOCK` e `FOREGROUND_SERVICE`, mescladas pelo
SDK de anúncios.

**Antes do upload:** se o código mudar, regerar o AAB e refazer estas medições,
para que a ficha e esta tabela falem do arquivo que vai de fato para a Play.

---

## Obrigatório × recomendação

Para evitar que uma recomendação seja tratada como exigência:

| Item | Natureza |
|---|---|
| Política de privacidade na ficha **e** no app | **Obrigatório** |
| Segurança dos dados preenchida | **Obrigatório** |
| Classificação de conteúdo (IARC) | **Obrigatório** |
| Público-alvo declarado | **Obrigatório** |
| Declaração de anúncios | **Obrigatório** |
| `targetSdk` 36 | **Obrigatório** |
| Suporte a páginas de 16 KB | **Obrigatório** |
| Ícone 512 × 512 e ao menos 2 capturas de tela | **Obrigatório** |
| Teste fechado de 12/14 | **Condicional** — só para contas pessoais criadas após 13/11/2023 |
| Declaração de *trader status* | **Condicional** — só com distribuição na UE ou Reino Unido |
| Feature graphic | **Recomendado** (exigido para elegibilidade a destaque) |
| Mínimo de 4 capturas | **Recomendado** (favorece a exibição na loja) |
| Ficha em pt-BR, en e es | **Recomendado** |
| Faixa etária apenas 18+ | **Recomendado** — é a leitura que melhor reflete o posicionamento |
