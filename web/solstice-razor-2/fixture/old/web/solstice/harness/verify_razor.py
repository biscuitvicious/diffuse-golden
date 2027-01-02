#!/usr/bin/env python3
"""Build and structural verification for web/solstice/razor (stages 1-3)."""

from __future__ import annotations

import argparse
import subprocess
import sys
from pathlib import Path


def require(text: str, needles: list[str], path: Path, stage: int) -> None:
    for needle in needles:
        if needle not in text:
            raise AssertionError(f"{path}: stage {stage} missing {needle!r}")


def verify_stage(root: Path, stage: int) -> None:
    index_path = root / "Pages" / "Index.cshtml"
    dial_path = root / "Components" / "SolarDial.razor"
    imports_path = root / "Pages" / "_ViewImports.cshtml"

    index_txt = index_path.read_text(encoding="utf-8")
    dial_txt = dial_path.read_text(encoding="utf-8")
    imports_txt = imports_path.read_text(encoding="utf-8")

    require(imports_txt, ["@using", "@addTagHelper"], imports_path, stage)
    require(
        index_txt,
        ["@page", "@model", "@{", "@*", "*@", "@foreach", "@(", "@@"],
        index_path,
        stage,
    )
    require(dial_txt, ["<svg", "@code", "[Parameter]"], dial_path, stage)

    if stage >= 2:
        require(
            index_txt,
            ["@inject", "@if", "} else if", "} else", "@switch", "@:", "<style>", "asp-page"],
            index_path,
            stage,
        )
        require(
            dial_txt,
            ["@onclick", "@bind", "@key", "/// <summary>", "$\""],
            dial_path,
            stage,
        )

    if stage >= 3:
        require(
            index_txt,
            ["@functions", "@section Scripts", "<script>", "application/ld+json", "@media print"],
            index_path,
            stage,
        )
        require(
            dial_txt,
            ["@rendermode", "@attribute", "() =>", "$$\"\"\""],
            dial_path,
            stage,
        )

    subprocess.run(
        ["dotnet", "build", "--nologo", "-v", "q", "--no-restore"],
        cwd=root,
        check=True,
    )


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--stage", type=int, choices=[1, 2, 3], required=True)
    parser.add_argument("--dir", type=Path, default=Path("."))
    args = parser.parse_args()
    root = args.dir.resolve()
    subprocess.run(["dotnet", "build", "--nologo", "-v", "q"], cwd=root, check=True)
    verify_stage(root, args.stage)
    print(f"web/solstice/razor stage {args.stage} verification passed.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
