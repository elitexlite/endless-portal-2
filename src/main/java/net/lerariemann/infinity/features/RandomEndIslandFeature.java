package net.lerariemann.infinity.features;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;

public class RandomEndIslandFeature extends ConfigFeature<RandomEndIslandFeature.Config> {
    public static final MapCodec<RandomEndIslandFeature> CODEC = Config.CODEC.fieldOf("config")
            .xmap(RandomEndIslandFeature::new, feature -> feature.config);

    public RandomEndIslandFeature(Config config) {
        super(config);
    }

    @Override
    public MapCodec<RandomEndIslandFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel structureWorldAccess, net.minecraft.world.level.chunk.ChunkGenerator generator, RandomSource random, BlockPos blockPos) {
        float f = (float)random.nextInt(3) + 4.0f;
        int i = 0;
        while (f > 0.5f) {
            for (int j = Mth.floor(-f); j <= Mth.ceil(f); ++j) {
                for (int k = Mth.floor(-f); k <= Mth.ceil(f); ++k) {
                    if (!((float)(j * j + k * k) <= (f + 1.0f) * (f + 1.0f))) continue;
                    this.setBlock(structureWorldAccess, blockPos.offset(j, i, k), config.state());
                }
            }
            f -= (float)random.nextInt(2) + 0.5f;
            --i;
        }
        return true;
    }

    public record Config(BlockState state) {
        public static final Codec<Config> CODEC = BlockState.CODEC.fieldOf("state")
                .codec().xmap(Config::new, Config::state);
    }
}

