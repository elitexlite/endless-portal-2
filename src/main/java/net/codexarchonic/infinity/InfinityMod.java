package net.codexarchonic.infinity;

import net.codexarchonic.infinity.access.MinecraftServerAccess;
import net.codexarchonic.infinity.dimensions.RandomText;
import net.codexarchonic.infinity.registry.core.*;
import net.codexarchonic.infinity.registry.payload.ModPayloads;
import net.codexarchonic.infinity.registry.var.*;
import net.codexarchonic.infinity.util.platform.InfinityPlatform;
import net.codexarchonic.infinity.util.config.ConfigManager;
import net.codexarchonic.infinity.util.core.RandomProvider;
import net.codexarchonic.infinity.bookshelf.ModBookshelf;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.Random;

public class InfinityMod {
    public static final String MOD_ID = "infinity";
    public static final Logger LOGGER = LoggerFactory.getLogger("Endless Portals");
    public static Path configPath = InfinityPlatform.INSTANCE.getConfigFolder().resolve(MOD_ID);
    public static Path utilPath = configPath.resolve(".util");
    public static Path invocationLock = configPath.resolve("modular/invocation.lock");
    public static Path amendmentPath = configPath.resolve("amendments.json");

    public static Path commonConfigPathInJar;
    public static RandomProvider provider;
    public static Random random = new Random(); //do not use this in dimgen, only in emergent block behaviour

    public static void updateProvider(MinecraftServer server) {
        RandomProvider p = new RandomProvider(server);
        p.kickGhostsOut(server.registryAccess());
        provider = p;
        if (!((MinecraftServerAccess)server).infinity$needsInvocation()) {
            provider.updateDependencies();
        }
    }

    public static void init() {
        commonConfigPathInJar = InfinityPlatform.INSTANCE.getRootPathInJar("config/common");
        ConfigManager.unpackDefaultConfigs();
        ConfigManager.updateInvocationUnlock();
        //? if >1.21 {
        ModComponentTypes.registerComponentTypes();
        //?}
        ModParticles.registerServer();
        ModStatusEffects.registerModEffects();
        ModItemFunctions.registerItemFunctions();
        ModEntityDataSerializers.registerSerializers();
        ModEntities.registerEntities();
        ModBlocks.registerModBlocks();
        ModItems.registerModItems();
        ModBookshelf.register();
        ModPayloads.registerC2SPacketsReceivers();
        ModBlockEntities.registerBlockEntities();
        ModPoi.registerPoi();
        ModCommands.registerCommands();
        ModDensityFunctionTypes.registerFunctions();
        ModMaterialConditions.registerConditions();
        ModMaterialRules.registerRules();
        ModPlacementModifiers.registerModifiers();
        ModStructureTypes.registerStructures();
        ModSounds.registerSounds();
        ModFeatures.registerFeatures();
        ModStats.registerStats();
        ModCriteria.registerCriteria();
        RandomText.walkPaths();
        provider = new RandomProvider();
    }
}
