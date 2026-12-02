# Porting Endless Portals to Minecraft 26.3

This document is the single source of truth for the port. It doubles as a brief for anyone
(or any coding agent) continuing the work with a compiler available.

## Status

| Area | State | Notes |
| --- | --- | --- |
| Branch, Gradle, Loom, Java 25 | Done | Fabric Loader 0.20.1, Loom 1.19-SNAPSHOT, Fabric API 0.167.0+26.3, Gradle 9.8.2 |
| Forge / Architectury | Removed | Fabric-only; `common/` and `fabric/` are compiled into one mod |
| `:26.3-fabric:build` | Compiles | Gameplay source from `origin/mojmaps/1.21.8` is migrated far enough to produce the 26.3 Fabric jar; runtime behavior is still unverified |
| `fabric.mod.json` | 26.3 metadata overlay added | Optional Mod Menu and EIV entrypoints are excluded; runtime loading is not yet validated |
| Access widener and mixins | Actively being ported | Runtime testing has found stale targets; the failing `FireBlock` hook now targets the 26.3 fire-spread gate |
| CI, release, dependency check | Done | See `.github/workflows` |
| Branding (display name, README, icon) | Done | Mod id stays `infinity` |
| Datapack folder names | Done by `apply.sh` | `loot_tables` to `loot_table`, `tags/blocks` to `tags/block`, and so on |
| Infinity Bookshelf | Not included in the 26.3 build | Its source remains part of the isolated legacy source tree |
| **Gameplay Java sources** | **Partially ported** | Mojang-mapped 1.21.8 source is selected for 26.3; compile errors remain across worldgen, rendering, recipes, effects, and registries |
| Custom worldgen features | Feature interface migrated | Replaced `FeaturePlaceContext`/`FeatureConfiguration` with direct 26.3 `Feature` codecs and migrated feature-type registration; datapack loading and runtime behavior are unverified |
| Legacy custom entity layers | Removed where API was retired | Slime core and entity tint overlays need a native 26.3 submit-pipeline implementation; current renderer fallback is not feature-equivalent |
| JSON content formats | Not validated | Existing datapack content and custom registry codecs must be checked against 26.3 |
| Optional integrations | Disabled on 26.3 | Create, CC: Tweaked, Gravity Changer, EMI, Mod Menu, Cloth Config |

The current 26.3 source is not a bootstrap: it contains the restored gameplay implementation.
However, it does not compile yet and has not been runtime-tested. In particular, 26.3 replaced
the configured-feature worldgen model and entity rendering pipeline; those areas require a
real migration rather than package renames.

Run `python3 tools/ci/check_metadata.py --progress` for a live count of files still on old names.

## Porting source baseline

The active 26.3 source baseline is the repository's `origin/mojmaps/1.21.8` implementation in
`src/main/java/net/lerariemann/infinity`. The existing `net/codexarchonic` source tree remains
selected for older targets. The baseline preserves the mod ID `infinity` and its data namespace;
the generated datapack formats and world/dimension behavior still need migration and testing.

## Current 26.3 blockers

The custom `Feature` implementations now use 26.3's direct `place(WorldGenLevel, ChunkGenerator,
RandomSource, BlockPos)` contract and feature-type `MapCodec` registry. The 26.3 jar also
replaces the density-function evaluator, surface-rule context, and rendering submission APIs;
those ports remain incomplete. Runtime dimension registration and datapack compatibility are
unverified. Do not claim a playable release until `:26.3-fabric:build` and an in-game
world/datapack smoke test both pass.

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
