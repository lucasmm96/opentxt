# Store listing assets

Graphics for the Play Store listing. None of this is shipped inside the APK —
the launcher icon the app actually installs lives in `app/src/main/res/`.

| File | Size | Play Console field |
|---|---|---|
| `icon-512.png` | 512 × 512 | App icon |
| `feature-graphic-1024x500.png` | 1024 × 500 | Feature graphic |
| `screenshots/phone-*.jpg` | 1080 × 2082 | Phone screenshots |

> **The screenshots are out of date.** They were captured for 0.1.0, before the
> editor's toolbar was reduced to a single menu and before the start screen
> existed — so they show an interface the app no longer has, and a document
> named `teste`. They need to be recaptured before the next store release.
> `docs/assets/screenshots/README.md` lists what to capture; the crops here and
> there are the same, so one capture serves both.

The dimensions are part of the file name because both the icon and the feature
graphic have exactly one accepted size — a re-export at the wrong one is
rejected at upload, so the name is the contract.

Screenshots are named `phone-<theme>-<n>`: two in dark and two in light, so the
listing can show the app in both themes. Play accepts 2 to 8 phone screenshots,
JPEG or 24-bit PNG.

## Why the screenshots are 2082 tall

Play rejects any screenshot whose longer side is more than twice the shorter
one, so the ceiling for a 1080-wide capture is `1080 × 2160`. The raw captures
are `1080 × 2340` — 2.17:1 — and would have been refused at upload.

They were cropped from the **top of the status bar to just above the system
navigation bar**, dropping rows `0..114` and `2197..2339`:

```
2340  raw capture
-115  status bar          (icons sat on rows 41..84)
-141  system navigation   (3-button bar, rows 2197..2339)
=2082  →  1.93:1, inside the limit
```

Both bands are system chrome, not app UI, so nothing of the app was lost and
nothing was stretched — stretching would have distorted the text. Re-cropping a
future capture the same way means the same two boundaries: cut immediately
above the toolbar, and immediately below the stats footer.
