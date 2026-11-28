package com.k1sak1.goetyawaken.common.entities.util;

import java.util.UUID;

import javax.annotation.Nullable;

import com.Polarice3.Goety.api.entities.ISpellEntity;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ShadowFang extends Entity implements ISpellEntity {

    private static final EntityDataAccessor<Float> DATA_ANIM_PROGRESS = SynchedEntityData.defineId(ShadowFang.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_ALPHA = SynchedEntityData.defineId(ShadowFang.class,
            EntityDataSerializers.FLOAT);

    private static final int PHASE_EMERGE = 0;
    private static final int PHASE_DASH = 1;
    private static final int PHASE_BITE = 2;
    private static final int PHASE_FADE = 3;
    private static final int BITE_TICKS = 4;
    private static final int FADE_TICKS = 8;
    private static final int MAX_DASH_TICKS = 60;
    private static final float RISE_TICKS = 20.0F;
    private static final float RISE_DEPTH = 0.5F;
    private static final float LAUNCH_SPEED = 0.1F;
    private static final float DASH_ACCEL = 0.075F;
    private static final float DASH_INERTIA = 0.95F;
    private static final float MAX_DASH_SPEED = 1.0F;
    private static final float LAUNCH_LIFT = 0.75F;
    private static final float LAUNCH_AIM = 0.45F;
    private static final float BITE_REACH = 0.34F;
    private static final float BITE_RADIUS = 0.5F;

    @Nullable
    private LivingEntity owner;
    private UUID ownerUUID;
    @Nullable
    private LivingEntity target;
    private UUID targetUUID;
    private float damage;
    private int launchTick;
    private int phase;
    private int phaseTick;
    private boolean anchored;
    private double anchorX;
    private double anchorZ;
    private double groundY;
    private float animProgressPrev;
    private float animProgressValue;
    private float alphaPrev = 1.0F;
    private float alphaValue = 1.0F;

    public ShadowFang(EntityType<? extends ShadowFang> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.noCulling = true;
    }

    public ShadowFang(Level level, LivingEntity owner, @Nullable LivingEntity target, float damage, int launchTick) {
        this(ModEntityType.SHADOW_FANG.get(), level);
        this.setOwner(owner);
        this.setTrackedTarget(target);
        this.damage = damage;
        this.launchTick = launchTick;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_ANIM_PROGRESS, 0.0F);
        this.entityData.define(DATA_ALPHA, 1.0F);
    }

    public void setOwner(@Nullable LivingEntity owner) {
        this.owner = owner;
        this.ownerUUID = owner == null ? null : owner.getUUID();
    }

    @Nullable
    public LivingEntity getOwner() {
        if (this.owner == null && this.ownerUUID != null && this.level() instanceof ServerLevel serverLevel
                && serverLevel.getEntity(this.ownerUUID) instanceof LivingEntity living) {
            this.owner = living;
        }
        return this.owner;
    }

    public void setTrackedTarget(@Nullable LivingEntity target) {
        this.target = target;
        this.targetUUID = target == null ? null : target.getUUID();
    }

    @Nullable
    public LivingEntity getTrackedTarget() {
        if (this.target != null && this.target.isRemoved()) {
            this.target = null;
        }
        if (this.target == null && this.targetUUID != null && this.level() instanceof ServerLevel serverLevel
                && serverLevel.getEntity(this.targetUUID) instanceof LivingEntity living) {
            this.target = living;
        }
        return this.target != null && this.target.isAlive() ? this.target : null;
    }

    public void setAnchor(double x, double groundY, double z) {
        this.anchored = true;
        this.anchorX = x;
        this.anchorZ = z;
        this.groundY = groundY;
        this.setPos(x, groundY - RISE_DEPTH, z);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.tickClient();
            return;
        }
        switch (this.phase) {
            case PHASE_DASH -> this.tickDash();
            case PHASE_BITE -> this.tickBite();
            case PHASE_FADE -> this.tickFade();
            default -> this.tickEmerge();
        }
    }

    private void tickClient() {
        this.animProgressPrev = this.animProgressValue;
        this.animProgressValue = this.entityData.get(DATA_ANIM_PROGRESS);
        this.alphaPrev = this.alphaValue;
        this.alphaValue = this.entityData.get(DATA_ALPHA);
        Vec3 velocity = this.getDeltaMovement();
        if (velocity.lengthSqr() > 1.0E-7D) {
            this.setPos(this.position().add(velocity));
        }
    }

    private void tickEmerge() {
        if (!this.anchored) {
            this.anchored = true;
            this.anchorX = this.getX();
            this.anchorZ = this.getZ();
            this.groundY = this.getY();
        }
        this.setPos(this.anchorX, this.groundY - RISE_DEPTH * (1.0F - this.rise()), this.anchorZ);
        LivingEntity aim = this.getTrackedTarget();
        if (aim != null) {
            double dx = aim.getX() - this.getX();
            double dz = aim.getZ() - this.getZ();
            if (dx * dx + dz * dz > 1.0E-4D) {
                this.setYRot((float) Math.toDegrees(Mth.atan2(dx, dz)));
            }
            this.setXRot(90.0F);
        }
        if (this.tickCount >= this.launchTick) {
            this.launch(aim);
        }
    }

    private float rise() {
        return Math.min(1.0F, this.tickCount / RISE_TICKS);
    }

    private void launch(@Nullable LivingEntity aim) {
        Vec3 toTarget = Vec3.ZERO;
        if (aim != null) {
            Vec3 offset = aim.getBoundingBox().getCenter().subtract(this.position());
            if (offset.lengthSqr() > 1.0E-4D) {
                toTarget = offset.normalize();
            }
        }
        Vec3 direction = new Vec3(0.0D, LAUNCH_LIFT, 0.0D).add(toTarget.scale(LAUNCH_AIM));
        if (direction.lengthSqr() < 1.0E-4D) {
            direction = new Vec3(0.0D, 1.0D, 0.0D);
        }
        this.setDeltaMovement(direction.normalize().scale(LAUNCH_SPEED));
        this.applyRotation();
        this.phase = PHASE_DASH;
        this.phaseTick = 0;
    }

    private void tickDash() {
        if (++this.phaseTick > MAX_DASH_TICKS) {
            this.startFade();
            return;
        }
        Vec3 velocity = this.getDeltaMovement();
        Vec3 direction = velocity.lengthSqr() > 1.0E-6D ? velocity.normalize() : new Vec3(0.0D, 1.0D, 0.0D);
        LivingEntity aim = this.getTrackedTarget();
        if (aim != null) {
            Vec3 toTarget = aim.getBoundingBox().getCenter().subtract(this.position());
            if (velocity.dot(toTarget) < 0.0D) {
                aim = null;
            } else if (toTarget.lengthSqr() > 1.0E-4D) {
                direction = this.steerDirection(direction, toTarget);
            }
        }
        Vec3 next = velocity.add(direction.scale(DASH_ACCEL)).scale(DASH_INERTIA);
        if (next.length() > MAX_DASH_SPEED) {
            next = next.normalize().scale(MAX_DASH_SPEED);
        }
        this.setDeltaMovement(next);
        this.setPos(this.position().add(next));
        this.applyRotation();
        this.spawnTrail(2);
        if (this.hasBiteContact()) {
            this.startBite();
        }
    }

    private Vec3 steerDirection(Vec3 direction, Vec3 toTarget) {
        double distance = toTarget.length();
        float strength = Mth.clamp((float) ((distance - 1.0D) / 10.0D), 0.1F, 1.0F);
        Vec3 blended = direction.scale(1.0F - strength).add(toTarget.normalize().scale(strength));
        return blended.lengthSqr() > 1.0E-4D ? blended.normalize() : direction;
    }

    private void applyRotation() {
        Vec3 velocity = this.getDeltaMovement();
        double horizontal = velocity.horizontalDistance();
        if (horizontal > 1.0E-4D) {
            this.setYRot((float) Math.toDegrees(Mth.atan2(velocity.x, velocity.z)));
        }
        this.setXRot((float) Math.toDegrees(Mth.atan2(velocity.y, horizontal)));
    }

    private void tickBite() {
        ++this.phaseTick;
        if (this.phaseTick == 1) {
            this.applyBiteDamage();
            this.level().playSound(null, this.blockPosition(), ModSounds.MASTER_FANG_SNAP.get(),
                    SoundSource.HOSTILE, 1.0F, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.15F);
        }
        this.setAnimProgress(Math.min(1.0F, (this.phaseTick - 1) / (BITE_TICKS - 1.0F)));
        if (this.phaseTick >= BITE_TICKS) {
            this.startFade();
        }
    }

    private void tickFade() {
        ++this.phaseTick;
        this.setAlpha(Math.max(0.0F, 1.0F - this.phaseTick / (float) FADE_TICKS));
        if (this.phaseTick >= FADE_TICKS) {
            this.discard();
            return;
        }
        this.setPos(this.position().add(this.getDeltaMovement()));
        this.spawnTrail(6);
    }

    private void startBite() {
        this.setDeltaMovement(Vec3.ZERO);
        this.phase = PHASE_BITE;
        this.phaseTick = 0;
        this.setAnimProgress(0.0F);
    }

    private void startFade() {
        this.phase = PHASE_FADE;
        this.phaseTick = 0;
        this.setAlpha(1.0F);
    }

    private void spawnTrail(int count) {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY(), this.getZ(), count,
                    0.15D, 0.15D, 0.15D, 0.0D);
        }
    }

    private Vec3 biteCenter() {
        return this.position().add(this.noseDirection().scale(BITE_REACH));
    }

    private Vec3 noseDirection() {
        float yaw = this.getYRot() * Mth.DEG_TO_RAD;
        float pitch = this.getXRot() * Mth.DEG_TO_RAD;
        float horizontal = Mth.cos(pitch);
        return new Vec3(Mth.sin(yaw) * horizontal, Mth.sin(pitch), Mth.cos(yaw) * horizontal);
    }

    private AABB biteBall() {
        Vec3 center = this.biteCenter();
        return new AABB(center, center).inflate(BITE_RADIUS);
    }

    private boolean hasBiteContact() {
        Vec3 center = this.biteCenter();
        for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class, this.biteBall(),
                this::isVictim)) {
            if (living.getBoundingBox().distanceToSqr(center) <= BITE_RADIUS * BITE_RADIUS) {
                return true;
            }
        }
        return false;
    }

    private void applyBiteDamage() {
        Vec3 center = this.biteCenter();
        double radiusSqr = BITE_RADIUS * BITE_RADIUS;
        for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class, this.biteBall(),
                this::isVictim)) {
            if (living.getBoundingBox().distanceToSqr(center) <= radiusSqr) {
                living.hurt(this.biteDamageSource(), this.damage);
            }
        }
    }

    private boolean isVictim(LivingEntity candidate) {
        LivingEntity owner = this.getOwner();
        if (candidate == owner || !candidate.isAlive() || candidate.isSpectator()) {
            return false;
        }
        return (owner == null || !MobUtil.areAllies(owner, candidate))
                && !candidate.isInvulnerableTo(this.biteDamageSource());
    }

    private DamageSource biteDamageSource() {
        return this.damageSources().indirectMagic(this, this.getOwner());
    }

    public void setAnimProgress(float progress) {
        this.entityData.set(DATA_ANIM_PROGRESS, Mth.clamp(progress, 0.0F, 1.0F));
    }

    public float getAnimProgress(float partialTicks) {
        return Mth.lerp(partialTicks, this.animProgressPrev, this.animProgressValue);
    }

    public void setAlpha(float alpha) {
        this.entityData.set(DATA_ALPHA, Mth.clamp(alpha, 0.0F, 1.0F));
    }

    public float getAlpha(float partialTicks) {
        return Mth.lerp(partialTicks, this.alphaPrev, this.alphaValue);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        if (compound.hasUUID("Owner")) {
            this.ownerUUID = compound.getUUID("Owner");
        }
        if (compound.hasUUID("Target")) {
            this.targetUUID = compound.getUUID("Target");
        }
        if (compound.contains("Damage")) {
            this.damage = compound.getFloat("Damage");
        }
        if (compound.contains("LaunchTick")) {
            this.launchTick = compound.getInt("LaunchTick");
        }
        if (compound.contains("Phase")) {
            this.phase = Mth.clamp(compound.getInt("Phase"), PHASE_EMERGE, PHASE_FADE);
        }
        if (compound.contains("PhaseTick")) {
            this.phaseTick = Math.max(0, compound.getInt("PhaseTick"));
        }
        if (compound.contains("AnchorX")) {
            this.anchored = true;
            this.anchorX = compound.getDouble("AnchorX");
            this.anchorZ = compound.getDouble("AnchorZ");
            this.groundY = compound.getDouble("GroundY");
        }
        if (compound.contains("Alpha")) {
            this.setAlpha(compound.getFloat("Alpha"));
        }
        if (compound.contains("AnimProgress")) {
            this.setAnimProgress(compound.getFloat("AnimProgress"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        if (this.ownerUUID != null) {
            compound.putUUID("Owner", this.ownerUUID);
        }
        if (this.targetUUID != null) {
            compound.putUUID("Target", this.targetUUID);
        }
        compound.putFloat("Damage", this.damage);
        compound.putInt("LaunchTick", this.launchTick);
        compound.putInt("Phase", this.phase);
        compound.putInt("PhaseTick", this.phaseTick);
        if (this.anchored) {
            compound.putDouble("AnchorX", this.anchorX);
            compound.putDouble("AnchorZ", this.anchorZ);
            compound.putDouble("GroundY", this.groundY);
        }
        compound.putFloat("Alpha", this.entityData.get(DATA_ALPHA));
        compound.putFloat("AnimProgress", this.entityData.get(DATA_ANIM_PROGRESS));
    }
}
