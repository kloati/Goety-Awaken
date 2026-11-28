package com.k1sak1.goetyawaken.common.mobenchant;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "goetyawaken")
public class ExposedMobEnchant {

    private static final int REFRESH_TICKS = 200;

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) {
            return;
        }
        MobEnchantCapability capability = MobEnchantEventHandler.getCapability(entity);
        if (capability == null) {
            return;
        }
        int level = capability.getMobEnchantLevel(MobEnchantType.EXPOSED);
        if (level <= 0) {
            return;
        }
        apply(entity, MobEffects.GLOWING, 0);
        apply(entity, GoetyEffects.ARROWMANTIC.get(), level - 1);
    }

    private static void apply(LivingEntity entity, MobEffect effect, int amplifier) {
        MobEffectInstance current = entity.getEffect(effect);
        if (current == null || current.getDuration() < 40) {
            entity.addEffect(new MobEffectInstance(effect, REFRESH_TICKS + 60, amplifier, false, false, true));
        }
    }
}