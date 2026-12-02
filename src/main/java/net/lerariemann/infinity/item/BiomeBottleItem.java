package net.lerariemann.infinity.item;

import net.lerariemann.infinity.block.custom.BiomeBottleBlock;
import net.lerariemann.infinity.registry.core.ModComponentTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import java.util.List;
import java.util.function.Consumer;

public class BiomeBottleItem extends BlockItem {
    public BiomeBottleItem(Block block, Properties settings) {
        super(block, settings);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay displayComponent, Consumer<Component> tooltip, TooltipFlag type) {
        super.appendHoverText(stack, context, displayComponent, tooltip, type);
        ResourceLocation biome = stack.getComponents().get(ModComponentTypes.BIOME_CONTENTS.get());
        if (biome != null) {
            tooltip.accept(Component.translatable(Util.makeDescriptionId("biome", biome)).withStyle(ChatFormatting.GRAY));
        }
        else {
            MutableComponent mutableText = Component.translatable("caption.infinity.biomebottle.empty");
            tooltip.accept(mutableText.withStyle(ChatFormatting.GRAY));
        }
        if (type.isAdvanced()) {
            tooltip.accept(Component.translatable("caption.infinity.biomebottle.charge", BiomeBottleBlock.getCharge(stack)).withStyle(ChatFormatting.GRAY));
        }
    }
}
