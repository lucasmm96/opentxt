[[Português|Armazenamento]] · [[English|en-Armazenamento]] · [[Español|es-Armazenamento]]

# Almacenamiento Local y Comportamiento de los Proveedores de Documentos

## Arquitectura de almacenamiento

OpenTxt **no almacena** documentos dentro de la app. Todo el ciclo de vida de un
documento ocurre fuera de la app:

```
[Archivo del usuario en dispositivo]    ──[SAF Uri]──>  [OpenTxt]
                                          │            │
                                          │            │
                                  read(InputStream)   write(OutputStream)
```

### Lectura

1. La app recibe un URI vía SAF (`content://...`).
2. `contentResolver.openInputStream(uri)` devuelve un `InputStream`.
3. `DocumentCodec.read(stream)` decodifica los bytes en texto (con autodetección
   de BOM/codificación).
4. El `InputStream` y el `Decoder` se cierran (use { ... }).

### Escritura

1. La app recibe un URI (el actual o uno nuevo vía "Guardar como").
2. `contentResolver.openOutputStream(uri, "wt")` devuelve un `OutputStream` con
   modo **truncate** (`wt`).
3. `DocumentCodec.encode(text, encoding)` serializa el texto en bytes.
4. `DocumentWriter.write(bytes, openOutput, openInput)` escribe, hace flush,
   luego lee de vuelta y compara. Si se confirma, se actualiza `savedText`.
5. `outputStream.flush()`, `outputStream.close()` finaliza.

### El modo `"wt"` es obligatorio

`openOutputStream(uri, "wt")` trunca el archivo antes de escribir. Según el
código (`DocumentWriter`), `"w"` no es mejor: en Android,
`ParcelFileDescriptor.parseMode` mapea tanto `"w"` como `"wt"` a
`MODE_WRITE_ONLY | MODE_CREATE | MODE_TRUNCATE`. Se usa `"wt"` por claridad y
para dejar explícita la intención de truncar — sin truncar, guardar un documento
más corto que el anterior dejaría el tail del contenido antiguo en el archivo.

Lo que queda de mitigación es la confirmación por lectura de vuelta
(`DocumentWriter.write`), que detecta una escritura truncada o parcial.

### Proveedores de documentos

La app funciona con:

- **Almacenamiento interno de Android** (bundles de apps).
- **Tarjeta SD externa** (si está disponible y con SAF).
- **Proveedores de nube** (Google Drive, Dropbox, OneDrive, etc.) que implementen
  Storage Access Framework.
- **Proveedores propietarios** de archivos (.txt, .md, ajustes, etc.).

La app **no funciona** con proveedores que:
- No soporten `FLAG_GRANT_PERSISTABLE_URI_PERMISSION` (los recientes fallan).
- No informen del tamaño de archivo (la app continúa; el límite pasa a aplicarse
  durante la lectura del stream, y un archivo demasiado grande se rechaza con el
  mismo mensaje).
- Rechacen el `MIMETYPE text/*` (pero acepten otros tipos vía intent genérico).

### Flujo de confirmación de escritura

`DocumentWriter.write()` tiene dos fases:

1. **Escritura** — escribe los bytes vía `openOutput().write(bytes); flush()`.
2. **Confirmación** — lee con `openInput().readBytes().contentEquals(expected)`.

Resultados posibles:

| Fase 1 | Fase 2 | Resultado |
|---|---|---|
| Éxito | Éxito | Guardado confirmado. |
| Éxito | Fallo de lectura | Evento `SaveFailed` + snackbar "Guardar como". |
| Fallo de escritura | N/A | Evento `SaveFailed`. |

> Si la lectura de vuelta falla (el proveedor rechaza o el stream se rompe), la
> app aun así considera que la escritura ocurrió — el contenido ya se grabó.
> Informar de un fallo sería peor para el usuario que aceptar que la grabación
> ocurrió, pero puede que el proveedor haya truncado el contenido.

## Copia de seguridad automática

No configurada en el manifiesto:

```
android:allowBackup="false"
```

Esto impide que Android incluya los datos de la app (preferencias, etc.) en las
copias de seguridad de Google Drive/PC cuando el usuario cambia de dispositivo o
reinstala.

> La información guardada es poca y toda local: la preferencia de tema, la lista
> de recientes y el registro de que el tutorial de primer uso ya se vio (en
> DataStore), más el idioma elegido para la interfaz (en `SharedPreferences` — ver
> [Ajustes](es-Preferencias)). El contenido de los documentos **nunca** se copia
> dentro de la app, así que no hay nada que respaldar.

## Transferencia entre dispositivos

No hay soporte. Cuando el usuario cambia de dispositivo:

1. Desinstalar la app elimina todos los permisos y datos locales.
2. Reinstalar y abrir un archivo nuevo con el selector.
3. La lista de recientes, la preferencia de tema, el idioma elegido y el registro
   del tutorial **no se restauran**.

## Consejos para desarrolladores de proveedores

- **El soporte de `FLAG_GRANT_PERSISTABLE_URI_PERMISSION`** es esencial para que
  la lista de recientes funcione tras reiniciar.
- **Consistencia en `readBytes()`** tras la escritura: si el proveedor lo
  soporta, la confirmación de escritura será correcta.
- **No silencies `IOException`** al intentar leer el archivo de vuelta tras la
  grabación — eso enmascara errores reales.
