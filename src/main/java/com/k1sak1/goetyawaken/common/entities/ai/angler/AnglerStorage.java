package com.k1sak1.goetyawaken.common.entities.ai.angler;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.k1sak1.goetyawaken.common.entities.ally.illager.AnglerServant;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class AnglerStorage {
    public static final int CATCH_SLOTS = 16;
    public static final int CACHE_TICKS = 20;

    private final AnglerServant angler;
    private int statsTtl;
    private int freeSlots;
    private int catchCount;
    private int containerTtl;

    @Nullable
    private BlockPos cachedStorage;

    public AnglerStorage(AnglerServant angler) {
        this.angler = angler;
    }

    public void tick() {
        if (this.statsTtl > 0) {
            --this.statsTtl;
        }
        if (this.containerTtl > 0) {
            --this.containerTtl;
        }
    }

    public void invalidate() {
        this.statsTtl = 0;
        this.containerTtl = 0;
    }

    public void invalidateStats() {
        this.statsTtl = 0;
    }

    public void invalidateStorage() {
        this.containerTtl = 0;
    }

    public int freeSlots() {
        refreshStats();
        return this.freeSlots;
    }

    public int catchCount() {
        refreshStats();
        return this.catchCount;
    }

    public boolean nearlyFull() {
        refreshStats();
        return this.catchCount > 0 && this.freeSlots <= 1;
    }

    private void refreshStats() {
        if (this.statsTtl > 0) {
            return;
        }
        Container cargo = this.angler.getTrackedBoatContainer();
        int free = freeSlotsOf(this.angler.getCatchBox());
        int catches = catchesOf(this.angler.getCatchBox());
        if (cargo != null) {
            free += freeSlotsOf(cargo);
            catches += catchesOf(cargo);
        }
        this.freeSlots = free;
        this.catchCount = catches;
        this.statsTtl = CACHE_TICKS;
    }

    @Nullable
    public BlockPos usableStoragePos() {
        if (this.containerTtl > 0) {
            return this.cachedStorage;
        }
        BlockPos result = null;
        BlockPos dump = this.angler.getDumpChestPos();
        if (dump != null && this.angler.getDumpChestLevel().equals(this.angler.level().dimension())
                && !this.angler.isContainerBlocked(dump) && hasRoom(dump)) {
            result = dump;
        } else {
            BlockPos chest = this.angler.getChestPos();
            if (chest != null && this.angler.getChestLevel().equals(this.angler.level().dimension())
                    && !this.angler.isContainerBlocked(chest) && hasRoom(chest)) {
                result = chest;
            }
        }
        this.cachedStorage = result;
        this.containerTtl = CACHE_TICKS;
        return result;
    }

    private boolean hasRoom(BlockPos pos) {
        Container container = AnglerServant.getContainerAt(this.angler.level(), pos);
        return container != null && targetHasRoomFor(container);
    }

    public int unloadInto(Container target) {
        int moved = moveCatches(this.angler.getCatchBox(), target);
        Container cargo = this.angler.getTrackedBoatContainer();
        if (cargo != null) {
            moved += moveCatches(cargo, target);
        }
        if (moved > 0) {
            target.setChanged();
            invalidate();
        }
        return moved;
    }

    public boolean addCatch(ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }
        ItemStack remaining = stack.copy();
        Container cargo = this.angler.getTrackedBoatContainer();
        boolean riding = cargo != null && this.angler.getVehicle() == cargo;
        if (riding) {
            remaining = insertInto(cargo, remaining);
            cargo.setChanged();
        }
        if (!remaining.isEmpty()) {
            remaining = insertInto(this.angler.getCatchBox(), remaining);
        }
        if (!remaining.isEmpty() && cargo != null && !riding) {
            remaining = insertInto(cargo, remaining);
            cargo.setChanged();
        }
        invalidateStats();
        return remaining.isEmpty();
    }

    public ItemStack peekCatch() {
        ItemStack stack = peekFirstCatch(this.angler.getCatchBox());
        if (!stack.isEmpty()) {
            return stack;
        }
        Container cargo = this.angler.getTrackedBoatContainer();
        if (cargo != null) {
            return peekFirstCatch(cargo);
        }
        return ItemStack.EMPTY;
    }

    public static ItemStack peekFirstCatch(Container container) {
        for (int i = 0; i < container.getContainerSize(); ++i) {
            ItemStack stack = container.getItem(i);
            if (AnglerServant.isCatch(stack)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    public ItemStack takeCatch() {
        ItemStack stack = takeFirstCatch(this.angler.getCatchBox());
        if (!stack.isEmpty()) {
            return stack;
        }
        Container cargo = this.angler.getTrackedBoatContainer();
        if (cargo != null) {
            return takeFirstCatch(cargo);
        }
        return ItemStack.EMPTY;
    }

    public boolean equipRodFromInventory() {
        return moveRodToHand(this.angler.getInventory()) || moveRodToHand(this.angler.getCatchBox());
    }

    public boolean takeRodFrom(Container container) {
        return moveRodToHand(container);
    }

    private boolean moveRodToHand(Container container) {
        ItemStack previous = this.angler.getMainHandItem();
        if (!previous.isEmpty() && !AnglerServant.isFishingRod(previous)) {
            this.angler.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            this.angler.storeItem(previous.copy());
        }
        for (int i = 0; i < container.getContainerSize(); ++i) {
            ItemStack stack = container.getItem(i);
            if (!AnglerServant.isFishingRod(stack)) {
                continue;
            }
            ItemStack rod = stack.split(1);
            if (stack.isEmpty()) {
                container.setItem(i, ItemStack.EMPTY);
            }
            container.setChanged();
            this.angler.setItemSlot(EquipmentSlot.MAINHAND, rod);
            this.angler.playSound(SoundEvents.ITEM_PICKUP, 1.0F, 1.0F);
            invalidateStats();
            return true;
        }
        return false;
    }

    public static boolean hasRod(Container container) {
        for (int i = 0; i < container.getContainerSize(); ++i) {
            if (AnglerServant.isFishingRod(container.getItem(i))) {
                return true;
            }
        }
        return false;
    }

    public static int freeSlotsOf(Container container) {
        int free = 0;
        for (int i = 0; i < container.getContainerSize(); ++i) {
            if (container.getItem(i).isEmpty()) {
                ++free;
            }
        }
        return free;
    }

    public boolean targetHasRoomFor(Container target) {
        if (freeSlotsOf(target) > 0) {
            return true;
        }
        return canMergeInto(target, this.angler.getCatchBox())
                || canMergeInto(target, this.angler.getTrackedBoatContainer());
    }

    private static boolean canMergeInto(Container target, @Nullable Container source) {
        if (source == null) {
            return false;
        }
        for (int i = 0; i < source.getContainerSize(); ++i) {
            ItemStack stack = source.getItem(i);
            if (!AnglerServant.isCatch(stack)) {
                continue;
            }
            for (int j = 0; j < target.getContainerSize(); ++j) {
                ItemStack slot = target.getItem(j);
                if (!slot.isEmpty() && ItemStack.isSameItemSameTags(slot, stack)
                        && slot.getCount() < Math.min(target.getMaxStackSize(), slot.getMaxStackSize())) {
                    return true;
                }
            }
        }
        return false;
    }

    public static int catchesOf(Container container) {
        int count = 0;
        for (int i = 0; i < container.getContainerSize(); ++i) {
            ItemStack stack = container.getItem(i);
            if (AnglerServant.isCatch(stack)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    public static ItemStack takeFirstCatch(Container container) {
        for (int i = 0; i < container.getContainerSize(); ++i) {
            ItemStack stack = container.getItem(i);
            if (AnglerServant.isCatch(stack)) {
                container.setItem(i, ItemStack.EMPTY);
                container.setChanged();
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    public static ItemStack insertInto(Container container, ItemStack stack) {
        ItemStack remaining = stack.copy();
        for (int i = 0; i < container.getContainerSize() && !remaining.isEmpty(); ++i) {
            ItemStack slot = container.getItem(i);
            int max = Math.min(container.getMaxStackSize(), remaining.getMaxStackSize());
            if (slot.isEmpty()) {
                container.setItem(i, remaining.split(Math.min(max, remaining.getCount())));
            } else if (ItemStack.isSameItemSameTags(slot, remaining)) {
                int space = max - slot.getCount();
                if (space > 0) {
                    int put = Math.min(space, remaining.getCount());
                    slot.grow(put);
                    remaining.shrink(put);
                    container.setItem(i, slot);
                }
            }
        }
        return remaining;
    }

    public static ItemStack spreadInto(ItemStack source, Container... targets) {
        ItemStack remaining = source.copy();
        for (Container target : targets) {
            if (remaining.isEmpty()) {
                break;
            }
            ItemStack left = insertInto(target, remaining);
            int put = remaining.getCount() - left.getCount();
            if (put > 0) {
                remaining.shrink(put);
                target.setChanged();
            }
        }
        int moved = source.getCount() - remaining.getCount();
        if (moved > 0) {
            source.shrink(moved);
        }
        return remaining;
    }

    private static int moveCatches(Container from, Container to) {
        int moved = 0;
        for (int i = 0; i < from.getContainerSize(); ++i) {
            ItemStack stack = from.getItem(i);
            if (!AnglerServant.isCatch(stack)) {
                continue;
            }
            ItemStack remaining = insertInto(to, stack);
            int put = stack.getCount() - remaining.getCount();
            if (put > 0) {
                from.setItem(i, remaining.isEmpty() ? ItemStack.EMPTY : remaining);
                from.setChanged();
                moved += put;
            }
        }
        return moved;
    }

    public static final class TransferSim {
        private final List<SizedContainer> sims = new ArrayList<>();

        public TransferSim(Container... targets) {
            for (Container target : targets) {
                SizedContainer copy = new SizedContainer(target.getContainerSize(), target.getMaxStackSize());
                for (int i = 0; i < target.getContainerSize(); ++i) {
                    copy.setItem(i, target.getItem(i).copy());
                }
                this.sims.add(copy);
            }
        }

        public boolean add(ItemStack stack, int from) {
            return add(stack, from, this.sims.size());
        }

        public boolean add(ItemStack stack, int from, int to) {
            ItemStack remaining = stack.copy();
            for (int i = from; i < to && i < this.sims.size() && !remaining.isEmpty(); ++i) {
                remaining = insertInto(this.sims.get(i), remaining);
            }
            return remaining.isEmpty();
        }
    }

    private static final class SizedContainer extends SimpleContainer {
        private final int maxStackSize;

        private SizedContainer(int size, int maxStackSize) {
            super(size);
            this.maxStackSize = maxStackSize;
        }

        @Override
        public int getMaxStackSize() {
            return this.maxStackSize;
        }
    }
}
