package net.lerariemann.infinity.item;

import net.lerariemann.infinity.block.custom.AltarBlock;
import net.lerariemann.infinity.block.entity.ChromaticBlockEntity;
import net.lerariemann.infinity.block.entity.InfinityPortalBlockEntity;
import net.lerariemann.infinity.registry.core.ModBlocks;
import net.lerariemann.infinity.registry.core.ModComponentTypes;
import net.lerariemann.infinity.registry.var.ModTags;
import net.lerariemann.infinity.util.InfinityMethods;
import net.lerariemann.infinity.util.var.ColorLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import I;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

public class ChromaticItem extends Item implements PortalDataHolder {
    public ChromaticItem(Properties settings) {
        super(settings);
    }
    @Override
    public DataComponentPatch getPortalComponents(InfinityPortalBlockEntity ipbe) {
        return ofColor(ipbe.getPortalColor());
    }
    @Override
    public Optional<DataComponentPatch> getIridComponents(ItemEntity entity) {
        Vec3 pos = entity.position();
        int hue = (int)(360*InfinityMethods.sampler.getValue(pos.x, pos.y, pos.z));
        return Optional.of(ofHue(hue));
    }

    @Override
    public ItemStack getStack() {
        return getDefaultInstance();
    }

    public static void playDing(Player player, float pitch) {
        player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.5f, pitch);
    }

    static DataComponentPatch ofColor(int color) {
        return DataComponentPatch.builder()
                .set(ModComponentTypes.COLOR.get(), color)
                .set(DataComponents.CUSTOM_MODEL_DATA, InfinityMethods.getColoredModel(color))
                .remove(ModComponentTypes.DYE_COLOR.get())
                .remove(ModComponentTypes.HUE.get())
                .build();
    }
    static DataComponentPatch ofHue(int hue) {
        var color = ColorLogic.getPureHue(hue/360f);
        return DataComponentPatch.builder()
                .set(ModComponentTypes.COLOR.get(), color)
                .set(DataComponents.CUSTOM_MODEL_DATA, InfinityMethods.getColoredModel(color))
                .remove(ModComponentTypes.DYE_COLOR.get())
                .set(ModComponentTypes.HUE.get(), hue)
                .build();
    }
    static DataComponentPatch ofDye(DyeColor dyeColor) {
        var color = ColorLogic.getChromaticColor(dyeColor);
        return DataComponentPatch.builder()
                .set(ModComponentTypes.COLOR.get(), color)
                .set(DataComponents.CUSTOM_MODEL_DATA, InfinityMethods.getColoredModel(color))
                .set(ModComponentTypes.DYE_COLOR.get(), dyeColor.name())
                .remove(ModComponentTypes.HUE.get())
                .build();
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return super.useOn(context);
        return useOnBlock(player, context.getHand(), context.getLevel(), context.getClickedPos(), context.getItemInHand())
                ? InteractionResult.SUCCESS : super.useOn(context);
    }

    public boolean useOnBlock(Player player, InteractionHand hand, Level world, BlockPos pos, ItemStack currStack) {
        BlockState oldState = world.getBlockState(pos);
        int currColor = currStack.getOrDefault(ModComponentTypes.COLOR.get(), 0xFFFFFF);
        int currHue = currStack.getOrDefault(ModComponentTypes.HUE.get(), -1);
        if (player.isShiftKeyDown()) { //copy color
            ItemStack newStack = currStack.copy();
            int i = -1;
            if (world.getBlockEntity(pos) instanceof ChromaticBlockEntity cbe) i = cbe.getTint();
            else if (oldState.is(ModBlocks.ALTAR.get())) {
                int altarState = oldState.getValue(AltarBlock.COLOR);
                if (altarState == 0) i = ColorLogic.getChromaticColor(DyeColor.LIGHT_GRAY);
                else {
                    int hue = (altarState - 1) * (360 / (AltarBlock.numColors - 1));
                    if (!ColorLogic.matchesPureHue(currColor, hue))
                        newStack.applyComponentsAndValidate(ofHue(hue));
                    else return false;
                }
            }
            else { //copy color from vanilla blocks
                DyeColor dyeColor = ColorLogic.getColorByState(oldState);
                if (dyeColor != null &&
                        !dyeColor.name().equals(newStack.getOrDefault(ModComponentTypes.DYE_COLOR.get(), "null"))) {
                    newStack.applyComponentsAndValidate(ofDye(dyeColor));
                }
                else return false;
            }
            if (i > 0) {
                if (currHue > 0) {
                    if (ColorLogic.matchesPureHue(i, currHue)) return false;
                    newStack.applyComponentsAndValidate(ofColor(i));
                }
                else if (i != currColor) newStack.applyComponentsAndValidate(ofColor(i));
                else return false;
            }
            player.setItemInHand(hand, newStack);
            playDing(player, 0.5f);
            return true;
        }
        else { //paste color to blocks
            if (oldState.is(ModTags.IRIDESCENT_BLOCKS)) return false;
            boolean bl = currStack.has(ModComponentTypes.DYE_COLOR.get());
            BlockState state = ColorLogic.recolor(bl ? currStack.get(ModComponentTypes.DYE_COLOR.get()) : "infinity:chromatic", oldState);
            if (state == null) return false;
            world.setBlockAndUpdate(pos, state);
            AtomicBoolean cancel = new AtomicBoolean(false);
            if (!bl && world.getBlockEntity(pos) instanceof ChromaticBlockEntity cbe) {
                if (currHue > 0) cbe.setColor(currHue, 255, 255, cancel);
                else cbe.setColor(currColor, cancel);
            }
            if (!cancel.get()) {
                playDing(player, 1f);
                return true;
            }
        }
        return false;
    }
}
