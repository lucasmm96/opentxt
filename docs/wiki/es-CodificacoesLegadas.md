[[Português|CodificacoesLegadas]] · [[English|en-CodificacoesLegadas]] · [[Español|es-CodificacoesLegadas]]

# Archivos con Codificaciones Heredadas

## Qué son

Los archivos heredados son archivos de texto que **no** usan UTF-8, UTF-16 ni BOM.
Ejemplos comunes:

- Windows-1252 (típico en Windows en idiomas occidentales)
- ISO-8859-1 / Latin-1
- Otras codificaciones single-byte

## Cómo los trata OpenTxt

### Lectura

1. La app intenta detectar el BOM. Sin BOM, intenta UTF-8 estricto.
2. Si el UTF-8 estricto falla, la app usa la asignación **Windows-1252 sobre
   ISO-8859-1** (implementada a mano en `DocumentCodec.decodeLegacy`).
3. El resultado es un `DocumentRead.UnknownEncoding` — el texto se muestra, pero el
   archivo queda marcado como **no sobrescribible en el sitio**.

### ¿Por qué UnknownEncoding?

Sin un BOM no hay forma de saber con certeza cuál era la codificación original.
Adivinar mal corrompería el archivo. La app opta por:
- Mostrar el contenido legible (con la asignación Windows-1252, que cubre los
  casos reales de texto en Windows: €, comillas curvas, guiones, etc.)
- **Prohibir** la escritura en el archivo original
- Exigir "Guardar como" → escribe en UTF-8

### Guardado

- **Guardar** en el archivo original → **no permitido** para UnknownEncoding.
- **Guardar como** → escribe en **UTF-8** (siempre).

La app avisa al usuario en ambos casos:
- Al abrir: "Codificación de texto no reconocida. El archivo se abrió, pero solo puede guardarse como una nueva copia en UTF-8."
- Al intentar Guardar: "Este archivo no se puede sobrescribir. Elige dónde guardar la copia en UTF-8."

### La asignación Windows-1252 utilizada

| Byte | Windows-1252 | ISO-8859-1 (control) | Resultado en la app |
|---|---|---|---|
| 0x80 | € | control C1 | € |
| 0x81 | (indefinido) | control C1 | control C1 (mantenido) |
| 0x82 | ‚ | control C1 | ‚ |
| 0x83 | ƒ | control C1 | ƒ |
| ... | ... | ... | ... |
| 0x91 | ‘ | control C1 | ‘ |
| 0x92 | ’ | control C1 | ’ |
| 0x93 | “ | control C1 | “ |
| 0x94 | ” | control C1 | ” |
| 0x95 | • | control C1 | • |
| 0x96 | – | control C1 | – |
| 0x97 | — | control C1 | — |
| 0x98 | ˜ | control C1 | ˜ |
| 0x99 | ™ | control C1 | ™ |
| 0x9A | š | control C1 | š |
| 0x9B | › | control C1 | › |
| 0x9C | œ | control C1 | œ |
| 0x9D | (indefinido) | control C1 | control C1 (mantenido) |
| 0x9E | ž | control C1 | ž |
| 0x9F | Ÿ | control C1 | Ÿ |

Las cinco posiciones que Windows-1252 deja indefinidas (`0x81`, `0x8D`, `0x8F`,
`0x90`, `0x9D`) mantienen su carácter de control ISO-8859-1 original — esto
preserva el byte para que "Guardar como" pueda reproducir el original sin perder datos.

### Ejemplo práctico

Archivo Windows-1252: `café — “comillas” €` (bytes: `63 61 66 E9 20 97 20 93 63 6F 6D 69 6C 6C 61 73 94 20 80`)

1. La app lee → decodifica como UnknownEncoding → texto mostrado: `café — “comillas” €`
2. El usuario edita y hace **Guardar como** → escribe en UTF-8
3. El archivo resultante ahora es UTF-8 válido

### Limitaciones conocidas

- Los archivos en codificaciones asiáticas (Shift-JIS, GBK, EUC-KR, Big5, etc.)
  sin BOM no se detectan correctamente — se abren como UnknownEncoding y
  muestran caracteres incorrectos.
- Las codificaciones EBCDIC no están soportadas.
- No hay forma de forzar una codificación concreta al abrir (no hay UI para eso).

## Buena práctica

Si trabajas con archivos heredados, usa **Guardar como** para convertirlos
a UTF-8. Después de eso, el archivo será UTF-8 y podrá guardarse en el sitio
con normalidad.
