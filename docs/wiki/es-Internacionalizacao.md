[[Português|Internacionalizacao]] · [[English|en-Internacionalizacao]] · [[Español|es-Internacionalizacao]]

# Internacionalización e Idiomas Disponibles

## Base y overrides

La app usa strings en tres locales:

| Locale | Contenido |
|---|---|
| `res/values/` | **Inglés** (predeterminado/base) |
| `res/values-pt/` | **Portugués brasileño** (override) |
| `res/values-es/` | **Español** (override) |

> Los strings de `res/values/` son la base. `values-pt` y `values-es` sustituyen
> los strings que tienen traducción. Los strings sin traducir conservan el valor
> de la base (inglés).

Cada carpeta de locale contiene cuatro archivos traducibles, y los cuatro van
juntos:

| Archivo | Contenido |
|---|---|
| `strings.xml` | Interfaz (pantallas, botones, diálogos, mensajes, plurales) |
| `tutorial.xml` | Texto del tutorial de primer uso |
| `privacy.xml` | Política de privacidad leída dentro de la app |
| `changelog.xml` | Notas de versión (un `string-array` por versión) |

> `res/values/` tiene además `colors.xml` y `themes.xml`, que no son traducibles.

## Elección del idioma dentro de la app

El idioma de la interfaz se elige **dentro de la app** y es **independiente del
idioma del dispositivo**. Quien lo define es el enum `AppLanguage`
(`model/AppLanguage.kt`):

| Opción | `storageValue` | `languageTag` | Carpeta de recursos |
|---|---|---|---|
| Seguir el sistema | `system` | (ninguno) | la del dispositivo |
| Português (Brasil) | `pt-BR` | `pt-BR` | `values-pt` |
| Español | `es` | `es` | `values-es` |
| English | `en` | `en` | `values` (base) |

- `SYSTEM` no lleva tag: significa "lo que el dispositivo esté usando".
- Un `storageValue` desconocido cae a `SYSTEM` (`AppLanguage.fromStorage`), así
  que renombrar un valor sin migración devuelve la app al comportamiento de
  sistema en lugar de romperse.
- Los nombres de los idiomas están siempre escritos en su propio idioma, en todos
  los locales: quien eligió el equivocado todavía necesita reconocer el camino de
  vuelta.

### Dónde se guarda la elección

En `SharedPreferences` (`data/LanguageRepository.kt`, archivo `language`, clave
`app_language`) — y **no** en el DataStore compartido. El motivo es el momento de
la lectura: la elección debe leerse de forma **síncrona** en `attachBaseContext`,
antes de que existan los recursos de la Activity y antes de que cualquier `Flow`
del DataStore pueda emitir. Ver [Preferencias](es-Preferencias) para la regla
completa de almacenamiento.

### Cómo se aplica la elección

`MainActivity.attachBaseContext` (`MainActivity.kt`) se ejecuta antes de
`setContent`, y es ahí donde entra el locale:

1. Lee la elección con `LanguageRepository(newBase).current()`.
2. Convierte `languageTag` en `Locale` (`Locale.forLanguageTag`). Para `SYSTEM`,
   usa `Resources.getSystem().configuration.locales[0]` — los recursos crudos de
   la plataforma, que siguen informando el locale del dispositivo incluso después
   de que una ejecución anterior cambiara el default del proceso.
3. Llama a `Locale.setDefault(locale)`, para que las fechas relativas y cualquier
   otro formato de locale predeterminado sigan el idioma de la app, y no el del
   dispositivo.
4. Monta una `Configuration` con `setLocale` y la entrega vía
   `createConfigurationContext`.

> Esto no se puede hacer en Compose: cuando `setContent` se ejecuta, los recursos
> de la Activity ya se construyeron, y **todo** string de la app — incluida la
> política de privacidad y las notas de versión — resuelve contra ellos. Por eso el
> idioma no depende del locale del dispositivo ni de ninguna configuración del
> sistema.

### Por qué cambiar el idioma recrea la Activity

`SettingsScreen` llama a `viewModel.setAppLanguage(...)` y, después, a
`Activity.recreate()`. Como el locale se aplica en `attachBaseContext`, la
recreación es el único camino que hace aparecer el nuevo idioma: la Activity se
reconstruye, `attachBaseContext` se ejecuta de nuevo y ahora lee el valor recién
grabado.

> La grabación usa `apply()`, que actualiza el mapa en memoria al momento, así que
> la relectura durante la recreación siempre ve el valor nuevo.

## Plurales

Los plurales usan la sintaxis Android `<plurals>` con atributos `quantity`.
**El portugués y el español exigen la cantidad `many`** junto a `one`/`other`, y
los cuatro plurales de la app ya la tienen en los dos locales:

| Plural | Dónde aparece |
|---|---|
| `search_matches` | Contador de coincidencias de la búsqueda |
| `status_words` | Contador de palabras en la barra de estado |
| `status_chars` | Contador de caracteres en la barra de estado |
| `status_lines` | Contador de líneas en la barra de estado |

> La herramienta `lint` avisa cuando un locale traducido omite `many`. El inglés
> (base) usa solo `one`/`other`, que es lo correcto para el idioma.

## Acceso a los strings en Compose

- Compose usa `LocalResources.current` para acceder a los strings — solo él
  invalida en un cambio de configuración, porque se recompone cuando cambia el
  locale.
- `LocalContext.getString()` **no invalida** en un cambio de configuración (usa el
  contexto de la Activity actual), y el lint falla el build (`abortOnError = true`)
  si se usa dentro de composables.

> Ejemplo en el código: `EditorScreen` guarda `val resources = LocalResources.current`
> y monta los mensajes a partir de él, justamente para que un cambio de idioma se
> refleje en los mensajes.

## Convención de nomenclatura

- Las claves de string son **iguales en los tres archivos** — los tres
  `strings.xml` tienen exactamente el mismo conjunto de recursos, y lo mismo vale
  para `tutorial.xml`, `privacy.xml` y `changelog.xml`.
- Solo cambia el valor textual. Algunos valores son deliberadamente iguales en los
  tres locales: el nombre de la app y los nombres de los propios idiomas.
- Los strings nuevos deben añadirse a los tres locales simultáneamente — y, en los
  casos de tutorial, privacidad y notas de versión, al archivo correspondiente en
  los tres locales, no solo a `strings.xml`.
