package net.lerariemann.infinity.entity.custom;

import net.lerariemann.infinity.InfinityMod;
import net.lerariemann.infinity.block.custom.BiomeBottleBlock;
import net.lerariemann.infinity.registry.core.ModComponentTypes;
import net.lerariemann.infinity.registry.core.ModEntities;
import net.lerariemann.infinity.registry.core.ModItems;
import net.lerariemann.infinity.util.InfinityMethods;
import net.lerariemann.infinity.util.core.ConfigType;
import net.lerariemann.infinity.util.core.NbtUtils;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.JukeboxPlayable;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import java.awt.*;
import java.util.List;

public class ChaosCreeper extends Creeper implements TintableEntity {
    public static EntityDataAccessor<Integer> color = SynchedEntityData.defineId(ChaosCreeper.class, EntityDataSerializers.INT);
    public static EntityDataAccessor<Float> range = SynchedEntityData.defineId(ChaosCreeper.class, EntityDataSerializers.FLOAT);
    public static EntityDataAccessor<String> biome = SynchedEntityData.defineId(ChaosCreeper.class, EntityDataSerializers.STRING);

    public ChaosCreeper(EntityType<? extends Creeper> entityType, Level world) {
        super(entityType, world);
    }

    public void setRandomCharge() {
        setRange((float)(10*(1 + random.nextFloat()*(Math.sqrt(10) - 1))));
    }

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, EntitySpawnReason spawnReason, @Nullable SpawnGroupData entityData) {
        CompoundTag biome = InfinityMod.provider.randomElement(world.getRandom(), ConfigType.BIOMES);
        this.setColor(NbtUtils.getInt(biome, "Color", 7842607));
        this.setRandomCharge();
        this.setBiome(NbtUtils.getString(biome, "Name"));
        return super.finalizeSpawn(world, difficulty, spawnReason, entityData);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(color, 7842607);
        builder.define(range, 16.0f);
        builder.define(biome, "minecraft:plains");
    }

    public void setBiome(String s) {
        this.entityData.set(biome, s);
    }
    public String getBiome() {
        return this.entityData.get(biome);
    }

    public void setColor(int c) {
        this.entityData.set(color, c);
    }

    @Override
    public int getColorNamed() {
        return hasCustomName() ? TintableEntity.getColorNamed(getName().getString(), tickCount, getId()) : -1;
    }

    @Override
    public int getColor() {
        return this.entityData.get(color);
    }

    public void setRange(float s) {
        this.entityData.set(range, s);
    }

    public float getRange() {
        return this.entityData.get(range);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putFloat("range", this.getRange());
        nbt.putInt("color", this.getColor());
        nbt.putString("biome", this.getBiome());
    }

    @Override
    public void readAdditionalSaveData(ValueInput nbt) {
        super.readAdditionalSaveData(nbt);
        this.setRange(NbtUtils.getFloat(nbt, "range"));
        this.setColor(NbtUtils.getInt(nbt, "color"));
        this.setBiome(NbtUtils.getString(nbt, "biome"));
    }

    public void blow_up() {
        float f = 3 * this.getRange() / 16;
        this.dead = true;
        MinecraftServer s = this.level() instanceof ServerLevel serverLevel ? serverLevel.getServer() : null;
        if (s != null) {
            ServerLevel serverWorld = s.getLevel(this.level().dimension());
            if (serverWorld != null) {
                BiomeBottleBlock.spreadCircle(serverWorld, blockPosition(), ResourceLocation.parse(getBiome()), getCharge());
            }
        }
        this.level().explode(this, this.getX(), this.getY(), this.getZ(), f, Level.ExplosionInteraction.NONE);
        this.discard();
    }

    public int getCharge() {
        return (int)(this.getRange()*this.getRange());
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (itemStack.is(ModItems.BIOME_BOTTLE_ITEM.get()) && BiomeBottleBlock.isEmpty(itemStack)) {
            ItemStack itemStack2 = new ItemStack(itemStack.getItem());
            this.playSound(SoundEvents.BOTTLE_FILL, 1.0f, 1.0f);
            Creeper newCreeper;
            if (!this.level().isClientSide() && (newCreeper = EntityTypes.CREEPER.create(this.level(), EntitySpawnReason.CONVERSION)) != null) {
                itemStack2.applyComponents(BiomeBottleBlock.addComponents(DataComponentMap.builder(),
                                ResourceLocation.parse(getBiome()), getColor(), getCharge()).build());
                ItemStack itemStack3 = ItemUtils.createFilledResult(itemStack, player, itemStack2, false);
                player.setItemInHand(hand, itemStack3);
                this.discard();
                ModEntities.copy(this, newCreeper);
                this.level().addFreshEntity(newCreeper);
                return InteractionResult.SUCCESS;
            }
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel world, DamageSource source, boolean causedByPlayer) {
        if (source.getEntity() instanceof net.minecraft.world.entity.monster.skeleton.AbstractSkeleton) {
            ItemStack stack = ModItems.DISC.get().getDefaultInstance();
            ResourceLocation song = ResourceLocation.parse(InfinityMod.provider.randomName(world.getRandom(), ConfigType.JUKEBOXES));
            var songHolder = world.registryAccess().lookupOrThrow(Registries.JUKEBOX_SONG)
                    .get(ResourceKey.create(Registries.JUKEBOX_SONG, song));
            if (songHolder.isEmpty()) return;
            var color = (int)InfinityMethods.getNumericFromId(song);
            stack.applyComponents(DataComponentMap.builder()
                    .set(DataComponents.JUKEBOX_PLAYABLE, new JukeboxPlayable(songHolder.get()))
                    .set(ModComponentTypes.COLOR.get(), color).set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(), List.of(color, InfinityMethods.invertColor(color)))).build());
            this.spawnAtLocation(world, stack);
        }
    }
}
