package net.lerariemann.infinity.util;

import net.lerariemann.infinity.util.registry.RegistrySupplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import java.nio.file.Path;

/**
 * Fabric implementations for the mod's platform services.
 * @see InfinityMethods
 */
@SuppressWarnings("unused")
public class PlatformMethods {
    public static void sendS2CPayload(ServerPlayer entity, CustomPacketPayload payload) {
        net.lerariemann.infinity.util.fabric.PlatformMethodsImpl.sendS2CPayload(entity, payload);
    }
    public static void sendC2SPayload(CustomPacketPayload payload) {
        net.lerariemann.infinity.util.fabric.PlatformMethodsImpl.sendC2SPayload(payload);
    }

    /**
     * On NeoForge, this allows the world to be ticked.
     * On Fabric, this invokes a server world event in Fabric API.
     */
    public static void onWorldLoad(Object mixin, ServerLevel world) {
        net.lerariemann.infinity.util.fabric.PlatformMethodsImpl.onWorldLoad(mixin, world);
    }

    /**
     * Fabric-exclusive method of adding an item to an Item Group, which uses Fabric API.
     * On NeoForge, does nothing.
     */
    public static <T extends Item> void addAfter(RegistrySupplier<T> blockItem, ResourceKey<CreativeModeTab> group, Item item) {
        net.lerariemann.infinity.util.fabric.PlatformMethodsImpl.addAfter(blockItem, group, item);
    }

    /**
     * Check if a block is in the Black Dyed Conventional Tag.
     */
    public static boolean isInBlack(BlockState state) {
        return net.lerariemann.infinity.util.fabric.PlatformMethodsImpl.isInBlack(state);
    }

    /**
     * Check if a block is in the White Dyed Conventional Tag.
     */
    public static boolean isInWhite(BlockState state) {
        return net.lerariemann.infinity.util.fabric.PlatformMethodsImpl.isInWhite(state);
    }

    /**
     * Get the still variant of Iridescence fluid.
     */
    public static RegistrySupplier<? extends FlowingFluid> getIridescenceStill() {
        return net.lerariemann.infinity.util.fabric.PlatformMethodsImpl.getIridescenceStill();
    }

    /**
     * Get the flowing variant of Iridescence fluid.
     */
    public static RegistrySupplier<? extends FlowingFluid> getIridescenceFlowing() {
        return net.lerariemann.infinity.util.fabric.PlatformMethodsImpl.getIridescenceFlowing();
    }

    /**
     * Get the registry supplier for Iridescence fluid.
     */
    public static RegistrySupplier<LiquidBlock> getIridBlockForReg() {
        return net.lerariemann.infinity.util.fabric.PlatformMethodsImpl.getIridBlockForReg();
    }

    /**
     * Read from the config path inside the mod JAR.
     */
    public static Path getRootConfigPath() {
        return net.lerariemann.infinity.util.fabric.PlatformMethodsImpl.getRootConfigPath();
    }

    /**
     * Create an Item Tag.
     */
    public static TagKey<Item> createItemTag(String id) {
        return net.lerariemann.infinity.util.fabric.PlatformMethodsImpl.createItemTag(id);
    }
    public static TagKey<Block> createBlockTag(String id) {
        return net.lerariemann.infinity.util.fabric.PlatformMethodsImpl.createBlockTag(id);
    }

    /**
     * Register a flammable block with Fabric's fire registry.
     */
    public static void registerFlammableBlock(RegistrySupplier<Block> block, int burn, int spread) {
        net.lerariemann.infinity.util.fabric.PlatformMethodsImpl.registerFlammableBlock(block, burn, spread);
    }

    /**
     * Neoforge-exclusive method of testing if a mob is located in iridescence as far as fluid types are concerned.
     * Used only in mixins, to fix the neoforge loader stripping mobs of ability to swim in non-water fluids.
     * On Fabric, returns false.
     */
    public static boolean acidTest(Entity entity, boolean eyes) {
        return net.lerariemann.infinity.util.fabric.PlatformMethodsImpl.acidTest(entity, eyes);
    }
    public static double acidHeightTest(Entity entity) {
        return net.lerariemann.infinity.util.fabric.PlatformMethodsImpl.acidHeightTest(entity);
    }

    public static Item.Properties deferredIntComponent(java.util.function.Supplier<DataComponentType<Integer>> componentTypeSupplier, int i, String id) {
        return net.lerariemann.infinity.util.fabric.PlatformMethodsImpl.deferredIntComponent(componentTypeSupplier, i, id);
    }
}
