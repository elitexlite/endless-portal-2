package net.lerariemann.infinity.registry.core;

import dev.architectury.core.item.ArchitecturyBucketItem;
import dev.architectury.core.item.ArchitecturySpawnEggItem;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.lerariemann.infinity.InfinityMod;
import net.lerariemann.infinity.item.*;
import net.lerariemann.infinity.util.PlatformMethods;
import net.lerariemann.infinity.util.core.RandomProvider;
import net.lerariemann.infinity.util.var.ColorLogic;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;

import static net.lerariemann.infinity.InfinityMod.MOD_ID;
import static net.lerariemann.infinity.util.PlatformMethods.*;

@SuppressWarnings("unused")
public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(MOD_ID, Registries.ITEM);
    //block items
    public static final RegistrySupplier<Item> PORTAL_ITEM =
            ITEMS.register(ModBlocks.PORTAL.getId(), () -> new BlockItem(ModBlocks.PORTAL.get(),
                            new Item.Properties().component(ModComponentTypes.COLOR.get(), ColorLogic.defaultPortal)));
    public static final RegistrySupplier<Item> COSMIC_ALTAR_ITEM =
            registerBlockItemAfter(ModBlocks.COSMIC_ALTAR, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.LECTERN, BlockItem::new);
    public static final RegistrySupplier<Item> ALTAR_ITEM =
            registerBlockItemAfter(ModBlocks.ALTAR, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.LECTERN, BlockItem::new);
    public static final RegistrySupplier<Item> ANT_ITEM  =
            registerBlockItemAfter(ModBlocks.ANT, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.LODESTONE, BlockItem::new);
    public static final RegistrySupplier<Item> BOOK_BOX_ITEM =
            registerBlockItemAfter(ModBlocks.BOOK_BOX, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.CHISELED_BOOKSHELF, BlockItem::new);
    public static final RegistrySupplier<Item> CURSOR_ITEM  =
            registerBlockItemAfter(ModBlocks.CURSOR, CreativeModeTabs.COLORED_BLOCKS, Items.PINK_TERRACOTTA, BlockItem::new);
    public static final RegistrySupplier<Item> NETHERITE_SLAB_ITEM =
            registerBlockItemAfter(ModBlocks.NETHERITE_SLAB, CreativeModeTabs.BUILDING_BLOCKS, Items.NETHERITE_BLOCK, BlockItem::new);
    public static final RegistrySupplier<Item> NETHERITE_STAIRS_ITEM =
            registerBlockItemAfter(ModBlocks.NETHERITE_STAIRS, CreativeModeTabs.BUILDING_BLOCKS, Items.NETHERITE_BLOCK, BlockItem::new);
    public static final RegistrySupplier<Item> NOTES_BLOCK_ITEM =
            registerBlockItemAfter(ModBlocks.NOTES_BLOCK, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.NOTE_BLOCK, BlockItem::new);
    public static final RegistrySupplier<Item> TIME_BOMB_ITEM =
            registerBlockItemAfter(ModBlocks.TIME_BOMB, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.VAULT, BlockItem::new);
    public static final RegistrySupplier<Item> IRIDESCENT_WOOL  =
            registerBlockItemAfter(ModBlocks.IRIDESCENT_WOOL, CreativeModeTabs.COLORED_BLOCKS, Items.PINK_WOOL, BlockItem::new);
    public static final RegistrySupplier<Item> IRIDESCENT_CARPET  =
            registerBlockItemAfter(ModBlocks.IRIDESCENT_CARPET, CreativeModeTabs.COLORED_BLOCKS, Items.PINK_CARPET, BlockItem::new);
    public static final RegistrySupplier<ChromaticBlockItem> CHROMATIC_WOOL  =
            registerBlockItemAfter(ModBlocks.CHROMATIC_WOOL, CreativeModeTabs.COLORED_BLOCKS, Items.PINK_WOOL,
                    new Item.Properties(),
                    (p, settings) -> new ChromaticBlockItem(p, new Item.Properties().component(ModComponentTypes.COLOR.get(), ColorLogic.defaultChromatic)));
    public static final RegistrySupplier<ChromaticBlockItem> CHROMATIC_CARPET  =
            registerBlockItemAfter(ModBlocks.CHROMATIC_CARPET, CreativeModeTabs.COLORED_BLOCKS, Items.PINK_CARPET,
                    new Item.Properties(),
                    (p, settings) -> new ChromaticBlockItem(p, new Item.Properties().component(ModComponentTypes.COLOR.get(), ColorLogic.defaultChromatic)));
    public static final RegistrySupplier<Item> BIOME_BOTTLE_ITEM =
            registerBlockItemAfter(ModBlocks.BIOME_BOTTLE, CreativeModeTabs.INGREDIENTS, Items.EXPERIENCE_BOTTLE, BiomeBottleItem::new);
    //spawn eggs
    public static final RegistrySupplier<Item> CHAOS_CREEPER_SPAWN_EGG = ITEMS.register("chaos_creeper_spawn_egg", () ->
            new ArchitecturySpawnEggItem(ModEntities.CHAOS_CREEPER, 0x91BD59, 0x78A7FF,
                    createSpawnEggSettings()));
    public static final RegistrySupplier<Item> CHAOS_SKELETON_SPAWN_EGG = ITEMS.register("chaos_skeleton_spawn_egg", () ->
            new ArchitecturySpawnEggItem(ModEntities.CHAOS_SKELETON, 0xF3CFB9, 0x87A363,
                    createSpawnEggSettings()));
    public static final RegistrySupplier<Item> CHAOS_SLIME_SPAWN_EGG = ITEMS.register("chaos_slime_spawn_egg",  () ->
            new ArchitecturySpawnEggItem(ModEntities.CHAOS_SLIME, 0xFF66FF, 0xAA77DD,
                    createSpawnEggSettings()));
    public static final RegistrySupplier<Item> CHAOS_PAWN_SPAWN_EGG = ITEMS.register("chaos_pawn_spawn_egg", () ->
            new ArchitecturySpawnEggItem(ModEntities.CHAOS_PAWN, 0x222222, 0xFFFFFF,
                    createSpawnEggSettings()));
    public static final RegistrySupplier<Item> ANT_SPAWN_EGG = ITEMS.register("ant_spawn_egg",  () ->
            new ArchitecturySpawnEggItem(ModEntities.ANT, 0x444444, 0xFFFFFF,
                    createSpawnEggSettings()));
    public static final RegistrySupplier<Item> BISHOP_SPAWN_EGG = ITEMS.register("bishop_spawn_egg",  () ->
            new ArchitecturySpawnEggItem(ModEntities.BISHOP, 0, 0xFFFFFF,
                    createSpawnEggSettings()));
    //bucket
    public static final RegistrySupplier<Item> IRIDESCENCE_BUCKET = ITEMS.register("iridescence_bucket", () ->
            new ArchitecturyBucketItem(PlatformMethods.getIridescenceStill(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    //misc
    public static final RegistrySupplier<Item> FOOTPRINT =
            registerItemAfter("footprint", CreativeModeTabs.INGREDIENTS, Items.DISC_FRAGMENT_5, Item::new);
    public static final RegistrySupplier<TransfiniteKeyItem> TRANSFINITE_KEY =
            registerItemAfter("key", CreativeModeTabs.INGREDIENTS, Items.OMINOUS_TRIAL_KEY, TransfiniteKeyItem::new);
    public static final RegistrySupplier<HomeItem> HOME_ITEM =
            registerItemAfter("fine_item", CreativeModeTabs.FOOD_AND_DRINKS, Items.MILK_BUCKET, HomeItem::new,
                    new Item.Properties().component(DataComponents.FOOD,
                            new FoodProperties(0, 0, true, 3f, Optional.empty(), List.of())));
    public static final RegistrySupplier<ChromaticItem> CHROMATIC_MATTER =
            registerItemAfter("chromatic_matter", CreativeModeTabs.INGREDIENTS, Items.DISC_FRAGMENT_5, settings -> new ChromaticItem(deferredIntComponent(ModComponentTypes.COLOR, ColorLogic.defaultChromatic)),
                    new Item.Properties());
    public static final RegistrySupplier<Item> WHITE_MATTER =
            registerItemAfter("white_matter", CreativeModeTabs.INGREDIENTS, Items.DISC_FRAGMENT_5, Item::new);
    public static final RegistrySupplier<Item> BLACK_MATTER =
            registerItemAfter("black_matter", CreativeModeTabs.INGREDIENTS, Items.DISC_FRAGMENT_5, Item::new);
    public static final RegistrySupplier<IridescentStarItem> IRIDESCENT_STAR =
            registerItemAfter("iridescent_star", CreativeModeTabs.INGREDIENTS, Items.NETHER_STAR, IridescentStarItem::new,
                    new Item.Properties().rarity(Rarity.UNCOMMON).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    public static final RegistrySupplier<? extends StarOfLangItem> STAR_OF_LANG =
            registerItemAfter("star_of_lang", CreativeModeTabs.INGREDIENTS, Items.NETHER_STAR, PlatformMethods.getStarOfLangConstructor(),
                    new Item.Properties().component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    public static final RegistrySupplier<F4Item> F4 =
            registerItemAfter("f4", CreativeModeTabs.TOOLS_AND_UTILITIES, Items.WRITABLE_BOOK, F4Item::new,
                    new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final RegistrySupplier<Item> DISC =
            registerItemAfter("disc", CreativeModeTabs.TOOLS_AND_UTILITIES, Items.MUSIC_DISC_PIGSTEP, Item::new,
                    new Item.Properties().rarity(Rarity.RARE));
    public static final RegistrySupplier<Item> IRIDESCENT_POTION =
            registerItemAfter("iridescent_potion", CreativeModeTabs.FOOD_AND_DRINKS, Items.HONEY_BOTTLE, settings ->
                            new IridescentPotionItem(deferredIntComponent(ModComponentTypes.CHARGE, RandomProvider.ruleInt("iridescencePotionLevel"))),
                    new Item.Properties()
                            .rarity(Rarity.UNCOMMON)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    public static final RegistrySupplier<Item> CHROMATIC_POTION =
            registerItemAfter("chromatic_potion", CreativeModeTabs.FOOD_AND_DRINKS, Items.HONEY_BOTTLE, settings ->
                            new IridescentPotionItem(deferredIntComponent(ModComponentTypes.CHARGE, 0)),
                    new Item.Properties());

    public static <T extends Item> RegistrySupplier<T> register(String item, Item.Properties settings, Function<Item.Properties, T> constructor) {
        return ITEMS.register(item, () -> constructor.apply(settings));
    }
    /**
     * Registers an item via Architectury API.
     */
    public static <T extends Item> RegistrySupplier<T> registerItemAfter(String id, ResourceKey<CreativeModeTab> group, Item item,
                                                           Function<Item.Properties, T> constructor, Item.Properties settings) {
        RegistrySupplier<T> registeredItem = register(id, settings, constructor);
        addAfter(registeredItem, group, item);
        return registeredItem;
    }
    public static <T extends Item> RegistrySupplier<T> registerItemAfter(String id, ResourceKey<CreativeModeTab> group, Item item,
                                                           Function<Item.Properties, T> constructor) {
        return registerItemAfter(id, group, item, constructor, new Item.Properties());
    }

    public static <T extends Item> RegistrySupplier<T> registerBlockItem(RegistrySupplier<Block> block, Item.Properties settings,
                                                           BiFunction<Block, Item.Properties, T> constructor) {
        return ITEMS.register(block.getId(), () -> constructor.apply(block.get(), settings));
    }
    /**
     * Registers a BlockItem via Architectury API.
     */
    public static <T extends Item> RegistrySupplier<T> registerBlockItemAfter(RegistrySupplier<Block> block, ResourceKey<CreativeModeTab> group, Item item,
                                                                Item.Properties settings,
                                                                BiFunction<Block, Item.Properties, T> constructor) {
        RegistrySupplier<T> registeredItem = registerBlockItem(block, settings, constructor);
        addAfter(registeredItem, group, item);
        return registeredItem;
    }
    /**
     * Registers a BlockItem through Architectury API.
     */
    public static <T extends Item> RegistrySupplier<T> registerBlockItemAfter(RegistrySupplier<Block> block, ResourceKey<CreativeModeTab> group, Item item,
                                                                BiFunction<Block, Item.Properties, T> constructor) {
        return registerBlockItemAfter(block, group, item, new Item.Properties(), constructor);
    }

    /**
     * Creates item settings for Spawn Egg items.
     */
    public static Item.Properties createSpawnEggSettings() {
        return new Item.Properties().arch$tab(CreativeModeTabs.SPAWN_EGGS);
    }

    public static void registerModItems() {
        addAfter(IRIDESCENCE_BUCKET, CreativeModeTabs.TOOLS_AND_UTILITIES, Items.MILK_BUCKET);
        InfinityMod.LOGGER.debug("Registering items for " + MOD_ID);
        ITEMS.register();
    }
}
