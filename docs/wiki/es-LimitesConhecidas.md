[[Português|LimitesConhecidas]] · [[English|en-LimitesConhecidas]] · [[Español|es-LimitesConhecidas]]

# Limitaciones Conocidas

Estas son limitaciones reales y documentadas de la app, basadas en el código:

## 1. Los documentos > 100.000 caracteres no sobreviven a la muerte del proceso

- **Causa**: `Bundle` tiene un límite de ~1 MB. El `String` de Java usa 2 bytes/carácter → 100.000 caracteres ≈ 200 KB (UTF-16). El código deliberadamente no persiste textos por encima de 100.000 caracteres en el `SavedStateHandle` (`MAX_PERSISTED_CHARS = 100_000`).
- **Efecto**: la rotación de pantalla funciona (estado en la memoria del proceso). La muerte del proceso (Android mata la app en segundo plano) pierde el contenido en memoria. El URI, el nombre y la codificación se restauran, pero el texto vuelve vacío.
- **Solución futura (no implementada)**: spill de la copia de trabajo a un archivo de caché.

## 2. Los documentos > 5 MiB no se pueden abrir

- **Causa**: `MAX_DOCUMENT_BYTES = 5 * 1024 * 1024`. El texto entero es un `String` en el editor, reflejado en el ViewModel, copiado en cada tecla por el contador. 5 MiB mantiene el pico de memoria en ~40–60 MB, lo que cabe en dispositivos con ~128 MB de heap.
- **Efecto**: el archivo se rechaza al abrir (mensaje de error). La entrada no se elimina de recientes (el archivo está intacto).
- **Alternativa**: ninguna — no hay streaming ni paginación.

## 3. Las codificaciones sin BOM son de solo lectura

- **Causa**: sin BOM, la app no tiene forma de saber con certeza cuál era la codificación original. Adivinar mal corrompería el archivo.
- **Efecto**: la app lo abre como `UnknownEncoding` y usa la asignación Windows-1252 sobre ISO-8859-1 para mostrar el texto. El usuario puede editar, pero solo puede guardar vía "Guardar como" (siempre UTF-8). El archivo original no se altera.
- **Alternativa**: convertir el archivo a UTF-8 (Guardar como) y reabrirlo.

## 4. La búsqueda es solo literal

- **Causa**: `SearchReplace` no tiene regex, no tiene navegación next/previous match y no resalta las coincidencias en el texto.
- **Efecto**: el usuario puede buscar y reemplazar texto literal, con opción de distinguir mayúsculas y minúsculas. Sin soporte de regex ni navegación de coincidencias.
- **Alternativa**: usar otra herramienta para regex.

## 5. Sin copia de seguridad ni versionado

- **Causa**: la app sobrescribe el archivo original. No hay historial de versiones ni copia de seguridad automática.
- **Efecto**: al guardar, el contenido anterior se pierde.
- **Alternativa**: mantener copias de seguridad a mano (ver la sección 9.2 de la política de privacidad).

## 6. Los recientes dependen de concesiones persistentes

- **Causa**: la app usa `FLAG_GRANT_PERSISTABLE_URI_PERMISSION`. Si el proveedor no lo soporta, el permiso muere con la Activity.
- **Efecto**: los archivos recientes pueden fallar al reabrirse más tarde. El pruning lo detecta y elimina las entradas.
- **Alternativa**: no hay — depende del proveedor.

## 7. Sin sincronización en la nube

- **Causa**: la app no tiene cuenta ni backend propio. La red se usa solo para
  solicitar y mostrar los anuncios de Google AdMob.
- **Efecto**: ninguna sincronización de archivos ni de ajustes entre dispositivos.
- **Alternativa**: no hay.

## 8. Sin soporte para codificaciones asiáticas

- **Causa**: sin BOM, la app solo soporta UTF-8 y Windows-1252/ISO-8859-1. No hay Shift-JIS, GBK, EUC-KR, Big5, EBCDIC, etc.
- **Efecto**: los archivos heredados asiáticos sin BOM se abren como UnknownEncoding con caracteres incorrectos.
- **Alternativa**: guardarlos en UTF-8 en otra herramienta y reabrirlos.

## 9. Recientes limitados a 10 elementos

- **Causa**: `MAX_ENTRIES = 10` en `RecentFilesRepository`.
- **Efecto**: tras 10 archivos, el más antiguo se descarta.

## 10. Sin resaltado de búsqueda

- **Causa**: no hay renderizado de resaltado de coincidencias en el editor.
- **Efecto**: el usuario no ve dónde están las coincidencias en el texto.

## 11. Sin atajos de navegación de coincidencias

- **Causa**: no hay next/previous match.
- **Efecto**: el usuario no puede saltar entre coincidencias.

## 12. Dependencia de proveedores compatibles

- **Causa**: los proveedores SAF que no implementan `FLAG_GRANT_PERSISTABLE_URI_PERMISSION` o que no informan tamaño pueden dar problemas.
- **Efecto**: los recientes pueden fallar; los límites de tamaño pueden no aplicarse antes de la lectura.

## 13. Reflejar el texto en el ViewModel cuesta algo por tecla

- **Causa**: cada cambio en el `TextFieldState` se convierte en `String` y se envía
  al ViewModel (`EditorScreen.kt:140`), para que los contadores y el indicador de
  cambios sin guardar sigan vivos. Las funciones de recuento en sí
  (`countWords`/`countLines`, `EditorViewModel.kt:478-501`) son de una sola pasada
  y no reservan memoria — el coste está en el `toString()` del búfer completo, no
  en el recuento.
- **Efecto**: en documentos de varios megabytes puede haber lag de UI. El código
  documenta esto como un "coste residual".
