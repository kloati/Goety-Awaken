package com.k1sak1.goetyawaken.common.entities.neutral;

import com.Polarice3.Goety.api.entities.ICharger;
import com.Polarice3.Goety.client.particles.GroundAuraParticleOption;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.client.particles.ReverseShockwaveParticleOption;
import com.Polarice3.Goety.client.particles.RisingCircleParticleOption;
import com.Polarice3.Goety.client.particles.ShockwaveParticleOption;
import com.Polarice3.Goety.client.particles.SphereExplodeParticleOption;
import com.Polarice3.Goety.client.particles.SpirallingParticleOption;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.Polarice3.Goety.common.entities.projectiles.AcidPool;
import com.Polarice3.Goety.common.entities.projectiles.Hellfire;
import com.Polarice3.Goety.common.entities.projectiles.MagicFire;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.SEHelper;
import com.Polarice3.Goety.utils.SoundUtil;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.common.particle.RingParticle;
import com.k1sak1.goetyawaken.common.entities.projectiles.DeathFire;
import com.k1sak1.goetyawaken.config.AttributesConfig;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Predicate;
import com.k1sak1.goetyawaken.common.particle.RingParticleData;
import com.k1sak1.goetyawaken.common.particle.RingBehavior;

public class BlastingWraith extends Summoned implements ICharger {
    private static final EntityDataAccessor<Boolean> DATA_CHARGING = SynchedEntityData.defineId(BlastingWraith.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(BlastingWraith.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_EXPLOSION_POWER = SynchedEntityData
            .defineId(BlastingWraith.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(BlastingWraith.class,
            EntityDataSerializers.INT);
    public static final int SPAWN_TICKS = 32;
    public static final int WINDUP_TICKS = 20;
    public static final int CHARGE_TICKS = 200;
    private static final int CHARGE_RAMP_TICKS = 3;
    private static final float CHARGE_SPEED = 0.75F;
    private static final int SOUL_HUNGER_DURATION = 200;
    public final AnimationState spawnAnimationState = new AnimationState();
    public final AnimationState windupAnimationState = new AnimationState();
    public final AnimationState chargeAnimationState = new AnimationState();
    private Vec3 chargeDirection = Vec3.ZERO;
    private boolean directionSet;
    private boolean tracking;
    private Entity trackingTarget;
    private boolean initialYawSaved;
    private float initialYaw;
    private int phaseTick;
    private Phase lastSyncedPhase;
    private boolean hasPlayedAttackSound;

    public enum Phase {
        SPAWN,
        WINDUP,
        CHARGE;

        public static Phase fromId(int id) {
            Phase[] phases = values();
            if (id < 0 || id >= phases.length) {
                return SPAWN;
            }
            return phases[id];
        }
    }

    public enum Variant {
        NECROMANCER,
        VOID,
        WILD,
        NETHER,
        NAMELESS;

        public static Variant fromId(int id) {
            Variant[] variants = values();
            if (id < 0 || id >= variants.length) {
                return NECROMANCER;
            }
            return variants[id];
        }
    }

    public BlastingWraith(EntityType<? extends Owned> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noPhysics = true;
    }

    public BlastingWraith(EntityType<? extends Owned> type, Level level, Vec3 direction) {
        this(type, level);
        this.chargeDirection = direction;
        this.directionSet = true;
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, AttributesConfig.BlastingWraithDamage.get())
                .add(Attributes.FOLLOW_RANGE, 16.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_CHARGING, false);
        this.entityData.define(DATA_PHASE, Phase.SPAWN.ordinal());
        this.entityData.define(DATA_EXPLOSION_POWER, 2.0F);
        this.entityData.define(DATA_VARIANT, Variant.NECROMANCER.ordinal());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putFloat("ExplosionPower", this.getExplosionPower());
        compound.putDouble("ChargeX", this.chargeDirection.x);
        compound.putDouble("ChargeY", this.chargeDirection.y);
        compound.putDouble("ChargeZ", this.chargeDirection.z);
        compound.putBoolean("DirectionSet", this.directionSet);
        compound.putBoolean("Tracking", this.tracking);
        compound.putInt("Phase", this.getPhase().ordinal());
        compound.putInt("Variant", this.getVariant().ordinal());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("ExplosionPower")) {
            this.setExplosionPower(compound.getFloat("ExplosionPower"));
        }
        if (compound.contains("ChargeX") && compound.contains("ChargeY") && compound.contains("ChargeZ")) {
            this.chargeDirection = new Vec3(compound.getDouble("ChargeX"), compound.getDouble("ChargeY"),
                    compound.getDouble("ChargeZ"));
        }
        this.directionSet = compound.getBoolean("DirectionSet");
        this.tracking = compound.getBoolean("Tracking");
        if (compound.contains("Phase")) {
            this.setPhase(Phase.fromId(compound.getInt("Phase")));
        }
        if (compound.contains("Variant")) {
            this.setVariant(Variant.fromId(compound.getInt("Variant")));
        }
    }

    @Override
    protected void registerGoals() {
    }

    @Override
    public Predicate<Entity> summonPredicate() {
        return entity -> entity instanceof BlastingWraith;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean isInWall() {
        return false;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);
    }

    @Override
    public int xpReward() {
        return 0;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.WRAITH_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.WRAITH_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.WRAITH_DEATH.get();
    }

    @Override
    public boolean isCharging() {
        return this.entityData.get(DATA_CHARGING);
    }

    @Override
    public void setCharging(boolean flag) {
        this.entityData.set(DATA_CHARGING, flag);
    }

    public float getExplosionPower() {
        return this.entityData.get(DATA_EXPLOSION_POWER);
    }

    public void setExplosionPower(float explosionPower) {
        this.entityData.set(DATA_EXPLOSION_POWER, explosionPower);
    }

    public Phase getPhase() {
        return Phase.fromId(this.entityData.get(DATA_PHASE));
    }

    public int getPhaseTick() {
        return this.phaseTick;
    }

    public void setPhase(Phase phase) {
        if (this.getPhase() != phase) {
            this.entityData.set(DATA_PHASE, phase.ordinal());
            this.phaseTick = 0;
            this.hasPlayedAttackSound = false;
        }
    }

    public Variant getVariant() {
        return Variant.fromId(this.entityData.get(DATA_VARIANT));
    }

    public void setVariant(Variant variant) {
        this.entityData.set(DATA_VARIANT, variant.ordinal());
    }

    public void setChargeDirection(Vec3 direction) {
        this.chargeDirection = direction;
        this.directionSet = true;
    }

    public void setTracking(boolean tracking) {
        this.tracking = tracking;
    }

    public void setTrackingTarget(Entity target) {
        this.trackingTarget = target;
    }

    private Entity getTrackingTarget() {
        if (this.trackingTarget != null && this.trackingTarget.isAlive()) {
            return this.trackingTarget;
        }
        LivingEntity owner = this.getTrueOwner();
        if (owner instanceof Mob mob && mob.getTarget() != null && mob.getTarget().isAlive()) {
            return mob.getTarget();
        }
        return null;
    }

    public ColorUtil getVariantColor() {
        return switch (this.getVariant()) {
            case VOID -> new ColorUtil(0x9B59FF);
            case NETHER -> new ColorUtil(0xFF6A3D);
            case NAMELESS -> new ColorUtil(0x3DFF6A);
            case WILD -> new ColorUtil(0xC9B86B);
            default -> new ColorUtil(0x2AC9CF);
        };
    }

    public float getRenderAlpha() {
        if (this.getPhase() == Phase.SPAWN) {
            return 0.5F * Mth.clamp(this.phaseTick / (float) SPAWN_TICKS, 0.0F, 1.0F);
        }
        return 0.5F;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.initialYawSaved) {
            this.initialYaw = this.getYRot();
            this.initialYawSaved = true;
            if (this.directionSet && this.chargeDirection.lengthSqr() > 0.001D) {
                MobUtil.instaLook(this, this.position().add(this.chargeDirection));
            }
        }
        if (this.isAlive()) {
            this.phaseTick++;
            if (this.level().isClientSide) {
                this.clientPhaseTick();
            } else {
                this.serverPhaseTick();
            }
        }
    }

    private void clientPhaseTick() {
        Phase phase = this.getPhase();
        if (phase != this.lastSyncedPhase) {
            this.lastSyncedPhase = phase;
            this.phaseTick = 0;
        }
        switch (phase) {
            case SPAWN -> {
                this.spawnAnimationState.startIfStopped(this.tickCount);
                this.windupAnimationState.stop();
                this.chargeAnimationState.stop();
            }
            case WINDUP -> {
                this.spawnAnimationState.stop();
                this.windupAnimationState.startIfStopped(this.tickCount);
                this.chargeAnimationState.stop();
            }
            case CHARGE -> {
                this.spawnAnimationState.stop();
                this.windupAnimationState.stop();
                this.chargeAnimationState.startIfStopped(this.tickCount);
            }
        }
    }

    private void serverPhaseTick() {
        switch (this.getPhase()) {
            case SPAWN -> {
                this.spawnPhaseParticles();
                if (this.phaseTick >= SPAWN_TICKS) {
                    this.enterWindupPhase();
                }
            }
            case WINDUP -> {
                this.windupPhaseParticles();
                int rampStart = WINDUP_TICKS - CHARGE_RAMP_TICKS;
                if (this.phaseTick >= rampStart) {
                    float ramp = (this.phaseTick - rampStart + 1) / (float) CHARGE_RAMP_TICKS;
                    this.setDeltaMovement(this.chargeDirection.scale(CHARGE_SPEED * ramp));
                }
                if (this.phaseTick >= WINDUP_TICKS) {
                    this.enterChargePhase();
                }
            }
            case CHARGE -> {
                if (!this.hasPlayedAttackSound) {
                    this.hasPlayedAttackSound = true;
                    this.setCharging(true);
                    // SoundUtil.playWraithAttack(this);
                    this.playSound(ModSounds.WRAITH_PUKE.get(), 1.0F, 1.0F);
                }
                this.setDeltaMovement(this.chargeDirection.scale(CHARGE_SPEED));
                this.chargePhaseParticles();
                if (this.phaseTick >= CHARGE_TICKS) {
                    this.explode(this.getExplosionPower());
                } else if (this.checkEnemyContact()) {
                    this.explode(this.getExplosionPower());
                }
            }
        }
    }

    private void enterWindupPhase() {
        if (!this.directionSet) {
            LivingEntity owner = this.getTrueOwner();
            if (owner instanceof Mob mob && mob.getTarget() != null && mob.getTarget().isAlive()) {
                Vec3 dir = mob.getTarget().getEyePosition().subtract(owner.getEyePosition());
                if (dir.lengthSqr() > 0.001D) {
                    this.chargeDirection = dir.normalize();
                    this.directionSet = true;
                }
            }
            if (!this.directionSet && owner != null) {
                Vec3 look = owner.getLookAngle();
                if (look.lengthSqr() > 0.001D) {
                    this.chargeDirection = look.normalize();
                    this.directionSet = true;
                }
            }
        }
        if (!this.directionSet) {
            this.chargeDirection = this.directionFromYawPitch(this.initialYaw, this.getXRot());
            this.directionSet = true;
        }
        if (this.tracking) {
            Entity target = this.getTrackingTarget();
            if (target != null) {
                Vec3 dir = this.trackingTargetPosition(target).subtract(this.position());
                if (dir.lengthSqr() > 0.001D) {
                    this.chargeDirection = dir.normalize();
                }
            }
        }
        this.setPhase(Phase.WINDUP);
        MobUtil.instaLook(this, this.position().add(this.chargeDirection));
    }

    private Vec3 trackingTargetPosition(Entity target) {
        if (target instanceof LivingEntity living) {
            return new Vec3(living.getX(), living.getY() + living.getBbHeight() * 0.5D, living.getZ());
        }
        return target.position();
    }

    private Vec3 directionFromYawPitch(float yaw, float pitch) {
        float f = pitch * Mth.DEG_TO_RAD;
        float f1 = -yaw * Mth.DEG_TO_RAD;
        float f2 = Mth.cos(f);
        return new Vec3(Mth.sin(f1) * f2, -Mth.sin(f), Mth.cos(f1) * f2).normalize();
    }

    private void enterChargePhase() {
        if (this.tracking) {
            Entity target = this.getTrackingTarget();
            if (target != null) {
                Vec3 dir = this.trackingTargetPosition(target).subtract(this.position());
                if (dir.lengthSqr() > 0.001D) {
                    this.chargeDirection = dir.normalize();
                    MobUtil.instaLook(this, this.position().add(this.chargeDirection));
                }
            }
        }
        this.setPhase(Phase.CHARGE);
        this.setDeltaMovement(this.chargeDirection.scale(CHARGE_SPEED));
    }

    private boolean checkEnemyContact() {
        AABB box = this.getBoundingBox().inflate(0.5D);
        List<LivingEntity> entities = this.level().getEntitiesOfClass(LivingEntity.class, box);
        for (LivingEntity entity : entities) {
            if (entity != this && entity.isAlive() && !MobUtil.areAllies(this, entity)) {
                return true;
            }
        }
        return false;
    }

    private ParticleOptions driftParticle() {
        return this.getVariant() == Variant.WILD ? ParticleTypes.SOUL : ParticleTypes.SCULK_SOUL;
    }

    private void spawnPhaseParticles() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        ColorUtil color = this.getVariantColor();
        if (this.phaseTick % 2 == 0) {
            float rot = this.phaseTick * 22.5F;
            float height = this.phaseTick / (float) SPAWN_TICKS * 1.6F;
            float dist = 0.5F + this.phaseTick / (float) SPAWN_TICKS * 0.9F;
            Vec3 spiral = new Vec3(0.0D, 0.0D, dist).yRot(rot * Mth.DEG_TO_RAD).add(0.0D, height, 0.0D)
                    .add(this.position());
            serverLevel.sendParticles(this.driftParticle(), spiral.x, spiral.y, spiral.z, 0, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (this.phaseTick % 4 == 0) {
            serverLevel.sendParticles(new SpirallingParticleOption(0.2F, color.red, color.green, color.blue, 30),
                    this.getRandomX(0.8D), this.getRandomY(), this.getRandomZ(0.8D), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (this.phaseTick % 6 == 0) {
            serverLevel.sendParticles(ParticleTypes.SCULK_CHARGE_POP, this.getRandomX(0.6D), this.getY(),
                    this.getRandomZ(0.6D), 1, 0.0D, 0.05D, 0.0D, 0.0D);
        }
        if (this.phaseTick == 8 || this.phaseTick == 24) {
            serverLevel.sendParticles(
                    new RingParticleData(0.0F, (float) Math.PI / 2.0F, 30, color.red, color.green, color.blue,
                            0.6F, 8.0F, false, RingBehavior.GROW),
                    this.getX(), this.getY() + 0.05D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private void windupPhaseParticles() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        ColorUtil color = this.getVariantColor();
        int flameInterval = this.getVariant() == Variant.NETHER ? 3 : 4;
        if (this.phaseTick % flameInterval == 0) {
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getRandomX(0.9D),
                    this.getY() + this.random.nextDouble() * 1.6D, this.getRandomZ(0.9D), 1,
                    (this.random.nextDouble() - 0.5D) * 0.02D, 0.02D, (this.random.nextDouble() - 0.5D) * 0.02D, 0.0D);
        }
        if (this.phaseTick % 5 == 0) {
            serverLevel.sendParticles(ModParticleTypes.SOUL_LIGHT_EFFECT.get(), this.getRandomX(0.8D),
                    this.getY() + 0.3D, this.getRandomZ(0.8D), 0, 0.0D, 0.05D, 0.0D, 0.5F);
        }
        if (this.phaseTick == 8 || this.phaseTick == 16) {
            serverLevel.sendParticles(
                    new ReverseShockwaveParticleOption(color, 2.5F, 0.5F, 0, true),
                    this.getX(), this.getY() + 0.5D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private void chargePhaseParticles() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        ColorUtil color = this.getVariantColor();
        Vec3 back = this.position().subtract(this.chargeDirection.scale(0.8D));
        int flameCount = this.getVariant() == Variant.NETHER ? 2 : 1;
        for (int i = 0; i < flameCount; ++i) {
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, back.x, back.y + this.getBbHeight() * 0.5D,
                    back.z, 1, (this.random.nextDouble() - 0.5D) * 0.03D, 0.03D,
                    (this.random.nextDouble() - 0.5D) * 0.03D, 0.0D);
        }
        if (this.phaseTick % 2 == 0) {
            serverLevel.sendParticles(ParticleTypes.SOUL, back.x + (this.random.nextDouble() - 0.5D) * 0.8D,
                    back.y + this.random.nextDouble() * 1.2D, back.z + (this.random.nextDouble() - 0.5D) * 0.8D, 1,
                    0.0D, 0.02D, 0.0D, 0.0D);
        }
        int soulInterval = this.getVariant() == Variant.VOID ? 2 : 3;
        if (this.phaseTick % soulInterval == 0) {
            serverLevel.sendParticles(this.driftParticle(), back.x + (this.random.nextDouble() - 0.5D) * 0.6D,
                    back.y + 1.0D + this.random.nextDouble() * 0.6D, back.z + (this.random.nextDouble() - 0.5D) * 0.6D,
                    1, 0.0D, 0.01D, 0.0D, 0.0D);
        }
        if (this.phaseTick % 6 == 0) {
            float yaw = (float) Math.atan2(this.chargeDirection.x, this.chargeDirection.z);
            double horizontal = Math.sqrt(
                    this.chargeDirection.x * this.chargeDirection.x + this.chargeDirection.z * this.chargeDirection.z);
            float pitch;
            if (horizontal < 0.001D) {
                pitch = this.chargeDirection.y > 0 ? (float) (-Math.PI / 2.0D) : (float) (Math.PI / 2.0D);
            } else {
                pitch = (float) Math.asin(Mth.clamp(-this.chargeDirection.y / horizontal, -1.0D, 1.0D));
            }
            serverLevel.sendParticles(
                    new RingParticleData(yaw, pitch, 20, 1.0F, 1.0F, 1.0F, 0.4F, 20.0F, false,
                            RingBehavior.GROW),
                    back.x, this.getY() + this.getBbHeight() * 0.5D, back.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (this.phaseTick % 20 == 0) {
            serverLevel.sendParticles(
                    new GroundAuraParticleOption(this.getId(), 1.5F, color.red, color.green, color.blue),
                    this.getX(), this.getY(), this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    public void explode(float explosionPower) {
        if (!this.level().isClientSide) {
            this.setCharging(false);
            if (this.level() instanceof ServerLevel serverLevel) {
                ColorUtil color = this.getVariantColor();
                serverLevel.sendParticles(new SphereExplodeParticleOption(0.0F, 0.0F, 0.0F, explosionPower * 1.5F, 2),
                        this.getX(), this.getY(), this.getZ(), 0, 0.0D, 0.0D, 0.0D, 0);
                serverLevel.sendParticles(new SphereExplodeParticleOption(color.red, color.green, color.blue,
                        explosionPower, 2), this.getX(), this.getY(), this.getZ(), 0, 0.0D, 0.0D, 0.0D, 0);
                serverLevel.sendParticles(new ShockwaveParticleOption(color.red, color.green, color.blue,
                        explosionPower * 2.0F, explosionPower, 1, true), this.getX(), this.getY() + 0.5D,
                        this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
                for (int i = 0; i < 32; ++i) {
                    serverLevel.sendParticles(ModParticleTypes.SOUL_EXPLODE_BITS.get(), this.getRandomX(1.0F),
                            this.getRandomY(), this.getRandomZ(1.0F), 0,
                            (this.random.nextDouble() - 0.5D) * 0.2D, 0.1D + this.random.nextDouble() * 0.2D,
                            (this.random.nextDouble() - 0.5D) * 0.2D, 1.0F);
                    serverLevel.sendParticles(this.driftParticle(), this.getRandomX(1.0F), this.getRandomY(),
                            this.getRandomZ(1.0F), 1, (this.random.nextDouble() - 0.5D) * 0.05D, 0.02D,
                            (this.random.nextDouble() - 0.5D) * 0.05D, 0.0D);
                    serverLevel.sendParticles(ModParticleTypes.BIG_SOUL_FIRE_GROUND.get(), this.getRandomX(0.5F),
                            this.getY(), this.getRandomZ(0.5F), 1, 0.0F, 0.0F, 0.0F, 0.0F);
                }
                int flameCount = this.getVariant() == Variant.NETHER ? 16 : 12;
                for (int i = 0; i < flameCount; ++i) {
                    serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 0.2D,
                            this.getZ(), 1, (this.random.nextDouble() - 0.5D) * 0.1D,
                            0.05D + this.random.nextDouble() * 0.1D, (this.random.nextDouble() - 0.5D) * 0.1D, 0.0D);
                    serverLevel.sendParticles(ParticleTypes.SCULK_CHARGE_POP, this.getRandomX(1.0F), this.getY(),
                            this.getRandomZ(1.0F), 1, 0.0D, 0.1D, 0.0D, 0.0D);
                }
                serverLevel.sendParticles(ModParticleTypes.SOUL_EXPLODE.get(), this.getX(), this.getY() + 0.5D,
                        this.getZ(), 0, 0.0D, 2.0D, 0.0D, 1.0F);
                serverLevel.sendParticles(new RisingCircleParticleOption(0), this.getX(), this.getY() + 0.2D,
                        this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
                serverLevel.sendParticles(ModParticleTypes.SOUL_LIGHT_EFFECT.get(), this.getRandomX(1.5D),
                        this.getRandomY(), this.getRandomZ(1.5D), 0, 0.0D, 0.05D, 0.0D, 0.5F);
                serverLevel.sendParticles(
                        new RingParticleData(0.0F, (float) Math.PI / 2.0F, 80, 1.0F, 1.0F, 1.0F, 0.5F,
                                (explosionPower + 2.0F) * 10.0F, false, RingBehavior.GROW),
                        this.getX(), this.getY() + 0.05D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
                serverLevel.sendParticles(
                        new RingParticleData(0.0F, (float) Math.PI / 2.0F, 50, color.red, color.green,
                                color.blue, 0.6F, (explosionPower + 1.0F) * 10.0F, false,
                                RingBehavior.GROW),
                        this.getX(), this.getY() + 0.1D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
            float radius = explosionPower;
            float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) + 4.0F;
            List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class,
                    this.getBoundingBox().inflate(radius));
            for (LivingEntity target : targets) {
                if (target != this && target.isAlive() && target.distanceToSqr(this) <= (double) (radius * radius)
                        && !MobUtil.areAllies(this, target)) {
                    target.hurt(this.damageSources().magic(), damage);
                    this.applySoulHunger(target);
                    if (target instanceof Player player) {
                        SEHelper.decreaseSouls(player, 100);
                    }
                }
            }
            this.playSound(SoundEvents.GENERIC_EXPLODE, 3.0F,
                    (1.0F + (this.level().getRandom().nextFloat() - this.level().getRandom().nextFloat()) * 0.2F)
                            * 0.7F);
            this.playSound(com.k1sak1.goetyawaken.init.ModSounds.DEATH_BURST_LARGE.get(), 3.5F, 1.0F);
            this.spawnVariantExplosionEffect();
            this.dead = true;
            this.discard();
        }
    }

    private void applySoulHunger(LivingEntity target) {
        MobEffectInstance existing = target.getEffect(GoetyEffects.SOUL_HUNGER.get());
        int amplifier = 0;
        int duration = SOUL_HUNGER_DURATION;
        if (existing != null) {
            amplifier = existing.getAmplifier();
            if (amplifier < 2) {
                amplifier++;
            }
            duration = Math.max(existing.getDuration(), SOUL_HUNGER_DURATION);
        }
        target.addEffect(
                new MobEffectInstance(GoetyEffects.SOUL_HUNGER.get(), duration, amplifier, false, false, false));
    }

    private void spawnVariantExplosionEffect() {
        switch (this.getVariant()) {
            case VOID -> this.spawnCrossMagicFire();
            case NETHER -> this.spawnCrossHellfire();
            case NAMELESS -> this.spawnCrossDeathFire();
            case WILD -> this.spawnAcidPool();
            default -> WandUtil.spawnCrossIceBouquet(this.level(), this.position(), this);
        }
    }

    private void spawnHellfire(Vec3 pos, float damage) {
        Hellfire hellfire = new Hellfire(this.level(), pos.x(), pos.y(), pos.z(), this);
        hellfire.setExtraDamage(damage);
        MobUtil.moveDownToGround(hellfire);
        this.level().addFreshEntity(hellfire);
    }

    private void spawnCrossHellfire() {
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        Vec3 pos = this.position();
        this.spawnHellfire(pos, damage);
        this.spawnHellfire(pos.add(1.0D, 0.0D, 0.0D), damage);
        this.spawnHellfire(pos.add(-1.0D, 0.0D, 0.0D), damage);
        this.spawnHellfire(pos.add(0.0D, 0.0D, 1.0D), damage);
        this.spawnHellfire(pos.add(0.0D, 0.0D, -1.0D), damage);
    }

    private void spawnMagicFire(Vec3 pos, float damage) {
        MagicFire magicFire = new MagicFire(this.level(), pos.x(), pos.y(), pos.z(), this);
        magicFire.setExtraDamage(damage);
        MobUtil.moveDownToGround(magicFire);
        this.level().addFreshEntity(magicFire);
    }

    private void spawnCrossMagicFire() {
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        Vec3 pos = this.position();
        this.spawnMagicFire(pos, damage);
        this.spawnMagicFire(pos.add(1.0D, 0.0D, 0.0D), damage);
        this.spawnMagicFire(pos.add(-1.0D, 0.0D, 0.0D), damage);
        this.spawnMagicFire(pos.add(0.0D, 0.0D, 1.0D), damage);
        this.spawnMagicFire(pos.add(0.0D, 0.0D, -1.0D), damage);
    }

    private void spawnDeathFire(Vec3 pos, float damage) {
        DeathFire deathFire = new DeathFire(this.level(), pos, this);
        deathFire.setExtraDamage(damage);
        this.level().addFreshEntity(deathFire);
    }

    private void spawnCrossDeathFire() {
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        Vec3 pos = this.position();
        this.spawnDeathFire(pos, damage);
        this.spawnDeathFire(pos.add(1.0D, 0.0D, 0.0D), damage);
        this.spawnDeathFire(pos.add(-1.0D, 0.0D, 0.0D), damage);
        this.spawnDeathFire(pos.add(0.0D, 0.0D, 1.0D), damage);
        this.spawnDeathFire(pos.add(0.0D, 0.0D, -1.0D), damage);
    }

    private void spawnAcidPool() {
        AcidPool acidPool = new AcidPool(com.Polarice3.Goety.common.entities.ModEntityType.ACID_POOL.get(),
                this.level());
        acidPool.setColor(0x9CFF57);
        acidPool.setWarmupColor(0xD9FFA8);
        acidPool.setPos(this.position());
        acidPool.setRadius(2.5F);
        acidPool.setDamage((float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.5F);
        acidPool.setWarmupDelayTicks(MathHelper.secondsToTicks(0.5F));
        acidPool.setDuration(MathHelper.secondsToTicks(3.0F));
        acidPool.setOwner(this);
        acidPool.setSoundEvent(ModSounds.TOWER_WRAITH_ACID.get().getLocation().toString());
        MobUtil.moveDownToGround(acidPool);
        this.level().addFreshEntity(acidPool);
    }

    @Override
    public void lifeSpanDamage() {
        this.explode(this.getExplosionPower());
    }

    @Override
    public void dismiss() {
        this.explode(this.getExplosionPower());
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!this.level().isClientSide) {
            this.explode(this.getExplosionPower());
        }
    }
}
