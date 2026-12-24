[[Português|LimitesEscrita]] · [[English|en-LimitesEscrita]] · [[Español|es-LimitesEscrita]]

# Limitaciones de Lectura y Escritura

## Lectura

### Confirmado por el código

1. **Tamaño máximo de 5 MiB** — aplicado vía `DocumentCodec.read(stream, limit)`.
   - Si el proveedor informa un tamaño > 5 MiB, el archivo se rechaza antes de la lectura.
   - Si el proveedor no informa tamaño, el límite se aplica durante la lectura del stream.
   - Los archivos exactamente en el límite se leen; un byte más se rechaza.

2. **Comprobación de tamaño antes de leer** — `openDocument()` consulta
   `OpenableColumns.SIZE` en el proveedor antes de abrir el stream.

3. **Fallo de lectura** — si `openInputStream(uri)` devuelve `null` o lanza
   una excepción, `readDocument()` devuelve `null`, la app muestra
   `error_open_failed` ("No se pudo abrir el archivo.") y elimina la entrada de
   recientes.

4. **Los recientes persisten para archivos ilegibles por tamaño** — si es `TooLarge`,
   la entrada **no** se elimina de recientes (el archivo está intacto).

### No confirmadas

- Ningún límite de número de documentos abiertos.
- Ninguna especificación de tasa de error del proveedor.

## Escritura

### Confirmado por el código

1. **Modo de escritura `"wt"`** — `openOutputStream(uri, "wt")` trunca el archivo
   antes de escribir. El modo `"w"` no sería distinto en Android
   (`MODE_WRITE_ONLY | MODE_CREATE | MODE_TRUNCATE`).

2. **Comprobación posterior a la escritura** — `DocumentWriter.write()` escribe y después lee el
   archivo de vuelta para compararlo con el contenido esperado. Si no coincide:
   - Proveedor sin espacio → fallo.
   - Proveedor que descarta la cola → fallo.
   - Proveedor que rechaza la lectura de vuelta → éxito (la escritura puede haber salido bien).

3. **Fallo sin copia de seguridad** — si la app no consigue abrir el URI para escritura, la
   operación falla de inmediato. No existe guardado en un archivo temporal
   ni reemplazo atómico vía SAF.

4. **UTF-8 como fallback** — "Guardar como" escribe siempre en UTF-8, independientemente de la
   codificación original.

5. **Intento de persistencia de la concesión** — `takePersistableUriPermission` se
   llama como mejor esfuerzo (`runCatching`). Si el proveedor no soporta concesiones
   persistentes, lanza una excepción que se ignora en silencio.

### No confirmadas

- Ningún límite de tamaño para escritura (escritura ilimitada por el SAF).
- Ninguna política de reintento automático ante fallos de red/proveedor.
- Ninguna compresión de salida.

## Casos especiales

### Archivo más grande de lo que se puede leer, pero menor que 5 MiB

- Se lee con éxito (el límite es 5 MiB).

### Archivo mayor que 5 MiB

- Se rechaza al abrir.
- ¿No entra en recientes? No — no entra porque no abre.

### Archivo con tamaño informado incorrecto

- La app no confía en el tamaño informado. Aplica el límite durante el `read()`.

### Archivo que no permite la lectura de vuelta tras la escritura

- `DocumentWriter.contentMatches` devuelve `true` si `readBytes()` falla o
  devuelve `null` (la escritura ya ocurrió; informar de un error sería peor).
