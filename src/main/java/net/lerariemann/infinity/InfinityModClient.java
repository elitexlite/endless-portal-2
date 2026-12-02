package net.lerariemann.infinity;

import net.lerariemann.infinity.registry.core.ModEntities;
import net.lerariemann.infinity.registry.var.ModScreenHandlers;


public class InfinityModClient {
    public static void initializeClient() {
        ModEntities.registerEntityRenderers();
        ModScreenHandlers.register();
    }
}
