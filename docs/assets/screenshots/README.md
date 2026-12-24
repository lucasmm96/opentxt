# Capturas do site

Estas quatro imagens aparecem na home do GitHub Pages. **As atuais são
placeholders** — um esqueleto desenhado em código, na paleta do app, só para a
página não ficar com buracos. Substitua cada arquivo mantendo o nome, e a página
passa a mostrar a captura real sem nenhuma edição de HTML.

| Arquivo | O que capturar | Tema |
|---|---|---|
| `start-light.png` | Tela inicial, com pelo menos dois arquivos na lista de recentes — nomes plausíveis, não `teste.txt` | claro |
| `editor-light.png` | Editor com um documento real aberto, de preferência com algumas linhas e os contadores preenchidos | claro |
| `settings-light.png` | Tela de configurações, mostrando o seletor de idioma | claro |
| `editor-dark.png` | O mesmo editor, agora no tema escuro | escuro |

## Formato

Use **PNG** ou JPEG em **1080 × 2082**. A home reduz para ~540 px de largura, e
o arquivo entra no repositório — prefira PNG otimizado ou JPEG de qualidade alta
em vez de um PNG de 4 MB.

O tamanho 1080 × 2082 não é arbitrário: é o mesmo recorte das capturas da ficha
da loja, e o motivo está em `store/README.md`. Resumindo: a captura crua de um
aparelho 1080 × 2340 tem proporção 2.17:1, e a Play recusa qualquer imagem cujo
lado maior passe de 2× o menor. O recorte tira a barra de status (linhas 0..114)
e a barra de navegação do sistema (2197..2339), sobrando 1.93:1.

Para o site o limite da Play não se aplica, mas manter o mesmo recorte faz a
mesma captura servir aos dois lugares — e evita que a home e a ficha da loja
mostrem o app em proporções diferentes.

## Por que as capturas de `store/screenshots/` não servem

As quatro imagens em `store/screenshots/` são da 0.1.0: mostram a barra do
editor anterior, com menu lateral, desfazer, refazer, salvar e busca como ícones
separados — a 0.2.0 trocou tudo isso por um menu único. Também mostram um
documento de teste chamado `teste`. Quando as capturas novas existirem, elas
devem substituir as duas pastas.
