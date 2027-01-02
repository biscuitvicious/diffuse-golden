#!/usr/bin/env python3
"""Zero-dependency verifier for the Solstice React TSX and JSX project."""

from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path


def strip_js_comments_and_strings(text: str) -> str:
    """Replace comments and string literals with spaces to check bracket balance."""
    out: list[str] = []
    n = len(text)
    i = 0
    while i < n:
        ch = text[i]
        if text[i : i + 2] == "//":
            while i < n and text[i] != "\n":
                i += 1
            continue
        if text[i : i + 2] == "/*":
            end = text.find("*/", i + 2)
            i = n if end == -1 else end + 2
            continue
        if ch == "/" and i + 1 < n and text[i + 1] not in {"/", "*"}:
            # Skip simple single-line regex literals (e.g. /["\n,]/g) when preceded by regex context.
            prev_idx = i - 1
            while prev_idx >= 0 and text[prev_idx].isspace():
                prev_idx -= 1
            if prev_idx < 0 or text[prev_idx] in "(=,[{;:?&|!>":
                j = i + 1
                in_class = False
                while j < n and text[j] != "\n":
                    rc = text[j]
                    if rc == "\\":
                        j += 2
                        continue
                    if rc == "[":
                        in_class = True
                    elif rc == "]":
                        in_class = False
                    elif rc == "/" and not in_class:
                        j += 1
                        while j < n and text[j].isalpha():
                            j += 1
                        i = j
                        break
                    j += 1
                else:
                    out.append(ch)
                    i += 1
                continue
        if ch in {'"', "'", "`"}:
            quote = ch
            i += 1
            while i < n:
                c = text[i]
                if c == "\\":
                    i += 2
                    continue
                if quote == "`" and text[i : i + 2] == "${":
                    # Preserve template interpolation braces for balance checking.
                    out.append("{")
                    i += 2
                    depth = 1
                    while i < n and depth > 0:
                        ic = text[i]
                        if ic in {'"', "'"}:
                            iq = ic
                            i += 1
                            while i < n:
                                if text[i] == "\\":
                                    i += 2
                                    continue
                                if text[i] == iq:
                                    i += 1
                                    break
                                i += 1
                            continue
                        if ic == "{":
                            depth += 1
                            out.append("{")
                        elif ic == "}":
                            depth -= 1
                            out.append("}")
                        elif ic in {"(", ")", "[", "]"}:
                            out.append(ic)
                        i += 1
                    continue
                if c == quote:
                    i += 1
                    break
                i += 1
            continue
        out.append(ch)
        i += 1
    return "".join(out)


def check_balanced_brackets(text: str, label: str, errors: list[str]) -> None:
    stripped = strip_js_comments_and_strings(text)
    pairs = {")": "(", "]": "[", "}": "{"}
    stack: list[str] = []
    for ch in stripped:
        if ch in "([{":
            stack.append(ch)
        elif ch in pairs:
            if not stack or stack[-1] != pairs[ch]:
                errors.append(f"{label}: unmatched '{ch}'")
                return
            stack.pop()
    if stack:
        errors.append(f"{label}: unclosed delimiter(s) {''.join(stack)!r}")


def verify(site_dir: Path, stage: int) -> list[str]:
    errors: list[str] = []
    required = [
        "Makefile",
        "README.md",
        "package.json",
        "tsconfig.json",
        "src/types.ts",
        "src/components/SolarDial.tsx",
        "src/components/StatusBadge.jsx",
        "src/App.tsx",
    ]
    if stage >= 2:
        required.append("src/components/DataTable.tsx")

    for rel in required:
        if not (site_dir / rel).is_file():
            errors.append(f"missing {rel}")
    if errors:
        return errors

    for json_name in ("package.json", "tsconfig.json"):
        raw = (site_dir / json_name).read_text(encoding="utf-8")
        try:
            json.loads(raw)
        except json.JSONDecodeError as exc:
            errors.append(f"{json_name}: invalid JSON: {exc}")

    source_files = sorted(
        list(site_dir.rglob("*.ts"))
        + list(site_dir.rglob("*.tsx"))
        + list(site_dir.rglob("*.jsx"))
    )
    texts: dict[str, str] = {}
    for p in source_files:
        rel = p.relative_to(site_dir).as_posix()
        raw = p.read_text(encoding="utf-8")
        texts[rel] = raw
        check_balanced_brackets(raw, rel, errors)

    all_src = "\n".join(texts.values())
    badge = texts["src/components/StatusBadge.jsx"]

    # Stage 1 invariants.
    for needle, label in [
        ("useState<", "TSX useState<...> generic call"),
        ("useMemo<", "TSX useMemo<...> generic call"),
        ("${", "JS/TS template literal interpolation"),
        ("<svg", "inline SVG element in TSX"),
        ("{/*", "JSX block comment"),
    ]:
        if needle not in all_src:
            errors.append(f"missing {label}")

    if not re.search(r"<[A-Z][A-Za-z0-9.]*\s*\n\s+[a-zA-Z]", all_src):
        errors.append("missing multi-line JSX opening tag")
    if "{..." not in badge:
        errors.append("src/components/StatusBadge.jsx: missing spread props {...rest}")
    if "style={{" not in badge:
        errors.append("src/components/StatusBadge.jsx: missing inline style={{ ... }}")

    if stage >= 2:
        table = texts["src/components/DataTable.tsx"]
        for needle, label in [
            ("export function DataTable<T extends", "generic DataTable<T extends ...>"),
            ("<K extends", "arrow generic <K extends ...>"),
            ("<>", "JSX fragment opener <>"),
            ("</>", "JSX fragment closer </>"),
            (".map(", ".map(...) rendering"),
        ]:
            if needle not in all_src:
                errors.append(f"stage >= 2 requires {label}")
        if "SolarDial.Legend" not in all_src:
            errors.append("stage >= 2 requires dotted component SolarDial.Legend")
        if "<DataTable<Station>" not in texts["src/App.tsx"]:
            errors.append("stage >= 2 requires generic component call <DataTable<Station> in App.tsx")
        if "<" not in texts["src/types.ts"] or ">=" not in texts["src/types.ts"]:
            errors.append("stage >= 2 requires relational < and >= comparisons in src/types.ts")
        if "DataTable" not in table:
            errors.append("missing DataTable implementation")

    if stage >= 3:
        for needle, label in [
            ("ThemeMode", "ThemeMode type"),
            ("useEffect", "useEffect keyboard handler"),
            ("exportStationsCsv", "CSV export helper"),
            ("aria-live", "aria-live accessibility attribute"),
        ]:
            if needle not in all_src:
                errors.append(f"stage 3 requires {label}")
        if "&mdash;" not in all_src and "&#176;" not in all_src:
            errors.append("stage 3 requires HTML entity (&mdash; or &#176;) in JSX")
        if "/[\"\\n,]/g" not in texts["src/types.ts"]:
            errors.append("stage 3 requires regex literal in exportStationsCsv")

    return errors


def main() -> int:
    ap = argparse.ArgumentParser(description="Verify Solstice React TSX/JSX project")
    ap.add_argument("--stage", type=int, required=True, choices=range(1, 4))
    ap.add_argument("--dir", type=Path, required=True)
    args = ap.parse_args()

    errors = verify(args.dir, args.stage)
    if errors:
        print(f"verify_react (stage {args.stage}): FAILED ({len(errors)} error(s))", file=sys.stderr)
        for err in errors:
            print(f"  - {err}", file=sys.stderr)
        return 1
    print(f"verify_react (stage {args.stage}): OK")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
