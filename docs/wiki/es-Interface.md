[[Português|Interface]] · [[English|en-Interface]] · [[Español|es-Interface]]

# Interfaz y navegación

## Visión general

La app está organizada en seis pantallas. No hay biblioteca de navegación:
`OpentxtApp` mantiene una lista simple de pantallas, donde avanzar añade al final
y volver quita el último elemento.

| Pantalla | Cómo se llega |
|---|---|
| **Inicio** | Pantalla inicial de la app |
| **Editor** | "Nuevo documento", "Abrir archivo", un archivo reciente, o un archivo enviado por otra app |
| **Ajustes** | Icono de engranaje en la barra superior de Inicio |
| **Cómo usar** (tutorial) | Primera ejecución, o Ajustes ▸ Cómo usar |
| **Novedades** | Ajustes ▸ Novedades |
| **Política de Privacidad** | Menú **⋮** del editor, o Ajustes ▸ Política de privacidad |

```
Inicio ──▶ Editor ──▶ Política de Privacidad
  │
  ├──▶ Ajustes ──┬──▶ Cómo usar (tutorial)
  │              ├──▶ Política de Privacidad
  │              └──▶ Novedades
  │
  └──▶ Tutorial (solo en la primera ejecución)
```

La pantalla inicial es **Inicio**, salvo en dos casos, en los que la app se abre
directamente en el **Editor**: cuando un archivo fue enviado por otra app y
cuando hay un documento restaurado después de que el proceso se cerrara. Un
archivo enviado por otra app mientras hay otra pantalla abierta apila el Editor
encima de ella.

El tutorial solo se apila cuando la pila contiene exactamente la pantalla Inicio
— una app abierta desde otra app no se ve interrumpida por él.

## Pila de pantallas y el botón Volver

La pila se guarda por las claves de las pantallas, así que sobrevive al cierre
del proceso: la sesión vuelve en la misma pantalla en la que estaba.

| Pantalla | Qué hace Volver |
|---|---|
| **Inicio** | Sale de la app (la pantalla inicial no tiene tratamiento propio de Volver) |
| **Editor** | Cierra el documento — con el diálogo de cambios sin guardar, si lo hay — y vuelve a la pantalla anterior. Si el Editor es la única pantalla (app abierta desde otra app), sale de la app |
| **Ajustes** | Vuelve a la pantalla anterior (lo mismo que la flecha ← de la barra) |
| **Política de Privacidad** | Vuelve a la pantalla anterior |
| **Novedades** | Vuelve a la pantalla anterior |
| **Cómo usar** | Termina el tutorial y lo marca como visto |

> Cerrar el documento con Volver no es lo mismo que solo salir de la pantalla:
> el Editor limpia el contenido antes de volver, para que la pantalla inicial
> nunca aparezca por debajo de un documento con cambios pendientes.

## Pantalla inicial

```
┌──────────────────────────────────────────┐
│ opentxt                              ⚙  │ ← barra superior
├──────────────────────────────────────────┤
│ ┌──────────────────────────────────────┐ │
│ │           Nuevo documento            │ │
│ └──────────────────────────────────────┘ │
│ ┌──────────────────────────────────────┐ │
│ │            Abrir archivo             │ │
│ └──────────────────────────────────────┘ │
│                                          │
│ Archivos recientes                       │
│   informe.txt                            │
│   hace 5 minutos                     ✕   │
│   notas.md                               │
│   hace 2 días                        ✕   │
└──────────────────────────────────────────┘
```

| Elemento | Acción |
|---|---|
| **opentxt** | Nombre de la app, sin función |
| **⚙** | Abre los Ajustes |
| **Nuevo documento** | Crea un documento en blanco y abre el Editor |
| **Abrir archivo** | Abre el selector de archivos del sistema, restringido a `text/*` |
| **Archivos recientes** | Lista de hasta 10 archivos; tocar uno lo abre en el Editor |
| **✕** | Quita el archivo de la lista de recientes (no borra el archivo) |

Cuando la lista está vacía, su lugar muestra "No hay archivos recientes". La
lista se filtra antes de aparecer: las entradas cuyo archivo se borró o se movió,
o cuyo permiso caducó, no se muestran.

La pantalla inicial solo se muestra con el documento vacío, así que ninguna de
estas acciones necesita el aviso de cambios sin guardar.

## Editor

```
┌─────────────────────────────────────────────────┐
│ nombre-de-archivo.txt •     ↶  ↷  💾  🔍  ⋮     │ ← barra superior
├─────────────────────────────────────────────────┤
│                                                 │
│              ÁREA DE EDICIÓN                    │ ← texto monoespaciado
│                                                 │
├─────────────────────────────────────────────────┤
│ 12 palabras   48 caracteres   3 líneas          │ ← barra de estado
└─────────────────────────────────────────────────┘
```

La barra superior **no** tiene icono de menú lateral ni flecha de volver: el
documento se cierra con el botón/gesto Volver del sistema.

| Elemento | Acción |
|---|---|
| **Título** | Nombre del archivo, o "Sin título" cuando todavía no se ha guardado. Un **•** al final indica cambios sin guardar |
| **↶** (deshacer) | Deshace la última edición; queda deshabilitado cuando no hay nada que deshacer |
| **↷** (rehacer) | Rehace la última edición deshecha; queda deshabilitado cuando no hay nada que rehacer |
| **💾** (guardar) | Guarda el documento actual. Sin archivo todavía, abre el selector del sistema para elegir dónde crearlo |
| **🔍** (buscar) | Abre la hoja de buscar y reemplazar |
| **⋮** (más) | Abre el único menú del editor |

El menú **⋮** contiene, de arriba abajo:

| Ítem | Acción |
|---|---|
| **Archivos recientes** | Abre el cajón de recientes |
| **Nuevo** | Crea un documento en blanco |
| **Abrir** | Abre el selector de archivos del sistema |
| **Claro** / **Oscuro** / **Seguir el sistema** | Elige el tema; un ✓ marca el tema activo |
| **Política de privacidad** | Abre la política de privacidad dentro de la app |

Cuando el documento está vacío, el área de edición muestra el texto de apoyo
"Empieza a escribir…".

### Barra de estado (inferior)

Muestra en tiempo real:

- **Palabras** — contadas en cada pulsación
- **Caracteres** — recuento total de caracteres
- **Líneas** — número de líneas (`\n`)

Los contadores usan pluralización (singular/plural) en todos los idiomas
admitidos.

## Buscar y reemplazar

Se abre como una hoja inferior (bottom sheet), sobre el editor:

| Elemento | Acción |
|---|---|
| **Buscar** | Texto que se quiere localizar |
| **Reemplazar por** | Texto que entra en su lugar |
| **Distinguir mayúsculas y minúsculas** | Cuando está desmarcado, la búsqueda ignora las mayúsculas |
| Contador | Muestra "Escribe algo para buscar", "Sin coincidencias" o el número de coincidencias encontradas |
| **Reemplazar todo** | Reemplaza todas las coincidencias de una vez; queda deshabilitado mientras no haya ninguna |

El reemplazo entra en el mismo historial de edición que el texto escrito, así que
puede deshacerse con Deshacer o `Ctrl+Z`.

## Cajón de archivos recientes

Se abre con el menú **⋮** del editor. Es un cajón lateral con una flecha ← y el
título "Archivos recientes", la misma lista de hasta 10 archivos de la pantalla
inicial y la **✕** para quitar una entrada. Cuando no hay ningún archivo, muestra
"No hay archivos recientes".

Como en la pantalla inicial, la lista se filtra al abrirse. Tocar un archivo pasa
por el mismo aviso de cambios sin guardar que cualquier otra forma de abrir un
documento.

## Diálogo de cambios sin guardar

Aparece al crear un documento, abrir otro archivo, abrir un reciente, recibir un
archivo de otra app o cerrar el documento mientras hay cambios pendientes.

| Botón | Acción |
|---|---|
| **Guardar** | Guarda y solo entonces ejecuta la acción que estaba esperando |
| **Cancelar** | Cierra el diálogo y no hace nada más |
| **Descartar** | Descarta los cambios y ejecuta la acción |

> Si el documento todavía no tiene archivo, "Guardar" abre el selector del
> sistema para elegir dónde crearlo; la acción pendiente solo se retoma después
> de que termina la escritura. Si el usuario abandona el selector, la acción
> pendiente se descarta. Si la escritura falla, aparece un mensaje con la opción "Guardar como".

## Ajustes

Se abren con el ⚙ de la pantalla inicial. Tienen una flecha ← para volver.

| Sección | Contenido |
|---|---|
| **Tema** | Claro, Oscuro o Seguir el sistema |
| **Idioma** | Seguir el sistema, Português (Brasil), Español o English |
| **Cómo usar** | Abre el tutorial |
| **Política de privacidad** | Abre la política de privacidad dentro de la app |
| **Novedades** | Abre las notas de versión |
| **Acerca de** | Nombre de la app, "Versión X" (la versión instalada, leída del sistema) y el contacto |

El idioma elegido vale solo para la app y es independiente del idioma del
dispositivo. Como el idioma se aplica antes de que exista la pantalla, cambiar la
elección reconstruye la Activity para que el cambio aparezca. Los nombres de los
idiomas se escriben siempre en su propio idioma, para que quien eligió el
equivocado pueda reconocer el camino de vuelta.

## Cómo usar (tutorial)

Siete páginas deslizables, una por tema: bienvenida, crear y abrir, editar,
buscar y reemplazar, archivos recientes, tema e idioma, y privacidad. Cada página
tiene un icono, un título y un texto.

En la parte de abajo hay un indicador de páginas y un botón: **Siguiente** hasta
la última página y **Empezar** en ella. El botón **Omitir** aparece en todas las
páginas menos en la última, donde "Empezar" ya termina el tutorial.

El tutorial aparece una única vez, en la primera ejecución. Llegar al final,
omitirlo o volver con el botón del sistema dan lo mismo: el tutorial se marca
como visto y no vuelve a aparecer. Puede revisarse en cualquier momento en
Ajustes ▸ Cómo usar.

## Novedades

Se abren en Ajustes ▸ Novedades. Tienen una flecha ← para volver.

Cada versión publicada aparece en una tarjeta, de la más reciente a la más
antigua, con la lista de novedades destacadas de esa versión. La versión
instalada en el dispositivo recibe la etiqueta "Versión actual".

## Política de Privacidad

Se abre con el menú **⋮** del editor o en Ajustes ▸ Política de privacidad. Tiene
una flecha ← para volver.

El texto se lee de los propios recursos de la app — por lo tanto aparece en el
idioma elegido y no depende de la red. La pantalla trae, en este orden:

- los datos de identificación del documento (app, paquete, responsable, fecha de
  vigencia);
- un resumen destacado, en forma de viñetas;
- las secciones numeradas de la política, con subtítulos, viñetas y un destacado;
- el botón "Abrir la versión oficial en el navegador", con la dirección justo
  debajo.

La dirección publicada es la versión canónica; la copia dentro de la app es un
espejo mantenido a mano. La única acción de la pantalla que sale de la app es el
toque explícito en ese botón: la app en sí no tiene acceso a la red.

## Tema

El tema puede ser **Claro**, **Oscuro** o **Seguir el sistema**. La elección se
guarda en DataStore y se restaura al reabrir la app, y puede hacerse tanto en el
menú **⋮** del editor como en Ajustes.

A partir de Android 12, la app usa colores dinámicos (Material You) que se
adaptan al fondo de pantalla del usuario. En versiones anteriores, usa la paleta
propia de la app.

## Atajos de teclado (teclado físico)

| Atajo | Acción |
|---|---|
| `Ctrl+Z` | Deshacer |
| `Ctrl+Shift+Z` | Rehacer |
| `Ctrl+Y` | Rehacer |

Los atajos valen en el área de edición y actúan sobre el mismo historial que los
botones ↶ y ↷. El historial se limpia cuando un documento se sustituye por
completo (nuevo documento o archivo abierto), así que `Ctrl+Z` no alcanza el
documento anterior.
