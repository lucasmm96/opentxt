[[Português|Build]] · [[English|en-Build]] · [[Español|es-Build]]

# Processo de Build e Geração de Versões

> Os comandos abaixo assumem o dev container do Codespaces, que fornece o
> **JDK 21** e o **Android SDK** (via `ANDROID_HOME`). Fora dele, defina
> `JAVA_HOME` (JDK 21) e `ANDROID_HOME` — ver [Desenvolvimento](Desenvolvimento).

## Configuração do módulo

Tudo em `app/build.gradle.kts`:

| Item | Valor | Observação |
|---|---|---|
| `namespace` | `com.opentxt.app` | Nomeia a classe `R` e os pacotes do código. |
| `applicationId` | `io.github.lucasmm96.opentxt` | Identidade pública do app. Diferente do `namespace` de propósito. |
| `minSdk` | 26 | Android 8.0. |
| `targetSdk` | 36 | Abaixo do `compileSdk`, deliberadamente. |
| `compileSdk` | 37 + `compileSdkMinor = 2` | O Compose exige compilar contra API 37.1 ou mais nova. |
| `versionCode` / `versionName` | `2` / `"0.2.0"` | Ver a seção Versão, abaixo. |
| Java | 17 | `sourceCompatibility` / `targetCompatibility`. |

## Builds

### Debug

```bash
./gradlew assembleDebug
```

Saída: `app/build/outputs/apk/debug/app-debug.apk`

- `applicationIdSuffix = ".debug"` → instala lado a lado com release.
- `isMinifyEnabled = false`
- Assinado com a debug key que o AGP gera sozinho (não é a upload key).

### Release

```bash
./gradlew assembleRelease
```

Saída: `app/build/outputs/apk/release/app-release.apk`

- `isMinifyEnabled = true`
- `isShrinkResources = true`
- ProGuard: `proguard-android-optimize.txt` + `proguard-rules.pro`

### Bundle (AAB) para Play Store

```bash
./gradlew bundleRelease
```

Saída: `app/build/outputs/bundle/release/app-release.aab`

- Mesmo minify/shrink do release APK.
- Assinatura: lê `keystore.properties` (ver abaixo).
- `bundle { language { enableSplit = false } }` — o app tem seletor de idioma
  próprio, então o AAB carrega os três locales (`values/`, `values-pt/`,
  `values-es/`) em vez de depender do split por idioma da Play.

## Assinatura de release

Arquivo `keystore.properties` na raiz do repositório (git-ignored; veja
`keystore.properties.example`):

```properties
storeFile=upload-keystore.jks
storePassword=...
keyAlias=upload
keyPassword=...
```

> `storeFile` é resolvido a partir da raiz do repositório
> (`rootProject.file(...)` em `app/build.gradle.kts`).

> Se `keystore.properties` não existir, `bundleRelease` ainda **sucede** e
> produz um AAB **não-assinado**. O Play Console rejeita AABs não-assinados.
> Use o AAB não-assinado apenas para validar o pipeline de build.

### Gerar keystore de upload

```bash
keytool -genkeypair -v \
  -keystore upload-keystore.jks \
  -alias upload \
  -keyalg RSA \
  -keysize 4096 \
  -validity 10000
```

O mesmo comando, com os nomes que `keystore.properties.example` espera. Preencha
`keystore.properties` com o caminho e as senhas.

> **Guarde o keystore e as senhas**. Perder a chave de upload impede atualizações
> futuras no Play Console (não é possível gerar uma nova chave de upload).

## Versão

No `app/build.gradle.kts`:

```kotlin
defaultConfig {
    versionCode = 2
    versionName = "0.2.0"
}
```

- `versionCode`: inteiro, deve aumentar a cada release.
- `versionName`: string semântica, não verificada pelo sistema.
- O `versionName` também aparece em `ui/changelog/ChangelogData.kt` e no
  `string-array` `changelog_<versão>` dos três `values*/changelog.xml`: o selo
  "versão atual" da tela Novidades compara a entrada com a versão instalada, então
  um bump mexe nos três lugares — ver [Release](Release).

## Lint

```bash
./gradlew lint
```

Configuração em `app/lint.xml`:

- `ObsoleteSdkInt` é ignorado apenas em `src/main/res/mipmap-anydpi-v26/`
  (necessário para adaptive icon funcionar).
- `checkDependencies = false` — as dependências não entram na análise.

`abortOnError = true` — erros param o build; warnings não.

## Dependências

Gerenciadas em `gradle/libs.versions.toml`:

- AGP 9.5.3
- Gradle 9.9.3 (definido no wrapper, `gradle/wrapper/gradle-wrapper.properties`)
- Kotlin 2.3.21 (via Compose plugin)
- Compose BOM 2026.11.01
- AndroidX Core KTX 1.19.1, Activity Compose 1.13.0, Lifecycle 2.11.1
- DataStore 1.3.0
- Material Icons Extended 1.7.8
- JUnit 4.13.2 (só nos testes de unidade)

> **Não há `kotlin-android` plugin**. O `kotlin-compose` plugin fixa a versão
> do Kotlin Gradle Plugin.

## Artifacts gerados

| Comando | Output | Finalidade |
|---|---|---|
| `assembleDebug` | `app-debug.apk` | Instalação/teste local |
| `assembleRelease` | `app-release.apk` | Distribuição direta (sideload) |
| `bundleRelease` | `app-release.aab` | Upload no Play Console |

O `app-debug.apk` é o artefato do teste manual: instalação e atualização no
emulador, `pm clear`, screenshots e logcat estão em
[Emulador Android para teste manual](Emulador).

## Build incremental

O wrapper `./gradlew` usa cache do Gradle. Mudanças apenas em Kotlin/Compose
recompilam apenas o necessário.

## Problemas conhecidos de build

- JDK < 21 ativo → falha com erro de versão de class file. O dev container
  aponta `JAVA_HOME` para o JDK 21.
- Sem `ANDROID_HOME` (nem `sdk.dir` em `local.properties`) → "SDK location not
  found". No Codespaces o dev container exporta `ANDROID_HOME`.
- `compileSdkMinor = 2` faltando → erro de compilação (AndroidX libraries requerem API 37.1+).
- Plugin `kotlin-android` aplicado → falha no AGP 9.