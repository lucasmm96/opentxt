# Configuração do Ambiente de Desenvolvimento

## Pré-requisitos

- **JDK 21** (obrigatório para AGP 9)
- **Android SDK** com platform 37.2 e build-tools 37.0.0
- **Gradle** (via wrapper `./gradlew`)

## Variáveis de ambiente

Defina `JAVA_HOME` explicitamente:

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
```

O `java` padrão no PATH é JDK 17, mas AGP 9 requer JDK 21 — o build falha sem isso.

## local.properties

O SDK é configurado via `sdk.dir` em `local.properties` (arquivo ignorado pelo git):

```properties
sdk.dir=/opt/android-sdk
```

Se `local.properties` não existe, crie-o com o caminho do seu SDK.

## Instalar platform e build-tools

```bash
sdkmanager --install "platforms;android-37.2" "build-tools;37.0.0"
```

## Comandos de build

```bash
# Debug APK
./gradlew assembleDebug

# Release AAB (assinado se keystore.properties existir, senão assinado)
./gradlew assembleRelease

# Release signed bundle
./gradlew bundleRelease

# Lint
./gradlew lint

# Instalar debug no dispositivo conectado
./gradlew installDebug

# Testes unitários
./gradlew testDebugUnitTest
```

## Constraintes do build (informações do projeto)

- **Não usar `kotlin-android` plugin**: AGP 9 compila Kotlin nativamente. Aplicar o plugin antigo causa falha de build.
- **`compileSdkMinor = 2`** é necessário junto com `compileSdk = 37`.
- **`res/mipmap-anydpi-v26/`** deve manter o qualificador `-v26` (lint `ObsoleteSdkInt` is scoped to that folder).
- **`applicationId`** = `io.github.lucasmm96.opentxt` (app shipment ID)
- **`namespace`** = `com.opentxt.app` (nomeia o R class e pacotes gerados — são intencionalmente diferentes)
- **Release signing**: `keystore.properties` (root, git-ignored) é carregado defensivamente. Sem ele, `bundleRelease` produz um AAB **assinado** se existir, **não-assinado** caso contrário.

## Estrutura de pastas

```
app/src/main/java/com/opentxt/app/
├── MainActivity.kt
├── data/
│   ├── AppDataStore.kt
│   ├── RecentFilesRepository.kt
│   └── ThemeRepository.kt
├── model/
│   ├── RecentFile.kt
│   └── ThemeMode.kt
└── ui/
    ├── EditorScreen.kt
    ├── EditorViewModel.kt
    ├── DocumentCodec.kt
    ├── DocumentWriter.kt
    ├── IncomingFile.kt
    ├── PersistableDocumentContracts.kt
    ├── RecentFilesDrawer.kt
    ├── SearchReplace.kt
    ├── SearchReplaceSheet.kt
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

Testes:

```
app/src/test/java/com/opentxt/app/ui/
├── DocumentCodecTest.kt
├── DocumentWriterTest.kt
└── SearchReplaceTest.kt
```

## Git

Branch principal: `main`. Não usar commits diretamente na main sem revisão (PR).

> Não há CI configurada (não existe `.github/workflows/` além do que será criado).
> Build e lint locais são a validação principal.