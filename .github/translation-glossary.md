# Glossário de tradução — docs/wiki

Fonte única de vocabulário para as versões em inglês e espanhol da wiki. Existe
porque as 28 páginas são traduzidas por vários agentes em paralelo: sem uma
tabela fixa, cada um inventa o seu vocabulário e a documentação passa a ter três
termos para a mesma coisa.

Este arquivo fica em `.github/` de propósito — dentro de `docs/wiki/` ele viraria
uma página pública da wiki.

## Regra de ouro

O app já tem as três traduções em `app/src/main/res/values*/`. Quando um termo
aparece na interface, **a tradução do app é a tradução correta** — não invente
outra. `values-es/` diz `Guardar`, então a wiki em espanhol diz `Guardar`, nunca
`Salvar` nem `Almacenar`.

## Vocabulário

| Português | English | Español |
|---|---|---|
| a app / o aplicativo | the app | la app |
| tela inicial | start screen | pantalla inicial |
| tela | screen | pantalla |
| editor | editor | editor |
| barra superior | top bar | barra superior |
| barra de status / rodapé | status bar | barra de estado |
| gaveta | drawer | cajón |
| menu (⋮) | menu | menú |
| arquivos recentes | recent files | archivos recientes |
| recentes | recents | recientes |
| novo documento | new document | nuevo documento |
| abrir arquivo | open file | abrir archivo |
| salvar | save | guardar |
| salvar como | save as | guardar como |
| desfazer | undo | deshacer |
| refazer | redo | rehacer |
| buscar e substituir | find and replace | buscar y reemplazar |
| substituir tudo | replace all | reemplazar todo |
| diferenciar maiúsculas e minúsculas | match case | distinguir mayúsculas y minúsculas |
| ocorrência | match | coincidencia |
| contadores (palavras, caracteres, linhas) | counters (words, characters, lines) | contadores (palabras, caracteres, líneas) |
| alterações não salvas | unsaved changes | cambios sin guardar |
| descartar | discard | descartar |
| cancelar | cancel | cancelar |
| sem título | untitled | sin título |
| configurações | settings | ajustes |
| tema | theme | tema |
| claro / escuro / seguir o sistema | light / dark / follow system | claro / oscuro / seguir el sistema |
| idioma | language | idioma |
| como usar (tutorial) | how to use (tour) | cómo usar (tutorial) |
| pular | skip | omitir |
| próximo | next | siguiente |
| começar | get started | empezar |
| novidades | what's new | novedades |
| versão atual | current version | versión actual |
| sobre | about | acerca de |
| política de privacidade | privacy policy | política de privacidad |
| codificação | encoding | codificación |
| marca de ordem de bytes (BOM) | byte order mark (BOM) | marca de orden de bytes (BOM) |
| codificação legada | legacy encoding | codificación heredada |
| provedor de documentos | document provider | proveedor de documentos |
| seletor de arquivos do sistema | system file picker | selector de archivos del sistema |
| permissão persistente | persistent permission | permiso persistente |
| concessão (de URI) | grant | concesión |
| arquivo recebido de outro app | file sent by another app | archivo enviado por otra app |
| alterações pendentes | pending changes | cambios pendientes |
| buffer do editor | editor buffer | búfer del editor |
| morte do processo | process death | muerte del proceso |
| rotação | rotation | rotación |
| fonte monoespaçada | monospaced font | fuente monoespaciada |
| tamanho de arquivo | file size | tamaño de archivo |
| gravação / escrita | write | escritura |
| leitura | read | lectura |
| tela cheia | full screen | pantalla completa |
| área de edição | editing area | área de edición |

## O que nunca é traduzido

- Identificadores de código: classes, funções, constantes, chaves de recursos
  (`EditorViewModel`, `documentId`, `has_seen_tutorial`, `R.string.action_save`).
- Caminhos de arquivo e de pacote (`app/src/main/res/values-pt/`,
  `io.github.lucasmm96.opentxt`, `com.opentxt.app`).
- Comandos e trechos de shell (`./gradlew bundleRelease`).
- Nomes de tecnologia: Jetpack Compose, Material 3, DataStore, SharedPreferences,
  Storage Access Framework (SAF), Kotlin, Gradle, AGP, Android, GitHub.
- Blocos de código inteiros, incluindo comentários dentro deles.
- Nomes de arquivo de documento usados em exemplos (`relatorio.txt` continua
  `relatorio.txt`, ou vira um nome plausível no idioma — mas nunca meio traduzido).

## Registro

- **Inglês**: mesmo tom da seção **English** do `README.md` — direto, técnico,
  sem marketing. O app é chamado de "the app", nunca "the application".
- **Espanhol**: use "la app", nunca "la aplicación". É o que o próprio app faz em
  `values-es/privacy.xml` (61 ocorrências de "la app", zero de "aplicación").
- **Ambos**: mantenha o `>` dos blockquotes para notas, as tabelas com a mesma
  forma e os diagramas ASCII redesenhados com a mesma largura — um diagrama
  traduzido não pode ficar torto.

## Convenções de página

- Primeira linha de toda página, nos três idiomas, é o seletor:

  ```
  [[Português|Overview]] · [[English|en-Overview]] · [[Español|es-Overview]]
  ```

- Nome do arquivo: `Overview.md` (PT), `en-Overview.md`, `es-Overview.md`. Mesmo
  sufixo nos três — a paridade é verificada por diferença de conjuntos.
- Links entre páginas da wiki apontam para o **mesmo idioma**: dentro de
  `en-Release.md`, um link para a página de build é `en-Build`, não `Build`.
- Links para fora (repositório, Play Store, privacidade) usam o idioma
  correspondente quando existir: `/privacy/` para PT, `/privacy/en/` para EN,
  `/privacy/es/` para ES.
- Nenhuma menção a `docs/wiki/en/` ou `docs/wiki/es/` como pasta: a estrutura é
  plana, com prefixo no nome do arquivo.
