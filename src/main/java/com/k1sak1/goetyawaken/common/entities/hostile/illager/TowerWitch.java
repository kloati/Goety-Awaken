package com.k1sak1.goetyawaken.common.entities.hostile.illager;

import com.Polarice3.Goety.api.entities.ICustomAttributes;
import com.Polarice3.Goety.api.entities.IHeretic;
import com.Polarice3.Goety.common.entities.hostile.cultists.SpellCastingCultist;
import com.Polarice3.Goety.common.network.ModServerBossInfo;
import com.Polarice3.Goety.utils.MiscCapHelper;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.common.entities.ai.towerwitch.ITowerWitch;
import com.k1sak1.goetyawaken.common.entities.ai.towerwitch.TowerWitchCaster;
import com.k1sak1.goetyawaken.common.entities.ai.towerwitch.TowerWitchCastGoal;
import com.k1sak1.goetyawaken.common.entities.ai.towerwitch.TowerWitchMoveGoal;
import com.k1sak1.goetyawaken.common.entities.ai.towerwitch.TowerWitchBrew;
import com.k1sak1.goetyawaken.common.network.server.SBossBarPacket;
import com.k1sak1.goetyawaken.config.AttributesConfig;
import com.k1sak1.goetyawaken.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableWitchTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Predicate;

public class TowerWitch extends SpellCastingCultist implements ICustomAttributes, IHeretic, ITowerWitch {

    private static final EntityDataAccessor<Integer> DATA_ANIM = SynchedEntityData.defineId(TowerWitch.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ANIM_SEQ = SynchedEntityData.defineId(TowerWitch.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> DATA_BOTTLE = SynchedEntityData.defineId(TowerWitch.class,
            EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> DATA_GIANT = SynchedEntityData.defineId(TowerWitch.class,
            EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(TowerWitch.class,
            EntityDataSerializers.INT);

    private final TowerWitchCaster caster = new TowerWitchCaster(this);
    private final AnimationState[] animStates = {
            new AnimationState(), new AnimationState(), new AnimationState(), new AnimationState(),
            new AnimationState(), new AnimationState(), new AnimationState()
    };
    private int clientAnimSeq = -1;
    private final ModServerBossInfo bossInfo;
    private int rageStage;

    public TowerWitch(EntityType<? extends TowerWitch> type, Level level) {
        super(type, level);
        this.bossInfo = new ModServerBossInfo(this, BossEvent.BossBarColor.PURPLE, false, false);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, AttributesConfig.TowerWitchHealth.get())
                .add(Attributes.ARMOR, AttributesConfig.TowerWitchArmor.get())
                .add(Attributes.ATTACK_DAMAGE, AttributesConfig.TowerWitchDamage.get())
                .add(Attributes.FOLLOW_RANGE, AttributesConfig.TowerWitchFollowRange.get())
                .add(Attributes.MOVEMENT_SPEED, AttributesConfig.TowerWitchMovementSpeed.get())
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D);
    }

    @Override
    public void setConfigurableAttributes() {
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH), AttributesConfig.TowerWitchHealth.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR), AttributesConfig.TowerWitchArmor.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ATTACK_DAMAGE),
                AttributesConfig.TowerWitchDamage.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.FOLLOW_RANGE),
                AttributesConfig.TowerWitchFollowRange.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MOVEMENT_SPEED),
                AttributesConfig.TowerWitchMovementSpeed.get());
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_ANIM, TowerWitchCaster.ANIM_IDLE);
        this.entityData.define(DATA_ANIM_SEQ, 0);
        this.entityData.define(DATA_BOTTLE, TowerWitchBrew.NONE);
        this.entityData.define(DATA_GIANT, (byte) 0);
        this.entityData.define(DATA_COLOR, 0xFFFFFF);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new TowerWitchCastGoal(this));
        this.goalSelector.addGoal(3, new TowerWitchMoveGoal(this));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class));
        this.targetSelector.addGoal(2, new NearestAttackableWitchTargetGoal<>(this, Player.class, 10, true, false,
                (Predicate<LivingEntity>) null));
    }

    @Override
    public void tick() {
        super.tick();
        MiscCapHelper.updateMobTarget(this);
        if (!this.level().isClientSide) {
            this.setAggressive(this.getTarget() != null);
            this.caster.tick();
            if (this.bossInfo != null && this.level() instanceof ServerLevel) {
                this.bossInfo.update();
            }
            this.updateRage();
        } else if (this.isAlive()) {
            this.tickAnimations();
        }
    }

    @Override
    public void onSyncedDataUpdated(List<SynchedEntityData.DataValue<?>> pValues) {
        super.onSyncedDataUpdated(pValues);
        if (this.level().isClientSide && this.isAlive()) {
            this.tickAnimations();
        }
    }

    private void tickAnimations() {
        int seq = this.entityData.get(DATA_ANIM_SEQ);
        if (seq == this.clientAnimSeq) {
            return;
        }
        this.clientAnimSeq = seq;
        int anim = this.entityData.get(DATA_ANIM);
        this.startAnimation(anim);
        this.stopAnimationsExcept(anim);
    }

    private void startAnimation(int anim) {
        int index = net.minecraft.util.Mth.clamp(anim, 0, this.animStates.length - 1);
        this.animStates[index].stop();
        this.animStates[index].start(this.tickCount);
    }

    private void stopAnimationsExcept(int anim) {
        int keep = net.minecraft.util.Mth.clamp(anim, 0, this.animStates.length - 1);
        for (int i = 0; i < this.animStates.length; i++) {
            if (i != keep) {
                this.animStates[i].stop();
            }
        }
    }

    private void updateRage() {
        float max = this.getMaxHealth();
        if (this.rageStage == 0 && this.getHealth() <= max * 0.70F) {
            this.rageStage = 1;
            this.playSound(ModSounds.TOWER_WITCH_RAGE.get(), 1.0F, 1.0F);
        } else if (this.rageStage <= 1 && this.getHealth() <= max * 0.40F) {
            this.rageStage = 2;
            this.playSound(ModSounds.TOWER_WITCH_RAGE.get(), 1.0F, 0.9F);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide) {
            if (source.is(DamageTypeTags.IS_FALL)) {
                this.caster.onFallDamage();
            }
            if (source.is(DamageTypeTags.IS_FIRE)) {
                this.caster.onFireDamage();
            }
            Entity entity = source.getEntity();
            if (entity != null && entity != this && entity == source.getDirectEntity()
                    && !source.is(DamageTypeTags.IS_PROJECTILE)
                    && !source.is(DamageTypeTags.AVOIDS_GUARDIAN_THORNS)
                    && !source.is(DamageTypes.THORNS) && entity instanceof LivingEntity living) {
                living.hurt(this.damageSources().thorns(this), 1.0F);
            }
        }
        return super.hurt(source, amount);
    }

    @Override
    protected float getDamageAfterMagicAbsorb(DamageSource source, float damage) {
        damage = super.getDamageAfterMagicAbsorb(source, damage);
        if (source.getEntity() == this) {
            damage = 0.0F;
        }
        if (source.is(DamageTypeTags.WITCH_RESISTANT_TO)) {
            damage *= 0.15F;
        }
        return damage;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType reason, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag tag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, tag);
        this.setConfigurableAttributes();
        this.setHealth(this.getMaxHealth());
        this.setPersistenceRequired();
        return data;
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
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (this.bossInfo != null) {
            this.bossInfo.addPlayer(player);
            GoetyAwaken.PROXY.addBossBar(this.bossInfo.getId(), this);
            if (this.getServer() != null) {
                GoetyAwaken.network.sendTo(player, new SBossBarPacket(this.bossInfo.getId(), this, false,
                        SBossBarPacket.RENDER_TYPE_TOWER_WITCH));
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
                        SBossBarPacket.RENDER_TYPE_TOWER_WITCH));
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
    protected SoundEvent getAmbientSound() {
        return ModSounds.TOWER_WITCH_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.TOWER_WITCH_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.TOWER_WITCH_DEATH.get();
    }

    @Override
    public SoundEvent getCelebrateSound() {
        return ModSounds.TOWER_WITCH_CELEBRATE.get();
    }

    @Override
    protected SoundEvent getCastingSoundEvent() {
        return ModSounds.TOWER_WITCH_SUMMON.get();
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions size) {
        return 2.30F;
    }

    @Override
    public void applyRaidBuffs(int wave, boolean unused) {
    }

    @Override
    public boolean canBeLeader() {
        return false;
    }

    @Override
    public Mob towerWitchMob() {
        return this;
    }

    @Override
    public TowerWitchCaster towerWitchCaster() {
        return this.caster;
    }

    @Override
    public boolean isCasting() {
        return this.caster.isCasting();
    }

    @Override
    public boolean towerWitchCloudAllowed() {
        return true;
    }

    @Override
    public int towerWitchAnim() {
        return this.entityData.get(DATA_ANIM);
    }

    @Override
    public void towerWitchSetAnim(int anim) {
        this.entityData.set(DATA_ANIM, anim);
    }

    @Override
    public void towerWitchBumpAnimSeq() {
        this.entityData.set(DATA_ANIM_SEQ, this.entityData.get(DATA_ANIM_SEQ) + 1);
    }

    @Override
    public byte towerWitchBottle() {
        return this.entityData.get(DATA_BOTTLE);
    }

    @Override
    public byte towerWitchGiant() {
        return this.entityData.get(DATA_GIANT);
    }

    @Override
    public int towerWitchColor() {
        return this.entityData.get(DATA_COLOR);
    }

    @Override
    public void towerWitchSetBottle(byte bottle, byte giant, int color) {
        this.entityData.set(DATA_BOTTLE, bottle);
        this.entityData.set(DATA_GIANT, giant);
        this.entityData.set(DATA_COLOR, color);
    }

    @Override
    public AnimationState towerWitchState(int anim) {
        return this.animStates[net.minecraft.util.Mth.clamp(anim, 0, this.animStates.length - 1)];
    }
}
