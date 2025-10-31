package net.lerariemann.infinity.util;

import com.google.common.collect.ImmutableSet;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.registry.registries.RegistrySupplier;
import net.lerariemann.infinity.item.StarOfLangItem;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import java.nio.file.Path;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Methods that require different implementations to work on Fabric vs. NeoForge and thus depend on {@link dev.architectury.injectables.annotations.ExpectPlatform}.
 * @see InfinityMethods
 */
@SuppressWarnings("unused")
public class PlatformMethods {
    /**
     * Creates an empty PacketByteBuf - intended to replace the method
     * in Fabric API.
     */
    @ExpectPlatform
    public static FriendlyByteBuf createPacketByteBufs() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static <E> PoiType registerPoi(ResourceLocation id, int i, int i1, ImmutableSet<E> es) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static void sendS2CPayload(ServerPlayer entity, CustomPacketPayload payload) {
        throw new AssertionError();
    }
    @ExpectPlatform
    public static void sendC2SPayload(CustomPacketPayload payload) {
        throw new AssertionError();
    }

    /**
     * On NeoForge, this allows the world to be ticked.
     * On Fabric, this invokes a server world event in Fabric API.
     */
    @ExpectPlatform
    public static void onWorldLoad(Object mixin, ServerLevel world) {
        throw new AssertionError();
    }

    /**
     * Fabric-exclusive method of adding an item to an Item Group, which uses Fabric API.
     * On NeoForge, does nothing.
     */
    @ExpectPlatform
    public static <T extends Item> void addAfter(RegistrySupplier<T> blockItem, ResourceKey<CreativeModeTab> group, Item item) {
        throw new AssertionError();
    }

    /**
     * Check if a block is in the Black Dyed Conventional Tag.
     */
    @ExpectPlatform
    public static boolean isInBlack(BlockState state) {
        throw new AssertionError();
    }

    /**
     * Check if a block is in the White Dyed Conventional Tag.
     */
    @ExpectPlatform
    public static boolean isInWhite(BlockState state) {
        throw new AssertionError();
    }

    /**
     * Get the still variant of Iridescence fluid.
     */
    @ExpectPlatform
    public static RegistrySupplier<? extends FlowingFluid> getIridescenceStill() {
        throw new AssertionError();
    }

    /**
     * Get the flowing variant of Iridescence fluid.
     */
    @ExpectPlatform
    public static RegistrySupplier<? extends FlowingFluid> getIridescenceFlowing() {
        throw new AssertionError();
    }

    /**
     * Get the registry supplier for Iridescence fluid.
     */
    @ExpectPlatform
    public static RegistrySupplier<LiquidBlock> getIridBlockForReg() {
        throw new AssertionError();
    }

    /**
     * Read from the config path inside the mod JAR.
     */
    @ExpectPlatform
    public static Path getRootConfigPath() {
        throw new AssertionError();
    }

    /**
     * Create an Item Tag.
     */
    @ExpectPlatform
    public static TagKey<Item> createItemTag(String id) {
        throw new AssertionError();
    }
    @ExpectPlatform
    public static TagKey<Block> createBlockTag(String id) {
        throw new AssertionError();
    }

    /**
     * Register a Flammable nameToElement (how does Architectury API not have a helper for this)
     */
    @ExpectPlatform
    public static void registerFlammableBlock(RegistrySupplier<Block> block, int burn, int spread) {
        throw new AssertionError();
    }

    /**
     * Neoforge-exclusive method of testing if a mob is located in iridescence as far as fluid types are concerned.
     * Used only in mixins, to fix the neoforge loader stripping mobs of ability to swim in non-water fluids.
     * On Fabric, returns false.
     */
    @ExpectPlatform
    public static boolean acidTest(Entity entity, boolean eyes) {
        throw new AssertionError();
    }
    @ExpectPlatform
    public static double acidHeightTest(Entity entity) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static Function<Item.Properties, ? extends StarOfLangItem> getStarOfLangConstructor() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static Item.Properties deferredIntComponent(Supplier<DataComponentType<Integer>> componentTypeSupplier, int i) {
        throw new AssertionError();
    }
}
