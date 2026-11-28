package com.k1sak1.goetyawaken.common.entities.ally.illager;

import com.Polarice3.Goety.api.entities.ICustomAttributes;
import com.Polarice3.Goety.common.entities.ally.illager.cultist.CultistServant;
import com.Polarice3.Goety.common.entities.neutral.AbstractMonolith;
import com.Polarice3.Goety.common.entities.neutral.AbstractObsidianMonolith;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ServantUtil;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.entities.ally.ObsidianMonolithServant;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.IProphet;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.ProphetCaster;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.ProphetDeathSequence;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.ProphetPreachGoal;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.ProphetBowGoal;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.ProphetMonolithChantGoal;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.ProphetRetreatGoal;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.ProphetRoarGoal;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.ProphetSpellRotationGoal;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.ProphetTransitionGoal;
import com.k1sak1.goetyawaken.common.items.ModItems;
import com.k1sak1.goetyawaken.config.AttributesConfig;
import com.k1sak1.goetyawaken.init.ModAttributeRegistry;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;

public class ProphetServant extends CultistServant
        implements Merchant, IProphet, ICustomAttributes, RangedAttackMob {

    private static final EntityDataAccessor<Integer> ANIM_STATE = SynchedEntityData.defineId(ProphetServant.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STAGE = SynchedEntityData.defineId(ProphetServant.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> TRANSFORMING = SynchedEntityData.defineId(ProphetServant.class,
            EntityDataSerializers.BOOLEAN);

    @Nullable
    private Player tradingPlayer;
    private MerchantOffers offers = new MerchantOffers();
    private int villagerXp;
    private long lastRestockGameTime;
    private int numberOfRestocksToday;
    private long lastRestockCheckDayTime;
    private boolean transformed;
    private boolean preaching;
    private int preachCooldown;

    private final ProphetCaster caster = new ProphetCaster(this);
    private final ProphetDeathSequence deathSequence = new ProphetDeathSequence(this);
    @Nullable
    private DamageSource deathBlow;
    public final AnimationState saceAnimationState = new AnimationState();
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState summonAnimationState = new AnimationState();
    public final AnimationState spellAnimationState = new AnimationState();
    public final AnimationState blastFireAnimationState = new AnimationState();
    public final AnimationState beamAnimationState = new AnimationState();
    public final AnimationState prayAnimationState = new AnimationState();

    public ProphetServant(EntityType<? extends ProphetServant> type, Level level) {
        super(type, level);
        this.noCulling = true;
        this.xpReward = 60;
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, AttributesConfig.ProphetHealth.get())
                .add(Attributes.ARMOR, AttributesConfig.ProphetArmor.get())
                .add(Attributes.ARMOR_TOUGHNESS, AttributesConfig.ProphetArmorToughness.get())
                .add(Attributes.ATTACK_DAMAGE, AttributesConfig.ProphetAttackDamage.get())
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D)
                .add(ModAttributeRegistry.SPELL_BOUNCE.get(), 2.0D);
    }

    @Override
    public void setConfigurableAttributes() {
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH), AttributesConfig.ProphetHealth.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR), AttributesConfig.ProphetArmor.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR_TOUGHNESS),
                AttributesConfig.ProphetArmorToughness.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ATTACK_DAMAGE),
                AttributesConfig.ProphetAttackDamage.get());
        MobUtil.setBaseAttributes(this.getAttribute(ModAttributeRegistry.SPELL_BOUNCE.get()), 2.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ANIM_STATE, 0);
        this.entityData.define(STAGE, 0);
        this.entityData.define(TRANSFORMING, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new ProphetTransitionGoal(this));
        this.goalSelector.addGoal(1, new ProphetRoarGoal(this));
        this.goalSelector.addGoal(1, new ProphetMonolithChantGoal(this));
        this.goalSelector.addGoal(2, new ProphetSpellRotationGoal(this));
        this.goalSelector.addGoal(3, new ProphetBowGoal(this));
        this.goalSelector.addGoal(4, new ProphetRetreatGoal(this));
        this.goalSelector.addGoal(5, new ProphetPreachGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.saceAnimationState.animateWhen(true, this.tickCount);
            this.idleAnimationState.animateWhen(
                    this.isCurrentAnimation(IProphet.PROPHET_IDLE) && !this.walkAnimation.isMoving(),
                    this.tickCount);
            return;
        }
        this.caster.tick();
        if (this.preachCooldown > 0) {
            --this.preachCooldown;
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide && this.isTransforming()) {
            for (int i = 0; i < 12; ++i) {
                double d0 = this.random.nextGaussian() * 0.2D;
                double d1 = this.random.nextGaussian() * 0.2D;
                double d2 = this.random.nextGaussian() * 0.2D;
                this.level().addAlwaysVisibleParticle(ParticleTypes.LARGE_SMOKE, this.getX(),
                        this.getY() + 0.5D, this.getZ(), d0, d1, d2);
            }
        }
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
    public void remove(Entity.RemovalReason reason) {
        if (!this.level().isClientSide && this.deathBlow != null && !this.isRemoved() && !this.dead) {
            super.die(this.deathBlow);
        }
        super.remove(reason);
    }

    @Override
    protected void tickDeath() {
        ++this.deathTime;
        this.setNoGravity(true);
        this.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        if (this.level().isClientSide) {
            return;
        }
        if (this.deathTime == 1) {
            this.deathSequence.start();
            return;
        }
        if (this.deathSequence.tick(this.deathTime)) {
            this.finishDeathSequence();
        }
    }

    private void finishDeathSequence() {
        DamageSource cause = this.deathBlow != null ? this.deathBlow : this.damageSources().generic();
        this.deathSequence.finish();
        this.returnUnholyShard(cause);
        this.die(cause);
        this.remove(Entity.RemovalReason.KILLED);
    }

    private void returnUnholyShard(DamageSource cause) {
        if (this.level().isClientSide || this.canRevive(cause)) {
            return;
        }
        ItemStack shard = new ItemStack(ModItems.UNHOLY_SHARD.get());
        if (this.getTrueOwner() instanceof Player owner) {
            com.Polarice3.Goety.common.entities.projectiles.FlyingItem flyingItem = new com.Polarice3.Goety.common.entities.projectiles.FlyingItem(
                    com.Polarice3.Goety.common.entities.ModEntityType.FLYING_ITEM.get(), this.level(),
                    this.getX(), this.getY() + 1.0D, this.getZ());
            flyingItem.setOwner(owner);
            flyingItem.setItem(shard);
            flyingItem.setParticle(ParticleTypes.FLAME);
            flyingItem.setSecondsCool(30);
            this.level().addFreshEntity(flyingItem);
        } else {
            net.minecraft.world.entity.item.ItemEntity itemEntity = this.spawnAtLocation(shard);
            if (itemEntity != null) {
                itemEntity.setExtendedLifetime();
            }
        }
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType reason, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        this.setConfigurableAttributes();
        if (!this.hasCustomName()) {
            Component title = Component.translatable("title.goetyawaken.prophet." + this.random.nextInt(18));
            Component name = Component.translatable("name.goetyawaken.prophet." + this.random.nextInt(15));
            this.setCustomName(Component.literal("『" + title.getString() + "』" + " " + name.getString()));
        }
        if (difficulty.getEffectiveDifficulty() > 3.0F) {
            this.populateDefaultEquipmentSlots(this.random, difficulty);
            this.populateDefaultEquipmentEnchantments(this.random, difficulty);
        }
        return data;
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("ProphetStage", this.getStage());
        compound.putBoolean("ProphetTransformed", this.transformed);
        compound.putBoolean("ProphetTransforming", this.isTransforming());
        compound.put("Offers", this.offers.createTag());
        compound.putInt("ProphetServantXp", this.villagerXp);
        compound.putLong("LastRestockGameTime", this.lastRestockGameTime);
        compound.putInt("NumberOfRestocksToday", this.numberOfRestocksToday);
        compound.putLong("LastRestockCheckDayTime", this.lastRestockCheckDayTime);
        compound.putInt("PreachCooldown", this.preachCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setStage(compound.getInt("ProphetStage"));
        this.transformed = compound.getBoolean("ProphetTransformed");
        this.setTransforming(compound.getBoolean("ProphetTransforming"));
        if (compound.contains("Offers", 10)) {
            this.offers = new MerchantOffers(compound.getCompound("Offers"));
        }
        this.villagerXp = compound.getInt("ProphetServantXp");
        this.lastRestockGameTime = compound.getLong("LastRestockGameTime");
        this.numberOfRestocksToday = compound.getInt("NumberOfRestocksToday");
        this.lastRestockCheckDayTime = compound.getLong("LastRestockCheckDayTime");
        this.preachCooldown = compound.getInt("PreachCooldown");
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
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean isPersistenceRequired() {
        return true;
    }

    @Override
    public boolean prophetAcceptsMonolith(AbstractMonolith monolith) {
        if (!(monolith instanceof AbstractObsidianMonolith) && !(monolith instanceof ObsidianMonolithServant)) {
            return false;
        }
        return MobUtil.areAllies(this, monolith);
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
    public boolean prophetIsTransforming() {
        return this.isTransforming();
    }

    @Override
    public void prophetSetTransforming(boolean transforming) {
        this.setTransforming(transforming);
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

    public int preachCooldown() {
        return this.preachCooldown;
    }

    public void setPreachCooldown(int cooldown) {
        this.preachCooldown = cooldown;
    }

    @Override
    public boolean prophetIsPreaching() {
        return this.preaching;
    }

    public void setPreaching(boolean preaching) {
        this.preaching = preaching;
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
    public boolean hurt(DamageSource source, float amount) {
        return !this.isTransforming() && super.hurt(source, amount);
    }

    @Override
    protected float getDamageAfterMagicAbsorb(DamageSource source, float damage) {
        damage = super.getDamageAfterMagicAbsorb(source, damage);
        if (source.getEntity() == this) {
            damage = 0.0F;
        }
        return this.prophetResistDamage(source, damage);
    }

    public void setAnimationState(String animation) {
        this.setAnimationState(this.getAnimationState(animation));
    }

    public void setAnimationState(int id) {
        this.entityData.set(ANIM_STATE, id);
    }

    public int getAnimationState(String animation) {
        if (IProphet.PROPHET_IDLE.equals(animation)) {
            return 0;
        } else if (IProphet.PROPHET_SUMMON.equals(animation)) {
            return 1;
        } else if (IProphet.PROPHET_SPELL.equals(animation)) {
            return 2;
        } else if (IProphet.PROPHET_BLAST_FIRE.equals(animation)) {
            return 3;
        } else if (IProphet.PROPHET_BEAM.equals(animation)) {
            return 4;
        } else if (IProphet.PROPHET_PRAY.equals(animation)) {
            return 5;
        } else if (IProphet.PROPHET_BOW.equals(animation)) {
            return 6;
        }
        return 0;
    }

    public java.util.List<AnimationState> getAllAnimations() {
        return java.util.List.of(this.idleAnimationState, this.summonAnimationState, this.spellAnimationState,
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
    public void onSyncedDataUpdated(net.minecraft.network.syncher.EntityDataAccessor<?> accessor) {
        if (ANIM_STATE.equals(accessor) && this.level().isClientSide) {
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
        super.onSyncedDataUpdated(accessor);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean isOwner = this.getTrueOwner() != null && player == this.getTrueOwner();
        if ((stack.isEmpty() || stack.getItem() == Items.EMERALD) && hand == InteractionHand.MAIN_HAND) {
            if (isOwner && !this.isAggressive()) {
                if (!this.level().isClientSide) {
                    if (this.shouldRestock()) {
                        this.restock();
                    }
                    this.generateOffers();
                    this.applyDynamicDiscount(player);
                    this.setTradingPlayer(player);
                    this.openTradingScreen(player, this.getDisplayName(), 1);
                    player.awardStat(Stats.TALKED_TO_VILLAGER);
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
        } else if (isOwner) {
            if (stack.is(ModItems.UNHOLY_SHARD.get())) {
                if (this.level().isClientSide) {
                    return InteractionResult.SUCCESS;
                }
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                this.setHealth(this.getMaxHealth());
                if (this.getStage() > 0 || this.isTransforming()) {
                    this.prophetSetStage(0);
                    this.prophetSetTransformed(false);
                }
                this.prophetSetTransforming(false);
                this.prophetSetAnimation(IProphet.PROPHET_IDLE);
                return InteractionResult.SUCCESS;
            }
            return ServantUtil.equipServantArmor(player, this, stack, super.mobInteract(player, hand));
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void setTradingPlayer(@Nullable Player player) {
        this.tradingPlayer = player;
    }

    @Nullable
    @Override
    public Player getTradingPlayer() {
        if (this.tradingPlayer != null && this.tradingPlayer.isRemoved()) {
            this.tradingPlayer = null;
        }
        return this.tradingPlayer;
    }

    @Override
    public MerchantOffers getOffers() {
        return this.offers;
    }

    @Override
    public void overrideOffers(MerchantOffers offers) {
    }

    @Override
    public void notifyTrade(MerchantOffer offer) {
        offer.increaseUses();
        this.ambientSoundTime = -this.getAmbientSoundInterval();
        this.villagerXp += offer.getXp();
    }

    @Override
    public void notifyTradeUpdated(ItemStack stack) {
        if (!this.level().isClientSide && this.ambientSoundTime > -this.getAmbientSoundInterval() + 20) {
            this.ambientSoundTime = -this.getAmbientSoundInterval();
            this.playSound(this.getNotifyTradeSound(), this.getSoundVolume(), this.getVoicePitch());
        }
    }

    @Override
    public int getVillagerXp() {
        return this.villagerXp;
    }

    @Override
    public void overrideXp(int xp) {
        this.villagerXp = xp;
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return com.k1sak1.goetyawaken.init.ModSounds.PROPHET_IDLE.get();
    }

    @Override
    public boolean isClientSide() {
        return this.level().isClientSide;
    }

    private void generateOffers() {
        if (!this.offers.isEmpty()) {
            return;
        }
        int tradeCount = Config.prophetServantTradeCount;
        this.offers = HeresiarchTradeManager.generateOffers(this.level().random, tradeCount,
                Config.prophetServantTradeMaxUses);
        if (this.tradingPlayer instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendMerchantOffers(serverPlayer.containerMenu.containerId, this.offers, 1, this.villagerXp,
                    this.showProgressBar(), this.canRestock());
        }
    }

    private boolean isFaithStance() {
        if (!(this.getTrueOwner() instanceof Player player)) {
            return false;
        }
        return CuriosFinder.hasUnholySet(player);
    }

    private void applyDynamicDiscount(Player player) {
        float discountFactor = this.isFaithStance() ? 0.5f : 1.0f;
        for (MerchantOffer offer : this.offers) {
            int basePrice = offer.getBaseCostA().getCount();
            int discountedPrice = (int) Math.ceil(basePrice * discountFactor);
            offer.setSpecialPriceDiff(discountedPrice - basePrice);
        }
    }

    public boolean canRestock() {
        return this.hasBed();
    }

    public boolean hasBed() {
        if (this.level() instanceof ServerLevel serverLevel) {
            java.util.Optional<net.minecraft.core.BlockPos> optional = this.getVacantBedPosition(serverLevel);
            return optional.isPresent() && this.canReachBed(optional.get());
        }
        return false;
    }

    public java.util.Optional<net.minecraft.core.BlockPos> getVacantBedPosition(ServerLevel serverLevel) {
        return serverLevel.getPoiManager().find(
                holder -> holder.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME),
                blockPos -> true,
                this.blockPosition(),
                8,
                net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.HAS_SPACE);
    }

    private boolean canReachBed(net.minecraft.core.BlockPos bedPos) {
        net.minecraft.world.level.pathfinder.Path path = this.getNavigation().createPath(bedPos, 1);
        return path != null && path.canReach();
    }

    private boolean needsToRestock() {
        for (MerchantOffer offer : this.getOffers()) {
            if (offer.needsRestock()) {
                return true;
            }
        }
        return false;
    }

    private boolean allowedToRestock() {
        long restockInterval = this.isFaithStance()
                ? Config.prophetServantRestockInterval / 4
                : Config.prophetServantRestockInterval;
        return this.numberOfRestocksToday == 0
                || (this.numberOfRestocksToday < Config.prophetServantRestockLimit
                        && this.level().getGameTime() > this.lastRestockGameTime + restockInterval);
    }

    public boolean shouldRestock() {
        if (!this.hasBed()) {
            return false;
        }
        long cooldown = this.isFaithStance()
                ? Config.prophetServantRestockCooldown / 4
                : Config.prophetServantRestockCooldown;
        long i = this.lastRestockGameTime + cooldown;
        long j = this.level().getGameTime();
        boolean flag = j > i;
        long k = this.level().getDayTime();
        if (this.lastRestockCheckDayTime > 0L) {
            long l = this.lastRestockCheckDayTime / 24000L;
            long i1 = k / 24000L;
            flag |= i1 > l;
        }
        this.lastRestockCheckDayTime = k;
        if (flag) {
            this.lastRestockGameTime = j;
            this.numberOfRestocksToday = 0;
        }
        return this.allowedToRestock() && this.needsToRestock();
    }

    public void restock() {
        if (!this.level().isClientSide && this.hasBed()) {
            for (MerchantOffer offer : this.getOffers()) {
                int currentPrice = offer.getCostA().getCount();
                int basePrice = offer.getBaseCostA().getCount();
                if (currentPrice > basePrice) {
                    offer.addToSpecialPriceDiff(basePrice - currentPrice);
                }
                offer.resetUses();
            }
            this.lastRestockGameTime = this.level().getGameTime();
            ++this.numberOfRestocksToday;
            if (this.tradingPlayer instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendMerchantOffers(serverPlayer.containerMenu.containerId, this.offers, 1,
                        this.villagerXp, this.showProgressBar(), this.canRestock());
            }
        }
    }
}
