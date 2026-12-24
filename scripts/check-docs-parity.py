#!/usr/bin/env python3
"""Check that every wiki page exists in all three languages.

The wiki source lives in docs/wiki/.  Portuguese pages are plain names
(``Overview.md``); English and Spanish pages carry a language prefix
(``en-Overview.md``, ``es-Overview.md``).

``_Sidebar.md`` and ``_Footer.md`` (and, by convention, any file whose name
starts with an underscore) are global: GitHub renders the same sidebar and
footer for every language, so they have no prefixed counterparts and are
excluded from the comparison.

Exit status: 0 when the three sets line up, 1 otherwise.
"""

from __future__ import annotations

import os
import re
import sys

REPO_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
WIKI_DIR = os.path.join(REPO_ROOT, "docs", "wiki")

# Order matters: this is the order the report is printed in.
LANGS = (("en", "English"), ("es", "Spanish"))

# A well-formed prefixed page: "en-Overview", "es-Overview".  The base name
# must be non-empty.
PREFIXED_RE = re.compile(r"^(en|es)-(?P<base>.+)$")
# Anything else that starts with a language code is a typo: "en-.md",
# "en.md", "en_Overview.md".
LOOKS_PREFIXED_RE = re.compile(r"^(en|es)(?:[_-].*)?$")


def is_global(name: str) -> bool:
    """Global pages are shared by every language and are never translated."""
    return name.startswith("_")


def scan_wiki() -> tuple[dict[str, list[str]], dict[str, list[str]], list[str]]:
    """Return (portuguese, {lang: [base names]}, malformed)."""
    if not os.path.isdir(WIKI_DIR):
        print(f"error: wiki directory not found: {WIKI_DIR}", file=sys.stderr)
        raise SystemExit(2)

    portuguese: list[str] = []
    translated: dict[str, list[str]] = {lang: [] for lang, _ in LANGS}
    malformed: list[str] = []

    for name in sorted(os.listdir(WIKI_DIR)):
        if not name.endswith(".md"):
            continue
        if is_global(name):
            continue
        stem = name[: -len(".md")]

        match = PREFIXED_RE.match(stem)
        if match:
            lang = stem[:2]
            translated[lang].append(match.group("base"))
            continue

        if LOOKS_PREFIXED_RE.match(stem):
            malformed.append(name)
            continue

        portuguese.append(stem)

    return portuguese, translated, malformed


def main() -> int:
    portuguese, translated, malformed = scan_wiki()
    pt_set = set(portuguese)

    failures = 0
    lines: list[str] = []

    lines.append(
        "docs/wiki language parity "
        f"({len(portuguese)} Portuguese, "
        + ", ".join(f"{len(translated[lang])} {label}" for lang, label in LANGS)
        + ")"
    )

    if malformed:
        failures += len(malformed)
        lines.append("")
        lines.append(
            f"MALFORMED file names ({len(malformed)}) — expected either "
            '"Name.md" or "en-Name.md"/"es-Name.md":'
        )
        for name in malformed:
            lines.append(f"  {name}")

    for lang, label in LANGS:
        missing_translation = sorted(pt_set - set(translated[lang]))
        missing_source = sorted(set(translated[lang]) - pt_set)

        if missing_translation:
            failures += len(missing_translation)
            lines.append("")
            lines.append(
                f"MISSING {label} pages ({len(missing_translation)}) — "
                f"Portuguese page has no {lang}- counterpart:"
            )
            for base in missing_translation:
                lines.append(f"  {base}.md -> {lang}-{base}.md")

        if missing_source:
            failures += len(missing_source)
            lines.append("")
            lines.append(
                f"MISSING Portuguese pages ({len(missing_source)}) — "
                f"{lang}- page has no Portuguese counterpart:"
            )
            for base in missing_source:
                lines.append(f"  {lang}-{base}.md -> {base}.md")

    print("\n".join(lines))

    if failures:
        print("")
        print(f"FAIL: {failures} problem(s) found in docs/wiki.")
        return 1

    print("")
    print("OK: every wiki page exists in all three languages.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
