package com.k1sak1.goetyawaken.common.entities.ally;

import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.magic.ModSpells;
import com.Polarice3.Goety.common.magic.SummonSpell;
import com.Polarice3.Goety.common.entities.ally.golem.AbstractGolemServant;
import com.Polarice3.Goety.init.ModMobType;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.common.advancements.ModCriteriaTriggers;
import com.k1sak1.goetyawaken.common.entities.projectiles.IceBall;
import com.k1sak1.goetyawaken.common.entities.projectiles.GolemIceSpear;
import com.k1sak1.goetyawaken.common.entities.projectiles.GolemIceSpike;
import com.k1sak1.goetyawaken.common.entities.projectiles.MelonSeed;
import com.k1sak1.goetyawaken.common.entities.projectiles.SnowGolemSnowball;
import com.k1sak1.goetyawaken.common.items.ModItems;
import com.k1sak1.goetyawaken.config.AttributesConfig;
import com.k1sak1.goetyawaken.init.ModAttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.EnumSet;
import java.util.UUID;

public class SnowGolemServant extends AbstractGolemServant implements RangedAttackMob {
    public static final int BODY_SNOW = 0;
    public static final int BODY_POWDER = 1;
    public static final int HEAD_NONE = 0;
    public static final int HEAD_PUMPKIN = 1;
    public static final int HEAD_MELON = 2;
    public static final int HEAD_ICE = 3;
    public static final int HEAD_PACKED_ICE = 4;
    public static final int HEAD_BLUE_ICE = 5;
    private static final EntityDataAccessor<Byte> DATA_BODY = SynchedEntityData
            .defineId(SnowGolemServant.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> DATA_HEAD = SynchedEntityData
            .defineId(SnowGolemServant.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> DATA_SHOOT_TICKS = SynchedEntityData
            .defineId(SnowGolemServant.class, EntityDataSerializers.INT);
    private static final UUID HEAD_ARMOR_MODIFIER_ID = UUID.fromString("3f6a1d2e-9b4c-4e7a-8d1f-5c2b7a6e9f10");
    private static final double MELON_SEED_SPEED = 1.2D;
    private static final double MELON_SEED_GRAVITY = 0.03D;
    private static final double MELON_SEED_DRAG = 0.99D;
    private static final int MELON_SEED_MAX_SIM_TICKS = 400;
    private Vec3 hopVelocity = Vec3.ZERO;

    public SnowGolemServant(EntityType<? extends SnowGolemServant> type, Level level) {
        super(type, level);
        this.updateHeadDependentState();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_BODY, (byte) BODY_SNOW);
        this.entityData.define(DATA_HEAD, (byte) HEAD_PUMPKIN);
        this.entityData.define(DATA_SHOOT_TICKS, 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SnowGolemRangedAttackGoal(this));
        this.goalSelector.addGoal(6, new GroundStrollGoal(this, 1.0D, 1.0E-5F));
        this.goalSelector.addGoal(7, new MelonKeepOnJumpingGoal(this));
        this.goalSelector.addGoal(8, new MelonRandomDirectionGoal(this));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
    }

    @Override
    public void followGoal() {
        this.goalSelector.addGoal(5, new GroundFollowGoal(this, this.getFollowSpeed(), 10.0F, 2.0F));
        this.goalSelector.addGoal(5, new MelonFollowGoal(this, 10.0F, 2.0F));
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return net.minecraft.world.entity.Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, AttributesConfig.SnowGolemServantHealth.get())
                .add(Attributes.MOVEMENT_SPEED, AttributesConfig.SnowGolemServantMovementSpeed.get())
                .add(Attributes.ATTACK_DAMAGE, AttributesConfig.SnowGolemServantDamage.get())
                .add(Attributes.FOLLOW_RANGE, AttributesConfig.SnowGolemServantFollowRange.get())
                .add(Attributes.ARMOR, AttributesConfig.SnowGolemServantArmor.get())
                .add(Attributes.ARMOR_TOUGHNESS, AttributesConfig.SnowGolemServantArmorToughness.get())
                .add(Attributes.KNOCKBACK_RESISTANCE, AttributesConfig.SnowGolemServantKnockbackResistance.get())
                .add(Attributes.ATTACK_KNOCKBACK, AttributesConfig.SnowGolemServantAttackKnockback.get())
                .add(ModAttributeRegistry.SPELL_BOUNCE.get(), 0.0D);
    }

    @Override
    public void setConfigurableAttributes() {
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH),
                AttributesConfig.SnowGolemServantHealth.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MOVEMENT_SPEED),
                AttributesConfig.SnowGolemServantMovementSpeed.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ATTACK_DAMAGE),
                AttributesConfig.SnowGolemServantDamage.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.FOLLOW_RANGE),
                AttributesConfig.SnowGolemServantFollowRange.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR), AttributesConfig.SnowGolemServantArmor.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR_TOUGHNESS),
                AttributesConfig.SnowGolemServantArmorToughness.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.KNOCKBACK_RESISTANCE),
                AttributesConfig.SnowGolemServantKnockbackResistance.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ATTACK_KNOCKBACK),
                AttributesConfig.SnowGolemServantAttackKnockback.get());
        this.updateSpellBounce();
    }

    @Override
    public MobType getMobType() {
        return ModMobType.FROST;
    }

    public int getBodyType() {
        return this.entityData.get(DATA_BODY);
    }

    public void setBodyType(int body) {
        this.entityData.set(DATA_BODY, (byte) Mth.clamp(body, BODY_SNOW, BODY_POWDER));
    }

    public boolean isPowderBody() {
        return this.getBodyType() == BODY_POWDER;
    }

    public int getHeadType() {
        return this.entityData.get(DATA_HEAD);
    }

    public void setHeadType(int head) {
        int clamped = Mth.clamp(head, HEAD_NONE, HEAD_BLUE_ICE);
        this.entityData.set(DATA_HEAD, (byte) clamped);
        if (!this.level().isClientSide && isIceHead(clamped)
                && this.getTrueOwner() instanceof ServerPlayer serverPlayer) {
            ModCriteriaTriggers.COOLHEADED.trigger(serverPlayer);
        }
    }

    private static boolean isIceHead(int head) {
        return head == HEAD_ICE || head == HEAD_PACKED_ICE || head == HEAD_BLUE_ICE;
    }

    public boolean isMelonHead() {
        return this.getHeadType() == HEAD_MELON;
    }

    public int getShootTicks() {
        return this.entityData.get(DATA_SHOOT_TICKS);
    }

    public void setShootTicks(int ticks) {
        this.entityData.set(DATA_SHOOT_TICKS, Math.max(0, ticks));
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_HEAD.equals(key)) {
            this.updateHeadDependentState();
        }
    }

    private void updateHeadDependentState() {
        this.updateMovementControl();
        this.updateSpellBounce();
        this.updateHeadArmor();
    }

    private void updateHeadArmor() {
        AttributeInstance armor = this.getAttribute(Attributes.ARMOR);
        if (armor == null) {
            return;
        }
        armor.removeModifier(HEAD_ARMOR_MODIFIER_ID);
        int bonus = switch (this.getHeadType()) {
            case HEAD_ICE, HEAD_PACKED_ICE -> 1;
            case HEAD_BLUE_ICE -> 2;
            default -> 0;
        };
        if (bonus > 0) {
            armor.addTransientModifier(new AttributeModifier(HEAD_ARMOR_MODIFIER_ID,
                    "snow_golem_head_armor", bonus, AttributeModifier.Operation.ADDITION));
        }
    }

    private void updateMovementControl() {
        if (this.isMelonHead()) {
            if (!(this.moveControl instanceof SnowGolemSlimeMoveControl)) {
                this.moveControl = new SnowGolemSlimeMoveControl(this);
            }
        } else if (this.moveControl instanceof SnowGolemSlimeMoveControl) {
            this.moveControl = new MoveControl(this);
        }
    }

    private void updateSpellBounce() {
        AttributeInstance attribute = this.getAttribute(ModAttributeRegistry.SPELL_BOUNCE.get());
        if (attribute != null) {
            attribute.setBaseValue(this.isMelonHead() ? 4.0D : 0.0D);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Body", (byte) this.getBodyType());
        tag.putByte("Head", (byte) this.getHeadType());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Body")) {
            this.entityData.set(DATA_BODY, tag.getByte("Body"));
        }
        if (tag.contains("Head")) {
            this.entityData.set(DATA_HEAD, tag.getByte("Head"));
        }
        this.updateHeadDependentState();
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide && this.getShootTicks() > 0) {
            this.setShootTicks(this.getShootTicks() - 1);
        }
        super.tick();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            return;
        }
        if (this.level().getBiome(this.blockPosition()).is(BiomeTags.SNOW_GOLEM_MELTS)
                && !this.hasFrostOwner()) {
            this.hurt(this.damageSources().onFire(), 1.0F);
        }
        if (!ForgeEventFactory.getMobGriefingEvent(this.level(), this)) {
            return;
        }
        BlockState snow = Blocks.SNOW.defaultBlockState();
        for (int i = 0; i < 4; ++i) {
            int x = Mth.floor(this.getX() + (float) (i % 2 * 2 - 1) * 0.25F);
            int y = Mth.floor(this.getY());
            int z = Mth.floor(this.getZ() + (float) (i / 2 % 2 * 2 - 1) * 0.25F);
            BlockPos pos = new BlockPos(x, y, z);
            if (this.level().isEmptyBlock(pos) && snow.canSurvive(this.level(), pos)) {
                this.level().setBlockAndUpdate(pos, snow);
                this.level().gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(this, snow));
            }
        }
    }

    @Override
    protected void jumpFromGround() {
        super.jumpFromGround();
        if (this.hopVelocity.lengthSqr() > 0.0D) {
            Vec3 delta = this.getDeltaMovement();
            this.setDeltaMovement(this.hopVelocity.x, delta.y, this.hopVelocity.z);
            this.hopVelocity = Vec3.ZERO;
        }
    }

    @Override
    public boolean isSensitiveToWater() {
        return true;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    private boolean hasFrostOwner() {
        LivingEntity owner = this.getTrueOwner();
        return owner != null && (CuriosFinder.hasFrostCrown(owner) || CuriosFinder.hasFrostRobes(owner)
                || CuriosFinder.hasFrostSet(owner) || this.hasFrostPower(owner));
    }

    private boolean hasFrostPower(LivingEntity owner) {
        return ModSpells.FROSTBORN instanceof SummonSpell spell && spell.FrostPower(owner);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player != this.getTrueOwner()) {
            return super.mobInteract(player, hand);
        }
        if (stack.is(Items.SHEARS) && this.getHeadType() != HEAD_NONE) {
            return this.shearHead(player, stack, hand);
        }
        if (this.getHeadType() == HEAD_NONE) {
            int head = this.getHeadTypeForItem(stack);
            if (head != HEAD_NONE) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                this.setHeadType(head);
                this.playSound(SoundEvents.SNOW_GOLEM_SHEAR, 1.0F, 1.0F);
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
        }
        if (this.getHealth() < this.getMaxHealth()) {
            if (stack.is(Items.SNOWBALL)) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                this.heal(2.0F);
                this.playSound(SoundEvents.SNOW_BREAK, 0.6F, 1.0F);
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
            if (stack.is(Items.SNOW_BLOCK)) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                this.heal(8.0F);
                this.playSound(SoundEvents.SNOW_BREAK, 0.8F, 1.0F);
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
            if (stack.is(Items.POWDER_SNOW_BUCKET)) {
                if (!this.level().isClientSide && !player.getAbilities().instabuild) {
                    stack.shrink(1);
                    ItemStack bucket = new ItemStack(Items.BUCKET);
                    if (!player.getInventory().add(bucket)) {
                        player.drop(bucket, false);
                    }
                }
                this.heal(8.0F);
                this.playSound(SoundEvents.SNOW_BREAK, 0.8F, 1.0F);
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
        }
        return super.mobInteract(player, hand);
    }

    private InteractionResult shearHead(Player player, ItemStack stack, InteractionHand hand) {
        ItemStack drop = switch (this.getHeadType()) {
            case HEAD_PUMPKIN -> new ItemStack(Items.CARVED_PUMPKIN);
            case HEAD_MELON -> new ItemStack(ModItems.CARVED_MELON.get());
            case HEAD_ICE -> new ItemStack(Blocks.ICE);
            case HEAD_PACKED_ICE -> new ItemStack(Blocks.PACKED_ICE);
            case HEAD_BLUE_ICE -> new ItemStack(Blocks.BLUE_ICE);
            default -> ItemStack.EMPTY;
        };
        if (!this.level().isClientSide) {
            this.setHeadType(HEAD_NONE);
            if (!drop.isEmpty()) {
                this.spawnAtLocation(drop, 1.7F);
            }
        }
        this.playSound(SoundEvents.SNOW_GOLEM_SHEAR, 1.0F, 1.0F);
        if (!player.getAbilities().instabuild) {
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    private int getHeadTypeForItem(ItemStack stack) {
        if (stack.is(Items.CARVED_PUMPKIN)) {
            return HEAD_PUMPKIN;
        }
        if (stack.is(ModItems.CARVED_MELON.get())) {
            return HEAD_MELON;
        }
        if (stack.is(Blocks.ICE.asItem())) {
            return HEAD_ICE;
        }
        if (stack.is(Blocks.PACKED_ICE.asItem())) {
            return HEAD_PACKED_ICE;
        }
        if (stack.is(Blocks.BLUE_ICE.asItem())) {
            return HEAD_BLUE_ICE;
        }
        return HEAD_NONE;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        switch (this.getHeadType()) {
            case HEAD_MELON -> {
                MelonSeed seed = new MelonSeed(this.level(), this);
                this.shootMelonSeed(seed, target);
                this.level().addFreshEntity(seed);
            }
            case HEAD_ICE -> {
                IceBall ball = new IceBall(this.level(), this);
                ball.setExtraDamage(this.getIceExtraDamage());
                this.shootIceProjectile(ball, target);
                this.level().addFreshEntity(ball);
            }
            case HEAD_PACKED_ICE -> {
                GolemIceSpike spike = new GolemIceSpike(this, this.level());
                spike.setExtraDamage(this.getIceExtraDamage());
                this.shootIceProjectile(spike, target);
                this.level().addFreshEntity(spike);
            }
            case HEAD_BLUE_ICE -> {
                GolemIceSpear spear = new GolemIceSpear(this, this.level());
                spear.setExtraDamage(this.getIceExtraDamage());
                this.shootIceProjectile(spear, target);
                this.level().addFreshEntity(spear);
            }
            default -> {
                SnowGolemSnowball snowball = new SnowGolemSnowball(this.level(), this);
                this.shootProjectile(snowball, target);
                this.level().addFreshEntity(snowball);
            }
        }
        this.playSound(SoundEvents.SNOW_GOLEM_SHOOT, 1.0F,
                0.4F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
    }

    private void shootProjectile(Projectile projectile, LivingEntity target) {
        double dy = target.getEyeY() - 1.1D;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double d1 = dy - projectile.getY();
        double d2 = Math.sqrt(dx * dx + dz * dz) * 0.2D;
        projectile.shoot(dx, d1 + d2, dz, 1.6F, 12.0F);
    }

    private void shootMelonSeed(MelonSeed seed, LivingEntity target) {
        Vec3 start = seed.position();
        double dx = target.getX() - start.x;
        double dz = target.getZ() - start.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY(0.5D) - start.y;
        if (horizontal < 1.0E-4D) {
            seed.shoot(0.0D, dy >= 0.0D ? 1.0D : -1.0D, 0.0D, (float) MELON_SEED_SPEED, 0.0F);
            return;
        }
        double ux = dx / horizontal;
        double uz = dz / horizontal;
        double pitch = solveMelonSeedPitch(horizontal, dy);
        double cos = Math.cos(pitch);
        seed.shoot(ux * cos, Math.sin(pitch), uz * cos, (float) MELON_SEED_SPEED, 0.0F);
    }

    private static double solveMelonSeedPitch(double distance, double height) {
        double low = -1.2D;
        double high = 1.2D;
        double lowHeight = simulateMelonSeedHeight(low, distance);
        double highHeight = simulateMelonSeedHeight(high, distance);
        if (Double.isNaN(lowHeight) || Double.isNaN(highHeight)) {
            return Math.atan2(height, distance);
        }
        if (lowHeight > height) {
            return low;
        }
        if (highHeight < height) {
            return Math.atan2(height, distance);
        }
        for (int i = 0; i < 24; ++i) {
            double mid = (low + high) * 0.5D;
            double midHeight = simulateMelonSeedHeight(mid, distance);
            if (Double.isNaN(midHeight) || midHeight < height) {
                low = mid;
            } else {
                high = mid;
            }
        }
        return (low + high) * 0.5D;
    }

    private static double simulateMelonSeedHeight(double pitch, double distance) {
        double vx = Math.cos(pitch) * MELON_SEED_SPEED;
        double vy = Math.sin(pitch) * MELON_SEED_SPEED;
        double travelled = 0.0D;
        double height = 0.0D;
        for (int i = 0; i < MELON_SEED_MAX_SIM_TICKS; ++i) {
            travelled += vx;
            height += vy;
            if (travelled >= distance) {
                return height;
            }
            vx *= MELON_SEED_DRAG;
            vy = vy * MELON_SEED_DRAG - MELON_SEED_GRAVITY;
        }
        return Double.NaN;
    }

    private void shootIceProjectile(Projectile projectile, LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dy = target.getY(0.3333333333333333D) - projectile.getY();
        double dz = target.getZ() - this.getZ();
        projectile.shoot(dx, dy, dz, 1.6F, 1.0F);
    }

    private float getIceExtraDamage() {
        float bonus = this.isPowderBody() ? 1.5F : 0.0F;
        return Math.max(1.0F, (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) - 1) + bonus;
    }

    public int getJumpDelay() {
        if (this.getTarget() != null) {
            return 1 + this.getRandom().nextInt(3);
        }
        if (this.isFollowing() && this.getTrueOwner() != null) {
            return this.getRandom().nextInt(2);
        }
        return 10 + this.getRandom().nextInt(20);
    }

    private void steer(Vec3 target, double speed) {
        if (this.moveControl instanceof SnowGolemSlimeMoveControl control) {
            double dx = target.x - this.getX();
            double dz = target.z - this.getZ();
            float yRot = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            control.setDirection(yRot, false);
            control.setWantedMovement(speed);
        }
    }

    private void moveTowardTarget(LivingEntity target) {
        if (this.moveControl instanceof SnowGolemSlimeMoveControl) {
            this.steer(target.position(), 1.0D);
        } else {
            this.getNavigation().moveTo(target, 1.25D);
        }
    }

    private void stopCombatMovement() {
        this.getNavigation().stop();
        if (this.moveControl instanceof SnowGolemSlimeMoveControl control) {
            control.stop();
        }
    }

    @Override
    public boolean moveToPatrolPoint(BlockPos pos, double speed) {
        if (this.isMelonHead()) {
            this.steer(Vec3.atCenterOf(pos), speed);
            return true;
        }
        return super.moveToPatrolPoint(pos, speed);
    }

    @Override
    public void commandMode() {
        if (this.isMelonHead() && this.isCommanded()) {
            Entity commandEntity = this.getCommandPosEntity();
            BlockPos commandPos = this.getCommandPos();
            if (commandEntity != null) {
                this.steer(commandEntity.position(), this.getCommandSpeed());
            } else if (commandPos != null) {
                this.steer(Vec3.atCenterOf(commandPos), this.getCommandSpeed());
            }
            this.setCommandTick(this.getCommandTick() - 1);
            if (this.getCommandTick() <= 0
                    || (commandPos != null && this.distanceToSqr(Vec3.atCenterOf(commandPos)) < 1.0D)) {
                this.setCommandPos(null);
                this.setCommandPosEntity(null);
            }
            return;
        }
        super.commandMode();
    }

    @Override
    public Component getName() {
        Component custom = this.getCustomName();
        if (custom != null) {
            return custom;
        }
        String key;
        if (this.isMelonHead()) {
            key = this.isPowderBody()
                    ? "entity.goetyawaken.snow_golem_servant.powder_melon"
                    : "entity.goetyawaken.snow_golem_servant.melon";
        } else {
            key = this.isPowderBody()
                    ? "entity.goetyawaken.snow_golem_servant.powder"
                    : "entity.goetyawaken.snow_golem_servant.snow";
        }
        return Component.translatable(key);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SNOW_GOLEM_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SNOW_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SNOW_GOLEM_DEATH;
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return 1.7F;
    }

    private static class SnowGolemRangedAttackGoal extends Goal {
        private static final double ATTACK_RANGE_SQR = 100.0D;
        private final SnowGolemServant golem;
        private int attackTime = 20;
        private int seeTime;

        private SnowGolemRangedAttackGoal(SnowGolemServant golem) {
            this.golem = golem;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.golem.getTarget();
            return target != null && target.isAlive() && this.golem.canAttack(target);
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.golem.getTarget();
            return target != null && target.isAlive() && this.golem.canAttack(target);
        }

        @Override
        public void start() {
            this.attackTime = 20;
            this.seeTime = 0;
        }

        @Override
        public void stop() {
            this.attackTime = 20;
            this.seeTime = 0;
            this.golem.stopCombatMovement();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = this.golem.getTarget();
            if (target == null) {
                return;
            }
            double distanceSqr = this.golem.distanceToSqr(target);
            boolean hasLineOfSight = this.golem.getSensing().hasLineOfSight(target);
            if (hasLineOfSight) {
                ++this.seeTime;
            } else {
                this.seeTime = 0;
            }
            if (distanceSqr > ATTACK_RANGE_SQR || this.seeTime < 5) {
                this.golem.moveTowardTarget(target);
            } else {
                this.golem.stopCombatMovement();
            }
            this.golem.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (distanceSqr <= ATTACK_RANGE_SQR && hasLineOfSight) {
                if (this.attackTime == 3) {
                    this.golem.setShootTicks(7);
                }
                if (--this.attackTime <= 0) {
                    this.golem.performRangedAttack(target, 0.0F);
                    this.attackTime = 20;
                }
            } else {
                this.attackTime = 20;
            }
        }
    }

    private static class GroundFollowGoal extends Summoned.FollowOwnerGoal {
        private final SnowGolemServant golem;

        private GroundFollowGoal(SnowGolemServant golem, double speed, float startDistance,
                float stopDistance) {
            super(golem, speed, startDistance, stopDistance);
            this.golem = golem;
        }

        @Override
        public boolean canUse() {
            return !this.golem.isMelonHead() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !this.golem.isMelonHead() && super.canContinueToUse();
        }
    }

    private static class MelonFollowGoal extends Goal {
        private final SnowGolemServant golem;
        private final float startDistance;
        private final float stopDistance;
        private LivingEntity owner;

        private MelonFollowGoal(SnowGolemServant golem, float startDistance, float stopDistance) {
            this.golem = golem;
            this.startDistance = startDistance;
            this.stopDistance = stopDistance;
            this.setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!this.golem.isMelonHead()) {
                return false;
            }
            LivingEntity owner = this.golem.getTrueOwner();
            if (owner == null || owner.isSpectator()) {
                return false;
            }
            if (this.golem.distanceToSqr(owner) < (double) Mth.square(this.startDistance)) {
                return false;
            }
            if (!this.golem.isFollowing() || this.golem.isCommanded()) {
                return false;
            }
            if (this.golem.getTarget() != null) {
                return false;
            }
            this.owner = owner;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.owner != null && this.golem.isMelonHead() && this.golem.getTarget() == null
                    && !this.golem.isCommanded()
                    && this.golem.distanceToSqr(this.owner) > (double) Mth.square(this.stopDistance);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.owner != null) {
                this.golem.getLookControl().setLookAt(this.owner, 10.0F, 10.0F);
                this.golem.steer(this.owner.position(), 1.0D);
            }
        }
    }

    private static class GroundStrollGoal extends WaterAvoidingRandomStrollGoal {
        private final SnowGolemServant golem;

        private GroundStrollGoal(SnowGolemServant golem, double speed, float probability) {
            super(golem, speed, probability);
            this.golem = golem;
        }

        @Override
        public boolean canUse() {
            return !this.golem.isMelonHead() && super.canUse();
        }
    }

    private static class MelonKeepOnJumpingGoal extends Goal {
        private final SnowGolemServant golem;

        private MelonKeepOnJumpingGoal(SnowGolemServant golem) {
            this.golem = golem;
            this.setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!this.golem.isMelonHead() || this.golem.isPassenger() || this.golem.isStaying()) {
                return false;
            }
            return this.golem.getTarget() == null
                    && (this.golem.getTrueOwner() == null || this.golem.isWandering());
        }

        @Override
        public void tick() {
            if (this.golem.moveControl instanceof SnowGolemSlimeMoveControl control) {
                control.setWantedMovement(1.0D);
            }
        }
    }

    private static class MelonRandomDirectionGoal extends Goal {
        private final SnowGolemServant golem;
        private float chosenDegrees;
        private int nextRandomizeTime;

        private MelonRandomDirectionGoal(SnowGolemServant golem) {
            this.golem = golem;
            this.setFlags(EnumSet.of(Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!this.golem.isMelonHead() || this.golem.getTarget() != null) {
                return false;
            }
            if (this.golem.isPatrolling()) {
                return false;
            }
            if (this.golem.getTrueOwner() != null && !this.golem.isWandering()) {
                return false;
            }
            if (!this.golem.onGround() && !this.golem.isInWater() && !this.golem.isInLava()
                    && !this.golem.hasEffect(MobEffects.LEVITATION)) {
                return false;
            }
            return this.golem.moveControl instanceof SnowGolemSlimeMoveControl;
        }

        @Override
        public void tick() {
            if (--this.nextRandomizeTime <= 0) {
                this.nextRandomizeTime = this.adjustedTickDelay(40 + this.golem.getRandom().nextInt(60));
                this.chosenDegrees = (float) this.golem.getRandom().nextInt(360);
            }
            if (this.golem.moveControl instanceof SnowGolemSlimeMoveControl control) {
                control.setDirection(this.chosenDegrees, false);
                control.setWantedMovement(1.0D);
            }
        }
    }

    private static class SnowGolemSlimeMoveControl extends MoveControl {
        private static final float HOP_SPEED_MULTIPLIER = 1.7F;
        private final SnowGolemServant golem;
        private float yRot;
        private int jumpDelay;

        private SnowGolemSlimeMoveControl(SnowGolemServant golem) {
            super(golem);
            this.golem = golem;
            this.yRot = 180.0F * golem.getYRot() / (float) Math.PI;
        }

        public void setDirection(float rotation, boolean aggressive) {
            this.yRot = rotation;
        }

        public void setWantedMovement(double speed) {
            this.speedModifier = speed;
            this.operation = Operation.MOVE_TO;
        }

        public void stop() {
            this.operation = Operation.WAIT;
            this.speedModifier = 0.0D;
            this.golem.hopVelocity = Vec3.ZERO;
        }

        @Override
        public void tick() {
            this.mob.setYRot(this.rotlerp(this.mob.getYRot(), this.yRot, 90.0F));
            this.mob.yBodyRot = this.mob.getYRot();
            if (this.golem.getTarget() == null) {
                this.mob.yHeadRot = this.mob.getYRot();
            }
            this.golem.hopVelocity = Vec3.ZERO;
            if (this.operation != Operation.MOVE_TO) {
                this.golem.setSpeed(0.0F);
                return;
            }
            this.operation = Operation.WAIT;
            if (!this.mob.onGround()) {
                this.golem.setSpeed(0.0F);
                return;
            }
            this.golem.setSpeed(0.0F);
            if (this.jumpDelay-- > 0) {
                return;
            }
            this.jumpDelay = this.golem.getJumpDelay();
            float hopSpeed = HOP_SPEED_MULTIPLIER
                    * (float) this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)
                    * (float) Math.min(this.speedModifier, 1.0D);
            Vec3 look = Vec3.directionFromRotation(0.0F, this.mob.getYRot());
            this.golem.hopVelocity = new Vec3(look.x * hopSpeed, 0.0D, look.z * hopSpeed);
            this.golem.getJumpControl().jump();
        }
    }
}
