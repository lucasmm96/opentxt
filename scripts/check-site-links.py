#!/usr/bin/env python3
"""Check that every link and asset reference in the published site resolves.

Walks every ``.html`` file under ``docs/`` and, for each ``href``/``src``:

  * skips external targets (``http:``, ``https:``, ``mailto:``, ``tel:``,
    ``data:``, ``javascript:``) and protocol-relative targets (``//...``);
  * for a same-page anchor (``#foo``), checks that an element with
    ``id="foo"`` (or ``name="foo"``) exists in the same file;
  * for anything else, resolves the path against the file's own directory and
    checks the target exists on disk.  A target ending in ``/`` resolves to
    ``index.html`` inside that directory, and a path starting with ``/`` is
    resolved against ``docs/``, which is the site root GitHub Pages serves.

``docs/`` is the site root (see ``docs/.nojekyll``), so a relative path that
climbs out of ``docs/`` is reported: it works when the file is opened from
disk, but 404s on the published site.

Exit status: 0 when every reference resolves, 1 otherwise.
"""

from __future__ import annotations

import os
import re
import sys
import urllib.parse

REPO_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DOCS_DIR = os.path.join(REPO_ROOT, "docs")

ATTRIBUTE_RE = re.compile(
    r"""(?P<attr>href|src)\s*=\s*(?:"(?P<double>[^"]*)"|'(?P<single>[^']*)')""",
    re.I,
)
ID_RE = re.compile(r"""\bid\s*=\s*(?:"([^"]*)"|'([^']*)')""", re.I)
NAME_RE = re.compile(r"""\bname\s*=\s*(?:"([^"]*)"|'([^']*)')""", re.I)

EXTERNAL_SCHEMES = ("http:", "https:", "mailto:", "tel:", "data:", "javascript:", "ftp:")


def iter_html_files() -> list[str]:
    found: list[str] = []
    for dirpath, dirnames, filenames in os.walk(DOCS_DIR):
        dirnames.sort()
        for filename in sorted(filenames):
            if filename.lower().endswith((".html", ".htm")):
                found.append(os.path.join(dirpath, filename))
    return found


def collect_ids(source: str) -> set[str]:
    ids: set[str] = set()
    for match in ID_RE.finditer(source):
        value = match.group(1) if match.group(1) is not None else match.group(2)
        if value:
            ids.add(value)
    # Older-style named anchors: <a name="foo">
    for match in NAME_RE.finditer(source):
        value = match.group(1) if match.group(1) is not None else match.group(2)
        if value:
            ids.add(value)
    return ids


def check_file(path: str) -> list[str]:
    """Return a list of human-readable problem descriptions for one file."""
    with open(path, encoding="utf-8") as handle:
        source = handle.read()

    rel = os.path.relpath(path, REPO_ROOT)
    ids = collect_ids(source)
    problems: list[str] = []

    # Walk line by line so the report can point at a line number.
    for line_number, line in enumerate(source.splitlines(), start=1):
        for match in ATTRIBUTE_RE.finditer(line):
            raw = match.group("double")
            if raw is None:
                raw = match.group("single")
            value = raw.strip()
            attr = match.group("attr").lower()

            if value == "":
                continue
            lowered = value.lower()
            if lowered.startswith(EXTERNAL_SCHEMES) or lowered.startswith("//"):
                continue

            if value.startswith("#"):
                anchor = urllib.parse.unquote(value[1:])
                if anchor and anchor not in ids:
                    problems.append(
                        f"{rel}:{line_number}: {attr}=\"{value}\" -> "
                        f"same-page anchor \"{anchor}\" has no matching id in this file"
                    )
                continue

            path_part, _, fragment = value.partition("#")
            path_part = path_part.split("?", 1)[0]
            if path_part == "":
                continue  # pure query string, nothing to resolve

            decoded = urllib.parse.unquote(path_part)
            is_absolute = decoded.startswith("/")

            if is_absolute:
                target = os.path.join(DOCS_DIR, decoded.lstrip("/"))
            else:
                target = os.path.join(os.path.dirname(path), decoded)

            target = os.path.normpath(target)

            if not os.path.exists(target):
                if decoded.endswith("/"):
                    problems.append(
                        f"{rel}:{line_number}: {attr}=\"{value}\" -> "
                        f"{os.path.relpath(target, REPO_ROOT)} does not exist "
                        "(directory link resolves to index.html there)"
                    )
                else:
                    problems.append(
                        f"{rel}:{line_number}: {attr}=\"{value}\" -> "
                        f"{os.path.relpath(target, REPO_ROOT)} does not exist"
                    )
                continue

            if os.path.isdir(target):
                index = os.path.join(target, "index.html")
                if not os.path.isfile(index):
                    problems.append(
                        f"{rel}:{line_number}: {attr}=\"{value}\" -> "
                        f"{os.path.relpath(target, REPO_ROOT)}/index.html does not exist"
                    )
                continue

            # Exists, but does it survive publication?  docs/ is the site root.
            if not os.path.abspath(target).startswith(os.path.abspath(DOCS_DIR) + os.sep):
                problems.append(
                    f"{rel}:{line_number}: {attr}=\"{value}\" -> "
                    f"{os.path.relpath(target, REPO_ROOT)} exists but is outside "
                    "docs/, so it is not published"
                )

            del fragment  # cross-file anchors are deliberately not checked

    return problems


def main() -> int:
    files = iter_html_files()
    if not files:
        print(f"error: no HTML files found under {DOCS_DIR}", file=sys.stderr)
        return 2

    all_problems: list[str] = []
    for path in files:
        all_problems.extend(check_file(path))

    print(f"checked {len(files)} HTML file(s) under docs/:")
    for path in files:
        print(f"  {os.path.relpath(path, REPO_ROOT)}")

    if all_problems:
        print("")
        print(f"broken references ({len(all_problems)}):")
        for problem in all_problems:
            print(f"  {problem}")
        print("")
        print(f"FAIL: {len(all_problems)} broken reference(s).")
        return 1

    print("")
    print("OK: every relative link, asset and same-page anchor resolves.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
