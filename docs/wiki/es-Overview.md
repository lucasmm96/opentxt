[[Português|Overview]] · [[English|en-Overview]] · [[Español|es-Overview]]

# Visión general y objetivos

## Qué es OpenTxt

OpenTxt es un editor de texto simple para Android, centrado en:

- **Editar archivos en el lugar** — sin importar, copiar ni duplicar.
- **Funcionar sin conexión para la edición** — la red solo se usa para solicitar y mostrar anuncios.
- **Respetar la privacidad** — sin cuentas, sin telemetría; los anuncios los sirve Google AdMob.
- **Ser ligera** — mínimo de dependencias, UI en Jetpack Compose + Material 3.

## Problema que resuelve

La mayoría de los editores de texto para Android exigen permisos amplios de
almacenamiento (`READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE`) o copian los
archivos a un área privada de la app. OpenTxt usa el **Storage Access Framework
(SAF)** de Android: el usuario elige el archivo con el selector del sistema,
Android concede permiso solo para ese archivo, y la app lee/escribe directamente
en el lugar original.

## Público objetivo

Cualquier persona que necesite editar archivos de texto plano en Android:
notas, código, configuraciones, Markdown, CSV, logs, scripts.

## No objetivos

- Sincronización en la nube
- Copia de seguridad/versionado automático
- Formato enriquecido (RTF, DOCX)
- Expresiones regulares en la búsqueda
- Colaboración en tiempo real

## Estado del proyecto

Versión actual: `0.2.0` (`versionCode` 2), en desarrollo activo.

La versión 0.2.0 organizó la app en pantallas: pantalla inicial con nuevo
documento, abrir archivo y archivos recientes; pantalla de ajustes; selector de
idioma (portugués, español e inglés, independiente del idioma del dispositivo);
tutorial de primer uso; e historial de versiones y política de privacidad dentro
de la app. El historial de versiones está en `res/values*/changelog.xml` y se
muestra en **Ajustes → Novedades**.

La app está publicada en Google Play (`io.github.lucasmm96.opentxt`), en la
versión **0.1.0**. La 0.2.0 ya está en el repositorio y tiene la ficha preparada
en `docs/play-store/`, pero todavía no se ha enviado a la tienda — ver
[Proceso de release y publicación](es-Release).

> La ficha de la tienda es independiente del código: lo que está publicado es la
> versión que pasó por Play Console, no necesariamente la que está en `main`.
