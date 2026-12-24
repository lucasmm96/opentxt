[[Português|SolucaoProblemas]] · [[English|en-SolucaoProblemas]] · [[Español|es-SolucaoProblemas]]

# Solución de Problemas Comunes

## El archivo no abre: "No se pudo abrir el archivo."

### Causas probables

1. **El archivo ya no existe** (eliminado por el usuario u otra app).
2. **Permiso caducado** (recent file con una concesión que murió).
3. **Archivo mayor de 5 MiB** (rechazado automáticamente, pero con su propio
   mensaje `El archivo es demasiado grande para abrirlo. El límite es 5 MB.` — ver
   [Límites de Tamaño](es-LimitesTamanho)).
4. **El proveedor no soporta openInputStream** (error al leer).

### Soluciones

1. Comprueba si el archivo sigue existiendo en el proveedor (otras apps pueden
   abrirlo).
2. Elimina el elemento de la lista de recientes y ábrelo de nuevo con el selector
   de archivos.
3. Si es un archivo grande, abre uno más pequeño o divídelo.
4. Si es un archivo heredado sin BOM, prueba "Guardar como" → UTF-8
   primero.

## No consigo guardar: "No se pudo guardar el archivo" + "Guardar como"

### Causas probables

1. **Documento sin URI** (documento nuevo aún sin guardar).
2. **Codificación no reconocida** (archivo abierto en UnknownEncoding → solo
   Guardar como).
3. **Fallo en la confirmación** (`DocumentWriter` detectó que el proveedor no leyó
   de vuelta los mismos bytes — probablemente sin espacio en disco).

### Soluciones

1. Documento nuevo → Guardar como → elige un lugar.
2. Archivo heredado → Guardar como → escribe en UTF-8 (archivo nuevo).
3. Comprueba el espacio en disco. Si el problema persiste, prueba otro lugar.

## El texto desaparece tras cerrar y reabrir la app

### Causa probable

El documento tiene **más de 100.000 caracteres** y la app no persiste el texto
por encima de ese límite en el `SavedStateHandle` (protección del `Bundle`,
~1 MB).

### Solución

- Si el documento es importante, **"Guardar como"** en un lugar nuevo (eso ya
  persiste el texto).
- O divide el documento en partes más pequeñas.
- Los documentos por debajo de 100.000 caracteres funcionan con normalidad (se
  guardan/restauran vía SavedStateHandle).

## El texto no coincide tras abrir un archivo heredado

### Causa probable

Un archivo sin BOM se abrió en `UnknownEncoding` — el mapeo Windows-1252 sobre
ISO-8859-1 puede no reproducir exactamente los bytes originales. Las cinco
posiciones indefinidas (`0x81`, `0x8D`, `0x8F`, `0x90`, `0x9D`) mantienen el
carácter de control ISO-8859-1.

### Solución

1. Haz un **Guardar como** → escribe en UTF-8.
2. Reabre el nuevo archivo UTF-8 → el texto debería aparecer correcto.
3. Si aún hay caracteres incorrectos, puede que el archivo original usara una
   codificación que la app no soporta (asiática, EBCDIC, etc.).

## Recientes lista archivos que no abren

### Causa probable

El archivo se movió/se eliminó o el permiso de Android caducó.

### Solución

1. Abre el cajón de recientes.
2. La app elimina automáticamente los elementos ilegibles al abrir (poda).
3. Manual: elimina el elemento con el icono ✕.
4. Reabre el archivo con el selector de archivos para generar un nuevo permiso.

## El atajo Ctrl+Z no funciona

### Causa probable

- El foco no está en el editor (está en otro elemento de Compose).
- El editor acaba de abrirse (`clearHistory()` limpia el historial tras una
  sustitución masiva).

### Solución

1. Asegúrate de que el cursor está en el campo de edición.
2. Tras abrir un archivo nuevo, espera unas cuantas operaciones para que el
   historial se vuelva a poblar.

## La app no recuerda el tema tras reiniciar

### Causa probable

Puede que el tema se haya corrompido en el DataStore, o que el usuario lo haya
cambiado en los ajustes de Android.

### Solución

1. Ve a los ajustes de Android > Aplicaciones > OpenTxt > Almacenamiento y borra
   los datos.
2. Reabre la app y elige el tema de nuevo.

## La búsqueda no encuentra nada

### Causa probable

- El término de búsqueda no existe en el documento.
- La sensibilidad a mayúsculas/minúsculas no está configurada como esperaba el
  usuario.

### Solución

1. Comprueba si el término existe en el documento.
2. Marca/desmarca "Distinguir mayúsculas y minúsculas" según haga falta.

## El tema dinámico (Material You) afecta al contraste

### Causa probable

El fondo de pantalla del usuario generó una paleta de colores con bajo contraste
en ciertos componentes.

### Solución

1. Alterna manualmente entre Claro/Oscuro en los ajustes de la app.
2. La app no tiene control sobre la paleta que genera el sistema.

## Eliminé un archivo de la lista de recientes y ahora el acceso ya no funciona

### Causa probable

**Eliminar de la lista de recientes NO revoca la autorización de acceso** de
Android al archivo. Son dos cosas distintas.

### Solución

1. Si necesitas revocar el permiso: en los ajustes de Android > permisos > acceso
   a archivos de OpenTxt, revócalo.
2. Si solo quieres quitarlo de la lista: el icono ✕ del cajón elimina únicamente
   el registro.
3. La app todavía puede leer/escribir el archivo si el permiso de Android sigue
   vigente.

## Aparecen cambios sin guardar incluso después de guardar

### Causa probable

- `isDirty` usa la comparación `text != savedText`. Si el usuario siguió
  escribiendo mientras la escritura estaba en curso, `savedText` se actualizará
  tras la escritura, pero `text` tendrá los nuevos cambios, manteniendo
  `isDirty = true`.

### Solución

1. Escribe de vuelta hasta el contenido guardado (la comparación
   `text != savedText` vuelve a ser falsa y el aviso desaparece).
2. Descarta los cambios con el diálogo (o acepta el aviso si hay cambios nuevos).

## La app consume mucha memoria en documentos grandes

### Causa probable

Un documento grande (> 1 MiB) carga todo el texto como `String` en el editor y en
el ViewModel, multiplicando el uso de memoria.

### Solución

1. Cierra el documento grande y abre uno más pequeño.
2. No hay modo de streaming/paginación — la arquitectura carga todo en memoria.

## No encuentro el archivo después de instalar una actualización

### Causa probable

Las actualizaciones vía Play Console sustituyen los archivos de la app, pero
**no** afectan a los archivos externos (SAF). El acceso a los documentos se
mantiene.

### Solución

Ninguna — los documentos siguen en su lugar original. Solo reinstala si quieres
restablecer las preferencias de la app.

## Otros

- Si el problema es del **emulador** y no de la app — arranque lento,
  `device offline`, `adb devices` vacío, snapshot corrupto — ver
  [Emulador Android para prueba manual](es-Emulador).
- Si la app se cuelga (crash), reinstalarla puede limpiar un DataStore corrupto.
- Si el tema desapareció, comprueba que no esté en "Seguir el sistema".
- Si la app vuelve a pedir permiso para acceder a archivos: ve a Ajustes >
  Aplicaciones > OpenTxt > Permisos > Acceso a archivos y concédelo de nuevo.
