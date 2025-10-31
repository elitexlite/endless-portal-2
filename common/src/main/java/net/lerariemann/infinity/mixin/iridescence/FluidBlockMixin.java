package net.lerariemann.infinity.mixin.iridescence;

import com.llamalad7.mixinextras.sugar.Local;
import net.lerariemann.infinity.iridescence.Iridescence;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LiquidBlock.class)
public class FluidBlockMixin {
    @ModifyArg(method = "shouldSpreadLiquid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"), index = 1)
    BlockState shouldSpread(BlockState original, @Local Direction dir,
                   @Local(argsOnly = true) Level world, @Local(argsOnly = true) BlockPos pos) {
        FluidState st = world.getFluidState(pos.relative(dir.getOpposite()));
        if (Iridescence.isIridescence(st) && !world.getFluidState(pos).isSource()) {
            return Iridescence.getRandomColorBlock(world, "glazed_terracotta").defaultBlockState();
        }
        return original;
    }
}
