package net.lerariemann.infinity.mixin.iridescence;

import com.llamalad7.mixinextras.sugar.Local;
import net.lerariemann.infinity.iridescence.Iridescence;
import net.lerariemann.infinity.registry.core.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BottleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BottleItem.class)
public abstract class GlassBottleItemMixin {
    @Shadow protected abstract ItemStack fill(ItemStack stack, Player player, ItemStack outputStack);

    @Inject(method="use", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;emitGameEvent(Lnet/minecraft/entity/Entity;Lnet/minecraft/registry/entry/RegistryEntry;Lnet/minecraft/util/math/BlockPos;)V",
            shift = At.Shift.AFTER), cancellable = true)
    void inj(Level world, Player user, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir, @Local ItemStack itemStack, @Local BlockPos pos) {
        if (Iridescence.isIridescence(world, pos))
            cir.setReturnValue(InteractionResult.SUCCESS.heldItemTransformedTo(fill(itemStack, user,
                    ModItems.IRIDESCENT_POTION.get().getDefaultInstance())));
    }
}
