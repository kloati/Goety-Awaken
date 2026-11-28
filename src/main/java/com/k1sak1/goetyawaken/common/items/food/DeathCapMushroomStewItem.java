package com.k1sak1.goetyawaken.common.items.food;

import com.k1sak1.goetyawaken.init.ModEffects;
import com.k1sak1.goetyawaken.utils.FarmersDelightEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class DeathCapMushroomStewItem extends Item {
    private static final int EFFECT_DURATION = 24000;

    public DeathCapMushroomStewItem() {
        super(new Properties()
                .food(new FoodProperties.Builder()
                        .nutrition(10)
                        .saturationMod(0.9F)
                        .build())
                .stacksTo(1));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide()) {
            entity.addEffect(new MobEffectInstance(ModEffects.BERSERK.get(), EFFECT_DURATION, 1, false, false, true));
            FarmersDelightEffects.applyComfort(entity, EFFECT_DURATION);
        }
        if (entity instanceof Player player && player.getAbilities().instabuild) {
            return result;
        }
        return new ItemStack(Items.BOWL);
    }
}
