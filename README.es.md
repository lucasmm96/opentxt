# OpenTxt

Un editor de texto pequeño, offline y sin complicaciones para Android. Abre archivos
`.txt` y otros archivos de texto plano directamente desde donde estén, usando el
Framework de Acceso al Almacenamiento (SAF) — sin permisos, sin paso de
importación, sin copias en el almacenamiento de la app.

## Qué es OpenTxt

OpenTxt es un editor de texto simple para Android. Te permite crear, abrir,
editar y guardar archivos de texto plano (como `.txt`, `.md`, `.json`, `.xml`,
`.js`, `.html`, y más) directamente desde el almacenamiento de tu dispositivo o
proveedores de almacenamiento en la nube — sin cuentas, sin internet, sin anuncios.

## El problema que resuelve

La mayoría de editores de texto para Android requieren permisos amplios de
almacenamiento, copian tus archivos a sus propias carpetas privadas o necesitan
conexión a internet. OpenTxt se creó para hacer una cosa bien: editar archivos de
texto donde ya están, usando el selector de archivos integrado de Android. Eliges
un archivo, lo editas, lo guardas en el mismo lugar. Nada más.

## Para quién es

- Cualquiera que necesite editar archivos de texto en Android — notas, fragmentos
  de código, archivos de configuración, Markdown, CSV, logs, scripts.
- Personas que prefieren un editor ligero, sin distracciones, que funciona
  offline.
- Usuarios que quieren control total sobre dónde están sus archivos.

## Qué puedes hacer

**Edición**
- Editor full-screen monoespaciado con cuenta en vivo de palabras, caracteres y líneas
- Deshacer / rehacer, incluyendo atajos de teclado físico (`Ctrl+Z` / `Ctrl+Shift+Z` / `Ctrl+Y`)
- Buscar y reemplazar — coincidencia literal, contador en vivo, sensibilidad a mayúsculas opcional
- Tema: claro, oscuro o seguir el sistema — recordado entre lanzamientos

**Archivos**
- Nuevo / Abrir / Guardar / Guardar como, todo a través del selector de archivos del sistema
- Archivos recientes — los últimos diez, en un panel lateral, con marcas de tiempo relativas
- Abre archivos enviados desde otras apps (gestores de archivos, correo, navegadores) vía "Abrir con" / "Editar con"
- Protección contra cambios sin guardar al crear nuevo, abrir, recientes, botón atrás y archivos entrantes
- El contenido del editor sobrevive a rotaciones de pantalla y muerte del proceso

## Primeros pasos

1. Instala la app (desde Google Play o una fuente confiable).
2. Abre la app — verás un editor en blanco.
3. Toca el menú (☰) → **Abrir** para elegir un archivo existente, o **Nuevo** para empezar de cero.
4. Edita tu texto. El pie de página muestra cuenta en vivo de palabras / caracteres / líneas.
5. Toca **Guardar** para escribir en el mismo archivo, o **Guardar como** para elegir nueva ubicación.

Sin cuenta, sin login, sin internet requerido.

## Características principales

| Característica | Detalle |
|---|---|
| **Offline** | Sin permiso de internet declarado |
| **Sin anuncios** | Sin analíticas, sin rastreo, sin reporte de fallos |
| **Permisos** | Ninguno — usa el Storage Access Framework de Android (permisos por archivo) |
| **Almacenamiento** | Los archivos nunca se copian al almacenamiento de la app; las ediciones van directo al origen |
| **Codificaciones** | UTF-8, UTF-8 con BOM, UTF-16 LE/BE (con BOM); archivos legacy se abren solo lectura |
| **Tamaño máx. de archivo** | 5 MiB (aplicado al leer) |
| **Archivos recientes** | Últimos 10, guardados localmente, auto-limpiados si el archivo desaparece |
| **Idiomas** | Portugués (BR), Inglés, Español |
| **minSdk / targetSdk** | 26 / 36 |

## Limitaciones relevantes para el usuario

- **Archivos mayores a 5 MiB** no se pueden abrir.
- **Documentos de más de 100.000 caracteres** no se guardan en el estado temporal que sobrevive a la muerte del proceso (la rotación está bien; solo la muerte del proceso pierde la copia de trabajo de un archivo muy grande).
- **Codificaciones legacy** (p. ej., Windows-1252, ISO-8859-1) sin marca de orden de bytes (BOM) se abren solo para lectura — guardarlas cambiaría la codificación a UTF-8, así que la app exige "Guardar como" en un archivo nuevo.
- **La búsqueda es solo literal** — sin expresiones regulares, sin navegación siguiente/anterior, coincidencias no resaltadas en el texto.
- **Sin sincronización en la nube** — OpenTxt no sincroniza archivos ni ajustes entre dispositivos.
- **Sin backup** — Guardar sobrescribe el archivo; no hay historial de versiones.

## Más información

- **Política de privacidad**: [https://lucasmm96.github.io/opentxt/privacy/](https://lucasmm96.github.io/opentxt/privacy/) (también enlazada desde el menú de la app)
- **Código fuente**: [GitHub](https://github.com/lucasmm96/opentxt)
- **Documentación técnica (Wiki)**: [GitHub Wiki](https://github.com/lucasmm96/opentxt/wiki)

## Contacto y contribución

- **Email**: contato.lmmapps@outlook.com.br
- **GitHub**: [lucasmm96/opentxt](https://github.com/lucasmm96/opentxt)
  - Issues y pull requests son bienvenidos.
  - El proyecto sigue un estilo de commits convencional; ver el historial de commits para ejemplos.

---

**Otros idiomas**: [Português](README.md) · [English](README.en.md)