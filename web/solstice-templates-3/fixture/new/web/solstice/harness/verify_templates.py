#!/usr/bin/env python3
"""Static structural verification for web/solstice/templates (stages 1-3)."""

from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path


def check_balanced(text: str, opener: str, closer: str, label: str, path: Path) -> None:
    o = text.count(opener)
    c = text.count(closer)
    if o != c:
        raise AssertionError(f"{path}: unbalanced {label} ({o} {opener!r} vs {c} {closer!r})")


def verify_jinja(path: Path, stage: int) -> None:
    text = path.read_text(encoding="utf-8")
    check_balanced(text, "{%", "%}", "Jinja statement tags", path)
    check_balanced(text, "{{", "}}", "Jinja expression tags", path)
    check_balanced(text, "{#", "#}", "Jinja comments", path)
    for required in ["{% extends", "{% block", "{% for"]:
        if required not in text:
            raise AssertionError(f"{path}: missing {required!r}")
    if stage >= 2:
        for required in ["| round(", "| default(", "<option"]:
            if required not in text:
                raise AssertionError(f"{path}: stage {stage} missing {required!r}")
        if not re.search(r"\{%-?\s*macro\b", text):
            raise AssertionError(f"{path}: stage {stage} missing macro block")
    if stage >= 3:
        for required in ["{%-", "-%}", "{{-", "-}}", "<style>", "<script>"]:
            if required not in text:
                raise AssertionError(f"{path}: stage {stage} missing {required!r}")


def verify_hbs(path: Path, stage: int) -> None:
    text = path.read_text(encoding="utf-8")
    check_balanced(text, "{{!--", "--}}", "Handlebars block comments", path)
    # Remove block comments before counting {{ / }} so inner `}}` is ignored.
    stripped = re.sub(r"\{\{!--.*?--\}\}", "", text, flags=re.S)
    check_balanced(stripped, "{{{", "}}}", "Handlebars raw tags", path)
    no_raw = stripped.replace("{{{", "").replace("}}}", "")
    check_balanced(no_raw, "{{", "}}", "Handlebars tags", path)
    for pat, label in [(r"\{\{~?#each\b", "#each"), (r"\{\{~?/each~?\}\}", "/each"), (r"\{\{~?#if\b", "#if"), (r"\{\{~?/if~?\}\}", "/if")]:
        if not re.search(pat, text):
            raise AssertionError(f"{path}: missing {label!r}")
    if stage >= 2:
        for required in ["{{!--", "{{> ", "as |", "(gt ", "@index", "this."]:
            if required not in text:
                raise AssertionError(f"{path}: stage {stage} missing {required!r}")
    if stage >= 3:
        for required in ["{{{", "}}}", "{{~", "~}}", "<style>"]:
            if required not in text:
                raise AssertionError(f"{path}: stage {stage} missing {required!r}")


def verify_go(path: Path, stage: int) -> None:
    text = path.read_text(encoding="utf-8")
    check_balanced(text, "{{", "}}", "Go template actions", path)
    if text.count("/*") != text.count("*/"):
        raise AssertionError(f"{path}: unbalanced Go template comment delimiters")
    for required in ["{{range", "{{end}}", "{{if"]:
        if required not in text:
            raise AssertionError(f"{path}: missing {required!r}")
    if stage >= 2:
        for required in ["{{/*", ":=", "| printf", "<option"]:
            if required not in text:
                raise AssertionError(f"{path}: stage {stage} missing {required!r}")
    if stage >= 3:
        for required in ["{{-", "-}}", "define ", "template ", "{{with ", "<style>", "<script>"]:
            if required not in text:
                raise AssertionError(f"{path}: stage {stage} missing {required!r}")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--stage", type=int, choices=[1, 2, 3], required=True)
    parser.add_argument("--dir", type=Path, required=True)
    args = parser.parse_args()

    root: Path = args.dir
    verify_jinja(root / "jinja" / "dashboard.html.j2", args.stage)
    verify_hbs(root / "hbs" / "station_card.hbs", args.stage)
    verify_go(root / "go" / "almanac.gohtml", args.stage)
    print(f"solstice/templates verification (stage {args.stage}): 3/3 passed")
    return 0


if __name__ == "__main__":
    sys.exit(main())
