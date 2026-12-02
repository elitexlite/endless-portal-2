package net.lerariemann.infinity.registry.var;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.lerariemann.infinity.util.InfinityMethods;
import net.lerariemann.infinity.util.registry.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

import static net.lerariemann.infinity.InfinityMod.MOD_ID;

public class ModDensityFunctionTypes {
    @FunctionalInterface
    private interface SampledValue {
        double sample(SamplerContext context, int x, int y, int z);
    }

    @FunctionalInterface
    private interface CoordinateValue {
        double sample(int x, int y, int z);
    }

    private static DensitySampler sampler(SampledValue value) {
        return new DensitySampler() {
            @Override
            public void sampleVolume(SamplerContext context, DensityBuffer buffer, DensityVolume volume) {
                DensitySampler.sampleVolumeNaive(context, buffer, volume, this);
            }

            @Override
            public float sampleValue(SamplerContext context, int x, int y, int z) {
                return (float)value.sample(context, x, y, z);
            }
        };
    }

    private static DensitySampler sampler(CoordinateValue value) {
        return sampler((context, x, y, z) -> value.sample(x, y, z));
    }

    interface Nonbinary extends DensityFunction {
        DensityFunction input();
        double apply(double value);

        @Override
        default DensitySampler compileSampler(CompileContext context) {
            DensitySampler inputSampler = input().compileSampler(context);
            return sampler((samplerContext, x, y, z) -> apply(inputSampler.sampleValue(samplerContext, x, y, z)));
        }

        @Override
        default DensityFunction rewriteChildren(DfRewriteRule rule) {
            DensityFunction rewritten = rule.rewrite(input());
            return rewritten == input() ? this : NonbinaryOperation.create(((NonbinaryOperation)this).type(), rewritten);
        }

        @Override
        default int domainAxes() {
            return input().domainAxes();
        }
    }

    record NonbinaryOperation(Type type, DensityFunction input) implements Nonbinary {
        public static NonbinaryOperation create(Type type, DensityFunction input) {
            return new NonbinaryOperation(type, input);
        }

        private static double apply(Type type, double density) {
            return switch (type) {
                case SIN -> Math.sin(density);
                case COS -> Math.cos(density);
                case SQRT -> Math.sqrt(density);
                case INVERT -> Math.abs(density) < 0.001 ? 1000 * Math.signum(density) : 1.0 / density;
                case EXP -> Math.exp(density);
                case LN -> Math.log(density);
            };
        }

        @Override
        public double apply(double density) {
            return NonbinaryOperation.apply(type, density);
        }

        @Override
        public Interval range() {
            Interval inputRange = input.range();
            return Interval.encapsulating((float)apply(type, inputRange.min()), (float)apply(type, inputRange.max()));
        }

        @Override
        public MapCodec<? extends DensityFunction> codec() {
            return type.codec;
        }

        enum Type {
            SIN("sin"),
            COS("cos"),
            SQRT("sqrt"),
            INVERT("invert"),
            LN("ln"),
            EXP("exp");

            private final String name;
            private final MapCodec<NonbinaryOperation> codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    DensityFunction.CODEC.fieldOf("argument").forGetter(NonbinaryOperation::input)
            ).apply(instance, input -> NonbinaryOperation.create(this, input)));

            Type(String name) {
                this.name = name;
            }
        }
    }

    record Coordinate(double scale, int axis) implements DensityFunction {
        public static final MapCodec<Coordinate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("scale").orElse(1.0).forGetter(Coordinate::scale),
                Codec.INT.fieldOf("axis").forGetter(Coordinate::axis)
        ).apply(instance, Coordinate::new));

        @Override
        public DensitySampler compileSampler(CompileContext context) {
            return sampler(this::sample);
        }

        private double sample(int x, int y, int z) {
            double coordinate = switch (axis) {
                case 1 -> x;
                case 2 -> y;
                case 3 -> z;
                case 0 -> Math.max(Math.sqrt((double)x * x + (double)z * z), 0.01);
                case -1 -> Math.acos(x / Math.max(Math.sqrt((double)x * x + (double)z * z), 0.01)) * (z < 0 ? -1 : 1);
                default -> 0.0;
            };
            if (axis == -1 || scale == 0.0) return coordinate;
            double scaled = coordinate * scale;
            scaled -= Math.floor(scaled);
            return (scaled - 0.5) * 2 * Math.PI;
        }

        @Override
        public DensityFunction rewriteChildren(DfRewriteRule rule) {
            return this;
        }

        @Override
        public Interval range() {
            return Interval.of((float)-Math.PI, (float)Math.PI);
        }

        @Override
        public int domainAxes() {
            return switch (axis) {
                case 1 -> AXIS_X;
                case 2 -> AXIS_Y;
                case 3 -> AXIS_Z;
                case 0, -1 -> AXIS_X | AXIS_Z;
                default -> NO_AXES;
            };
        }

        @Override
        public MapCodec<Coordinate> codec() {
            return CODEC;
        }
    }

    record Menger(double scale, int max_y) implements DensityFunction {
        public static final MapCodec<Menger> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("scale").orElse(1.0).forGetter(Menger::scale),
                Codec.INT.fieldOf("max_y").orElse(0).forGetter(Menger::max_y)
        ).apply(instance, Menger::new));

        @Override
        public DensitySampler compileSampler(CompileContext context) {
            return sampler((x, y, z) -> y > max_y || check(x, z) || check(x, y) || check(y, z) ? -scale : scale);
        }

        @Override
        public DensityFunction rewriteChildren(DfRewriteRule rule) {
            return this;
        }

        @Override
        public Interval range() {
            return Interval.encapsulating((float)-scale, (float)scale);
        }

        @Override
        public int domainAxes() {
            return ALL_AXES;
        }

        @Override
        public MapCodec<Menger> codec() {
            return CODEC;
        }

        private static boolean check(int a, int b) {
            int a1 = Math.abs(a);
            int b1 = Math.abs(b);
            while (a1 > 0 && b1 > 0) {
                if (a1 % 3 == 1 && b1 % 3 == 1) return true;
                a1 /= 3;
                b1 /= 3;
            }
            return false;
        }
    }

    record Skygrid(double scale, int size, int separation) implements DensityFunction {
        public static final MapCodec<Skygrid> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.DOUBLE.fieldOf("scale").orElse(1.0).forGetter(Skygrid::scale),
                Codec.INT.fieldOf("size").orElse(1).forGetter(Skygrid::size),
                Codec.INT.fieldOf("separation").orElse(3).forGetter(Skygrid::separation)
        ).apply(instance, Skygrid::new));

        @Override
        public DensitySampler compileSampler(CompileContext context) {
            return sampler((x, y, z) -> {
                int n = separation + size;
                return Math.abs(x) % n < size && Math.abs(y) % n < size && Math.abs(z) % n < size ? scale : -scale;
            });
        }

        @Override
        public DensityFunction rewriteChildren(DfRewriteRule rule) {
            return this;
        }

        @Override
        public Interval range() {
            return Interval.encapsulating((float)-scale, (float)scale);
        }

        @Override
        public int domainAxes() {
            return ALL_AXES;
        }

        @Override
        public MapCodec<Skygrid> codec() {
            return CODEC;
        }
    }

    interface TileableStructure extends DensityFunction {
        int size(int axis);
        boolean testBlock(int x, int y, int z);

        default int normalize(int x, int axis) {
            int a = Math.abs(x < 0 ? x + 1 : x) % size(axis);
            return x < 0 ? size(axis) - 1 - a : a;
        }

        @Override
        default DensitySampler compileSampler(CompileContext context) {
            return sampler((x, y, z) -> testBlock(normalize(x, 0), normalize(y, 1), normalize(z, 2)) ? 1 : -1);
        }

        @Override
        default DensityFunction rewriteChildren(DfRewriteRule rule) {
            return this;
        }

        @Override
        default Interval range() {
            return Interval.of(-1, 1);
        }

        @Override
        default int domainAxes() {
            return ALL_AXES;
        }
    }

    public enum Library implements TileableStructure {
        INSTANCE;
        static final MapCodec<Library> CODEC = MapCodec.unit(INSTANCE);

        @Override
        public int size(int axis) {
            return axis == 1 ? 16 : 15;
        }

        @Override
        public boolean testBlock(int x, int y, int z) {
            int maxXZ = Math.max(Math.abs(7 - x), Math.abs(7 - z));
            int minXZ = Math.min(Math.abs(7 - x), Math.abs(7 - z));
            if (maxXZ == 7) return y >= 3 || y == 0 || minXZ > 1;
            if (maxXZ < 2) return true;
            if (maxXZ == 2 && minXZ == 1) return true;
            return y == 0;
        }

        @Override
        public MapCodec<Library> codec() {
            return CODEC;
        }
    }

    static Noise sampler;
    static Noise sampler2;

    public record Classic(int sealevel) implements DensityFunction {
        public static final MapCodec<Classic> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.INT.fieldOf("sealevel").orElse(64).forGetter(Classic::sealevel)
        ).apply(instance, Classic::new));

        @Override
        public DensitySampler compileSampler(CompileContext context) {
            return sampler((x, y, z) -> y < sample(x, z) ? 1 : -1);
        }

        int sample(int x, int z) {
            double heightLow = sampler.get(x * 1.3, 0, z * 1.3) * 6 - 6;
            double heightHigh = sampler.get(x * 1.3, 200, z * 1.3) * 7.2 + 6;
            if (sampler2.get(x, 0, z) > 0.0) heightHigh = heightLow;
            double heightResult = Math.max(heightLow, heightHigh) / 2;
            if (heightResult < 0.0) heightResult *= 0.8;
            return sealevel + (int)heightResult;
        }

        @Override
        public DensityFunction rewriteChildren(DfRewriteRule rule) {
            return this;
        }

        @Override
        public Interval range() {
            return Interval.of(-1, 1);
        }

        @Override
        public int domainAxes() {
            return ALL_AXES;
        }

        @Override
        public MapCodec<Classic> codec() {
            return CODEC;
        }
    }

    public static final DeferredRegister<MapCodec<? extends DensityFunction>> DENSITY_FUNCTION_TYPES =
            DeferredRegister.create(MOD_ID, Registries.DENSITY_FUNCTION_TYPE);

    public static <T extends DensityFunction> void register(String name, MapCodec<T> codec) {
        DENSITY_FUNCTION_TYPES.register(name, () -> codec);
    }

    public static void registerFunctions() {
        sampler = NormalNoise.createParity(-5, InfinityMethods.genOctaves(8)).create(new LegacyRandomSource(0L));
        sampler2 = NormalNoise.createParity(-6, InfinityMethods.genOctaves(8)).create(new LegacyRandomSource(0L));
        for (NonbinaryOperation.Type type : NonbinaryOperation.Type.values()) {
            register(type.name, type.codec);
        }
        register("coordinate", Coordinate.CODEC);
        register("menger", Menger.CODEC);
        register("skygrid", Skygrid.CODEC);
        register("library", Library.CODEC);
        register("classic", Classic.CODEC);
        DENSITY_FUNCTION_TYPES.register();
    }
}
