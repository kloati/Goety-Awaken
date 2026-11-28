package com.k1sak1.goetyawaken.common.container.slot;

import com.Polarice3.Goety.common.items.ModItems;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class WaystoneSlot extends Slot {
    public WaystoneSlot(Container container, int index, int x, int y) {
        super(container, index, x, y);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return stack.is(ModItems.WAYSTONE.get());
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }
}