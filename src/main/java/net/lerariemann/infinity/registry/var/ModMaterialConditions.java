package net.lerariemann.infinity.registry.var;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.lerariemann.infinity.util.registry.DeferredRegister;
import net.lerariemann.infinity.util.var.TextData;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.material.MaterialRuleContext;
import net.minecraft.world.level.levelgen.material.condition.ConditionEvaluator;
import net.minecraft.world.level.levelgen.material.condition.MaterialCondition;

import java.util.*;

import static net.lerariemann.infinity.InfinityMod.MOD_ID;

public class ModMaterialConditions {
    public record LinearCondition(double k_x, double k_y, double k_z, double min, double max, int separation) implements MaterialCondition
    {
        public static final MapCodec<LinearCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                (Codec.DOUBLE.fieldOf("k_x").orElse(1.0).forGetter(a -> a.k_x)),
                (Codec.DOUBLE.fieldOf("k_y").orElse(0.0).forGetter(a -> a.k_y)),
                (Codec.DOUBLE.fieldOf("k_z").orElse(1.0).forGetter(a -> a.k_z)),
                (Codec.DOUBLE.fieldOf("min").orElse(0.0).forGetter(a -> a.min)),
                (Codec.DOUBLE.fieldOf("max").orElse(0.5).forGetter(a -> a.max)),
                (Codec.INT.fieldOf("separation").orElse(16).forGetter(a -> a.separation))
        ).apply(instance, LinearCondition::new));

        @Override
        public MapCodec<LinearCondition> codec() {
            return CODEC;
        }

        @Override
        public ConditionEvaluator compile(MaterialRuleContext context) {
            double scale = Math.sqrt(k_x * k_x + k_y * k_y + k_z * k_z);
            return () -> {
                double res = (k_x * context.blockX() + k_y * context.blockY() + k_z * context.blockZ()) / (separation * scale);
                res -= Math.floor(res);
                return res > min && res < max;
            };
        }
    }

    public record CheckerboardCondition(int size) implements MaterialCondition
    {
        public static final MapCodec<CheckerboardCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                (Codec.INT.fieldOf("size").orElse(1).forGetter(a -> a.size))
        ).apply(instance, CheckerboardCondition::new));

        @Override
        public MapCodec<CheckerboardCondition> codec() {
            return CODEC;
        }

        @Override
        public ConditionEvaluator compile(MaterialRuleContext context) {
            return () -> {
                int x = sign(context.blockX());
                int z = sign(context.blockZ());
                return (x > 0) ^ (z > 0);
            };
        }

        private int sign(int coordinate) {
            if (coordinate < 0) return -sign(-1 - coordinate);
            return ((coordinate / size) % 2) * 2 - 1;
        }
    }

    public record TextCondition(int font_size, int char_spacing, int line_spacing, int max_width, String text, TextData data) implements MaterialCondition
    {
        public static final MapCodec<TextCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                (Codec.INT.fieldOf("font_size").orElse(1).forGetter(a -> a.font_size)),
                (Codec.INT.fieldOf("char_spacing").orElse(1).forGetter(a -> a.char_spacing)),
                (Codec.INT.fieldOf("line_spacing").orElse(1).forGetter(a -> a.line_spacing)),
                (Codec.INT.fieldOf("max_width").orElse(Integer.MAX_VALUE).forGetter(a -> a.max_width)),
                (Codec.STRING.fieldOf("text").forGetter(a -> a.text))
        ).apply(instance, (font_size, char_spacing, line_spacing, max_width, text) ->
                new TextCondition(font_size, char_spacing, line_spacing, max_width, text,
                        TextData.genData(char_spacing, max_width, text))));

        public int find(int x, int line_num) {
            int char_num = Collections.binarySearch(data.offsetMap().get(line_num), x);
            if (char_num < 0) char_num = -char_num - 2;
            return char_num;
        }

        @Override
        public MapCodec<TextCondition> codec() {
            return CODEC;
        }

        @Override
        public ConditionEvaluator compile(MaterialRuleContext context) {
            List<List<Integer>> textmap = data.offsetMap();
            List<List<Character>> charmap = data.charMap();
            int longestLine = data.longest_line();
            return () -> {
                int x = context.blockX() / font_size;
                int z = context.blockZ() / font_size;
                int factor = 8 + line_spacing;
                if (x < 0 || z < 0 || x > longestLine || z >= factor * textmap.size()) return false;
                int lineNum = z / factor;
                int charNum = find(x, lineNum);
                int charZ = z % factor;
                if (charZ >= 8 || charNum < 0) return false;
                int charX = x - textmap.get(lineNum).get(charNum);
                return TextData.check(charX, charZ, charmap.get(lineNum).get(charNum));
            };
        }
    }

    public static final DeferredRegister<MapCodec<? extends MaterialCondition>> MATERIAL_CONDITIONS = DeferredRegister.create(MOD_ID, Registries.MATERIAL_CONDITION_TYPE);


    public static void registerConditions() {
        MATERIAL_CONDITIONS.register("linear", () -> LinearCondition.CODEC);
        MATERIAL_CONDITIONS.register("checkerboard", () -> CheckerboardCondition.CODEC);
        MATERIAL_CONDITIONS.register("text", () -> TextCondition.CODEC);
        MATERIAL_CONDITIONS.register();
    }
}
