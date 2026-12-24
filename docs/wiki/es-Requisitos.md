[[Português|Requisitos]] · [[English|en-Requisitos]] · [[Español|es-Requisitos]]

# Requisitos y compatibilidad

## Versión mínima de Android

- **minSdk**: 26 (Android 8.0 Oreo)
- **targetSdk**: 36
- **compileSdk**: 37.2 (API 37.1 — Android 16 QPR2)

## Compilación

| Componente | Versión |
|---|---|
| AGP (Android Gradle Plugin) | 9.5.3 |
| Gradle | 9.9.3 |
| Kotlin | 2.3.21 |
| JDK | 21 (obligatorio) |
| Android SDK Platform | 37.2 |
| Build Tools | 36.0.0 (mínimo y predeterminado de AGP 9.5) |

El dev container de Codespaces aprovisiona JDK 21 y los componentes del SDK
(`platforms;android-37.2`, `build-tools;36.0.0`, `platform-tools`,
`cmdline-tools`) automáticamente — ver [Desarrollo](es-Desarrollo).

> **Importante:** AGP 9 compila Kotlin por su cuenta. El plugin `kotlin-android`
> **no debe aplicarse** — eso provoca un fallo de compilación.
> El plugin `kotlin-compose` sí se aplica y es el que fija la versión del Kotlin Gradle Plugin.

## Compatibilidad

- **Android 8.0+** (API 26)
- Arquitecturas admitidas: `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`
- Temas dinámicos (Material You) a partir de Android 12 (API 31+)

## Permisos

La app **no declara ningún permiso peligroso** en el manifiesto. El acceso a los
archivos se concede caso por caso con el selector de Android (Storage Access
Framework). No hay `READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE` ni
`MANAGE_EXTERNAL_STORAGE`. Los permisos `INTERNET` y `ACCESS_NETWORK_STATE` se
declaran, pero se usan solo para solicitar y mostrar los anuncios de Google
AdMob.
