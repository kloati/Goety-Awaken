package com.k1sak1.goetyawaken.common.container.slot;

import com.k1sak1.goetyawaken.common.entities.ally.illager.AnglerServant;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class AnglerRodSlot extends Slot {
    private static final Container DUMMY = new SimpleContainer(1);

    private final AnglerServant angler;

    public AnglerRodSlot(AnglerServant angler, int x, int y) {
        super(DUMMY, 0, x, y);
        this.angler = angler;
    }

    @Override
    public ItemStack getItem() {
        return this.angler.getMainHandItem();
    }

    @Override
    public void set(ItemStack stack) {
        this.angler.setItemSlot(EquipmentSlot.MAINHAND, stack);
        this.setChanged();
    }

    @Override
    public void setChanged() {
        this.angler.storage.invalidateStats();
    }

    @Override
    public ItemStack remove(int amount) {
        ItemStack current = this.angler.getMainHandItem();
        if (current.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (amount >= current.getCount()) {
            ItemStack result = current.copy();
            this.angler.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            this.setChanged();
            return result;
        }
        ItemStack result = current.split(amount);
        this.setChanged();
        return result;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return AnglerServant.isFishingRod(stack);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean mayPickup(Player player) {
        return true;
    }
}