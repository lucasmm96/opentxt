[[Português|Release]] · [[English|en-Release]] · [[Español|es-Release]]

# Processo de Release e Publicação

## Checklist de lançamento (referência: docs/play-store/checklist.md)

O projeto passou por uma análise de checklist em 03/12/2026 (commit `da9d3f4`),
registrada em `docs/play-store/checklist.md`. O documento é a referência: o
resumo abaixo não o substitui, e as etapas dentro do Play Console estão nas
seções 4 a 6 dele.

Os itens já confirmados:

| Material | Estado |
|---|---|
| Ícone da loja 512×512 | `store/icon-512.png` — PNG RGBA (32 bits com alfa) |
| Feature graphic 1024×500 | `store/feature-graphic-1024x500.png` — PNG RGB (24 bits, sem alfa) |
| Capturas de tela (4) | `store/screenshots/` — JPEG 1080×2082 |
| Política de privacidade | `docs/privacy/index.html` — publicada em https://lucasmm96.github.io/opentxt/privacy/ (HTTP 200), também em `/privacy/en/` e `/privacy/es/` |
| AAB de release | `app/build/outputs/bundle/release/app-release.aab` — assinado com a upload key |

## Estado da publicação

| Versão | Onde está |
|---|---|
| 0.1.0 | **Publicada na Google Play** — é a versão que a loja entrega hoje |
| 0.2.0 | No repositório (`versionCode` 2); ficha preparada em `docs/play-store/`, ainda **não** enviada à loja |

> A loja mostra a versão que passou pelo Play Console, não a que está em `main`.
> Antes de anunciar uma versão nova em qualquer lugar, confira qual está
> publicada.

> **Pendência gráfica em aberto:** as quatro capturas em `store/screenshots/` são
> da 0.1.0 e mostram a barra do editor anterior — a 0.2.0 trocou os ícones
> separados por um menu único — além de um documento de teste chamado `teste`.
> Precisam ser refeitas antes da próxima publicação.

> O checklist de 03/12/2026 registra o AAB conferido naquela data como
> `versionCode` 1 e `versionName` 0.1.0. A versão atual do projeto é
> `versionCode` 2 / `versionName` 0.2.0 (ver abaixo), e as seções 3 e 7 daquele
> documento ainda carregam os números antigos.

## Atualizar os "Matérias para a Google Play"

Documentos em `docs/play-store/` (em português brasileiro) que são copiados para
os campos da Play Console:

| Campo | Documento |
|---|---|
| Nome da aplicação | `store-listing.md` (descrição curta + completa) |
| Segurança de dados | `data-safety.md` (respostas do formulário) |
| Classificação de conteúdo | `content-rating.md` |
| Público-alvo | `target-audience.md` |
| Outras declarações | `other-declarations.md` |
| Fontes oficiais | `sources.md` |

## Precisão do versionName

- Atualmente `versionName = "0.2.0"` e `versionCode = 2`, em
  `app/build.gradle.kts`.
- `versionCode` deve sempre incrementar.
- O `versionName` aparece em três lugares que precisam bater:
  `defaultConfig` no `app/build.gradle.kts`, a entrada correspondente em
  `ui/changelog/ChangelogData.kt` e o `string-array` `changelog_<versão>` nos
  três `values*/changelog.xml`. O selo "versão atual" da tela Novidades compara
  a entrada com a versão instalada, então um `versionName` que não bate deixa a
  versão mais nova sem destaque.

## Requisitos gráficos da Play Console

| Ativo | Dimensões | Formato |
|---|---|---|
| App icon | 512 × 512 | PNG RGBA (32 bits com alfa) |
| Feature graphic | 1024 × 500 | PNG RGB (24 bits, sem alfa) |
| Screenshots (phone) | 1080 × 2082 | JPEG (320–3840 px lado maior, ≤ 2,3× lado menor) |

> Screenshots são cropped do topo da status bar e do sistema navigation bar
> (linhas 0..114 e 2197..2339 removidas) para respeitar a proporção 1.93:1.

Os nomes dos arquivos carregam as dimensões de propósito, e o corte está
explicado em `store/README.md`.

## Novas versões

1. Atualize `versionCode` (incrementar) e `versionName` em `app/build.gradle.kts`.
2. Adicione a entrada da versão em `ui/changelog/ChangelogData.kt` e o
   `string-array` `changelog_<versão>` nos três `values*/changelog.xml`.
3. Faça alterações em `docs/wiki/` (atualizar a Wiki — a sincronização é
   automática, ver abaixo).
4. Confira se os gráficos em `store/` estão atualizados.
5. Execute `./gradlew bundleRelease` e suba o AAB no Play Console.
6. Publique a nova versão.
7. Atualize a tabela "Estado da publicação", no topo desta página, para a versão
   que a loja passou a entregar.

## Site e política de privacidade

O site publica direto de `main:/docs` (ver [Site](Site)) — não há passo de
publicação, mas há duas coisas que precisam estar certas antes de um release:

1. **A política de privacidade, nos três idiomas.** A URL
   `https://lucasmm96.github.io/opentxt/privacy/` está registrada na Play Console
   e não pode mudar. Se o texto da política mudar, os seis arquivos precisam
   mudar juntos: os três HTML em `docs/privacy/` e os três `values*/privacy.xml`.
2. **Os três scripts de verificação**, que o workflow `docs-parity.yml` roda
   sozinho a cada push:

```bash
python3 scripts/check-docs-parity.py
python3 scripts/check-privacy-sync.py
python3 scripts/check-site-links.py
```

> A ficha da loja não é gerada a partir do site nem o contrário: são dois textos
> mantidos à mão que descrevem o mesmo app. Ao mudar uma afirmação de produto em
> um, procure-a no outro.

## Automação da Wiki

O workflow `.github/workflows/wiki-sync.yml` sincroniza `docs/wiki/` para a Wiki
do GitHub a cada push na branch `main` que altere `docs/wiki/**`, e também pode
ser disparado à mão (`workflow_dispatch`). Não há passo manual de publicação: o
merge em `main` já dispara a sincronização.

O que ele faz:

1. só roda quando o push mexeu em `docs/wiki/`, filtro declarado no próprio
   workflow (`on.push.paths`);
2. exige o secret `WIKI_PAT` — sem ele o job falha com erro explícito, em vez de
   seguir sem autenticação;
3. clona `lucasmm96/opentxt.wiki.git` e copia `docs/wiki/` para a raiz da Wiki
   com `rsync --delete --checksum`;
4. commita como `github-actions[bot]`
   (`docs(wiki): sync from docs/wiki [automated]`) e faz push, apenas se houver
   diferença.

> `--delete` significa que apagar um arquivo em `docs/wiki/` apaga a página
> correspondente na Wiki. O `--checksum` existe porque dois checkouts com
> segundos de diferença podem ter o mesmo mtime: sem ele, uma edição que não
> muda o tamanho do arquivo passaria batido e a Wiki ficaria desatualizada sem
> erro nenhum.
