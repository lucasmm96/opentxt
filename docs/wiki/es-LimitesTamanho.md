[[Português|LimitesTamanho]] · [[English|en-LimitesTamanho]] · [[Español|es-LimitesTamanho]]

# Límites de Tamaño de Archivo

## Límite de lectura: 5 MiB

```
const val MAX_DOCUMENT_BYTES = 5 * 1024 * 1024  // 5,242,880 bytes
```

### Dónde se aplica

1. **En `openDocument`** — la app consulta el tamaño vía `OpenableColumns.SIZE` antes
   de leer. Si el proveedor informa un tamaño > 5 MiB, el archivo se rechaza
   de inmediato (sin intentar leerlo).
2. **En `DocumentCodec.read`** — el límite se aplica **durante la lectura del
   stream**, no solo por el tamaño informado. Los proveedores pueden informar un tamaño
   erróneo o ninguno. El codec lee en chunks de 64 KiB y se detiene en cuanto
   el total acumulado supera el límite.

### ¿Por qué 5 MiB?

- El documento entero se convierte en un `String` en el búfer del editor, reflejado en el
  ViewModel y copiado en cada tecla por el recuento de palabras/líneas.
- El pico de memoria es varias veces el tamaño del archivo.
- 5 MiB mantiene ese pico en ~40–60 MB, lo que cabe en el heap de ~128 MB de
  dispositivos de gama baja, y sigue muy por encima de cualquier archivo de texto normal.

### Comportamiento al excederse

- **Tamaño informado por el proveedor > 5 MiB** → mensaje:
  `El archivo es demasiado grande para abrirlo. El límite es 5 MB.`
- **El stream supera 5 MiB durante la lectura** → `DocumentRead.TooLarge` → el mismo
  mensaje.
- La entrada **no** se elimina de la lista de recientes (el archivo sigue
  intacto en el almacenamiento).

## Límite de estado guardado: 100.000 caracteres

```
const val MAX_PERSISTED_CHARS = 100_000
```

### Dónde se aplica

En `EditorViewModel.persist()`, que guarda en `SavedStateHandle` (para sobrevivir
a la muerte del proceso):

- `text` y `savedText` solo se persisten si `length <= 100_000`.
- Si se pasan, se guardan como cadena vacía (se mantienen el URI, el nombre, el dirty flag y la codificación).

### Por qué existe

`SavedStateHandle` usa un `Bundle`, que tiene un límite de ~1 MB en la transacción
Binder. UTF-16 (`String` de Java) = 2 bytes/carácter → 100.000 caracteres ≈ 200 KB, dentro
del límite seguro.

### Consecuencia

- **Rotación de pantalla**: sin impacto — el estado se queda en la memoria del proceso.
- **Muerte del proceso** (Android mata la app en segundo plano): si el documento
  tiene > 100.000 caracteres, el texto **no** se restaura. El URI, el nombre y la
  codificación se restauran, pero el contenido vuelve vacío.
- **Solución prevista**: escribir la copia de trabajo en un archivo de caché
  (aún no implementada).

## Límite de buscar y reemplazar

Sin límite hard-coded — usa un `StringBuilder` con capacidad inicial igual al
tamaño del texto. En documentos muy grandes puede haber presión de memoria
durante el `replaceAll`.

## Resumen de los límites

| Límite | Valor | Dónde |
|---|---|---|
| Tamaño de archivo (lectura) | 5 MiB | `DocumentCodec.MAX_DOCUMENT_BYTES` |
| Caracteres persistidos | 100.000 | `EditorViewModel.MAX_PERSISTED_CHARS` |
| Recientes | 10 elementos | `RecentFilesRepository.MAX_ENTRIES` |
