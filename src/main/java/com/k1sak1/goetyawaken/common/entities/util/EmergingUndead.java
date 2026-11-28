package com.k1sak1.goetyawaken.common.entities.util;

import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class EmergingUndead extends Entity {

    public static final int ANIMATION_DURATION_TICKS = 70;

    private static final EntityDataAccessor<CompoundTag> DATA_STORED_ENTITY = SynchedEntityData
            .defineId(EmergingUndead.class, EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<Integer> DATA_SYNCED_AGE = SynchedEntityData
            .defineId(EmergingUndead.class, EntityDataSerializers.INT);

    private static final int DIGGING_PARTICLES_AMOUNT = 30;
    private static final float DIGGING_PARTICLES_OFFSET = 0.7F;
    private static final int MID_SOUND_TICK = 36;

    private CompoundTag cachedNameSource;
    private Component cachedName;
    private float clientAnimTick;
    private float clientAnimTickO;

    public EmergingUndead(EntityType<? extends EmergingUndead> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static EmergingUndead spawn(Level level, CompoundTag entityData, double x, double y, double z, float yaw) {
        EmergingUndead emerging = new EmergingUndead(ModEntityType.EMERGING_UNDEAD.get(), level);
        emerging.setStoredEntityNbt(entityData);
        emerging.moveTo(x, y, z, yaw, 0.0F);
        level.addFreshEntity(emerging);
        return emerging;
    }

    public static EmergingUndead spawn(Level level, LivingEntity source, double x, double y, double z, float yaw) {
        CompoundTag tag = new CompoundTag();
        source.saveWithoutId(tag);
        tag.putString("id", ForgeRegistries.ENTITY_TYPES.getKey(source.getType()).toString());
        return spawn(level, tag, x, y, z, yaw);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_STORED_ENTITY, new CompoundTag());
        this.entityData.define(DATA_SYNCED_AGE, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.clientAnimTickO = this.clientAnimTick;
            this.clientAnimTick += 1.0F;
            this.spawnDiggingParticles();
        } else {
            this.ensureStoredEntity();
            this.setDeltaMovement(Vec3.ZERO);
            if (this.tickCount == 1) {
                this.playSound(SoundEvents.GRAVEL_BREAK, 1.0F, 0.6F);
            } else if (this.tickCount == MID_SOUND_TICK) {
                this.playSound(SoundEvents.GRAVEL_BREAK, 0.8F, 0.8F);
            }
            this.setSyncedAge(this.tickCount);
            if (this.tickCount > ANIMATION_DURATION_TICKS) {
                this.convertToStoredEntity();
            }
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (DATA_SYNCED_AGE.equals(key) && this.level().isClientSide) {
            int syncedAge = this.getSyncedAge();
            if (Math.abs(this.clientAnimTick - (float) syncedAge) > 1.5F) {
                this.clientAnimTick = syncedAge;
                this.clientAnimTickO = syncedAge;
            }
        }
        super.onSyncedDataUpdated(key);
    }

    public float getRenderAgeTicks(float partialTick) {
        return Mth.lerp(partialTick, this.clientAnimTickO, this.clientAnimTick);
    }

    @Override
    public Component getName() {
        CompoundTag tag = this.getStoredEntityNbt();
        if (this.cachedName != null && this.cachedNameSource == tag) {
            return this.cachedName;
        }
        Component resolved = resolveName(tag);
        this.cachedNameSource = tag;
        this.cachedName = resolved;
        return resolved;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(source);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        tag.put("StoredEntity", this.getStoredEntityNbt().copy());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("StoredEntity", 10)) {
            this.setStoredEntityNbt(tag.getCompound("StoredEntity"));
        }
    }

    public CompoundTag getStoredEntityNbt() {
        return this.entityData.get(DATA_STORED_ENTITY);
    }

    public void setStoredEntityNbt(CompoundTag tag) {
        this.entityData.set(DATA_STORED_ENTITY, tag.copy());
    }

    public int getSyncedAge() {
        return this.entityData.get(DATA_SYNCED_AGE);
    }

    private void setSyncedAge(int age) {
        this.entityData.set(DATA_SYNCED_AGE, age);
    }

    private void ensureStoredEntity() {
        if (this.getStoredEntityNbt().contains("id", 8)) {
            return;
        }
        Zombie zombie = EntityType.ZOMBIE.create(this.level());
        if (zombie == null) {
            return;
        }
        CompoundTag tag = new CompoundTag();
        zombie.saveWithoutId(tag);
        tag.putString("id", ForgeRegistries.ENTITY_TYPES.getKey(EntityType.ZOMBIE).toString());
        this.setStoredEntityNbt(tag);
    }

    private void convertToStoredEntity() {
        CompoundTag tag = this.getStoredEntityNbt().copy();
        if (tag.contains("id", 8) && this.level() instanceof ServerLevel serverLevel) {
            Entity entity = EntityType.loadEntityRecursive(tag, serverLevel, loaded -> {
                loaded.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
                return loaded;
            });
            if (entity != null) {
                serverLevel.addFreshEntity(entity);
            }
        }
        this.discard();
    }

    private void spawnDiggingParticles() {
        if (this.getSyncedAge() > ANIMATION_DURATION_TICKS) {
            return;
        }
        RandomSource random = this.random;
        BlockState state = this.getBlockStateOn();
        if (state.getRenderShape() == RenderShape.INVISIBLE) {
            return;
        }
        for (int i = 0; i < DIGGING_PARTICLES_AMOUNT; ++i) {
            double x = this.getX()
                    + (double) Mth.randomBetween(random, -DIGGING_PARTICLES_OFFSET, DIGGING_PARTICLES_OFFSET);
            double y = this.getY();
            double z = this.getZ()
                    + (double) Mth.randomBetween(random, -DIGGING_PARTICLES_OFFSET, DIGGING_PARTICLES_OFFSET);
            this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, state), x, y, z, 0.0D, 0.0D, 0.0D);
        }
    }

    private static Component resolveName(CompoundTag tag) {
        if (tag.contains("CustomName", 8)) {
            Component custom = Component.Serializer.fromJson(tag.getString("CustomName"));
            if (custom != null) {
                return custom;
            }
        }
        if (tag.contains("id", 8)) {
            EntityType<?> type = ForgeRegistries.ENTITY_TYPES
                    .getValue(new ResourceLocation(tag.getString("id")));
            if (type != null) {
                return type.getDescription();
            }
        }
        return Component.translatable("entity.goetyawaken.emerging_undead");
    }
}
