package net.lerariemann.infinity.features;

import net.minecraft.world.level.levelgen.feature.Feature;

abstract class ConfigFeature<C> implements Feature {
    protected final C config;

    protected ConfigFeature(C config) {
        this.config = config;
    }
}
