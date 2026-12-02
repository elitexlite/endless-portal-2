package net.lerariemann.infinity.registry.var;

import com.google.common.collect.ImmutableSet;
import net.lerariemann.infinity.util.registry.RegistrySupplier;
import net.lerariemann.infinity.InfinityMod;
import net.lerariemann.infinity.registry.core.ModBlocks;
import net.lerariemann.infinity.util.InfinityMethods;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;

public class ModPoi {
    public static RegistrySupplier<PoiType> NEITHER_PORTAL;
    public static ResourceKey<PoiType> NEITHER_PORTAL_KEY;

    public static void registerPoi() {
        InfinityMod.LOGGER.debug("Registering POI for " + InfinityMod.MOD_ID);
        registerPoiFabric();
        NEITHER_PORTAL_KEY = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, InfinityMethods.getId("neither_portal"));

    }

    public static void registerPoiFabric() {
        net.lerariemann.infinity.registry.var.fabric.ModPoiImpl.registerPoiFabric();
    }
}