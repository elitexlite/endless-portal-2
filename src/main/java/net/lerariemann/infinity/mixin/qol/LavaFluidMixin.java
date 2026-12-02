package net.lerariemann.infinity.mixin.qol;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.lerariemann.infinity.registry.core.ModBlocks;
import net.lerariemann.infinity.iridescence.Iridescence;
import net.lerariemann.infinity.util.InfinityMethods;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.LavaFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LavaFluid.class)
public class LavaFluidMixin {
    /* Disabling fire tick in infdims */
    @ModifyExpressionValue(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z"))
    boolean inj(boolean original, @Local(argsOnly = true) ServerLevel world) {
        if (InfinityMethods.isInfinity(world)) return false;
        return original;
    }

    @ModifyArg(method = "spreadTo", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/LevelAccessor;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"), index = 1)
    BlockState inj(BlockState original, @Local(argsOnly = true) LevelAccessor world, @Local(argsOnly = true) BlockPos pos) {
        if (world.getBlockState(pos).is(ModBlocks.IRIDESCENCE.get())) {
            return Iridescence.getRandomColorBlock(world, "glazed_terracotta").defaultBlockState();
        }
        return original;
    }
}
