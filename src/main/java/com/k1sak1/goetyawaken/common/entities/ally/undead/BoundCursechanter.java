package com.k1sak1.goetyawaken.common.entities.ally.undead;

import com.Polarice3.Goety.common.entities.ally.undead.bound.AbstractBoundIllager;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.common.entities.ai.cursechanter.CursechanterBuffGoal;
import com.k1sak1.goetyawaken.common.entities.ai.cursechanter.CursechanterCurseGoal;
import com.k1sak1.goetyawaken.common.entities.ai.cursechanter.CursechanterKiteGoal;
import com.k1sak1.goetyawaken.common.entities.ai.cursechanter.CursechanterMeleeGoal;
import com.k1sak1.goetyawaken.common.entities.ai.cursechanter.CursechanterRangedGoal;
import com.k1sak1.goetyawaken.common.entities.ai.cursechanter.ICursechanter;
import com.k1sak1.goetyawaken.config.AttributesConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BoundCursechanter extends AbstractBoundIllager implements ICursechanter {

    private static final EntityDataAccessor<Integer> ANIM_STATE = SynchedEntityData.defineId(BoundCursechanter.class,
            EntityDataSerializers.INT);

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState rangeAttackAnimationState = new AnimationState();
    public final AnimationState celebrateAnimationState = new AnimationState();
    public final AnimationState castEnchantAnimationState = new AnimationState();
    public final AnimationState castCurseAnimationState = new AnimationState();

    private final List<UUID> buffedTargets = new ArrayList<>();
    private int enchantCool;
    private int curseCool;
    private int rangedCool;

    public BoundCursechanter(EntityType<? extends AbstractBoundIllager> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, AttributesConfig.CursechanterHealth.get())
                .add(Attributes.ARMOR, AttributesConfig.CursechanterArmor.get())
                .add(Attributes.ARMOR_TOUGHNESS, AttributesConfig.CursechanterArmorToughness.get())
                .add(Attributes.ATTACK_DAMAGE, AttributesConfig.CursechanterAttackDamage.get())
                .add(Attributes.FOLLOW_RANGE, AttributesConfig.CursechanterFollowRange.get())
                .add(Attributes.MOVEMENT_SPEED, ICursechanter.MOVEMENT_SPEED)
                .add(Attributes.FLYING_SPEED, 0.15D);
    }

    @Override
    public void setConfigurableAttributes() {
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH),
                AttributesConfig.CursechanterHealth.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR), AttributesConfig.CursechanterArmor.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR_TOUGHNESS),
                AttributesConfig.CursechanterArmorToughness.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ATTACK_DAMAGE),
                AttributesConfig.CursechanterAttackDamage.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.FOLLOW_RANGE),
                AttributesConfig.CursechanterFollowRange.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MOVEMENT_SPEED),
                ICursechanter.MOVEMENT_SPEED);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new CursechanterBuffGoal<>(this));
        this.goalSelector.addGoal(1, new CursechanterCurseGoal<>(this));
        this.goalSelector.addGoal(2, new CursechanterMeleeGoal<>(this));
        this.goalSelector.addGoal(3, new CursechanterRangedGoal<>(this));
        this.goalSelector.addGoal(4, new CursechanterKiteGoal<>(this));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ANIM_STATE, ANIMATION_IDLE);
    }

    @Override
    public void setCasting(boolean casting) {
        this.setIsCastingSpell(casting
                ? AbstractBoundIllager.BoundSpell.CLOUDLESS
                : AbstractBoundIllager.BoundSpell.NONE);
    }

    @Override
    public boolean isCasting() {
        return this.isCastingSpell();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        this.handleAnimationUpdate(key);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("EnchantCooldown", this.enchantCool);
        compound.putInt("CurseCooldown", this.curseCool);
        compound.putInt("RangedCooldown", this.rangedCool);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("EnchantCooldown")) {
            this.enchantCool = compound.getInt("EnchantCooldown");
        }
        if (compound.contains("CurseCooldown")) {
            this.curseCool = compound.getInt("CurseCooldown");
        }
        if (compound.contains("RangedCooldown")) {
            this.rangedCool = compound.getInt("RangedCooldown");
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            for (int i = 0; i < 2; ++i) {
                this.level().addParticle(ParticleTypes.CLOUD, this.getRandomX(0.5D), this.getY() + 0.5D,
                        this.getRandomZ(0.5D), (0.5D - this.random.nextDouble()) * 0.15D, 0.01F,
                        (0.5D - this.random.nextDouble()) * 0.15D);
            }
        }
        this.cursechanterTick();
        if (this.level().isClientSide) {
            this.clientAnimationTick();
        } else {
            this.serverAnimationTick();
        }
    }

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType reason, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.TAGLOCK_KIT.get()));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        return super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
    }

    @Override
    public EntityDataAccessor<Integer> getAnimationDataAccessor() {
        return ANIM_STATE;
    }

    @Override
    public AnimationState getIdleAnimationState() {
        return this.idleAnimationState;
    }

    @Override
    public AnimationState getAttackAnimationState() {
        return this.attackAnimationState;
    }

    @Override
    public AnimationState getRangeAttackAnimationState() {
        return this.rangeAttackAnimationState;
    }

    @Override
    public AnimationState getCelebrateAnimationState() {
        return this.celebrateAnimationState;
    }

    @Override
    public AnimationState getCastEnchantAnimationState() {
        return this.castEnchantAnimationState;
    }

    @Override
    public AnimationState getCastCurseAnimationState() {
        return this.castCurseAnimationState;
    }

    @Override
    public List<UUID> getBuffedTargets() {
        return this.buffedTargets;
    }

    @Override
    public int getEnchantCool() {
        return this.enchantCool;
    }

    @Override
    public void setEnchantCool(int cool) {
        this.enchantCool = cool;
    }

    @Override
    public int getCurseCool() {
        return this.curseCool;
    }

    @Override
    public void setCurseCool(int cool) {
        this.curseCool = cool;
    }

    @Override
    public int getRangedCool() {
        return this.rangedCool;
    }

    @Override
    public void setRangedCool(int cool) {
        this.rangedCool = cool;
    }

    @Override
    public boolean isAlliedTarget(LivingEntity entity) {
        return entity != this && MobUtil.areAllies(this, entity);
    }

    @Override
    public Mob cursechanter() {
        return this;
    }

    @Override
    public float getVoicePitch() {
        return 0.45F;
    }

    @Override
    public boolean canPickUpLoot() {
        return false;
    }

    @Override
    public boolean canBeLeader() {
        return false;
    }

    @Override
    public int xpReward() {
        return 10;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return com.Polarice3.Goety.init.ModSounds.SORCERER_AMBIENT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return com.Polarice3.Goety.init.ModSounds.SORCERER_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return com.Polarice3.Goety.init.ModSounds.SORCERER_HURT.get();
    }

    @Override
    protected SoundEvent getCastingSoundEvent() {
        return com.Polarice3.Goety.init.ModSounds.CAST_SPELL.get();
    }

    @Override
    public SoundEvent getCelebrateSound() {
        return com.Polarice3.Goety.init.ModSounds.SORCERER_AMBIENT.get();
    }
}
