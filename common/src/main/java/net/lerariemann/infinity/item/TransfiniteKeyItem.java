package net.lerariemann.infinity.item;

import net.lerariemann.infinity.InfinityMod;
import net.lerariemann.infinity.block.entity.InfinityPortalBlockEntity;
import net.lerariemann.infinity.options.PortalColorApplier;
import net.lerariemann.infinity.registry.core.ModComponentTypes;
import net.lerariemann.infinity.util.InfinityMethods;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

public class TransfiniteKeyItem extends Item implements PortalDataHolder.Destinable {
    public TransfiniteKeyItem(Properties settings) {
        super(settings);
    }

    @Override
    public DataComponentPatch getPortalComponents(InfinityPortalBlockEntity ipbe) {
        ResourceLocation id = ipbe.getDimension();
        int color = (ipbe.getLevel() instanceof ServerLevel w) ?
                PortalColorApplier.of(id, w.getServer()).apply(BlockPos.ZERO) :
                (int)InfinityMethods.getNumericFromId(id);
        return DataComponentPatch.builder()
                .set(ModComponentTypes.DESTINATION.get(), id)
                .set(ModComponentTypes.COLOR.get(), color & 0xFFFFFF)
                .set(DataComponents.CUSTOM_MODEL_DATA, getDataForClientItem(id, color & 0xFFFFFF))
                .build();
    }

    @Override
    public Optional<DataComponentPatch> getIridComponents(ItemEntity entity) {
        return Optional.of(DataComponentPatch.builder()
                .remove(ModComponentTypes.DESTINATION.get())
                .remove(ModComponentTypes.COLOR.get())
                .build());
    }

    @NotNull
    @Override
    public ResourceLocation getDestination(ItemStack stack) {
        return Objects.requireNonNullElse(stack.getComponents().get(ModComponentTypes.DESTINATION.get()),
                ResourceLocation.parse(InfinityMethods.ofRandomDim)); // no destination component -> randomize
    }

    @Override
    public ItemStack getStack() {
        return getDefaultInstance();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay displayComponent, Consumer<Component> tooltip, TooltipFlag type) {
        super.appendHoverText(stack, context, displayComponent, tooltip, type);
        ResourceLocation dimension = stack.getComponents().get(ModComponentTypes.DESTINATION.get());
        MutableComponent mutableText = (dimension != null)
                ? InfinityMethods.getDimensionNameAsText(dimension)
                : Component.translatable("tooltip.infinity.key.randomise");
        tooltip.accept(mutableText.withStyle(ChatFormatting.GRAY));
    }

    public CustomModelData getDataForClientItem(ItemStack stack) {
        return getDataForClientItem(stack.getComponents().getOrDefault(ModComponentTypes.DESTINATION.get(), InfinityMethods.getId("random")), stack.getComponents().getOrDefault(ModComponentTypes.COLOR.get(), 0));
    }

    public CustomModelData getDataForClientItem(ResourceLocation dimension, int color) {
        String data;
        if (dimension.getPath().contains("generated")) {
            data = "generated";
        } else if (dimension.equals(ResourceLocation.withDefaultNamespace("end"))) {
            data = "end";
        } else if (dimension.equals(InfinityMethods.getId("pride"))) {
            data = "pride";
        } else if (InfinityMod.provider.easterizer.isEaster(dimension.getPath()) || !dimension.getNamespace().equals("infinity")) {
            data = "golden";
        } else {
            data = "random";
        }
        return new CustomModelData(List.of(), List.of(), List.of(data), List.of(color));
    }
}
