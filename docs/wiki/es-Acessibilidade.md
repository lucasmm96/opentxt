[[Português|Acessibilidade]] · [[English|en-Acessibilidade]] · [[Español|es-Acessibilidade]]

# Accesibilidad

## Estado actual

La app **no tiene una capa de accesibilidad propia**: lo que existe es lo que
Jetpack Compose + Material 3 ofrecen por defecto, más algunas decisiones
puntuales en las pantallas nuevas — rótulos de icono, un rol de semántica en
Ajustes e iconos decorativos marcados como tales. No hay `semantics { }`
personalizado, `liveRegion`, `stateDescription`, `heading()` ni pruebas
automatizadas de accesibilidad.

### Lo que funciona (vía Compose/Material 3)

- **Objetivos táctiles** — los botones `IconButton` tienen un tamaño mínimo
  accesible (48dp mínimo por especificación Material).
- **Contraste** — Material 3 garantiza contraste accesible en temas
  claro/oscuro y dinámicos.
- **Semántica** — Composables como `Text`, `IconButton`, `AlertDialog` tienen
  semántica nativa para TalkBack/lectores de pantalla.
- **Content descriptions** — todo `IconButton` que no tiene texto al lado tiene
  `contentDescription`: "Atrás" (`action_back`), "Deshacer", "Rehacer",
  "Guardar", "Buscar", "Más opciones", "Ajustes" (`settings_title`) y "Quitar de
  la lista" (`recents_remove`). Los iconos que acompañan texto ya visible — los
  de los botones de la pantalla inicial, los `leadingIcon` de los ítems de menú,
  el icono de cada página del tutorial — usan `contentDescription = null`, que es
  lo correcto: repetir el rótulo haría que TalkBack leyera todo dos veces.
- **Rótulos de formulario** — los campos de búsqueda y reemplazo usan `label`
  (rótulo persistente de Material), y no solo el placeholder.
- **Rol de semántica en Ajustes** — las filas de tema y de idioma usan
  `Modifier.selectable(role = Role.RadioButton)` con `RadioButton(onClick = null)`,
  de modo que TalkBack anuncia rol, rótulo y estado seleccionado en un único
  nodo.
- **Navegación por tecla** — foco estándar vía Tab/Flechas en los controles, y el
  editor responde a `Ctrl+Z` / `Ctrl+Shift+Z` / `Ctrl+Y`, capturados en
  `onPreviewKeyEvent` antes de que actúe el campo de texto.
- **Skippable content** — ningún contenido decorativo impide la navegación.
- **RTL** — el manifest declara `supportsRtl="true"` y los iconos direccionales
  usan las variantes `AutoMirrored` (atrás, deshacer, rehacer, nuevo documento).
  Ninguno de los tres idiomas incluidos es RTL, así que esto no se ejercita hoy.

### Pantalla inicial (`ui/start/StartScreen.kt`)

- El botón de ajustes es un `IconButton` con `contentDescription` de
  `settings_title`; los dos botones principales ("Nuevo documento", "Abrir
  archivo") tienen texto visible e icono decorativo.
- Es la raíz de la pila de navegación, así que **no tiene botón de atrás**: el
  atrás del sistema cierra la Activity (`BackHandler(enabled = stack.size > 1)`
  en `ui/OpentxtApp.kt`).
- Los recientes usan `RecentFileRow`, compartido con el cajón del editor: la
  fila en sí es `Modifier.clickable` **sin `role`**, y el botón de quitar es un
  `IconButton` con `contentDescription`. Por ser clicable, forma nodo propio y no
  lo absorbe la fila — sigue siendo un objetivo separado.

### Ajustes (`ui/settings/SettingsScreen.kt`)

- Botón de atrás rotulado (`action_back`).
- Las filas de tema y de idioma son el **único lugar de la app con rol de
  semántica explícito** (ver arriba).
- Las tres filas de acción — Cómo usar, Política de privacidad, Novedades — son
  `ListItem` con `Modifier.clickable` y **sin `role`**: TalkBack las anuncia
  como texto clicable, no como botón. Es una inconsistencia respecto a las filas
  de radio justo encima, que exponen rol.
- Cambiar el idioma llama a `Activity.recreate()`, que es lo que aplica el
  locale. El efecto secundario es que **se pierde la posición de foco de
  TalkBack**: quien navega por lector de pantalla vuelve al principio de la
  pantalla después del cambio.

### Tutorial de primera ejecución (`ui/tutorial/TutorialScreen.kt`)

- **Sin `TopAppBar`**: no hay título ni botón de atrás visible. Las salidas son
  "Omitir", el botón final ("Empezar") y el atrás del sistema
  (`BackHandler { onDone() }`), que marca el tutorial como visto igual que las
  otras.
- Las páginas son un `HorizontalPager`: el contenido es desplazable, así que se
  puede avanzar por gesto, y el botón "Siguiente" recorre la misma secuencia.
- **El indicador de páginas es el punto débil.** Son `Box` con `background` y
  `size` y nada más: no existe "página 2 de 7" ni siquiera un nodo para que
  TalkBack enfoque. La distinción entre activo e inactivo es color (`primary`
  contra `outlineVariant`) **y** tamaño (10dp contra 8dp), así que no depende
  solo del color — pero la diferencia de tamaño es de 2dp.
- El icono de cada página es decorativo (`contentDescription = null`), correcto
  porque título y cuerpo vienen como texto.

### Novedades (`ui/changelog/ChangelogScreen.kt`)

- Botón de atrás rotulado.
- La marca de la versión instalada es un `Text` (`changelog_current`), no solo
  color: no depende del color para ser percibida.
- Las tarjetas son `Surface` con textos; nada es clicable, así que no hay nada
  más allá del contenido que anunciar.

### Política de privacidad (`ui/privacy/PrivacyScreen.kt`)

- Botón de atrás rotulado.
- Los bloques son `Text` y `Surface` con texto; los ítems de lista llevan un
  "•  " literal al principio del texto, no un icono ni color.
- El botón de abrir en el navegador es un `TextButton` con rótulo, y la URL
  también aparece como texto.

### Editor (`ui/EditorScreen.kt`)

- Barra superior: Deshacer, Rehacer, Guardar, Buscar y Más opciones, todos
  rotulados. Deshacer y rehacer quedan `enabled = false` cuando no hay
  historial, y Compose anuncia "desactivado".
- **El selector de tema del menú de overflow es peor que el de Ajustes.** El
  tema activo se marca solo con un
  `Icon(Icons.Filled.Check, contentDescription = null)`; `DropdownMenuItem` no
  expone estado de selección y el icono no aporta texto, así que quien usa lector
  de pantalla no descubre qué tema está activo. En Ajustes el mismo estado se
  expone correctamente como `Role.RadioButton` + `selected`.
- Los contadores (palabras, caracteres, líneas) son `Text` simple con
  `pluralStringResource`. No tienen `accessibilityLiveRegion` configurado, así
  que puede que TalkBack no los anuncie automáticamente al cambiar.
- El placeholder ("Empieza a escribir…") es un `Text` hermano del
  `BasicTextField` dentro del mismo `Box`, sin `clearAndSetSemantics` ni
  `invisibleToUser`: expone un nodo de semántica propio, al lado del campo.
- El diálogo de cambios sin guardar es un `AlertDialog` de Material 3, con
  semántica de diálogo modal nativa y botones rotulados ("Guardar", "Descartar",
  "Cancelar").
- El botón de cerrar el cajón de recientes usa la flecha de atrás y el rótulo
  `action_back` ("Atrás"), aunque la acción sea cerrar el cajón.

### Lo que **no** está implementado

- **Descripciones detalladas** de elementos complejos (p. ej., el editor de
  texto).
- **Live regions** para anuncio de cambios (contadores, snackbar).
- **`stateDescription`** para estados que hoy solo existen visualmente — el
  indicador de páginas del tutorial y el tema activo en el menú del editor.
- **Ordering de foco** personalizado.
- **Pruebas de accesibilidad** automatizadas (Robolectric/Espresso con
  `AccessibilityNodeInfo`); no existe el source set `androidTest`.

### Limitaciones conocidas

- El editor (`BasicTextField`) es monoespaciado y sin formato; no hay soporte de
  texto enriquecido ni anuncio de selección/posición del cursor.
- La búsqueda/reemplazo no anuncia el número de coincidencias encontradas — el
  texto existe en la pantalla, pero no es `liveRegion`.
- El tutorial no expone en qué página está el usuario a quien usa lector de
  pantalla.
- Cambiar el idioma reinicia la Activity y, con ella, la posición de foco de
  TalkBack.
- Los temas dinámicos (Material You) pueden afectar el contraste si el fondo de
  pantalla del usuario genera una paleta con bajo contraste (fuera del control de
  la app).

## Verificación recomendada

Al probar manualmente:

1. Activa **TalkBack** (Ajustes > Accesibilidad > TalkBack).
2. **Pantalla inicial**: los dos botones y el icono de ajustes; abre un reciente
   y quita un reciente (el botón de quitar es un objetivo separado).
3. **Ajustes**: recorre las filas de tema e idioma y comprueba que cada una se
   lee con rol de opción y estado seleccionado; después cambia el idioma y
   observa dónde cae el foco tras el reinicio de la Activity.
4. **Tutorial**: ciérralo por "Omitir", por el botón final y por atrás. Comprueba
   qué lee TalkBack en el indicador de páginas — hoy, nada.
5. **Editor**: barra superior, menú de overflow (en especial si se puede saber
   qué tema está activo), búsqueda/reemplazo y diálogo de cambios sin guardar.
6. Escribe en el editor — TalkBack debería anunciar los caracteres escritos
   (comportamiento estándar del `BasicTextField`).

> No hay pruebas automatizadas de accesibilidad en el proyecto actual.
