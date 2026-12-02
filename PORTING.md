# Porting Endless Portals to Minecraft 26.3

This document is the single source of truth for the port. It doubles as a brief for anyone
(or any coding agent) continuing the work with a compiler available.

## Status

| Area | State | Notes |
| --- | --- | --- |
| Branch, Gradle, Loom, Java 25 | Done | Fabric Loader 0.20.1, Loom 1.19-SNAPSHOT, Fabric API 0.167.0+26.3, Gradle 9.8.2 |
| Forge / Architectury | Removed | Fabric-only; `common/` and `fabric/` are compiled into one mod |
| `fabric.mod.json`, mixin Java level | Done | |
| Access widener | Ported, unverified | Names translated to Mojang names by hand; verify against 26.3 |
| CI, release, dependency check | Done | See `.github/workflows` |
| Branding (display name, README, icon) | Done | Mod id stays `infinity` |
| Datapack folder names | Done by `apply.sh` | `loot_tables` to `loot_table`, `tags/blocks` to `tags/block`, and so on |
| Infinity Bookshelf | Written, **never compiled** | `bookshelf/` package, self-contained |
| **Java sources (about 200 files)** | **Not ported** | Still 1.20.1 + Yarn + Architectury |
| JSON content formats | Not ported | Recipes, loot tables, advancements, item models |
| Optional integrations | Disabled | Create, CC: Tweaked, Gravity Changer, EMI, Mod Menu, Cloth Config |

Run `python3 tools/ci/check_metadata.py --progress` for a live count of files still on old names.

## Why the Java sources were not rewritten by hand

Minecraft 26.1 removed obfuscation, and Fabric stopped maintaining Yarn from that version on.
Every Minecraft class and method in this mod is written in Yarn names and has to be renamed to
Mojang's names (`ServerWorld` to `ServerLevel`, `PlayerEntity` to `Player`, `NbtCompound` to
`CompoundTag`, `Text` to `Component`, and thousands of method and field names).
Fabric's own guidance is to use tooling for that, then review the result:

- **Loom `migrateMappings`**, or
- **Ravel**, an IntelliJ IDEA plugin (this is what Fabric API itself used).

Both need a working build, network access to download mappings, and a compiler.
Doing it by hand without one would just produce a large amount of plausible-looking code with errors nobody can see.

## Recommended path

The mod is on 1.20.1, which is six Minecraft versions behind. Do it in this order:

1. **Start from a newer source if you can.** The upstream project (Infinite Dimensions) already publishes
   1.21.x builds, which carry most of the 1.20.1 to 1.21 migration (data components, networking payloads,
   registry changes). Porting from a 1.21.x source is much less work than from 1.20.1.
2. **Migrate Yarn to Mojang names** on the last obfuscated version you reach (1.21.11 is the last one)
   using Loom `migrateMappings` or Ravel. Review mixins by hand; neither tool is reliable there.
3. **Bump to 26.3** with the build files already on this branch and fix compiler errors package by package.
4. **Re-enable integrations** only when a 26.3 build of each exists.

If you stay on this 1.20.1 source instead, do steps 2 and 3 in one pass and expect far more changes.

## Package checklist

Work leaf packages first, so each step compiles against the one before it.

1. `util`, `util/core`, `util/config`: IO, NBT helpers, `PlatformMethods` (replace every `@ExpectPlatform` with a direct Fabric implementation)
2. `registry/core`, `registry/var`: replace Architectury `DeferredRegister` / `RegistrySupplier` (register directly, or keep a thin local wrapper so `.get()` call sites keep working)
3. `block`, `block/entity`, `item`, `entity`: components, `ValueInput`/`ValueOutput`, `setId`
4. `dimensions`, `features`, `structure`, `options`: world generation and runtime dimension creation
5. `access`, `mixin`: all about 60 mixins, retarget every one
6. `iridescence`, `compat`, `fluids`, client rendering

## What changed between 1.20.1 and 26.3 (the parts that hit this mod)

- **Names.** Mojang mappings everywhere. `Identifier` is the type for ids (it was `ResourceLocation` in Mojang names until 1.21.10).
- **Java 25** and Gradle 9. Loom plugin id is `net.fabricmc.fabric-loom`; no `mappings` line; `implementation` instead of `modImplementation`.
- **Items.** NBT on `ItemStack` is gone; use data components (`ItemStack.set(DataComponents.X, ...)`). Keys, biome bottles, chromatic items and the F4 item all store data in NBT today.
- **Registration.** Blocks and items need their registry key set in their properties (`.setId(ResourceKey)`); block items also need `.useBlockDescriptionPrefix()`.
- **Block entities.** Save and load with `ValueOutput` / `ValueInput` instead of raw NBT.
- **Networking.** Packets are `CustomPacketPayload` records with a `StreamCodec`; see `ModPayloads`.
- **Resource formats.** Folder names are singular (`recipe`, `loot_table`, `tags/block`, ...). Recipe results use `id`. Every item needs a model definition in `assets/<ns>/items/`. Existing structure `.nbt` files are upgraded by the game's DataFixer when loaded.
- **Rendering.** Fog, post-effect and render-pipeline code was reworked. The client mixins (`BackgroundRendererMixin`, `PostEffectProcessorMixin`, `GameRendererMixin`, `WorldRendererMixin`, `LivingEntityRendererMixin`) will need redesign, not just renaming. Block colour animation is easier with animated textures (as the Infinity Bookshelf does).
- **Worldgen.** Surface rules, density functions, placement modifiers and structure types all changed shape; the dimension code (`RandomNoisePreset`, `RandomStructure`, `DimensionGrabber`) needs the closest attention.
- **Runtime dimension registration** is the hardest part. The mod unfreezes registries and adds levels while the server runs (`dynreg.mixins.json`, `MinecraftServerMixin`). Upstream has said this is what slows their own 26.x work. Expect to redesign this part, and look at how libraries that create dimensions at runtime handle current Minecraft versions before reusing the old mixins.

## Infinity Bookshelf

Everything for the block lives in `common/src/main/java/net/lerariemann/infinity/bookshelf/`:

| File | Purpose |
| --- | --- |
| `ModBookshelf` | Registers block, block item and the creative tab entry; called from `InfinityMod.init()` by `apply.sh` |
| `InfinityBookshelfBlock` | Right-click spits out a book and plays sound and particles |
| `BookGenerator` | Random names and contents; builds the signed book (`WrittenBookContent`) |
| `DimensionBookLookup` | Reads `translation_tables.json` to find the book that opened a dimension |

Assets: blockstate, block model, item definition, two animated hue-cycling textures (`.png.mcmeta`), loot table, recipe, lang keys.

The classes only depend on vanilla and Fabric API, so they are the best place to learn what 26.3 expects.
Known risks to check first when they fail to compile:

- `ResourceKey#identifier()` (may still be named `location()` in your mappings)
- `InteractionResult.SUCCESS_SERVER`
- `Item.Properties#useBlockDescriptionPrefix()`
- `ItemGroupEvents.modifyEntriesEvent(...)` package and signature in Fabric API 0.167.0
- `WrittenBookContent` constructor and `Filterable.passThrough`

## Verifying a build

```bash
./gradlew build          # compiles, shows up to 10,000 errors in one run
./gradlew runClient      # smoke test: new world, craft the bookshelf, right-click it
./gradlew runServer
```

In the game:

1. Right-click the Infinity Bookshelf in the Overworld: a signed book pops out.
2. Throw that book into a Nether portal: it becomes an Endless Portal.
3. Go through, find or craft another Infinity Bookshelf, right-click it: you get the original book back.
