package net.lerariemann.infinity.registry.core;

import net.lerariemann.infinity.util.registry.DeferredRegister;
import net.lerariemann.infinity.util.registry.RegistrySupplier;
import net.lerariemann.infinity.InfinityMod;
import net.lerariemann.infinity.features.*;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import static net.lerariemann.infinity.InfinityMod.MOD_ID;

public class ModFeatures {
    public static RegistrySupplier<MapCodec<? extends Feature>> RANDOM_END_ISLAND;
    public static RegistrySupplier<MapCodec<? extends Feature>> RANDOM_DUNGEON;
    public static RegistrySupplier<MapCodec<? extends Feature>> RANDOM_COLUMNS;
    public static RegistrySupplier<MapCodec<? extends Feature>> RANDOM_FLAT_MUSHROOM;
    public static RegistrySupplier<MapCodec<? extends Feature>> RANDOM_ROUND_MUSHROOM;
    public static RegistrySupplier<MapCodec<? extends Feature>> RANDOM_CEILING_BLOB;
    public static RegistrySupplier<MapCodec<? extends Feature>> RANDOM_BONUS_CHEST;
    public static RegistrySupplier<MapCodec<? extends Feature>> RANDOM_END_GATEWAY;
    public static RegistrySupplier<MapCodec<? extends Feature>> RANDOM_CUBE;
    public static RegistrySupplier<MapCodec<? extends Feature>> RANDOM_STAR;
    public static RegistrySupplier<MapCodec<? extends Feature>> RANDOM_TEXT;
    public static RegistrySupplier<MapCodec<? extends Feature>> PORTAL_SETUPPER;
    public static RegistrySupplier<TrunkPlacerType<WonkyTrunkPlacer>> WONKY_TRUNK;

    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES = DeferredRegister.create(MOD_ID, Registries.FEATURE_TYPE);
    public static final DeferredRegister<TrunkPlacerType<?>> TRUNKS = DeferredRegister.create(MOD_ID, Registries.TRUNK_PLACER_TYPE);

    public static <F extends Feature> RegistrySupplier<MapCodec<? extends Feature>> register(String name, MapCodec<F> featureCodec) {
        return FEATURES.register(name, () -> featureCodec);
    }
    public static void registerFeatures() {
        InfinityMod.LOGGER.debug("Registering features for " + InfinityMod.MOD_ID);
        RANDOM_END_ISLAND = register("random_end_island", RandomEndIslandFeature.CODEC);
        RANDOM_DUNGEON = register("random_dungeon", RandomDungeonFeature.CODEC);
        RANDOM_COLUMNS = register("random_columns", RandomColumnsFeature.CODEC);
        RANDOM_FLAT_MUSHROOM = register("random_flat_mushroom", RandomFlatMushroomFeature.CODEC);
        RANDOM_ROUND_MUSHROOM = register("random_round_mushroom", RandomRoundMushroomFeature.CODEC);
        RANDOM_CEILING_BLOB = register("random_ceiling_blob", RandomCeilingBlobFeature.CODEC);
        RANDOM_CUBE = register("random_cube", RandomCubeFeature.CODEC);
        RANDOM_STAR = register("random_shape", RandomShapeFeature.CODEC);
        RANDOM_TEXT = register("random_text", TextFeature.CODEC);
        PORTAL_SETUPPER = register("portal_setupper", RandomPortalSetupper.CODEC);
        RANDOM_BONUS_CHEST = register("bonus_chest", RandomBonusChestFeature.CODEC);
        RANDOM_END_GATEWAY = register("end_gateway", RandomEndGatewayFeature.CODEC);
        WONKY_TRUNK = TRUNKS.register("wonky", () -> new TrunkPlacerType<>(WonkyTrunkPlacer.CODEC));
        FEATURES.register();
        TRUNKS.register();
    }
}