#!/usr/bin/env python3
"""Compare this project's toolchain with the official Fabric example mod."""
import argparse
import os
import re
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
BASE = "https://raw.githubusercontent.com/FabricMC/fabric-example-mod/main/"


def fetch(path: str) -> str:
    req = urllib.request.Request(BASE + path, headers={"User-Agent": "endless-portals-ci"})
    with urllib.request.urlopen(req, timeout=30) as resp:
        return resp.read().decode()


def parse_props(text: str) -> dict:
    out = {}
    for line in text.splitlines():
        if "=" in line and not line.lstrip().startswith("#"):
            k, v = line.split("=", 1)
            out[k.strip()] = v.strip()
    return out


def gradle_version(text: str) -> str:
    m = re.search(r"gradle-([\d.]+)-bin\.zip", text)
    return m.group(1) if m else "?"


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--summary")
    ap.add_argument("--report")
    args = ap.parse_args()

    mine = parse_props((ROOT / "gradle.properties").read_text())
    latest = parse_props(fetch("gradle.properties"))
    my_gradle = gradle_version((ROOT / "gradle/wrapper/gradle-wrapper.properties").read_text())
    latest_gradle = gradle_version(fetch("gradle/wrapper/gradle-wrapper.properties"))

    rows = [
        ("Minecraft", mine.get("minecraft_version", "?"), latest.get("minecraft_version", "?")),
        ("Fabric Loader", mine.get("loader_version", "?"), latest.get("loader_version", "?")),
        ("Fabric Loom", mine.get("loom_version", "?"), latest.get("loom_version", "?")),
        ("Fabric API", mine.get("fabric_api_version", "?"), latest.get("fabric_api_version", "?")),
        ("Gradle", my_gradle, latest_gradle),
    ]
    outdated = [r for r in rows if r[1] != r[2]]

    lines = ["## Toolchain versions", "", "| Component | This project | Fabric template | Status |", "| --- | --- | --- | --- |"]
    for name, mine_v, latest_v in rows:
        status = "up to date" if mine_v == latest_v else "**update available**"
        lines.append(f"| {name} | `{mine_v}` | `{latest_v}` | {status} |")
    lines.append("")
    if any(r[0] == "Minecraft" for r in outdated):
        lines.append("A newer Minecraft version is the template default. Update `minecraft_version` first, then the rest, and read the Fabric porting notes before bumping.")
    lines.append("_Source of truth: https://github.com/FabricMC/fabric-example-mod_")
    report = "\n".join(lines) + "\n"

    print(report)
    if args.summary:
        with open(args.summary, "a", encoding="utf-8") as fh:
            fh.write(report)
    if args.report:
        Path(args.report).write_text(report, encoding="utf-8")
    out = os.environ.get("GITHUB_OUTPUT")
    if out:
        with open(out, "a", encoding="utf-8") as fh:
            fh.write(f"outdated={'true' if outdated else 'false'}\n")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
