package net.lerariemann.infinity.registry.core;

import net.lerariemann.infinity.util.registry.DeferredRegister;
import net.lerariemann.infinity.util.registry.RegistrySupplier;
import net.lerariemann.infinity.InfinityMod;
import net.lerariemann.infinity.util.InfinityMethods;
import net.lerariemann.infinity.util.PlatformMethods;
import net.lerariemann.infinity.block.custom.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import static net.lerariemann.infinity.InfinityMod.MOD_ID;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(MOD_ID, Registries.BLOCK);

    public static ResourceKey<Block> registryKey(String s) {
        ResourceLocation id = InfinityMethods.getId(s);
        return ResourceKey.create(Registries.BLOCK, id);
    }

    public static BlockBehaviour.Properties create(String id) {
        return BlockBehaviour.Properties.of().setId(registryKey(id));
    }

    public static BlockBehaviour.Properties copy(String id, Block block) {
        return BlockBehaviour.Properties.ofFullCopy(block).setId(registryKey(id));
    }

    private static Block vanillaBlock(String name) {
        return BuiltInRegistries.BLOCK.getValue(ResourceLocation.parse("minecraft:" + name));
    }

    public static final RegistrySupplier<Block> COSMIC_ALTAR = BLOCKS.register("cosmic_altar", () ->
            new CosmicAltarBlock(copy("cosmic_altar",Blocks.NETHERITE_BLOCK).lightLevel(state -> 15).noOcclusion()));
    public static final RegistrySupplier<Block> ALTAR = BLOCKS.register("altar", () ->
            new AltarBlock(copy("altar",Blocks.STONE).noOcclusion().lightLevel(state -> state.getValue(AltarBlock.FLOWER) ? 15 : 0)));
    public static final RegistrySupplier<Block> ANT = BLOCKS.register("ant", () ->
            new AntBlock(copy("ant", vanillaBlock("white_concrete"))));
    public static final RegistrySupplier<Block> BOOK_BOX = BLOCKS.register("book_box", () ->
            new BookBoxBlock(copy("book_box",Blocks.BOOKSHELF)));
    public static final RegistrySupplier<Block> CURSOR = BLOCKS.register("cursor", () ->
            new Block(create("cursor").strength(1.8f).mapColor(MapColor.COLOR_GREEN).sound(SoundType.STONE)));
    public static final RegistrySupplier<Block> PORTAL = BLOCKS.register("neither_portal", () ->
            new InfinityPortalBlock(copy("neither_portal",Blocks.NETHER_PORTAL)));
    public static final RegistrySupplier<Block> NETHERITE_STAIRS = BLOCKS.register("netherite_stairs", () ->
            new ModStairsBlock(Blocks.NETHERITE_BLOCK.defaultBlockState(), copy("netherite_stairs",Blocks.NETHERITE_BLOCK)));
    public static final RegistrySupplier<Block> NETHERITE_SLAB = BLOCKS.register("netherite_slab", () ->
            new SlabBlock(copy("netherite_slab",Blocks.NETHERITE_BLOCK)));
    public static final RegistrySupplier<Block> TIME_BOMB = BLOCKS.register("timebomb", () ->
            new TimeBombBlock(copy("timebomb",Blocks.BEDROCK).noOcclusion().lightLevel(state -> 15)));
    public static final RegistrySupplier<LiquidBlock> IRIDESCENCE = PlatformMethods.getIridBlockForReg();
    public static final RegistrySupplier<Block> BIOME_BOTTLE = BLOCKS.register("biome_bottle", () ->
            new BiomeBottleBlock(copy("biome_bottle",Blocks.BEACON).lightLevel(state -> state.getValue(BiomeBottleBlock.LEVEL))
                    .sound(SoundType.GLASS)));
    public static final RegistrySupplier<Block> IRIDESCENT_WOOL = BLOCKS.register("iridescent_wool", () ->
            new IridescentBlock(copy("iridescent_wool", vanillaBlock("magenta_wool"))));
    public static final RegistrySupplier<Block> IRIDESCENT_CARPET = BLOCKS.register("iridescent_carpet", () ->
            new IridescentBlock.Carpet(copy("iridescent_carpet", vanillaBlock("magenta_carpet"))));
    public static final RegistrySupplier<Block> CHROMATIC_WOOL = BLOCKS.register("chromatic_wool", () ->
            new ChromaticBlock(copy("chromatic_wool", vanillaBlock("magenta_wool"))));
    public static final RegistrySupplier<Block> CHROMATIC_CARPET = BLOCKS.register("chromatic_carpet", () ->
            new ChromaticBlock.Carpet(copy("chromatic_carpet", vanillaBlock("magenta_carpet"))));
    public static final RegistrySupplier<IridescentKelpBlock> IRIDESCENT_KELP = BLOCKS.register("iridescent_kelp", () ->
            new IridescentKelpBlock(copy("iridescent_kelp",Blocks.KELP).mapColor(MapColor.COLOR_MAGENTA)));
    public static final RegistrySupplier<IridescentKelpBlock.Plant> IRIDESCENT_KELP_PLANT = BLOCKS.register("iridescent_kelp_plant", () ->
            new IridescentKelpBlock.Plant(copy("iridescent_kelp_plant",Blocks.KELP).mapColor(MapColor.COLOR_MAGENTA)));
    public static final RegistrySupplier<Block> NOTES_BLOCK = BLOCKS.register("notes_block", () ->
            new NotesBlock(copy("notes_block",Blocks.NOTE_BLOCK).randomTicks()));
    public static final RegistrySupplier<Block> HAUNTED_AIR = BLOCKS.register("haunted_air", () ->
            new HauntedBlock(Blocks.AIR));
//     public static final RegistrySupplier<RailHelper> RAIL_HELPER = BLOCKS.register("rail_helper", () ->
//             new RailHelper(AbstractBlock.Settings.create().strength(-1.0F, 3600000.8F).mapColor(MapColor.CLEAR).dropsNothing().nonOpaque().allowsSpawning(Blocks::never).noBlockBreakParticles().pistonBehavior(PistonBehavior.BLOCK)));

    public static void registerModBlocks() {
        InfinityMod.LOGGER.debug("Registering blocks for " + MOD_ID);
        BLOCKS.register();
    }

    public static void registerFlammableBlocks() {
        PlatformMethods.registerFlammableBlock(ModBlocks.IRIDESCENT_WOOL, 60, 30);
        PlatformMethods.registerFlammableBlock(ModBlocks.IRIDESCENT_CARPET, 20, 60);
        PlatformMethods.registerFlammableBlock(ModBlocks.CHROMATIC_WOOL, 60, 30);
        PlatformMethods.registerFlammableBlock(ModBlocks.CHROMATIC_CARPET, 20, 60);
    }
}