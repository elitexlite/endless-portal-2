package net.lerariemann.infinity.entity.custom;

import com.mojang.serialization.Codec;
import net.lerariemann.infinity.InfinityMod;
import net.lerariemann.infinity.iridescence.Iridescence;
import net.lerariemann.infinity.util.core.ConfigType;
import net.lerariemann.infinity.util.core.NbtUtils;
import net.lerariemann.infinity.util.core.RandomProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.*;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.world.*;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Supplier;

public class ChaosPawn extends AbstractChessFigure {
    public static final TrackedData<NbtCompound> colors = DataTracker.registerData(ChaosPawn.class, TrackedDataHandlerRegistry.NBT_COMPOUND);
    public static final TrackedData<Integer> special_case = DataTracker.registerData(ChaosPawn.class, TrackedDataHandlerRegistry.INTEGER);

    public ChaosPawn(EntityType<? extends ChaosPawn> entityType, World world) {
        super(entityType, world);
    }
    public void setColors(Map<String, Integer> i) {
        NbtCompound nbtCompound = new NbtCompound();
        Arrays.stream((new String[]{"body", "left_arm", "right_arm", "left_leg", "right_leg", "head", "hat"})).forEach(
                s -> nbtCompound.putInt(s, i.get(s)));
        this.dataTracker.set(colors, nbtCompound);
    }

    public LinkedHashMap<String, Integer> getColorMap(NbtCompound nbtCompound) {
        LinkedHashMap<String, Integer> i = new LinkedHashMap<>();
        Arrays.stream((new String[]{"body", "left_arm", "right_arm", "left_leg", "right_leg", "head", "hat"})).forEach(
                s -> nbtCompound.putInt(s, nbtCompound.getInt(s, 0)));
        return i;
    }

    public NbtCompound getColors() {
        return this.dataTracker.get(colors);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.ATTACK_DAMAGE, 5.0)
                .add(EntityAttributes.FOLLOW_RANGE, 35.0)
                .add(EntityAttributes.SCALE, 0.9)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.25F);
    }
    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(colors, new NbtCompound());
        builder.add(special_case, -1);
    }
    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.add(5, new EatGrassGoal(this));
    }

    @Override
    public void onEatingGrass() {
        super.onEatingGrass();
        this.setAllColors(this.getWorld().getBiome(this.getBlockPos()).value().getGrassColorAt(this.getX(), this.getZ()));
    }

    @Override
    public Text getDefaultName() {
        int i = getCase();
        return switch (i) {
            case 0 -> Text.translatable("entity.infinity.pawn_black");
            case 1 -> Text.translatable("entity.infinity.pawn_white");
            default -> super.getDefaultName();
        };
    }

    public int getCase() {
        return dataTracker.get(special_case);
    }

    @Override
    public void writeCustomData(WriteView nbt) {
        super.writeCustomData(nbt);
        nbt.put("colors", Codec.unboundedMap(Codecs.NON_EMPTY_STRING, Codecs.POSITIVE_INT), getColorMap(getColors()));
        nbt.putInt("case", getCase());
    }
    @Override
    public void readCustomData(ReadView nbt) {
        super.readCustomData(nbt);
        this.setColors(nbt.read("colors", Codec.unboundedMap(Codecs.NON_EMPTY_STRING, Codecs.POSITIVE_INT)).get());
        this.dataTracker.set(special_case, NbtUtils.getInt(nbt, "case"));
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
        return dataTracker.get(special_case) != -1 && !Iridescence.isUnderEffect(this);
    }

    public void initFromBlock(BlockState state) {
        if (state.isOf(Blocks.WHITE_WOOL) || state.isOf(Blocks.WHITE_CONCRETE)) {
            chess(true);
        }
        else if (state.isOf(Blocks.BLACK_WOOL) || state.isOf(Blocks.BLACK_CONCRETE)) {
            chess(false);
        }
        else unchess();
    }

    public void chess(boolean white) {
        dataTracker.set(special_case, white ? 1 : 0);
        setAllColors(white ? 0xFFFFFF : 0);
    }
    
    public void unchess() {
        dataTracker.set(special_case, -1);
        setColors(getColorSetup(() -> random.nextInt(16777216)));
    }

    @Override
    @Nullable
    public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason spawnReason, @Nullable EntityData entityData) {
        initFromBlock(world.getBlockState(this.getBlockPos().down()));
        double i = random.nextDouble() * 40;
        Objects.requireNonNull(this.getAttributeInstance(EntityAttributes.MAX_HEALTH)).setBaseValue(i);
        this.setHealth((float)i);
        return super.initialize(world, difficulty, spawnReason, entityData);
    }

    @Override
    protected void dropEquipment(ServerWorld world, DamageSource source, boolean causedByPlayer) {
        super.dropEquipment(world, source, causedByPlayer);
        if (!this.isBlackOrWhite() && RandomProvider.rule("pawnsCanDropIllegalItems")) {
            String s = InfinityMod.provider.randomName(random, ConfigType.ITEMS);
            double i = Objects.requireNonNull(this.getAttributeInstance(EntityAttributes.MAX_HEALTH)).getBaseValue() / 10;
            ItemStack stack = Registries.ITEM.get(Identifier.of(s)).getDefaultStack().copyWithCount((int) (i * i));
            stack.applyComponentsFrom(ComponentMap.builder().add(DataComponentTypes.MAX_STACK_SIZE, 64).build());
            this.dropStack(world, stack);
        }
    }
}
