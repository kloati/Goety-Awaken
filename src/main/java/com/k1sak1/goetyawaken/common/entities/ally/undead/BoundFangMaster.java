package com.k1sak1.goetyawaken.common.entities.ally.undead;

import com.Polarice3.Goety.common.entities.ally.undead.bound.AbstractBoundIllager;
import com.Polarice3.Goety.common.entities.projectiles.FlyingItem;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.common.entities.ai.fangmaster.BoundFangMasterMoveGoal;
import com.k1sak1.goetyawaken.common.entities.ai.fangmaster.FangMasterCastGoal;
import com.k1sak1.goetyawaken.common.entities.ai.fangmaster.FangMasterCaster;
import com.k1sak1.goetyawaken.common.entities.ai.fangmaster.FangMasterSpell;
import com.k1sak1.goetyawaken.common.entities.ai.fangmaster.IFangMaster;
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
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;

public class BoundFangMaster extends AbstractBoundIllager implements IFangMaster {

    private static final EntityDataAccessor<Integer> DATA_SPELL = SynchedEntityData.defineId(BoundFangMaster.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_CASTING = SynchedEntityData.defineId(BoundFangMaster.class,
            EntityDataSerializers.BOOLEAN);

    private final FangMasterCaster caster = new FangMasterCaster(this);
    private final AnimationState modelState = new AnimationState();
    private final AnimationState idleState = new AnimationState();
    private final AnimationState castState = new AnimationState();
    private final AnimationState cheerState = new AnimationState();

    public BoundFangMaster(EntityType<? extends AbstractBoundIllager> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, AttributesConfig.FangMasterHealth.get())
                .add(Attributes.ARMOR, AttributesConfig.FangMasterArmor.get())
                .add(Attributes.ARMOR_TOUGHNESS, AttributesConfig.FangMasterArmorToughness.get())
                .add(Attributes.ATTACK_DAMAGE, AttributesConfig.FangMasterAttackDamage.get())
                .add(Attributes.FOLLOW_RANGE, AttributesConfig.FangMasterFollowRange.get())
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FLYING_SPEED, 0.15D)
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
        super.registerGoals();
        this.goalSelector.addGoal(1, new FangMasterCastGoal(this));
        this.goalSelector.addGoal(6, new BoundFangMasterMoveGoal(this));
    }

    @Override
    public void miscGoal() {
        this.goalSelector.addGoal(8, new RaiderWanderGoal<>(this, 0.6D));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.tickFangMasterAnimations();
            for (int i = 0; i < 2; ++i) {
                this.level().addParticle(ParticleTypes.CLOUD, this.getRandomX(0.5D), this.getY() + 0.5D,
                        this.getRandomZ(0.5D), (0.5D - this.random.nextDouble()) * 0.15D, 0.01F,
                        (0.5D - this.random.nextDouble()) * 0.15D);
            }
            return;
        }
        this.caster.tick();
    }

    @Override
    public boolean isCastingSpell() {
        return this.isCasting();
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
        if (this.isDeadOrDying() && !this.canRevive(cause) && !this.level().isClientSide) {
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
        return 0.45F;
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
