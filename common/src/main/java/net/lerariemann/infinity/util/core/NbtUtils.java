package net.lerariemann.infinity.util.core;

import net.lerariemann.infinity.InfinityMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.storage.ValueInput;
import java.util.Random;

/** Contains various common use methods for working with {@link CompoundTag} objects. */
public interface NbtUtils {
    static String getString(CompoundTag data, String key, String def) {
        return (NbtUtils.getType(data, key) == Tag.TAG_STRING) ? NbtUtils.getString(data, key) : def;
    }
    static CompoundTag getCompound(CompoundTag data, String key, CompoundTag def) {
        return (NbtUtils.getType(data, key) == Tag.TAG_COMPOUND) ? NbtUtils.getCompound(data, key) : def;
    }
    static float getFloat(CompoundTag data, String key, float def) {
        return (NbtUtils.getType(data, key) == Tag.TAG_FLOAT) ? NbtUtils.getFloat(data, key) : def;
    }
    static int getInt(CompoundTag data, String key, int def) {
        return (NbtUtils.getType(data, key) == Tag.TAG_INT) ? NbtUtils.getInt(data, key) : def;
    }
    static int getInt(ValueInput data, String key, int def) {
        return NbtUtils.getInt(data, key);
    }
    static double getDouble(CompoundTag data, String key, double def) {
        return (NbtUtils.getType(data, key) == Tag.TAG_DOUBLE) ? NbtUtils.getDouble(data, key) : def;
    }
    static boolean getBoolean(CompoundTag data, String key, boolean def) {
        return (data.contains(key)) ? NbtUtils.getBoolean(data, key) : def;
    }
    static boolean getBoolean(ValueInput data, String key, boolean def) {
        return NbtUtils.getBoolean(data, key);
    }

    static String getString(CompoundTag data, String key) {
        return data.getString(key).orElse("");
    }
    static String getString(ValueInput data, String key) {
        return data.getStringOr(key, "");
    }
    static CompoundTag getCompound(CompoundTag data, String key) {
        return data.getCompound(key).orElse(new CompoundTag());
    }
    static float getFloat(CompoundTag data, String key) {
        return data.getFloat(key).orElse(0f);
    }
    static float getFloat(ValueInput data, String key) {
        return data.getFloatOr(key, 0f);
    }
    static int getInt(CompoundTag data, String key) {
        return data.getInt(key).orElse(0);
    }
    static int getInt(ValueInput data, String key) {
        return data.getIntOr(key, 0);
    }
    static double getDouble(CompoundTag data, String key) {
        return data.getDouble(key).orElse(0d);
    }
    static boolean getBoolean(CompoundTag data, String key) {
        return data.getBoolean(key).orElse(false);
    }
    static boolean getBoolean(ValueInput data, String key) {
        return data.getBooleanOr(key, false);
    }
    static short getShort(CompoundTag data, String key) {
        return data.getShort(key).get();
    }
    static ListTag getList(CompoundTag data, String key, byte nbttype) {
        return data.getList(key).orElse(new ListTag());
    }
    static int getInt(ListTag data, int key) {
        return data.getInt(key).orElse(0);
    }
    static int getType(CompoundTag data, String key) {
        var d = data.get(key);
        if (d != null)
            return d.getId();
        else return -1;
    }

    static String elementToName(Tag e) {
        if (e instanceof CompoundTag compound) return NbtUtils.getString(compound, "Name");
        else return e.asString().orElse("");
    }
    static CompoundTag nameToElement(String block) {
        CompoundTag res = new CompoundTag();
        res.putString("Name", block);
        return res;
    }
    static CompoundTag nameToFluid(String block) {
        CompoundTag res = new CompoundTag();
        res.putString("Name", block);
        res.putString("fluidName", block);
        return res;
    }

    static CompoundTag blockToSimpleStateProvider(CompoundTag block) {
        CompoundTag res = new CompoundTag();
        res.putString("type", "minecraft:simple_state_provider");
        res.put("state", block);
        return res;
    }

    static void addBounds(CompoundTag res, int lbound, int bound) {
        res.putInt("min_inclusive", lbound);
        res.putInt("max_inclusive", bound);
    }

    static void addBounds(CompoundTag res, Random random, int lbound, int bound) {
        int a = random.nextInt(lbound, bound);
        int b = random.nextInt(lbound, bound);
        addBounds(res, Math.min(a, b), Math.max(a, b));
    }

    static Tag randomIntProvider(Random random, int bound, boolean acceptDistributions) {
        return randomIntProvider(random, 0, bound, acceptDistributions);
    }

    static Tag randomIntProvider(Random random, int lbound, int bound, boolean acceptDistributions) {
        int i = random.nextInt(acceptDistributions ? 6 : 4);
        CompoundTag res = new CompoundTag();
        switch(i) {
            case 0 -> {
                res.putString("type", "constant");
                res.putInt("value", random.nextInt(lbound, bound));
                return res;
            }
            case 1, 2 -> {
                res.putString("type", i==1 ? "uniform" : "biased_to_bottom");
                addBounds(res, random, lbound, bound);
                return res;
            }
            case 4 -> {
                res.putString("type", "clamped");
                addBounds(res, random, lbound, bound);
                res.put("source", randomIntProvider(random, lbound, bound, false));
                return res;
            }
            case 3 -> {
                res.putString("type", "clamped_normal");
                addBounds(res, random, lbound, bound);
                res.putDouble("mean", lbound + random.nextDouble()*(bound-lbound));
                res.putDouble("deviation", random.nextExponential());
                return res;
            }
            case 5 -> {
                res.putString("type", "weighted_list");
                int j = 2 + random.nextInt(0, 5);
                ListTag list = new ListTag();
                for (int k=0; k<j; k++) {
                    CompoundTag element = new CompoundTag();
                    element.put("data", randomIntProvider(random, lbound, bound, false));
                    element.putInt("weight", random.nextInt(100));
                    list.add(element);
                }
                res.put("distribution", list);
                return res;
            }
        }
        return res;
    }

    static CompoundTag randomHeightProvider(Random random, int lbound, int bound, boolean acceptDistributions, boolean trim) {
        int i = random.nextInt(acceptDistributions ? 6 : 5);
        String[] types = new String[]{"uniform", "biased_to_bottom", "very_biased_to_bottom", "trapezoid", "constant", "weighted_list"};
        CompoundTag res = new CompoundTag();
        res.putString("type", types[i]);
        switch (i) {
            case 4 -> {
                CompoundTag value = new CompoundTag();
                value.putInt("absolute", random.nextInt(lbound, bound));
                res.put("value", value);
            }
            case 0, 1, 2, 3 -> {
                CompoundTag min_inclusive = new CompoundTag();
                CompoundTag max_inclusive = new CompoundTag();
                int min, max;
                if (!trim && (i == 3)) {
                    int center = random.nextInt(lbound, bound);
                    int sigma = random.nextInt(bound-lbound);
                    min = center - sigma;
                    max = center + sigma;
                }
                else {
                    int k = random.nextInt(lbound, bound);
                    int j = random.nextInt(lbound, bound);
                    min = Math.min(k, j);
                    max = Math.max(k, j);
                }
                min_inclusive.putInt("absolute", min);
                max_inclusive.putInt("absolute", max);
                res.put("min_inclusive", min_inclusive);
                res.put("max_inclusive", max_inclusive);
                int randomBound = max - min;
                if (randomBound <= 1) {
                    InfinityMod.LOGGER.debug("Corrected random bound of: {} to 2!", randomBound);
                    randomBound = 2;
                }
                if (i==3 && random.nextBoolean()) res.putInt("plateau", random.nextInt(1, randomBound));
                else if (i!=0) res.putInt("inner", 1 + (int)Math.floor(random.nextExponential()));
            }
            case 5 -> {
                int j = 2 + random.nextInt(0, 5);
                ListTag list = new ListTag();
                for (int k=0; k<j; k++) {
                    CompoundTag element = new CompoundTag();
                    element.put("data", randomHeightProvider(random, lbound, bound, false, trim));
                    element.putInt("weight", random.nextInt(100));
                    list.add(element);
                }
                res.put("distribution", list);
            }
        }
        return res;
    }

    static CompoundTag randomFloatProvider(Random random, float lbound, float bound) {
        int i = random.nextInt(3);
        String[] types = new String[]{"uniform", "clamped_normal", "trapezoid"};
        CompoundTag res = new CompoundTag();
        res.putString("type", types[i]);
        float a = random.nextFloat(lbound, bound);
        float b = random.nextFloat(lbound, bound);
        float min = Math.min(a, b);
        float max = Math.max(a, b);
        switch (i) {
            case 0 -> {
                res.putFloat("max_exclusive", max);
                res.putFloat("min_inclusive", min);
            }
            case 1 -> {
                res.putFloat("max", max);
                res.putFloat("min", min);
                res.putFloat("mean", random.nextFloat(min, max));
                res.putFloat("deviation", random.nextFloat(max - min));
            }
            case 2 -> {
                res.putFloat("max", max);
                res.putFloat("min", min);
                res.putFloat("plateau", random.nextFloat(max - min));
            }
        }
        return res;
    }
}
