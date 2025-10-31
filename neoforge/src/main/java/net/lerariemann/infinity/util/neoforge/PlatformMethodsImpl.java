package net.lerariemann.infinity.util.neoforge;

import dev.architectury.registry.registries.RegistrySupplier;
import io.netty.buffer.Unpooled;
import net.lerariemann.infinity.item.neoforge.StarOfLangItemNeoforge;
import net.lerariemann.infinity.fluids.neoforge.FluidTypes;
import net.lerariemann.infinity.item.StarOfLangItem;
import net.lerariemann.infinity.util.PlatformMethods;
import net.lerariemann.infinity.registry.core.ModBlocks;
import net.lerariemann.infinity.fluids.neoforge.IridescenceLiquidBlockNeoforge;
import net.lerariemann.infinity.fluids.neoforge.ModFluidsNeoforge;
import net.lerariemann.infinity.util.InfinityMethods;
import net.minecraft.block.*;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.nio.file.Path;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * See {@link PlatformMethods} for usages.
 */
@SuppressWarnings("unused")
public class PlatformMethodsImpl {

    public static FriendlyByteBuf createPacketByteBufs() {
        return new FriendlyByteBuf(Unpooled.buffer());
    }

    public static void sendS2CPayload(ServerPlayer entity, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(entity, payload);
    }
    public static void sendC2SPayload(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }

    public static void onWorldLoad(Object mixin, ServerLevel world) {
        MinecraftServer server = world.getServer();
        server.forgeGetWorldMap().put(world.dimension(),world);
        server.markWorldsDirty();
        NeoForge.EVENT_BUS.post(new LevelEvent.Load(world));
    }

    /**
     * Replaced by NeoForge APIs. See {@link NeoItems}.
     */
    public static <T extends Item> void addAfter(RegistrySupplier<T> supplier, ResourceKey<CreativeModeTab> group, Item item) {
    }

    public static boolean isInBlack(BlockState state) {
        return state.is(Tags.Blocks.DYED_BLACK);
    }

    public static boolean isInWhite(BlockState state) {
        return state.is(Tags.Blocks.DYED_WHITE);
    }

    public static RegistrySupplier<? extends FlowingFluid> getIridescenceStill() {
        return ModFluidsNeoforge.IRIDESCENCE_STILL;
    }

    public static RegistrySupplier<? extends FlowingFluid> getIridescenceFlowing() {
        return ModFluidsNeoforge.IRIDESCENCE_FLOWING;
    }

    public static RegistrySupplier<LiquidBlock> getIridBlockForReg() {
        return ModBlocks.BLOCKS.register("iridescence", () ->
                new IridescenceLiquidBlockNeoforge(PlatformMethods.getIridescenceStill(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                                .mapColor(MapColor.COLOR_MAGENTA)));
    }

    public static Path getRootConfigPath() {
        return ModLoadingContext.get().getActiveContainer().getModInfo().getOwningFile().getFile().findResource("config");
    }

    public static TagKey<Item> createItemTag(String id) {
        return ItemTags.create(InfinityMethods.getId(id));
    }
    public static TagKey<Block> createBlockTag(String id) {
        return BlockTags.create(InfinityMethods.getId(id));
    }

    public static void registerFlammableBlock(RegistrySupplier<Block> block, int burn, int spread) {
        FireBlock fireblock = (FireBlock)Blocks.FIRE;
        fireblock.setFlammable(block.get(), burn, spread);
    }

    public static boolean acidTest(Entity entity, boolean eyes) {
        if (entity instanceof Player) return false;
        if (eyes) return entity.isEyeInFluidType(FluidTypes.IRIDESCENCE_TYPE.value());
        return entity.isInFluidType(FluidTypes.IRIDESCENCE_TYPE.value());
    }

    public static double acidHeightTest(Entity entity) {
        if (entity instanceof Player) return -1;
        return entity.getFluidTypeHeight(FluidTypes.IRIDESCENCE_TYPE.value());
    }

    public static Function<Item.Properties, ? extends StarOfLangItem> getStarOfLangConstructor() {
        return StarOfLangItemNeoforge::new;
    }

    public static Item.Properties deferredIntComponent(Supplier<DataComponentType<Integer>> componentTypeSupplier, int i) {
        return new Item.Properties().component(componentTypeSupplier, i);
    }
}
