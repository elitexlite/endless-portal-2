package net.lerariemann.infinity.mixin.core;

import com.google.common.collect.ImmutableList;
import net.lerariemann.infinity.InfinityMod;
import net.lerariemann.infinity.util.PlatformMethods;
import net.lerariemann.infinity.access.MinecraftServerAccess;
import net.lerariemann.infinity.util.config.ConfigManager;
import net.minecraft.commands.CommandSource;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerInfo;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.border.BorderChangeListener;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.storage.ChunkIOErrorReporter;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.WorldData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin extends ReentrantBlockableEventLoop<TickTask> implements ServerInfo, ChunkIOErrorReporter, CommandSource, AutoCloseable, MinecraftServerAccess {
    @Final @Shadow
    private Map<ResourceKey<Level>, ServerLevel> levels;
    @Final @Shadow
    private Executor executor;
    @Final @Shadow
    protected LevelStorageSource.LevelStorageAccess storageSource;
    @Final @Shadow
    protected WorldData worldData;

    public MinecraftServerMixin(String string) {
        super(string, false);
    }

    @Shadow
    public ServerLevel getLevel(ResourceKey<Level> key) {
        return null;
    }
    @Shadow
    public TickTask wrapRunnable(Runnable runnable) {
        return null;
    }

    @Shadow public abstract RegistryAccess.Frozen registryAccess();

    @Unique
    public Map<ResourceKey<Level>, ServerLevel> infinity$worldsToAdd;
    @Unique
    public boolean infinity$needsInvocation;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void injected(CallbackInfo info) {
        infinity$worldsToAdd = new HashMap<>();
        infinity$needsInvocation = !Files.exists(InfinityMod.invocationLock);
        InfinityMod.LOGGER.info("Invocation {}", infinity$needsInvocation ? "needed..." : "not needed");
        if (!infinity$needsInvocation) infinity$setDimensionProvider();
    }
    @Override
    public boolean infinity$needsInvocation() {return infinity$needsInvocation;}
    @Override
    public void infinity$onInvocation() {
        infinity$needsInvocation = false;
        try {
            ConfigManager.updateInvocationLock();
            infinity$setDimensionProvider();
            InfinityMod.LOGGER.info("Invocation complete");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void infinity$setDimensionProvider() {
        InfinityMod.updateProvider((MinecraftServer)(Object)this);
    }

    /* Ensure newly created dimensions are accessible, will tick, etc. */
    @Override
    public void infinity$addWorld(ResourceKey<Level> key, LevelStem options) {
        ServerLevelData serverWorldProperties = worldData.overworldData();
        ServerLevel world = new ServerLevel(
                ((MinecraftServer) (Object) this),
                executor,
                storageSource,
                serverWorldProperties,
                key,
                options,
                worldData.isDebugWorld(),
                BiomeManager.obfuscateSeed(getLevel(Level.OVERWORLD).getSeed()),
                ImmutableList.of(),
                false);
        WorldBorder overworldBorder = getLevel(Level.OVERWORLD).getWorldBorder();
        WorldBorder dimensionBorder = world.getWorldBorder();
        overworldBorder.addListener(new BorderChangeListener() {
            @Override
            public void onSetSize(WorldBorder border, double size) {
                dimensionBorder.setSize(size);
            }

            @Override
            public void onLerpSize(WorldBorder border, double oldSize, double newSize, long startTime, long duration) {
                dimensionBorder.lerpSizeBetween(oldSize, newSize, startTime, duration);
            }

            @Override
            public void onSetCenter(WorldBorder border, double x, double z) {
                dimensionBorder.setCenter(x, z);
            }

            @Override
            public void onSetWarningTime(WorldBorder border, int warningTime) {
                dimensionBorder.setWarningTime(warningTime);
            }

            @Override
            public void onSetWarningBlocks(WorldBorder border, int warningBlocks) {
                dimensionBorder.setWarningBlocks(warningBlocks);
            }

            @Override
            public void onSetDamagePerBlock(WorldBorder border, double damagePerBlock) {
                dimensionBorder.setDamagePerBlock(damagePerBlock);
            }

            @Override
            public void onSetSafeZone(WorldBorder border, double safeZone) {
                dimensionBorder.setSafeZone(safeZone);
            }
        });
        infinity$worldsToAdd.put(key, world);
        doRunTask(wrapRunnable(() -> {
            levels.put(key, world);
            infinity$worldsToAdd.clear();
            PlatformMethods.onWorldLoad(this, world);
        }));
    }

    @Override
    public boolean infinity$hasToAdd(ResourceKey<Level> key) {
        return (infinity$worldsToAdd.containsKey(key));
    }

    /* Makes weather properly work in infdims. */
    @Redirect(method="createLevels", at=@At(value="NEW", target="(Lnet/minecraft/server/MinecraftServer;Ljava/util/concurrent/Executor;Lnet/minecraft/world/level/storage/LevelStorageSource$LevelStorageAccess;Lnet/minecraft/world/level/storage/ServerLevelData;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/level/dimension/LevelStem;ZJLjava/util/List;Z)Lnet/minecraft/server/level/ServerLevel;"))
    public ServerLevel create(MinecraftServer server, Executor workerExecutor, LevelStorageSource.LevelStorageAccess session, ServerLevelData properties, ResourceKey<Level> worldKey, LevelStem dimensionOptions, boolean debugWorld, long seed, List<CustomSpawner> spawners, boolean shouldTickTime) {
        ServerLevelData prop = (worldKey.identifier().toString().contains("infinity")) ? worldData.overworldData() : properties;
        return new ServerLevel(server, workerExecutor, session, prop, worldKey, dimensionOptions, debugWorld, seed, spawners, shouldTickTime);
    }
}
