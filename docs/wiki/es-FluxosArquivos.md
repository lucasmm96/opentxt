[[Português|FluxosArquivos]] · [[English|en-FluxosArquivos]] · [[Español|es-FluxosArquivos]]

# Flujos de Creación y Guardado de Archivos

## Visión general de los flujos

OpenTxt usa el **Storage Access Framework (SAF)** exclusivamente. No hay acceso
directo al sistema de archivos, no hay permisos `READ/WRITE_EXTERNAL_STORAGE`.

### Contratos SAF personalizados

La app usa `PersistableDocumentContracts` — reimplementación de los contratos
nativos `OpenDocument` / `CreateDocument` — que añade
`FLAG_GRANT_PERSISTABLE_URI_PERMISSION`. Eso permite que el permiso de acceso al
archivo sobreviva a la muerte del proceso, esencial para que la lista de archivos
recientes funcione días después.

## Flujo: Nuevo Documento

```mermaid
flowchart TD
    A[El usuario toca Nuevo] --> B{isDirty?}
    B -->|Sí| C[Diálogo: Cambios sin guardar]
    B -->|No| D[newDocument()]
    C -->|Descartar| D
    C -->|Guardar| E[Guarda vía save()/saveAs()]
    E -->|Éxito| D
    C -->|Cancelar| F[Cancelado]
    D --> G[Editor limpio, documentId++]
```

`newDocument()`:
- Limpia `savedText = ""`
- Actualiza el estado: `text = ""`, `currentUri = null`, `displayName = null`,
  `isDirty = false`, `encoding = null`, `documentId++`
- Persiste el estado vacío

## Flujo: Abrir Documento

```mermaid
flowchart TD
    A[El usuario toca Abrir o elige un reciente] --> B[Se abre el selector SAF]
    B --> C{¿URI devuelto?}
    C -->|No| D[Cancelado]
    C -->|Sí| E[takePersistableUriPermission]
    E --> F[queryMetadata: nombre, tamaño]
    F --> G{¿tamaño > límite?}
    G -->|Sí| H[Error: archivo demasiado grande]
    G -->|No| I[DocumentCodec.read(stream)]
    I --> J{¿Lectura ok?}
    J -->|No| K[Error + elimina de recientes]
    J -->|Sí| L{¿codificación soportada?}
    L -->|Sí| M[Estado = Supported]
    L -->|No| N[Estado = UnknownEncoding]
    M --> O[Actualiza estado + recientes]
    N --> O
```

Si la codificación no es soportada (UnknownEncoding), el archivo se abre para
lectura/edición, pero **no se puede guardar en su sitio** — "Guardar como" es
obligatorio.

## Flujo: Guardar (mismo archivo)

```mermaid
flowchart TD
    A[El usuario toca Guardar] --> B{currentUri?}
    B -->|No| C[Abre CreateDocument → saveAs]
    B -->|Sí| D{canOverwriteInPlace?}
    D -->|No| E[Mensaje: guardar como obligatorio → CreateDocument]
    D -->|Sí| F[writeDocument(uri, bytes)]
    F --> G{¿Escritura + lectura de vuelta ok?}
    G -->|No| H[SaveFailed + snackbar con Guardar como]
    G -->|Sí| I[savedText = snapshot]
    I --> J[Actualiza isDirty comparando text vs snapshot]
    J --> K[DocumentSaved event]
```

> El modo `"wt"` en `openOutputStream` trunca antes de escribir.
> `DocumentWriter.write` lee el archivo de vuelta y lo compara byte a byte para
> confirmar que la escritura se hizo correctamente.

## Flujo: Guardar como (archivo nuevo)

```mermaid
flowchart TD
    A[Guardar como o Guardar cuando no hay URI] --> B[Selector CreateDocument]
    B --> C{¿URI devuelto?}
    C -->|No| D[Cancelado → actionAfterSave = null]
    C -->|Sí| E[takePersistablePermission]
    E --> F[writeDocument(uri, bytes en UTF-8)]
    F --> G{¿Éxito?}
    G -->|No| H[SaveFailed + snackbar Guardar como]
    G -->|Sí| I[Adopta el nuevo URI como actual]
    I --> J[Registra en recientes]
    J --> K[DocumentSaved]
```

## Flujo: Recibir archivo de otra app

- `MainActivity` es `singleTask`. Los nuevos intents llegan vía `onNewIntent`.
- El intent se convierte en `IncomingFile(uri, token)` — el `token` se incrementa
  en cada entrega, así que reenviar el mismo archivo cuenta como una nueva
  petición y fuerza la relectura.
- `EditorScreen` observa `incomingFile` y llama a `request(OpenIncoming(uri))`,
  que pasa por la protección de cambios sin guardar.

## Flujo: Protección de cambios sin guardar

Cuando `isDirty == true` y el usuario pide una acción destructiva (Nuevo, Abrir,
Salir, abrir reciente, abrir archivo recibido):

1. `blockedAction` recibe la acción pendiente.
2. Aparece el diálogo de cambios sin guardar.
3. **Guardar** → `actionAfterSave = blockedAction`, intenta `save()`; si falla
   (sin URI o codificación no soportada), abre `CreateDocument`; al completarse
   (`DocumentSaved`), ejecuta `actionAfterSave`.
4. **Descartar** → ejecuta la acción bloqueada de inmediato.
5. **Cancelar** → limpia `blockedAction`, no pasa nada.
