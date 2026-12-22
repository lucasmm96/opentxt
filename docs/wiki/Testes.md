# Testes Automatizados

## Visão geral

O projeto tem testes unitários em JVM (`src/test/`) usando JUnit 4. Não há
testes instrumentados (no dispositivo/emulador).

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
| `SearchReplaceTest` | `app/src/test/java/com/opentxt/app/ui/SearchReplaceTest.kt` | Busca/substituição literal, case-sensitive/insensitive, blank query, non-overlapping, non-cascading, empty replacement. |
| `DocumentCodecTest` | `app/src/test/java/com/opentxt/app/ui/DocumentCodecTest.kt` | Detecção de BOM, UTF-8, UTF-16 LE/BE, UnknownEncoding, mapeamento Windows-1252, round-trip, limite de 5 MiB. |
| `DocumentWriterTest` | `app/src/test/java/com/opentxt/app/ui/DocumentWriterTest.kt` | Escrita com confirmação por leitura de volta: falha de stream, falha de flush, arquivo truncado, conteúdo residual, comparação byte a byte, streams ilegíveis. |

## O que **não** é coberto

- `EditorViewModel` — lógica de SAF (mockar ContentResolver é inviável em teste unitário simples)
- `EditorScreen` / Compose UI
- `ThemeRepository` / `RecentFilesRepository` (requerem Contexto Android)
- `DocumentCodec` com streams reais (só usa `ByteArrayInputStream` em teste)

## Verificação manual

Os testes unitários cobrem as lógicas puras. Testes de integração com SAF
exigem teste manual no dispositivo — no emulador, a instalação do APK, os
atalhos de navegação e a coleta de logcat estão em
[Emulador Android para teste manual](Emulador).

1. Instalar o APK.
2. Abrir arquivo de cada codificação (UTF-8, UTF-8 BOM, UTF-16 LE/BE, legacy).
3. Editar e salvar — confirmar round-trip.
4. Fechar e reabrir app — confirmar que recentes funcionam (persist grant).
5. Abrir arquivo com `ACTION_VIEW` de outro app.
6. Verificar tema claro/escuro/system.
7. Verificar undo/redo após substituição em massa.
8. Verificar contadores na barra de status.

## Ver também

- [Emulador Android para teste manual](Emulador) — como preparar e operar o
  emulador usado nessa verificação.
- [Solução de problemas comuns](SolucaoProblemas) — comportamento do app diante
  de arquivos, permissões e codificações.