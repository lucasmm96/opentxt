[[Português|Testes]] · [[English|en-Testes]] · [[Español|es-Testes]]

# Testes Automatizados

## Visão geral

O projeto tem testes unitários em JVM (`app/src/test/`) usando JUnit 4.13.2. Não
há testes instrumentados (no dispositivo/emulador) — não existe source set
`androidTest`.

## Executando

```bash
./gradlew testDebugUnitTest
```

Testes individuais:

```bash
./gradlew testDebugUnitTest \
  --tests "com.opentxt.app.ui.SearchReplaceTest"
```

No Codespaces o JDK 21 já é o `java` ativo (ver
[Desenvolvimento](Desenvolvimento)); fora dele, defina `JAVA_HOME`.

## Arquivos de teste

| Classe | Arquivo | Cobre |
|---|---|---|
| `SearchReplaceTest` | `app/src/test/java/com/opentxt/app/ui/SearchReplaceTest.kt` | Busca/substituição literal, case-sensitive/insensitive, blank query, non-overlapping, non-cascading, empty replacement, texto ao redor das ocorrências preservado. |
| `DocumentCodecTest` | `app/src/test/java/com/opentxt/app/ui/DocumentCodecTest.kt` | Detecção de BOM, UTF-8, UTF-16 LE/BE (e a distinção entre os dois), UnknownEncoding, mapeamento Windows-1252 (inclusive contra o charset de referência da JVM), round-trip, limite de 5 MiB pelo stream. |
| `DocumentWriterTest` | `app/src/test/java/com/opentxt/app/ui/DocumentWriterTest.kt` | Escrita com confirmação por leitura de volta: falha de stream, falha de flush, arquivo truncado, conteúdo residual, comparação byte a byte, e as três formas de releitura impossível. |

A regra menos óbvia que o `DocumentWriterTest` fixa: uma releitura que **não
pode ser feita** (provedor recusa, não devolve stream, stream quebra no meio)
conta como salvamento bem-sucedido — a escrita aconteceu, e reportar falha
mentiria para o usuário. Só uma releitura que diverge é que conta como falha.

## O que **não** é coberto

- `EditorViewModel` — lógica de SAF (mockar ContentResolver é inviável em teste
  unitário simples), além de tema, idioma, onboarding e recentes.
- Todo o Compose: `OpentxtApp` e a pilha de `Screen`, `EditorScreen`,
  `StartScreen`, `SettingsScreen`, `TutorialScreen`, `ChangelogScreen` e
  `PrivacyScreen`.
- A navegação (empilhar/desempilhar, `Screen.fromKey`, a escolha da tela
  inicial) e o tutorial de primeira execução.
- `ThemeRepository` / `RecentFilesRepository` / `OnboardingRepository`
  (requerem Contexto Android).
- `LanguageRepository` — em particular a aplicação do locale em
  `attachBaseContext`, que só se verifica em execução.
- `DocumentCodec` com streams reais (só usa `ByteArrayInputStream` em teste).

## Verificação manual

Os testes unitários cobrem as lógicas puras. Testes de integração com SAF
exigem teste manual no dispositivo — no emulador, a instalação do APK, os
atalhos de navegação e a coleta de logcat estão em
[Emulador Android para teste manual](Emulador).

1. Instalar o APK.
2. Primeira execução: o tutorial aparece uma vez; fechar por "Pular", pelo
   botão final e pelo voltar — em nenhum dos casos ele volta na abertura
   seguinte.
3. Tela inicial: novo documento, abrir arquivo e abrir um recente; conferir que
   o editor abre com o documento certo.
4. Abrir arquivo de cada codificação (UTF-8, UTF-8 BOM, UTF-16 LE/BE, legacy).
5. Editar e salvar — confirmar round-trip.
6. Fechar e reabrir app — confirmar que recentes funcionam (persist grant).
7. Abrir arquivo com `ACTION_VIEW` de outro app, com o app fechado e já aberto
   (inclusive com alterações não salvas).
8. Voltar a partir do editor com e sem alterações não salvas.
9. Verificar tema claro/escuro/system, nas configurações e no menu do editor.
10. Trocar o idioma nas configurações e conferir que a interface inteira,
    incluindo política de privacidade e changelog, muda junto.
11. Verificar undo/redo após substituição em massa.
12. Verificar contadores na barra de status.

## Ver também

- [Emulador Android para teste manual](Emulador) — como preparar e operar o
  emulador usado nessa verificação.
- [Solução de problemas comuns](SolucaoProblemas) — comportamento do app diante
  de arquivos, permissões e codificações.
