[[Português|Site]] · [[English|en-Site]] · [[Español|es-Site]]

# Site do projeto (GitHub Pages)

## O que é

`https://lucasmm96.github.io/opentxt/` é a home pública do projeto. Ela
apresenta o app, indexa a wiki e publica a política de privacidade — que é
exigência da Google Play e, por isso, a página mais crítica do site.

Não é um site gerado: são arquivos HTML, CSS e imagens escritos à mão, servidos
como estão.

## Estrutura

```
docs/
├── .nojekyll                 # desliga o Jekyll
├── index.html                # PT  → https://lucasmm96.github.io/opentxt/
├── en/index.html             # EN  → /en/
├── es/index.html             # ES  → /es/
├── assets/
│   ├── site.css              # folha de estilo compartilhada
│   ├── icon.png              # ícone do app (favicon e hero)
│   └── screenshots/          # capturas da home + README de instruções
└── privacy/
    ├── index.html            # PT  → /privacy/
    ├── en/index.html         # EN  → /privacy/en/
    └── es/index.html         # ES  → /privacy/es/
```

Cada idioma é um arquivo próprio, não um seletor em JavaScript: assim o texto
certo chega ao leitor e ao buscador sem executar nada, e a página continua
funcionando sem rede — que é o argumento que ela mesma faz sobre o app.

## Como publica

O GitHub Pages está configurado em **Deploy from a branch**: branch `main`,
pasta `/docs`. Não há workflow de build — publicar é fazer merge em `main`. O
site fica no ar um ou dois minutos depois do push.

`.nojekyll` existe para desligar o processamento do Jekyll no build legado.
Sem ele, arquivos e pastas começando com `_` são tratados como especiais e
desaparecem da publicação.

> A pasta `docs/` serve a dois consumidores: o Pages publica os HTML, e a wiki
> (via [wiki-sync.yml](Release)) publica os `.md` de `docs/wiki/`. Por isso
> `docs/wiki/` não tem HTML, e a raiz de `docs/` não tem Markdown de
> documentação.

## Os três idiomas

- O seletor no topo de cada página liga para os mesmos lugares nos outros dois
  idiomas: `/` ↔ `/en/` ↔ `/es/`, e `/privacy/` ↔ `/privacy/en/` ↔
  `/privacy/es/`.
- Cada página declara `<link rel="alternate" hreflang="...">` para os três,
  mais `x-default` apontando para o português. É o que diz ao buscador que as
  três são a mesma página em idiomas diferentes, e não conteúdo duplicado.
- O botão da Play Store carrega o idioma da página no parâmetro `hl`
  (`&hl=pt_BR`, `&hl=en`, `&hl=es`).
- O CSS é um só, compartilhado pelas seis páginas. A paleta é a do app
  (`ui/theme/Color.kt`), e o tema claro/escuro segue
  `prefers-color-scheme` — o mesmo comportamento do tema "seguir o sistema".
- Nenhuma fonte externa, nenhum CDN, nenhum script: a página não faz nenhuma
  requisição para fora do próprio domínio.

## A política de privacidade

A URL `/privacy/` é a que está registrada na Google Play Console e a que o app
abre. **Ela não pode mudar.** Por isso o português ocupa a raiz de
`privacy/`, e os outros idiomas ficam em subpastas ao lado.

O texto existe em dois lugares, mantidos à mão:

| Onde | Para quê |
|---|---|
| `docs/privacy/*/index.html` | A versão publicada — a oficial |
| `res/values*/privacy.xml` | A cópia lida dentro do app, nos três idiomas |

Os dois precisam dizer a mesma coisa. O script `scripts/check-privacy-sync.py`
compara trecho a trecho e falha quando divergem; ele roda no
[workflow de paridade](#verificação-automática). Alterar a política significa
mexer nos seis arquivos: três HTML e três XML.

## Capturas

As quatro imagens em `docs/assets/screenshots/` são placeholders — um esqueleto
desenhado em código, na paleta do app. O que capturar, em que formato e por que
o recorte é aquele está em `docs/assets/screenshots/README.md`. Ao substituí-las,
mantenha os nomes dos arquivos: a home não precisa de edição.

As capturas da ficha da loja (`store/screenshots/`) são outras, com requisitos
próprios — ver [Release](Release).

## Verificação automática

`scripts/` tem três verificadores, todos Python 3 sem dependência externa, e
todos rodando no workflow `.github/workflows/docs-parity.yml` a cada push que
mexa em `docs/` ou em `res/values*/`:

| Script | O que garante |
|---|---|
| `check-docs-parity.py` | Que as 28 páginas da wiki existem nos três idiomas |
| `check-privacy-sync.py` | Que a política do app e a publicada dizem o mesmo |
| `check-site-links.py` | Que todo link e imagem relativa do site existe no disco |

Rodar localmente antes de publicar:

```bash
python3 scripts/check-docs-parity.py
python3 scripts/check-privacy-sync.py
python3 scripts/check-site-links.py
```

Para ver o site como ele fica publicado:

```bash
python3 -m http.server 8080 -d docs
```

## Ao adicionar uma página

1. Escreva o HTML do idioma em que você está pensando — o português, de
   preferência.
2. Copie a estrutura para os outros dois, traduzindo o texto e nada mais:
   mesmas seções, mesmas classes, mesmos caminhos relativos ajustados pela
   profundidade da pasta.
3. Atualize o seletor de idioma e os `hreflang` das três.
4. Rode os três scripts.

## Ver também

- [Processo de release e publicação](Release) — o que mais precisa estar pronto
  antes de publicar uma versão.
- [Internacionalização e idiomas](Internacionalizacao) — como o app escolhe o
  idioma, que é uma decisão separada da do site.
