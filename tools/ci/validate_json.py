#!/usr/bin/env python3
"""Validate JSON resources.

Hard errors: fabric.mod.json, *.mixins.json, pack.mcmeta, lang files, *.png.mcmeta.
Warnings: every other JSON under assets/ and data/.
config/ is skipped on purpose: the mod ships templates with %placeholders%.
"""
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
RES_ROOTS = [ROOT / "common/src/main/resources", ROOT / "fabric/src/main/resources"]
STRICT_SUFFIXES = (".mixins.json", ".png.mcmeta")
STRICT_NAMES = {"fabric.mod.json", "pack.mcmeta"}


def is_strict(path: Path) -> bool:
    return path.name in STRICT_NAMES or path.name.endswith(STRICT_SUFFIXES) or "lang" in path.parts


def main() -> int:
    errors = warnings = checked = 0
    for res in RES_ROOTS:
        if not res.exists():
            continue
        for path in list(res.rglob("*.json")) + list(res.rglob("*.mcmeta")):
            rel = path.relative_to(ROOT)
            parts = path.relative_to(res).parts
            if parts and parts[0] == "config":
                continue
            checked += 1
            try:
                json.loads(path.read_text(encoding="utf-8"))
            except Exception as exc:  # noqa: BLE001
                level = "error" if is_strict(path) else "warning"
                print(f"::{level} file={rel}::invalid JSON: {exc}")
                if level == "error":
                    errors += 1
                else:
                    warnings += 1
    print(f"Checked {checked} JSON files: {errors} errors, {warnings} warnings")
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
