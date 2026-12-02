package net.lerariemann.infinity.item.function;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.lerariemann.infinity.registry.core.ModItemFunctions;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;

public abstract class CollisionCraftingRecipe extends SingleItemRecipe {
    private final Ingredient input;
    private final ItemStack output;
    private final String lore;

    public CollisionCraftingRecipe(Ingredient input, ItemStack output, String lore) {
        super(new Recipe.CommonInfo(false), input, ItemStackTemplate.fromStack(output));
        this.input = input;
        this.output = output;
        this.lore = lore;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level world) {
        if (world.isClientSide()) return false;
        return this.input.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input) {
        return output;
    }

//    @Override
//    public boolean fits(int width, int height) {
//        return true;
//    }

    public ItemStack getResult() {
        return output.copy();
    }

    public Ingredient getInput() {
        return input;
    }
    public String getLore() { return lore; }

    public enum Type implements RecipeType<CollisionCraftingRecipe> {
        PORTAL,
        IRIDESCENCE
    }

    public record Serializer(Function3<Ingredient, ItemStack, String, CollisionCraftingRecipe> func) {

        public RecipeSerializer<CollisionCraftingRecipe> serializer() {
            return new RecipeSerializer<>(codec(), streamCodec());
        }

        public MapCodec<CollisionCraftingRecipe> codec() {
            return RecordCodecBuilder.mapCodec(instance -> instance.group(
                            Ingredient.CODEC.fieldOf("input").forGetter(recipe -> recipe.input),
                            ItemStack.CODEC.fieldOf("output").forGetter(recipe -> recipe.output),
                            ExtraCodecs.NON_EMPTY_STRING.fieldOf("lore").forGetter(recipe -> recipe.lore))
                    .apply(instance, func));
        }

        public StreamCodec<RegistryFriendlyByteBuf, CollisionCraftingRecipe> streamCodec() {
            return StreamCodec.of(this::write, this::read);
        }

        private CollisionCraftingRecipe read(RegistryFriendlyByteBuf buf) {
            Ingredient input = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
            ItemStack output = ItemStack.STREAM_CODEC.decode(buf);
            String str = ByteBufCodecs.STRING_UTF8.decode(buf);
            return func.apply(input, output, str);
        }

        private void write(RegistryFriendlyByteBuf buf, CollisionCraftingRecipe recipe) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.input);
            ItemStack.STREAM_CODEC.encode(buf, recipe.output);
            ByteBufCodecs.STRING_UTF8.encode(buf, recipe.lore);
        }
    }

    public static class OfPortal extends CollisionCraftingRecipe {
        public OfPortal(Ingredient input, ItemStack output, String lore) {
            super(input, output, lore);
        }
        @Override
        public RecipeSerializer<? extends SingleItemRecipe> getSerializer() {
            return ModItemFunctions.PORTAL_CRAFTING.get();
        }
        @Override
        public RecipeType<? extends SingleItemRecipe> getType() {
            return ModItemFunctions.PORTAL_CRAFTING_TYPE.get();
        }

        @Override
        public PlacementInfo placementInfo() {
            return PlacementInfo.NOT_PLACEABLE;
        }
        @Override
        public String group() {
            return "";
        }

        @Override
        public RecipeBookCategory recipeBookCategory() {
            return null;
        }
    }

    public static class OfIridescence extends CollisionCraftingRecipe {
        public OfIridescence(Ingredient input, ItemStack output, String lore) {
            super(input, output, lore);
        }
        @Override
        public RecipeSerializer<? extends SingleItemRecipe> getSerializer() {
            return ModItemFunctions.IRIDESCENCE_CRAFTING.get();
        }
        @Override
        public RecipeType<? extends SingleItemRecipe> getType() {
            return ModItemFunctions.IRIDESCENCE_CRAFTING_TYPE.get();
        }

        @Override
        public PlacementInfo placementInfo() {
            return PlacementInfo.NOT_PLACEABLE;
        }
        @Override
        public String group() {
            return "";
        }

        @Override
        public RecipeBookCategory recipeBookCategory() {
            return null;
        }
    }
}
