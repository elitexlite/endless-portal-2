package net.lerariemann.infinity.registry.core;

import net.lerariemann.infinity.util.registry.DeferredRegister;
import net.lerariemann.infinity.util.registry.RegistrySupplier;
import net.lerariemann.infinity.InfinityMod;
import net.lerariemann.infinity.structure.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

import static net.lerariemann.infinity.InfinityMod.MOD_ID;

public class ModStructureTypes {
    public static RegistrySupplier<StructurePieceType> PYRAMID_PIECE;
    public static RegistrySupplier<StructurePieceType> LETTER;
    public static RegistrySupplier<StructureType<PyramidStructure>> PYRAMID;
    public static RegistrySupplier<StructureType<SetupperStructure>> SETUPPER;
    public static RegistrySupplier<StructureType<TextStructure>> TEXT;
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(MOD_ID, Registries.STRUCTURE_TYPE);
    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES = DeferredRegister.create(MOD_ID, Registries.STRUCTURE_PIECE);

    private static RegistrySupplier<StructurePieceType> register(StructurePieceType.ContextlessType type, String id) {
        return register((StructurePieceType)type, id);
    }
    private static RegistrySupplier<StructurePieceType> register(StructurePieceType type, String id) {
        return STRUCTURE_PIECES.register(id, () -> type);
    }

    public static void registerStructures() {
        InfinityMod.LOGGER.debug("Registering processors for " + InfinityMod.MOD_ID);

        PYRAMID = STRUCTURE_TYPES.register("pyramid", () -> () -> PyramidStructure.CODEC);
        SETUPPER = STRUCTURE_TYPES.register("setupper", () -> () -> SetupperStructure.CODEC);
        TEXT = STRUCTURE_TYPES.register("text", () -> () -> TextStructure.CODEC);

        PYRAMID_PIECE = register(PyramidGenerator::new, "pypiece");
        LETTER = register(LetterPiece::new, "letter");

        STRUCTURE_PIECES.register();
        STRUCTURE_TYPES.register();
    }
}