package com.k1sak1.goetyawaken.common.items;

import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

public class SlicerCrossbowItem extends CrossbowItem {

    public SlicerCrossbowItem() {
        super(new Item.Properties().stacksTo(1).durability(465));
    }

    @Override
    public Rarity getRarity(ItemStack stack) {
        return Rarity.UNCOMMON;
    }
}