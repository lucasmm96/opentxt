# Checklist de publicação

Estado conferido em 03/12/2026, sobre o commit `da9d3f4`; revisto em 24/12/2026
contra o código da 0.2.0.

---

## 1. Materiais já existentes

| Material | Caminho | Estado |
|---|---|---|
| Ícone da loja 512 × 512 | `store/icon-512.png` | PNG RGBA (32 bits com alfa) — atende ao requisito |
| Feature graphic 1024 × 500 | `store/feature-graphic-1024x500.png` | PNG RGB (24 bits, sem alfa) — atende ao requisito |
| Capturas de tela (4) | `store/screenshots/phone-light-01.jpg`, `phone-light-02.jpg`, `phone-dark-01.jpg`, `phone-dark-02.jpg` | JPEG 1080 × 2082 — dentro do intervalo aceito (320–3840 px, lado maior ≤ 2,3× o menor), mas com **conteúdo desatualizado** (ver a nota abaixo) |
| README dos assets | `store/README.md` | Explica o corte das capturas e o porquê das dimensões |
| Política de privacidade | `docs/privacy/index.html` | Publicada em `https://lucasmm96.github.io/opentxt/privacy/`, HTTP 200, data de vigência registrada |
| AAB de release | `app/build/outputs/bundle/release/app-release.aab` | Gerado em 23/12/2026 e **desatualizado**: o manifesto ainda diz `versionCode` 1 / `versionName` 0.1.0, mas o código já declara `versionCode` 2 / `versionName` 0.2.0. Precisa ser regerado antes do upload |

> **As capturas são pendência.** Elas existem e estão versionadas, mas foram
> tiradas na 0.1.0: mostram a barra do editor anterior, com desfazer, refazer,
> salvar e busca como ícones separados — que a 0.2.0 trocou por um menu único — e
> um documento de teste chamado `teste`. Também não mostram a tela inicial, as
> configurações nem o tutorial, que são a cara da 0.2.0. Precisam ser refeitas
> antes de publicar a ficha; o que capturar está em
> `docs/assets/screenshots/README.md`, e as duas pastas (`store/screenshots/` e
> `docs/assets/screenshots/`) usam o mesmo recorte, então uma captura serve às
> duas.

---

## 2. Conteúdos preparados nesta tarefa

| Documento | Conteúdo |
|---|---|
| `README.md` | Índice e convenções |
| `store-listing.md` | Nome, descrições curtas e completas em pt-BR, en e es, com contagem de caracteres; categoria; tags; novidades da versão |
| `data-safety.md` | Fluxos de dados, análise de coleta/compartilhamento e respostas do formulário |
| `content-rating.md` | Guia do questionário IARC |
| `target-audience.md` | Faixas etárias e justificativa |
| `other-declarations.md` | Anúncios, acesso, contato e demais declarações |
| `sources.md` | Fontes oficiais com data de consulta |

---

## 3. Informações que precisam de confirmação do responsável

| # | Item | Por que importa |
|---|---|---|
| 1 | **Tipo e data de criação da conta de desenvolvedor** (pessoal ou organização; criada antes ou depois de 13/11/2023) | Contas **pessoais criadas após 13/11/2023** precisam de teste fechado com 12 testadores por 14 dias antes de pedir acesso à produção. Organizações e contas pessoais mais antigas não. Não é verificável pelo repositório. |
| 2 | **E-mail de contato da ficha** | É obrigatório e fica público. A política usa `contato.lmmapps@outlook.com.br`; confirmar se é o mesmo. |
| 3 | **Nome do desenvolvedor exibido na Play** | A Play mostra o nome da conta, que pode diferir de "Lucas Menezes". |
| 4 | **Países e regiões de distribuição** | Define obrigações adicionais. Se incluir UE ou Reino Unido, entra a declaração de *trader status* (prazo 01/02/2027; se declarado trader, telefone e endereço ficam públicos a partir de 01/03/2027). |
| 5 | **`versionName` `0.2.0` (`versionCode` 2)** | Já definido no `app/build.gradle.kts`. É decisão de produto: `1.0.0` costuma ser mais adequado a um primeiro lançamento público, mas renumerar agora significa um `versionCode` novo e um AAB novo. |
| 6 | **Site oficial** | Opcional. A Play aceita só o e-mail. |
| 7 | **Decisão sobre a ambiguidade de Data safety** | Ver seção 8 de `data-safety.md`. Recomendação: responder "Não" e, se quiser segurança, abrir caso no suporte de políticas antes de preencher. |
| 8 | **Faixa etária além de "18 ou mais"** | A recomendação é marcar apenas 18+. Ampliar exige decisão de produto. |
| 9 | **IDs reais do AdMob** (App ID, bloco App Open, bloco Banner) | `app/build.gradle.kts` tem placeholders (`REPLACE_WITH_REAL_...`) no `buildType release`; precisam ser substituídos pelos IDs criados na conta AdMob do responsável antes de gerar o AAB de produção — ver `other-declarations.md`. |

---

## 4. Etapas realizadas diretamente no Play Console

Nenhuma foi executada. Ordem sugerida, respeitando as dependências da própria
Play (a seção "Público-alvo e conteúdo" só libera depois de anúncios, acesso e
política):

1. **Criar o aplicativo** na conta, com o nome OpenTxt e o idioma padrão.
2. **Aceitar o Play App Signing** e enviar o AAB para a faixa de teste fechado.
3. **Preencher "Conteúdo do app"**, nesta ordem:
   1. Política de privacidade → URL publicada;
   2. Anúncios → **contém anúncios** (Google AdMob; ver `other-declarations.md`);
   3. Acesso ao app → sem restrições;
   4. Público-alvo e conteúdo → 18 anos ou mais;
   5. Classificação de conteúdo → questionário IARC (`content-rating.md`);
   6. Segurança dos dados → `data-safety.md`, incluindo o ID de publicidade;
   7. Demais declarações → `other-declarations.md`.
4. **Preencher a ficha** em *Presença na loja*: nome, descrições
   (`store-listing.md`), ícone, feature graphic e as quatro capturas.
5. **Definir categoria, tags, e-mail de contato e países de distribuição** —
   **excluir o EEE, o Reino Unido e a Suíça** (decisão registrada em
   `sources.md`, seção Anúncios).
6. **Verificação de identidade do desenvolvedor** — se ainda não concluída,
   bloqueia a submissão para revisão.
7. **Criar o app e os blocos de anúncio no AdMob** (App Open e Banner) e
   substituir os IDs de teste (`app/build.gradle.kts`, bloco `release`) pelos
   IDs reais antes de gerar o AAB de produção.

---

## 5. Etapas do teste fechado

1. **Publicar o AAB na faixa de teste fechado** (não interno, não aberto — só o
   fechado conta para o requisito).
2. **Convidar os testadores.** Se o requisito de 12/14 se aplicar: convidar
   **mais de 12** (13 ou 14), porque 12 é o mínimo absoluto e sem margem — se um
   sair no meio, a contagem reinicia para o substituto.
3. **Manter 12 ou mais opt-in por 14 dias consecutivos**, contados por testador.
   Quem sair e voltar reinicia o próprio relógio.
4. **Colher retorno real** dos testadores: a Play avalia engajamento e qualidade
   do feedback na análise do pedido de produção, não apenas a contagem.
5. **Aguardar o prazo** sem interrupções. Sair da faixa, trocar o AAB por um
   build com `versionCode` novo, ou remover testadores pode afetar a contagem.

---

## 6. Etapas posteriores ao teste fechado

1. **Solicitar acesso à produção** no Painel (Dashboard → "Solicitar produção"),
   preenchendo o formulário com o que foi aprendido no teste. A análise costuma
   levar até 7 dias.
2. **Se aprovado**, promover a versão testada para produção ou enviar um novo
   AAB com `versionCode` maior.
3. **Declarar o *trader status***, se houver distribuição na UE ou Reino Unido —
   prazo 01/02/2027.
4. **Acompanhar o Android vitals** nas primeiras semanas (falhas, ANR, uso de
   memória). O requisito de memória e otimização de DEX entra em vigor em
   fevereiro de 2027; o aplicativo já está confortavelmente dentro dos limites
   atuais.

---

## 7. Pendências técnicas conhecidas (não bloqueiam a publicação)

- Cenários de falha de gravação do `EditorViewModel` não têm teste automatizado
  (exigiria Robolectric e `kotlinx-coroutines-test`; avaliado e descartado pelo
  custo).
- Nenhum teste manual em dispositivo foi executado nas etapas anteriores. Antes
  de publicar, vale rodar o fluxo abrir → editar → salvar → reabrir, incluindo um
  arquivo UTF-16 e um arquivo Latin-1.
- `versionName` `0.2.0` (item 5 da seção 3) — superado: o código já está em
  `0.3.0` (`versionCode` 3), por causa da introdução de anúncios.
- O AAB em disco foi gerado antes da mudança de versão e antes dos anúncios: o
  manifesto dele diz `versionCode` 1 / `versionName` 0.1.0. É preciso regerar o
  AAB com os IDs reais do AdMob (item 9 da seção 3) e refazer as medições de
  `sources.md` — agora incluindo a confirmação de que o Google Mobile Ads SDK
  aparece no DEX e a permissão `AD_ID` no manifesto, o oposto do que a medição
  anterior registrava.
- As capturas da ficha são da 0.1.0 e precisam ser refeitas (seção 1).
