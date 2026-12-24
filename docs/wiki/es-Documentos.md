[[Português|Documentos]] · [[English|en-Documentos]] · [[Español|es-Documentos]]

# Creación, Apertura, Edición y Guardado de Documentos

## Concepto: el URI del documento es la fuente de la verdad

Ningún documento se copia dentro de la app. El `Uri` del documento (obtenido del
selector del sistema) es la única fuente de la verdad. Todas las operaciones de
lectura/escritura pasan por el `ContentResolver`:

- **Lectura:** `contentResolver.openInputStream(uri)`
- **Escritura:** `contentResolver.openOutputStream(uri, "wt")`

El modo `"wt"` trunca: guardar un documento más corto no deja la cola del
contenido anterior.

## Apertura de un documento

1. El usuario elige **Abrir** — el botón "Abrir archivo" de la pantalla inicial,
   el elemento "Abrir" del menú del editor, un archivo reciente (en la pantalla
   inicial o en el cajón del editor) — o recibe un archivo de otra app.
2. Se llama a `openDocument(uri)`.
3. La app toma el permiso persistente del URI (si está disponible).
4. La app consulta los metadatos del archivo (`DISPLAY_NAME`, `SIZE`) vía
   `ContentResolver.query`.
5. Si el tamaño informado (cuando está disponible) supera el límite, aborta con
   un mensaje de error.
6. El documento se lee vía `DocumentCodec.read(stream)`.
7. Si la lectura falla, muestra "No se pudo abrir el archivo." y elimina la
   entrada de la lista de recientes (si corresponde).
8. El contenido decodificado sustituye el búfer del editor, `documentId` se
   incrementa (lo que hace que el búfer del editor se sustituya — ver
   [Arquitectura](es-Arquitectura)), y la entrada se registra en recientes (se
   mueve al frente, sin duplicar).

## Edición

- El texto del editor es un `TextFieldState` (Compose). Toda edición hecha en el
  campo (escribir, pegar, deshacer, rehacer, reemplazo) fluye de vuelta al
  ViewModel vía `snapshotFlow`.
- `isDirty` es una comparación: `text != savedText`. Volver al contenido guardado
  limpia el aviso de cambios sin guardar.

## Guardado

### Guardar (mismo archivo)

`viewModel.save()`:

- Si no hay documento abierto (`currentUri == null`) → devuelve `false`; quien
  llama abre el selector de creación de archivo.
- Si el documento se abrió con una codificación desconocida → envía el mensaje
  "Este archivo no se puede sobrescribir. Elige dónde guardar la copia en UTF-8."
  y devuelve `false`; quien llama abre el selector.
- En caso contrario, escribe en el URI del documento (manteniendo la codificación
  de origen) y confirma que el contenido coincidió.

### Guardar como (archivo nuevo)

Se abre el selector de creación de archivo; el URI elegido se pasa a
`viewModel.saveAs(uri)`. El documento se graba **siempre** en UTF-8 (aunque el
original tuviera otra codificación). El nuevo URI pasa a ser el documento actual.

### Sobrescritura

Al guardar, el archivo de origen se **sobrescribe** (contiene la nueva versión).
No existe historial de versiones.

## Flujo de "Guardar" con un documento sin URI

Acción "Guardar" cuando no hay URI → abre el selector de creación de archivo.

## Apertura de archivos recibidos de otras apps

La app acepta intents `ACTION_VIEW` / `ACTION_EDIT` con `data scheme="content"`
y MIME `text/*`, además de algunos tipos genéricos (`application/json`,
`application/xml`, `application/javascript`). Esos archivos se abren
automáticamente en el editor (con la misma protección de cambios sin guardar).
