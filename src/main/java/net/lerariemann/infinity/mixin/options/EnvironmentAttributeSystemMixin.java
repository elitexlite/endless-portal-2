package net.lerariemann.infinity.mixin.options;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.lerariemann.infinity.access.InfinityOptionsAccess;
import net.minecraft.world.clock.ClockInstance;
import net.minecraft.world.clock.ClockManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnvironmentAttributeSystem.class)
public class EnvironmentAttributeSystemMixin {
    @ModifyExpressionValue(method = "addDynamicLayers", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;clockManager()Lnet/minecraft/world/clock/ClockManager;"))
    private static ClockManager infinity$scaleTimelineClock(ClockManager clockManager, @Local(argsOnly = true) Level level) {
        double timeScale = ((InfinityOptionsAccess) (Object) level.dimensionType()).infinity$getOptions().getTimeScale();
        if (timeScale == 1.0) return clockManager;

        return clock -> {
            ClockInstance instance = clockManager.getInstance(clock);
            return new ClockInstance() {
                @Override
                public long totalTicks() {
                    return Math.round(instance.totalTicks() * timeScale);
                }

                @Override
                public float partialTick() {
                    return instance.partialTick();
                }

                @Override
                public float rate() {
                    return (float) (instance.rate() * timeScale);
                }

                @Override
                public boolean isPaused() {
                    return instance.isPaused();
                }
            };
        };
    }
}
