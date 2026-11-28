package com.k1sak1.goetyawaken.common.items;

import com.k1sak1.goetyawaken.common.entities.projectiles.FireRainArrow;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class FirestreamArrowItem extends ArrowItem {

    private static final double BASE_DAMAGE = 3.2D;

    public FirestreamArrowItem() {
        super(new Properties());
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack stack, LivingEntity shooter) {
        FireRainArrow arrow = new FireRainArrow(level, shooter);
        arrow.setBaseDamage(BASE_DAMAGE);
        arrow.applyFirestreamBonus(shooter);
        return arrow;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("info.goetyawaken.firestream_arrow.arrow").withStyle(ChatFormatting.GRAY));
    }
}
