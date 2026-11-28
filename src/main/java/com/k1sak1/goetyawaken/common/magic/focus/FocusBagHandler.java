package com.k1sak1.goetyawaken.common.magic.focus;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;

import java.util.function.Predicate;

public class FocusBagHandler extends ItemStackHandler {

    private final Predicate<ItemStack> filter;

    public FocusBagHandler(int size, Predicate<ItemStack> filter) {
        super(size);
        this.filter = filter;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return this.filter.test(stack);
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }
}
