package com.k1sak1.goetyawaken.common.entities.ally.undead;

import com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant;
import com.Polarice3.Goety.common.entities.ally.undead.bound.AbstractBoundIllager;
import com.Polarice3.Goety.common.research.ResearchList;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.SEHelper;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ally.illager.TormentorServant;
import com.k1sak1.goetyawaken.common.items.curios.FangArtItem;
import com.k1sak1.goetyawaken.common.magic.FangArtFangs;
import com.k1sak1.goetyawaken.config.AttributesConfig;
import com.Polarice3.Goety.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BoundEnvioker extends AbstractBoundIllager {
    private static final EntityDataAccessor<Boolean> HAS_FAKE_APPOINTMENT = SynchedEntityData
            .defineId(BoundEnvioker.class, EntityDataSerializers.BOOLEAN);
    @Nullable
    private Mob tramplerTarget;
    private int tramplerCool;

    public BoundEnvioker(EntityType<? extends AbstractBoundIllager> p_32627_, Level p_32628_) {
        super(p_32627_, p_32628_);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new EnviokerCastingSpellGoal());
        this.goalSelector.addGoal(2, new EnviokerTramplerSpellGoal());
        this.goalSelector.addGoal(4, new EnviokerSummonSpellGoal());
        this.goalSelector.addGoal(5, new EnviokerFangAroundTargetSpellGoal());
        this.goalSelector.addGoal(6, new EnviokerFangLineSpellGoal());
        this.goalSelector.addGoal(7, new EnviokerFangSurroundSpellGoal());
        this.goalSelector.addGoal(8, new EnviokerProjectileSpellGoal());
    }

    @Override
    public void miscGoal() {
        this.goalSelector.addGoal(8, new RaiderWanderGoal<>(this, 0.6D));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.FLYING_SPEED, 0.15D)
                .add(Attributes.FOLLOW_RANGE, AttributesConfig.BoundEnviokerFollowRange.get())
                .add(Attributes.MAX_HEALTH, AttributesConfig.BoundEnviokerHealth.get())
                .add(Attributes.ARMOR, AttributesConfig.BoundEnviokerArmor.get())
                .add(Attributes.ATTACK_DAMAGE, AttributesConfig.BoundEnviokerDamage.get());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.tramplerCool = compound.getInt("TramplerCool");
        this.setHasFakeAppointment(compound.getBoolean("HasFakeAppointment"));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("TramplerCool", this.tramplerCool);
        compound.putBoolean("HasFakeAppointment", this.hasFakeAppointment());
    }

    public boolean hasFakeAppointment() {
        return this.entityData.get(HAS_FAKE_APPOINTMENT);
    }

    public void setHasFakeAppointment(boolean hasFakeAppointment) {
        this.entityData.set(HAS_FAKE_APPOINTMENT, hasFakeAppointment);
    }

    @Override
    public float getVoicePitch() {
        return 0.45F;
    }

    @Override
    public int xpReward() {
        return 20;
    }

    public SoundEvent getCelebrateSound() {
        return SoundEvents.EVOKER_CELEBRATE;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.EVOKER_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.EVOKER_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource p_32654_) {
        return SoundEvents.EVOKER_HURT;
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor pLevel, DifficultyInstance pDifficulty,
            MobSpawnType pReason, @Nullable SpawnGroupData pSpawnData, @Nullable CompoundTag pDataTag) {
        this.equipWeapons();
        return super.finalizeSpawn(pLevel, pDifficulty, pReason, pSpawnData, pDataTag);
    }

    private void equipWeapons() {
        if (!this.level().isClientSide) {
            this.setItemSlot(EquipmentSlot.MAINHAND, this.createMainHandWeapon());
            this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.TOTEM_OF_UNDYING));
        }
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(HAS_FAKE_APPOINTMENT, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tramplerCool > 0) {
            --this.tramplerCool;
        }
        if (this.level().isClientSide) {
            for (int i = 0; i < 2; ++i) {
                this.level().addParticle(ParticleTypes.CLOUD, this.getRandomX(0.5D), this.getY() + 0.5D,
                        this.getRandomZ(0.5D), (0.5D - this.random.nextDouble()) * 0.15D, 0.01F,
                        (0.5D - this.random.nextDouble()) * 0.15D);
            }
        }
    }

    @Override
    protected SoundEvent getCastingSoundEvent() {
        return SoundEvents.EVOKER_CAST_SPELL;
    }

    private ItemStack createMainHandWeapon() {
        LivingEntity owner = this.getTrueOwner();
        boolean hasHighSouls = false;

        if (owner instanceof Player player) {
            hasHighSouls = SEHelper.getSoulAmountInt(player) >= 12500;
        }
        ItemStack weapon;
        if (hasHighSouls) {
            weapon = new ItemStack(Items.DIAMOND_SWORD);
        } else {
            weapon = new ItemStack(Items.IRON_SWORD);
        }
        this.enchantWeapon(weapon);

        return weapon;
    }

    private void enchantWeapon(ItemStack weapon) {
        Random random = new Random(this.getRandom().nextLong());
        if (random.nextFloat() < 0.3F) {
            int enchantLevel = random.nextInt(3) + 1;
            if (weapon.getItem() instanceof SwordItem) {
                switch (random.nextInt(4)) {
                    case 0:
                        weapon.enchant(Enchantments.SHARPNESS, enchantLevel);
                        break;
                    case 1:
                        weapon.enchant(Enchantments.SMITE, enchantLevel);
                        break;
                    case 2:
                        weapon.enchant(Enchantments.BANE_OF_ARTHROPODS, enchantLevel);
                        break;
                    case 3:
                        weapon.enchant(Enchantments.KNOCKBACK, enchantLevel);
                        break;
                }
            }
            if (random.nextFloat() < 0.1F) {
                weapon.enchant(Enchantments.UNBREAKING, random.nextInt(3) + 1);
            }
        }
    }

    class EnviokerCastingSpellGoal extends BoundCastingSpellGoal {
        public void tick() {
            if (BoundEnvioker.this.getTarget() != null) {
                BoundEnvioker.this.getLookControl().setLookAt(BoundEnvioker.this.getTarget(),
                        (float) BoundEnvioker.this.getMaxHeadYRot(), (float) BoundEnvioker.this.getMaxHeadXRot());
            }
        }
    }

    abstract class EnviokerFangSpellGoal extends BoundUseSpellGoal {
        public boolean canUse() {
            boolean flag = super.canUse() && BoundEnvioker.this.getTarget() != null
                    && BoundEnvioker.this.hasLineOfSight(BoundEnvioker.this.getTarget());
            if (flag) {
                LivingEntity livingentity = BoundEnvioker.this.getTarget();
                if (livingentity != null && livingentity.isAlive() && this.needsToBeClose()
                        && BoundEnvioker.this.distanceTo(livingentity) > this.distanceToCast()) {
                    BoundEnvioker.this.getNavigation().moveTo(livingentity, 1.0D);
                    flag = false;
                }
            }
            return flag;
        }

        public void start() {
            BoundEnvioker.this.getNavigation().stop();
            super.start();
        }

        public void tick() {
            --this.attackWarmupDelay;
            if (this.attackWarmupDelay == 0) {
                this.performSpellCasting();
                BoundEnvioker.this.playSound(ModSounds.MASTER_FANG_SUMMON.get(), 1.0F, 1.0F);
            }
        }

        public void stop() {
            super.stop();
            this.nextAttackTickCount = BoundEnvioker.this.tickCount + this.getCastingInterval();
        }

        public boolean needsToBeClose() {
            return true;
        }

        public double distanceToCast() {
            return 8.0D;
        }

        protected SoundEvent getSpellPrepareSound() {
            return ModSounds.MASTER_FANG_TELEGRAPH.get();
        }

        protected BoundSpell getSpell() {
            return BoundSpell.FANGS;
        }
    }

    class EnviokerFangLineSpellGoal extends EnviokerFangSpellGoal {
        protected int getCastWarmupTime() {
            return 14;
        }

        protected int getCastingTime() {
            return 30;
        }

        protected int getCastingInterval() {
            return 40;
        }

        protected void performSpellCasting() {
            LivingEntity livingentity = BoundEnvioker.this.getTarget();
            if (livingentity != null) {
                if (FangArtItem.hasFangArt(BoundEnvioker.this.getTrueOwner())) {
                    FangArtFangs.spawnLine(BoundEnvioker.this, livingentity.position());
                } else {
                    WandUtil.spawnFangLine(BoundEnvioker.this, livingentity.position());
                }
            }
        }
    }

    class EnviokerFangAroundTargetSpellGoal extends EnviokerFangSpellGoal {
        public boolean needsToBeClose() {
            return false;
        }

        protected int getCastWarmupTime() {
            return 16;
        }

        protected int getCastingTime() {
            return 46;
        }

        protected int getCastingInterval() {
            return 100;
        }

        protected void performSpellCasting() {
            LivingEntity livingentity = BoundEnvioker.this.getTarget();
            if (livingentity != null) {
                WandUtil.spawnFangsAroundTarget(BoundEnvioker.this, livingentity.position());
            }
        }
    }

    class EnviokerFangSurroundSpellGoal extends EnviokerFangSpellGoal {
        protected int getCastingTime() {
            return 60;
        }

        protected int getCastingInterval() {
            return 160;
        }

        protected void performSpellCasting() {
            LivingEntity livingentity = BoundEnvioker.this.getTarget();
            if (livingentity != null) {
                WandUtil.spawnFangRound(BoundEnvioker.this, livingentity.position());
            }
        }
    }

    class EnviokerSummonSpellGoal extends BoundUseSpellGoal {
        private final TargetingConditions tormentorTargeting = TargetingConditions.forNonCombat().range(16.0D)
                .ignoreLineOfSight().ignoreInvisibilityTesting()
                .selector(entity -> entity instanceof TormentorServant
                        && MobUtil.areAllies(BoundEnvioker.this, entity));

        public boolean canUse() {
            if (!super.canUse()) {
                return false;
            } else {
                int i = BoundEnvioker.this.level().getNearbyEntities(TormentorServant.class, this.tormentorTargeting,
                        BoundEnvioker.this, BoundEnvioker.this.getBoundingBox().inflate(16.0D)).size();
                return BoundEnvioker.this.getTarget() != null
                        && i < 1
                        && BoundEnvioker.this.hasLineOfSight(BoundEnvioker.this.getTarget());
            }
        }

        protected int getCastingTime() {
            return 100;
        }

        protected int getCastingInterval() {
            return 340;
        }

        protected void performSpellCasting() {
            ServerLevel serverlevel = (ServerLevel) BoundEnvioker.this.level();

            BlockPos blockpos = BoundEnvioker.this.blockPosition().offset(-2 + BoundEnvioker.this.random.nextInt(5),
                    1, -2 + BoundEnvioker.this.random.nextInt(5));
            TormentorServant tormentorServant = ModEntityType.TORMENTOR_SERVANT.get()
                    .create(BoundEnvioker.this.level());
            if (tormentorServant != null) {
                tormentorServant.moveTo(blockpos, 0.0F, 0.0F);
                tormentorServant.finalizeSpawn(serverlevel,
                        BoundEnvioker.this.level().getCurrentDifficultyAt(blockpos), MobSpawnType.MOB_SUMMONED,
                        (SpawnGroupData) null, (CompoundTag) null);
                tormentorServant.setTrueOwner(BoundEnvioker.this);
                tormentorServant.setBoundOrigin(blockpos);
                tormentorServant.setLimitedLife(20 * (30 + BoundEnvioker.this.random.nextInt(90)));
                serverlevel.addFreshEntityWithPassengers(tormentorServant);
            }
        }

        protected SoundEvent getSpellPrepareSound() {
            return SoundEvents.EVOKER_PREPARE_SUMMON;
        }

        protected BoundSpell getSpell() {
            return BoundSpell.SUMMON_VEX;
        }
    }

    class EnviokerProjectileSpellGoal extends BoundUseSpellGoal {
        public boolean canUse() {
            if (!super.canUse()) {
                return false;
            } else {
                return Config.allowEnviokerSword
                        && BoundEnvioker.this.getTarget() != null
                        && BoundEnvioker.this.getMainHandItem().getItem() instanceof SwordItem
                        && BoundEnvioker.this.hasLineOfSight(BoundEnvioker.this.getTarget());
            }
        }

        protected int getCastingTime() {
            return 20;
        }

        protected int getCastingInterval() {
            return 20;
        }

        protected void performSpellCasting() {
            LivingEntity livingentity = BoundEnvioker.this.getTarget();
            if (livingentity != null) {
                if (BoundEnvioker.this.getSensing().hasLineOfSight(livingentity)) {
                    com.Polarice3.Goety.common.entities.projectiles.SwordProjectile swordProjectile = new com.Polarice3.Goety.common.entities.projectiles.SwordProjectile(
                            BoundEnvioker.this, BoundEnvioker.this.level(), BoundEnvioker.this.getMainHandItem());
                    double d0 = livingentity.getX() - BoundEnvioker.this.getX();
                    double d1 = livingentity.getY(0.3333333333333333D) - swordProjectile.getY();
                    double d2 = livingentity.getZ() - BoundEnvioker.this.getZ();
                    double d3 = Mth.sqrt((float) (d0 * d0 + d2 * d2));
                    swordProjectile.pickup = net.minecraft.world.entity.projectile.AbstractArrow.Pickup.CREATIVE_ONLY;
                    swordProjectile.shoot(d0, d1 + d3 * (double) 0.2F, d2, 1.6F, 1.0F);
                    BoundEnvioker.this.level().addFreshEntity(swordProjectile);
                    if (!BoundEnvioker.this.isSilent()) {
                        BoundEnvioker.this.playSound(SoundEvents.DROWNED_SHOOT, 1.0F, 1.0F);
                    }
                }
            }

        }

        protected SoundEvent getSpellPrepareSound() {
            return null;
        }

        protected BoundSpell getSpell() {
            return BoundSpell.WOLOLO;
        }
    }

    class EnviokerTramplerSpellGoal extends BoundUseSpellGoal {
        private final TargetingConditions tramplerTargeting = TargetingConditions.forNonCombat().range(16.0D)
                .selector((p_32710_) -> {
                    return p_32710_ instanceof Pillager
                            || p_32710_ instanceof com.Polarice3.Goety.common.entities.ally.illager.PillagerServant;
                });

        public boolean canUse() {
            if (!BoundEnvioker.this.isLeader()) {
                return false;
            } else if (BoundEnvioker.this.getTarget() != null) {
                return false;
            } else if (BoundEnvioker.this.isCastingSpell()) {
                return false;
            } else if (BoundEnvioker.this.tickCount < this.nextAttackTickCount) {
                return false;
            } else if (BoundEnvioker.this.tramplerCool > 0) {
                return false;
            } else if (BoundEnvioker.this.getNearbyCompanions().isEmpty()) {
                return false;
            } else if (this.otherEnviokers().size() < 2) {
                return false;
            } else {
                if (BoundEnvioker.this.getTrueOwner() instanceof Player player) {
                    if (!SEHelper.hasResearch(player, ResearchList.RAVAGING)) {
                        return false;
                    } else if (SEHelper.getGrudgeEntityTypes(player).contains(EntityType.PILLAGER)) {
                        List<Mob> list = BoundEnvioker.this.level().getNearbyEntities(Mob.class,
                                this.tramplerTargeting, BoundEnvioker.this,
                                BoundEnvioker.this.getBoundingBox().inflate(16.0D, 4.0D, 16.0D));
                        if (list.isEmpty()) {
                            return false;
                        } else {
                            BoundEnvioker.this
                                    .setTramplerTarget(list.get(BoundEnvioker.this.random.nextInt(list.size())));
                            return true;
                        }
                    } else if (BoundEnvioker.this.getCommandPosEntity() != null
                            && (BoundEnvioker.this.getCommandPosEntity() instanceof Pillager
                                    || BoundEnvioker.this
                                            .getCommandPosEntity() instanceof com.Polarice3.Goety.common.entities.ally.illager.PillagerServant)
                            && BoundEnvioker.this.getCommandPosEntity().distanceTo(BoundEnvioker.this) <= 16.0D) {
                        BoundEnvioker.this.setTramplerTarget((Mob) BoundEnvioker.this.getCommandPosEntity());
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    return false;
                }
            }
        }

        public boolean canContinueToUse() {
            return BoundEnvioker.this.getTramplerTarget() != null
                    && BoundEnvioker.this.getTramplerTarget().isAlive()
                    && this.otherEnviokers().size() >= 2
                    && BoundEnvioker.this.getTarget() == null
                    && this.attackWarmupDelay > 0;
        }

        @Override
        public void tick() {
            super.tick();
            Mob victim = BoundEnvioker.this.getTramplerTarget();
            if (victim != null && victim.isAlive()) {
                MobUtil.instaLook(BoundEnvioker.this, victim);
                com.Polarice3.Goety.utils.MiscCapHelper.setShakeTime(victim, 20);
                victim.setLastHurtByMob(BoundEnvioker.this);
                victim.getNavigation().stop();
                victim.getMoveControl().strafe(0.0F, 0.0F);
                if (victim.tickCount % 20 == 0) {
                    if (victim.level() instanceof ServerLevel serverLevel) {
                        com.Polarice3.Goety.utils.ServerParticleUtil.addParticlesAroundSelf(serverLevel,
                                ParticleTypes.ENCHANT, victim);
                    }
                }
                Vec3 offset = new Vec3(2, 0, 0);
                Vec3 at = this.groundOf(victim.position().add(offset));
                BoundEnvioker.this.getNavigation().moveTo(at.x, at.y, at.z, 0.75F);
                for (int i = 0; i < this.otherEnviokers().size(); ++i) {
                    BoundEnvioker evokerServant = this.otherEnviokers().get(i);
                    float f = (float) (i + 1) / (this.otherEnviokers().size() + 1);
                    Vec3 offset2 = new Vec3(2, 0, 0).yRot(f * ((float) Math.PI * 2F));
                    Vec3 at2 = this.groundOf(victim.position().add(offset2));
                    evokerServant.getNavigation().moveTo(at2.x, at2.y, at2.z, 0.75F);
                    MobUtil.instaLook(evokerServant, victim);
                    evokerServant.setIsCastingSpell(BoundSpell.DISAPPEAR);
                    evokerServant.spellCastingTickCount = 20;
                }
            }
        }

        public void stop() {
            super.stop();
            this.attackWarmupDelay = 0;
            BoundEnvioker.this.spellCastingTickCount = 0;
            BoundEnvioker.this.setIsCastingSpell(BoundSpell.NONE);
            BoundEnvioker.this.setTramplerTarget(null);
            BoundEnvioker.this.setCommandPosEntity(null);
        }

        private Vec3 groundOf(Vec3 in) {
            BlockPos origin = BlockPos.containing(in);
            BlockPos.MutableBlockPos blockPos = origin.mutable();
            while (!BoundEnvioker.this.level().isEmptyBlock(blockPos)
                    && blockPos.getY() < BoundEnvioker.this.level().getMaxBuildHeight()) {
                blockPos.move(0, 1, 0);
            }
            while (BoundEnvioker.this.level().isEmptyBlock(blockPos.below())
                    && blockPos.getY() > BoundEnvioker.this.level().getMinBuildHeight()) {
                blockPos.move(0, -1, 0);
            }
            return new Vec3(in.x, blockPos.getY(), in.z);
        }

        protected void performSpellCasting() {
            Mob victim = BoundEnvioker.this.getTramplerTarget();
            if (victim != null && victim.isAlive()) {
                Player player = null;
                if (BoundEnvioker.this.getTrueOwner() instanceof Player player1) {
                    player = player1;
                }
                Entity entity = MobUtil.convertTo(victim,
                        com.Polarice3.Goety.common.entities.ModEntityType.TRAMPLER_SERVANT.get(), true, player);
                if (entity instanceof Mob mob) {
                    mob.setYHeadRot(victim.getYHeadRot());
                    mob.setYRot(victim.getYRot());
                    mob.spawnAnim();
                }
                BoundEnvioker.this.tramplerCool = MathHelper
                        .secondsToTicks(com.Polarice3.Goety.config.MobsConfig.EvokerServantRavagedCooldown.get());
                for (BoundEnvioker evokerServant : this.otherEnviokers()) {
                    evokerServant.tramplerCool = MathHelper
                            .secondsToTicks(com.Polarice3.Goety.config.MobsConfig.EvokerServantRavagedCooldown.get());
                }
            }
        }

        public List<BoundEnvioker> otherEnviokers() {
            List<BoundEnvioker> servants = new ArrayList<>();
            for (RaiderServant raider : BoundEnvioker.this.getNearbyCompanions()) {
                if (raider instanceof BoundEnvioker evokerServant) {
                    if (evokerServant.tramplerCool <= 0
                            && evokerServant.getTarget() == null
                            && (!evokerServant.isCastingSpell()
                                    || evokerServant.getCurrentSpell() == BoundSpell.DISAPPEAR)) {
                        servants.add(evokerServant);
                    }
                }
            }
            return servants;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        protected int getCastWarmupTime() {
            return MathHelper.secondsToTicks(30);
        }

        protected int getCastingTime() {
            return MathHelper.secondsToTicks(31);
        }

        protected int getCastingInterval() {
            return 140;
        }

        protected SoundEvent getSpellPrepareSound() {
            return SoundEvents.EVOKER_PREPARE_WOLOLO;
        }

        protected BoundSpell getSpell() {
            return BoundSpell.DISAPPEAR;
        }
    }

    @Override
    public InteractionResult mobInteract(Player pPlayer, InteractionHand pHand) {
        ItemStack itemstack = pPlayer.getItemInHand(pHand);
        Item item = itemstack.getItem();
        ItemStack itemstack2 = this.getMainHandItem();
        if (this.getTrueOwner() != null && pPlayer == this.getTrueOwner()) {
            if (!(pPlayer.getOffhandItem().getItem() instanceof com.Polarice3.Goety.api.items.magic.IWand)) {
                if (item instanceof SwordItem || itemstack.is(ItemTags.SWORDS)) {
                    this.playSound(SoundEvents.ARMOR_EQUIP_GENERIC, 1.0F, 1.0F);
                    this.setItemSlot(EquipmentSlot.MAINHAND, itemstack.copy());
                    this.dropEquipment(EquipmentSlot.MAINHAND, itemstack2);
                    this.setGuaranteedDrop(EquipmentSlot.MAINHAND);
                    for (int i = 0; i < 7; ++i) {
                        double d0 = this.random.nextGaussian() * 0.02D;
                        double d1 = this.random.nextGaussian() * 0.02D;
                        double d2 = this.random.nextGaussian() * 0.02D;
                        this.level().addParticle(ParticleTypes.HAPPY_VILLAGER,
                                this.getRandomX(1.0D), this.getRandomY() + 0.5D, this.getRandomZ(1.0D), d0, d1, d2);
                    }
                    if (!pPlayer.getAbilities().instabuild) {
                        itemstack.shrink(1);
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return super.mobInteract(pPlayer, pHand);
    }

    void setTramplerTarget(@Nullable Mob p_32635_) {
        this.tramplerTarget = p_32635_;
    }

    @Nullable
    Mob getTramplerTarget() {
        return this.tramplerTarget;
    }

    @Override
    public boolean canWearArmor() {
        return true;
    }

    @Override
    public boolean canHaveWeapon() {
        return true;
    }

    @Override
    public boolean isMainWeapon(ItemStack itemStack) {
        return itemStack.getItem() instanceof SwordItem || itemStack.is(ItemTags.SWORDS);
    }
}
