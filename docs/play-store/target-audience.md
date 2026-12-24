# Público-alvo e conteúdo

Onde: **Política e programas → Conteúdo do app → Público-alvo e conteúdo**.

O posicionamento do OpenTxt está definido na seção 2 da política publicada: é um
editor de texto de uso geral, destinado ao público em geral, **não desenvolvido
especificamente para crianças** e não é um serviço direcionado ao público
infantil.

---

## Faixas etárias oferecidas pela Play Console

| Faixa | Efeito |
|---|---|
| 5 anos ou menos | Aciona os requisitos da Política para Famílias |
| 6 a 8 | Idem |
| 9 a 12 | Idem |
| 13 a 15 | Idem, quando o app é destinado a crianças |
| 16 a 17 | Pode ser tratado como criança em algumas localidades |
| **18 anos ou mais** | Não aciona a Política para Famílias; permite ativar "Restringir acesso de menores" |

É possível marcar mais de uma faixa, mas a Play orienta declarar **apenas as
faixas para as quais o aplicativo foi realmente projetado** — não serve para
ampliar alcance.

---

## Recomendação

**Marcar apenas "18 anos ou mais".**

### Justificativa

- O aplicativo não foi projetado para crianças: não tem conteúdo infantil, não
  tem controles parentais, não tem linguagem adaptada e não tem qualquer
  elemento de apelo a esse público.
- É um editor de texto de uso geral. O público natural é adulto ou adolescente
  com necessidade de editar arquivos — não há decisão de projeto voltada a
  crianças em nenhum ponto do código ou da interface.
- Marcar qualquer faixa que inclua menores de 13 obrigaria a cumprir a **Política
  para Famílias** inteira, com requisitos adicionais de conteúdo, anúncios e
  tratamento de dados — inclusive a exigência de usar apenas SDKs de anúncios
  autodeclarados pelo programa Families. Isso passou a ter efeito prático: a
  partir desta versão o aplicativo exibe anúncios (Google AdMob), então marcar
  uma faixa infantil obrigaria a trocar de SDK de anúncios ou a configurá-lo sob
  as regras do programa Families, o que não foi feito.
- A política de privacidade publicada já declara esse posicionamento; marcar
  faixas infantis criaria contradição entre a ficha e a política.

### Alternativa, se houver razão de produto

Marcar **13 a 15, 16 a 17 e 18 ou mais**, deixando de fora as faixas abaixo de
13. Isso evita a Política para Famílias e é defensável para um editor de texto,
mas exige confirmação de que o aplicativo é apropriado para adolescentes — o que
não é uma decisão técnica, e sim do responsável. **Não recomendado sem essa
confirmação.**

---

## Perguntas seguintes da mesma seção

| Pergunta | Resposta recomendada | Justificativa |
|---|---|---|
| O app pode atrair crianças inadvertidamente? | **Não** | Não há personagens, cores infantis, jogos, mascotes ou qualquer elemento de apelo infantil. A interface são telas utilitárias — tela inicial, editor com barra de ferramentas e menu, configurações e um tutorial de primeiro uso — sem animações de recompensa, linguagem infantil ou qualquer elemento de apelo a esse público. |
| Presença na loja / programa Teacher Approved | **Não se candidatar** | O programa é para aplicativos destinados a crianças e salas de aula. |
| O app é um aplicativo de notícias? | **Não** | Não publica nem agrega notícias. |

---

## Consequências que precisam ser conhecidas

- **Marcar faixas infantis é irreversível na prática para a ficha daquele
  momento:** o aplicativo passa a ser exibido em contextos familiares e a
  responder à Política para Famílias. Desmarcar depois exige refazer a seção.
- **A classificação indicativa (IARC) e o público-alvo são declarações
  distintas**, em telas diferentes, e precisam ser coerentes entre si. Ver
  `content-rating.md`.
- **A declaração de público-alvo é pré-requisito** para concluir a seção de
  conteúdo do app: a Play só libera "Público-alvo e conteúdo" depois que as
  declarações de anúncios, acesso ao app e política de privacidade estiverem
  preenchidas.
