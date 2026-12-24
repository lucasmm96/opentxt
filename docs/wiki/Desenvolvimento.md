[[Português|Desenvolvimento]] · [[English|en-Desenvolvimento]] · [[Español|es-Desenvolvimento]]

# Configuração do Ambiente de Desenvolvimento

## Pré-requisitos

- **JDK 21** (obrigatório: AGP 9 + Kotlin 2.3.21)
- **Android SDK** com `platforms;android-37.2` (compileSdk 37 + `compileSdkMinor = 2`),
  `build-tools;36.0.0` (mínimo e padrão do AGP 9.5), `platform-tools` e `cmdline-tools`
- **Gradle** (sempre via wrapper `./gradlew`; não há Gradle global)

## GitHub Codespaces

O ambiente é definido em `.devcontainer/devcontainer.json`:

- imagem universal do Codespaces (`mcr.microsoft.com/devcontainers/universal:linux`);
- feature `java` com **JDK 21**, que define `JAVA_HOME`;
- `ANDROID_HOME=$HOME/android-sdk`, com `platform-tools` e
  `cmdline-tools/latest/bin` no `PATH`;
- volume Docker `opentxt-gradle-cache` montado em `~/.gradle`, para que wrapper,
  dependências e caches sobrevivam aos rebuilds do container;
- `hostRequirements` de 2 vCPU / 8 GB / 32 GB, dimensionado para este projeto.

Nada precisa ser instalado à mão: o provisionamento roda sozinho na criação (e
em cada rebuild) do Codespace.

### Provisionamento automático do SDK

`.devcontainer/setup-android-sdk.sh` roda no `onCreateCommand` e é idempotente:
baixa o `cmdline-tools` (revisão 240) quando ele não está no disco, aceita as
licenças e instala **apenas** `platform-tools`, `platforms;android-37.2` e
`build-tools;36.0.0`, pulando o que já existe. Qualquer erro interrompe a
execução com mensagem clara. Para rodar de novo à mão:

```bash
bash .devcontainer/setup-android-sdk.sh
```

O script também confirma que o `java` ativo é o JDK 21 — a imagem universal traz
mais de um JDK no SDKMAN e o default pode ser um mais novo.

## Fora do Codespaces

Defina `JAVA_HOME` (JDK 21) e `ANDROID_HOME` apontando para o SDK:

```bash
export JAVA_HOME=/caminho/para/o/jdk-21
export ANDROID_HOME=$HOME/android-sdk
```

Como alternativa ao `ANDROID_HOME`, pode-se usar `sdk.dir` em `local.properties`
(arquivo git-ignored). No Codespaces isso não é necessário: o `ANDROID_HOME` já
vem do dev container.

## Instalar componentes do SDK à mão

```bash
sdkmanager --install "platform-tools" "platforms;android-37.2" "build-tools;36.0.0"
```

## Comandos de build

```bash
# Debug APK
./gradlew assembleDebug

# Release APK (assinado só se keystore.properties existir; senão, não-assinado)
./gradlew assembleRelease

# Release AAB (mesma regra de assinatura)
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
- **Release signing**: `keystore.properties` (root, git-ignored) é carregado defensivamente. Sem ele, `assembleRelease` e `bundleRelease` produzem artefatos **não-assinados** em vez de falhar. Ver `keystore.properties.example`.

## Estrutura de pastas

```
app/src/main/java/com/opentxt/app/
├── MainActivity.kt
├── data/
│   ├── AppDataStore.kt
│   ├── LanguageRepository.kt
│   ├── OnboardingRepository.kt
│   ├── RecentFilesRepository.kt
│   └── ThemeRepository.kt
├── model/
│   ├── AppLanguage.kt
│   ├── RecentFile.kt
│   └── ThemeMode.kt
└── ui/
    ├── DocumentCodec.kt
    ├── DocumentWriter.kt
    ├── EditorScreen.kt
    ├── EditorViewModel.kt
    ├── IncomingFile.kt
    ├── OpentxtApp.kt
    ├── PersistableDocumentContracts.kt
    ├── RecentFileRow.kt
    ├── RecentFilesDrawer.kt
    ├── Screen.kt
    ├── SearchReplace.kt
    ├── SearchReplaceSheet.kt
    ├── changelog/
    │   ├── ChangelogData.kt
    │   └── ChangelogScreen.kt
    ├── privacy/
    │   └── PrivacyScreen.kt
    ├── settings/
    │   └── SettingsScreen.kt
    ├── start/
    │   └── StartScreen.kt
    ├── tutorial/
    │   ├── TutorialData.kt
    │   └── TutorialScreen.kt
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

`MainActivity` monta `OpentxtApp` (`ui/OpentxtApp.kt`), que mantém a pilha de
`Screen` (`ui/Screen.kt`) — não há biblioteca de navegação.

Testes:

```
app/src/test/java/com/opentxt/app/ui/
├── DocumentCodecTest.kt
├── DocumentWriterTest.kt
└── SearchReplaceTest.kt
```

## Teste manual no emulador

Os testes automatizados cobrem apenas a lógica pura (ver [Testes](Testes)). Para
verificar o app em execução — navegação entre telas, tutorial de primeira
execução, fluxos de SAF, codificações legadas, tema, troca de idioma, undo/redo
— é preciso um dispositivo ou emulador.

O emulador pode rodar na mesma máquina de build ou em outra, sem toolchain
nenhuma instalada: o APK gerado por `assembleDebug` é instalado via `adb`. O
guia de preparação do AVD, instalação/atualização do APK, navegação e coleta de
screenshots e logcat está em
[Emulador Android para teste manual](Emulador).

## Git

Branch principal: `main`. Não usar commits diretamente na main sem revisão (PR).

> A única automação no CI é `.github/workflows/wiki-sync.yml`, que espelha
> `docs/wiki/` na GitHub Wiki a cada push na `main`. **Não** há CI de build,
> lint ou testes: build e lint locais são a validação principal.