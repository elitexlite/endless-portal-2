package net.lerariemann.infinity.mixin.mobs;

import net.lerariemann.infinity.entity.custom.ChaosSlime;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractCubeMob.class)
public class SlimeEntityMixin {
    /* Allows chaos slimes to correctly inherit their additional data when split. */
    @Inject(method = "setUpSplitCube", at = @At("RETURN"))
    private void infinity$inheritChaosSlimeData(AbstractCubeMob child, int size, float xOffset, float zOffset, CallbackInfo ci) {
        if ((Object) this instanceof ChaosSlime parent && child instanceof ChaosSlime split) {
            split.setCore(parent.getCoreForChild());
            split.setColor(parent.getColor());
        }
    }
}
