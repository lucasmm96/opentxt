[[Português|Requisitos]] · [[English|en-Requisitos]] · [[Español|es-Requisitos]]

# Requisitos e Compatibilidade

## Versão mínima do Android

- **minSdk**: 26 (Android 8.0 Oreo)
- **targetSdk**: 36
- **compileSdk**: 37.2 (API 37.1 — Android 16 QPR2)

## Compilação

| Componente | Versão |
|---|---|
| AGP (Android Gradle Plugin) | 9.5.3 |
| Gradle | 9.9.3 |
| Kotlin | 2.3.21 |
| JDK | 21 (obrigatório) |
| Android SDK Platform | 37.2 |
| Build Tools | 36.0.0 (mínimo e padrão do AGP 9.5) |

O dev container do Codespaces provisiona JDK 21 e os componentes do SDK
(`platforms;android-37.2`, `build-tools;36.0.0`, `platform-tools`,
`cmdline-tools`) automaticamente — ver [Desenvolvimento](Desenvolvimento).

> **Importante:** AGP 9 compila Kotlin por conta própria. O plugin
> `kotlin-android` **não deve ser aplicado** — isso causa falha de build.
> O `kotlin-compose` plugin é aplicado e é o que fixa a versão do Kotlin Gradle Plugin.

## Compatibilidade

- **Android 8.0+** (API 26)
- Arquiteturas suportadas: `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`
- Temas dinâmicos (Material You) a partir do Android 12 (API 31+)

## Permissões

O app **não declara nenhuma permissão perigosa** no manifesto. O acesso a
arquivos é concedido caso a caso pelo seletor do Android (Storage Access
Framework). Não há `READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE` nem
`MANAGE_EXTERNAL_STORAGE`. As permissões `INTERNET` e `ACCESS_NETWORK_STATE`
são declaradas, mas usadas apenas para pedir e exibir os anúncios do Google
AdMob.