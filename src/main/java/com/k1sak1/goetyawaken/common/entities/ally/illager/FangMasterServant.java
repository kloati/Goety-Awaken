package com.k1sak1.goetyawaken.common.entities.ally.illager;

import com.Polarice3.Goety.api.entities.ICustomAttributes;
import com.Polarice3.Goety.common.entities.ally.illager.SpellcasterIllagerServant;
import com.Polarice3.Goety.common.entities.projectiles.FlyingItem;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.common.entities.ai.fangmaster.FangMasterCastGoal;
import com.k1sak1.goetyawaken.common.entities.ai.fangmaster.FangMasterCaster;
import com.k1sak1.goetyawaken.common.entities.ai.fangmaster.FangMasterMoveGoal;
import com.k1sak1.goetyawaken.common.entities.ai.fangmaster.FangMasterSpell;
import com.k1sak1.goetyawaken.common.entities.ai.fangmaster.IFangMaster;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.items.ModItems;
import com.k1sak1.goetyawaken.config.AttributesConfig;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;

public class FangMasterServant extends SpellcasterIllagerServant implements ICustomAttributes, IFangMaster {

    private static final EntityDataAccessor<Integer> DATA_SPELL = SynchedEntityData.defineId(FangMasterServant.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_CASTING = SynchedEntityData.defineId(
            FangMasterServant.class, EntityDataSerializers.BOOLEAN);

    private final FangMasterCaster caster = new FangMasterCaster(this);
    private final AnimationState modelState = new AnimationState();
    private final AnimationState idleState = new AnimationState();
    private final AnimationState castState = new AnimationState();
    private final AnimationState cheerState = new AnimationState();

    public FangMasterServant(EntityType<? extends FangMasterServant> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, AttributesConfig.FangMasterHealth.get())
                .add(Attributes.ARMOR, AttributesConfig.FangMasterArmor.get())
                .add(Attributes.ARMOR_TOUGHNESS, AttributesConfig.FangMasterArmorToughness.get())
                .add(Attributes.ATTACK_DAMAGE, AttributesConfig.FangMasterAttackDamage.get())
                .add(Attributes.FOLLOW_RANGE, AttributesConfig.FangMasterFollowRange.get())
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D);
    }

    @Override
    public void setConfigurableAttributes() {
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH), AttributesConfig.FangMasterHealth.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR), AttributesConfig.FangMasterArmor.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR_TOUGHNESS),
                AttributesConfig.FangMasterArmorToughness.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ATTACK_DAMAGE),
                AttributesConfig.FangMasterAttackDamage.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.FOLLOW_RANGE),
                AttributesConfig.FangMasterFollowRange.get());
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_SPELL, 0);
        this.entityData.define(DATA_CASTING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FangMasterCastGoal(this));
        super.registerGoals();
        this.goalSelector.addGoal(6, new FangMasterMoveGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.tickFangMasterAnimations();
            return;
        }
        this.caster.tick();
    }

    @Override
    public boolean isCastingSpell() {
        return super.isCastingSpell() || this.isCasting();
    }

    @Override
    public boolean canHaveWeapon() {
        return true;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType reason, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag tag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, tag);
        this.setConfigurableAttributes();
        this.setHealth(this.getMaxHealth());
        RandomSource random = level.getRandom();
        this.populateDefaultEquipmentSlots(random, difficulty);
        this.populateDefaultEquipmentEnchantments(random, difficulty);
        return data;
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        super.populateDefaultEquipmentSlots(random, difficulty);
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.caster.addAdditionalSaveData(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.caster.readAdditionalSaveData(tag);
        this.setConfigurableAttributes();
    }

    @Override
    public void die(DamageSource cause) {
        super.die(cause);
        if (this.isDeadOrDying() && !this.canRevive(cause) && !this.level().isClientSide
                && !this.isRemoved()) {
            ItemStack essence = new ItemStack(ModItems.FANG_ESSENCE.get());
            if (this.getTrueOwner() != null) {
                FlyingItem flyingItem = new FlyingItem(
                        com.Polarice3.Goety.common.entities.ModEntityType.FLYING_ITEM.get(),
                        this.level(), this.getX(), this.getY() + 1.0D, this.getZ());
                flyingItem.setOwner(this.getTrueOwner());
                flyingItem.setItem(essence);
                flyingItem.setParticle(ParticleTypes.SOUL);
                flyingItem.setSecondsCool(30);
                this.level().addFreshEntity(flyingItem);
            } else {
                ItemEntity itemEntity = this.spawnAtLocation(essence);
                if (itemEntity != null) {
                    itemEntity.setExtendedLifetime();
                }
            }
        }
    }

    @Override
    public EntityType<? extends Mob> getNecroConvert() {
        return ModEntityType.BOUND_FANG_MASTER.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.VIZIER_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.VIZIER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.VIZIER_DEATH.get();
    }

    @Override
    public SoundEvent getCelebrateSound() {
        return ModSounds.VIZIER_CELEBRATE.get();
    }

    @Override
    protected SoundEvent getCastingSoundEvent() {
        return SoundEvents.EVOKER_CAST_SPELL;
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 0.8F;
    }

    @Override
    public Mob fangMasterMob() {
        return this;
    }

    @Override
    public FangMasterCaster fangMasterCaster() {
        return this.caster;
    }

    @Override
    public boolean isCasting() {
        return this.level().isClientSide ? this.entityData.get(DATA_CASTING) : this.caster.isCasting();
    }

    @Override
    public boolean fangMasterIsCelebrating() {
        return this.isCelebrating();
    }

    @Override
    public void fangMasterSetCasting(boolean casting) {
        this.entityData.set(DATA_CASTING, casting);
    }

    @Override
    public FangMasterSpell fangMasterActiveSpell() {
        return FangMasterSpell.byId(this.entityData.get(DATA_SPELL));
    }

    @Override
    public void fangMasterSetActiveSpell(FangMasterSpell spell) {
        this.entityData.set(DATA_SPELL, spell.id);
    }

    @Override
    public AnimationState fangMasterModelState() {
        return this.modelState;
    }

    @Override
    public AnimationState fangMasterIdleState() {
        return this.idleState;
    }

    @Override
    public AnimationState fangMasterCastState() {
        return this.castState;
    }

    @Override
    public AnimationState fangMasterCheerState() {
        return this.cheerState;
    }
}
