#!/usr/bin/env python3
"""Consistency checks for the mod metadata, plus an informational port-progress report.

Fails (exit 1) when:
  * fabric.mod.json disagrees with gradle.properties (Minecraft, loader, Java)
  * a mixin config lists a class that has no source file
  * a mixin config still targets a Java level below 25

With --progress it only prints a Markdown "port progress" table (never fails).
"""
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
JAVA_ROOTS = [ROOT / "common/src/main/java", ROOT / "fabric/src/main/java"]
RES_ROOTS = [ROOT / "common/src/main/resources", ROOT / "fabric/src/main/resources"]

# Imports that only exist under Yarn names (or Architectury). Mojang-named packages
# such as net.minecraft.world.level.* or net.minecraft.core.* are never matched.
YARN_PREFIXES = (
    "dev.architectury.",
    "net.minecraft.block.", "net.minecraft.entity.", "net.minecraft.item.", "net.minecraft.registry.",
    "net.minecraft.text.", "net.minecraft.particle.", "net.minecraft.sound.", "net.minecraft.state.",
    "net.minecraft.fluid.", "net.minecraft.loot.", "net.minecraft.recipe.", "net.minecraft.predicate.",
    "net.minecraft.potion.", "net.minecraft.stat.", "net.minecraft.structure.", "net.minecraft.village.",
    "net.minecraft.command.", "net.minecraft.screen.", "net.minecraft.enchantment.", "net.minecraft.advancement.",
    "net.minecraft.scoreboard.", "net.minecraft.inventory.",
    "net.minecraft.util.math.", "net.minecraft.util.hit.", "net.minecraft.util.shape.", "net.minecraft.util.Identifier",
    "net.minecraft.util.ActionResult", "net.minecraft.util.Hand", "net.minecraft.util.Formatting",
    "net.minecraft.util.WorldSavePath",
    "net.minecraft.world.gen.", "net.minecraft.world.biome.", "net.minecraft.world.dimension.", "net.minecraft.world.poi.",
    "net.minecraft.world.World", "net.minecraft.world.WorldAccess", "net.minecraft.world.BlockView",
    "net.minecraft.world.WorldView", "net.minecraft.world.TeleportTarget", "net.minecraft.world.BlockLocating",
    "net.minecraft.server.world.", "net.minecraft.server.command.", "net.minecraft.server.network.ServerPlayerEntity",
    "net.minecraft.nbt.NbtCompound", "net.minecraft.nbt.NbtList", "net.minecraft.nbt.NbtElement", "net.minecraft.nbt.NbtString",
    "net.minecraft.nbt.NbtInt", "net.minecraft.nbt.NbtLong", "net.minecraft.nbt.NbtDouble", "net.minecraft.nbt.NbtFloat",
    "net.minecraft.nbt.NbtByte", "net.minecraft.nbt.NbtShort", "net.minecraft.nbt.StringNbtReader",
    "net.minecraft.client.render.", "net.minecraft.client.network.", "net.minecraft.client.option.",
    "net.minecraft.client.world.", "net.minecraft.client.sound.", "net.minecraft.client.gui.screen.",
    "net.minecraft.client.MinecraftClient", "net.minecraft.network.PacketByteBuf", "net.minecraft.network.packet.",
)
IMPORT_RE = re.compile(r"^import (?:static )?([\w.]+)", re.M)


def err(msg, file=None):
    prefix = f"::error file={file}::" if file else "::error::"
    print(prefix + msg)


def uses_legacy_names(text):
    return any(name.startswith(YARN_PREFIXES) for name in IMPORT_RE.findall(text))


def props():
    out = {}
    for line in (ROOT / "gradle.properties").read_text().splitlines():
        if "=" in line and not line.lstrip().startswith("#"):
            k, v = line.split("=", 1)
            out[k.strip()] = v.strip()
    return out


def java_files():
    for base in JAVA_ROOTS:
        if base.exists():
            yield from base.rglob("*.java")


def progress():
    total = 0
    legacy = 0
    for f in java_files():
        total += 1
        text = f.read_text(errors="ignore")
        if uses_legacy_names(text):
            legacy += 1
    done = total - legacy
    pct = (100 * done / total) if total else 0
    print("### Port progress (heuristic)")
    print()
    print("| Java files | Still on Yarn/Architectury imports | Looks ported |")
    print("| ---: | ---: | ---: |")
    print(f"| {total} | {legacy} | {done} ({pct:.0f}%) |")
    print()
    print("_Heuristic: counts files that still import `dev.architectury.*` or Yarn-style `net.minecraft.*` packages._")


def main():
    if "--progress" in sys.argv:
        progress()
        return 0

    failed = False
    p = props()
    mod = json.loads((ROOT / "fabric/src/main/resources/fabric.mod.json").read_text())
    deps = mod.get("depends", {})

    mc = p.get("minecraft_version", "")
    mc_dep = deps.get("minecraft", "")
    if mc and mc_dep.lstrip("~>=^ ") != mc and not mc.startswith(mc_dep.lstrip("~>=^ ")):
        err(f"fabric.mod.json depends on minecraft '{mc_dep}' but gradle.properties has {mc}", "fabric/src/main/resources/fabric.mod.json")
        failed = True

    loader = p.get("loader_version", "")
    loader_dep = deps.get("fabricloader", "").lstrip("~>=^ ")
    if loader and loader_dep and loader_dep != loader:
        err(f"fabric.mod.json requires fabricloader '{deps.get('fabricloader')}' but gradle.properties has {loader}", "fabric/src/main/resources/fabric.mod.json")
        failed = True

    if not str(deps.get("java", "")).replace(">=", "").strip() == "25":
        err("fabric.mod.json must require java >=25 for Minecraft 26.x", "fabric/src/main/resources/fabric.mod.json")
        failed = True

    # Mixin configs
    for res in RES_ROOTS:
        if not res.exists():
            continue
        for cfg in res.glob("*.mixins.json"):
            data = json.loads(cfg.read_text())
            pkg = data.get("package", "")
            level = data.get("compatibilityLevel", "")
            m = re.match(r"JAVA_(\d+)", level)
            if m and int(m.group(1)) < 25:
                err(f"{cfg.name}: compatibilityLevel {level} should be JAVA_25", str(cfg.relative_to(ROOT)))
                failed = True
            names = list(data.get("mixins", [])) + list(data.get("client", [])) + list(data.get("server", []))
            for n in names:
                outer = n.split("$")[0].replace(".", "/")
                rel = pkg.replace(".", "/") + "/" + outer + ".java"
                if not any((base / rel).exists() for base in JAVA_ROOTS):
                    err(f"{cfg.name}: mixin '{n}' has no source file ({rel})", str(cfg.relative_to(ROOT)))
                    failed = True
            plugin = data.get("plugin")
            if plugin:
                rel = plugin.replace(".", "/") + ".java"
                if not any((base / rel).exists() for base in JAVA_ROOTS):
                    err(f"{cfg.name}: plugin '{plugin}' has no source file", str(cfg.relative_to(ROOT)))
                    failed = True

    # Entrypoints must exist
    for kind, classes in mod.get("entrypoints", {}).items():
        for c in classes:
            cls = c if isinstance(c, str) else c.get("value", "")
            rel = cls.replace(".", "/") + ".java"
            if not any((base / rel).exists() for base in JAVA_ROOTS):
                print(f"::warning file=fabric/src/main/resources/fabric.mod.json::{kind} entrypoint '{cls}' has no source file (optional integrations may have been removed)")

    if failed:
        return 1
    print("Metadata OK")
    return 0


if __name__ == "__main__":
    sys.exit(main())
