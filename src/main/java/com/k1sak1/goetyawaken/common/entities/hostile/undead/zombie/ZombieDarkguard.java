package com.k1sak1.goetyawaken.common.entities.hostile.undead.zombie;

import com.Polarice3.Goety.api.entities.IShielded;
import com.Polarice3.Goety.common.entities.ai.ShieldedMeleeGoal;
import com.Polarice3.Goety.common.entities.ai.ShieldedPreMeleeGoal;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.BlackguardServant;
import com.Polarice3.Goety.config.AttributesConfig;
import com.Polarice3.Goety.init.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveThroughVillageGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class ZombieDarkguard extends Zombie implements IShielded {
    private static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(ZombieDarkguard.class,
            EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> HAS_SHIELD = SynchedEntityData.defineId(ZombieDarkguard.class,
            EntityDataSerializers.BOOLEAN);
    public int attackTick;
    public int shieldHealth;
    public AnimationState idleAnimationState = new AnimationState();
    public AnimationState standAnimationState = new AnimationState();
    public AnimationState attackAnimationState = new AnimationState();

    public ZombieDarkguard(EntityType<? extends Zombie> type, Level worldIn) {
        super(type, worldIn);
        this.shieldHealth = AttributesConfig.BlackguardServantShield.get();
    }

    @Override
    protected void registerGoals() {
        this.attackGoal();
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
        this.addBehaviourGoals();
    }

    @Override
    protected void addBehaviourGoals() {
        this.goalSelector.addGoal(6, new MoveThroughVillageGoal(this, 1.0D, true, 4, this::canBreakDoors));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.targetSelector.addGoal(1, (new HurtByTargetGoal(this)).setAlertOthers(ZombifiedPiglin.class));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
        this.targetSelector.addGoal(5,
                new NearestAttackableTargetGoal<>(this, Turtle.class, 10, true, false, Turtle.BABY_ON_LAND_SELECTOR));
    }

    protected void attackGoal() {
        this.goalSelector.addGoal(1, new ShieldedMeleeGoal(this) {
            @Override
            public void playPreAttack() {
                ZombieDarkguard.this.playSound(ModSounds.BLACKGUARD_PRE_ATTACK.get(),
                        ZombieDarkguard.this.getSoundVolume() + 1.0F, ZombieDarkguard.this.getVoicePitch());
            }

            @Override
            public void playSmash() {
                ZombieDarkguard.this.playSound(ModSounds.BLACKGUARD_SMASH.get(),
                        ZombieDarkguard.this.getSoundVolume() + 1.0F, ZombieDarkguard.this.getVoicePitch());
            }
        });
        this.goalSelector.addGoal(4, new ShieldedPreMeleeGoal(this));
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, AttributesConfig.BlackguardServantHealth.get())
                .add(Attributes.FOLLOW_RANGE, 35.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.23F)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0F)
                .add(Attributes.ATTACK_DAMAGE, AttributesConfig.BlackguardServantDamage.get())
                .add(Attributes.ATTACK_KNOCKBACK, 1.5D)
                .add(Attributes.ARMOR, AttributesConfig.BlackguardServantArmor.get())
                .add(Attributes.ARMOR_TOUGHNESS, AttributesConfig.BlackguardServantToughness.get());
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(HAS_SHIELD, true);
        this.entityData.define(DATA_FLAGS_ID, (byte) 0);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        this.readShieldedData(pCompound);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        this.addShieldedData(pCompound);
    }

    @Override
    public boolean hasShield() {
        return this.entityData.get(HAS_SHIELD);
    }

    @Override
    public void setShield(boolean shield) {
        this.entityData.set(HAS_SHIELD, shield);
    }

    @Override
    public int getShieldHealth() {
        return this.shieldHealth;
    }

    @Override
    public void setShieldHealth(int shieldHealth) {
        this.shieldHealth = shieldHealth;
    }

    @Override
    public int getMaxShieldHealth() {
        return AttributesConfig.BlackguardServantShield.get();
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

    @Override
    public boolean isMeleeAttacking() {
        return this.getFlag(1);
    }

    @Override
    public void setMeleeAttacking(boolean attacking) {
        this.setFlags(1, attacking);
        this.attackTick = 0;
        this.level().broadcastEntityEvent(this, (byte) 5);
    }

    @Override
    public int getAttackTick() {
        return this.attackTick;
    }

    @Override
    public void setAttackTick(int tick) {
        this.attackTick = tick;
    }

    public List<AnimationState> getAnimations() {
        List<AnimationState> animationStates = new ArrayList<>();
        animationStates.add(this.idleAnimationState);
        animationStates.add(this.standAnimationState);
        animationStates.add(this.attackAnimationState);
        return animationStates;
    }

    public void stopAllAnimations() {
        for (AnimationState animationState : this.getAnimations()) {
            animationState.stop();
        }
    }

    @Override
    public void animateAttack() {
        this.stopAllAnimations();
        this.attackAnimationState.start(this.tickCount);
    }

    public boolean isStaying() {
        return false;
    }

    public boolean isMoving() {
        return this.getDeltaMovement().lengthSqr() > 0.01D;
    }

    @Override
    protected SoundEvent getStepSound() {
        return ModSounds.BLACKGUARD_STEP.get();
    }

    @Override
    protected void playHurtSound(DamageSource source) {
        SoundEvent soundevent = this.getHurtSound(source);
        if (soundevent != null) {
            this.playSound(soundevent, 0.8F, this.getRandom().nextBoolean() ? 0.9F : 0.8F);
        }
        this.ambientSoundTime = -this.getAmbientSoundInterval();
        this.playSound(ModSounds.DOUBLE_AXE_IMPACT_SHING.get(), 0.4F,
                (float) this.getRandom().nextIntBetweenInclusive(5, 7) * 0.1F);
        this.playSound(ModSounds.DIRT_SHATTER_THREE.get(),
                0.2F * (float) this.getRandom().nextIntBetweenInclusive(7, 10) * 0.1F,
                (float) this.getRandom().nextIntBetweenInclusive(7, 10) * 0.1F);
        this.playSound(ModSounds.HAMMER_SHIMMER_IMPACT_FOUR.get(),
                0.32000002F * (float) this.getRandom().nextIntBetweenInclusive(5, 10) * 0.1F,
                (float) this.getRandom().nextIntBetweenInclusive(5, 7) * 0.1F);
        this.playSound(ModSounds.PLATE.get(), this.getSoundVolume(), this.getVoicePitch());
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    protected boolean isSunSensitive() {
        return false;
    }

    @Override
    protected boolean convertsInWater() {
        return false;
    }

    @Override
    public void setBaby(boolean pChildZombie) {
    }

    @Override
    public boolean isBaby() {
        return false;
    }

    public void reassessWeaponGoal() {
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return this.hurtShielded(source, amount, () -> super.hurt(source, amount));
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide && source.getDirectEntity() != null
                && source.getDirectEntity().getType().toString().contains("necro_bolt")) {
            if (source.getEntity() instanceof Player player) {
                this.convertToServant(player);
            }
        }
        this.playSound(ModSounds.DOUBLE_AXE_IMPACT_SHING.get(),
                0.75F * (float) this.getRandom().nextIntBetweenInclusive(5, 10) * 0.1F,
                (this.getRandom().nextBoolean() ? 0.65F : 0.6F)
                        * (float) this.getRandom().nextIntBetweenInclusive(5, 7) * 0.1F);
        this.playSound(ModSounds.DIRT_SHATTER_THREE.get(),
                0.375F * (float) this.getRandom().nextIntBetweenInclusive(7, 10) * 0.1F,
                (this.getRandom().nextBoolean() ? 0.65F : 0.6F)
                        * (float) this.getRandom().nextIntBetweenInclusive(7, 10) * 0.1F);
        this.playSound(ModSounds.HAMMER_SHIMMER_IMPACT_FOUR.get(),
                0.6F * (float) this.getRandom().nextIntBetweenInclusive(5, 10) * 0.1F,
                (this.getRandom().nextBoolean() ? 0.65F : 0.6F)
                        * (float) this.getRandom().nextIntBetweenInclusive(5, 7) * 0.1F);
        this.playSound(ModSounds.PLATE_DROP.get(), this.getSoundVolume(), this.getVoicePitch());
        super.die(source);
    }

    @Override
    public void knockback(double p_147241_, double p_147242_, double p_147243_) {
        if (!this.hasShield()) {
            super.knockback(p_147241_, p_147242_, p_147243_);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide && this.isAlive()) {
            this.idleAnimationState.animateWhen(!this.isMeleeAttacking() && !this.isStaying() && !this.isMoving(),
                    this.tickCount);
            this.standAnimationState.animateWhen(!this.isMeleeAttacking() && this.isStaying() && !this.isMoving(),
                    this.tickCount);
            if (!this.isMeleeAttacking()) {
                this.attackAnimationState.stop();
            }
        }

        if (this.isMeleeAttacking()) {
            ++this.attackTick;
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id != 4 && id != 5 && id != 6) {
            super.handleEntityEvent(id);
        } else {
            this.handleShieldedEvent(id);
        }
    }

    @Override
    public int getExperienceReward() {
        return 20;
    }

    private boolean convertToServant(Player player) {
        if (this.level() instanceof ServerLevel serverLevel) {
            BlackguardServant servant = (BlackguardServant) this
                    .convertTo(com.Polarice3.Goety.common.entities.ModEntityType.BLACKGUARD_SERVANT.get(), true);
            if (servant != null) {
                servant.setTrueOwner(player);
                if (this.getTarget() != null) {
                    servant.setTarget(this.getTarget());
                }
                for (EquipmentSlot slot : EquipmentSlot.values()) {
                    ItemStack stack = this.getItemBySlot(slot);
                    if (!stack.isEmpty()) {
                        servant.setItemSlot(slot, stack.copy());
                    }
                }
                servant.finalizeSpawn(serverLevel, this.level().getCurrentDifficultyAt(servant.blockPosition()),
                        MobSpawnType.CONVERSION, null, null);
                if (!servant.isSilent()) {
                    servant.level().levelEvent(null, 1026, servant.blockPosition(), 0);
                }
                net.minecraftforge.event.ForgeEventFactory.onLivingConvert(this, servant);
                return true;
            }
        }
        return false;
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource randomSource, DifficultyInstance difficulty) {
    }
}
