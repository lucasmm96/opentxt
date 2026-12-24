[[Português|Release]] · [[English|en-Release]] · [[Español|es-Release]]

# Release and Publication Process

## Launch checklist (reference: docs/play-store/checklist.md)

The project went through a checklist review on 03/12/2026 (commit `da9d3f4`),
recorded in `docs/play-store/checklist.md`. That document is the reference: the
summary below does not replace it, and the steps inside the Play Console are in
sections 4 to 6 of it.

The items already confirmed:

| Material | State |
|---|---|
| Store icon 512×512 | `store/icon-512.png` — RGBA PNG (32 bits with alpha) |
| Feature graphic 1024×500 | `store/feature-graphic-1024x500.png` — RGB PNG (24 bits, no alpha) |
| Screenshots (4) | `store/screenshots/` — JPEG 1080×2082 |
| Privacy policy | `docs/privacy/index.html` — published at https://lucasmm96.github.io/opentxt/privacy/ (HTTP 200), also at `/privacy/en/` and `/privacy/es/` |
| Release AAB | `app/build/outputs/bundle/release/app-release.aab` — signed with the upload key |

## Publication state

| Version | Where it is |
|---|---|
| 0.1.0 | **Published on Google Play** — it is the version the store delivers today |
| 0.2.0 | In the repository (`versionCode` 2); the listing is prepared in `docs/play-store/`, **not** yet sent to the store |

> The store shows the version that went through the Play Console, not the one in
> `main`. Before announcing a new version anywhere, check which one is published.

> **Open graphics issue:** the four screenshots in `store/screenshots/` are from
> 0.1.0 and show the previous editor bar — 0.2.0 replaced the separate icons with
> a single menu — plus a test document named `teste`. They need to be redone
> before the next publication.

> The 03/12/2026 checklist records the AAB checked on that date as
> `versionCode` 1 and `versionName` 0.1.0. The project's current version is
> `versionCode` 2 / `versionName` 0.2.0 (see below), and sections 3 and 7 of that
> document still carry the old numbers.

## Updating the "Google Play materials"

Documents in `docs/play-store/` (in Brazilian Portuguese) that are copied into
the Play Console fields:

| Field | Document |
|---|---|
| App name | `store-listing.md` (short + full description) |
| Data safety | `data-safety.md` (form answers) |
| Content rating | `content-rating.md` |
| Target audience | `target-audience.md` |
| Other declarations | `other-declarations.md` |
| Official sources | `sources.md` |

## versionName accuracy

- Currently `versionName = "0.2.0"` and `versionCode = 2`, in
  `app/build.gradle.kts`.
- `versionCode` must always increase.
- The `versionName` appears in three places that have to match: `defaultConfig`
  in `app/build.gradle.kts`, the corresponding entry in
  `ui/changelog/ChangelogData.kt` and the `string-array` `changelog_<versão>` in
  the three `values*/changelog.xml`. The "current version" badge on the What's
  new screen compares the entry with the installed version, so a `versionName`
  that does not match leaves the newest version without a highlight.

## Play Console graphics requirements

| Asset | Dimensions | Format |
|---|---|---|
| App icon | 512 × 512 | RGBA PNG (32 bits with alpha) |
| Feature graphic | 1024 × 500 | RGB PNG (24 bits, no alpha) |
| Screenshots (phone) | 1080 × 2082 | JPEG (320–3840 px on the longer side, ≤ 2.3× the shorter side) |

> Screenshots are cropped from the top of the status bar and the system
> navigation bar (lines 0..114 and 2197..2339 removed) to respect the 1.93:1
> ratio.

The file names carry the dimensions on purpose, and the crop is explained in
`store/README.md`.

## New versions

1. Update `versionCode` (increment) and `versionName` in `app/build.gradle.kts`.
2. Add the version entry in `ui/changelog/ChangelogData.kt` and the
   `string-array` `changelog_<versão>` in the three `values*/changelog.xml`.
3. Make changes in `docs/wiki/` (update the Wiki — the sync is automatic, see
   below).
4. Check that the graphics in `store/` are up to date.
5. Run `./gradlew bundleRelease` and upload the AAB to the Play Console.
6. Publish the new version.
7. Update the "Publication state" table, at the top of this page, to the version
   the store has started delivering.

## Site and privacy policy

The site publishes straight from `main:/docs` (see [Site](en-Site)) — there is no
publication step, but there are two things that have to be right before a
release:

1. **The privacy policy, in the three languages.** The URL
   `https://lucasmm96.github.io/opentxt/privacy/` is registered in the Play
   Console and cannot change. If the policy text changes, the six files have to
   change together: the three HTML files in `docs/privacy/` and the three
   `values*/privacy.xml`.
2. **The three verification scripts**, which the `docs-parity.yml` workflow runs
   on its own on every push:

```bash
python3 scripts/check-docs-parity.py
python3 scripts/check-privacy-sync.py
python3 scripts/check-site-links.py
```

> The store listing is not generated from the site, nor the other way round:
> they are two texts maintained by hand that describe the same app. When you
> change a product claim in one, look for it in the other.

## Wiki automation

The workflow `.github/workflows/wiki-sync.yml` syncs `docs/wiki/` to the GitHub
Wiki on every push to the `main` branch that changes `docs/wiki/**`, and it can
also be triggered by hand (`workflow_dispatch`). There is no manual publication
step: the merge into `main` already triggers the sync.

What it does:

1. runs only when the push touched `docs/wiki/`, via the filter declared in the
   workflow itself (`on.push.paths`);
2. requires the `WIKI_PAT` secret — without it the job fails with an explicit
   error, instead of going ahead unauthenticated;
3. clones `lucasmm96/opentxt.wiki.git` and copies `docs/wiki/` to the Wiki root
   with `rsync --delete --checksum`;
4. commits as `github-actions[bot]`
   (`docs(wiki): sync from docs/wiki [automated]`) and pushes, only if there is a
   difference.

> `--delete` means that deleting a file in `docs/wiki/` deletes the
> corresponding page in the Wiki. The `--checksum` exists because two checkouts
> seconds apart can have the same mtime: without it, an edit that does not change
> the file size would slip through and the Wiki would go stale with no error at
> all.
