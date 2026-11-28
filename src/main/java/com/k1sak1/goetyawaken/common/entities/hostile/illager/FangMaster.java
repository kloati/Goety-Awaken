package com.k1sak1.goetyawaken.common.entities.hostile.illager;

import com.Polarice3.Goety.api.entities.ICustomAttributes;
import com.Polarice3.Goety.common.entities.hostile.illagers.HuntingIllagerEntity;
import com.Polarice3.Goety.common.network.ModServerBossInfo;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.MiscCapHelper;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.common.entities.ai.fangmaster.FangMasterCastGoal;
import com.k1sak1.goetyawaken.common.entities.ai.fangmaster.FangMasterCaster;
import com.k1sak1.goetyawaken.common.entities.ai.fangmaster.FangMasterMoveGoal;
import com.k1sak1.goetyawaken.common.entities.ai.fangmaster.FangMasterSpell;
import com.k1sak1.goetyawaken.common.entities.ai.fangmaster.IFangMaster;
import com.k1sak1.goetyawaken.common.network.server.SBossBarPacket;
import com.k1sak1.goetyawaken.config.AttributesConfig;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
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
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

public class FangMaster extends HuntingIllagerEntity implements ICustomAttributes, IFangMaster {

    private static final EntityDataAccessor<Integer> DATA_SPELL = SynchedEntityData.defineId(FangMaster.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_CASTING = SynchedEntityData.defineId(FangMaster.class,
            EntityDataSerializers.BOOLEAN);

    private final ModServerBossInfo bossInfo;
    private final FangMasterCaster caster = new FangMasterCaster(this);
    private final AnimationState modelState = new AnimationState();
    private final AnimationState idleState = new AnimationState();
    private final AnimationState castState = new AnimationState();
    private final AnimationState cheerState = new AnimationState();

    public FangMaster(EntityType<? extends FangMaster> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.xpReward = 50;
        this.bossInfo = new ModServerBossInfo(this, BossEvent.BossBarColor.YELLOW, false, false);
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
    public void extraGoals() {
        super.extraGoals();
        this.goalSelector.addGoal(1, new FangMasterCastGoal(this));
        this.goalSelector.addGoal(6, new FangMasterMoveGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        MiscCapHelper.updateMobTarget(this);
        if (this.level().isClientSide) {
            this.tickFangMasterAnimations();
            return;
        }
        this.caster.tick();
        if (this.bossInfo != null && this.level() instanceof ServerLevel) {
            this.bossInfo.update();
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor accessor, DifficultyInstance difficulty,
            MobSpawnType spawnType, SpawnGroupData spawnData, CompoundTag dataTag) {
        SpawnGroupData result = super.finalizeSpawn(accessor, difficulty, spawnType, spawnData, dataTag);
        RandomSource random = accessor.getRandom();
        this.populateDefaultEquipmentSlots(random, difficulty);
        this.populateDefaultEquipmentEnchantments(random, difficulty);
        return result;
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    @Override
    public boolean canPickUpLoot() {
        return true;
    }

    @Override
    public boolean isRider() {
        return false;
    }

    @Override
    public boolean canBeLeader() {
        return true;
    }

    @Override
    public void applyRaidBuffs(int wave, boolean unused) {
    }

    @Override
    public ResourceLocation getDefaultLootTable() {
        return new ResourceLocation(GoetyAwaken.MODID, "entities/fang_master");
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
    protected SoundEvent getCastingSoundEvent() {
        return SoundEvents.EVOKER_CAST_SPELL;
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 0.8F;
    }

    @Override
    public SoundEvent getCelebrateSound() {
        return ModSounds.VIZIER_CELEBRATE.get();
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (this.bossInfo != null) {
            this.bossInfo.addPlayer(player);
            GoetyAwaken.PROXY.addBossBar(this.bossInfo.getId(), this);
            if (this.getServer() != null) {
                GoetyAwaken.network.sendTo(player, new SBossBarPacket(this.bossInfo.getId(), this, false,
                        SBossBarPacket.RENDER_TYPE_FANG_MASTER));
            }
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        if (this.bossInfo != null) {
            this.bossInfo.removePlayer(player);
            GoetyAwaken.PROXY.removeBossBar(this.bossInfo.getId(), this);
            if (this.getServer() != null) {
                GoetyAwaken.network.sendTo(player, new SBossBarPacket(this.bossInfo.getId(), this, true,
                        SBossBarPacket.RENDER_TYPE_FANG_MASTER));
            }
        }
    }

    @Override
    public void die(DamageSource source) {
        if (this.bossInfo != null) {
            this.bossInfo.removeAllPlayers();
        }
        super.die(source);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        this.caster.addAdditionalSaveData(compound);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.caster.readAdditionalSaveData(compound);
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
        return ((Raider) this).isCelebrating();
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
