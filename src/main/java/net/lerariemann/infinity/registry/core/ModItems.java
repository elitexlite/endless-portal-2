package net.lerariemann.infinity.registry.core;

import net.lerariemann.infinity.util.registry.DeferredRegister;
import net.lerariemann.infinity.util.registry.RegistrySupplier;
import net.lerariemann.infinity.InfinityMod;
import net.lerariemann.infinity.item.*;
import net.lerariemann.infinity.util.InfinityMethods;
import net.lerariemann.infinity.util.PlatformMethods;
import net.lerariemann.infinity.util.core.RandomProvider;
import net.lerariemann.infinity.util.var.ColorLogic;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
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
                            settings(ModBlocks.PORTAL).component(ModComponentTypes.COLOR.get(), ColorLogic.defaultPortal)));
    public static final RegistrySupplier<Item> COSMIC_ALTAR_ITEM =
            registerBlockItemAfter(ModBlocks.COSMIC_ALTAR, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.LECTERN, BlockItem::new);
    public static final RegistrySupplier<Item> ALTAR_ITEM =
            registerBlockItemAfter(ModBlocks.ALTAR, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.LECTERN, BlockItem::new);
    public static final RegistrySupplier<Item> ANT_ITEM  =
            registerBlockItemAfter(ModBlocks.ANT, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.LODESTONE, BlockItem::new);
    public static final RegistrySupplier<Item> BOOK_BOX_ITEM =
            registerBlockItemAfter(ModBlocks.BOOK_BOX, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.CHISELED_BOOKSHELF, BlockItem::new);
    public static final RegistrySupplier<Item> CURSOR_ITEM  =
            registerBlockItemAfter(ModBlocks.CURSOR, CreativeModeTabs.COLORED_BLOCKS, Items.DYED_TERRACOTTA.pick(net.minecraft.world.item.DyeColor.PINK), BlockItem::new);
    public static final RegistrySupplier<Item> NETHERITE_SLAB_ITEM =
            registerBlockItemAfter(ModBlocks.NETHERITE_SLAB, CreativeModeTabs.BUILDING_BLOCKS, Items.NETHERITE_BLOCK, BlockItem::new);
    public static final RegistrySupplier<Item> NETHERITE_STAIRS_ITEM =
            registerBlockItemAfter(ModBlocks.NETHERITE_STAIRS, CreativeModeTabs.BUILDING_BLOCKS, Items.NETHERITE_BLOCK, BlockItem::new);
    public static final RegistrySupplier<Item> NOTES_BLOCK_ITEM =
            registerBlockItemAfter(ModBlocks.NOTES_BLOCK, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.NOTE_BLOCK, BlockItem::new);
    public static final RegistrySupplier<Item> TIME_BOMB_ITEM =
            registerBlockItemAfter(ModBlocks.TIME_BOMB, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.VAULT, BlockItem::new);
    public static final RegistrySupplier<Item> IRIDESCENT_WOOL  =
            registerBlockItemAfter(ModBlocks.IRIDESCENT_WOOL, CreativeModeTabs.COLORED_BLOCKS, Items.WOOL.pick(net.minecraft.world.item.DyeColor.PINK), BlockItem::new);
    public static final RegistrySupplier<Item> IRIDESCENT_CARPET  =
            registerBlockItemAfter(ModBlocks.IRIDESCENT_CARPET, CreativeModeTabs.COLORED_BLOCKS, Items.CARPET.pick(net.minecraft.world.item.DyeColor.PINK), BlockItem::new);
    public static final RegistrySupplier<ChromaticBlockItem> CHROMATIC_WOOL  =
            registerBlockItemAfter(ModBlocks.CHROMATIC_WOOL, CreativeModeTabs.COLORED_BLOCKS, Items.WOOL.pick(net.minecraft.world.item.DyeColor.PINK),
                    settings(ModBlocks.CHROMATIC_WOOL),
                    (p, settings) -> new ChromaticBlockItem(p, settings(ModBlocks.CHROMATIC_WOOL).component(ModComponentTypes.COLOR.get(), ColorLogic.defaultChromatic)));
    public static final RegistrySupplier<ChromaticBlockItem> CHROMATIC_CARPET  =
            registerBlockItemAfter(ModBlocks.CHROMATIC_CARPET, CreativeModeTabs.COLORED_BLOCKS, Items.CARPET.pick(net.minecraft.world.item.DyeColor.PINK),
                    settings(ModBlocks.CHROMATIC_CARPET),
                    (p, settings) -> new ChromaticBlockItem(p, settings(ModBlocks.CHROMATIC_CARPET).component(ModComponentTypes.COLOR.get(), ColorLogic.defaultChromatic)));
    public static final RegistrySupplier<Item> BIOME_BOTTLE_ITEM =
            registerBlockItemAfter(ModBlocks.BIOME_BOTTLE, CreativeModeTabs.INGREDIENTS, Items.EXPERIENCE_BOTTLE, BiomeBottleItem::new);
    //spawn eggs
    public static final RegistrySupplier<Item> CHAOS_CREEPER_SPAWN_EGG = registerSpawnEgg("chaos_creeper_spawn_egg", ModEntities.CHAOS_CREEPER);
    public static final RegistrySupplier<Item> CHAOS_SKELETON_SPAWN_EGG = registerSpawnEgg("chaos_skeleton_spawn_egg", ModEntities.CHAOS_SKELETON);
    public static final RegistrySupplier<Item> CHAOS_SLIME_SPAWN_EGG = registerSpawnEgg("chaos_slime_spawn_egg", ModEntities.CHAOS_SLIME);
    public static final RegistrySupplier<Item> CHAOS_PAWN_SPAWN_EGG = registerSpawnEgg("chaos_pawn_spawn_egg", ModEntities.CHAOS_PAWN);
    public static final RegistrySupplier<Item> ANT_SPAWN_EGG = registerSpawnEgg("ant_spawn_egg", ModEntities.ANT);
    public static final RegistrySupplier<Item> BISHOP_SPAWN_EGG = registerSpawnEgg("bishop_spawn_egg", ModEntities.BISHOP);
    //bucket
    public static final RegistrySupplier<Item> IRIDESCENCE_BUCKET = ITEMS.register("iridescence_bucket", () ->
            new BucketItem(PlatformMethods.getIridescenceStill().get(), settings("iridescence_bucket").craftRemainder(Items.BUCKET).stacksTo(1)));
    //misc
    public static final RegistrySupplier<Item> FOOTPRINT =
            registerItemAfter("footprint", CreativeModeTabs.INGREDIENTS, Items.DISC_FRAGMENT_5, Item::new);
    public static final RegistrySupplier<TransfiniteKeyItem> TRANSFINITE_KEY =
            registerItemAfter("key", CreativeModeTabs.INGREDIENTS, Items.OMINOUS_TRIAL_KEY, TransfiniteKeyItem::new);
    public static final RegistrySupplier<HomeItem> HOME_ITEM =
            registerItemAfter("fine_item", CreativeModeTabs.FOOD_AND_DRINKS, Items.MILK_BUCKET, HomeItem::new,
                    settings("fine_item").component(DataComponents.FOOD,
                            new FoodProperties(0, 0, true)));
    public static final RegistrySupplier<ChromaticItem> CHROMATIC_MATTER =
            registerItemAfter("chromatic_matter", CreativeModeTabs.INGREDIENTS, Items.DISC_FRAGMENT_5, settings -> new ChromaticItem(deferredIntComponent(ModComponentTypes.COLOR, ColorLogic.defaultChromatic, "chromatic_matter")),
                    settings("chromatic_matter"));

    public static final RegistrySupplier<Item> WHITE_MATTER =
            registerItemAfter("white_matter", CreativeModeTabs.INGREDIENTS, Items.DISC_FRAGMENT_5, Item::new);
    public static final RegistrySupplier<Item> BLACK_MATTER =
            registerItemAfter("black_matter", CreativeModeTabs.INGREDIENTS, Items.DISC_FRAGMENT_5, Item::new);
    public static final RegistrySupplier<IridescentStarItem> IRIDESCENT_STAR =
            registerItemAfter("iridescent_star", CreativeModeTabs.INGREDIENTS, Items.NETHER_STAR, IridescentStarItem::new,
                    settings("iridescent_star").rarity(Rarity.UNCOMMON).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    public static final RegistrySupplier<? extends StarOfLangItem> STAR_OF_LANG =
            registerItemAfter("star_of_lang", CreativeModeTabs.INGREDIENTS, Items.NETHER_STAR, StarOfLangItem::new,
                    settings("star_of_lang").component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    public static final RegistrySupplier<F4Item> F4 =
            registerItemAfter("f4", CreativeModeTabs.TOOLS_AND_UTILITIES, Items.WRITABLE_BOOK, F4Item::new,
                    settings("f4").rarity(Rarity.UNCOMMON));
    public static final RegistrySupplier<Item> DISC =
            registerItemAfter("disc", CreativeModeTabs.TOOLS_AND_UTILITIES, Items.MUSIC_DISC_PIGSTEP, Item::new,
                    settings("disc").rarity(Rarity.RARE));
    public static final RegistrySupplier<Item> IRIDESCENT_POTION =
            registerItemAfter("iridescent_potion", CreativeModeTabs.FOOD_AND_DRINKS, Items.HONEY_BOTTLE, settings ->
                            new IridescentPotionItem(deferredIntComponent(ModComponentTypes.CHARGE, RandomProvider.ruleInt("iridescencePotionLevel"), "iridescent_potion")),
                    settings("iridescent_potion")
                            .rarity(Rarity.UNCOMMON)
                            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    public static final RegistrySupplier<Item> CHROMATIC_POTION =
            registerItemAfter("chromatic_potion", CreativeModeTabs.FOOD_AND_DRINKS, Items.HONEY_BOTTLE, settings ->
                            new IridescentPotionItem(deferredIntComponent(ModComponentTypes.CHARGE, 0, "chromatic_potion")),
                    settings("chromatic_potion"));

    public static <T extends Item> RegistrySupplier<T> register(String item, Item.Properties settings, Function<Item.Properties, T> constructor) {
        return ITEMS.register(item, () -> constructor.apply(settings));
    }
    /**
     * Registers an item and inserts it into its creative tab.
     */
    public static <T extends Item> RegistrySupplier<T> registerItemAfter(String id, ResourceKey<CreativeModeTab> group, Item item,
                                                           Function<Item.Properties, T> constructor, Item.Properties settings) {
        RegistrySupplier<T> registeredItem = register(id, settings, constructor);
        addAfter(registeredItem, group, item);
        return registeredItem;
    }
    public static <T extends Item> RegistrySupplier<T> registerItemAfter(String id, ResourceKey<CreativeModeTab> group, Item item,
                                                           Function<Item.Properties, T> constructor) {
        return registerItemAfter(id, group, item, constructor, settings(id));
    }

    public static <T extends Item> RegistrySupplier<T> registerBlockItem(RegistrySupplier<Block> block, Item.Properties settings,
                                                           BiFunction<Block, Item.Properties, T> constructor) {
        return ITEMS.register(block.getId(), () -> constructor.apply(block.get(), settings.useBlockDescriptionPrefix()));
    }
    /**
     * Registers a block item and inserts it into its creative tab.
     */
    public static <T extends Item> RegistrySupplier<T> registerBlockItemAfter(RegistrySupplier<Block> block, ResourceKey<CreativeModeTab> group, Item item,
                                                                Item.Properties settings,
                                                                BiFunction<Block, Item.Properties, T> constructor) {
        RegistrySupplier<T> registeredItem = registerBlockItem(block, settings, constructor);
        addAfter(registeredItem, group, item);
        return registeredItem;
    }
    /**
     * Registers a block item and inserts it into its creative tab.
     */
    public static <T extends Item> RegistrySupplier<T> registerBlockItemAfter(RegistrySupplier<Block> block, ResourceKey<CreativeModeTab> group, Item item,
                                                                BiFunction<Block, Item.Properties, T> constructor) {
        return registerBlockItemAfter(block, group, item, settings(block), constructor);
    }

    /**
     * Creates item settings for Spawn Egg items.
     */
    public static Item.Properties createSpawnEggSettings(String id) {
        return settings(id);
    }

    private static RegistrySupplier<Item> registerSpawnEgg(String id, RegistrySupplier<? extends net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> entityType) {
        return registerItemAfter(id, CreativeModeTabs.SPAWN_EGGS, Items.ZOMBIE_SPAWN_EGG,
                properties -> new SpawnEggItem(properties), createSpawnEggSettings(id));
    }

    public static Item.Properties settings(String id) {
        return new Item.Properties().setId(registryKey(id));
    }

    public static Item.Properties settings(RegistrySupplier<Block> id) {
        return new Item.Properties().setId(registryKey(id.getId().getPath())).useBlockDescriptionPrefix();
    }

    private static ResourceKey<Item> registryKey(String id) {
        return ResourceKey.create(Registries.ITEM, InfinityMethods.getId(id));
    }

    public static void registerModItems() {
        addAfter(IRIDESCENCE_BUCKET, CreativeModeTabs.TOOLS_AND_UTILITIES, Items.MILK_BUCKET);
        InfinityMod.LOGGER.debug("Registering items for " + MOD_ID);
        ITEMS.register();
    }
}
