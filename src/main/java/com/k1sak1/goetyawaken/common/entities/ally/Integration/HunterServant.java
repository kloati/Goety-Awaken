package com.k1sak1.goetyawaken.common.entities.ally.Integration;

import baguchan.hunters_return.entity.projectile.BoomerangEntity;
import baguchan.hunters_return.init.HunterItems;
import baguchan.hunters_return.init.HunterSounds;
import baguchan.hunters_return.item.BoomerangItem;
import baguchan.hunters_return.utils.HunterConfigUtils;
import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.SEHelper;
import com.k1sak1.goetyawaken.common.entities.ai.hunter.DoSleepingGoal;
import com.k1sak1.goetyawaken.common.entities.ai.hunter.HunterServantBoomerangGoal;
import com.k1sak1.goetyawaken.common.entities.ai.hunter.HunterServantBoomerangPickupGoal;
import com.k1sak1.goetyawaken.common.entities.ai.hunter.HunterServantDodgeGoal;
import com.k1sak1.goetyawaken.common.entities.ai.hunter.HunterServantDodgeMoveControl;
import com.k1sak1.goetyawaken.common.entities.ai.hunter.HunterServantHornGoal;
import com.k1sak1.goetyawaken.common.entities.ai.hunter.HunterServantHuntGoal;
import com.k1sak1.goetyawaken.common.entities.ai.hunter.HunterServantMeleeGoal;
import com.k1sak1.goetyawaken.common.entities.ai.hunter.HunterServantMiniCrossbowGoal;
import com.k1sak1.goetyawaken.common.entities.ai.hunter.SleepOnBedGoal;
import com.k1sak1.goetyawaken.common.entities.ai.hunter.WakeUpGoal;
import com.k1sak1.goetyawaken.config.AttributesConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class HunterServant extends AbstractIllagerServant implements CrossbowAttackMob, RangedAttackMob {
    private static final int ATTACK_ANIMATION_LENGTH = 18;
    private static final int SHOOT_ANIMATION_LENGTH = 20;
    private static final int THROWN_ANIMATION_LENGTH = 18;
    private static final int HUNTING_COOLDOWN = 300;
    private static final int HORN_COOLDOWN = 600;
    private static final int HORN_USE_TIME = 20;
    private static final int HORN_RANGE = 30;
    private static final int HORN_BUFF_TIME = 300;
    private static final float OWNER_DROP_CHANCE = 2.0F;
    private static final float PICKED_UP_BOOMERANG_DROP_CHANCE = 0.085F;
    private static final float EAT_CHANCE = 0.005F;

    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> DATA_CHARGING_CROSSBOW = net.minecraft.network.syncher.SynchedEntityData
            .defineId(HunterServant.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> DATA_COLD = net.minecraft.network.syncher.SynchedEntityData
            .defineId(HunterServant.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);

    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState shootAnimationState = new AnimationState();
    public final AnimationState chargeAnimationState = new AnimationState();
    public final AnimationState thrownAnimationState = new AnimationState();

    private int huntingCooldown;
    private int hornCooldown;
    private int attackAnimationTick;
    private int shootAnimationTick;
    private int thrownAnimationTick;

    public HunterServant(EntityType<? extends AbstractIllagerServant> entityType, Level level) {
        super(entityType, level);
        ((GroundPathNavigation) this.getNavigation()).setCanOpenDoors(true);
        this.moveControl = new HunterServantDodgeMoveControl(this);
        this.setCanPickUpLoot(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MOVEMENT_SPEED, AttributesConfig.HunterServantMovementSpeed.get())
                .add(Attributes.FOLLOW_RANGE, AttributesConfig.HunterServantFollowRange.get())
                .add(Attributes.MAX_HEALTH, AttributesConfig.HunterServantHealth.get())
                .add(Attributes.ARMOR, AttributesConfig.HunterServantArmor.get())
                .add(Attributes.ATTACK_DAMAGE, AttributesConfig.HunterServantDamage.get())
                .add(Attributes.ARMOR_TOUGHNESS, AttributesConfig.HunterServantArmorToughness.get());
    }

    @Override
    public void setConfigurableAttributes() {
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH), AttributesConfig.HunterServantHealth.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ATTACK_DAMAGE),
                AttributesConfig.HunterServantDamage.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MOVEMENT_SPEED),
                AttributesConfig.HunterServantMovementSpeed.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.FOLLOW_RANGE),
                AttributesConfig.HunterServantFollowRange.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR), AttributesConfig.HunterServantArmor.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR_TOUGHNESS),
                AttributesConfig.HunterServantArmorToughness.get());
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_CHARGING_CROSSBOW, false);
        this.entityData.define(DATA_COLD, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new WakeUpGoal(this));
        this.goalSelector.addGoal(0, new DoSleepingGoal(this));
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(0, new HunterServantHornGoal(this));
        this.goalSelector.addGoal(0, new HunterServantDodgeGoal(this));
        this.goalSelector.addGoal(1, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(4, new HunterServantMiniCrossbowGoal(this, 1.1D, 9.0F));
        this.goalSelector.addGoal(4, new RangedBowAttackGoal<>(this, 1.1D, 50, 16.0F));
        this.goalSelector.addGoal(4, new HunterServantBoomerangGoal(this, 50, 16.0F));
        this.goalSelector.addGoal(4, new HunterServantMeleeGoal(this, 1.15D, 12, 18, 6));
        this.goalSelector.addGoal(5, new SleepOnBedGoal(this, 1.0D, 12));
        this.goalSelector.addGoal(6, new HunterServantBoomerangPickupGoal(this));
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
        this.targetSelector.addGoal(1, (new HurtByTargetGoal(this, RaiderServant.class))
                .setAlertOthers(AbstractIllagerServant.class));
        this.targetSelector.addGoal(5, new HunterServantHuntGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            if (this.attackAnimationTick < ATTACK_ANIMATION_LENGTH) {
                ++this.attackAnimationTick;
            } else {
                this.attackAnimationState.stop();
            }
            if (this.shootAnimationTick < SHOOT_ANIMATION_LENGTH) {
                ++this.shootAnimationTick;
            } else {
                this.shootAnimationState.stop();
            }
            if (this.thrownAnimationTick < THROWN_ANIMATION_LENGTH) {
                ++this.thrownAnimationTick;
            } else {
                this.thrownAnimationState.stop();
            }
            boolean charging = this.getMainHandItem().getItem() instanceof BowItem && this.isAggressive()
                    && this.shootAnimationTick >= SHOOT_ANIMATION_LENGTH;
            if (charging) {
                if (!this.chargeAnimationState.isStarted()) {
                    this.chargeAnimationState.start(this.tickCount);
                }
            } else {
                this.chargeAnimationState.stop();
            }
        } else {
            if (this.huntingCooldown > 0) {
                --this.huntingCooldown;
            }
            if (this.hornCooldown > 0) {
                --this.hornCooldown;
            }
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.getHealth() >= this.getMaxHealth() || this.isUsingItem() || !this.getOffhandItem().isEmpty()) {
            return;
        }
        if (this.getMainHandItem().getItem() instanceof BowItem && this.getTarget() != null) {
            return;
        }
        if (this.random.nextFloat() >= EAT_CHANCE) {
            return;
        }
        ItemStack food = this.findFood();
        if (!food.isEmpty()) {
            this.setItemSlot(EquipmentSlot.OFFHAND, food);
            this.startUsingItem(InteractionHand.OFF_HAND);
        }
    }

    private ItemStack findFood() {
        for (ItemStack stack : this.itemsInInv(this::canEatFood)) {
            return stack.split(1);
        }
        return ItemStack.EMPTY;
    }

    private boolean canEatFood(ItemStack stack) {
        return this.validFood(stack) && this.canEat(stack);
    }

    @Override
    public ItemStack eat(Level level, ItemStack food) {
        FoodProperties properties = food.getFoodProperties(this);
        if (!level.isClientSide && properties != null) {
            this.heal((float) properties.getNutrition());
        }
        return super.eat(level, food);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 4) {
            this.attackAnimationTick = 0;
            this.attackAnimationState.start(this.tickCount);
        } else if (id == 61) {
            this.shootAnimationTick = 0;
            this.shootAnimationState.start(this.tickCount);
        } else if (id == 62) {
            this.thrownAnimationTick = 0;
            this.thrownAnimationState.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Cold", this.isCold());
        tag.putInt("HuntingCooldown", this.huntingCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Cold")) {
            this.setCold(tag.getBoolean("Cold"));
        }
        this.huntingCooldown = tag.getInt("HuntingCooldown");
        this.setCanPickUpLoot(true);
    }

    @Override
    public boolean canFreeze() {
        return !this.isCold() && super.canFreeze();
    }

    public boolean isCold() {
        return this.entityData.get(DATA_COLD);
    }

    public void setCold(boolean cold) {
        this.entityData.set(DATA_COLD, cold);
    }

    public int getHuntingCooldown() {
        return this.huntingCooldown;
    }

    public void setHuntingCooldown(int cooldown) {
        this.huntingCooldown = cooldown;
    }

    public boolean canHunt(LivingEntity target) {
        if (!(target instanceof Animal animal) || animal.isBaby()) {
            return false;
        }
        if (!HunterConfigUtils.isWhitelistedEntity(animal.getType())) {
            return false;
        }
        LivingEntity owner = this.getTrueOwner();
        return owner == null || !SEHelper.isAlly(owner, animal);
    }

    @Override
    public boolean canPickUpLoot() {
        return true;
    }

    @Override
    public boolean wantsToPickUp(ItemStack stack) {
        if (this.canPickUpBoomerang() && stack.getItem() instanceof BoomerangItem) {
            return true;
        }
        return super.wantsToPickUp(stack);
    }

    @Override
    protected void pickUpItem(ItemEntity itemEntity) {
        ItemStack stack = itemEntity.getItem();
        if (this.canPickUpBoomerang() && stack.getItem() instanceof BoomerangItem) {
            this.onItemPickup(itemEntity);
            this.take(itemEntity, stack.getCount());
            this.setItemSlot(EquipmentSlot.OFFHAND, stack.copy());
            this.setDropChance(EquipmentSlot.OFFHAND, PICKED_UP_BOOMERANG_DROP_CHANCE);
            stack.shrink(stack.getCount());
            itemEntity.discard();
            return;
        }
        super.pickUpItem(itemEntity);
    }

    private boolean canPickUpBoomerang() {
        return this.getOffhandItem().isEmpty() && !this.isHolding(item -> item.getItem() instanceof BoomerangItem);
    }

    public boolean isAbleToPickUpBoomerang() {
        return this.canPickUpBoomerang();
    }

    public void pickUpBoomerang(ItemEntity itemEntity) {
        this.pickUpItem(itemEntity);
    }

    @Override
    public AbstractIllagerServant.IllagerServantArmPose getArmPose() {
        if (!this.isAggressive()) {
            return this.isCelebrating() ? IllagerServantArmPose.CELEBRATING : IllagerServantArmPose.CROSSED;
        }
        if (this.isChargingCrossbow()) {
            return IllagerServantArmPose.CROSSBOW_CHARGE;
        }
        ItemStack mainHand = this.getMainHandItem();
        if (mainHand.getItem() instanceof CrossbowItem) {
            return IllagerServantArmPose.CROSSBOW_HOLD;
        }
        if (mainHand.getItem() instanceof BowItem) {
            return IllagerServantArmPose.BOW_AND_ARROW;
        }
        return IllagerServantArmPose.ATTACKING;
    }

    @Override
    public boolean isMainWeapon(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof BowItem || item instanceof CrossbowItem || item instanceof BoomerangItem
                || item instanceof SwordItem || item instanceof AxeItem || item instanceof TridentItem;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.getTrueOwner() == player && !(player.getOffhandItem().getItem() instanceof IWand)) {
            if (this.canUseOwnerWeapon(stack)) {
                if (stack.getItem() instanceof BoomerangItem) {
                    this.replaceEquipment(player, stack, EquipmentSlot.OFFHAND);
                } else if (stack.getItem() instanceof CrossbowItem
                        && this.getMainHandItem().getItem() instanceof CrossbowItem
                        && this.getOffhandItem().isEmpty()) {
                    this.replaceEquipment(player, stack, EquipmentSlot.OFFHAND);
                } else {
                    this.replaceEquipment(player, stack, EquipmentSlot.MAINHAND);
                }
                return InteractionResult.SUCCESS;
            }
        }
        InteractionResult result = super.mobInteract(player, hand);
        if (result.consumesAction() && this.getTrueOwner() == player) {
            EquipmentSlot slot = this.getInteractionEquipmentSlot(stack);
            if (slot != null) {
                this.setDropChance(slot, OWNER_DROP_CHANCE);
            }
        }
        return result;
    }

    private boolean canUseOwnerWeapon(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof BowItem || item instanceof CrossbowItem || item instanceof BoomerangItem
                || item instanceof SwordItem || item instanceof AxeItem || item instanceof TridentItem;
    }

    @Nullable
    private EquipmentSlot getInteractionEquipmentSlot(ItemStack stack) {
        if (stack.getItem() instanceof BannerItem) {
            return EquipmentSlot.HEAD;
        }
        if (stack.is(Items.TOTEM_OF_UNDYING)) {
            return EquipmentSlot.OFFHAND;
        }
        if (stack.getItem() instanceof net.minecraft.world.item.ArmorItem) {
            return LivingEntity.getEquipmentSlotForItem(stack);
        }
        return null;
    }

    private void replaceEquipment(Player player, ItemStack stack, EquipmentSlot slot) {
        ItemStack old = this.getItemBySlot(slot);
        this.dropEquipment(slot, old);
        this.setItemSlot(slot, stack.copy());
        this.setDropChance(slot, OWNER_DROP_CHANCE);
        this.playSound(SoundEvents.ARMOR_EQUIP_GENERIC, 1.0F, 1.0F);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        super.populateDefaultEquipmentSlots(random, difficulty);
        if (!this.getMainHandItem().isEmpty()) {
            return;
        }
        float roll = random.nextFloat();
        if (roll < 0.1F) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
            this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        } else if (roll < 0.6F) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(HunterItems.MINI_CROSSBOW.get()));
            this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
            this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(HunterItems.MINI_CROSSBOW.get()));
            this.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
        } else {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.WOODEN_SWORD));
            this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
            if (random.nextBoolean()) {
                this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(HunterItems.BOOMERANG.get()));
                this.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
            }
        }
    }

    private void removeInheritedCrossbow() {
        ItemStack mainHand = this.getMainHandItem();
        if (!mainHand.is(Items.CROSSBOW)) {
            return;
        }
        if (this.getEquipmentDropChance(EquipmentSlot.MAINHAND) > 0.0F) {
            this.dropEquipment(EquipmentSlot.MAINHAND, mainHand.copy());
        }
        this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
            @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        if (reason == MobSpawnType.CONVERSION) {
            this.removeInheritedCrossbow();
        }
        spawnData = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        ((GroundPathNavigation) this.getNavigation()).setCanOpenDoors(true);
        this.setCanPickUpLoot(true);
        BlockPos pos = this.blockPosition();
        if (level.getBiome(pos).value().coldEnoughToSnow(pos)) {
            this.setCold(true);
        }
        this.populateDefaultEquipmentSlots(level.getRandom(), difficulty);
        return spawnData;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        ItemStack weapon = this.getItemInHand(
                ProjectileUtil.getWeaponHoldingHand(this, item -> item instanceof BowItem));
        ItemStack projectileStack = this.getProjectile(weapon);
        AbstractArrow arrow = this.getArrow(projectileStack, velocity);
        if (weapon.getItem() instanceof BowItem bowItem) {
            arrow = bowItem.customArrow(arrow);
        }
        double dx = target.getX() - this.getX();
        double dy = target.getY(0.3333333333333333D) - arrow.getY();
        double dz = target.getZ() - this.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        arrow.shoot(dx, dy + horizontal * 0.2F, dz, 1.6F, 14 - this.level().getDifficulty().getId() * 4);
        this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.level().addFreshEntity(arrow);
        this.level().broadcastEntityEvent(this, (byte) 61);
    }

    protected AbstractArrow getArrow(ItemStack stack, float velocity) {
        return ProjectileUtil.getMobArrow(this, stack, velocity);
    }

    @Override
    public boolean canFireProjectileWeapon(ProjectileWeaponItem weapon) {
        return weapon == Items.BOW || weapon instanceof CrossbowItem;
    }

    public void performBoomerangAttack(LivingEntity target) {
        InteractionHand hand = this.getOffhandItem().getItem() instanceof BoomerangItem ? InteractionHand.OFF_HAND
                : InteractionHand.MAIN_HAND;
        ItemStack stack = this.getItemInHand(hand).split(1);
        BoomerangEntity boomerang = new BoomerangEntity(this.level(), this, stack);
        double dx = target.getX() - this.getX();
        double dy = target.getY(0.3333333333333333D) - boomerang.getY();
        double dz = target.getZ() - this.getZ();
        double horizontal = Mth.sqrt((float) (dx * dx + dz * dz));
        boomerang.shoot(dx, dy + horizontal * 0.2F, dz, 1.6F, 14 - this.level().getDifficulty().getId() * 4);
        this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.level().addFreshEntity(boomerang);
        this.level().broadcastEntityEvent(this, (byte) 62);
    }

    public boolean isChargingCrossbow() {
        return this.entityData.get(DATA_CHARGING_CROSSBOW);
    }

    @Override
    public void setChargingCrossbow(boolean charging) {
        this.entityData.set(DATA_CHARGING_CROSSBOW, charging);
    }

    @Override
    public void shootCrossbowProjectile(LivingEntity target, ItemStack crossbow, Projectile projectile, float angle) {
        this.shootCrossbowProjectile(this, target, projectile, angle, 1.3F);
    }

    @Override
    public void onCrossbowAttackPerformed() {
        this.noActionTime = 0;
    }

    public boolean canUseHorn() {
        return this.hornCooldown <= 0 && this.getTarget() != null && this.isHoldingHorn();
    }

    public boolean isHoldingHorn() {
        return this.getMainHandItem().is(Items.GOAT_HORN) || this.getOffhandItem().is(Items.GOAT_HORN);
    }

    public InteractionHand getHornHand() {
        return this.getOffhandItem().is(Items.GOAT_HORN) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    public int getHornUseTime() {
        return HORN_USE_TIME;
    }

    public void startHornCooldown() {
        this.hornCooldown = HORN_COOLDOWN;
    }

    public void buffAlliesWithHorn() {
        List<AbstractIllagerServant> allies = this.level().getEntitiesOfClass(AbstractIllagerServant.class,
                this.getBoundingBox().inflate(HORN_RANGE, HORN_RANGE, HORN_RANGE),
                servant -> servant != this && MobUtil.areAllies(this, servant));
        for (AbstractIllagerServant servant : allies) {
            servant.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, HORN_BUFF_TIME, 0, false, false));
        }
        ItemStack horn = this.getItemInHand(this.getHornHand());
        this.getInstrument(horn).ifPresent(holder -> {
            Instrument instrument = holder.value();
            SoundEvent sound = instrument.soundEvent().value();
            float volume = instrument.range() / 16.0F;
            this.level().playSound(null, this.blockPosition(), sound, SoundSource.RECORDS, volume, 1.0F);
            this.gameEvent(GameEvent.INSTRUMENT_PLAY);
        });
    }

    private Optional<? extends Holder<Instrument>> getInstrument(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains("instrument", 8)) {
            ResourceLocation id = ResourceLocation.tryParse(tag.getString("instrument"));
            if (id != null) {
                return BuiltInRegistries.INSTRUMENT.getHolder(ResourceKey.create(Registries.INSTRUMENT, id));
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity entity) {
        this.playSound(HunterSounds.HUNTER_ILLAGER_LAUGH.get(), this.getSoundVolume(), this.getVoicePitch());
        this.huntingCooldown = HUNTING_COOLDOWN;
        return super.killedEntity(level, entity);
    }

    @Override
    public SoundEvent getCelebrateSound() {
        return HunterSounds.HUNTER_ILLAGER_CHEER.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return HunterSounds.HUNTER_ILLAGER_IDLE.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return HunterSounds.HUNTER_ILLAGER_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return HunterSounds.HUNTER_ILLAGER_HURT.get();
    }
}
