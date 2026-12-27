# Outras declarações do Play Console

Onde: **Política e programas → Conteúdo do app**. Todas as respostas abaixo foram
conferidas no código de `main` (`7d9c77d`) e revistas em 24/12/2026 contra o
código da 0.2.0.

---

## Anúncios

| Campo | Valor |
|---|---|
| O app contém anúncios? | **Sim** |
| Formatos de anúncio | Anúncio de tela inteira ao abrir o app (App Open) e banner persistente no rodapé |
| Rede de anúncios | Google AdMob (Google Mobile Ads SDK) |
| Usa ID de publicidade (Advertising ID)? | **Sim** |

**Justificativa:** a partir desta versão, `app/build.gradle.kts` depende de
`com.google.android.gms:play-services-ads`, e o app declara a permissão
`android.permission.INTERNET`. A biblioteca mescla automaticamente a permissão
`com.google.android.gms.permission.AD_ID` ao manifesto. A ficha pública passa a
exibir o selo "Contém anúncios", e o formulário "Público-alvo e conteúdo" exige
marcar que o app usa o ID de publicidade — ver `data-safety.md` para o detalhe
de quais dados o AdMob processa e `sources.md` para a medição refeita no AAB.

**Resolvido em 24/12/2026:** o AAB de release foi regerado e remedido — é o
artefato da 0.3.0 (`versionCode` 3) com o SDK de anúncios no DEX, registrado em
`sources.md`. Se o código mudar de novo, regerar e refazer a medição.

---

## ID de publicidade (Android 13+)

Onde: a mesma tela de declaração, no bloco sobre o ID de publicidade. Ela é
**obrigatória** para qualquer artefato com `targetSdk` ≥ 33 — o app está em 36.

| Campo | Valor |
|---|---|
| Seu app usa um ID de publicidade? | **Sim** |
| Por que o app precisa de um ID de publicidade? | Apenas **Publicidade ou marketing** |
| Desativar os erros de lançamento | **Desmarcado** |

**Justificativa:** o `play-services-ads` lê o ID de publicidade para selecionar e
medir anúncios, e a biblioteca mescla `com.google.android.gms.permission.AD_ID`
ao manifesto. Verificado no manifesto mesclado do AAB da 0.3.0
(`versionCode` 3, `targetSdk` 36). Responder "Não" seria declaração incorreta.

Das finalidades oferecidas, só **Publicidade ou marketing** se aplica: o app não
tem análise de uso, telemetria ou relatório de falhas próprios, não envia
mensagens, não autentica ninguém e não personaliza conteúdo. A medição de
desempenho de anúncio já está dentro da opção de publicidade, e a opção
**Personalização** é sobre personalizar o app, não sobre anúncio personalizado.

A caixa **"Desativar os erros de lançamento"** fica desmarcada. Ela serve a quem
declara que não precisa do ID e quer silenciar o erro mesmo assim — o texto dela
fala em "não incluir a permissão". Como a permissão está no manifesto, não há
erro a desativar, e marcá-la contradiria a resposta "Sim".

---

## Acesso ao app

| Campo | Valor |
|---|---|
| Alguma parte do app é restrita? | **Não — toda a funcionalidade está disponível sem restrições** |

**Justificativa:** não há login, cadastro, assinatura, área paga ou restrição por
região. Confirmado no código atual: nenhum fluxo de autenticação em `app/src/`,
nenhuma tela de conta. O aplicativo abre na tela inicial, com atalhos para novo
documento, abrir arquivo, recentes e configurações; ele só abre direto no editor
quando um arquivo chega de outro aplicativo ou quando a sessão anterior foi
restaurada com conteúdo (`OpentxtApp.kt:47-51`).

Se o formulário pedir instruções de acesso, basta registrar que não são
necessárias credenciais.

---

## Declarações sobre funcionalidades e conteúdo

| Declaração | Resposta | Justificativa |
|---|---|---|
| Aplicativo governamental | **Não** | Não é operado nem encomendado por governo. |
| Recursos financeiros | **Não** | Não há produtos financeiros, empréstimos, criptomoedas, pagamentos ou investimentos. Nenhuma biblioteca de cobrança. |
| Aplicativo de saúde | **Não** | Não há funcionalidade de saúde, medicina ou bem-estar. |
| Aplicativo de notícias | **Não** | Não publica nem agrega conteúdo jornalístico. |
| Rastreamento de contato COVID-19 | **Não** | Não se aplica. |
| Segurança dos dados | Ver `data-safety.md` | — |
| Classificação de conteúdo | Ver `content-rating.md` | — |
| Público-alvo e conteúdo | Ver `target-audience.md` | — |
| Exclusão de dados do usuário | **Não se aplica** | A Play exige um recurso de exclusão de conta/dados **quando o app permite criar conta**. O OpenTxt não tem contas e não mantém dados sob guarda do desenvolvedor. O usuário apaga tudo desinstalando o app ou limpando os dados nas configurações do Android. |

---

## Contato e suporte

| Campo | Valor | Situação |
|---|---|---|
| E-mail de contato do desenvolvedor | `contato.lmmapps@outlook.com.br` | **Confirmar** que é o mesmo endereço a usar na ficha. É obrigatório e fica público. |
| Site | — | Opcional. A URL da política (`https://lucasmm96.github.io/opentxt/privacy/`) é preenchida em campo próprio e não substitui o site. |
| Telefone | — | Opcional e **não preencher** sem necessidade: se o desenvolvedor se declarar *trader* para a UE/Reino Unido, o telefone e o endereço passam a ser exibidos publicamente a partir de 01/03/2027. |
| Nome do desenvolvedor exibido | — | **Confirmar.** A Play exibe o nome da conta de desenvolvedor, que pode diferir de "Lucas Menezes" (nome que consta na política). |

---

## Política de privacidade

| Campo | Valor |
|---|---|
| URL | `https://lucasmm96.github.io/opentxt/privacy/` |

Publicada, acessível publicamente (HTTP 200), sem autenticação e com data de
vigência registrada. O aplicativo também oferece a política internamente, como
exigido pela Play: o item "Política de privacidade" está no menu do editor e na
tela de configurações, e abre a política **dentro do aplicativo**
(`ui/privacy/PrivacyScreen.kt`), sem depender do navegador. O link no rodapé da
política, esse sim, entrega a URL ao navegador do sistema.

---

## Categoria e classificação da loja

| Campo | Valor |
|---|---|
| Categoria | **Produtividade** (alternativa: Ferramentas) |
| Tipo de aplicativo | Aplicativo (não é jogo) |
| Tags | Lista fechada da Play Console; a descrição sustenta termos como editor de texto, txt, bloco de notas, offline |

---

## Declarações que dependem do responsável

1. **E-mail de contato** — confirmar o endereço que ficará público.
2. **Nome do desenvolvedor exibido** — confirmar como a conta aparece na loja.
3. **Países e regiões de distribuição** — decisão tomada: a distribuição
   **exclui o EEE, o Reino Unido e a Suíça**, para não precisar implementar
   agora o formulário de consentimento (Google UMP) exigido pelo GDPR antes de
   carregar anúncios nessas regiões. Isso também afasta, por ora, a declaração
   de *trader status* para UE e Reino Unido, que só se aplica a quem distribui
   ali. Revisar esta decisão caso a distribuição mude no futuro.
4. **Tipo e data de criação da conta** — determina se o teste fechado
   obrigatório se aplica. Ver `checklist.md`.
