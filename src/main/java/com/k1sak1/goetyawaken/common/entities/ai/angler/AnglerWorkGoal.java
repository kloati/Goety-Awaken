package com.k1sak1.goetyawaken.common.entities.ai.angler;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import javax.annotation.Nullable;

import com.k1sak1.goetyawaken.common.entities.ally.illager.AnglerBoats;
import com.k1sak1.goetyawaken.common.entities.ally.illager.AnglerServant;
import com.k1sak1.goetyawaken.common.entities.projectiles.AnglerFishingHook;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;

public class AnglerWorkGoal extends Goal {
    private static final int CAST_RANGE = 3;
    private static final int BOAT_ARRIVE = 3;
    private static final int BOAT_PREPARE_TICKS = 400;
    private static final int BOAT_TASK_TICKS = 1200;
    private static final int BOAT_PLACE_RANGE = 12;
    private static final int BOAT_PLACE_FAILS = 200;
    private static final int RESUPPLY_TICKS = 200;
    private static final int HAUL_TICKS = 600;
    private static final int BOAT_ASHORE_TICKS = 600;
    private static final int CONTAINER_BLOCK_TICKS = 600;
    private static final int ESCALATED_BLOCK_TICKS = 3600;
    private static final int COLLECT_TICKS = 200;
    private static final int THROW_INTERVAL = 10;
    private static final int THROW_BATCH = 8;
    private static final int THROW_PAUSE = 100;
    private static final int DELIVER_RANGE = 32;
    private static final int THROW_RANGE = 8;
    private static final int SPOT_CAST_BUDGET = 10;
    private static final int SPOT_CATCH_BUDGET = 5;
    private static final int SPOT_HOLD_TICKS = 600;
    private static final int RELOCATE_RINGS_PER_TICK = 2;
    private static final int STAY_RANGE = 4;
    private static final int PATH_INTERVAL = 20;
    private static final int NAV_FAILS = 3;
    private static final int AGROUND_CHECK = 40;
    private static final int DOCK_RANGE = 12;
    private static final int REJECT_LIMIT = 4;
    private static final int REJECT_TICKS = 600;
    private static final int START_PHASE = 60;
    private static final int STARTUP_TICKS = 400;
    private static final int WATCHDOG_TICKS = 1800;
    private static final int BOAT_TASK_NONE = 0;
    private static final int BOAT_TASK_FETCH = 1;
    private static final int BOAT_TASK_STORE = 2;
    private static final double STAY_CAST_RANGE = 6.0D;

    private final AnglerServant angler;
    private AnglerState state = AnglerState.IDLE;
    @Nullable
    private AnglerWater.Search search;
    @Nullable
    private AnglerWater.Relocate relocateSearch;
    @Nullable
    private List<BlockPos> others;
    @Nullable
    private BlockPos spot;
    @Nullable
    private BlockPos lastSpot;
    @Nullable
    private BlockPos dock;
    @Nullable
    private Vec3 lastBoatPos;
    @Nullable
    private Vec3 travelTarget;
    @Nullable
    private Boat boat;
    private int stateTicks;
    private int pathCool;
    private int fails;
    private int navFails;
    private int restTicks;
    private int castTick;
    private int spotCasts;
    private int spotCatches;
    private int spotHoldUntil;
    private int lastCatchCount = -1;
    private int approachLimit;
    private int throwCool;
    private int thrownBatch;
    private int boatTask;
    private int landCool;
    private int boatSpotTtl;
    @Nullable
    private BlockPos boatSpot;
    private boolean stopRequested;
    private boolean relocating;
    private boolean useBoat;
    private boolean landed;
    private boolean lastBoatOption;
    private final BlockPos[] rejected = new BlockPos[REJECT_LIMIT];
    private final long[] rejectedUntil = new long[REJECT_LIMIT];
    private int rejectIndex;
    private int watchdog;
    private int haulFailures;
    private int agroundTicks;

    public AnglerWorkGoal(AnglerServant angler) {
        this.angler = angler;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public boolean canUse() {
        if (!this.angler.isFishingEnabled() || this.angler.getTrueOwner() == null) {
            return false;
        }
        if (!this.angler.isAlive() || this.angler.isRemoved() || !this.eligible()) {
            return false;
        }
        if (this.angler.hasFishingHook() || this.angler.storage.nearlyFull() || this.angler.isHaulRequested()) {
            return true;
        }
        if (!AnglerServant.isFishingRod(this.angler.getMainHandItem())) {
            return true;
        }
        return !this.angler.isSearchCooling() && (this.angler.tickCount > STARTUP_TICKS
                || this.angler.tickCount % START_PHASE == this.angler.getId() % START_PHASE);
    }

    private void rejectSpot(@Nullable BlockPos pos) {
        if (pos == null) {
            return;
        }
        this.rejected[this.rejectIndex] = pos.immutable();
        this.rejectedUntil[this.rejectIndex] = this.angler.level().getGameTime() + REJECT_TICKS;
        this.rejectIndex = (this.rejectIndex + 1) % REJECT_LIMIT;
    }

    private boolean isRejected(BlockPos pos) {
        long now = this.angler.level().getGameTime();
        for (int i = 0; i < REJECT_LIMIT; ++i) {
            if (this.rejected[i] != null && this.rejectedUntil[i] > now && this.rejected[i].equals(pos)) {
                return true;
            }
        }
        return false;
    }

    private boolean eligible() {
        return !this.angler.isFollowing() && !this.angler.isCommanded() && !this.angler.isCelebrating()
                && !this.angler.isRaiding() && this.angler.getTarget() == null;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.stopRequested || !this.angler.isFishingEnabled() || this.angler.getTrueOwner() == null) {
            return false;
        }
        return this.angler.isAlive() && !this.angler.isRemoved() && this.eligible();
    }

    @Override
    public void start() {
        this.stateTicks = 0;
        this.pathCool = 0;
        this.fails = 0;
        this.navFails = 0;
        this.restTicks = 0;
        this.castTick = 0;
        this.throwCool = 0;
        this.thrownBatch = 0;
        this.approachLimit = 0;
        this.stopRequested = false;
        this.useBoat = false;
        this.relocating = false;
        this.travelTarget = null;
        this.boat = null;
        this.dock = null;
        this.search = null;
        this.relocateSearch = null;
        this.others = null;
        this.watchdog = 0;
        this.haulFailures = 0;
        this.agroundTicks = 0;
        this.spotHoldUntil = 0;
        this.boatTask = BOAT_TASK_NONE;
        this.landCool = 0;
        this.boatSpot = null;
        this.boatSpotTtl = 0;
        this.lastBoatOption = this.angler.isBoatEnabled();
        if (this.angler.storage.nearlyFull() || this.angler.isHaulRequested()) {
            this.angler.clearHaulRequest();
            this.setState(AnglerState.HAUL_TRAVEL);
        } else if (!AnglerServant.isFishingRod(this.angler.getMainHandItem())) {
            this.setState(AnglerState.RESUPPLY);
        } else {
            this.restTicks = 0;
            this.setState(AnglerState.IDLE);
        }
        this.angler.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.angler.clearFishingHook();
        this.angler.stopCasting();
        this.angler.getNavigation().stop();
        if (this.angler.getVehicle() instanceof Boat boat) {
            this.angler.rememberBoat(boat);
            this.angler.stopRiding();
        }
        this.angler.setState(AnglerState.IDLE);
        this.angler.restAfterCast();
        this.travelTarget = null;
        this.boat = null;
        this.dock = null;
        this.search = null;
        this.relocateSearch = null;
        this.others = null;
        this.useBoat = false;
        this.boatTask = BOAT_TASK_NONE;
        this.relocating = false;
    }

    @Override
    public void tick() {
        ++this.stateTicks;
        ++this.watchdog;
        int catches = this.angler.storage.catchCount();
        if (this.lastCatchCount < 0) {
            this.lastCatchCount = catches;
        } else if (catches != this.lastCatchCount) {
            if (catches > this.lastCatchCount) {
                this.spotCatches += catches - this.lastCatchCount;
            }
            this.lastCatchCount = catches;
        }
        if (this.pathCool > 0) {
            --this.pathCool;
        }
        if (this.landCool > 0) {
            --this.landCool;
        }
        if (this.boatSpotTtl > 0) {
            --this.boatSpotTtl;
        } else {
            this.boatSpot = null;
        }
        if (this.angler.isHaulRequested()) {
            this.angler.clearHaulRequest();
            this.angler.clearFishingHook();
            this.angler.stopCasting();
            this.angler.getNavigation().stop();
            this.setState(AnglerState.HAUL_TRAVEL);
            return;
        }
        boolean boatEnabled = this.angler.isBoatEnabled();
        if (this.lastBoatOption && !boatEnabled && this.boatTask == BOAT_TASK_NONE) {
            boolean onFoot = true;
            if (this.angler.getVehicle() instanceof Boat riding) {
                onFoot = this.ashoreWithBoat(riding);
            }
            if (onFoot && AnglerBoats.hasPlaceableBoatItemInInventory(this.angler)) {
                this.boatTask = BOAT_TASK_STORE;
            }
        }
        this.lastBoatOption = boatEnabled;
        if (this.watchdog > WATCHDOG_TICKS) {
            this.watchdog = 0;
            this.haulFailures = 0;
            this.agroundTicks = 0;
            this.rejectSpot(this.spot);
            this.angler.failSearch();
            this.angler.setReason(AnglerState.Reason.NO_WATER);
            this.stopRequested = true;
            return;
        }
        if (this.angler.isStaying() && this.angler.isStayOutOfRange()) {
            this.angler.setReason(AnglerState.Reason.STAY_OUT_OF_RANGE);
            this.angler.getNavigation().stop();
            this.stopRequested = true;
            return;
        }
        switch (this.state) {
            case IDLE:
                this.tickIdle();
                break;
            case SCAN:
                this.tickScan();
                break;
            case PREPARE_BOAT:
                this.tickPrepareBoat();
                break;
            case TRAVEL:
                this.tickTravel();
                break;
            case CAST:
                this.tickCast();
                break;
            case WATCH:
                this.tickWatch();
                break;
            case RESUPPLY:
                this.tickResupply();
                break;
            case HAUL_TRAVEL:
                this.tickHaulTravel();
                break;
            case HAUL_STORE:
                this.tickHaulStore();
                break;
            case DELIVER:
                this.tickDeliver();
                break;
            case COLLECT_BOAT:
                this.tickCollectBoat();
                break;
            default:
                break;
        }
    }

    private void tickIdle() {
        if (this.stateTicks < this.restTicks) {
            return;
        }
        if (this.boatTask != BOAT_TASK_NONE) {
            this.setState(AnglerState.PREPARE_BOAT);
            return;
        }
        if (this.canFetchBoat()) {
            this.boatTask = BOAT_TASK_FETCH;
            this.setState(AnglerState.PREPARE_BOAT);
            return;
        }
        if (!this.angler.isBoatEnabled()) {
            if (this.angler.canCollectBoat()) {
                this.setState(AnglerState.COLLECT_BOAT);
                return;
            }
            if (this.canStoreBoat()) {
                this.boatTask = BOAT_TASK_STORE;
                this.setState(AnglerState.PREPARE_BOAT);
                return;
            }
        }
        if (this.spot != null && this.spotHoldUntil > this.angler.tickCount
                && AnglerWater.isWater(this.angler.level(), this.spot) && !isRejected(this.spot)) {
            this.rest(40);
            return;
        }
        if (this.canReuseSpot()) {
            this.resumeSpot();
            return;
        }
        this.relocating = this.spot != null;
        this.setState(AnglerState.SCAN);
    }

    private void setState(AnglerState next) {
        this.state = next;
        this.stateTicks = 0;
        this.angler.setState(next);
        this.angler.setReason(AnglerState.Reason.NONE);
    }

    private void rest(int ticks) {
        this.restTicks = ticks;
        this.setState(AnglerState.IDLE);
    }

    private void markProgress() {
        this.watchdog = 0;
    }

    private BlockPos anchor() {
        if (this.angler.isGuardingArea() && this.angler.getBoundPos() != null) {
            return this.angler.getBoundPos();
        }
        BlockPos stay = this.angler.getStayAnchor();
        if (this.angler.isStaying() && stay != null) {
            return stay;
        }
        return this.angler.blockPosition();
    }

    private List<BlockPos> otherAnglers() {
        if (this.others == null) {
            List<BlockPos> list = new ArrayList<>();
            for (AnglerServant other : this.angler.level().getEntitiesOfClass(AnglerServant.class,
                    this.angler.getBoundingBox().inflate(48.0D))) {
                if (other != this.angler && other.isAlive()) {
                    list.add(other.blockPosition());
                }
            }
            this.others = list;
        }
        return this.others;
    }

    private void walkTo(BlockPos pos) {
        if (this.angler.isStaying()) {
            this.angler.getNavigation().stop();
            return;
        }
        if (this.pathCool > 0) {
            return;
        }
        this.pathCool = PATH_INTERVAL;
        this.angler.getNavigation().moveTo(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 0.6D);
    }

    @Nullable
    private BlockPos toolStoragePos(boolean needBoat) {
        BlockPos pos = this.angler.getChestPos();
        if (pos == null || !this.angler.getChestLevel().equals(this.angler.level().dimension())) {
            return null;
        }
        if (this.angler.isGuardingArea() && !this.angler.isWithinGuard(pos)) {
            return null;
        }
        if (this.angler.isContainerBlocked(pos)) {
            return null;
        }
        if (this.angler.isStaying() && this.angler.distanceToSqr(Vec3.atCenterOf(pos)) > 16.0D) {
            return null;
        }
        Container container = AnglerServant.getContainerAt(this.angler.level(), pos);
        if (container == null) {
            return null;
        }
        if (needBoat && !AnglerBoats.hasPlaceableBoat(container)) {
            return null;
        }
        return pos;
    }

    @Nullable
    private BlockPos rodStoragePos() {
        BlockPos pos = this.angler.getChestPos();
        if (pos == null || !this.angler.getChestLevel().equals(this.angler.level().dimension())) {
            return null;
        }
        if (this.angler.isGuardingArea() && !this.angler.isWithinGuard(pos)) {
            return null;
        }
        if (this.angler.isContainerBlocked(pos)) {
            return null;
        }
        if (this.angler.isStaying() && this.angler.distanceToSqr(Vec3.atCenterOf(pos)) > 16.0D) {
            return null;
        }
        Container container = AnglerServant.getContainerAt(this.angler.level(), pos);
        if (container == null || !AnglerStorage.hasRod(container)) {
            return null;
        }
        return pos;
    }

    private boolean boatPossible() {
        if (!this.angler.isBoatEnabled() || this.angler.isStaying() || this.angler.isBoatSearchCooling()) {
            return false;
        }
        if (this.angler.getTrackedBoat() != null) {
            return true;
        }
        if (AnglerBoats.hasPlaceableBoatItemInInventory(this.angler)) {
            return true;
        }
        return this.toolStoragePos(true) != null;
    }

    private boolean canFetchBoat() {
        if (!this.angler.isBoatEnabled() || this.angler.isStaying() || this.angler.isBoatSearchCooling()) {
            return false;
        }
        if (AnglerBoats.holdsBoatItem(this.angler)) {
            return false;
        }
        if (this.angler.getTrackedBoat() != null) {
            return false;
        }
        return this.toolStoragePos(true) != null;
    }

    private boolean canStoreBoat() {
        if (this.angler.isBoatEnabled() || this.angler.isBoatSearchCooling()) {
            return false;
        }
        if (!AnglerBoats.hasPlaceableBoatItemInInventory(this.angler)) {
            return false;
        }
        return this.toolStoragePos(false) != null;
    }

    private boolean budgetExhausted() {
        return this.spotCasts >= SPOT_CAST_BUDGET || this.spotCatches >= SPOT_CATCH_BUDGET;
    }

    private boolean canReuseSpot() {
        BlockPos current = this.spot;
        if (current == null || this.spotHoldUntil > this.angler.tickCount) {
            return false;
        }
        if (!AnglerWater.isWater(this.angler.level(), current) || isRejected(current)) {
            return false;
        }
        if (this.angler.isGuardingArea() && !this.angler.isWithinGuard(current)) {
            return false;
        }
        if (this.angler.isStaying()) {
            BlockPos stay = this.angler.getStayAnchor();
            if (stay == null || stay.distSqr(current) > (double) (STAY_RANGE * STAY_RANGE)) {
                return false;
            }
            return true;
        }
        for (BlockPos other : this.otherAnglers()) {
            if (other.distSqr(current) < (double) (AnglerWater.CROWD_DISTANCE * AnglerWater.CROWD_DISTANCE)) {
                return false;
            }
        }
        return !this.budgetExhausted();
    }

    private void resumeSpot() {
        BlockPos current = this.spot;
        if (current == null) {
            this.setState(AnglerState.SCAN);
            return;
        }
        this.useBoat = this.boatPossible();
        this.travelTarget = Vec3.atCenterOf(current);
        double distance = Math.sqrt(this.angler.distanceToSqr(this.travelTarget));
        this.approachLimit = Math.min(600, 120 + (int) (distance * 12.0D));
        this.navFails = 0;
        this.pathCool = 0;
        this.boat = this.useBoat ? this.angler.getTrackedBoat() : null;
        if (this.angler.isStaying()) {
            this.useBoat = false;
            this.setState(AnglerState.CAST);
            return;
        }
        if (this.useBoat && !(this.angler.getVehicle() instanceof Boat)) {
            this.setState(AnglerState.PREPARE_BOAT);
        } else {
            this.setState(AnglerState.TRAVEL);
        }
    }

    private void acceptSpot(BlockPos best, boolean boatPossible) {
        this.relocating = false;
        this.boatSpot = null;
        this.boatSpotTtl = 0;
        if (this.lastSpot == null || !this.lastSpot.equals(best)) {
            this.spotCasts = 0;
            this.spotCatches = 0;
            this.lastSpot = best;
        }
        this.spot = best;
        this.markProgress();
        this.useBoat = boatPossible;
        this.boat = boatPossible ? this.angler.getTrackedBoat() : null;
        this.travelTarget = Vec3.atCenterOf(best);
        double distance = Math.sqrt(this.angler.distanceToSqr(this.travelTarget));
        this.approachLimit = Math.min(600, 120 + (int) (distance * 12.0D));
        this.navFails = 0;
        this.pathCool = 0;
        if (this.angler.isStaying()) {
            if (Math.sqrt(this.angler.distanceToSqr(Vec3.atCenterOf(best))) > STAY_CAST_RANGE) {
                this.angler.setReason(AnglerState.Reason.STAY_OUT_OF_RANGE);
                this.angler.failSearch();
                this.stopRequested = true;
                return;
            }
            this.useBoat = false;
            this.setState(AnglerState.CAST);
            return;
        }
        if (this.useBoat && !(this.angler.getVehicle() instanceof Boat)) {
            this.setState(AnglerState.PREPARE_BOAT);
        } else {
            this.setState(AnglerState.TRAVEL);
        }
    }

    private void tickScan() {
        if (this.relocating && this.spot != null) {
            this.tickRelocate();
        } else {
            this.tickScanInitial();
        }
    }

    private void tickScanInitial() {
        if (this.search == null) {
            this.others = null;
            this.search = new AnglerWater.Search(AnglerWater.RADIUS);
        }
        BlockPos anchor = this.anchor();
        BlockPos stayAnchor = this.angler.getStayAnchor();
        boolean guard = this.angler.isGuardingArea() && this.angler.getBoundPos() != null;
        boolean stay = this.angler.isStaying() && stayAnchor != null;
        boolean boatPossible = this.boatPossible();
        this.search.tick(this.angler.level(), anchor, pos -> {
            if (guard && !this.angler.isWithinGuard(pos)) {
                return false;
            }
            if (stay && stayAnchor.distSqr(pos) > (double) (STAY_RANGE * STAY_RANGE)) {
                return false;
            }
            if (isRejected(pos)) {
                return false;
            }
            for (BlockPos other : this.otherAnglers()) {
                if (other.distSqr(pos) < (double) (AnglerWater.CROWD_DISTANCE * AnglerWater.CROWD_DISTANCE)) {
                    return false;
                }
            }
            return true;
        });
        if (!this.search.finished()) {
            return;
        }
        BlockPos best = this.search.best(this.angler.level(), anchor, !boatPossible);
        this.search = null;
        this.others = null;
        if (best == null) {
            this.rejectSpot(this.spot);
            this.angler.failSearch();
            this.angler.setReason(AnglerState.Reason.NO_WATER);
            this.stopRequested = true;
            return;
        }
        this.acceptSpot(best, boatPossible);
    }

    private void tickRelocate() {
        BlockPos old = this.spot;
        if (old == null) {
            this.relocating = false;
            this.setState(AnglerState.SCAN);
            return;
        }
        if (this.relocateSearch == null) {
            this.others = null;
            this.relocateSearch = new AnglerWater.Relocate(this.angler.getRandom());
        }
        BlockPos stayAnchor = this.angler.getStayAnchor();
        boolean guard = this.angler.isGuardingArea() && this.angler.getBoundPos() != null;
        boolean stay = this.angler.isStaying() && stayAnchor != null;
        boolean boatPossible = this.boatPossible();
        this.relocateSearch.tick(this.angler.level(), old, RELOCATE_RINGS_PER_TICK, !boatPossible, pos -> {
            if (guard && !this.angler.isWithinGuard(pos)) {
                return false;
            }
            if (stay && stayAnchor.distSqr(pos) > (double) (STAY_RANGE * STAY_RANGE)) {
                return false;
            }
            if (isRejected(pos)) {
                return false;
            }
            for (BlockPos other : this.otherAnglers()) {
                if (other.distSqr(pos) < (double) (AnglerWater.CROWD_DISTANCE * AnglerWater.CROWD_DISTANCE)) {
                    return false;
                }
            }
            return true;
        });
        if (!this.relocateSearch.finished()) {
            return;
        }
        BlockPos best = this.relocateSearch.result();
        this.relocateSearch = null;
        this.others = null;
        this.relocating = false;
        if (best == null) {
            this.spotCasts = 0;
            this.spotCatches = 0;
            this.spotHoldUntil = this.angler.tickCount + SPOT_HOLD_TICKS;
            this.angler.setReason(AnglerState.Reason.NO_WATER);
            this.rest(40);
            return;
        }
        this.acceptSpot(best, boatPossible);
    }

    private void abortBoat() {
        this.angler.failBoatStuck();
        this.useBoat = false;
        this.boat = null;
        this.boatTask = BOAT_TASK_NONE;
        this.angler.getNavigation().stop();
        this.setState(this.travelTarget == null ? AnglerState.IDLE : AnglerState.TRAVEL);
    }

    private void tickPrepareBoat() {
        int limit = this.boatTask != BOAT_TASK_NONE ? BOAT_TASK_TICKS : BOAT_PREPARE_TICKS;
        if (this.stateTicks > limit) {
            this.abortBoat();
            return;
        }
        if (this.boatTask == BOAT_TASK_FETCH) {
            this.tickFetchBoat();
            return;
        }
        if (this.boatTask == BOAT_TASK_STORE) {
            this.tickStoreBoat();
            return;
        }
        if (this.angler.getVehicle() instanceof Boat) {
            this.setState(this.travelTarget == null ? AnglerState.IDLE : AnglerState.TRAVEL);
            return;
        }
        Boat target = this.boat;
        if (target == null || target.isRemoved() || !target.getPassengers().isEmpty()
                || !this.angler.isOwnBoat(target)) {
            target = this.angler.getTrackedBoat();
            this.boat = target;
        }
        if (target != null && !target.isRemoved()) {
            if (this.angler.distanceToSqr(target) < 4.0D) {
                this.angler.getNavigation().stop();
                this.angler.startRiding(target, true);
                this.angler.rememberBoat(target);
                this.markProgress();
                this.setState(this.travelTarget == null ? AnglerState.IDLE : AnglerState.TRAVEL);
                return;
            }
            this.walkTo(target.blockPosition());
            return;
        }
        if (!AnglerBoats.hasPlaceableBoatItemInInventory(this.angler)) {
            this.boatTask = BOAT_TASK_FETCH;
            return;
        }
        BlockPos water = this.boatWaterSpot();
        if (water == null) {
            if (this.walkTowardBoatWater()) {
                return;
            }
            if (++this.fails > BOAT_PLACE_FAILS) {
                this.abortBoat();
            }
            return;
        }
        if (this.angler.distanceToSqr(Vec3.atCenterOf(water)) > 36.0D) {
            if (this.walkTowardBoatWater()) {
                return;
            }
            if (++this.fails > BOAT_PLACE_FAILS) {
                this.abortBoat();
            }
            return;
        }
        if (this.angler.distanceToSqr(Vec3.atCenterOf(water)) > 6.25D) {
            this.walkTo(water);
            return;
        }
        this.angler.getNavigation().stop();
        Boat placed = AnglerBoats.placeBoat(this.angler, water);
        if (placed != null) {
            this.fails = 0;
            this.boat = placed;
            this.angler.markBoatPlaced(placed);
            this.markProgress();
            return;
        }
        if (++this.fails > BOAT_PLACE_FAILS) {
            this.abortBoat();
        }
    }

    private void tickFetchBoat() {
        if (!this.angler.isBoatEnabled() || AnglerBoats.holdsBoatItem(this.angler)) {
            this.boatTask = BOAT_TASK_NONE;
            this.rest(20);
            return;
        }
        BlockPos storage = this.toolStoragePos(true);
        if (storage == null) {
            this.angler.failBoatFetch();
            this.angler.setReason(AnglerState.Reason.BOAT_MISSING);
            this.boatTask = BOAT_TASK_NONE;
            this.rest(40);
            return;
        }
        if (this.angler.distanceToSqr(Vec3.atCenterOf(storage)) > 4.0D) {
            this.walkTo(storage);
            return;
        }
        this.angler.getNavigation().stop();
        Container container = AnglerServant.getContainerAt(this.angler.level(), storage);
        if (container == null || !AnglerBoats.takeBoatItem(container, this.angler)) {
            this.angler.failBoatFetch();
            this.angler.setReason(AnglerState.Reason.BOAT_MISSING);
            this.boatTask = BOAT_TASK_NONE;
            this.rest(40);
            return;
        }
        this.boatTask = BOAT_TASK_NONE;
        this.markProgress();
        this.rest(20);
    }

    private void tickStoreBoat() {
        if (!AnglerBoats.hasPlaceableBoatItemInInventory(this.angler)) {
            this.boatTask = BOAT_TASK_NONE;
            this.rest(20);
            return;
        }
        BlockPos storage = this.toolStoragePos(false);
        if (storage == null) {
            this.boatTask = BOAT_TASK_NONE;
            this.rest(40);
            return;
        }
        if (this.angler.distanceToSqr(Vec3.atCenterOf(storage)) > 4.0D) {
            this.walkTo(storage);
            return;
        }
        this.angler.getNavigation().stop();
        Container container = AnglerServant.getContainerAt(this.angler.level(), storage);
        if (container == null || !AnglerBoats.depositBoatItem(container, this.angler)) {
            this.angler.failBoatSearch();
        }
        this.boatTask = BOAT_TASK_NONE;
        this.markProgress();
        this.rest(20);
    }

    @Nullable
    private BlockPos boatWaterSpot() {
        if (this.boatSpotTtl > 0 && this.boatSpot != null) {
            return this.boatSpot;
        }
        BlockPos current = this.spot;
        BlockPos found = null;
        if (current != null && AnglerWater.isWater(this.angler.level(), current)
                && AnglerBoats.hasBoatRoom(this.angler.level(), current)
                && AnglerBoats.standableNear(this.angler.level(), current) != null) {
            found = current;
        }
        if (found == null) {
            BlockPos nearby = AnglerBoats.findBoatSpot(this.angler.level(), this.angler.blockPosition(),
                    BOAT_PLACE_RANGE);
            if (nearby != null && AnglerBoats.standableNear(this.angler.level(), nearby) != null) {
                found = nearby;
            }
        }
        if (found == null && current != null && AnglerWater.isWater(this.angler.level(), current)
                && AnglerBoats.hasBoatRoom(this.angler.level(), current)) {
            found = current;
        }
        if (found == null) {
            found = AnglerBoats.findBoatSpot(this.angler.level(), this.angler.blockPosition(), BOAT_PLACE_RANGE);
        }
        this.boatSpot = found;
        this.boatSpotTtl = 20;
        return found;
    }

    private boolean walkTowardBoatWater() {
        Vec3 dest = null;
        BlockPos current = this.spot;
        if (current != null) {
            BlockPos shore = AnglerBoats.standableNear(this.angler.level(), current);
            if (shore != null) {
                dest = Vec3.atBottomCenterOf(shore.above());
            } else if (this.travelTarget != null) {
                dest = this.travelTarget;
            } else {
                dest = Vec3.atCenterOf(current);
            }
        } else if (this.travelTarget != null) {
            dest = this.travelTarget;
        }
        if (dest == null || this.angler.distanceToSqr(dest) <= 9.0D) {
            return false;
        }
        this.walkTo(BlockPos.containing(dest));
        return true;
    }

    private void tickTravel() {
        Vec3 target = this.travelTarget;
        if (target == null) {
            this.setState(AnglerState.IDLE);
            return;
        }
        if (this.stateTicks > this.approachLimit) {
            this.rejectSpot(this.spot);
            this.spot = null;
            this.angler.failSearch();
            this.angler.setReason(AnglerState.Reason.NO_WATER);
            this.stopRequested = true;
            return;
        }
        if (this.angler.getVehicle() instanceof Boat boat) {
            if (this.angler.distanceToSqr(target) <= (double) (BOAT_ARRIVE * BOAT_ARRIVE)) {
                this.angler.getNavigation().stop();
                this.setState(AnglerState.CAST);
                return;
            }
            AnglerBoats.steer(boat, target, this.angler);
            if (this.stateTicks % AGROUND_CHECK == 0) {
                Vec3 current = new Vec3(boat.getX(), boat.getY(), boat.getZ());
                if (this.lastBoatPos != null && current.distanceToSqr(this.lastBoatPos) < 0.25D) {
                    this.angler.stopRiding();
                    this.angler.failBoatStuck();
                    this.useBoat = false;
                    this.boat = null;
                    this.pathCool = 0;
                }
                this.lastBoatPos = current;
            }
            return;
        }
        this.lastBoatPos = null;
        if (this.angler.distanceToSqr(target) <= (double) (CAST_RANGE * CAST_RANGE)) {
            this.angler.getNavigation().stop();
            this.setState(AnglerState.CAST);
            return;
        }
        BlockPos stand = AnglerBoats.standableNear(this.angler.level(), BlockPos.containing(target));
        this.walkTo(stand != null ? stand : BlockPos.containing(target));
        this.angler.getLookControl().setLookAt(target.x, target.y, target.z, 30.0F, 30.0F);
        if (this.stateTicks > 60 && this.angler.getNavigation().isDone()
                && this.angler.distanceToSqr(target) > (double) (CAST_RANGE * CAST_RANGE)) {
            if (++this.navFails > NAV_FAILS) {
                this.rejectSpot(this.spot);
                this.spot = null;
                this.angler.failSearch();
                this.angler.setReason(AnglerState.Reason.NO_WATER);
                this.stopRequested = true;
            } else {
                this.pathCool = 0;
            }
        }
    }

    private void tickCast() {
        BlockPos spot = this.spot;
        if (spot == null || !AnglerWater.isWater(this.angler.level(), spot)) {
            this.rejectSpot(spot);
            this.spot = null;
            this.relocating = false;
            this.setState(AnglerState.SCAN);
            return;
        }
        Vec3 target = Vec3.atCenterOf(spot);
        if (!(this.angler.getVehicle() instanceof Boat)) {
            this.angler.getLookControl().setLookAt(target.x, target.y, target.z, 30.0F, 30.0F);
        }
        if (!this.angler.isCasting()) {
            this.angler.setCasting(true);
            this.castTick = 0;
        }
        if (this.castTick < AnglerServant.CAST_DELAY_TICKS) {
            ++this.castTick;
            if (this.stateTicks > 40) {
                this.angler.stopCasting();
                this.setState(AnglerState.SCAN);
            }
            return;
        }
        if (this.angler.hasFishingHook()) {
            this.setState(AnglerState.WATCH);
            return;
        }
        int lure = EnchantmentHelper.getFishingSpeedBonus(this.angler.getMainHandItem());
        int luck = EnchantmentHelper.getFishingLuckBonus(this.angler.getMainHandItem());
        AnglerFishingHook hook = new AnglerFishingHook(this.angler, this.angler.level(), luck, lure, target);
        this.angler.level().addFreshEntity(hook);
        this.angler.level().playSound(null, this.angler.getX(), this.angler.getY(), this.angler.getZ(),
                SoundEvents.FISHING_BOBBER_THROW, SoundSource.NEUTRAL, 0.5F,
                0.4F / (this.angler.getRandom().nextFloat() * 0.4F + 0.8F));
        this.angler.swing(InteractionHand.MAIN_HAND);
        this.watchdog = 0;
        this.haulFailures = 0;
        this.agroundTicks = 0;
        ++this.spotCasts;
        this.setState(AnglerState.WATCH);
    }

    private void tickWatch() {
        if (this.angler.hasFishingHook()) {
            return;
        }
        this.angler.stopCasting();
        if (!AnglerServant.isFishingRod(this.angler.getMainHandItem())) {
            this.setState(AnglerState.RESUPPLY);
            return;
        }
        if (this.angler.storage.nearlyFull()) {
            this.setState(AnglerState.HAUL_TRAVEL);
            return;
        }
        BlockPos spot = this.spot;
        if (spot != null && !AnglerWater.isWater(this.angler.level(), spot)) {
            this.spot = null;
        }
        this.rest(20 + this.angler.getRandom().nextInt(20));
    }

    private void tickResupply() {
        this.ensureOnFoot();
        if (AnglerServant.isFishingRod(this.angler.getMainHandItem())) {
            this.setState(AnglerState.IDLE);
            return;
        }
        if (this.angler.storage.equipRodFromInventory()) {
            this.markProgress();
            this.setState(AnglerState.IDLE);
            return;
        }
        BlockPos pos = this.rodStoragePos();
        if (pos == null) {
            if (this.stateTicks > 40) {
                this.angler.setReason(AnglerState.Reason.NO_ROD);
                this.angler.notice("info.goetyawaken.angler.rod_missing");
                this.stopRequested = true;
            }
            return;
        }
        if (this.angler.distanceToSqr(Vec3.atCenterOf(pos)) > 6.25D) {
            this.walkTo(pos);
            if (this.stateTicks > RESUPPLY_TICKS) {
                this.angler.setReason(AnglerState.Reason.NO_ROD);
                this.angler.notice("info.goetyawaken.angler.rod_missing");
                this.stopRequested = true;
            }
            return;
        }
        this.angler.getNavigation().stop();
        Container container = AnglerServant.getContainerAt(this.angler.level(), pos);
        if (container != null) {
            this.angler.storage.takeRodFrom(container);
        }
        if (AnglerServant.isFishingRod(this.angler.getMainHandItem())) {
            this.markProgress();
            this.setState(AnglerState.IDLE);
        } else if (this.stateTicks > RESUPPLY_TICKS) {
            this.angler.setReason(AnglerState.Reason.NO_ROD);
            this.stopRequested = true;
        }
    }

    private void tickHaulTravel() {
        BlockPos storage = this.angler.storage.usableStoragePos();
        if (storage == null) {
            this.setState(AnglerState.DELIVER);
            return;
        }
        if (this.angler.isStaying() && this.angler.distanceToSqr(Vec3.atCenterOf(storage)) > 16.0D) {
            this.setState(AnglerState.DELIVER);
            return;
        }
        if (this.angler.getVehicle() instanceof Boat boat) {
            if (this.stateTicks > HAUL_TICKS) {
                ++this.haulFailures;
                this.angler.blockContainer(storage,
                        this.haulFailures >= 2 ? ESCALATED_BLOCK_TICKS : CONTAINER_BLOCK_TICKS);
                if (this.ashoreWithBoat(boat)) {
                    this.setState(AnglerState.DELIVER);
                } else {
                    this.angler.failBoatStuck();
                    this.useBoat = false;
                    this.boat = null;
                    this.rest(40);
                }
                return;
            }
            this.sailToDock(boat, storage);
            return;
        }
        if (this.stateTicks > HAUL_TICKS) {
            ++this.haulFailures;
            this.angler.blockContainer(storage,
                    this.haulFailures >= 2 ? ESCALATED_BLOCK_TICKS : CONTAINER_BLOCK_TICKS);
            this.setState(AnglerState.DELIVER);
            return;
        }
        if (this.angler.distanceToSqr(Vec3.atCenterOf(storage)) <= 9.0D) {
            this.angler.getNavigation().stop();
            this.setState(AnglerState.HAUL_STORE);
            return;
        }
        this.walkTo(storage);
    }

    private boolean landedNearby() {
        if (this.stateTicks % 10 == 0) {
            this.landed = AnglerBoats.hasLandAdjacent(this.angler.level(), this.angler.blockPosition());
        }
        return this.landed;
    }

    private void sailToDock(Boat boat, BlockPos storage) {
        if (this.dock == null) {
            this.dock = AnglerBoats.findDock(this.angler.level(), storage, DOCK_RANGE);
        }
        Vec3 target = this.dock != null ? Vec3.atCenterOf(this.dock) : Vec3.atCenterOf(storage);
        boolean landed = this.landedNearby();
        if (landed && this.angler.distanceToSqr(Vec3.atCenterOf(storage)) <= 256.0D) {
            this.ashoreWithBoat(boat);
            return;
        }
        if (this.stateTicks >= BOAT_ASHORE_TICKS || this.aground(boat)) {
            this.dock = AnglerBoats.findDock(this.angler.level(), this.angler.blockPosition(), 16);
            if (this.dock == null || this.stateTicks >= BOAT_ASHORE_TICKS) {
                this.ashoreWithBoat(boat);
                return;
            }
            this.lastBoatPos = null;
            this.agroundTicks = 0;
        }
        AnglerBoats.steer(boat, target, this.angler);
        if (landed && target.distanceToSqr(this.angler.position()) < 6.25D) {
            this.ashoreWithBoat(boat);
        }
    }

    private boolean aground(Boat boat) {
        if (this.stateTicks % AGROUND_CHECK != 0) {
            return false;
        }
        Vec3 current = new Vec3(boat.getX(), boat.getY(), boat.getZ());
        if (this.lastBoatPos != null && current.distanceToSqr(this.lastBoatPos) < 0.25D) {
            ++this.agroundTicks;
        } else {
            this.agroundTicks = 0;
        }
        this.lastBoatPos = current;
        return this.agroundTicks >= 3;
    }

    private boolean ashoreWithBoat(@Nullable Boat boat) {
        BlockPos from = boat != null ? boat.blockPosition() : this.angler.blockPosition();
        if (boat != null) {
            this.angler.rememberBoat(boat);
        }
        BlockPos shore = AnglerBoats.findShore(this.angler.level(), from, 6);
        if (shore == null) {
            shore = AnglerBoats.findShore(this.angler.level(), from, 2);
        }
        if (shore == null) {
            shore = AnglerBoats.findShore(this.angler.level(), from, 12);
        }
        if (shore == null) {
            this.dock = null;
            this.lastBoatPos = null;
            this.agroundTicks = 0;
            this.landed = false;
            this.landCool = 200;
            return this.angler.getVehicle() == null;
        }
        this.dismount();
        this.angler.teleportTo(shore.getX() + 0.5D, shore.getY() + 1.0D, shore.getZ() + 0.5D);
        this.angler.setDeltaMovement(Vec3.ZERO);
        this.angler.getNavigation().stop();
        this.angler.fallDistance = 0.0F;
        this.dock = null;
        this.lastBoatPos = null;
        this.agroundTicks = 0;
        this.landed = false;
        this.boat = null;
        this.landCool = 0;
        return true;
    }

    private void dismount() {
        Entity vehicle = this.angler.getVehicle();
        if (vehicle == null) {
            return;
        }
        this.angler.stopRiding();
        if (this.angler.getVehicle() != null) {
            this.angler.getVehicle().ejectPassengers();
        }
        if (this.angler.getVehicle() != null) {
            this.angler.setPos(this.angler.getX(), this.angler.getY(), this.angler.getZ());
            Entity current = this.angler.getVehicle();
            current.ejectPassengers();
            this.angler.stopRiding();
        }
        this.angler.getNavigation().stop();
    }

    private void ensureOnFoot() {
        if (this.angler.getVehicle() != null && this.landCool <= 0) {
            this.ashoreWithBoat(this.angler.getVehicle() instanceof Boat boat ? boat : null);
        }
    }

    private void tickHaulStore() {
        this.angler.storage.invalidateStorage();
        BlockPos pos = this.angler.storage.usableStoragePos();
        if (pos == null) {
            this.setState(this.angler.canCollectBoat() ? AnglerState.COLLECT_BOAT : AnglerState.DELIVER);
            return;
        }
        Container container = AnglerServant.getContainerAt(this.angler.level(), pos);
        if (container == null) {
            this.angler.blockContainer(pos);
            this.setState(AnglerState.DELIVER);
            return;
        }
        int moved = this.angler.storage.unloadInto(container);
        if (moved == 0) {
            if (!this.angler.storage.targetHasRoomFor(container)) {
                this.angler.blockContainer(pos);
            }
            this.setState(this.angler.canCollectBoat() ? AnglerState.COLLECT_BOAT : AnglerState.DELIVER);
            return;
        }
        this.haulFailures = 0;
        this.markProgress();
        this.angler.storage.invalidate();
        if (this.angler.canCollectBoat()) {
            this.setState(AnglerState.COLLECT_BOAT);
        } else {
            this.rest(20);
        }
    }

    private void tickDeliver() {
        this.ensureOnFoot();
        if (this.stateTicks % 100 == 0) {
            this.angler.storage.invalidateStorage();
        }
        if (this.angler.storage.usableStoragePos() != null && this.stateTicks > 0 && this.stateTicks % 20 == 0) {
            this.setState(AnglerState.HAUL_TRAVEL);
            return;
        }
        if (!this.angler.storage.nearlyFull()) {
            this.rest(20);
            return;
        }
        LivingEntity owner = this.angler.getTrueOwner();
        if (owner == null) {
            this.angler.setReason(AnglerState.Reason.NO_OWNER);
            this.angler.getNavigation().stop();
            return;
        }
        double distance = this.angler.distanceToSqr(owner);
        if (distance > (double) (DELIVER_RANGE * DELIVER_RANGE)) {
            this.angler.setReason(AnglerState.Reason.OWNER_FAR);
            this.angler.getNavigation().stop();
            this.angler.getLookControl().setLookAt(owner, 30.0F, 30.0F);
            return;
        }
        if (distance > (double) (THROW_RANGE * THROW_RANGE)) {
            this.walkTo(owner.blockPosition());
            this.angler.getLookControl().setLookAt(owner, 30.0F, 30.0F);
            return;
        }
        this.angler.getNavigation().stop();
        this.angler.getLookControl().setLookAt(owner, 30.0F, 30.0F);
        if (!(owner instanceof Player player)) {
            return;
        }
        ItemStack next = this.angler.storage.peekCatch();
        if (next.isEmpty()) {
            this.rest(20);
            return;
        }
        if (!ownerHasRoom(player, next)) {
            this.angler.setReason(AnglerState.Reason.OWNER_FULL);
            return;
        }
        if (this.throwCool > 0) {
            --this.throwCool;
            return;
        }
        ItemStack stack = this.angler.storage.takeCatch();
        if (stack.isEmpty()) {
            this.rest(20);
            return;
        }
        BehaviorUtils.throwItem(this.angler, stack, owner.position());
        this.angler.playSound(SoundEvents.ITEM_PICKUP, 1.0F, 1.0F);
        this.markProgress();
        if (++this.thrownBatch >= THROW_BATCH) {
            this.thrownBatch = 0;
            this.throwCool = THROW_PAUSE;
        } else {
            this.throwCool = THROW_INTERVAL;
        }
    }

    private static boolean ownerHasRoom(Player player, ItemStack stack) {
        if (player.getInventory().getFreeSlot() != -1) {
            return true;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); ++i) {
            ItemStack existing = player.getInventory().getItem(i);
            if (!existing.isEmpty() && ItemStack.isSameItemSameTags(existing, stack)
                    && existing.getCount() < existing.getMaxStackSize()) {
                return true;
            }
        }
        return false;
    }

    private void tickCollectBoat() {
        this.ensureOnFoot();
        if (!this.angler.canCollectBoat()) {
            this.rest(20);
            return;
        }
        Boat own = this.angler.getTrackedBoat();
        if (own == null || own.isRemoved() || !this.angler.isOwnBoat(own)) {
            own = null;
            for (Boat candidate : this.angler.level().getEntitiesOfClass(Boat.class,
                    this.angler.getBoundingBox().inflate(AnglerServant.BOAT_TRACK_RANGE))) {
                if (this.angler.isOwnBoat(candidate)) {
                    own = candidate;
                    break;
                }
            }
        }
        if (own == null || own.isRemoved() || this.stateTicks > COLLECT_TICKS) {
            this.angler.getNavigation().stop();
            this.angler.clearRememberedBoat();
            this.rest(40);
            return;
        }
        if (this.angler.distanceToSqr(own) > 4.0D) {
            this.walkTo(own.blockPosition());
            return;
        }
        this.angler.getNavigation().stop();
        if (AnglerBoats.collectBoat(this.angler, own)) {
            this.angler.clearRememberedBoat();
            this.markProgress();
            this.rest(20);
        } else {
            this.rest(100);
        }
    }
}
