package com.k1sak1.goetyawaken.common.items.food;

import com.k1sak1.goetyawaken.init.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class GloomyTearFishSoupItem extends Item {
    private static final int EFFECT_DURATION = 3600;

    public GloomyTearFishSoupItem() {
        super(new Properties()
                .food(new FoodProperties.Builder()
                        .nutrition(9)
                        .saturationMod(0.8F)
                        .build())
                .stacksTo(1));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide()) {
            entity.addEffect(new MobEffectInstance(ModEffects.TEARFUL_BLAST.get(), EFFECT_DURATION, 2, false, false, true));
        }
        if (entity instanceof Player player && player.getAbilities().instabuild) {
            return result;
        }
        return new ItemStack(Items.BOWL);
    }
}
