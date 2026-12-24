[[Português|Site]] · [[English|en-Site]] · [[Español|es-Site]]

# Project site (GitHub Pages)

## What it is

`https://lucasmm96.github.io/opentxt/` is the project's public home. It presents
the app, indexes the wiki and publishes the privacy policy — which is a Google
Play requirement and, for that reason, the most critical page on the site.

It is not a generated site: it is HTML, CSS and image files written by hand,
served as they are.

## Structure

```
docs/
├── .nojekyll                 # turns Jekyll off
├── index.html                # PT  → https://lucasmm96.github.io/opentxt/
├── en/index.html             # EN  → /en/
├── es/index.html             # ES  → /es/
├── assets/
│   ├── site.css              # shared stylesheet
│   ├── icon.png              # app icon (favicon and hero)
│   └── screenshots/          # home screenshots + instructions README
└── privacy/
    ├── index.html            # PT  → /privacy/
    ├── en/index.html         # EN  → /privacy/en/
    └── es/index.html         # ES  → /privacy/es/
```

Each language is its own file, not a JavaScript switcher: that way the right text
reaches the reader and the search engine without running anything, and the page
keeps working without a network — which is the very argument it makes about the
app.

## How it publishes

GitHub Pages is configured as **Deploy from a branch**: branch `main`, folder
`/docs`. There is no build workflow — publishing means merging into `main`. The
site goes live one or two minutes after the push.

`.nojekyll` exists to turn off Jekyll processing in the legacy build. Without it,
files and folders starting with `_` are treated as special and disappear from the
publication.

> The `docs/` folder serves two consumers: Pages publishes the HTML, and the wiki
> (via [wiki-sync.yml](en-Release)) publishes the `.md` files in `docs/wiki/`.
> That is why `docs/wiki/` has no HTML, and the root of `docs/` has no
> documentation Markdown.

## The three languages

- The switcher at the top of each page links to the same places in the other two
  languages: `/` ↔ `/en/` ↔ `/es/`, and `/privacy/` ↔ `/privacy/en/` ↔
  `/privacy/es/`.
- Each page declares `<link rel="alternate" hreflang="...">` for all three, plus
  `x-default` pointing at Portuguese. That is what tells the search engine that
  the three are the same page in different languages, and not duplicate content.
- The Play Store button carries the page's language in the `hl` parameter
  (`&hl=pt_BR`, `&hl=en`, `&hl=es`).
- There is a single CSS file, shared by the six pages. The palette is the app's
  (`ui/theme/Color.kt`), and the light/dark theme follows `prefers-color-scheme`
  — the same behaviour as the "follow system" theme.
- No external fonts, no CDN, no script: the page makes no request outside its own
  domain.

## The privacy policy

The `/privacy/` URL is the one registered in the Google Play Console and the one
the app opens. **It cannot change.** That is why Portuguese occupies the root of
`privacy/`, and the other languages sit in subfolders beside it.

The text exists in two places, maintained by hand:

| Where | What for |
|---|---|
| `docs/privacy/*/index.html` | The published version — the official one |
| `res/values*/privacy.xml` | The copy read inside the app, in the three languages |

The two have to say the same thing. The `scripts/check-privacy-sync.py` script
compares them passage by passage and fails when they diverge; it runs in the
[parity workflow](#automated-verification). Changing the policy means touching
six files: three HTML and three XML.

## Screenshots

The four images in `docs/assets/screenshots/` are placeholders — a skeleton drawn
in code, in the app's palette. What to capture, in what format and why the crop is
that one is in `docs/assets/screenshots/README.md`. When you replace them, keep
the file names: the home page needs no edit.

The store listing screenshots (`store/screenshots/`) are different ones, with
requirements of their own — see [Release](en-Release).

## Automated verification

`scripts/` has three checkers, all Python 3 with no external dependency, and all
running in the `.github/workflows/docs-parity.yml` workflow on every push that
touches `docs/` or `res/values*/`:

| Script | What it guarantees |
|---|---|
| `check-docs-parity.py` | That the wiki's 28 pages exist in the three languages |
| `check-privacy-sync.py` | That the app's policy and the published one say the same thing |
| `check-site-links.py` | That every relative link and image on the site exists on disk |

Running locally before publishing:

```bash
python3 scripts/check-docs-parity.py
python3 scripts/check-privacy-sync.py
python3 scripts/check-site-links.py
```

To see the site as it is published:

```bash
python3 -m http.server 8080 -d docs
```

## When adding a page

1. Write the HTML in the language you are thinking in — Portuguese, preferably.
2. Copy the structure to the other two, translating the text and nothing else:
   same sections, same classes, same relative paths adjusted for the folder
   depth.
3. Update the language switcher and the `hreflang` of the three.
4. Run the three scripts.

## See also

- [Release and publishing process](en-Release) — what else has to be ready before
  publishing a version.
- [Internationalisation and languages](en-Internacionalizacao) — how the app
  chooses the language, which is a decision separate from the site's.
