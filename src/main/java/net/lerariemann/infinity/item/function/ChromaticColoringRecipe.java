package net.lerariemann.infinity.item.function;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.lerariemann.infinity.registry.core.ModItemFunctions;
import net.lerariemann.infinity.registry.core.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import java.util.function.BiFunction;

public class ChromaticColoringRecipe implements CraftingRecipe {
    private final Ingredient input;
    private final ItemStack output;

    public ChromaticColoringRecipe(Ingredient input, ItemStack output) {
        this.input = input;
        this.output = output;
    }
    @Override
    public CraftingBookCategory category() {
        return CraftingBookCategory.MISC;
    }
    @Override
    public String group() {
        return "";
    }
    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public boolean matches(CraftingInput input, Level world) {
        boolean foundChroma = false;
        for (int k = 0; k < input.size(); k++) {
            ItemStack itemStack = input.getItem(k);
            if (itemStack.is(ModItems.CHROMATIC_MATTER.get())) {
                if (foundChroma) return false;
                foundChroma = true;
            }
            else if (!itemStack.isEmpty()) {
                if (!this.input.test(itemStack)) return false;
            }
        }
        return foundChroma;
    }

    public enum Type implements RecipeType<ChromaticColoringRecipe> {
        INSTANCE
    }
//    @Override
//    public RecipeType<ChromaticColoringRecipe> getType() {
//        return ModRecipeTypes.CHROMATIC_COLORING.get();
//    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack chroma = ItemStack.EMPTY;
        int i = 0;
        for (int k = 0; k < input.size(); k++) {
            ItemStack itemStack = input.getItem(k);
            if (itemStack.is(ModItems.CHROMATIC_MATTER.get())) chroma = itemStack;
            else if (!itemStack.isEmpty()) {
                i++;
            }
        }
        assert !chroma.isEmpty();
        if (i > 0) {
            ItemStack result = output.copyWithCount(i);
            result.applyComponents(chroma.getComponents());
            return result;
        }
        else return chroma.getItem().getDefaultInstance();
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput craftingRecipeInput) {
        NonNullList<ItemStack> defaultedList = NonNullList.withSize(craftingRecipeInput.size(), ItemStack.EMPTY);
        int j = 0;
        for (int i = 0; i < defaultedList.size(); i++) {
            ItemStack itemStack = craftingRecipeInput.getItem(i);
            if (itemStack.is(ModItems.CHROMATIC_MATTER.get()))
                defaultedList.set(i, itemStack.copyWithCount(1));
            else if (!itemStack.isEmpty()) j++;
        }
        return j > 0 ? defaultedList : NonNullList.withSize(craftingRecipeInput.size(), ItemStack.EMPTY);
    }

//    @Override
//    public boolean fits(int width, int height) {
//        return width*height > 1;
//    }

    public Ingredient getInput() {
        return input;
    }


    public ItemStack getResult() {
        return output;
    }

    @Override
    public RecipeSerializer<? extends CraftingRecipe> getSerializer() {
        return ModItemFunctions.CHROMATIC_COLORING.get();
    }

    public record Serializer(BiFunction<Ingredient, ItemStack, ChromaticColoringRecipe> func) {

        public RecipeSerializer<ChromaticColoringRecipe> serializer() {
            return new RecipeSerializer<>(codec(), streamCodec());
        }

        public MapCodec<ChromaticColoringRecipe> codec() {
            return RecordCodecBuilder.mapCodec(instance -> instance.group(
                            Ingredient.CODEC.fieldOf("input").forGetter(recipe -> recipe.input),
                            ItemStack.CODEC.fieldOf("output").forGetter(recipe -> recipe.output))
                    .apply(instance, func));
        }

        public StreamCodec<RegistryFriendlyByteBuf, ChromaticColoringRecipe> streamCodec() {
            return StreamCodec.of(this::write, this::read);
        }

        private ChromaticColoringRecipe read(RegistryFriendlyByteBuf buf) {
            Ingredient input = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
            ItemStack output = ItemStack.STREAM_CODEC.decode(buf);
            return func.apply(input, output);
        }

        private void write(RegistryFriendlyByteBuf buf, ChromaticColoringRecipe recipe) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.input);
            ItemStack.STREAM_CODEC.encode(buf, recipe.output);
        }
    }
}
