package com.k1sak1.goetyawaken.common.entities.ally;

import com.k1sak1.goetyawaken.common.particle.RingParticleData;
import com.k1sak1.goetyawaken.common.particle.RingBehavior;

import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.common.entities.neutral.AbstractMonolith;
import com.k1sak1.goetyawaken.common.particle.RingParticle;
import com.k1sak1.goetyawaken.common.particle.SeismicGatherParticleOption;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.projectiles.SeismicWaveEntity;
import com.k1sak1.goetyawaken.common.entities.projectiles.TremorBlockEntity;
import com.k1sak1.goetyawaken.utils.SeismicElement;
import com.k1sak1.goetyawaken.utils.SeismicMonolithData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class SeismicMonolith extends AbstractMonolith implements IServant {

    private static final EntityDataAccessor<Integer> DATA_FLAGS = SynchedEntityData
            .defineId(SeismicMonolith.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_WAVE = SynchedEntityData
            .defineId(SeismicMonolith.class, EntityDataSerializers.INT);

    private static final float MIN_HITBOX_SCALE = 0.05F;

    public static final int EMERGING_TIME = 50;
    public static final int DESCEND_TIME = 40;
    private static final float TOOL_DAMAGE_MULTIPLIER = 2.0F;
    private static final float SELF_DAMAGE_CHANCE = 0.50F;
    public static final int LIFE_SECONDS = 120;
    public static final int LIFE_SECONDS_PER_DURATION_LEVEL = 10;
    private static final int CHARGE_TIME = 160;
    private static final int RELEASE_COOLDOWN = 60;
    private static final int CHARGE_PARTICLE_INTERVAL = 6;
    private static final int RADIUS_PER_LEVEL = 2;
    private static final int MAX_WAVE_RADIUS = 32;
    private static final int BASE_EFFECT_DURATION = 200;
    private static final float WAVE_KNOCKBACK = 0.5F;
    private static final float CORE_HEIGHT = 6.4375F;
    private static final float[] WAVE_SPEED_MULTIPLIERS = { 1.0F, 1.1F, 1.18F, 1.25F, 1.30F, 1.336F };
    private static final float WAVE_BASE_SPEED = 0.25F;
    private static final float WAVE_MAX_SPEED = 0.40F;
    private static final float ANIMATION_MAX_SPEED = 4.0F;
    private static final int STICK_GROUND_INTERVAL = 20;
    private static final float CRACK_LOW = 0.70F;
    private static final float CRACK_MEDIUM = 0.50F;
    private static final float CRACK_HIGH = 0.25F;

    private SeismicElement cachedElement = SeismicElement.NONE;
    private boolean cachedWildPower;
    private boolean cachedPotato;
    private boolean cachedReady;
    private boolean cachedCharging;
    private boolean cachedDescending;
    private int cachedCharge;
    private int cachedCooldown;
    private float cachedExtraDamage;
    private int cachedRadiusLevel;
    private int cachedDurationLevel;
    private int cachedBurningLevel;
    private int cachedVelocityLevel;

    private boolean ageInterpSynced;
    private float ageO;
    private float ageC;
    private float chargeO;
    private float chargeC;
    private double groundY = Double.NaN;
    private int groundCheckTimer;
    private int lifeTicks = -1;
    private int descendTicks;

    public final net.minecraft.world.entity.AnimationState spinAnimationState = new net.minecraft.world.entity.AnimationState();
    public final net.minecraft.world.entity.AnimationState breathAnimationState = new net.minecraft.world.entity.AnimationState();

    public SeismicMonolith(EntityType<? extends AbstractMonolith> type, Level level) {
        super(type, level);
        this.noCulling = true;
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, Math.max(Config.SEISMIC_MONOLITH_HEALTH.get(), 1.0D))
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.ARMOR, Math.max(Config.SEISMIC_MONOLITH_ARMOR.get(), 0.0D))
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    public void setConfigurableAttributes() {
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH),
                Math.max(Config.SEISMIC_MONOLITH_HEALTH.get(), 1.0D));
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR),
                Math.max(Config.SEISMIC_MONOLITH_ARMOR.get(), 0.0D));
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_FLAGS, 0);
        this.entityData.define(DATA_WAVE, 0);
    }

    @Override
    public float localEmergingTime() {
        return EMERGING_TIME;
    }

    @Override
    public boolean isEmerging() {
        return super.isEmerging() && !this.cachedDescending;
    }

    @Override
    public BlockState getState() {
        return Blocks.STONE.defaultBlockState();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        EntityDimensions base = this.getType().getDimensions();
        if (!this.isEmerging() && !this.isDescending()) {
            return base;
        }
        float progress = Mth.clamp(this.getAge() / this.localEmergingTime(), 0.0F, 1.0F);
        return base.scale(1.0F, Math.max(progress, MIN_HITBOX_SCALE));
    }

    private void refreshCache() {
        int flags = this.entityData.get(DATA_FLAGS);
        this.cachedElement = SeismicElement.byId(SeismicMonolithData.element(flags));
        this.cachedWildPower = SeismicMonolithData.wildPower(flags);
        this.cachedPotato = SeismicMonolithData.potato(flags);
        this.cachedReady = SeismicMonolithData.ready(flags);
        this.cachedCharging = SeismicMonolithData.charging(flags);
        this.cachedDescending = SeismicMonolithData.descending(flags);
        this.cachedCharge = SeismicMonolithData.charge(flags);
        this.cachedCooldown = SeismicMonolithData.cooldown(flags);

        int wave = this.entityData.get(DATA_WAVE);
        this.cachedExtraDamage = SeismicMonolithData.waveExtraDamage(wave);
        this.cachedRadiusLevel = SeismicMonolithData.waveRadiusLevel(wave);
        this.cachedDurationLevel = SeismicMonolithData.waveDurationLevel(wave);
        this.cachedBurningLevel = SeismicMonolithData.waveBurningLevel(wave);
        this.cachedVelocityLevel = SeismicMonolithData.waveVelocityLevel(wave);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_FLAGS.equals(key) || DATA_WAVE.equals(key)) {
            this.refreshCache();
        }
    }

    private void updateFlags(java.util.function.IntUnaryOperator operator) {
        int current = this.entityData.get(DATA_FLAGS);
        int next = operator.applyAsInt(current);
        if (next != current) {
            this.entityData.set(DATA_FLAGS, next);
            this.refreshCache();
        }
    }

    public SeismicElement getElement() {
        return this.cachedElement;
    }

    public void setElement(SeismicElement element) {
        this.updateFlags(flags -> SeismicMonolithData.withElement(flags, element.ordinal()));
    }

    public boolean hasWildPower() {
        return this.cachedWildPower;
    }

    public boolean isPotato() {
        return this.cachedPotato;
    }

    public void setUpgraded(boolean wildPower, boolean potato) {
        this.updateFlags(flags -> SeismicMonolithData.withWildPower(
                SeismicMonolithData.withPotato(flags, potato), wildPower));
    }

    public void setWaveData(float extraDamage, int radiusLevel, int durationLevel, int burningLevel,
            int velocityLevel) {
        int packed = SeismicMonolithData.packWave(Math.round(extraDamage), radiusLevel, durationLevel,
                burningLevel, velocityLevel);
        if (this.entityData.get(DATA_WAVE) != packed) {
            this.entityData.set(DATA_WAVE, packed);
            this.refreshCache();
        }
    }

    public void setLifeTicks(int ticks) {
        this.lifeTicks = ticks;
    }

    public boolean isReady() {
        return this.cachedReady;
    }

    public boolean isCharging() {
        return this.cachedCharging;
    }

    public float getChargeRatio() {
        int chargeTime = CHARGE_TIME;
        return Mth.clamp(this.cachedCharge / (float) chargeTime, 0.0F, 1.0F);
    }

    public float getChargeRatio(float partialTicks) {
        float charge = this.chargeC >= this.chargeO
                ? Mth.lerp(partialTicks, this.chargeO, this.chargeC)
                : this.chargeC;
        return Mth.clamp(charge / CHARGE_TIME, 0.0F, 1.0F);
    }

    public boolean isOnCooldown() {
        return this.cachedCooldown > 0;
    }

    public boolean isDescendingNow() {
        return this.cachedDescending;
    }

    public float getAgeLerped(float partialTicks) {
        if (!this.ageInterpSynced) {
            return this.getAge();
        }
        return Mth.lerp(partialTicks, this.ageO, this.ageC);
    }

    public float getAnimationSpeed(float partialTicks) {
        float ratio = this.getChargeRatio();
        float max = ANIMATION_MAX_SPEED;
        float curve = ratio * ratio;
        return 1.0F + (max - 1.0F) * curve;
    }

    private void setCharge(int charge) {
        int clamped = Mth.clamp(charge, 0, SeismicMonolithData.MAX_CHARGE);
        this.updateFlags(flags -> SeismicMonolithData.withCharge(flags, clamped));
    }

    private void setCooldown(int cooldown) {
        int clamped = Mth.clamp(cooldown, 0, SeismicMonolithData.MAX_COOLDOWN);
        this.updateFlags(flags -> SeismicMonolithData.withCooldown(flags, clamped));
    }

    private void setReady(boolean ready) {
        this.updateFlags(flags -> SeismicMonolithData.withReady(flags, ready));
    }

    private void setChargingFlag(boolean charging) {
        this.updateFlags(flags -> SeismicMonolithData.withCharging(flags, charging));
    }

    private void setDescendingFlag(boolean descending) {
        this.updateFlags(flags -> SeismicMonolithData.withDescending(flags, descending));
    }

    public void receiveWaveCharge() {
        int chargeTime = CHARGE_TIME;
        if (this.cachedCooldown > 0) {
            this.setCharge(this.cachedCharge + chargeTime / 5);
        } else {
            this.setCharge(this.cachedCharge + chargeTime / 3);
        }
    }

    public static float waveSpeed(int velocityLevel) {
        int index = Mth.clamp(velocityLevel, 0, WAVE_SPEED_MULTIPLIERS.length - 1);
        return Math.min(WAVE_BASE_SPEED * WAVE_SPEED_MULTIPLIERS[index], WAVE_MAX_SPEED);
    }

    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(
            net.minecraft.world.level.ServerLevelAccessor level,
            net.minecraft.world.DifficultyInstance difficulty,
            net.minecraft.world.entity.MobSpawnType reason,
            @Nullable net.minecraft.world.entity.SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        net.minecraft.world.entity.SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason,
                spawnData, dataTag);
        this.setConfigurableAttributes();
        this.setHealth(this.getMaxHealth());
        this.setPos(this.getX(), this.surfaceY(), this.getZ());
        this.groundY = this.getY();
        this.xo = this.getX();
        this.yo = this.getY();
        this.zo = this.getZ();
        this.fallDistance = 0.0F;
        return data;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("SeismicFlags", this.entityData.get(DATA_FLAGS));
        tag.putInt("SeismicWave", this.entityData.get(DATA_WAVE));
        tag.putInt("SeismicLife", this.lifeTicks);
        tag.putDouble("SeismicGroundY", this.groundY);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("SeismicFlags")) {
            this.entityData.set(DATA_FLAGS, tag.getInt("SeismicFlags"));
        }
        if (tag.contains("SeismicWave")) {
            this.entityData.set(DATA_WAVE, tag.getInt("SeismicWave"));
        }
        if (tag.contains("SeismicLife")) {
            this.lifeTicks = tag.getInt("SeismicLife");
        }
        if (tag.contains("SeismicGroundY")) {
            this.groundY = tag.getDouble("SeismicGroundY");
        }
        this.refreshCache();
    }

    @Override
    public Crackiness getCrackiness() {
        float fraction = this.getHealth() / this.getMaxHealth();
        if (fraction <= CRACK_HIGH) {
            return Crackiness.HIGH;
        }
        if (fraction <= CRACK_MEDIUM) {
            return Crackiness.MEDIUM;
        }
        if (fraction <= CRACK_LOW) {
            return Crackiness.LOW;
        }
        return Crackiness.NONE;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        int particles = 5;
        if (!this.level().isClientSide && !this.isEmerging()) {
            if (source.is(DamageTypeTags.IS_EXPLOSION) || source.is(DamageTypeTags.IS_FIRE)) {
                return false;
            }
            if (com.Polarice3.Goety.utils.ModDamageSource.physicalAttacks(source)
                    && source.getDirectEntity() instanceof LivingEntity living
                    && living.getMainHandItem().isCorrectToolForDrops(this.getState())) {
                amount *= TOOL_DAMAGE_MULTIPLIER
                        + EnchantmentHelper.getBlockEfficiency(living) / 2.0F;
                particles = 20;
            }
            if (this.level() instanceof ServerLevel serverLevel) {
                BlockParticleOption option = new BlockParticleOption(ParticleTypes.BLOCK, this.getState());
                for (int i = 0; i < particles; ++i) {
                    ServerParticleUtil.addParticlesAroundSelf(serverLevel, option, this);
                }
            }
        }
        return super.hurt(source, amount);
    }

    private void stickToGround() {
        if (this.firstTick || Double.isNaN(this.groundY)) {
            return;
        }
        if (Math.abs(this.getY() - this.groundY) < 1.0E-3D) {
            return;
        }
        this.setPos(this.getX(), this.groundY, this.getZ());
        this.hasImpulse = true;
    }

    private double surfaceY() {
        double surface = com.Polarice3.Goety.utils.BlockFinder.findGroundY(this.level(), this.getX(),
                this.getY(), this.getZ());
        return surface > this.level().getMinBuildHeight() ? surface : this.getY();
    }

    @Override
    public void aiStep() {
        if (this.level().isClientSide) {
            if (!this.ageInterpSynced) {
                this.ageInterpSynced = true;
                this.ageO = this.ageC = this.getAge();
            } else {
                this.ageO = this.ageC;
                this.ageC = this.getAge();
            }
            this.chargeO = this.chargeC;
            this.chargeC = this.cachedCharge;
            if (this.isEmerging() || this.cachedDescending || !this.cachedReady) {
                this.spinAnimationState.stop();
                this.breathAnimationState.stop();
            } else {
                this.spinAnimationState.startIfStopped(this.tickCount);
                this.breathAnimationState.startIfStopped(this.tickCount);
            }
        }
        super.aiStep();

        if (!this.level().isClientSide) {
            if (Double.isNaN(this.groundY)) {
                this.groundY = this.getY();
            }
            if (--this.groundCheckTimer <= 0) {
                this.groundCheckTimer = STICK_GROUND_INTERVAL;
                if (this.getY() - this.groundY > 0.5D) {
                    this.groundY = this.surfaceY();
                }
            }
            this.fallDistance = 0.0F;
            this.stickToGround();

            if (this.isEmerging()) {
                if (this.tickCount % 3 == 0) {
                    this.spawnRiseParticles(true);
                }
                return;
            }
            if (!this.cachedReady) {
                this.setReady(true);
                this.setChargingFlag(true);
                this.playSound(ModSounds.RUMBLE.get(), 3.0F, 0.8F);
                this.playSound(ModSounds.WALL_ERUPT.get(), 1.5F, 0.9F);
                if (this.level() instanceof ServerLevel serverLevel) {
                    ColorUtil colorUtil = new ColorUtil(this.cachedElement.getColor());
                    com.Polarice3.Goety.common.entities.util.CameraShake.cameraShake(serverLevel,
                            this.position(), 6.0F, 0.05F, 6, 8);
                    ServerParticleUtil.addGroundAuraParticles(serverLevel,
                            new com.Polarice3.Goety.client.particles.GroundAuraParticleOption(this.getId(), 3.0F,
                                    colorUtil),
                            this, 3.0F);
                }
            }

            if (this.cachedDescending) {
                this.setAge(Math.max(0, this.getAge() - this.getAgeSpeed()));
                if (this.tickCount % 3 == 0) {
                    this.spawnRiseParticles(false);
                }
                if (++this.descendTicks >= DESCEND_TIME || this.getAge() <= 0) {
                    if (this.isDeadOrDying()) {
                        this.dropExperience();
                        this.remove(Entity.RemovalReason.KILLED);
                    } else {
                        this.discard();
                    }
                }
                return;
            }

            if (this.lifeTicks < 0) {
                this.lifeTicks = (LIFE_SECONDS
                        + this.cachedDurationLevel * LIFE_SECONDS_PER_DURATION_LEVEL) * 20;
            }

            if (this.lifeTicks > 0 && --this.lifeTicks <= 0) {
                this.beginDescent();
                return;
            }

            if (this.cachedCooldown > 0) {
                this.setCooldown(this.cachedCooldown - 1);
                this.setChargingFlag(false);
            } else {
                this.setChargingFlag(true);
                int chargeTime = CHARGE_TIME;
                if (this.cachedCharge >= chargeTime) {
                    this.discharge();
                } else {
                    this.setCharge(this.cachedCharge + 1);
                    this.chargeVisuals();
                }
            }
        } else if (this.cachedReady && !this.cachedDescending) {
            this.spawnRiseParticles(true);
        }

        if (this.tickCount % 100 == 0 && this.cachedReady && !this.cachedDescending) {
            this.playSound(SoundEvents.RESPAWN_ANCHOR_AMBIENT, 1.0F, 0.5F);
        }
    }

    private void beginDescent() {
        this.descendTicks = 0;
        this.setDescendingFlag(true);
        this.setActivate(true);
        this.setChargingFlag(false);
        this.setCooldown(0);
        this.playSound(ModSounds.WALL_DISAPPEAR.get(), 2.0F, 0.6F);
    }

    private void spawnRiseParticles(boolean rising) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        double x = this.getRandomX(0.8D);
        double z = this.getRandomZ(0.8D);
        BlockPos below = BlockPos.containing(x, this.getY() - 0.2D, z);
        BlockState state = serverLevel.getBlockState(below);
        if (state.isAir()) {
            state = Blocks.STONE.defaultBlockState();
        }
        serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                x, this.getY() + 0.1D, z, 2, 0.2D, 0.1D, 0.2D, rising ? 0.08D : -0.04D);
        if (this.tickCount % 6 == 0) {
            serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, this.getY() + 0.2D, z, 1,
                    0.1D, rising ? 0.1D : -0.02D, 0.1D, 0.01D);
        }
    }

    private void chargeVisuals() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        float ratio = this.getChargeRatio();
        int interval = Math.max(1, (int) (CHARGE_PARTICLE_INTERVAL * (1.0F - ratio * 0.7F)));
        if (this.tickCount % interval == 0) {
            ColorUtil colorUtil = new ColorUtil(this.cachedElement.getColor());
            float width = 7.0F + 5.0F * ratio;
            float angle = this.random.nextFloat() * ((float) Math.PI * 2.0F);
            float distance = 2.5F + this.random.nextFloat() * 2.5F;
            double dx = Mth.cos(angle) * distance;
            double dz = Mth.sin(angle) * distance;
            serverLevel.sendParticles(new SeismicGatherParticleOption(colorUtil, (int) width, 0.3F, 22,
                    CORE_HEIGHT, this.getId()), this.getX() + dx, this.getY() + 0.1D, this.getZ() + dz,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (this.cachedCharge > 0 && this.cachedCharge % 40 == 0) {
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 0.6F, 0.5F + ratio * 0.6F);
            serverLevel.sendParticles(new RingParticleData(
                    0.0F, (float) (Math.PI / 2.0D), 30,
                    1.0F, 0.82F, 0.30F, 1.0F,
                    35.0F + 50.0F * ratio, true,
                    RingBehavior.SHRINK),
                    this.getX(), this.getY() + CORE_HEIGHT, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private void discharge() {
        this.setCharge(0);
        this.setCooldown(RELEASE_COOLDOWN);
        this.setChargingFlag(false);
        this.spawnWave();
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.WALL_SPAWN.get(),
                    SoundSource.PLAYERS, 1.5F, 0.6F);
        }
        if (this.random.nextDouble() < SELF_DAMAGE_CHANCE) {
            float health = this.getHealth() - Config.SEISMIC_MONOLITH_SELF_DAMAGE.get().floatValue();
            if (health <= 0.0F) {
                this.setHealth(0.0F);
                this.die(this.damageSources().generic());
            } else {
                this.setHealth(health);
                if (this.level() instanceof ServerLevel serverLevel) {
                    ServerParticleUtil.addParticlesAroundSelf(serverLevel,
                            new BlockParticleOption(ParticleTypes.BLOCK, this.getState()), this);
                }
            }
        }
    }

    public void spawnWave() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos origin = this.blockPosition();
        float damage = (float) (Config.seismicWaveBaseDamage + this.cachedExtraDamage);
        int effectDuration = BASE_EFFECT_DURATION + this.cachedDurationLevel * 40;
        int radius = Math.min(
                (int) Math.round(Config.seismicWaveBaseRadius + this.cachedRadiusLevel * RADIUS_PER_LEVEL),
                MAX_WAVE_RADIUS);
        SeismicWaveEntity wave = new SeismicWaveEntity(ModEntityType.SEISMIC_WAVE.get(), serverLevel);
        wave.setup(this, origin.getX(), origin.getZ(), this.getY(), radius, damage,
                effectDuration, this.cachedBurningLevel, WAVE_KNOCKBACK,
                waveSpeed(this.cachedVelocityLevel), this.wildVariant(), this.cachedElement);
        serverLevel.addFreshEntity(wave);
    }

    private int wildVariant() {
        if (this.cachedPotato) {
            return TremorBlockEntity.VARIANT_POTATO;
        }
        if (this.cachedWildPower) {
            return TremorBlockEntity.VARIANT_WILD_POWER;
        }
        return TremorBlockEntity.VARIANT_PLAIN;
    }

    @Override
    public void die(DamageSource cause) {
        if (!this.level().isClientSide) {
            if (!this.isOnCooldown()) {
                this.spawnWave();
            }
            if (this.level() instanceof ServerLevel serverLevel) {
                BlockParticleOption option = new BlockParticleOption(ParticleTypes.BLOCK, this.getState());
                ServerParticleUtil.blockBreakParticles(option, this.blockPosition(), this.getState(), serverLevel);
                ServerParticleUtil.blockBreakParticles(option, this.blockPosition().above(), this.getState(),
                        serverLevel);
            }
            this.playSound(ModSounds.WALL_DISAPPEAR.get(), 3.0F, 0.5F);
        }
        this.beginDescent();
        super.die(cause);
    }

    @Override
    protected void tickDeath() {
        if (!this.cachedDescending) {
            super.tickDeath();
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        if (!this.isEmerging() && this.cachedReady && !this.cachedDescending) {
            return SoundEvents.RESPAWN_ANCHOR_AMBIENT;
        }
        return null;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 100;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        if (com.Polarice3.Goety.utils.ModDamageSource.physicalAttacks(source)
                && source.getDirectEntity() instanceof LivingEntity living
                && living.getMainHandItem().isCorrectToolForDrops(this.getState())) {
            return SoundEvents.ZOMBIE_ATTACK_IRON_DOOR;
        }
        return SoundEvents.NETHERITE_BLOCK_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return null;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return super.shouldRenderAtSqrDistance(distance) || this.getTrueOwner() != null;
    }

    @Override
    public boolean canUpdateMove() {
        return false;
    }

    @Override
    public boolean isCommanded() {
        return true;
    }

    @Override
    public boolean isStaying() {
        return true;
    }

    @Override
    public boolean isWandering() {
        return false;
    }

    @Override
    public void setStaying(boolean staying) {
    }

    @Override
    public void setWandering(boolean wandering) {
    }

    @Override
    public void setCommandPos(BlockPos blockPos, boolean removeEntity) {
    }

    @Override
    public void setCommandPosEntity(@Nullable LivingEntity living) {
    }

    @Override
    public void tryKill(Player player) {
        this.hurt(com.Polarice3.Goety.utils.ModDamageSource.getDamageSource(this.level(),
                com.Polarice3.Goety.utils.ModDamageSource.DISMISSED, new EntityType[0]),
                Float.MAX_VALUE);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        super.setTarget(null);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return false;
    }

    @Override
    public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance effect) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canCollideWith(Entity entity) {
        return entity != this.getTrueOwner() && super.canCollideWith(entity);
    }
}