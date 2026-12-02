package net.lerariemann.infinity.registry.var.fabric;

import com.google.common.collect.ImmutableSet;
import net.lerariemann.infinity.registry.core.ModBlocks;
import net.lerariemann.infinity.util.InfinityMethods;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.village.poi.PoiType;

@SuppressWarnings("unused")
public class ModPoiImpl {
    public static void registerPoiFabric() {
        Registry.register(BuiltInRegistries.POINT_OF_INTEREST_TYPE, InfinityMethods.getId("neither_portal"),
                new PoiType(ImmutableSet.copyOf(ModBlocks.PORTAL.get().getStateDefinition().getPossibleStates()), 0, 1));
    }
}
