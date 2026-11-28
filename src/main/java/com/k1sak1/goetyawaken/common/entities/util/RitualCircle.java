package com.k1sak1.goetyawaken.common.entities.util;

import java.util.UUID;

import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class RitualCircle extends Entity {

    public static final int STYLE_DEFAULT = 0;
    public static final int STYLE_PROPHET = 1;

    private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(RitualCircle.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_STYLE = SynchedEntityData.defineId(RitualCircle.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_ALPHA = SynchedEntityData.defineId(RitualCircle.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_SCALE = SynchedEntityData.defineId(RitualCircle.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_EXPAND = SynchedEntityData.defineId(RitualCircle.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FOLLOW = SynchedEntityData.defineId(RitualCircle.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_SPIN = SynchedEntityData.defineId(RitualCircle.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_OWNER_ID = SynchedEntityData.defineId(RitualCircle.class,
            EntityDataSerializers.INT);

    public final AnimationState spinState = new AnimationState();

    private LivingEntity owner;
    private UUID ownerUUID;
    private float baseAlpha = 0.5F;
    private int lifespan = 200;
    private int age;
    private int fadeTicks = -1;
    private boolean clientStarted;

    public RitualCircle(EntityType<? extends RitualCircle> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.noCulling = true;
    }

    public RitualCircle(Level level) {
        this(com.k1sak1.goetyawaken.common.entities.ModEntityType.RITUAL_CIRCLE.get(), level);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_COLOR, 0xFFFFFF);
        this.entityData.define(DATA_STYLE, STYLE_DEFAULT);
        this.entityData.define(DATA_ALPHA, 0.5F);
        this.entityData.define(DATA_SCALE, 1.0F);
        this.entityData.define(DATA_EXPAND, 20);
        this.entityData.define(DATA_FOLLOW, false);
        this.entityData.define(DATA_SPIN, 1.0F);
        this.entityData.define(DATA_OWNER_ID, -1);
    }

    public void setOwner(@Nullable LivingEntity owner) {
        this.owner = owner;
        this.ownerUUID = owner == null ? null : owner.getUUID();
        this.entityData.set(DATA_OWNER_ID, owner == null ? -1 : owner.getId());
    }

    @Nullable
    public LivingEntity getOwner() {
        if (this.owner != null) {
            return this.owner;
        }
        if (this.level() instanceof ServerLevel serverLevel) {
            Entity entity = this.ownerUUID == null ? null : serverLevel.getEntity(this.ownerUUID);
            if (entity instanceof LivingEntity living) {
                this.owner = living;
                this.entityData.set(DATA_OWNER_ID, living.getId());
            }
        } else {
            int ownerId = this.entityData.get(DATA_OWNER_ID);
            if (ownerId >= 0 && this.level().getEntity(ownerId) instanceof LivingEntity living) {
                this.owner = living;
            }
        }
        return this.owner;
    }

    public void setColor(int color) {
        this.entityData.set(DATA_COLOR, color);
    }

    public int getColor() {
        return this.entityData.get(DATA_COLOR);
    }

    public void setStyle(int style) {
        this.entityData.set(DATA_STYLE, style);
    }

    public int getStyle() {
        return this.entityData.get(DATA_STYLE);
    }

    public void setAlpha(float alpha) {
        this.baseAlpha = alpha;
        this.entityData.set(DATA_ALPHA, alpha);
    }

    public float getAlpha() {
        return this.entityData.get(DATA_ALPHA);
    }

    public void setScale(float scale) {
        this.entityData.set(DATA_SCALE, scale);
    }

    public float getScale() {
        return this.entityData.get(DATA_SCALE);
    }

    public void setExpandTicks(int expandTicks) {
        this.entityData.set(DATA_EXPAND, expandTicks);
    }

    public int getExpandTicks() {
        return this.entityData.get(DATA_EXPAND);
    }

    public void setFollowOwner(boolean followOwner) {
        this.entityData.set(DATA_FOLLOW, followOwner);
    }

    public boolean isFollowOwner() {
        return this.entityData.get(DATA_FOLLOW);
    }

    public void setSpinSpeed(float spinSpeed) {
        this.entityData.set(DATA_SPIN, spinSpeed);
    }

    public float getSpinSpeed() {
        return this.entityData.get(DATA_SPIN);
    }

    public void setLifespan(int lifespan) {
        this.lifespan = lifespan;
    }

    public int getLifespan() {
        return this.lifespan;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            if (!this.clientStarted) {
                this.spinState.start(this.tickCount);
                this.clientStarted = true;
            }
            return;
        }
        ++this.age;
        if (this.isFollowOwner()) {
            LivingEntity owner = this.getOwner();
            if (owner != null) {
                this.setPos(owner.getX(), owner.getY(), owner.getZ());
            }
        }
        LivingEntity owner = this.getOwner();
        boolean ownerLost = this.ownerUUID != null && (owner == null || !owner.isAlive());
        if (this.fadeTicks < 0 && (ownerLost
                || (this.lifespan > 0 && this.age >= this.lifespan - 20))) {
            this.fadeTicks = 0;
        }
        if (this.fadeTicks >= 0) {
            ++this.fadeTicks;
            float factor = 1.0F - this.fadeTicks / 20.0F;
            this.entityData.set(DATA_ALPHA, Math.max(0.0F, this.baseAlpha * factor));
            if (this.fadeTicks >= 20) {
                this.discard();
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        if (compound.hasUUID("Owner")) {
            this.ownerUUID = compound.getUUID("Owner");
        }
        if (compound.contains("Lifespan")) {
            this.lifespan = compound.getInt("Lifespan");
        }
        this.age = compound.getInt("Age");
        if (compound.contains("BaseAlpha")) {
            this.baseAlpha = Mth.clamp(compound.getFloat("BaseAlpha"), 0.0F, 1.0F);
        }
        if (compound.contains("Color")) {
            this.setColor(compound.getInt("Color"));
        }
        if (compound.contains("Style")) {
            this.setStyle(compound.getInt("Style"));
        }
        if (compound.contains("Scale")) {
            this.setScale(Math.max(0.01F, compound.getFloat("Scale")));
        }
        if (compound.contains("ExpandTicks")) {
            this.setExpandTicks(Math.max(1, compound.getInt("ExpandTicks")));
        }
        if (compound.contains("FollowOwner")) {
            this.setFollowOwner(compound.getBoolean("FollowOwner"));
        }
        if (compound.contains("SpinSpeed")) {
            this.setSpinSpeed(compound.getFloat("SpinSpeed"));
        }
        if (compound.contains("Alpha")) {
            this.entityData.set(DATA_ALPHA, Mth.clamp(compound.getFloat("Alpha"), 0.0F, 1.0F));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        if (this.ownerUUID != null) {
            compound.putUUID("Owner", this.ownerUUID);
        }
        compound.putInt("Lifespan", this.lifespan);
        compound.putInt("Age", this.age);
        compound.putFloat("BaseAlpha", this.baseAlpha);
        compound.putInt("Color", this.getColor());
        compound.putInt("Style", this.getStyle());
        compound.putFloat("Scale", this.getScale());
        compound.putInt("ExpandTicks", this.getExpandTicks());
        compound.putBoolean("FollowOwner", this.isFollowOwner());
        compound.putFloat("SpinSpeed", this.getSpinSpeed());
        compound.putFloat("Alpha", this.getAlpha());
    }

    @Override
    public boolean shouldBeSaved() {
        return true;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distanceSqr) {
        double range = 64.0D + 8.0D * Math.max(0.01F, this.getScale());
        return distanceSqr < range * range;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        double radius = 8.0D * Math.max(0.01F, this.getScale());
        return new AABB(this.getX() - radius, this.getY() - 1.0D, this.getZ() - radius,
                this.getX() + radius, this.getY() + 1.0D, this.getZ() + radius);
    }
}
