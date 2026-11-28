package com.k1sak1.goetyawaken.common.container.slot;

import com.k1sak1.goetyawaken.common.entities.ally.illager.AnglerServant;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;

public class AnglerInventorySlot extends Slot {
    private final AnglerServant angler;

    public AnglerInventorySlot(AnglerServant angler, Container container, int index, int x, int y) {
        super(container, index, x, y);
        this.angler = angler;
    }

    @Override
    public void setChanged() {
        this.angler.storage.invalidateStats();
    }
}