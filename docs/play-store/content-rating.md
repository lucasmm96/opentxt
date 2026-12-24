# Classificação indicativa (IARC)

Onde: **Política e programas → Conteúdo do app → Classificação de conteúdo**.

O questionário é aplicado pela IARC (International Age Rating Coalition) e é
**dinâmico**: as perguntas variam conforme as respostas anteriores e conforme o
país. Não é possível reproduzir a lista exata sem abrir o formulário. O que
segue são as seções que se aplicam ao OpenTxt, com a resposta recomendada.

> A classificação final é atribuída pela IARC, não pelo desenvolvedor. Não é
> possível prometer um resultado específico — apenas responder com precisão.

---

## Contexto que orienta as respostas

O OpenTxt é um editor de texto. Ele **não traz conteúdo próprio de terceiros**:
não tem catálogo, feed, mídia nem texto de terceiros. O único texto que o
aplicativo embarca é escrito pelo próprio desenvolvedor: rótulos de interface,
as páginas do tutorial de primeiro uso, o histórico de versões e o texto da
política de privacidade. Nada disso é conteúdo de entretenimento ou de
terceiros, e nenhuma dessas páginas trata de violência, sexo, drogas, apostas ou
qualquer tema classificado. O que o aplicativo realmente exibe é o arquivo que o
próprio usuário escolheu abrir, no aparelho dele.

E ele **não é um canal de publicação**. Não existe envio, compartilhamento,
feed, perfil, comentário ou qualquer mecanismo pelo qual um usuário veja o
conteúdo criado por outro. O aplicativo pode *receber* um arquivo de outro
aplicativo por "Abrir com", mas nunca *envia* conteúdo a ninguém.

Essa distinção é o que separa um editor de texto de uma plataforma de conteúdo
gerado pelo usuário, e é o ponto mais sensível do questionário.

---

## Seções de conteúdo

| Seção | Resposta | Justificativa |
|---|---|---|
| Violência (realista ou fantasiosa) | **Não** | O aplicativo não contém violência. Não há conteúdo embarcado nem mídia. |
| Sangue / ferimentos | **Não** | Idem. |
| Violência sexual | **Não** | Idem. |
| Nudez | **Não** | Idem. |
| Conteúdo sexual | **Não** | Idem. |
| Linguagem imprópria | **Não** | O texto que o aplicativo embarca é do desenvolvedor — rótulos de interface, tutorial, histórico de versões e política de privacidade — e não contém linguagem imprópria. |
| Drogas, álcool e tabaco | **Não** | Idem. |
| Apostas com dinheiro real | **Não** | Não há apostas nem qualquer mecânica de azar. |
| Apostas simuladas | **Não** | Idem. |
| Humor impróprio / temas adultos / terror | **Não** | Idem. |

## Elementos interativos

| Pergunta | Resposta | Justificativa |
|---|---|---|
| O app permite que usuários interajam ou troquem conteúdo entre si? | **Não** | Não há contas, perfis, mensagens, comentários nem qualquer canal entre usuários. Verificado: nenhum `ACTION_SEND`, nenhum `createChooser`, nenhuma API de compartilhamento no código. |
| O app compartilha a localização física do usuário com outros usuários? | **Não** | Nenhuma permissão de localização e nenhum acesso à localização do dispositivo. O parceiro de anúncios estima uma localização aproximada pelo endereço IP (seção 6 da política), mas ela não é compartilhada com outros usuários. |
| O app permite comprar bens digitais? | **Não** | Nenhuma biblioteca de cobrança, nenhuma compra no app. |
| O app dá acesso irrestrito à internet? | **Não** | Não há `WebView` nem navegador embutido. A permissão `INTERNET` existe, mas é usada apenas pelo SDK de anúncios para pedir e exibir anúncios — não dá acesso livre à web. A política de privacidade é lida dentro do próprio aplicativo; o único link externo é o do rodapé dessa política, que entrega a URL ao navegador do sistema — um aplicativo à parte — e só por toque explícito. |
| O app contém ou gera conteúdo de IA? | **Não** | Nenhum modelo, nenhuma API de IA, nenhuma geração de conteúdo. |

## Conteúdo gerado pelo usuário

| Pergunta | Resposta | Justificativa |
|---|---|---|
| O app permite que usuários criem ou compartilhem conteúdo visível a outros usuários? | **Não** | Ver a análise abaixo. |

### Por que "Não" — e por que a pergunta precisa ser lida com atenção

A pergunta da IARC sobre conteúdo gerado pelo usuário é formulada em torno de
**conteúdo que outros usuários possam ver**. Não é uma pergunta sobre "o
aplicativo permite digitar texto".

O OpenTxt permite, sim, que o usuário **crie e edite** texto. Mas:

- o texto fica no arquivo do próprio usuário, no aparelho dele;
- o aplicativo não publica, não envia, não sincroniza e não expõe esse conteúdo
  a ninguém;
- não existe outro usuário no OpenTxt — não há contas nem identificação.

Ou seja: há criação de conteúdo, mas não há conteúdo gerado pelo usuário **no
sentido que a IARC usa**, porque não existe compartilhamento nem audiência. É a
mesma situação de um bloco de notas, de um editor de código ou de um aplicativo
de desenho que salva localmente.

**Ponto de atenção:** se, ao abrir o formulário, a pergunta aparecer em uma
redação que não mencione compartilhamento nem visibilidade por terceiros (por
exemplo, "o app permite que os usuários criem conteúdo?"), a resposta literal
seria "Sim". Nesse caso:

1. responder com a verdade literal e usar o campo de contexto, se houver; ou
2. se não houver campo de contexto, avaliar com o suporte da Play antes de
   enviar, registrando a resposta aqui.

Não responder "Não" automaticamente se a pergunta não tiver o qualificador de
compartilhamento.

---

## Dúvidas que dependem do responsável

1. **Distribuição geográfica** — o questionário e as faixas resultantes variam
   por país. Se a distribuição for restrita, algumas seções nem aparecem.
2. **Se o aplicativo passar a compartilhar conteúdo no futuro** — qualquer
   recurso de envio, exportação para outros apps ou sincronização mudaria a
   resposta de conteúdo gerado pelo usuário e exigiria refazer o questionário. A
   Play exige atualizar a classificação quando o app muda nesse aspecto.
