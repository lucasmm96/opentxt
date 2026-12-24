[[Português|Release]] · [[English|en-Release]] · [[Español|es-Release]]

# Proceso de Release y Publicación

## Checklist de lanzamiento (referencia: docs/play-store/checklist.md)

El proyecto pasó por un análisis de checklist el 03/12/2026 (commit `da9d3f4`),
registrado en `docs/play-store/checklist.md`. El documento es la referencia: el
resumen de abajo no lo sustituye, y los pasos dentro del Play Console están en
sus secciones 4 a 6.

Los ítems ya confirmados:

| Material | Estado |
|---|---|
| Icono de la tienda 512×512 | `store/icon-512.png` — PNG RGBA (32 bits con alfa) |
| Feature graphic 1024×500 | `store/feature-graphic-1024x500.png` — PNG RGB (24 bits, sin alfa) |
| Capturas de pantalla (4) | `store/screenshots/` — JPEG 1080×2082 |
| Política de privacidad | `docs/privacy/index.html` — publicada en https://lucasmm96.github.io/opentxt/privacy/ (HTTP 200), también en `/privacy/en/` y `/privacy/es/` |
| AAB de release | `app/build/outputs/bundle/release/app-release.aab` — firmado con la upload key |

## Estado de la publicación

| Versión | Dónde está |
|---|---|
| 0.1.0 | **Publicada en Google Play** — es la versión que la tienda entrega hoy |
| 0.2.0 | En el repositorio (`versionCode` 2); ficha preparada en `docs/play-store/`, todavía **no** enviada a la tienda |

> La tienda muestra la versión que pasó por el Play Console, no la que está en
> `main`. Antes de anunciar una versión nueva en cualquier lugar, comprueba cuál
> está publicada.

> **Pendiente gráfico abierto:** las cuatro capturas en `store/screenshots/` son
> de la 0.1.0 y muestran la barra del editor anterior — la 0.2.0 cambió los
> iconos separados por un menú único — además de un documento de prueba llamado
> `teste`. Hay que rehacerlas antes de la próxima publicación.

> El checklist del 03/12/2026 registra el AAB comprobado en esa fecha como
> `versionCode` 1 y `versionName` 0.1.0. La versión actual del proyecto es
> `versionCode` 2 / `versionName` 0.2.0 (ver abajo), y las secciones 3 y 7 de ese
> documento todavía llevan los números antiguos.

## Actualizar los "Materiales para Google Play"

Documentos en `docs/play-store/` (en portugués brasileño) que se copian a los
campos del Play Console:

| Campo | Documento |
|---|---|
| Nombre de la app | `store-listing.md` (descripción corta + completa) |
| Seguridad de los datos | `data-safety.md` (respuestas del formulario) |
| Clasificación de contenido | `content-rating.md` |
| Público objetivo | `target-audience.md` |
| Otras declaraciones | `other-declarations.md` |
| Fuentes oficiales | `sources.md` |

## Precisión del versionName

- Actualmente `versionName = "0.2.0"` y `versionCode = 2`, en
  `app/build.gradle.kts`.
- `versionCode` debe incrementarse siempre.
- El `versionName` aparece en tres lugares que tienen que coincidir:
  `defaultConfig` en `app/build.gradle.kts`, la entrada correspondiente en
  `ui/changelog/ChangelogData.kt` y el `string-array` `changelog_<versão>` en los
  tres `values*/changelog.xml`. El sello "versión actual" de la pantalla
  Novedades compara la entrada con la versión instalada, así que un `versionName`
  que no coincide deja la versión más nueva sin destacar.

## Requisitos gráficos del Play Console

| Activo | Dimensiones | Formato |
|---|---|---|
| App icon | 512 × 512 | PNG RGBA (32 bits con alfa) |
| Feature graphic | 1024 × 500 | PNG RGB (24 bits, sin alfa) |
| Capturas de pantalla (phone) | 1080 × 2082 | JPEG (320–3840 px lado mayor, ≤ 2,3× lado menor) |

> Las capturas de pantalla se recortan de la parte superior de la status bar y
> del sistema navigation bar (líneas 0..114 y 2197..2339 eliminadas) para respetar la
> proporción 1.93:1.

Los nombres de los archivos llevan las dimensiones a propósito, y el recorte está
explicado en `store/README.md`.

## Nuevas versiones

1. Actualiza `versionCode` (incrementar) y `versionName` en `app/build.gradle.kts`.
2. Añade la entrada de la versión en `ui/changelog/ChangelogData.kt` y el
   `string-array` `changelog_<versão>` en los tres `values*/changelog.xml`.
3. Haz cambios en `docs/wiki/` (actualizar la Wiki — la sincronización es
   automática, ver abajo).
4. Comprueba que los gráficos en `store/` estén actualizados.
5. Ejecuta `./gradlew bundleRelease` y sube el AAB al Play Console.
6. Publica la versión nueva.
7. Actualiza la tabla "Estado de la publicación", en la parte superior de esta
   página, a la versión que la tienda ha pasado a entregar.

## Sitio y política de privacidad

El sitio publica directamente desde `main:/docs` (ver [Sitio](es-Site)) — no hay
paso de publicación, pero hay dos cosas que tienen que estar bien antes de un
release:

1. **La política de privacidad, en los tres idiomas.** La URL
   `https://lucasmm96.github.io/opentxt/privacy/` está registrada en el Play
   Console y no puede cambiar. Si el texto de la política cambia, los seis
   archivos tienen que cambiar juntos: los tres HTML en `docs/privacy/` y los
   tres `values*/privacy.xml`.
2. **Los tres scripts de verificación**, que el workflow `docs-parity.yml`
   ejecuta solo en cada push:

```bash
python3 scripts/check-docs-parity.py
python3 scripts/check-privacy-sync.py
python3 scripts/check-site-links.py
```

> La ficha de la tienda no se genera a partir del sitio ni al contrario: son dos
> textos mantenidos a mano que describen la misma app. Al cambiar una afirmación
> de producto en uno, búscala en el otro.

## Automatización de la Wiki

El workflow `.github/workflows/wiki-sync.yml` sincroniza `docs/wiki/` con la Wiki
de GitHub en cada push a la rama `main` que modifique `docs/wiki/**`, y también
puede dispararse a mano (`workflow_dispatch`). No hay paso manual de publicación:
el merge en `main` ya dispara la sincronización.

Lo que hace:

1. solo se ejecuta cuando el push tocó `docs/wiki/`, mediante el filtro declarado
   en el propio workflow (`on.push.paths`);
2. exige el secret `WIKI_PAT` — sin él el job falla con un error explícito, en
   lugar de continuar sin autenticación;
3. clona `lucasmm96/opentxt.wiki.git` y copia `docs/wiki/` a la raíz de la Wiki
   con `rsync --delete --checksum`;
4. commitea como `github-actions[bot]`
   (`docs(wiki): sync from docs/wiki [automated]`) y hace push, solo si hay
   diferencia.

> `--delete` significa que borrar un archivo en `docs/wiki/` borra la página
> correspondiente en la Wiki. El `--checksum` existe porque dos checkouts con
> segundos de diferencia pueden tener el mismo mtime: sin él, una edición que no
> cambia el tamaño del archivo pasaría desapercibida y la Wiki quedaría
> desactualizada sin ningún error.
