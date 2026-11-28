package com.k1sak1.goetyawaken.utils;

import com.k1sak1.goetyawaken.common.compat.ModLoadedUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;

public final class FarmersDelightEffects {
    private static final ResourceLocation COMFORT = new ResourceLocation("farmersdelight", "comfort");
    private static final ResourceLocation NOURISHMENT = new ResourceLocation("farmersdelight", "nourishment");

    private FarmersDelightEffects() {
    }

    public static void applyComfort(LivingEntity entity, int duration) {
        apply(entity, COMFORT, duration);
    }

    public static void applyNourishment(LivingEntity entity, int duration) {
        apply(entity, NOURISHMENT, duration);
    }

    private static void apply(LivingEntity entity, ResourceLocation id, int duration) {
        if (!ModLoadedUtil.isModLoaded(ModLoadedUtil.FARMERS_DELIGHT)) {
            return;
        }
        MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(id);
        if (effect != null) {
            entity.addEffect(new MobEffectInstance(effect, duration, 0, false, false, true));
        }
    }
}
