package net.lerariemann.infinity.features;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.lerariemann.infinity.util.var.TextData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import java.util.List;

public class TextFeature extends ConfigFeature<TextFeature.Config> {
    public static final MapCodec<TextFeature> CODEC = Config.CODEC.fieldOf("config")
            .xmap(TextFeature::new, feature -> feature.config);

    public TextFeature(Config config) {
        super(config);
    }

    @Override
    public MapCodec<TextFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel structureWorldAccess, net.minecraft.world.level.chunk.ChunkGenerator generator, RandomSource random, BlockPos blockPos) {
        blockPos = TextData.mutate(blockPos, config.orientation(), 0, -16);
        String text = config.text();
        int i2 = 8 + random.nextInt(16);
        if (text.length() > i2) {
            int i1 = random.nextInt(text.length() - i2);
            text = text.substring(i1, i1 + i2);
        }
        int i, j, k;
        int len = 0;
        for (i = 0; i < text.length(); i++) {
            List<Integer> lst = TextData.storage.get(text.charAt(i));
            if (lst != null) {
                if (!structureWorldAccess.hasChunkAt(TextData.mutate(blockPos, config.orientation(), 0, len + lst.size() - 1))) break;
                for (j = 0; j < lst.size(); j++) {
                    for (k = 0; k < 8; k++) {
                        if ((lst.get(j) >> k)%2 == 1) {
                            BlockPos blockPos1 = TextData.mutate(blockPos, config.orientation(), -k, len + j);
                            if ((structureWorldAccess.isEmptyBlock(blockPos1) || config.replaceable().contains(structureWorldAccess.getBlockState(blockPos1))))
                                this.setBlock(structureWorldAccess, blockPos1, config.blockProvider().value().getState(structureWorldAccess, random, blockPos1));
                        }
                    }
                }
                len += lst.size() + config.spacing();
            }
        }
        return true;
    }

    public record Config(Holder<BlockStateProvider> blockProvider, List<BlockState> replaceable, int orientation, int spacing, String text) {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                (BlockStateProvider.CODEC.fieldOf("block_provider")).forGetter(a -> a.blockProvider),
                (Codec.list(BlockState.CODEC).fieldOf("replaceable")).forGetter(a -> a.replaceable),
                (Codec.INT.fieldOf("orientation")).orElse(2).forGetter(a -> a.orientation),
                (Codec.INT.fieldOf("spacing")).orElse(1).forGetter(a -> a.spacing),
                (Codec.STRING.fieldOf("text")).forGetter(a -> a.text)).apply(instance, Config::new));
    }
}
