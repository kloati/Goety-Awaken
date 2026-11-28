package com.k1sak1.goetyawaken.common.entities.ally.illager;

import java.util.List;
import java.util.UUID;

import javax.annotation.Nullable;

import com.Polarice3.Goety.api.entities.ICustomAttributes;
import com.Polarice3.Goety.common.entities.ally.Summoned.ReturnToGuardPos;
import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant.RaiderWanderGoal;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.WaystoneItem;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.common.container.AnglerPanelMenu;
import com.k1sak1.goetyawaken.config.AttributesConfig;
import com.k1sak1.goetyawaken.common.entities.ai.angler.AnglerState;
import com.k1sak1.goetyawaken.common.entities.ai.angler.AnglerStorage;
import com.k1sak1.goetyawaken.common.entities.ai.angler.AnglerWorkGoal;
import com.k1sak1.goetyawaken.common.entities.projectiles.AnglerFishingHook;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.network.NetworkHooks;

public class AnglerServant extends AbstractIllagerServant implements ICustomAttributes {
    public static final int CAST_DELAY_TICKS = 19;
    public static final double MAX_HOOK_DISTANCE_SQR = 256.0D;
    public static final int SEARCH_COOL_MIN = 40;
    public static final int SEARCH_COOL_MAX = 100;
    public static final int BOAT_SEARCH_COOL = 200;
    public static final int BOAT_FETCH_COOL = 600;
    public static final int BOAT_STUCK_COOL = 1200;
    public static final int ROD_CHECK_COOL = 100;
    public static final int NOTICE_COOL = 200;
    public static final int CONTAINER_BLOCK_TICKS = 600;
    public static final int BIND_CHECK_COOL = 10;
    public static final int SETTING_FISHING = 0;
    public static final int SETTING_BOAT = 1;
    public static final int BOAT_TRACK_RANGE = 48;
    public static final int BOAT_COLLECT_COOLDOWN = 100;

    private static final EntityDataAccessor<Boolean> DATA_CASTING = SynchedEntityData.defineId(AnglerServant.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_SETTINGS = SynchedEntityData.defineId(AnglerServant.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(AnglerServant.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_REASON = SynchedEntityData.defineId(AnglerServant.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CATCH_COUNT = SynchedEntityData.defineId(AnglerServant.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_FREE_SLOTS = SynchedEntityData.defineId(AnglerServant.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> DATA_CATCH_STORE = SynchedEntityData.defineId(AnglerServant.class,
            EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<BlockPos> DATA_TOOL_STORE = SynchedEntityData.defineId(AnglerServant.class,
            EntityDataSerializers.BLOCK_POS);

    public final AnimationState castAnimationState = new AnimationState();
    private final SimpleContainer catchBox = new SimpleContainer(AnglerStorage.CATCH_SLOTS);
    private final SimpleContainer bindSlots = new SimpleContainer(2);
    public final AnglerStorage storage = new AnglerStorage(this);
    @Nullable
    public AnglerFishingHook fishing;
    @Nullable
    private Boat trackedBoat;
    @Nullable
    private BlockPos containerBlockPos;
    @Nullable
    private BlockPos stayAnchor;
    @Nullable
    private UUID dockedBoatUuid;
    private String dockedBoatVariant = "";
    private long dockedBoatTick;
    private long dockedBoatPlacedTick;
    private long containerBlockUntil;
    private int searchCool;
    private int boatSearchCool;
    private int noticeCool;
    private int bindCool;
    private int rodCheckCool;
    private int boatTrackTtl;
    private int boatLostTicks;
    private int misplacedBoatCool;
    private boolean rodGiven;
    private boolean commandTracked;
    private boolean haulRequested;

    public AnglerServant(EntityType<? extends AnglerServant> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, AttributesConfig.AnglerServantHealth.get())
                .add(Attributes.ARMOR, AttributesConfig.AnglerServantArmor.get())
                .add(Attributes.FOLLOW_RANGE, AttributesConfig.AnglerServantFollowRange.get())
                .add(Attributes.MOVEMENT_SPEED, AttributesConfig.AnglerServantMovementSpeed.get())
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.LUCK, AttributesConfig.AnglerServantLuck.get());
    }

    @Override
    public void setConfigurableAttributes() {
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH), AttributesConfig.AnglerServantHealth.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR), AttributesConfig.AnglerServantArmor.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.FOLLOW_RANGE),
                AttributesConfig.AnglerServantFollowRange.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MOVEMENT_SPEED),
                AttributesConfig.AnglerServantMovementSpeed.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.LUCK), AttributesConfig.AnglerServantLuck.get());
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new AnglerWorkGoal(this));
    }

    @Override
    public void chestGoal() {
    }

    @Override
    public void throwGoal() {
    }

    @Override
    public void miscGoal() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(7, new ReturnToGuardPos<>(this, 0.6D, 3));
        this.goalSelector.addGoal(8, new RaiderWanderGoal<>(this, 0.6D) {
            @Override
            public Vec3 randomBoundPos() {
                return this.summonedEntity.vec3BoundPos();
            }
        });
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 15.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 15.0F));
    }

    @Override
    public void ownerHurtGoals() {
    }

    @Override
    public void targetRetaliateGoal() {
    }

    @Override
    public void targetSelectGoal() {
    }

    @Override
    public boolean canBeLeader() {
        return false;
    }

    @Override
    public boolean canJoinPatrol() {
        return false;
    }

    @Override
    public boolean canPickUpLoot() {
        return false;
    }

    @Override
    public boolean canCelebrate() {
        return false;
    }

    @Override
    public boolean isMainWeapon(ItemStack stack) {
        return isFishingRod(stack);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_CASTING, false);
        this.entityData.define(DATA_SETTINGS, 3);
        this.entityData.define(DATA_STATE, AnglerState.IDLE.ordinal());
        this.entityData.define(DATA_REASON, AnglerState.Reason.NONE.ordinal());
        this.entityData.define(DATA_CATCH_COUNT, 0);
        this.entityData.define(DATA_FREE_SLOTS, 0);
        this.entityData.define(DATA_CATCH_STORE, BlockPos.ZERO);
        this.entityData.define(DATA_TOOL_STORE, BlockPos.ZERO);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType spawnType, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, spawnType, spawnData, dataTag);
        this.setConfigurableAttributes();
        this.equipFishingRod();
        return result;
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        this.equipFishingRod();
    }

    private void equipFishingRod() {
        ItemStack main = this.getMainHandItem();
        if (isFishingRod(main)) {
            return;
        }
        if (!main.isEmpty()) {
            ItemStack extra = main.copy();
            this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            this.storeItem(extra);
        }
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.FISHING_ROD));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    public int settings() {
        return this.entityData.get(DATA_SETTINGS);
    }

    public boolean isFishingEnabled() {
        return (this.settings() & 1) != 0;
    }

    public boolean isBoatEnabled() {
        return (this.settings() & 2) != 0;
    }

    public void setFishingEnabled(boolean value) {
        setSetting(SETTING_FISHING, value);
    }

    public void setBoatEnabled(boolean value) {
        setSetting(SETTING_BOAT, value);
    }

    private void setSetting(int bit, boolean value) {
        int current = this.settings();
        int updated = value ? current | 1 << bit : current & ~(1 << bit);
        this.entityData.set(DATA_SETTINGS, updated);
    }

    public AnglerState state() {
        return AnglerState.byId(this.entityData.get(DATA_STATE));
    }

    public void setState(AnglerState state) {
        this.entityData.set(DATA_STATE, state.ordinal());
    }

    public AnglerState.Reason reason() {
        return AnglerState.Reason.byId(this.entityData.get(DATA_REASON));
    }

    public void setReason(AnglerState.Reason reason) {
        this.entityData.set(DATA_REASON, reason.ordinal());
    }

    public int catchCountView() {
        return this.entityData.get(DATA_CATCH_COUNT);
    }

    public int freeSlotsView() {
        return this.entityData.get(DATA_FREE_SLOTS);
    }

    @Nullable
    public BlockPos catchStoreView() {
        BlockPos pos = this.entityData.get(DATA_CATCH_STORE);
        return pos.equals(BlockPos.ZERO) ? null : pos;
    }

    @Nullable
    public BlockPos toolStoreView() {
        BlockPos pos = this.entityData.get(DATA_TOOL_STORE);
        return pos.equals(BlockPos.ZERO) ? null : pos;
    }

    public void requestHaul() {
        this.haulRequested = true;
        this.searchCool = 0;
    }

    public boolean isHaulRequested() {
        return this.haulRequested;
    }

    public void clearHaulRequest() {
        this.haulRequested = false;
    }

    public SimpleContainer getBindSlots() {
        return this.bindSlots;
    }

    public void unbindStorage(boolean catchStorage) {
        if (catchStorage) {
            this.setDumpChestPos(null);
        } else {
            this.setChestPos(null);
        }
        this.storage.invalidateStorage();
        this.publishStores();
        this.notice("info.goetyawaken.angler.unbound");
    }

    public void publishStores() {
        BlockPos catchPos = this.getDumpChestPos();
        BlockPos toolPos = this.getChestPos();
        this.entityData.set(DATA_CATCH_STORE, catchPos == null ? BlockPos.ZERO : catchPos.immutable());
        this.entityData.set(DATA_TOOL_STORE, toolPos == null ? BlockPos.ZERO : toolPos.immutable());
    }

    @Nullable
    public static ItemStack findHeldWaystone(Player player) {
        ItemStack main = player.getMainHandItem();
        if (!main.isEmpty() && main.is(ModItems.WAYSTONE.get())) {
            return main;
        }
        ItemStack off = player.getOffhandItem();
        if (!off.isEmpty() && off.is(ModItems.WAYSTONE.get())) {
            return off;
        }
        return ItemStack.EMPTY;
    }

    public void bindFromWaystone(ItemStack stone, boolean catchStorage) {
        if (stone.isEmpty() || !stone.is(ModItems.WAYSTONE.get())) {
            this.notice("info.goetyawaken.angler.bind_need_stone");
            return;
        }
        if (!WaystoneItem.isSameDimension(this, stone)) {
            this.setReason(AnglerState.Reason.CONTAINER_INVALID);
            this.notice("info.goetyawaken.angler.bind_dimension");
            return;
        }
        BlockPos target = WaystoneItem.getBlockPos(stone);
        if (target == null) {
            this.notice("info.goetyawaken.angler.bind_none");
            return;
        }
        if (!this.level().hasChunkAt(target)) {
            this.notice("info.goetyawaken.angler.bind_far");
            return;
        }
        BlockEntity blockEntity = this.level().getBlockEntity(target);
        if (blockEntity == null || !canBind(blockEntity, catchStorage)) {
            this.setReason(AnglerState.Reason.CONTAINER_INVALID);
            this.notice(catchStorage ? "info.goetyawaken.angler.bind_catch_invalid"
                    : "info.goetyawaken.angler.bind_tool_invalid");
            return;
        }
        if (catchStorage) {
            this.setDumpChestPos(target);
            this.setDumpChestDim(this.level().dimension());
        } else {
            this.setChestPos(target);
            this.setChestDim(this.level().dimension());
        }
        this.storage.invalidateStorage();
        this.publishStores();
        this.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
        this.notice(catchStorage ? "info.goetyawaken.angler.bound_catch" : "info.goetyawaken.angler.bound_tool");
    }

    public boolean isCasting() {
        return this.entityData.get(DATA_CASTING);
    }

    public void setCasting(boolean casting) {
        this.entityData.set(DATA_CASTING, casting);
    }

    public void stopCasting() {
        this.setCasting(false);
    }

    public boolean hasFishingHook() {
        return this.fishing != null && !this.fishing.isRemoved();
    }

    @Nullable
    public AnglerFishingHook getFishingHook() {
        return this.fishing;
    }

    public void setFishingHook(@Nullable AnglerFishingHook hook) {
        this.fishing = hook;
    }

    public void clearFishingHook() {
        AnglerFishingHook hook = this.fishing;
        this.fishing = null;
        if (hook != null && !hook.isRemoved()) {
            hook.discard();
        }
    }

    public SimpleContainer getCatchBox() {
        return this.catchBox;
    }


    public boolean isContainerBlocked(BlockPos pos) {
        return this.containerBlockPos != null && this.containerBlockPos.equals(pos)
                && this.level().getGameTime() < this.containerBlockUntil;
    }

    public void blockContainer(BlockPos pos, int ticks) {
        if (pos == null) {
            return;
        }
        this.containerBlockPos = pos.immutable();
        this.containerBlockUntil = this.level().getGameTime() + ticks;
        this.storage.invalidateStorage();
    }

    public void blockContainer(BlockPos pos) {
        this.containerBlockPos = pos.immutable();
        this.containerBlockUntil = this.level().getGameTime() + CONTAINER_BLOCK_TICKS;
        this.storage.invalidateStorage();
    }

    public void failSearch() {
        this.searchCool = SEARCH_COOL_MIN + this.random.nextInt(SEARCH_COOL_MAX - SEARCH_COOL_MIN + 1);
    }

    public void failBoatSearch() {
        this.boatSearchCool = BOAT_SEARCH_COOL;
    }

    public void failBoatFetch() {
        this.boatSearchCool = BOAT_FETCH_COOL;
    }

    public void failBoatStuck() {
        this.boatSearchCool = BOAT_STUCK_COOL;
    }

    public boolean isSearchCooling() {
        return this.searchCool > 0;
    }

    public boolean isBoatSearchCooling() {
        return this.boatSearchCool > 0;
    }

    @Nullable
    public BlockPos getStayAnchor() {
        return this.stayAnchor;
    }

    public void clearRememberedBoat() {
        this.dockedBoatUuid = null;
        this.dockedBoatVariant = "";
        this.dockedBoatTick = 0L;
        this.dockedBoatPlacedTick = 0L;
        this.trackedBoat = null;
        this.boatTrackTtl = 0;
        this.boatLostTicks = 0;
    }
    public boolean isStayOutOfRange() {
        return this.stayAnchor != null && this.stayAnchor.distSqr(this.blockPosition()) > 16.0D;
    }

    public void notice(String key) {
        if (this.noticeCool > 0) {
            return;
        }
        this.noticeCool = NOTICE_COOL;
        LivingEntity owner = this.getTrueOwner();
        if (owner instanceof Player player) {
            player.displayClientMessage(Component.translatable(key), true);
        }
    }

    public float getLuck() {
        return (float) this.getAttributeValue(Attributes.LUCK);
    }

    public void rememberBoat(Boat boat) {
        this.dockedBoatUuid = boat.getUUID();
        this.dockedBoatVariant = boat.getVariant().getSerializedName();
        this.dockedBoatTick = this.level().getGameTime();
        this.trackedBoat = boat;
        this.boatTrackTtl = 0;
        this.boatLostTicks = 0;
    }

    public void markBoatPlaced(Boat boat) {
        this.rememberBoat(boat);
        this.dockedBoatPlacedTick = this.level().getGameTime();
    }

    public boolean isOwnBoat(Boat boat) {
        return this.dockedBoatUuid != null && this.dockedBoatUuid.equals(boat.getUUID());
    }

    public boolean canCollectBoat() {
        return this.dockedBoatUuid != null && this.getVehicle() == null
                && this.level().getGameTime() - this.dockedBoatPlacedTick >= BOAT_COLLECT_COOLDOWN;
    }

    @Nullable
    public Boat getTrackedBoat() {
        if (this.getVehicle() instanceof Boat ridden) {
            return ridden;
        }
        if (this.trackedBoat != null && (this.trackedBoat.isRemoved()
                || this.distanceToSqr(this.trackedBoat) > (double) (BOAT_TRACK_RANGE * BOAT_TRACK_RANGE))) {
            this.trackedBoat = null;
        }
        return this.trackedBoat;
    }

    @Nullable
    public Container getTrackedBoatContainer() {
        Boat boat = this.getTrackedBoat();
        if (boat instanceof ContainerEntity container && container.getLootTable() != null) {
            return null;
        }
        return AnglerBoats.boatCargo(boat);
    }
    @Override
    public void tick() {
        super.tick();
        this.storage.tick();
        boolean commanded = this.isCommanded();
        if (this.commandTracked && !commanded) {
            this.searchCool = 0;
        }
        this.commandTracked = commanded;
        if (this.level().isClientSide) {
            if (this.isCasting() && this.isAlive()) {
                if (!this.castAnimationState.isStarted()) {
                    this.castAnimationState.start(this.tickCount);
                }
            } else if (this.castAnimationState.isStarted()) {
                this.castAnimationState.stop();
            }
            return;
        }
        if (this.searchCool > 0) {
            --this.searchCool;
        }
        if (this.boatSearchCool > 0) {
            --this.boatSearchCool;
        }
        if (this.noticeCool > 0) {
            --this.noticeCool;
        }
        if (this.rodCheckCool > 0) {
            --this.rodCheckCool;
        } else {
            this.rodCheckCool = 20;
            this.enforceMainHand();
        }
        if (this.bindCool > 0) {
            --this.bindCool;
        } else {
            this.bindCool = BIND_CHECK_COOL;
            this.publishStores();
        }
        if (this.boatTrackTtl > 0) {
            --this.boatTrackTtl;
        } else {
            this.boatTrackTtl = 20;
            this.refreshTrackedBoat();
        }
        if (this.misplacedBoatCool > 0) {
            --this.misplacedBoatCool;
        } else {
            this.misplacedBoatCool = 100;
            this.extractMisplacedBoats();
        }
        this.ensureStayAnchor();
        this.validateHook();
        if (!this.rodGiven) {
            this.rodGiven = true;
            this.giveInitialRod();
        }
        this.entityData.set(DATA_CATCH_COUNT, this.storage.catchCount());
        this.entityData.set(DATA_FREE_SLOTS, this.storage.freeSlots());
    }

    public void forgetBoat() {
        this.dockedBoatUuid = null;
        this.dockedBoatVariant = "";
        this.dockedBoatPlacedTick = 0L;
        this.trackedBoat = null;
        this.boatTrackTtl = 0;
        this.boatLostTicks = 0;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        Containers.dropContents(this.level(), this, this.getInventory());
        Containers.dropContents(this.level(), this, this.catchBox);
        Containers.dropContents(this.level(), this, this.bindSlots);
    }

    private void ensureStayAnchor() {
        if (this.isStaying()) {
            if (this.stayAnchor == null || this.stayAnchor.distSqr(this.blockPosition()) > 16.0D) {
                this.stayAnchor = this.blockPosition().immutable();
            }
        } else if (this.stayAnchor != null) {
            this.stayAnchor = null;
        }
    }

    private void validateHook() {
        if (this.fishing == null) {
            return;
        }
        if (this.fishing.isRemoved()) {
            this.fishing = null;
            return;
        }
        if (this.fishing.level() != this.level() || !this.fishing.closerThan(this, 16.0D)) {
            this.clearFishingHook();
        }
    }

    private void enforceMainHand() {
        ItemStack main = this.getMainHandItem();
        if (main.isEmpty() || isFishingRod(main)) {
            return;
        }
        ItemStack extra = main.copy();
        this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        this.storeItem(extra);
    }

    public void storeItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (AnglerBoats.isBoatItem(stack)) {
            ItemStack boatLeftover = AnglerBoats.insertBoatItem(this, stack.copy());
            if (!boatLeftover.isEmpty()) {
                this.spawnAtLocation(boatLeftover);
            }
            return;
        }
        ItemStack remaining = AnglerStorage.insertInto(this.getInventory(), stack.copy());
        if (!remaining.isEmpty()) {
            remaining = AnglerStorage.insertInto(this.getCatchBox(), remaining);
        }
        if (!remaining.isEmpty()) {
            this.spawnAtLocation(remaining);
        }
        this.storage.invalidateStats();
    }

    private void giveInitialRod() {
        if (isFishingRod(this.getMainHandItem()) || AnglerStorage.hasRod(this.getInventory())
                || AnglerStorage.hasRod(this.getCatchBox())) {
            return;
        }
        equipFishingRod();
    }

    public void restAfterCast() {
        this.searchCool = 20 + this.random.nextInt(20);
    }

    private void refreshTrackedBoat() {
        if (this.dockedBoatUuid == null) {
            this.trackedBoat = null;
            this.boatLostTicks = 0;
            return;
        }
        if (this.trackedBoat != null && !this.trackedBoat.isRemoved()
                && this.trackedBoat.getUUID().equals(this.dockedBoatUuid)
                && this.distanceToSqr(this.trackedBoat) <= (double) (BOAT_TRACK_RANGE * BOAT_TRACK_RANGE)) {
            this.boatLostTicks = 0;
            return;
        }
        this.trackedBoat = null;
        for (Boat boat : this.level().getEntitiesOfClass(Boat.class,
                this.getBoundingBox().inflate(BOAT_TRACK_RANGE))) {
            if (boat.getUUID().equals(this.dockedBoatUuid)) {
                this.trackedBoat = boat;
                this.boatLostTicks = 0;
                return;
            }
        }
        if (++this.boatLostTicks >= 3) {
            this.forgetBoat();
        }
    }

    private void extractMisplacedBoats() {
        boolean changed = false;
        for (int i = 0; i < this.catchBox.getContainerSize(); ++i) {
            ItemStack stack = this.catchBox.getItem(i);
            if (!AnglerBoats.isBoatItem(stack)) {
                continue;
            }
            ItemStack leftover = AnglerBoats.insertBoatItem(this, stack.copy());
            int moved = stack.getCount() - leftover.getCount();
            if (moved <= 0) {
                continue;
            }
            stack.shrink(moved);
            this.catchBox.setItem(i, stack.isEmpty() ? ItemStack.EMPTY : stack);
            this.catchBox.setChanged();
            changed = true;
        }
        if (changed) {
            this.storage.invalidateStats();
        }
    }


    private void applyBind(ItemStack stone, boolean catchStorage, boolean firstSync) {
        BlockPos current = catchStorage ? this.getDumpChestPos() : this.getChestPos();
        BlockPos target = null;
        boolean isStone = !stone.isEmpty() && stone.is(ModItems.WAYSTONE.get());
        if (isStone && !WaystoneItem.isSameDimension(this, stone)) {
            this.setReason(AnglerState.Reason.CONTAINER_INVALID);
            this.notice("info.goetyawaken.angler.bind_dimension");
            return;
        }
        if (isStone) {
            target = WaystoneItem.getBlockPos(stone);
        }
        if (target == null) {
            if (firstSync && stone.isEmpty() && current != null) {
                return;
            }
            if (current != null) {
                if (catchStorage) {
                    this.setDumpChestPos(null);
                } else {
                    this.setChestPos(null);
                }
                this.storage.invalidateStorage();
                this.notice("info.goetyawaken.angler.unbound");
            }
            return;
        }
        if (!this.level().hasChunkAt(target)) {
            return;
        }
        BlockEntity blockEntity = this.level().getBlockEntity(target);
        if (blockEntity == null || !canBind(blockEntity, catchStorage)) {
            this.setReason(AnglerState.Reason.CONTAINER_INVALID);
            this.notice(catchStorage ? "info.goetyawaken.angler.bind_catch_invalid"
                    : "info.goetyawaken.angler.bind_tool_invalid");
            return;
        }
        if (target.equals(current)) {
            return;
        }
        if (catchStorage) {
            this.setDumpChestPos(target);
            this.setDumpChestDim(this.level().dimension());
        } else {
            this.setChestPos(target);
            this.setChestDim(this.level().dimension());
        }
        this.storage.invalidateStorage();
        this.notice(catchStorage ? "info.goetyawaken.angler.bound_catch" : "info.goetyawaken.angler.bound_tool");
    }

    private boolean canBind(BlockEntity blockEntity, boolean catchStorage) {
        if (!(blockEntity instanceof Container)) {
            return false;
        }
        return blockEntity.getBlockState().is(ModTags.Blocks.RAIDING_CHESTS) == catchStorage;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("AnglerSettings", this.settings());
        compound.putBoolean("RodGiven", this.rodGiven);
        compound.put("CatchBox", saveContainer(this.catchBox));
        compound.put("BindSlots", saveContainer(this.bindSlots));
        if (this.dockedBoatUuid != null) {
            CompoundTag boat = new CompoundTag();
            boat.putUUID("UUID", this.dockedBoatUuid);
            boat.putString("Variant", this.dockedBoatVariant);
            boat.putLong("Tick", this.dockedBoatTick);
            boat.putLong("Placed", this.dockedBoatPlacedTick);
            compound.put("DockedBoat", boat);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setConfigurableAttributes();
        if (compound.contains("AnglerSettings")) {
            this.entityData.set(DATA_SETTINGS, compound.getInt("AnglerSettings"));
        }
        if (compound.contains("RodGiven")) {
            this.rodGiven = compound.getBoolean("RodGiven");
        }
        if (compound.contains("CatchBox", 9)) {
            loadContainer(this.catchBox, compound.getList("CatchBox", 10));
        }
        if (compound.contains("BindSlots", 9)) {
            loadContainer(this.bindSlots, compound.getList("BindSlots", 10));
        }

        if (compound.contains("DockedBoat")) {
            CompoundTag boat = compound.getCompound("DockedBoat");
            if (boat.hasUUID("UUID")) {
                this.dockedBoatUuid = boat.getUUID("UUID");
                this.dockedBoatVariant = boat.getString("Variant");
                this.dockedBoatTick = boat.getLong("Tick");
                this.dockedBoatPlacedTick = boat.contains("Placed") ? boat.getLong("Placed") : 0L;
            }
        }
    }

    private static ListTag saveContainer(Container container) {
        ListTag list = new ListTag();
        for (int i = 0; i < container.getContainerSize(); ++i) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) {
                CompoundTag tag = new CompoundTag();
                tag.putByte("Slot", (byte) i);
                stack.save(tag);
                list.add(tag);
            }
        }
        return list;
    }

    private static void loadContainer(Container container, ListTag list) {
        for (int i = 0; i < list.size(); ++i) {
            CompoundTag tag = list.getCompound(i);
            int slot = tag.getByte("Slot") & 255;
            if (slot < container.getContainerSize()) {
                container.setItem(slot, ItemStack.of(tag));
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PILLAGER_DEATH;
    }

    @Override
    public boolean validLootToStore(ItemStack stack) {
        return isCatch(stack);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.getTrueOwner() != null && player == this.getTrueOwner()) {
            if (hand == InteractionHand.MAIN_HAND && stack.isEmpty() && player.isShiftKeyDown()) {
                if (!this.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
                    NetworkHooks.openScreen(serverPlayer,
                            new SimpleMenuProvider(
                                    (id, inventory, unused) -> new AnglerPanelMenu(id, inventory, this),
                                    this.getDisplayName()),
                            buffer -> buffer.writeVarInt(this.getId()));
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
            if (isFishingRod(stack)) {
                ItemStack old = this.getMainHandItem();
                this.setItemSlot(EquipmentSlot.MAINHAND, stack.copyWithCount(1));
                if (!old.isEmpty()) {
                    this.dropEquipment(EquipmentSlot.MAINHAND, old);
                }
                this.setGuaranteedDrop(EquipmentSlot.MAINHAND);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                this.playSound(SoundEvents.ITEM_PICKUP, 1.0F, 1.0F);
                this.storage.invalidateStats();
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
            if (stack.is(ModItems.WAYSTONE.get())) {
                return this.routeWaystone(player, stack);
            }
        }
        return super.mobInteract(player, hand);
    }

    private InteractionResult routeWaystone(Player player, ItemStack stack) {
        BlockPos pos = WaystoneItem.getBlockPos(stack);
        BlockEntity blockEntity = pos == null ? null : WaystoneItem.getBlockEntity(stack, this.level());
        if (blockEntity == null || !(blockEntity instanceof Container)) {
            return InteractionResult.FAIL;
        }
        boolean raiding = blockEntity.getBlockState().is(ModTags.Blocks.RAIDING_CHESTS);
        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        this.bindFromWaystone(stack, raiding);
        if (this.level() instanceof ServerLevel serverLevel) {
            for (int i = 0; i < 7; ++i) {
                double d0 = this.random.nextGaussian() * 0.02D;
                double d1 = this.random.nextGaussian() * 0.02D;
                double d2 = this.random.nextGaussian() * 0.02D;
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0D),
                        this.getRandomY() + 0.5D, this.getRandomZ(1.0D), 0, d0, d1, d2, 0.5F);
            }
        }
        this.bindCool = 0;
        this.publishStores();
        return InteractionResult.SUCCESS;
    }

    public static boolean isFishingRod(ItemStack stack) {
        return !stack.isEmpty() && stack.canPerformAction(ToolActions.FISHING_ROD_CAST);
    }

    public static boolean isCatch(ItemStack stack) {
        return !stack.isEmpty() && !isFishingRod(stack) && !AnglerBoats.isBoatItem(stack);
    }

    @Nullable
    public static Container getContainerAt(LevelReader level, BlockPos pos) {
        if (!level.hasChunkAt(pos)) {
            return null;
        }
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();
        if (block instanceof ChestBlock chestBlock && level instanceof Level realLevel) {
            return ChestBlock.getContainer(chestBlock, state, realLevel, pos, true);
        }
        if (block instanceof BaseEntityBlock) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof Container container) {
                return container;
            }
        }
        return null;
    }
}