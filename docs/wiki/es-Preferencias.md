[[Português|Preferencias]] · [[English|en-Preferencias]] · [[Español|es-Preferencias]]

# Preferencias y Ajustes

## Almacenamiento: DataStore Preferences

OpenTxt usa **DataStore Preferences** (no una base de datos). Hay exactamente
**un** DataStore para todo el proceso:

```
Context.appDataStore → preferencesDataStore(name = "settings")
```

Todo repositorio debe usar `Context.appDataStore` en lugar de declarar su propio
`preferencesDataStore`. Crear un segundo delegate para el mismo nombre de archivo
lanza una excepción en tiempo de ejecución.

### La excepción deliberada: el idioma

El idioma de la interfaz **no** está en el DataStore. Es la única preferencia
grabada en `SharedPreferences` (`data/LanguageRepository.kt`, archivo `language`,
clave `app_language`), y eso es intencional:

- La elección debe leerse de forma **síncrona** en
  `MainActivity.attachBaseContext`, antes de que existan los recursos de la
  Activity.
- Un `Flow` del DataStore solo emite después de un ciclo asíncrono de E/S; no hay
  forma de obtener el valor desde ahí en ese punto del ciclo de vida. Leerlo ahí
  significaría bloquear el hilo principal en un acceso a disco durante el arranque
  en frío.

La regla del "único DataStore" sigue valiendo para todo lo asíncrono. El idioma es
la excepción, y es la única.

> La grabación usa `SharedPreferences.edit { }` (`apply()`), que actualiza el mapa
> en memoria de inmediato. Por eso la relectura que dispara `recreate()` siempre
> ve el valor nuevo, incluso dentro del mismo proceso.

## Qué se guarda

| Clave | Tipo | Descripción | Ubicación |
|---|---|---|---|
| `theme_mode` | String | Preferencia de tema (light / dark / system) | DataStore |
| `recent_files` | String (JSON) | Lista de hasta 10 archivos recientes | DataStore |
| `has_seen_tutorial` | Boolean | Si el tutorial de primer uso ya se mostró | DataStore |
| `app_language` | String | Idioma de la interfaz (`system` / `pt-BR` / `es` / `en`) | SharedPreferences |

> `editor_*` (texto, URI, nombre, dirty flag, codificación) se graban en el
> `SavedStateHandle` (sobrevive a la muerte del proceso), no en DataStore
> Preferences. Los documentos de más de 100.000 caracteres se excluyen
> deliberadamente del `SavedStateHandle` (límite del `Bundle` ~1 MB).

## Tema

- Opciones: **Claro**, **Oscuro**, **Seguir el sistema**.
- Persistido en DataStore como `theme_mode`.
- Restaurado en la inicialización del ViewModel (`themeRepository.themeMode.first()`).
- El estado del tema vive en `EditorState.themeMode`.
- Dos puntos de acceso, ambos llaman a `viewModel.setThemeMode(mode)`: la pantalla
  de ajustes (`ui/settings/SettingsScreen.kt`) y el menú del editor
  (`ui/EditorScreen.kt`).
- El tema se aplica por encima de las pantallas, en `MainActivity`, para que toda
  la ventana — incluidos los iconos de la barra del sistema — cambie junto.

## Idioma

- Opciones: **Seguir el sistema**, **Português (Brasil)**, **Español**,
  **English**.
- Definido por el enum `AppLanguage` (`model/AppLanguage.kt`): `storageValue` es
  lo que va al disco, `languageTag` es lo que se convierte en locale.
- Persistido en `SharedPreferences` como `app_language`.
- Restaurado de forma síncrona en la inicialización del ViewModel.
- El estado vive en `EditorState.appLanguage`.
- Elegir un idioma llama a `viewModel.setAppLanguage(...)` y, después, a
  `Activity.recreate()`. El locale solo se aplica en `attachBaseContext`, así que
  la recreación es lo que hace visible la elección.
- Los nombres de los idiomas están siempre escritos en su propio idioma, para que
  quien eligió el equivocado todavía reconozca el camino de vuelta.

> Cómo se aplica el locale y cómo se eligen las tres carpetas de recursos está en
> [Internacionalización](es-Internacionalizacion).

## La pantalla de ajustes

`ui/settings/SettingsScreen.kt` reúne, en este orden:

| Sección | Contenido |
|---|---|
| Tema | Claro / Oscuro / Seguir el sistema |
| Idioma | Seguir el sistema / Português (Brasil) / Español / English |
| (sin título) | Cómo usar (tutorial), Política de privacidad, Novedades (changelog) |
| Acerca de | Nombre de la app, versión instalada y contacto |

> La versión mostrada se lee del `PackageManager`, no de una constante: es la
> versión realmente instalada en el dispositivo.

## Primer uso

- `has_seen_tutorial` (DataStore) controla si el tutorial ya se mostró.
- `OpentxtApp` empuja `Screen.Tutorial` sobre la pantalla inicial cuando el valor
  es `false`. La comprobación exige que la pila esté **solo** en la pantalla
  inicial, así que un archivo abierto por otra app no es interrumpido por el
  tutorial.
- `markTutorialSeen()` graba `true` de forma idempotente.
- El tutorial puede revisarse en cualquier momento desde "Cómo usar" en los
  ajustes, incluso después de marcado como visto.

## Formato JSON de los recientes

Array JSON de objetos `RecentFile`:

```json
[
  {"uri":"content://...","name":"nota.txt","lastOpened":1733000000000}
]
```

La lectura es tolerante: un JSON truncado o mal formado produce las entradas
legibles que haya en lugar de bloquear la app.

## No hay ajustes para

- Límite de tamaño de archivo (fijo en 5 MiB)
- Límite de recientes (fijo en 10)
- Codificación predeterminada (autodetectada)
- Ubicación de la caché de documentos (no existe)
- Ajustes de copia de seguridad (copia desactivada en el manifiesto)

## Corrupción

Si el archivo de preferencias está corrupto, el DataStore lanza una `IOException`
que se captura y cae al valor predeterminado vacío. La siguiente escritura lo
repara.

> El idioma no pasa por ese camino, porque no está en el DataStore: un valor
> desconocido en `app_language` cae a `SYSTEM` en `AppLanguage.fromStorage`, y la
> app vuelve a seguir el dispositivo en lugar de fallar.
