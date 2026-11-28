package com.k1sak1.goetyawaken.common.items;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tiers;

public class DoubleAxeItem extends AxeItem {

    public DoubleAxeItem() {
        super(Tiers.DIAMOND, 7.0F, -2.9F, new Item.Properties());
    }

    @Override
    public boolean isValidRepairItem(ItemStack pToRepair, ItemStack pRepair) {
        return pRepair.is(Items.IRON_INGOT)
                || pRepair.getItem() == com.Polarice3.Goety.common.items.ModItems.PALE_STEEL_INGOT.get()
                || super.isValidRepairItem(pToRepair, pRepair);
    }
}