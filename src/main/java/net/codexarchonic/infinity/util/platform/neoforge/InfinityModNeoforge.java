package net.codexarchonic.infinity.util.platform.neoforge;

//? neoforge {
/*import net.codexarchonic.infinity.InfinityMod;
import net.codexarchonic.infinity.registry.core.ModBlocks;
import net.codexarchonic.infinity.registry.core.ModEntities;
import net.codexarchonic.infinity.registry.core.ModItemFunctions;
import net.codexarchonic.infinity.registry.payload.ModPayloads;
import net.codexarchonic.infinity.registry.var.ModStats;
import net.codexarchonic.infinity.util.InfinityMethods;
import net.codexarchonic.infinity.util.platform.InfinityPlatform;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.RegisterCauldronFluidContentEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import static net.codexarchonic.infinity.InfinityMod.MOD_ID;

@Mod(MOD_ID)
@EventBusSubscriber(modid = MOD_ID)
public class InfinityModNeoforge {
    public InfinityModNeoforge(IEventBus eventBus, ModContainer container) {
        // Run our common setup.
        InfinityMod.init();
        // Run any remaining tasks that require waiting for the registry to freeze on NeoForge.
        FluidTypes.registerFluidTypes(eventBus);
        ModFluidsNeoforge.registerModFluids();
        ModEffectsNeoforge.register(eventBus);
        //? if <1.21.2 {
        /^if (InfinityPlatform.INSTANCE.isModLoaded("create"))
            net.codexarchonic.infinity.compat.CreateCompat.register();
        ^///?}
    }

    @SubscribeEvent
    private static void initCommonResources(AddPackFindersEvent event) {
        event.addPackFinders(
                InfinityMethods.getId("resourcepacks/" + InfinityPlatform.version),
                PackType.SERVER_DATA,
                Component.literal("Endless Portals - Multiversioned Resources"),
                PackSource.BUILT_IN,
                true,
                Pack.Position.TOP
        );
        event.addPackFinders(
                InfinityMethods.getId("resourcepacks/" + InfinityPlatform.version),
                PackType.CLIENT_RESOURCES,
                Component.literal("Endless Portals - Multiversioned Resources"),
                PackSource.BUILT_IN,
                true,
                Pack.Position.TOP
        );
    }

    @SubscribeEvent
    public static void registerSpawns(RegisterSpawnPlacementsEvent event) {
        ModEntities.registerSpawnRestrictions(event);
    }

    @SubscribeEvent
    public static void commonSetup(FMLCommonSetupEvent event) {
        ModStats.load();
        ModBlocks.registerFlammableBlocks();
        ModItemFunctions.registerDispenserBehaviour();
    }

    @SubscribeEvent
    public static void registerServerPayloads(final RegisterPayloadHandlersEvent event) {
        ModPayloads.registerNeoforge(event);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void registerCauldron(RegisterCauldronFluidContentEvent event) {
        event.register(ModBlocks.IRIDESCENCE_CAULDRON.get(), ModFluidsNeoforge.IRIDESCENCE_STILL.get(), FluidType.BUCKET_VOLUME, null);
    }
}
*///?}