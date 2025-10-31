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
    @ModifyArg(method = "receiveNeighborFluids", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;)Z", ordinal = 0), index = 1)
    BlockState inj(BlockState original, @Local Direction dir,
                   @Local(argsOnly = true) Level world, @Local(argsOnly = true) BlockPos pos) {
        FluidState st = world.getFluidState(pos.relative(dir.getOpposite()));
        if (Iridescence.isIridescence(st) && !world.getFluidState(pos).isSource()) {
            return Iridescence.getRandomColorBlock(world, "glazed_terracotta").defaultBlockState();
        }
        return original;
    }
}
