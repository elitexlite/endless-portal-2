package net.lerariemann.infinity.entity.custom;

import com.mojang.serialization.Codec;
import net.lerariemann.infinity.InfinityMod;
import net.lerariemann.infinity.iridescence.Iridescence;
import net.lerariemann.infinity.util.core.ConfigType;
import net.lerariemann.infinity.util.core.NbtUtils;
import net.lerariemann.infinity.util.core.RandomProvider;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.mob.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.EatBlockGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Supplier;

public class ChaosPawn extends AbstractChessFigure {
    public static final EntityDataAccessor<CompoundTag> colors = SynchedEntityData.defineId(ChaosPawn.class, EntityDataSerializers.COMPOUND_TAG);
    public static final EntityDataAccessor<Integer> special_case = SynchedEntityData.defineId(ChaosPawn.class, EntityDataSerializers.INT);

    public ChaosPawn(EntityType<? extends ChaosPawn> entityType, Level world) {
        super(entityType, world);
    }
    public void setColors(Map<String, Integer> i) {
        CompoundTag nbtCompound = new CompoundTag();
        Arrays.stream((new String[]{"body", "left_arm", "right_arm", "left_leg", "right_leg", "head", "hat"})).forEach(
                s -> nbtCompound.putInt(s, i.get(s)));
        this.entityData.set(colors, nbtCompound);
    }

    public LinkedHashMap<String, Integer> getColorMap(CompoundTag nbtCompound) {
        LinkedHashMap<String, Integer> i = new LinkedHashMap<>();
        Arrays.stream((new String[]{"body", "left_arm", "right_arm", "left_leg", "right_leg", "head", "hat"})).forEach(
                s -> nbtCompound.putInt(s, nbtCompound.getIntOr(s, 0)));
        return i;
    }

    public CompoundTag getColors() {
        return this.entityData.get(colors);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.FOLLOW_RANGE, 35.0)
                .add(Attributes.SCALE, 0.9)
                .add(Attributes.MOVEMENT_SPEED, 0.25F);
    }
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(colors, new CompoundTag());
        builder.define(special_case, -1);
    }
    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(5, new EatBlockGoal(this));
    }

    @Override
    public void ate() {
        super.ate();
        this.setAllColors(this.level().getBiome(this.blockPosition()).value().getGrassColor(this.getX(), this.getZ()));
    }

    @Override
    public Component getTypeName() {
        int i = getCase();
        return switch (i) {
            case 0 -> Component.translatable("entity.infinity.pawn_black");
            case 1 -> Component.translatable("entity.infinity.pawn_white");
            default -> super.getTypeName();
        };
    }

    public int getCase() {
        return entityData.get(special_case);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.store("colors", Codec.unboundedMap(ExtraCodecs.NON_EMPTY_STRING, ExtraCodecs.POSITIVE_INT), getColorMap(getColors()));
        nbt.putInt("case", getCase());
    }
    @Override
    public void readAdditionalSaveData(ValueInput nbt) {
        super.readAdditionalSaveData(nbt);
        this.setColors(nbt.read("colors", Codec.unboundedMap(ExtraCodecs.NON_EMPTY_STRING, ExtraCodecs.POSITIVE_INT)).get());
        this.entityData.set(special_case, NbtUtils.getInt(nbt, "case"));
    }

    // TODO mojang plz
//    @Override
//    public RegistryKey<LootTable> getLootTableId() {
//        Identifier i = switch (getCase()) {
//            case 0 -> Identifier.of("infinity:entities/chaos_pawn_black");
//            case 1 -> Identifier.of("infinity:entities/chaos_pawn_white");
//            default -> {
//                boolean bl = RandomProvider.rule("pawnsCanDropIllegalItems");
//                if (bl) yield Identifier.of(""); //loot is defined in dropEquipment instead
//                else yield Identifier.of(InfinityMod.provider.randomName(random, ConfigType.LOOT_TABLES));
//            }
//        };
//        return RegistryKey.of(RegistryKeys.LOOT_TABLE, i);
//    }

    public static LinkedHashMap<String, Integer> getColorSetup(Supplier<Integer> colorSupplier) {
        LinkedHashMap<String, Integer> c = new LinkedHashMap<>();
        Arrays.stream((new String[]{"body", "left_arm", "right_arm", "left_leg", "right_leg"})).forEach(
                s -> c.put(s, colorSupplier.get()));
        int head = colorSupplier.get();
        c.put("head", head);
        c.put("hat", 0xFFFFFF ^ head);
        return c;
    }


    public void setAllColors(int color) {
        this.setColors(getColorSetup(() -> color));
    }

    @Override
    public boolean isBlackOrWhite() {
        return entityData.get(special_case) != -1 && !Iridescence.isUnderEffect(this);
    }

    public void initFromBlock(BlockState state) {
        if (state.is(Blocks.WHITE_WOOL) || state.is(Blocks.WHITE_CONCRETE)) {
            chess(true);
        }
        else if (state.is(Blocks.BLACK_WOOL) || state.is(Blocks.BLACK_CONCRETE)) {
            chess(false);
        }
        else unchess();
    }

    public void chess(boolean white) {
        entityData.set(special_case, white ? 1 : 0);
        setAllColors(white ? 0xFFFFFF : 0);
    }
    
    public void unchess() {
        entityData.set(special_case, -1);
        setColors(getColorSetup(() -> random.nextInt(16777216)));
    }

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, EntitySpawnReason spawnReason, @Nullable SpawnGroupData entityData) {
        initFromBlock(world.getBlockState(this.blockPosition().below()));
        double i = random.nextDouble() * 40;
        Objects.requireNonNull(this.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(i);
        this.setHealth((float)i);
        return super.finalizeSpawn(world, difficulty, spawnReason, entityData);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel world, DamageSource source, boolean causedByPlayer) {
        super.dropCustomDeathLoot(world, source, causedByPlayer);
        if (!this.isBlackOrWhite() && RandomProvider.rule("pawnsCanDropIllegalItems")) {
            String s = InfinityMod.provider.randomName(random, ConfigType.ITEMS);
            double i = Objects.requireNonNull(this.getAttribute(Attributes.MAX_HEALTH)).getBaseValue() / 10;
            ItemStack stack = BuiltInRegistries.ITEM.getValue(ResourceLocation.parse(s)).getDefaultInstance().copyWithCount((int) (i * i));
            stack.applyComponents(DataComponentMap.builder().set(DataComponents.MAX_STACK_SIZE, 64).build());
            this.spawnAtLocation(world, stack);
        }
    }
}
