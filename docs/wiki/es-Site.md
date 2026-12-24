[[Português|Site]] · [[English|en-Site]] · [[Español|es-Site]]

# Sitio del proyecto (GitHub Pages)

## Qué es

`https://lucasmm96.github.io/opentxt/` es la home pública del proyecto. Presenta
la app, indexa la wiki y publica la política de privacidad — que es un requisito
de Google Play y, por eso, la página más crítica del sitio.

No es un sitio generado: son archivos HTML, CSS e imágenes escritos a mano,
servidos tal cual.

## Estructura

```
docs/
├── .nojekyll                 # desactiva Jekyll
├── index.html                # PT  → https://lucasmm96.github.io/opentxt/
├── en/index.html             # EN  → /en/
├── es/index.html             # ES  → /es/
├── assets/
│   ├── site.css              # hoja de estilo compartida
│   ├── icon.png              # icono de la app (favicon y hero)
│   └── screenshots/          # capturas de la home + README de instrucciones
└── privacy/
    ├── index.html            # PT  → /privacy/
    ├── en/index.html         # EN  → /privacy/en/
    └── es/index.html         # ES  → /privacy/es/
```

Cada idioma es un archivo propio, no un selector en JavaScript: así el texto
correcto llega al lector y al buscador sin ejecutar nada, y la página sigue
funcionando sin red — que es el argumento que ella misma hace sobre la app.

## Cómo publica

GitHub Pages está configurado como **Deploy from a branch**: rama `main`, carpeta
`/docs`. No hay workflow de build — publicar es hacer merge en `main`. El sitio
queda en línea uno o dos minutos después del push.

`.nojekyll` existe para desactivar el procesamiento de Jekyll en el build
heredado. Sin él, los archivos y carpetas que empiezan por `_` se tratan como
especiales y desaparecen de la publicación.

> La carpeta `docs/` sirve a dos consumidores: Pages publica los HTML, y la wiki
> (mediante [wiki-sync.yml](es-Release)) publica los `.md` de `docs/wiki/`. Por
> eso `docs/wiki/` no tiene HTML, y la raíz de `docs/` no tiene Markdown de
> documentación.

## Los tres idiomas

- El selector de la parte superior de cada página enlaza con los mismos lugares
  en los otros dos idiomas: `/` ↔ `/en/` ↔ `/es/`, y `/privacy/` ↔ `/privacy/en/`
  ↔ `/privacy/es/`.
- Cada página declara `<link rel="alternate" hreflang="...">` para los tres, más
  `x-default` apuntando al portugués. Es lo que le dice al buscador que los tres
  son la misma página en idiomas diferentes, y no contenido duplicado.
- El botón de Play Store lleva el idioma de la página en el parámetro `hl`
  (`&hl=pt_BR`, `&hl=en`, `&hl=es`).
- El CSS es uno solo, compartido por las seis páginas. La paleta es la de la app
  (`ui/theme/Color.kt`), y el tema claro/oscuro sigue `prefers-color-scheme` — el
  mismo comportamiento del tema "seguir el sistema".
- Ninguna fuente externa, ningún CDN, ningún script: la página no hace ninguna
  petición fuera de su propio dominio.

## La política de privacidad

La URL `/privacy/` es la que está registrada en Google Play Console y la que abre
la app. **No puede cambiar.** Por eso el portugués ocupa la raíz de `privacy/`, y
los otros idiomas quedan en subcarpetas al lado.

El texto existe en dos lugares, mantenidos a mano:

| Dónde | Para qué |
|---|---|
| `docs/privacy/*/index.html` | La versión publicada — la oficial |
| `res/values*/privacy.xml` | La copia que se lee dentro de la app, en los tres idiomas |

Los dos tienen que decir lo mismo. El script `scripts/check-privacy-sync.py` los
compara fragmento a fragmento y falla cuando divergen; se ejecuta en el
[workflow de paridad](#verificación-automática). Cambiar la política significa
tocar seis archivos: tres HTML y tres XML.

## Capturas

Las cuatro imágenes de `docs/assets/screenshots/` son placeholders — un esqueleto
dibujado en código, con la paleta de la app. Qué capturar, en qué formato y por
qué el recorte es ese está en `docs/assets/screenshots/README.md`. Al
sustituirlas, mantén los nombres de los archivos: la home no necesita edición.

Las capturas de la ficha de la tienda (`store/screenshots/`) son otras, con
requisitos propios — ver [Release](es-Release).

## Verificación automática

`scripts/` tiene tres verificadores, todos Python 3 sin dependencia externa, y
todos ejecutándose en el workflow `.github/workflows/docs-parity.yml` en cada
push que toca `docs/` o `res/values*/`:

| Script | Qué garantiza |
|---|---|
| `check-docs-parity.py` | Que las 28 páginas de la wiki existen en los tres idiomas |
| `check-privacy-sync.py` | Que la política de la app y la publicada dicen lo mismo |
| `check-site-links.py` | Que todo enlace e imagen relativa del sitio existe en el disco |

Ejecutar en local antes de publicar:

```bash
python3 scripts/check-docs-parity.py
python3 scripts/check-privacy-sync.py
python3 scripts/check-site-links.py
```

Para ver el sitio como queda publicado:

```bash
python3 -m http.server 8080 -d docs
```

## Al añadir una página

1. Escribe el HTML en el idioma en el que estás pensando — el portugués, de
   preferencia.
2. Copia la estructura a los otros dos, traduciendo el texto y nada más: mismas
   secciones, mismas clases, mismas rutas relativas ajustadas por la profundidad
   de la carpeta.
3. Actualiza el selector de idioma y los `hreflang` de los tres.
4. Ejecuta los tres scripts.

## Ver también

- [Proceso de release y publicación](es-Release) — qué más tiene que estar listo
  antes de publicar una versión.
- [Internacionalización e idiomas](es-Internacionalizacion) — cómo elige el idioma
  la app, que es una decisión separada de la del sitio.
