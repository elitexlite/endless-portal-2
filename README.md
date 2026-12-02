<div align="center">

<img src="docs/images/endless-portals.png" alt="Endless Portals portal gameplay" width="720" />

# Endless Portals

**Write a book. Throw it into a portal. Step into a world that has never existed before.**

[![Build](https://github.com/elitexlite/endless-portal-2/actions/workflows/build.yml/badge.svg?branch=26.3)](https://github.com/elitexlite/endless-portal-2/actions/workflows/build.yml)
[![Minecraft](https://img.shields.io/badge/Minecraft-26.3-62B47A?logo=minecraft&logoColor=white)](https://www.minecraft.net/)
[![Fabric](https://img.shields.io/badge/Fabric-0.20.1%2B-DBD0B4)](https://fabricmc.net/)
[![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)](https://adoptium.net/)
[![License](https://img.shields.io/badge/License-LGPL--3.0--or--later-blue)](LICENSE)

</div>

> [!WARNING]
> **Status of the `26.3` branch: builds successfully; in-game testing is still in progress.**
> The build system, metadata, CI, gameplay source and Infinity Bookshelf target Minecraft 26.3.
> See [PORTING.md](PORTING.md) for exactly what is done and what remains.

---

## What is Endless Portals?

Endless Portals brings an endless supply of randomly generated dimensions into Minecraft, inspired by the 2020 April Fools' snapshot *20w14infinite*.
Every dimension has its own terrain, biomes, blocks, structures, mobs and atmosphere, and they can be created while the game is running (runtime generation is a configurable rule).

It is a rebrand and continuation of the **Infinite Dimensions** mod by Lera Riemann and cassiancc (see [Credits](#credits-and-license)).

## How it works

The text on page one of a book is hashed into a dimension id, so the same words always lead to the same place.

```mermaid
flowchart LR
    A[Write a book] --> B[Throw it into a Nether portal]
    B --> C[SHA-256 of page one text]
    C --> D[Dimension id: generated_N]
    D --> E{Exists already?}
    E -- yes --> F[Portal links to it]
    E -- no --> G[Generate terrain, biomes, structures, mobs]
    G --> F
    F --> H[Step through]
```

- **Books open portals.** A written or writable book thrown into a Nether portal turns it into an Endless Portal.
- **Same words, same world.** Within a given world and configuration, the same text always leads to the same dimension.
- **A blank book** leads to a special `missingno` dimension, and a few secret phrases lead to hand-made Easter egg dimensions.
- **Keys** (the Transfinite Key item) store a destination, and the mod can optionally require a key to open portals.
- **Commands.** `/warp text`, `/warp id` and `/warp existing` do the same as writing the text in a book.
- **Time bombs** can delete a dimension again.
- Dimension origins are recorded in `translation_tables.json` inside the world's `datapacks/infinity` folder.

## Infinity Bookshelf

A new block that glows and cycles through every colour of the rainbow, unlike a normal bookshelf.

| Where you are | What a right-click gives you |
| --- | --- |
| Overworld, Nether, End and any non-Endless dimension | A brand-new, randomly generated, randomly named, **signed** book. Page one seeds a dimension, so each book is a ready-made key to a new world. |
| Inside an Endless Portals dimension | **The book that opened the portal to that dimension**, with its original text, so you can bring it back and reopen the way. If the dimension was opened without a book (key, command, chance), you get a note saying so. |

- Craft it with 4 amethyst shards, 4 books and a bookshelf.
- It is mined fastest with an axe and drops itself.
- It gives off light (level 9), and its textures are animated.

## Requirements

| Component | Version |
| --- | --- |
| Minecraft | 26.3 |
| Fabric Loader | 0.20.1 or newer |
| Fabric API | 0.167.0+26.3 or newer |
| Java | 25 or newer |

Optional: Mod Menu and Cloth Config for an in-game config screen (once builds for 26.3 are available).

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 26.3.
2. Drop **Fabric API** and the Endless Portals jar into your `mods` folder.
3. Start the game. Default configuration files are unpacked on first launch.

> [!NOTE]
> Worlds from the 1.20.1 version keep their `infinity` dimension ids, but moving a world across six Minecraft versions is never risky-free. **Back up before you try.**

## Building from source

```bash
git clone https://github.com/elitexlite/endless-portal-2.git
cd endless-portal-2
git switch 26.3
./gradlew build          # needs JDK 25
./gradlew runClient      # development client
```

The mod jar is written to `build/libs/`.

### Continuous integration

| Workflow | Trigger | What it does |
| --- | --- | --- |
| [Build](.github/workflows/build.yml) | push, pull request, weekly | Uses the commit message as the run title for pushes and the pull-request title for PR checks. Validates the Gradle wrapper, metadata and JSON, builds on JDK 25, annotates compiler errors, uploads the jar and the full build log, and reports port progress in the job summary. |
| [Dependency check](.github/workflows/dependency-check.yml) | weekly | Compares Minecraft, Loader, Loom, Fabric API and Gradle with the official Fabric template and keeps one tracking issue up to date. |
| [Release](.github/workflows/release.yml) | tag `v*` | Builds, creates a GitHub release with generated notes and optionally publishes to Modrinth and CurseForge when `MODRINTH_TOKEN` / `CURSEFORGE_TOKEN` and the `MODRINTH_ID` / `CURSEFORGE_ID` variables are set. |

Dependabot keeps GitHub Actions and Gradle dependencies fresh.

## Project layout

| Path | Contents |
| --- | --- |
| `common/src/main/java` | Gameplay code: dimensions, blocks, entities, mixins, registry |
| `fabric/src/main/java` | Fabric entrypoints and platform code |
| `common/src/main/resources` | Assets, data, configs, mixin configs, access widener |
| `net/lerariemann/infinity/bookshelf` | Infinity Bookshelf |
| `tools/ci` | Scripts used by the workflows |
| `PORTING.md` | Port status and migration guide |

The mod id stays `infinity` on purpose: it keeps existing worlds, datapacks and resource packs working.

## Contributing

Issues and pull requests are welcome. The most valuable help right now is porting packages listed in [PORTING.md](PORTING.md): pick one, make it compile, and let CI tell you what is next.

## Credits and license

- **Infinite Dimensions** by [Lera Riemann](https://github.com/LeraRiemann) and cassiancc is the foundation of this project. Endless Portals would not exist without their work.
- Endless Portals is a fork and continuation maintained by [elitexlite](https://github.com/elitexlite).
- Licensed under the **GNU Lesser General Public License v3.0 or later**. See [LICENSE](LICENSE).

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.
