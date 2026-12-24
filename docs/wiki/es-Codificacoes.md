[[Português|Codificacoes]] · [[English|en-Codificacoes]] · [[Español|es-Codificacoes]]

# Codificaciones de Texto y Reglas de Identificación

## Codificaciones soportadas

La app identifica y manipula las siguientes codificaciones:

| Codificación | Charset | BOM | Cómo llega a la app | Cómo sale |
|---|---|---|---|---|
| **UTF-8** | StandardCharsets.UTF_8 | Opcional (0xEF 0xBB 0xBF) | Se detecta automáticamente | Si ya era UTF-8 se mantiene; si era otra codificación y el usuario elige "Guardar como", se escribe en UTF-8 |
| **UTF-8 con BOM** | StandardCharsets.UTF_8 | Obligatorio (3 bytes) | Se detecta por el BOM | Mantiene el BOM al escribir |
| **UTF-16 LE** | StandardCharsets.UTF_16LE | Opcional (2 bytes: 0xFF 0xFE) | Se detecta por el BOM | Mantiene el BOM al escribir |
| **UTF-16 BE** | StandardCharsets.UTF_16BE | Opcional (2 bytes: 0xFE 0xFF) | Se detecta por el BOM | Mantiene el BOM al escribir |

## Cómo funciona la detección

1. **Detección de BOM** (`DocumentCodec.detectBom`): comprueba los primeros bytes
   del archivo.
   - `0xEF 0xBB 0xBF` → BOM de UTF-8 (3 bytes)
   - `0xFF 0xFE` → UTF-16 LE (2 bytes)
   - `0xFE 0xFF` → UTF-16 BE (2 bytes)

2. **Sin BOM** → La app intenta decodificar en UTF-8 estricto (`decodeStrict`):
   - Si funciona → UTF-8 (con o sin BOM, según lo que hubiera).
   - Si falla → decodifica con la asignación Windows-1252 sobre ISO-8859-1
     (`decodeLegacy`) y el resultado es `DocumentRead.UnknownEncoding`.

3. `decodeLegacy` es total — asigna los 256 valores de byte, sin producir
   U+FFFD — así que el camino sin BOM siempre termina en `Supported` (UTF-8) o en
   `UnknownEncoding`. Nunca hay un tercer caso.

## Archivos heredados (Windows-1252, ISO-8859-1)

- Cuando la app encuentra bytes que no forman una secuencia UTF-8 válida y no hay BOM,
  usa una asignación manual de Windows-1252 sobre ISO-8859-1 (`WINDOWS_1252_HIGH`).
- Esa asignación cubre las posiciones `0x80`-`0x9F`, donde ISO-8859-1 tiene controles
  C1 y Windows-1252 tiene caracteres imprimibles (signo del euro €, comillas
  curvas, guiones, arrobas, etc.).
- Si el archivo tiene BOM, se mantiene la codificación de origen.
- Si el archivo **no** tiene BOM y no es UTF-8, se abre como
  `UnknownEncoding` — **"solo lectura"**.

## Guardar con una codificación distinta

- **Guardar en el sitio** (`save()`): solo funciona cuando la codificación es conocida —
  esto es, `DocumentRead.Supported`, que es lo que se convierte en `EditorState.encoding`. En
  `UnknownEncoding` el estado guarda `encoding = null`, así que `save()` envía el
  mensaje "Este archivo no se puede sobrescribir…" y devuelve `false`, y quien llama
  abre el selector de creación de archivos.
- **Guardar como** (`saveAs()`): **siempre** escribe el archivo en UTF-8. El contenido
  decodificado (aunque venga de una codificación heredada) se convierte a UTF-8.

## Limitaciones de detección

- Las codificaciones legacy de un solo byte con "adivinación" (CP437, Latin-1 puro,
  etc.) no están soportadas — sin BOM, se asume UTF-8 o Windows-1252+ISO-8859-1.
- El legacy de Delphi / Kylix (`CP437`, `CP850`) no tiene soporte.
- Los documentos que empiezan con bytes aleatorios (sin BOM) pueden abrirse como
  UnknownEncoding si la lectura UTF-8 estricta falla.

## Detectar la codificación una vez abierto el archivo

- No hay un indicador visual dedicado a la codificación en la interfaz.
- Cuando un archivo se abre en `UnknownEncoding`, la app muestra el mensaje
  "Codificación de texto no reconocida. El archivo se abrió, pero solo puede guardarse como
  una nueva copia en UTF-8." al abrir, y "Este archivo no se puede sobrescribir. Elige dónde
  guardar la copia en UTF-8." al intentar guardar.
- La codificación del documento actual vive en el estado interno (`EditorState.encoding`),
  pero no se renderiza como un elemento de UI aparte.
