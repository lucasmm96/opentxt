# Processo de Release e Publicação

## Checklist de lançamento (referência: docs/play-store/checklist.md)

O projeto já passou por uma análise de checklist em 03/12/2026 (commit da7d3f4).
Os itens já confirmados:

| Material | Estado |
|---|---|
| Ícone da loja 512×512 | `store/icon-512.png` — PNG RGBA (32 bits com alfa) |
| Feature graphic 1024×500 | `store/feature-graphic-1024x500.png` — PNG RGB (24 bits, sem alfa) |
| Capturas de tela (4) | `store/screenshots/` — JPEG 1080×2082 |
| Política de privacidade | `docs/privacy/index.html` — publicada em https://lucasmm96.github.io/opentxt/privacy/ (HTTP 200) |
| AAB de release | `app/build/outputs/bundle/release/app-release.aab` — assinado, versionCode 1, versionName 0.1.0 |

> **Não pendências restantes** — as capturas já estão versionadas.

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

- Atualmente `versionName = "0.1.0"`.
- Decisão de produto: manter até momento de mudança de estratégia.
- `versionCode = 1` deve sempre incrementar.

## Requisitos gráficos da Play Console

| Ativo | Dimensões | Formato |
|---|---|---|
| App icon | 512 × 512 | PNG RGBA (32 bits com alfa) |
| Feature graphic | 1024 × 500 | PNG RGB (24 bits, sem alfa) |
| Screenshots (phone) | 1080 × 2082 | JPEG (320–3840 px lado maior, ≤ 2,3× lado menor) |

> Screenshots são cropped do topo da status bar e do sistema navigation bar
> (linhas 0..114 e 2197..2339 removidas) para respeitar a proporção 1.93:1.

## Novas versões

1. Atualize `versionCode` no `build.gradle.kts` (incrementar).
2. Atualize `versionName` (semântica, p. ex. `0.2.0`).
3. Faça alterações em `docs/wiki/` (atualizar a Wiki).
4. Confira se os gráficos em `store/` estão atualizados.
5. Execute `./gradlew bundleRelease` e suba o AAB no Play Console.
6. Publique a nova versão.

## Automação da Wiki (Workflow em breve)

O GitHub Actions workflow (ver abaixo) sincroniza `docs/wiki/` para a Wiki do
GitHub sempre que há push na branch `main` com alterações em `docs/wiki/**`.
