# Outras declarações do Play Console

Onde: **Política e programas → Conteúdo do app**. Todas as respostas abaixo foram
conferidas no código de `main` (`7d9c77d`) e revistas em 24/12/2026 contra o
código da 0.2.0.

---

## Anúncios

| Campo | Valor |
|---|---|
| O app contém anúncios? | **Não** |

**Justificativa:** nenhum SDK de publicidade entre as 126 bibliotecas listadas na
metadata de dependências do AAB; zero ocorrências de `admob`, `ads` ou similares
no DEX de release. A ficha não exibirá o selo "Contém anúncios".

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
3. **Países e regiões de distribuição** — define obrigações adicionais,
   incluindo a declaração de *trader status* para UE e Reino Unido.
4. **Tipo e data de criação da conta** — determina se o teste fechado
   obrigatório se aplica. Ver `checklist.md`.
