package com.k1sak1.goetyawaken.common.items.food;

import com.k1sak1.goetyawaken.init.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class FangCrunchItem extends Item {
    private static final int EFFECT_DURATION = 3600;

    public FangCrunchItem() {
        super(new Properties()
                .food(new FoodProperties.Builder()
                        .nutrition(6)
                        .saturationMod(0.6F)
                        .build()));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide()) {
            entity.addEffect(new MobEffectInstance(ModEffects.FANG_AMBUSH.get(), EFFECT_DURATION, 0, false, false, true));
        }
        return result;
    }
}
