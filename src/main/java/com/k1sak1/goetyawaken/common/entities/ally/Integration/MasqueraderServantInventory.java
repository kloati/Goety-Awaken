package com.k1sak1.goetyawaken.common.entities.ally.Integration;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

public class MasqueraderServantInventory extends SimpleContainer {
    public static final int WEAPON_SLOTS = 9;
    private final MasqueraderServant servant;

    public MasqueraderServantInventory(MasqueraderServant servant) {
        super(27);
        this.servant = servant;
    }

    private boolean isWeapon(ItemStack itemStack) {
        return this.servant.isMainWeapon(itemStack);
    }

    @Override
    public boolean canAddItem(ItemStack itemStack) {
        if (this.isWeapon(itemStack) && this.hasRoomInRange(itemStack, 0, WEAPON_SLOTS)) {
            return true;
        }
        return this.hasRoomInRange(itemStack, WEAPON_SLOTS, this.getContainerSize());
    }

    @Override
    public ItemStack addItem(ItemStack itemStack) {
        ItemStack itemstack = itemStack.copy();
        if (this.isWeapon(itemstack)) {
            this.mergeIntoRange(itemstack, 0, WEAPON_SLOTS);
            this.moveToEmptySlot(itemstack, 0, WEAPON_SLOTS);
        }
        if (!itemstack.isEmpty()) {
            this.mergeIntoRange(itemstack, WEAPON_SLOTS, this.getContainerSize());
            this.moveToEmptySlot(itemstack, WEAPON_SLOTS, this.getContainerSize());
        }
        return itemstack;
    }

    private boolean hasRoomInRange(ItemStack stack, int start, int end) {
        for (int i = start; i < end; ++i) {
            ItemStack itemStack = this.getItem(i);
            if (itemStack.isEmpty() || ItemStack.isSameItemSameTags(itemStack, stack)
                    && itemStack.getCount() < itemStack.getMaxStackSize()) {
                return true;
            }
        }
        return false;
    }

    private void mergeIntoRange(ItemStack stack, int start, int end) {
        for (int i = start; i < end && !stack.isEmpty(); ++i) {
            ItemStack itemStack = this.getItem(i);
            if (!itemStack.isEmpty() && ItemStack.isSameItemSameTags(itemStack, stack)) {
                int j = Math.min(itemStack.getMaxStackSize(), stack.getMaxStackSize()) - itemStack.getCount();
                if (j > 0) {
                    int k = Math.min(j, stack.getCount());
                    itemStack.grow(k);
                    stack.shrink(k);
                    this.setChanged();
                }
            }
        }
    }

    private void moveToEmptySlot(ItemStack stack, int start, int end) {
        if (stack.isEmpty()) {
            return;
        }
        for (int i = start; i < end; ++i) {
            if (this.getItem(i).isEmpty()) {
                this.setItem(i, stack.copy());
                stack.setCount(0);
                return;
            }
        }
    }
}
