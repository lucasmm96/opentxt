#!/usr/bin/env python3
"""Check that the in-app privacy policy and the published web page agree.

The policy is maintained by hand in two places:

  * the Android string resources — ``values/privacy.xml`` (English, base),
    ``values-pt/privacy.xml`` and ``values-es/privacy.xml``;
  * the published page — ``docs/privacy/index.html`` (Portuguese),
    ``docs/privacy/en/index.html`` and ``docs/privacy/es/index.html``.

The check takes every ``<string>`` and every ``<item>`` of every
``<string-array>`` from a locale's XML and asserts that the same sentence is
present in that locale's HTML page.

The two are not byte-identical and are not expected to be: the page wraps its
lines, marks up code with ``<code>`` and emphasis with ``<strong>``, and uses
typographic punctuation.  So the comparison is done on normalised text — tags
stripped, whitespace collapsed, HTML entities decoded, straight and curly
quotes folded together, and the several dash characters folded together.

Exit status: 0 when every fragment is found, 1 otherwise.
"""

from __future__ import annotations

import html
import os
import re
import sys
import xml.etree.ElementTree as ET

REPO_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

# (locale label, XML resource file, HTML page) — relative to the repository root.
LOCALES = (
    ("en", "app/src/main/res/values/privacy.xml", "docs/privacy/en/index.html"),
    ("pt", "app/src/main/res/values-pt/privacy.xml", "docs/privacy/index.html"),
    ("es", "app/src/main/res/values-es/privacy.xml", "docs/privacy/es/index.html"),
)

# Resource names that deliberately have no counterpart on the published page.
# An exclusion here is a claim that the string is not policy text, so it is
# printed with its reason on every run rather than applied silently.
NOT_ON_PAGE = {
    "privacy_open_web": (
        "label of the in-app button that opens the published page; "
        "a web page does not offer to open itself in a browser"
    ),
}

# Characters that differ between the two copies but mean the same thing.
# str.translate() looks keys up by code point, so they must be ints.
PUNCTUATION_FOLD = str.maketrans({
    # quotes
    "\u2018": "'", "\u2019": "'", "\u201a": "'", "\u201b": "'",
    "\u2032": "'", "\u00b4": "'", "`": "'",
    "\u201c": '"', "\u201d": '"', "\u201e": '"', "\u201f": '"',
    "\u2033": '"', "\u00ab": '"', "\u00bb": '"',
    # dashes and hyphens
    "\u2010": "-", "\u2011": "-", "\u2012": "-", "\u2013": "-",
    "\u2014": "-", "\u2015": "-", "\u2212": "-", "\u2043": "-",
    # ellipsis
    "\u2026": "...",
    # invisible characters
    "\u200b": "", "\u200c": "", "\u200d": "", "\ufeff": "",
})

SCRIPT_STYLE_RE = re.compile(r"<(script|style)\b.*?</\1\s*>", re.I | re.S)
TAG_RE = re.compile(r"<[^>]*>")
WHITESPACE_RE = re.compile(r"\s+")
# Removing a tag leaves a space behind, which would turn "(<code>.txt</code>"
# into "( .txt".  Closing those gaps keeps markup invisible to the comparison.
SPACE_BEFORE_PUNCT_RE = re.compile(r"\s+([,.;:!?%)\]}»])")
SPACE_AFTER_OPEN_RE = re.compile(r"([(\[{«])\s+")

# Android string-resource escapes: \n, \t, \', \", \\, \@ and \uXXXX.
ANDROID_ESCAPE_RE = re.compile(r"\\(u[0-9a-fA-F]{4}|.)", re.S)


def decode_android_escapes(text: str) -> str:
    """Undo the escaping Android applies inside <string>/<item> bodies."""

    def replace(match: re.Match[str]) -> str:
        seq = match.group(1)
        if seq[0] == "u":
            return chr(int(seq[1:], 16))
        if seq == "n":
            return "\n"
        if seq == "t":
            return "\t"
        return seq

    return ANDROID_ESCAPE_RE.sub(replace, text)


def normalise(text: str) -> str:
    """Fold away everything that legitimately differs between the copies.

    Casing is folded too.  The page and the XML punctuate the same sentence
    differently: a string that stands alone in the app opens with a capital
    ("O OpenTxt é um editor de texto…"), while the same sentence on the page
    follows a colon inside a larger one and therefore opens in lower case
    ("Resumo: o OpenTxt é um editor de texto…").  Both are correct in their own
    context, so the comparison looks at the words, not at the initial letter.
    """
    text = html.unescape(text)
    text = text.translate(PUNCTUATION_FOLD)
    text = WHITESPACE_RE.sub(" ", text)
    text = SPACE_BEFORE_PUNCT_RE.sub(r"\1", text)
    text = SPACE_AFTER_OPEN_RE.sub(r"\1", text)
    return text.strip().casefold()


def extract_fragments(xml_path: str) -> list[tuple[str, str]]:
    """Return [(resource name, text)] for one privacy.xml.

    Array items are named ``<array_name>[<index>]`` so a missing bullet can be
    traced back to the exact line of the XML.
    """
    tree = ET.parse(xml_path)
    root = tree.getroot()
    fragments: list[tuple[str, str]] = []

    for element in root:
        if element.tag == "string":
            name = element.get("name", "<unnamed string>")
            text = "".join(element.itertext())
            fragments.append((name, decode_android_escapes(text)))
        elif element.tag == "string-array":
            array_name = element.get("name", "<unnamed array>")
            for index, item in enumerate(element.findall("item")):
                text = "".join(item.itertext())
                fragments.append(
                    (f"{array_name}[{index}]", decode_android_escapes(text))
                )

    return fragments


def extract_page_text(html_path: str) -> str:
    """Return the visible text of an HTML page, normalised."""
    with open(html_path, encoding="utf-8") as handle:
        source = handle.read()

    source = SCRIPT_STYLE_RE.sub(" ", source)
    # Every tag becomes a space, so that text separated only by markup
    # (<code>, <strong>, <br>, </p>) still reads as one sentence.
    source = TAG_RE.sub(" ", source)
    return normalise(source)


def preview(text: str, limit: int = 80) -> str:
    flat = WHITESPACE_RE.sub(" ", text).strip()
    if len(flat) <= limit:
        return flat
    return flat[:limit].rstrip() + "..."


def main() -> int:
    missing_total = 0
    missing_pages = 0
    missing_resources = 0
    checked_total = 0
    skipped_total = 0

    print("excluded from the comparison by design:")
    for name, reason in NOT_ON_PAGE.items():
        print(f"  {name} — {reason}")
    print("")

    for locale, xml_rel, page_rel in LOCALES:
        xml_path = os.path.join(REPO_ROOT, xml_rel)
        page_path = os.path.join(REPO_ROOT, page_rel)

        print(f"=== {locale} ===")
        print(f"  resources: {xml_rel}")
        print(f"  page:      {page_rel}")

        if not os.path.isfile(xml_path):
            print(f"  MISSING resource file: {xml_rel}")
            print("")
            missing_resources += 1
            continue

        if not os.path.isfile(page_path):
            print(f"  MISSING page: {page_rel} (the {locale} page does not exist yet)")
            print("")
            missing_pages += 1
            continue

        fragments = extract_fragments(xml_path)
        page_text = extract_page_text(page_path)

        missing: list[tuple[str, str]] = []
        skipped: list[str] = []
        for name, text in fragments:
            if name in NOT_ON_PAGE:
                skipped.append(name)
                skipped_total += 1
                continue
            needle = normalise(text)
            if not needle:
                continue
            checked_total += 1
            if needle not in page_text:
                missing.append((name, text))

        print(f"  fragments checked: {len(fragments) - len(skipped)}")
        if skipped:
            print(f"  fragments excluded by the allowlist: {len(skipped)}")
            for name in skipped:
                print(f"    - {name}")
        if missing:
            print(f"  fragments NOT found in the page: {len(missing)}")
            for name, text in missing:
                print(f"    - {name}: {preview(text)}")
            missing_total += len(missing)
        else:
            print("  fragments NOT found in the page: 0")
        print("")

    print(
        f"summary: {checked_total} fragment(s) checked; "
        f"{missing_total} missing fragment(s); {missing_pages} missing page(s); "
        f"{missing_resources} missing resource file(s); "
        f"{skipped_total} excluded by the allowlist"
    )

    if missing_total or missing_pages or missing_resources:
        print("FAIL: the XML resources and the published pages are out of step.")
        return 1

    print("OK: every XML fragment is present in its locale's page.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
