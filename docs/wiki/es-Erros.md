[[Português|Erros]] · [[English|en-Erros]] · [[Español|es-Erros]]

# Tratamiento de Errores y Situaciones Excepcionales

## Eventos de UI

El ViewModel emite eventos por un `Channel` (no por StateFlow, para no reemitir en cada recomposición). Los eventos:

| Evento | Cuándo | UI |
|---|---|---|
| `UiEvent.Message` | Error o información (ej.: "Archivo abierto: …", "Codificación de texto no reconocida…") | Snackbar |
| `UiEvent.DocumentSaved` | Se escribió un documento correctamente | Ejecuta la acción pendiente (ej.: el "guardar" en espera) |
| `UiEvent.SaveFailed` | Falló la escritura | Snackbar "No se pudo guardar el archivo." con acción "Guardar como" |

## Tratamiento específico

### Fallo al abrir

Mensaje: `No se pudo abrir el archivo.` (`error_open_failed`).

Comportamiento adicional: si el archivo estaba en los recientes, la entrada se elimina.

### Archivo demasiado grande

Mensaje: `El archivo es demasiado grande para abrirlo. El límite es 5 MB.` (`error_file_too_large`).

El archivo no se elimina de los recientes.

### Fallo al guardar (escritura)

Mensaje: `No se pudo guardar el archivo.` (`error_save_failed`).

`DocumentWriter` confirma el contenido leyéndolo de vuelta. Si la lectura de vuelta devuelve bytes **distintos** de los que se escribieron, el evento es `UiEvent.SaveFailed`. Si la propia lectura de vuelta falla (el proveedor rechaza o el stream se rompe), la escritura se considera correcta: ya ocurrió, e informar de un fallo ahí sería peor que no confirmar.

En la respuesta a `SaveFailed`, la app sugiere "Guardar como" — puede que la escritura sí agotara el espacio (el archivo puede estar truncado), y "Guardar como" es la única forma de obtener el contenido en un archivo válido.

### Guardado de un documento en codificación desconocida

Mensaje: `Este archivo no se puede sobrescribir. Elige dónde guardar la copia en UTF-8.` (`msg_save_as_required`). `save()` devuelve `false`; quien llama abre el selector de creación de archivo.

### Abrir un archivo en UnknownEncoding

Mensaje al abrir: `Codificación de texto no reconocida. El archivo se abrió, pero solo puede guardarse como una nueva copia en UTF-8.` (`msg_unknown_encoding`). El documento se abre, se puede editar, pero solo puede guardarse vía "Guardar como".

## Flujo de fallo al guardar cuando hay cambios sin guardar

Cuando el usuario elige "Guardar" en la protección de cambios sin guardar y la escritura falla:

1. Se limpia `actionAfterSave` (`UiEvent.SaveFailed` lo limpia).
2. La snackbar ofrece "Guardar como".
3. Al elegir "Guardar como" se abre el selector; el nuevo URI sustituye al actual.

## Recientes

- **Eliminación manual** — en el cajón, icono ✕ por archivo.
- **Poda automática** — al abrir el cajón, la app comprueba si cada archivo sigue siendo legible (`isReadable`) y elimina los que no lo son. Un archivo eliminado de los recientes por la app **no** revoca el permiso de acceso concedido por el sistema.

## Corrupción de los datos de configuración

Si los datos del DataStore (tema, recientes) están corruptos:

- `ThemeRepository` y `RecentFilesRepository` capturan `IOException` y recurren al valor por defecto (`emptyPreferences()` / lista vacía). La app sigue funcionando, y una escritura posterior lo repara.

## Error de permiso persistente

Se llama a `takePersistableUriPermission` con `runCatching` — si el proveedor no lo soporta, el error se ignora. La app continúa sin el permiso persistente; la lista de recientes puede fallar al reabrir un archivo más tarde, y la poda elimina la entrada.
