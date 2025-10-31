package net.lerariemann.infinity.item;

import net.minecraft.world.item.Item;

public class StarOfLangItem extends Item {
    public StarOfLangItem(Properties settings) {
        super(settings);
    }

    @Override
    public ItemStack getRecipeRemainder(ItemStack stack) {
        return ModItems.STAR_OF_LANG.get().getDefaultInstance();
    }
}
