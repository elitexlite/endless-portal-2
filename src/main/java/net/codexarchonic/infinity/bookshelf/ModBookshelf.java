package net.codexarchonic.infinity.bookshelf;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Registration for the Infinity Bookshelf.
 *
 * <p>Deliberately self-contained (no dependency on the rest of the mod's registry helpers) so it
 * compiles on its own. Call {@link #register()} once from the mod initializer.
 */
public final class ModBookshelf {
    /** Namespace of the mod. Kept as "infinity" so existing worlds and datapacks stay valid. */
    public static final String MOD_ID = "infinity";
    public static final String ID = "infinity_bookshelf";

    public static Block INFINITY_BOOKSHELF;
    public static Item INFINITY_BOOKSHELF_ITEM;

    private static boolean registered = false;

    private ModBookshelf() {}

    public static void register() {
        if (registered) return;
        registered = true;

        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, ID);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);

        BlockBehaviour.Properties properties = BlockBehaviour.Properties.ofFullCopy(Blocks.BOOKSHELF)
                .setId(blockKey)
                .mapColor(MapColor.COLOR_PURPLE)
                .sound(SoundType.WOOD)
                .strength(1.5f)
                .lightLevel(state -> 9);

        INFINITY_BOOKSHELF = Registry.register(BuiltInRegistries.BLOCK, blockKey,
                new InfinityBookshelfBlock(properties));
        INFINITY_BOOKSHELF_ITEM = Registry.register(BuiltInRegistries.ITEM, itemKey,
                new BlockItem(INFINITY_BOOKSHELF, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(entries -> entries.addAfter(Items.CHISELED_BOOKSHELF, INFINITY_BOOKSHELF_ITEM));
    }
}
