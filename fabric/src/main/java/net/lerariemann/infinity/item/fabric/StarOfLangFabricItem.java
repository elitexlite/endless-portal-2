package net.lerariemann.infinity.item.fabric;

import net.lerariemann.infinity.item.StarOfLangItem;
import net.lerariemann.infinity.registry.core.ModItems;
import net.minecraft.world.item.ItemStack;

public class StarOfLangFabricItem extends StarOfLangItem {
    public StarOfLangFabricItem(Properties settings) {
        super(settings);
    }

    @Override
    public ItemStack getRecipeRemainder(ItemStack stack) {
        return ModItems.STAR_OF_LANG.get().getDefaultInstance();
    }
    @Override
    public boolean hasCraftingRemainingItem() {
        return true;
    }
}
