package com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet;

import com.Polarice3.Goety.client.particles.GatherTrailParticleOption;
import com.Polarice3.Goety.client.particles.WindGatherParticleOption;
import com.Polarice3.Goety.common.entities.hostile.cultists.Cultist;
import com.Polarice3.Goety.common.entities.neutral.AbstractMonolith;
import com.Polarice3.Goety.common.entities.neutral.AbstractObsidianMonolith;
import com.Polarice3.Goety.common.entities.projectiles.HellBlast;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.spells.nether.FireBlastSpell;
import com.Polarice3.Goety.common.network.ModServerBossInfo;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.IProphet;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.ProphetCaster;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.ProphetDeathSequence;
import com.k1sak1.goetyawaken.config.AttributesConfig;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.init.ModAttributeRegistry;
import com.k1sak1.goetyawaken.utils.ProphetOffsets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;

public class Prophet extends Cultist implements IProphet, RangedAttackMob {

    private static final EntityDataAccessor<Integer> ANIM_STATE = SynchedEntityData.defineId(Prophet.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STAGE = SynchedEntityData.defineId(Prophet.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> TRANSFORMING = SynchedEntityData.defineId(Prophet.class,
            EntityDataSerializers.BOOLEAN);

    public static String IDLE = "idle";
    public static String SUMMON = "summon";
    public static String SPELL = "spell";
    public static String BLAST_FIRE = "blast_fire";
    public static String BEAM = "beam";
    public static String PRAY = "pray";
    public static String BOW = "bow";

    public static final int DEATH_TOTAL_TICKS = 180;
    public static final int DEATH_POSE_FADE_TICKS = 12;
    public static final int DEATH_GLOW_FADE_TICKS = 50;
    public static final int DEATH_BREAKUP_START_TICK = 55;
    public static final int DEATH_EYE_SPAWN_TICK = 25;
    public static final int DEATH_EYE_OPEN_TICK = 55;
    public static final int DEATH_EYE_CLOSE_TICK = 145;
    public static final int DEATH_HALO_BREAK_FADE_TICKS = 6;
    public static final int[] DEATH_HALO_BREAK_TICKS = { 25, 38, 51, 64 };

    public final AnimationState saceAnimationState = new AnimationState();
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState summonAnimationState = new AnimationState();
    public final AnimationState spellAnimationState = new AnimationState();
    public final AnimationState blastFireAnimationState = new AnimationState();
    public final AnimationState beamAnimationState = new AnimationState();
    public final AnimationState prayAnimationState = new AnimationState();

    private boolean transformed;

    private final ProphetCaster caster = new ProphetCaster(this);
    private final ModServerBossInfo bossInfo;
    private final ProphetDeathSequence deathSequence = new ProphetDeathSequence(this);

    @Nullable
    private DamageSource deathBlow;

    public Prophet(EntityType<? extends Cultist> type, Level level) {
        super(type, level);
        this.noCulling = true;
        this.xpReward = 60;
        this.bossInfo = new ModServerBossInfo(this, BossEvent.BossBarColor.RED, true, true);
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, AttributesConfig.ProphetHealth.get())
                .add(Attributes.ARMOR, AttributesConfig.ProphetArmor.get())
                .add(Attributes.ARMOR_TOUGHNESS, AttributesConfig.ProphetArmorToughness.get())
                .add(Attributes.ATTACK_DAMAGE, AttributesConfig.ProphetAttackDamage.get())
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D);
    }

    @Override
    public void setConfigurableAttributes() {
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH),
                AttributesConfig.ProphetHealth.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR),
                AttributesConfig.ProphetArmor.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR_TOUGHNESS),
                AttributesConfig.ProphetArmorToughness.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ATTACK_DAMAGE),
                AttributesConfig.ProphetAttackDamage.get());
        MobUtil.setBaseAttributes(this.getAttribute(ModAttributeRegistry.SPELL_BOUNCE.get()), 2.0D);
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ANIM_STATE, 0);
        this.entityData.define(STAGE, 0);
        this.entityData.define(TRANSFORMING, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("ProphetStage", this.getStage());
        compound.putBoolean("ProphetTransformed", this.transformed);
        compound.putBoolean("ProphetTransforming", this.isTransforming());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setStage(compound.getInt("ProphetStage"));
        this.transformed = compound.getBoolean("ProphetTransformed");
        this.setTransforming(compound.getBoolean("ProphetTransforming"));
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
            @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        if (!this.hasCustomName()) {
            Component title = Component.translatable("title.goetyawaken.prophet." + this.random.nextInt(18));
            Component name = Component.translatable("name.goetyawaken.prophet." + this.random.nextInt(15));
            this.setCustomName(Component.literal("『" + title.getString() + "』" + " " + name.getString()));
        }
        if (difficulty.getEffectiveDifficulty() > 3.0F) {
            this.populateDefaultEquipmentSlots(this.random, difficulty);
            this.populateDefaultEquipmentEnchantments(this.random, difficulty);
        }
        return super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new ProphetBarterGoal(this));
        this.goalSelector.addGoal(0, new ProphetTransitionGoal(this));
        this.goalSelector.addGoal(1, new ProphetRoarGoal(this));
        this.goalSelector.addGoal(1, new ProphetMonolithChantGoal(this));
        this.goalSelector.addGoal(2, new ProphetSpellRotationGoal(this));
        this.goalSelector.addGoal(3, new ProphetBowGoal(this));
        this.goalSelector.addGoal(4, new ProphetRetreatGoal(this));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean isBarterable() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return com.k1sak1.goetyawaken.init.ModSounds.PROPHET_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return com.k1sak1.goetyawaken.init.ModSounds.PROPHET_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return com.k1sak1.goetyawaken.init.ModSounds.PROPHET_DEATH.get();
    }

    @Override
    public SoundEvent getCelebrateSound() {
        return com.k1sak1.goetyawaken.init.ModSounds.PROPHET_IDLE.get();
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public boolean isPersistenceRequired() {
        return true;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossInfo.setName(this.getDisplayName());
        if (this.bossInfo != null) {
            this.bossInfo.addPlayer(player);
            com.k1sak1.goetyawaken.GoetyAwaken.PROXY.addBossBar(this.bossInfo.getId(), this);
            if (this.getServer() != null) {
                com.k1sak1.goetyawaken.GoetyAwaken.network.sendTo(player,
                        new com.k1sak1.goetyawaken.common.network.server.SBossBarPacket(
                                this.bossInfo.getId(), this, false,
                                com.k1sak1.goetyawaken.common.network.server.SBossBarPacket.RENDER_TYPE_PROPHET));
            }
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        if (this.bossInfo != null) {
            this.bossInfo.removePlayer(player);
            com.k1sak1.goetyawaken.GoetyAwaken.PROXY.removeBossBar(this.bossInfo.getId(), this);
            if (this.getServer() != null) {
                com.k1sak1.goetyawaken.GoetyAwaken.network.sendTo(player,
                        new com.k1sak1.goetyawaken.common.network.server.SBossBarPacket(
                                this.bossInfo.getId(), this, true,
                                com.k1sak1.goetyawaken.common.network.server.SBossBarPacket.RENDER_TYPE_PROPHET));
            }
        }
    }

    @Override
    public int getExperienceReward() {
        return this.xpReward;
    }

    @Override
    protected net.minecraft.resources.ResourceLocation getDefaultLootTable() {
        return new net.minecraft.resources.ResourceLocation("goetyawaken", "entities/prophet");
    }

    @Override
    public Mob prophetMob() {
        return this;
    }

    @Override
    public ProphetCaster prophetCaster() {
        return this.caster;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        this.prophetShootArrow(target);
    }

    @Override
    public AnimationState prophetSaceState() {
        return this.saceAnimationState;
    }

    @Override
    public AnimationState prophetIdleState() {
        return this.idleAnimationState;
    }

    @Override
    public AnimationState prophetSummonState() {
        return this.summonAnimationState;
    }

    @Override
    public AnimationState prophetSpellState() {
        return this.spellAnimationState;
    }

    @Override
    public AnimationState prophetBlastFireState() {
        return this.blastFireAnimationState;
    }

    @Override
    public AnimationState prophetBeamState() {
        return this.beamAnimationState;
    }

    @Override
    public AnimationState prophetPrayState() {
        return this.prayAnimationState;
    }

    @Override
    public boolean prophetIsAnimation(String animation) {
        return this.isCurrentAnimation(animation);
    }

    @Override
    public void prophetSetAnimation(String animation) {
        this.setAnimationState(animation);
    }

    @Override
    public int prophetStage() {
        return this.getStage();
    }

    @Override
    public void prophetSetStage(int stage) {
        this.setStage(stage);
    }

    @Override
    public void prophetStopGoals() {
        this.goalSelector.getRunningGoals().forEach(goal -> goal.stop());
        this.targetSelector.getRunningGoals().forEach(goal -> goal.stop());
        this.goalSelector.removeAllGoals(goal -> true);
        this.targetSelector.removeAllGoals(goal -> true);
    }

    @Override
    public boolean prophetIsTransformed() {
        return this.transformed;
    }

    @Override
    public void prophetSetTransformed(boolean transformed) {
        this.transformed = transformed;
    }

    @Override
    public AbstractMonolith prophetMonolith() {
        return this.caster.monolith();
    }

    @Override
    public void prophetSetMonolith(@Nullable AbstractMonolith monolith) {
        this.caster.setMonolith(monolith);
    }

    public int getStage() {
        return this.entityData.get(STAGE);
    }

    public void setStage(int stage) {
        this.entityData.set(STAGE, stage);
    }

    public boolean isSecondPhase() {
        return this.getStage() >= 1;
    }

    public boolean isTransforming() {
        return this.entityData.get(TRANSFORMING);
    }

    public void setTransforming(boolean transforming) {
        this.entityData.set(TRANSFORMING, transforming);
        this.prophetUpdateTransformAttributes(transforming);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !this.isTransforming() && super.canBeAffected(effect);
    }

    @Override
    public boolean prophetIsTransforming() {
        return this.isTransforming();
    }

    @Override
    public void prophetSetTransforming(boolean transforming) {
        this.setTransforming(transforming);
    }

    public boolean isCastingSpell() {
        return this.prophetIsCasting();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            if (this.isTransforming()) {
                for (int i = 0; i < 12; ++i) {
                    double d0 = this.random.nextGaussian() * 0.2D;
                    double d1 = this.random.nextGaussian() * 0.2D;
                    double d2 = this.random.nextGaussian() * 0.2D;
                    this.level().addAlwaysVisibleParticle(ParticleTypes.LARGE_SMOKE, this.getX(),
                            this.getY() + 0.5D, this.getZ(), d0, d1, d2);
                }
            }
        } else {
            this.caster.tick();
            this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
        }
    }


    public static BlockPos findGround(Level level, double x, double y, double z) {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        int minBuildHeight = level.getMinBuildHeight();
        while (mutable.getY() > minBuildHeight && !level.getBlockState(mutable).blocksMotion()
                && level.getFluidState(mutable).isEmpty()) {
            mutable.move(Direction.DOWN);
        }
        return mutable.immutable().above();
    }

    public static float deathBreakupProgress(float visualTicks) {
        return Mth.clamp((visualTicks - DEATH_BREAKUP_START_TICK)
                / (float) (DEATH_TOTAL_TICKS - DEATH_BREAKUP_START_TICK), 0.0F, 1.0F);
    }

    @Override
    public void die(DamageSource cause) {
        if (this.deathTime > 0) {
            super.die(cause);
        } else {
            this.deathBlow = cause;
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide && this.deathBlow != null && !this.isRemoved() && !this.dead) {
            super.die(this.deathBlow);
        }
        super.remove(reason);
    }

    @Override
    protected void tickDeath() {
        ++this.deathTime;
        this.setNoGravity(true);
        this.setDeltaMovement(Vec3.ZERO);
        if (this.level().isClientSide) {
            return;
        }
        if (this.deathTime == 1) {
            this.startDeathSequence();
            return;
        }
        if (this.deathSequence.tick(this.deathTime)) {
            this.finishDeathSequence();
        }
    }

    private void startDeathSequence() {
        if (this.level() instanceof ServerLevel serverLevel) {
            for (ServerPlayer player : serverLevel.players()) {
                this.bossInfo.removePlayer(player);
            }
        }
        this.lastHurtByPlayerTime = 100;
        this.deathSequence.start();
    }

    private void finishDeathSequence() {
        this.deathSequence.finish();
        this.die(this.deathBlow != null ? this.deathBlow : this.damageSources().generic());
        this.remove(Entity.RemovalReason.KILLED);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isTransforming()) {
            return false;
        }
        if (this.bossInfo != null && this.level() instanceof net.minecraft.server.level.ServerLevel) {
            this.bossInfo.update();
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean hasLineOfSight(Entity entity) {
        return !this.isTransforming() && super.hasLineOfSight(entity);
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.isTransforming();
    }

    @Override
    protected float getDamageAfterMagicAbsorb(DamageSource source, float damage) {
        damage = super.getDamageAfterMagicAbsorb(source, damage);
        if (source.getEntity() == this) {
            damage = 0.0F;
        }
        return this.prophetResistDamage(source, damage);
    }

    @Override
    public void tick() {
        super.tick();
        com.Polarice3.Goety.utils.MiscCapHelper.updateMobTarget(this);
        if (this.level().isClientSide) {
            this.saceAnimationState.animateWhen(true, this.tickCount);
            this.idleAnimationState.animateWhen(this.isCurrentAnimation(IDLE) && !this.walkAnimation.isMoving(),
                    this.tickCount);
        }
        if (!this.level().isClientSide()) {
            this.setAggressive(this.getTarget() != null);
        }

        if (this.bossInfo != null && !this.isDeadOrDying()
                && this.level() instanceof net.minecraft.server.level.ServerLevel) {
            this.bossInfo.update();
        }
    }

    @Override
    protected float tickHeadTurn(float pYRot, float pAnim) {
        float f = super.tickHeadTurn(pYRot, pAnim);
        this.yBodyRot = this.getYRot();
        this.yHeadRot = Mth.rotateIfNecessary(this.yHeadRot, this.yBodyRot, (float) this.getMaxHeadYRot());
        return f;
    }

    public void setAnimationState(String animation) {
        this.setAnimationState(this.getAnimationState(animation));
    }

    public void setAnimationState(int id) {
        this.entityData.set(ANIM_STATE, id);
    }

    public int getAnimationState(String animation) {
        if (Objects.equals(animation, IDLE)) {
            return 0;
        } else if (Objects.equals(animation, SUMMON)) {
            return 1;
        } else if (Objects.equals(animation, SPELL)) {
            return 2;
        } else if (Objects.equals(animation, BLAST_FIRE)) {
            return 3;
        } else if (Objects.equals(animation, BEAM)) {
            return 4;
        } else if (Objects.equals(animation, PRAY)) {
            return 5;
        } else if (Objects.equals(animation, BOW)) {
            return 6;
        } else {
            return 0;
        }
    }

    public List<AnimationState> getAllAnimations() {
        return List.of(this.idleAnimationState, this.summonAnimationState, this.spellAnimationState,
                this.blastFireAnimationState, this.beamAnimationState, this.prayAnimationState);
    }

    public void stopMostAnimation(AnimationState exception) {
        for (AnimationState state : this.getAllAnimations()) {
            if (state != exception) {
                state.stop();
            }
        }
    }

    public int getCurrentAnimation() {
        return this.entityData.get(ANIM_STATE);
    }

    public boolean isCurrentAnimation(String animation) {
        return this.getCurrentAnimation() == this.getAnimationState(animation);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        if (ANIM_STATE.equals(accessor)) {
            if (this.level().isClientSide) {
                switch (this.entityData.get(ANIM_STATE)) {
                    case 0 -> this.stopMostAnimation(this.idleAnimationState);
                    case 1 -> {
                        this.summonAnimationState.start(this.tickCount);
                        this.stopMostAnimation(this.summonAnimationState);
                    }
                    case 2 -> {
                        this.spellAnimationState.start(this.tickCount);
                        this.stopMostAnimation(this.spellAnimationState);
                    }
                    case 3 -> {
                        this.blastFireAnimationState.start(this.tickCount);
                        this.stopMostAnimation(this.blastFireAnimationState);
                    }
                    case 4 -> {
                        this.beamAnimationState.start(this.tickCount);
                        this.stopMostAnimation(this.beamAnimationState);
                    }
                    case 5 -> {
                        this.prayAnimationState.start(this.tickCount);
                        this.stopMostAnimation(this.prayAnimationState);
                    }
                    case 6 -> this.getAllAnimations().forEach(AnimationState::stop);
                }
            }
        }
        super.onSyncedDataUpdated(accessor);
    }

    public void faceTarget(LivingEntity target, float maxDeg) {
        this.lockAim(target, maxDeg, this.getEyePosition());
    }

    private void lockAim(LivingEntity target, float maxDeg, Vec3 from) {
        Vec3 dir = target.getEyePosition().subtract(from);
        if (dir.lengthSqr() < 1.0E-6D) {
            return;
        }
        float yaw = (float) Math.toDegrees(Math.atan2(dir.z, dir.x)) - 90.0F;
        float pitch = (float) (-Math.toDegrees(Math.atan2(dir.y, Math.sqrt(dir.x * dir.x + dir.z * dir.z))));
        float yawDiff = Mth.degreesDifference(this.getYRot(), yaw);
        this.setYRot(this.getYRot() + Mth.clamp(yawDiff, -maxDeg, maxDeg));
        float pitchDiff = Mth.degreesDifference(this.getXRot(), pitch);
        this.setXRot(Mth.clamp(this.getXRot() + Mth.clamp(pitchDiff, -maxDeg, maxDeg), -90.0F, 90.0F));
        this.setYHeadRot(this.getYRot());
        this.yBodyRot = this.getYRot();
        Vec3 view = this.getViewVector(1.0F);
        this.getLookControl().setLookAt(this.getX() + view.x * 16.0D, this.getEyeY() + view.y * 16.0D,
                this.getZ() + view.z * 16.0D, 360.0F, 360.0F);
    }
}

