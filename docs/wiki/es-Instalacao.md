[[Português|Instalacao]] · [[English|en-Instalacao]] · [[Español|es-Instalacao]]

# Instalación y primeros pasos

## Instalación

- **Google Play** — todavía no publicado. La checklist en
  `docs/play-store/checklist.md` registra que no se ha ejecutado ningún paso del
  Play Console; el proceso está en [Release](es-Release).
- **Instalación manual** — instala un APK generado por el build
  ([Build](es-Build)). Para instalar y probar en un emulador (incluidos
  `adb install -r`, `pm clear` y logcat), ver
  [Emulador Android para pruebas manuales](es-Emulador).

Requisito: **Android 8.0 (API 26)** o superior — es el `minSdk` de la app.

## Primeros pasos

1. **Tutorial de primer uso.** En la primera apertura la app muestra un tour de
   siete páginas — bienvenida, crear y abrir, editar, buscar y reemplazar,
   archivos recientes, tema e idioma, privacidad. Desliza o usa **Siguiente**
   hasta **Empezar**; **Omitir** termina el tour de inmediato. Aparece **una
   única vez** y puede revisarse después en **Ajustes → Cómo usar**.
2. **Pantalla inicial.** Es la pantalla que abre la app:
   - **Nuevo documento** — abre el editor con el documento en blanco.
   - **Abrir archivo** — abre el selector de archivos de Android.
   - **Archivos recientes** — los últimos archivos abiertos o creados; toca para
     reabrir, o en el icono de quitar para sacarlo de la lista. La primera vez la
     lista está vacía.
   - El **icono de engranaje** en la barra superior abre los **Ajustes**.
3. **Editor.** Un documento en blanco muestra el texto "Empieza a escribir…". La
   barra superior trae el nombre del archivo — **Sin título** mientras no se haya
   guardado, con un `•` al lado cuando hay cambios sin guardar — y las acciones
   Deshacer, Rehacer, Guardar, Buscar y **⋮** (más opciones). En la barra de
   estado, el recuento de palabras, caracteres y líneas.
4. **Menú ⋮** del editor:
   - Archivos recientes (abre el cajón lateral; el propio cajón tiene un botón de
     volver)
   - Nuevo
   - Abrir
   - Tema: Claro / Oscuro / Seguir el sistema (la opción actual aparece marcada)
   - Política de privacidad
5. **Volver** cierra el documento y regresa a la pantalla inicial — si hay
   cambios sin guardar, la app pregunta antes. En la pantalla inicial, Volver
   cierra la app. Cuando el editor se abrió desde otra app (un archivo enviado),
   Volver cierra la app directamente, sin pasar por la pantalla inicial.

> Si la app se abrió desde otra aplicación — "Abrir con" o compartir un archivo
> de texto —, va directa al editor y el tutorial de primer uso no interrumpe. El
> tour aparece en la siguiente apertura normal.

## Guardar un documento por primera vez

Si creaste un documento nuevo (sin URI), al tocar **Guardar** se abrirá el
selector de creación de archivos de Android. Elige dónde guardarlo y ponle un
nombre. El documento se guardará en UTF-8.

> Un archivo abierto en una codificación que la app no reconoce no se puede
> sobrescribir: al guardar, avisa de que hay que elegir dónde escribir la copia en UTF-8.

## Abrir un archivo

En la pantalla inicial, toca **Abrir archivo**; dentro del editor, **⋮ → Abrir**.
Se abrirá el selector de Android. Navega hasta el archivo que quieras y
selecciónalo. El archivo se leerá y se mostrará en el editor.

> La app usa `ACTION_OPEN_DOCUMENT` (SAF), así que funciona con almacenamiento
> interno, tarjeta SD y proveedores en la nube (Google Drive, Dropbox, etc.) que
> implementen el Storage Access Framework.

## Ajustes

Se abren con el engranaje de la pantalla inicial:

| Sección | Contenido |
|---|---|
| Tema | Claro / Oscuro / Seguir el sistema |
| Idioma | Seguir el sistema / Português (Brasil) / Español / English |
| — | Cómo usar (tutorial), Política de privacidad, Novedades |
| Acerca de | Nombre de la app, versión instalada y correo de contacto |

> Cambiar el idioma recrea la Activity: el locale se aplica en
> `attachBaseContext`, antes de que exista cualquier pantalla, así que la
> elección vale para toda la app — incluidos los textos de la política de
> privacidad y de las novedades. Los nombres de los idiomas aparecen siempre en
> su propio idioma, para que quien eligió el equivocado pueda volver.
