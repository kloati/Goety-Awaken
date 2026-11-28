package com.k1sak1.goetyawaken.common.items.block;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class HellFireTrapItem extends BlockItem {
    public HellFireTrapItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("info.goetyawaken.hell_fire_trap").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("info.goetyawaken.hell_fire_trap_extra")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
