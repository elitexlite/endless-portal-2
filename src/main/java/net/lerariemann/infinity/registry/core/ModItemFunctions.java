package net.lerariemann.infinity.registry.core;

import net.lerariemann.infinity.util.registry.DeferredRegister;
import net.lerariemann.infinity.util.registry.RegistrySupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.lerariemann.infinity.block.custom.BiomeBottleBlock;
import net.lerariemann.infinity.item.function.*;
import net.lerariemann.infinity.util.InfinityMethods;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DispensibleContainerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.phys.Vec3;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.Supplier;

import static net.lerariemann.infinity.InfinityMod.MOD_ID;

public class ModItemFunctions {
    public static final DeferredRegister<MapCodec<? extends LootItemFunction>> LOOT_FUNCTION_TYPES =
            DeferredRegister.create(MOD_ID, Registries.LOOT_FUNCTION_TYPE);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(MOD_ID, Registries.RECIPE_SERIALIZER);
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(MOD_ID, Registries.RECIPE_TYPE);

    public static RegistrySupplier<MapCodec<? extends LootItemFunction>> SET_BIOME_BOTTLE_LEVEL =
            LOOT_FUNCTION_TYPES.register("set_biome_bottle_level", () -> SetLevelLootFunction.CODEC);
    public static RegistrySupplier<MapCodec<? extends LootItemFunction>> SET_ALTAR_STATE =
            LOOT_FUNCTION_TYPES.register("set_altar_state", () -> SetAltarStateLootFunction.CODEC);

    //special recipe serializers
    public static RegistrySupplier<RecipeSerializer<BiomeBottleCombiningRecipe>> BIOME_BOTTLE_COMBINING =
            RECIPE_SERIALIZERS.register("biome_bottle_combining", () ->
                    customRecipe(BiomeBottleCombiningRecipe::new));
    public static RegistrySupplier<RecipeSerializer<F4RechargingRecipe>> F4_RECHARGING =
            RECIPE_SERIALIZERS.register("f4_recharging", () ->
                    customRecipe(F4RechargingRecipe::new));
    public static RegistrySupplier<RecipeSerializer<ChromaCarpetRecipe>> CARPET =
            RECIPE_SERIALIZERS.register("chroma_carpet", () ->
                    customRecipe(ChromaCarpetRecipe::new));
    //regular recipe serializers
    public static RegistrySupplier<RecipeSerializer<ChromaticColoringRecipe>> CHROMATIC_COLORING =
            RECIPE_SERIALIZERS.register("chromatic_coloring", () ->
                    new ChromaticColoringRecipe.Serializer(ChromaticColoringRecipe::new).serializer());
    public static RegistrySupplier<RecipeSerializer<CollisionCraftingRecipe>> PORTAL_CRAFTING =
            RECIPE_SERIALIZERS.register("collision_portal", () ->
                    new CollisionCraftingRecipe.Serializer(CollisionCraftingRecipe.OfPortal::new).serializer());
    public static RegistrySupplier<RecipeSerializer<CollisionCraftingRecipe>> IRIDESCENCE_CRAFTING =
            RECIPE_SERIALIZERS.register("collision_iridescence", () ->
                    new CollisionCraftingRecipe.Serializer(CollisionCraftingRecipe.OfIridescence::new).serializer());
    //recipe types
    public static RegistrySupplier<RecipeType<CollisionCraftingRecipe>> PORTAL_CRAFTING_TYPE =
            RECIPE_TYPES.register("collision_portal", () -> CollisionCraftingRecipe.Type.PORTAL);
    public static RegistrySupplier<RecipeType<CollisionCraftingRecipe>> IRIDESCENCE_CRAFTING_TYPE =
            RECIPE_TYPES.register("collision_iridescence", () -> CollisionCraftingRecipe.Type.IRIDESCENCE);
    public static RegistrySupplier<RecipeType<ChromaticColoringRecipe>> CHROMATIC_COLORING_TYPE =
            RECIPE_TYPES.register("chromatic_coloring", () -> ChromaticColoringRecipe.Type.INSTANCE);

    private static <T extends CustomRecipe> RecipeSerializer<T> customRecipe(Supplier<T> factory) {
        T recipe = factory.get();
        return new RecipeSerializer<>(MapCodec.unit(recipe), StreamCodec.unit(recipe));
    }

    public static void registerItemFunctions() {
        LOOT_FUNCTION_TYPES.register();
        RECIPE_SERIALIZERS.register();
        RECIPE_TYPES.register();
    }

    public static void registerDispenserBehaviour() {
        DispenserBlock.registerBehavior(ModItems.IRIDESCENCE_BUCKET.get(), new DefaultDispenseItemBehavior() {
            public ItemStack execute(BlockSource pointer, ItemStack stack) {
                DispensibleContainerItem fluidModificationItem = (DispensibleContainerItem)stack.getItem();
                BlockPos blockPos = pointer.pos().relative(pointer.state().getValue(DispenserBlock.FACING));
                Level world = pointer.level();
                if (fluidModificationItem.emptyContents(null, world, blockPos, null)) {
                    fluidModificationItem.checkExtraContent(null, world, stack, blockPos);
                    return this.consumeWithRemainder(pointer, stack, Items.BUCKET.getDefaultInstance());
                } else {
                    return new DefaultDispenseItemBehavior().dispense(pointer, stack);
                }
            }
        });
    }

    public static void checkCollisionRecipes(ServerLevel w, ItemEntity itemEntity,
                                             RecipeType<CollisionCraftingRecipe> recipeType,
                                             Function<Item, Optional<DataComponentPatch>> componentFunction) {
        if (itemEntity.isRemoved()) return;
        ItemStack itemStack = itemEntity.getItem();
        Optional<RecipeHolder<CollisionCraftingRecipe>> match = w.recipeAccess()
                .getRecipeFor(recipeType, new SingleRecipeInput(itemStack), w);
        if (match.isEmpty()) return;
        ItemStack resStack = match.get().value().assemble(new SingleRecipeInput(itemStack));
        if (resStack.is(itemStack.getItem())) resStack = itemStack.copy();
        componentFunction.apply(resStack.getItem()).ifPresent(resStack::applyComponentsAndValidate);

        Vec3 v = itemEntity.getDeltaMovement();
        ItemEntity result = new ItemEntity(w, itemEntity.getX(), itemEntity.getY(), itemEntity.getZ(),
                resStack.copyWithCount(itemEntity.getItem().getCount()),
                -v.x, -v.y, -v.z);
        w.addFreshEntity(result);
        itemEntity.remove(Entity.RemovalReason.CHANGED_DIMENSION);
    }

    @Environment(EnvType.CLIENT)
    public static void registerModelPredicates() {
        /*
        ItemPropertiesRegistry.register(ModItems.TRANSFINITE_KEY.get(), InfinityMethods.getId("key"), (stack, world, entity, seed) -> {
            Identifier id = ModItems.TRANSFINITE_KEY.get().getDestination(stack);
            String s = id.toString();
            if (s.contains("infinity:generated_")) return 0.01f;
            return switch(s) {
                case InfinityMethods.ofRandomDim -> 0.02f;
                case "minecraft:the_end" -> 0.03f;
                case "infinity:pride" -> 0.04f;
                default -> 0;
            };
        });
        ItemPropertiesRegistry.register(ModItems.BIOME_BOTTLE_ITEM.get(), InfinityMethods.getId("bottle"),
                (stack, world, entity, seed) -> {
                    int charge = BiomeBottleBlock.getCharge(stack);
                    return Math.clamp(charge / 1000.0f, 0f, 1f);
                });
        ItemPropertiesRegistry.register(ModItems.F4.get(), InfinityMethods.getId("f4"),
                (stack, world, entity, seed) -> {
                    Identifier id = ModItems.F4.get().getDestination(stack);
                    if (id == null) return 0.0f;
                    if (id.toString().equals(InfinityMethods.ofRandomDim)) return 0.02f;
                    return 0.01f;
                });
                
         */
    }


}
