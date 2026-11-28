package com.k1sak1.goetyawaken.common.entities.ally.illager;

import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieRoyalGuardServant;
import com.k1sak1.goetyawaken.config.AttributesConfig;
import com.Polarice3.Goety.api.entities.ICustomAttributes;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ServerParticleUtil;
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
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;

public class SoulBoundRoyalguardServant extends AbstractIllagerServant implements ICustomAttributes {
    protected static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(
            SoulBoundRoyalguardServant.class, EntityDataSerializers.BYTE);
    protected static final EntityDataAccessor<Boolean> HAS_SHIELD = SynchedEntityData.defineId(
            SoulBoundRoyalguardServant.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Boolean> SHIELD_HIDDEN = SynchedEntityData.defineId(
            SoulBoundRoyalguardServant.class, EntityDataSerializers.BOOLEAN);

    public static final int LEAP_COOLDOWN = 150;
    public static final int LEAP_START_TICK = 11;
    public static final int LEAP_AIR_ANIM_TICK = 5;
    public static final int LEAP_LAND_TICK = 20;
    public static final int LEAP_LAND_IMPACT_TICK = 5;
    public static final int LEAP_MIN_AIRTIME = 10;
    public static final int LEAP_MAX_AIRTIME = 20;
    public static final int LEAP_MAX_START_DISTANCE = 10;
    public static final double LEAP_MIN_START_DISTANCE = 4.0D;
    public static final double LEAP_CRUISE_SPEED = 0.6D;
    public static final double LEAP_HORIZONTAL_DRAG = 0.91D;
    public static final double LEAP_VERTICAL_DRAG = 0.98D;
    public static final double LEAP_GRAVITY = 0.08D;
    public static final double LEAP_MAX_SPEED = 1.2D;
    public static final double LEAP_RADIUS = 3.5D;
    public static final double LEAP_VERTICAL_RANGE = 2.0D;
    public static final int LEAP_PHASE_NONE = 0;
    public static final int LEAP_PHASE_START = 1;
    public static final int LEAP_PHASE_AIR = 2;
    public static final int LEAP_PHASE_LAND = 3;

    public int attackTick;
    public float shieldHealth = 0;
    private int shieldInvulnTime = 0;
    public int shieldRegenTimer = 0;

    public int leapTick = 0;
    public int leapPhase = LEAP_PHASE_NONE;
    public int leapFlightTicks = 0;
    public int leapCooldown = 0;
    public boolean leaping = false;

    public AnimationState idleAnimationState = new AnimationState();
    public AnimationState standAnimationState = new AnimationState();
    public AnimationState attackAnimationState = new AnimationState();
    public AnimationState celebrationAnimationState = new AnimationState();
    public AnimationState leapStartAnimationState = new AnimationState();
    public AnimationState leapAirAnimationState = new AnimationState();
    public AnimationState leapLandAnimationState = new AnimationState();

    public SoulBoundRoyalguardServant(EntityType<? extends Summoned> type, Level worldIn) {
        super(type, worldIn);
    }

    @Override
    public void setStaying(boolean staying) {
        boolean wasStaying = this.isStaying();
        super.setStaying(staying);
        if (!this.level().isClientSide && staying && !wasStaying) {
            this.getNavigation().stop();
        }
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.miscGoal();
        this.goalSelector.addGoal(1, new RaiderServant.ObtainLeaderBannerGoal<>(this));
        this.attackGoal();
    }

    public void attackGoal() {
        this.goalSelector.addGoal(1, new LeapSlamGoal());
        this.goalSelector.addGoal(1, new MeleeGoal());
        this.goalSelector.addGoal(4, new RoyalguardAttackGoal());
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, AttributesConfig.SoulBoundRoyalguardHealth.get())
                .add(Attributes.FOLLOW_RANGE, 35.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0F)
                .add(Attributes.ATTACK_DAMAGE, AttributesConfig.SoulBoundRoyalguardDamage.get())
                .add(Attributes.ATTACK_KNOCKBACK, 1.0F)
                .add(Attributes.ARMOR, AttributesConfig.SoulBoundRoyalguardArmor.get())
                .add(Attributes.ARMOR_TOUGHNESS, AttributesConfig.SoulBoundRoyalguardArmorToughness.get());
    }

    @Override
    public void setConfigurableAttributes() {
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH),
                AttributesConfig.SoulBoundRoyalguardHealth.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MOVEMENT_SPEED), 0.30);
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ATTACK_DAMAGE),
                AttributesConfig.SoulBoundRoyalguardDamage.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR),
                AttributesConfig.SoulBoundRoyalguardArmor.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR_TOUGHNESS),
                AttributesConfig.SoulBoundRoyalguardArmorToughness.get());
    }

    public float getShieldCapacity() {
        return AttributesConfig.SoulBoundRoyalguardShieldCapacity.get().floatValue();
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor pLevel, DifficultyInstance pDifficulty,
            MobSpawnType pReason, @Nullable SpawnGroupData pSpawnData, @Nullable CompoundTag pDataTag) {
        pSpawnData = super.finalizeSpawn(pLevel, pDifficulty, pReason, pSpawnData, pDataTag);
        this.setConfigurableAttributes();
        for (EquipmentSlot equipmentslot : EquipmentSlot.values()) {
            this.setItemSlot(equipmentslot, ItemStack.EMPTY);
        }
        this.setHealth(this.getMaxHealth());
        this.setShield(true);
        this.setShieldHidden(false);
        this.setShieldHealth(this.getShieldCapacity());
        this.shieldRegenTimer = 0;
        return pSpawnData;
    }

    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        this.setConfigurableAttributes();
        if (pCompound.contains("hasShield")) {
            this.setShield(pCompound.getBoolean("hasShield"));
        }
        if (pCompound.contains("ShieldHealth")) {
            this.setShieldHealth(pCompound.getFloat("ShieldHealth"));
        } else if (pCompound.contains("ShieldHeath")) {
            this.setShieldHealth(pCompound.getFloat("ShieldHeath"));
        }
        if (pCompound.contains("ShieldHidden")) {
            this.setShieldHidden(pCompound.getBoolean("ShieldHidden"));
        } else if (pCompound.contains("hasShield")) {
            this.setShieldHidden(!pCompound.getBoolean("hasShield"));
        }
        if (pCompound.contains("ShieldInvulnTime")) {
            this.shieldInvulnTime = pCompound.getInt("ShieldInvulnTime");
        }
        if (pCompound.contains("ShieldRegenTimer")) {
            this.shieldRegenTimer = pCompound.getInt("ShieldRegenTimer");
        }
        if (pCompound.contains("LeapCooldown")) {
            this.leapCooldown = pCompound.getInt("LeapCooldown");
        }
    }

    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putBoolean("hasShield", this.hasShield());
        pCompound.putFloat("ShieldHealth", this.getShieldHealth());
        pCompound.putBoolean("ShieldHidden", this.isShieldHidden());
        pCompound.putInt("ShieldInvulnTime", this.shieldInvulnTime);
        pCompound.putInt("ShieldRegenTimer", this.shieldRegenTimer);
        pCompound.putInt("LeapCooldown", this.leapCooldown);
    }

    @Override
    public Predicate<Entity> summonPredicate() {
        return entity -> entity instanceof SoulBoundRoyalguardServant;
    }

    private boolean getFlag(int mask) {
        int i = this.entityData.get(DATA_FLAGS_ID);
        return (i & mask) != 0;
    }

    private void setFlags(int mask, boolean value) {
        int i = this.entityData.get(DATA_FLAGS_ID);
        if (value) {
            i = i | mask;
        } else {
            i = i & ~mask;
        }
        this.entityData.set(DATA_FLAGS_ID, (byte) (i & 255));
    }

    public boolean hasShield() {
        return this.entityData.get(HAS_SHIELD);
    }

    public void setShield(boolean shield) {
        this.entityData.set(HAS_SHIELD, shield);
    }

    public boolean isShieldHidden() {
        return this.entityData.get(SHIELD_HIDDEN);
    }

    public void setShieldHidden(boolean hidden) {
        this.entityData.set(SHIELD_HIDDEN, hidden);
    }

    public float getShieldHealth() {
        return this.shieldHealth;
    }

    public void setShieldHealth(float shieldHealth) {
        this.shieldHealth = shieldHealth;
    }

    public void destroyShield() {
        if (this.hasShield()) {
            this.setShieldHealth(0);
            this.setShield(false);
            this.setShieldHidden(true);
            this.shieldInvulnTime = 10;
            this.playSound(ModSounds.SHIELD_BREAK.get(), 1.5F, 1.0F);
            if (this.level() instanceof ServerLevel serverLevel) {
                ServerParticleUtil.addParticlesAroundSelf(serverLevel, new BlockParticleOption(ParticleTypes.BLOCK,
                        net.minecraft.world.level.block.Blocks.IRON_BLOCK.defaultBlockState()), this);
            }
        }
    }

    public void regenerateShield() {
        if (!this.hasShield()) {
            this.setShield(true);
            this.setShieldHealth(this.getShieldCapacity());
            this.setShieldHidden(false);
            this.shieldRegenTimer = 0;
            this.playSound(SoundEvents.ARMOR_EQUIP_GENERIC, 1.0F, 1.0F);
        }
    }

    protected float getDamageAfterArmorReduce(DamageSource source, float amount) {
        if (!source.is(DamageTypeTags.BYPASSES_ARMOR)) {
            amount = net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(amount,
                    (float) this.getArmorValue(),
                    (float) this.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
        }
        return amount;
    }

    public void absorbDamageWithShield(float amount) {
        float newShieldHealth = this.getShieldHealth() - amount;
        if (newShieldHealth <= 0.0F) {
            this.destroyShield();
        } else {
            this.setShieldHealth(newShieldHealth);
            this.playSound(SoundEvents.SHIELD_BLOCK);
        }
    }

    public boolean isMeleeAttacking() {
        return this.getFlag(1);
    }

    public void setMeleeAttacking(boolean attacking) {
        this.setFlags(1, attacking);
        this.attackTick = 0;
        this.level().broadcastEntityEvent(this, (byte) 5);
    }

    public boolean isLeapAttacking() {
        return this.getFlag(2);
    }

    public void setLeapAttacking(boolean attacking) {
        this.setFlags(2, attacking);
    }

    protected boolean isSunSensitive() {
        return false;
    }

    protected boolean convertsInWater() {
        return false;
    }

    public List<AnimationState> getAnimations() {
        List<AnimationState> animationStates = new ArrayList<>();
        animationStates.add(this.idleAnimationState);
        animationStates.add(this.standAnimationState);
        animationStates.add(this.attackAnimationState);
        animationStates.add(this.celebrationAnimationState);
        animationStates.add(this.leapStartAnimationState);
        animationStates.add(this.leapAirAnimationState);
        animationStates.add(this.leapLandAnimationState);
        return animationStates;
    }

    public void stopAllAnimations() {
        for (AnimationState animationState : this.getAnimations()) {
            animationState.stop();
        }
    }

    public void animateAttack() {
        this.stopAllAnimations();
        this.attackAnimationState.start(this.tickCount);
    }

    public void animateLeapStart() {
        this.stopAllAnimations();
        this.leapStartAnimationState.start(this.tickCount);
    }

    public void animateLeapAir() {
        this.stopAllAnimations();
        this.leapAirAnimationState.start(this.tickCount);
    }

    public void animateLeapLand() {
        this.stopAllAnimations();
        this.leapLandAnimationState.start(this.tickCount);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VINDICATOR_AMBIENT;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VINDICATOR_DEATH;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        return SoundEvents.VINDICATOR_HURT;
    }

    @Override
    protected void playHurtSound(DamageSource pSource) {
        SoundEvent soundevent = this.getHurtSound(pSource);
        if (soundevent != null) {
            this.playSound(soundevent, 0.8F, this.getRandom().nextBoolean() ? 0.9F : 0.8F);
        }
        this.ambientSoundTime = -this.getAmbientSoundInterval();
        this.playSound(ModSounds.DOUBLE_AXE_IMPACT_SHING.get(), 0.4F,
                this.getRandom().nextIntBetweenInclusive(5, 7) * 0.1F);
        this.playSound(ModSounds.DIRT_SHATTER_THREE.get(),
                0.2F * this.getRandom().nextIntBetweenInclusive(7, 10) * 0.1F,
                this.getRandom().nextIntBetweenInclusive(7, 10) * 0.1F);
        this.playSound(ModSounds.HAMMER_SHIMMER_IMPACT_FOUR.get(),
                0.32F * this.getRandom().nextIntBetweenInclusive(5, 10) * 0.1F,
                this.getRandom().nextIntBetweenInclusive(5, 7) * 0.1F);
        this.playSound(ModSounds.PLATE.get(), this.getSoundVolume(), this.getVoicePitch());
    }

    @Override
    public void die(DamageSource pCause) {
        this.playSound(ModSounds.DOUBLE_AXE_IMPACT_SHING.get(),
                0.75F * this.getRandom().nextIntBetweenInclusive(5, 10) * 0.1F,
                (this.getRandom().nextBoolean() ? 0.65F : 0.6F)
                        * this.getRandom().nextIntBetweenInclusive(5, 7) * 0.1F);
        this.playSound(ModSounds.DIRT_SHATTER_THREE.get(),
                0.375F * this.getRandom().nextIntBetweenInclusive(7, 10) * 0.1F,
                (this.getRandom().nextBoolean() ? 0.65F : 0.6F)
                        * this.getRandom().nextIntBetweenInclusive(7, 10) * 0.1F);
        this.playSound(ModSounds.HAMMER_SHIMMER_IMPACT_FOUR.get(),
                0.6F * this.getRandom().nextIntBetweenInclusive(5, 10) * 0.1F,
                (this.getRandom().nextBoolean() ? 0.65F : 0.6F)
                        * this.getRandom().nextIntBetweenInclusive(5, 7) * 0.1F);
        this.playSound(ModSounds.PLATE_DROP.get(), this.getSoundVolume(), this.getVoicePitch());
        if (!this.level().isClientSide && this.getIdol() == null && this.getTrueOwner() != null
                && CuriosFinder.hasNamelessSet(this.getTrueOwner())) {
            ZombieRoyalGuardServant servant = (ZombieRoyalGuardServant) this
                    .convertTo((EntityType) ModEntityType.BLACKGUARD_VARIANT_SERVANT.get(), true);
            if (servant != null) {
                servant.setTrueOwner(this.getTrueOwner());
                ForgeEventFactory.onLivingConvert(this, servant);
                if (!this.isSilent()) {
                    this.level().levelEvent((Player) null, 1026, this.blockPosition(), 0);
                }
            }
        }
        super.die(pCause);
    }

    protected SoundEvent getStepSound() {
        return ModSounds.ROYAL_GUARD_STEP.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(this.getStepSound(), 0.15F, 1.0F);
    }

    protected void playAttackPrepSound() {
        this.playSound(ModSounds.ROYAL_GUARD_PRE_ATTACK.get(),
                this.getSoundVolume() * 0.5F, this.getVoicePitch() * 0.75F);
    }

    protected void playAttackSmashSound() {
        this.playSound(ModSounds.BLACKGUARD_SMASH.get(),
                this.getSoundVolume() + 1.0F, this.getVoicePitch());
    }

    @Override
    public boolean causeFallDamage(float pFallDistance, float pMultiplier, DamageSource pSource) {
        return false;
    }

    @Override
    public void setBaby(boolean pChildZombie) {
    }

    @Override
    public boolean isBaby() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.shieldInvulnTime > 0) {
            this.shieldInvulnTime--;
        }
        if (!this.level().isClientSide) {
            if (this.leapCooldown > 0) {
                this.leapCooldown--;
            }
            if (!this.hasShield()) {
                this.shieldRegenTimer++;
                if (this.shieldRegenTimer >= 2400) {
                    this.regenerateShield();
                }
            } else {
                this.shieldRegenTimer = 0;
            }
            if (this.leaping) {
                this.tickLeap();
            }
        }
        if (this.level().isClientSide && this.isAlive()) {
            this.idleAnimationState.animateWhen(
                    !this.isMeleeAttacking() && !this.isLeapAttacking() && !this.isStaying() && !this.isMoving(),
                    this.tickCount);
            this.standAnimationState.animateWhen(
                    !this.isMeleeAttacking() && !this.isLeapAttacking() && this.isStaying() && !this.isMoving(),
                    this.tickCount);
            this.celebrationAnimationState.animateWhen(!this.isMeleeAttacking() && !this.isLeapAttacking()
                    && this.isCelebrating() && !this.isMoving(), this.tickCount);
            if (!this.isMeleeAttacking()) {
                this.attackAnimationState.stop();
            }
            if (!this.isCelebrating()) {
                this.celebrationAnimationState.stop();
            }
            if (this.tickCount % 6 == 0) {
                this.spawnSoulParticles();
            }
        }

        if (this.isMeleeAttacking() && !this.isLeapAttacking()) {
            ++this.attackTick;
        }
    }

    private void spawnSoulParticles() {
        if (this.random.nextFloat() < 0.4F) {
            this.level().addParticle(ParticleTypes.SOUL, this.getRandomX(1.6D), this.getRandomY(),
                    this.getRandomZ(1.6D), 0.0D, 0.02D, 0.0D);
        }
        if (this.random.nextFloat() < 0.4F) {
            this.level().addParticle(ParticleTypes.SCULK_SOUL, this.getRandomX(1.6D), this.getRandomY(),
                    this.getRandomZ(1.6D), 0.0D, 0.02D, 0.0D);
        }
        if (this.random.nextFloat() < 0.25F) {
            Vec3 look = this.getHorizontalLookAngle();
            double x = this.getX() + look.x * 0.4D + (this.random.nextDouble() - 0.5D) * 0.25D;
            double y = this.getEyeY() + (this.random.nextDouble() - 0.5D) * 0.15D;
            double z = this.getZ() + look.z * 0.4D + (this.random.nextDouble() - 0.5D) * 0.25D;
            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide) {
            if (this.hasShield() && this.shieldInvulnTime > 0) {
                return false;
            }
            if (this.hasShield() && !source.is(DamageTypeTags.BYPASSES_SHIELD)
                    && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                float finalDamage = this.getDamageAfterArmorReduce(source, amount);
                this.absorbDamageWithShield(finalDamage);
                this.shieldInvulnTime = 10;
                return false;
            }
        }

        return super.hurt(source, amount);
    }

    @Override
    public void knockback(double p_147241_, double p_147242_, double p_147243_) {
        if (!this.hasShield()) {
            super.knockback(p_147241_, p_147242_, p_147243_);
        }
    }

    @Override
    public void handleEntityEvent(byte p_21375_) {
        if (p_21375_ == 4) {
            this.animateAttack();
            this.attackTick = 0;
        } else if (p_21375_ == 5) {
            this.attackTick = 0;
        } else if (p_21375_ == 6) {
            this.setShield(true);
            this.setShieldHealth(this.getShieldCapacity());
            this.setShieldHidden(false);
        } else if (p_21375_ == 7) {
            this.animateLeapStart();
            this.attackTick = 0;
        } else if (p_21375_ == 8) {
            this.animateLeapAir();
        } else if (p_21375_ == 10) {
            this.animateLeapLand();
        } else {
            super.handleEntityEvent(p_21375_);
        }
    }

    protected double getAttackReachSqr(LivingEntity enemy) {
        return (double) (this.getBbWidth() * 6.0F * this.getBbWidth() * 6.0F + enemy.getBbWidth());
    }

    public boolean targetClose(LivingEntity enemy, double distToEnemySqr) {
        double attackReach = this.getAttackReachSqr(enemy);
        boolean inRange = (distToEnemySqr <= attackReach
                || this.getBoundingBox().intersects(enemy.getBoundingBox()));
        boolean hasLineOfSight = this.hasLineOfSight(enemy);

        return inRange && hasLineOfSight;
    }

    public Vec3 getHorizontalLookAngle() {
        return this.calculateViewVector(0, this.getYRot());
    }

    public float getLeapDamage() {
        return (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE)
                + AttributesConfig.SoulBoundRoyalguardLeapDamageBonus.get().floatValue();
    }

    public boolean canStartLeap() {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (this.hasShield() || this.leaping || this.leapCooldown > 0) {
            return false;
        }
        if (this.isStaying() || this.isPassenger() || !this.onGround()) {
            return false;
        }
        double horizontal = this.horizontalDistanceTo(target);
        if (horizontal < LEAP_MIN_START_DISTANCE || horizontal > LEAP_MAX_START_DISTANCE) {
            return false;
        }
        return this.hasLineOfSight(target);
    }

    private double horizontalDistanceTo(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }

    public void startLeap() {
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }
        this.leaping = true;
        this.leapPhase = LEAP_PHASE_START;
        this.leapTick = 0;
        this.leapFlightTicks = 0;
        this.leapCooldown = LEAP_COOLDOWN;
        this.setMeleeAttacking(false);
        this.setLeapAttacking(true);
        this.attackTick = 0;
        this.getNavigation().stop();
        this.setDeltaMovement(Vec3.ZERO);
        MobUtil.instaLook(this, target);
        this.setYBodyRot(this.getYHeadRot());
        this.setYRot(this.getYHeadRot());
        this.playAttackPrepSound();
        if (!this.level().isClientSide) {
            this.level().broadcastEntityEvent(this, (byte) 7);
        } else {
            this.animateLeapStart();
        }
    }

    private void tickLeap() {
        ++this.leapTick;
        if (this.leapPhase == LEAP_PHASE_START) {
            this.setDeltaMovement(Vec3.ZERO);
            if (this.leapTick >= LEAP_START_TICK) {
                this.launchLeap();
            }
            return;
        }
        if (this.leapPhase == LEAP_PHASE_AIR) {
            if (this.leapTick > 1 && this.onGround()) {
                this.startLeapLanding();
                return;
            }
            if (this.leapTick == LEAP_AIR_ANIM_TICK) {
                if (!this.level().isClientSide) {
                    this.level().broadcastEntityEvent(this, (byte) 8);
                } else {
                    this.animateLeapAir();
                }
            }
            int remaining = this.leapFlightTicks - this.leapTick;
            if (remaining > 0) {
                this.solveLeapMotion(remaining);
            }
            return;
        }
        if (this.leapPhase == LEAP_PHASE_LAND) {
            this.setDeltaMovement(Vec3.ZERO);
            if (this.leapTick == LEAP_LAND_IMPACT_TICK) {
                this.doLeapImpact();
            }
            if (this.leapTick >= LEAP_LAND_TICK) {
                this.stopLeap();
            }
        }
    }

    private void launchLeap() {
        this.leapPhase = LEAP_PHASE_AIR;
        this.leapTick = 0;
        LivingEntity target = this.getTarget();
        double horizontal = target != null && target.isAlive() ? this.horizontalDistanceTo(target) : 0.0D;
        this.leapFlightTicks = (int) Mth.clamp(Math.round(horizontal / LEAP_CRUISE_SPEED),
                LEAP_MIN_AIRTIME, LEAP_MAX_AIRTIME);
        this.solveLeapMotion(this.leapFlightTicks);
    }

    private void solveLeapMotion(int steps) {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        double vx = 0.0D;
        double vz = 0.0D;
        if (horizontal > 1.0E-4D) {
            double reach = simulateLeapHorizontal(steps);
            if (reach > 1.0E-4D) {
                double speed = Math.min(horizontal / reach, LEAP_MAX_SPEED);
                vx = dx / horizontal * speed;
                vz = dz / horizontal * speed;
            }
        }
        double baseline = simulateLeapVertical(steps, 0.0D);
        double gain = simulateLeapVertical(steps, 1.0D) - baseline;
        double vy = 0.0D;
        if (gain > 1.0E-4D) {
            vy = Mth.clamp((target.getY() - this.getY() - baseline) / gain, -LEAP_MAX_SPEED, LEAP_MAX_SPEED);
        }
        this.setDeltaMovement(vx, vy, vz);
    }

    private static double simulateLeapHorizontal(int steps) {
        double distance = 0.0D;
        double velocity = 1.0D;
        for (int i = 0; i < steps; ++i) {
            distance += velocity;
            velocity *= LEAP_HORIZONTAL_DRAG;
        }
        return distance;
    }

    private static double simulateLeapVertical(int steps, double initial) {
        double distance = 0.0D;
        double velocity = initial;
        for (int i = 0; i < steps; ++i) {
            distance += velocity;
            velocity = (velocity - LEAP_GRAVITY) * LEAP_VERTICAL_DRAG;
        }
        return distance;
    }

    private void startLeapLanding() {
        this.leapPhase = LEAP_PHASE_LAND;
        this.leapTick = 0;
        this.setDeltaMovement(Vec3.ZERO);
        if (!this.level().isClientSide) {
            this.level().broadcastEntityEvent(this, (byte) 10);
        } else {
            this.animateLeapLand();
        }
    }

    public void stopLeap() {
        this.leaping = false;
        this.leapPhase = LEAP_PHASE_NONE;
        this.leapTick = 0;
        this.setLeapAttacking(false);
        this.setDeltaMovement(Vec3.ZERO);
    }

    private void doLeapImpact() {
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        AABB aabb = new AABB(
                x - LEAP_RADIUS, y - LEAP_VERTICAL_RANGE, z - LEAP_RADIUS,
                x + LEAP_RADIUS, y + LEAP_VERTICAL_RANGE, z + LEAP_RADIUS);
        float damage = this.getLeapDamage();
        for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, aabb)) {
            if (target != this && target.isAlive() && !MobUtil.areAllies(target, this)) {
                this.hurtLeapTarget(target, damage);
            }
        }
        this.playAttackSmashSound();
        if (this.level() instanceof ServerLevel serverLevel) {
            BlockPos blockPos = BlockPos.containing(x, y - 1.0D, z);
            BlockParticleOption option = new BlockParticleOption(ParticleTypes.BLOCK,
                    serverLevel.getBlockState(blockPos));
            for (int i = 0; i < 3; ++i) {
                ServerParticleUtil.circularParticles(serverLevel, option, x, y + 0.25D, z, 1.5F);
            }
            ColorUtil colorUtil = new ColorUtil(
                    serverLevel.getBlockState(blockPos).getMapColor(serverLevel, blockPos).col);
            serverLevel.sendParticles(
                    new com.Polarice3.Goety.client.particles.SmashParticleOption(colorUtil.red(),
                            colorUtil.green(), colorUtil.blue(), 2.5F, 20),
                    x, BlockFinder.moveDownToGround(this), z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private void hurtLeapTarget(LivingEntity target, float damage) {
        DamageSource source = this.damageSources().mobAttack(this);
        if (target.hurt(source, damage)) {
            target.setLastHurtByMob(this);
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            if (horizontal > 1.0E-4D) {
                double strength = 1.5D * this.getAttributeValue(Attributes.ATTACK_KNOCKBACK);
                target.push(dx / horizontal * strength, 0.35D, dz / horizontal * strength);
            }
        }
    }

    public static List<Entity> getTargets(Level level, LivingEntity pSource, double pRange) {
        List<Entity> list = new ArrayList<>();
        List<Entity> possibleList = level.getEntities(pSource,
                pSource.getBoundingBox().inflate(pRange, pRange, pRange));

        for (Entity hit : possibleList) {
            if (hit.isPickable() && hit != pSource && EntitySelector.NO_CREATIVE_OR_SPECTATOR
                    .and(EntitySelector.LIVING_ENTITY_STILL_ALIVE).test(hit)) {
                double distance = pSource.distanceTo(hit);
                if (distance <= pRange) {
                    list.add(hit);
                }
            }
        }
        return list;
    }

    public InteractionResult mobInteract(Player pPlayer, InteractionHand pHand) {
        ItemStack itemstack = pPlayer.getItemInHand(pHand);
        Item item = itemstack.getItem();
        if (this.getTrueOwner() != null && pPlayer == this.getTrueOwner()) {
            if (!this.level().isClientSide) {
                if (this.validFood(itemstack)) {
                    if (this.canHaveMoreFood() && this.getInventory().canAddItem(itemstack)) {
                        this.getInventory().addItem(itemstack.copyWithCount(1));
                        if (!pPlayer.getAbilities().instabuild) {
                            itemstack.shrink(1);
                        }
                        this.playSound(SoundEvents.ITEM_PICKUP, 1.0F, 1.0F);
                        if (this.level() instanceof ServerLevel serverLevel) {
                            for (int i = 0; i < 7; ++i) {
                                double d0 = this.random.nextGaussian() * 0.02D;
                                double d1 = this.random.nextGaussian() * 0.02D;
                                double d2 = this.random.nextGaussian() * 0.02D;
                                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0D),
                                        this.getRandomY() + 0.5D, this.getRandomZ(1.0D), 0, d0, d1, d2, 0.5F);
                            }
                        }
                        return InteractionResult.SUCCESS;
                    }
                }
                if (item == ModItems.PALE_STEEL_INGOT.get() && this.getTarget() == null
                        && this.hurtTime <= 0) {
                    if (!this.hasShield() || this.isShieldHidden()) {
                        if (!pPlayer.getAbilities().instabuild) {
                            itemstack.shrink(1);
                        }
                        this.setShield(true);
                        this.setShieldHealth(this.getShieldCapacity());
                        this.setShieldHidden(false);
                        this.shieldRegenTimer = 0;
                        this.level().broadcastEntityEvent(this, (byte) 6);
                        this.playSound(SoundEvents.ARMOR_EQUIP_GENERIC, 1.0F, 1.0F);
                        return InteractionResult.SUCCESS;
                    }
                }
            }
        }

        if (this.getTrueOwner() != null && pPlayer == this.getTrueOwner()) {
            if (this.canBeLeader()
                    && !this.getLeaderBannerInstance().isEmpty()
                    && com.Polarice3.Goety.utils.ItemHelper.sameBanner(itemstack, this.getBannerPatternInstance())
                    && !ItemStack.matches(this.getItemBySlot(EquipmentSlot.HEAD), this.getLeaderBannerInstance())) {
                ItemStack helmet = this.getItemBySlot(EquipmentSlot.HEAD);
                this.playSound(SoundEvents.ARMOR_EQUIP_GENERIC, 1.0F, 1.0F);
                this.playSound(this.getCelebrateSound(), 1.0F, this.getVoicePitch());
                this.dropEquipment(EquipmentSlot.HEAD, helmet);
                this.setItemSlot(EquipmentSlot.HEAD, this.getLeaderBannerInstance());
                this.setGuaranteedDrop(EquipmentSlot.HEAD);
                if (!pPlayer.getAbilities().instabuild) {
                    itemstack.shrink(1);
                }
                for (int i = 0; i < 7; ++i) {
                    double d0 = this.random.nextGaussian() * 0.02D;
                    double d1 = this.random.nextGaussian() * 0.02D;
                    double d2 = this.random.nextGaussian() * 0.02D;
                    this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0D),
                            this.getRandomY() + 0.5D, this.getRandomZ(1.0D), d0, d1, d2);
                }
                return InteractionResult.SUCCESS;
            }
        }

        return super.mobInteract(pPlayer, pHand);
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(HAS_SHIELD, true);
        this.entityData.define(SHIELD_HIDDEN, false);
        this.entityData.define(DATA_FLAGS_ID, (byte) 0);
    }

    @Override
    public boolean canBeLeader() {
        return false;
    }

    @Override
    public SoundEvent getCelebrateSound() {
        return SoundEvents.VINDICATOR_CELEBRATE;
    }

    class LeapSlamGoal extends Goal {
        public LeapSlamGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return SoulBoundRoyalguardServant.this.canStartLeap();
        }

        @Override
        public boolean canContinueToUse() {
            return SoulBoundRoyalguardServant.this.leaping;
        }

        @Override
        public void start() {
            SoulBoundRoyalguardServant.this.startLeap();
        }

        @Override
        public void stop() {
            SoulBoundRoyalguardServant.this.stopLeap();
        }

        @Override
        public void tick() {
            if (!SoulBoundRoyalguardServant.this.leaping) {
                return;
            }
            LivingEntity target = SoulBoundRoyalguardServant.this.getTarget();
            if (target != null) {
                MobUtil.instaLook(SoulBoundRoyalguardServant.this, target);
                SoulBoundRoyalguardServant.this.setYBodyRot(SoulBoundRoyalguardServant.this.getYHeadRot());
                SoulBoundRoyalguardServant.this.setYRot(SoulBoundRoyalguardServant.this.getYHeadRot());
            }
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
    }

    class RoyalguardAttackGoal extends MeleeAttackGoal {
        private int delayCounter;
        private static final float SPEED = 1.0F;

        public RoyalguardAttackGoal() {
            super(SoulBoundRoyalguardServant.this, SPEED, true);
        }

        @Override
        public boolean canUse() {
            if (SoulBoundRoyalguardServant.this.isStaying()
                    || SoulBoundRoyalguardServant.this.leaping) {
                return false;
            }
            boolean hasTarget = SoulBoundRoyalguardServant.this.getTarget() != null;
            boolean isTargetAlive = hasTarget && SoulBoundRoyalguardServant.this.getTarget().isAlive();
            return hasTarget && isTargetAlive;
        }

        @Override
        public void start() {
            SoulBoundRoyalguardServant.this.setAggressive(true);
            this.delayCounter = 0;
        }

        @Override
        public void stop() {
            SoulBoundRoyalguardServant.this.getNavigation().stop();
            if (SoulBoundRoyalguardServant.this.getTarget() == null) {
                SoulBoundRoyalguardServant.this.setAggressive(false);
            }
        }

        @Override
        public void tick() {
            LivingEntity livingentity = SoulBoundRoyalguardServant.this.getTarget();
            if (livingentity == null || SoulBoundRoyalguardServant.this.leaping) {
                return;
            }

            SoulBoundRoyalguardServant.this.lookControl.setLookAt(livingentity, 30.0F, 30.0F);
            double d0 = SoulBoundRoyalguardServant.this.distanceToSqr(livingentity.getX(), livingentity.getY(),
                    livingentity.getZ());

            if (--this.delayCounter <= 0 && !SoulBoundRoyalguardServant.this.targetClose(livingentity, d0)) {
                this.delayCounter = 10;
                SoulBoundRoyalguardServant.this.getNavigation().moveTo(livingentity, SPEED);
            }

            this.checkAndPerformAttack(livingentity,
                    SoulBoundRoyalguardServant.this.distanceToSqr(livingentity.getX(),
                            livingentity.getBoundingBox().minY, livingentity.getZ()));
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity enemy, double distToEnemySqr) {
            if (SoulBoundRoyalguardServant.this.targetClose(enemy, distToEnemySqr)) {
                if (!SoulBoundRoyalguardServant.this.isMeleeAttacking()) {
                    SoulBoundRoyalguardServant.this.setMeleeAttacking(true);
                }
            }
        }
    }

    class MeleeGoal extends Goal {
        public MeleeGoal() {
            this.setFlags(EnumSet.of(Flag.LOOK, Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            boolean hasTarget = SoulBoundRoyalguardServant.this.getTarget() != null;
            boolean isAttacking = SoulBoundRoyalguardServant.this.isMeleeAttacking();
            return hasTarget && isAttacking && !SoulBoundRoyalguardServant.this.isLeapAttacking();
        }

        @Override
        public boolean canContinueToUse() {
            return SoulBoundRoyalguardServant.this.attackTick < com.Polarice3.Goety.utils.MathHelper
                    .secondsToTicks(1.42F);
        }

        @Override
        public void start() {
            SoulBoundRoyalguardServant.this.setMeleeAttacking(true);
            SoulBoundRoyalguardServant.this.level().broadcastEntityEvent(SoulBoundRoyalguardServant.this, (byte) 4);
        }

        @Override
        public void stop() {
            SoulBoundRoyalguardServant.this.setMeleeAttacking(false);
        }

        @Override
        public void tick() {
            if (SoulBoundRoyalguardServant.this.getTarget() != null) {
                LivingEntity livingentity = SoulBoundRoyalguardServant.this.getTarget();
                MobUtil.instaLook(SoulBoundRoyalguardServant.this, livingentity);
            }

            if (SoulBoundRoyalguardServant.this.attackTick == 1) {
                SoulBoundRoyalguardServant.this.playAttackPrepSound();
            }
            if (SoulBoundRoyalguardServant.this.attackTick == 9) {
                SoulBoundRoyalguardServant.this.playAttackSmashSound();
            }
            if (SoulBoundRoyalguardServant.this.attackTick == 14) {
                double x = SoulBoundRoyalguardServant.this.getX()
                        + SoulBoundRoyalguardServant.this.getHorizontalLookAngle().x * 2;
                double y = SoulBoundRoyalguardServant.this.getY();
                double z = SoulBoundRoyalguardServant.this.getZ()
                        + SoulBoundRoyalguardServant.this.getHorizontalLookAngle().z * 2;
                this.attack(x, y, z);
                this.attackVisual(x, y, z);
            }
        }

        private void attack(double x, double y, double z) {
            AABB aabb = MobUtil.makeAttackRange(x, y, z, 3.0D, 3.0D, 3.0D);
            AABB boundingBox = SoulBoundRoyalguardServant.this.getBoundingBox();
            for (LivingEntity target : SoulBoundRoyalguardServant.this.level()
                    .getEntitiesOfClass(LivingEntity.class, aabb.minmax(boundingBox))) {
                if (target == SoulBoundRoyalguardServant.this) {
                    continue;
                }
                AABB box = target.getBoundingBox();
                if (!box.intersects(aabb) && !box.intersects(boundingBox)) {
                    continue;
                }
                if (SoulBoundRoyalguardServant.this.getTarget() != target) {
                    if (!(target instanceof Mob mob1 && mob1.getTarget() == SoulBoundRoyalguardServant.this)
                            && MobUtil.areAllies(SoulBoundRoyalguardServant.this, target)) {
                        continue;
                    }
                }
                SoulBoundRoyalguardServant.this.doHurtTarget(target);
            }
        }

        private void attackVisual(double x, double y, double z) {
            if (!(SoulBoundRoyalguardServant.this.level() instanceof ServerLevel serverLevel)) {
                return;
            }
            double groundY = BlockFinder.findGroundY(serverLevel, x, y, z);
            BlockPos blockPos = BlockPos.containing(x, groundY - 1.0D, z);
            BlockParticleOption option = new BlockParticleOption(ParticleTypes.BLOCK,
                    serverLevel.getBlockState(blockPos));
            for (int i = 0; i < 2; ++i) {
                ServerParticleUtil.circularParticles(serverLevel, option, x, groundY + 0.25D, z, 1.5F);
            }
            ColorUtil colorUtil = new ColorUtil(
                    serverLevel.getBlockState(blockPos).getMapColor(serverLevel, blockPos).col);
            serverLevel.sendParticles(
                    new com.Polarice3.Goety.client.particles.SmashParticleOption(colorUtil.red(),
                            colorUtil.green(), colorUtil.blue(), 1.5F, 10),
                    x, groundY, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
    }
}
