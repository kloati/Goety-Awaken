package com.k1sak1.goetyawaken.common.mobenchant;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "goetyawaken")
public class ConductiveMobEnchant {

    private static final int REFRESH_TICKS = 100;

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
        int level = capability.getMobEnchantLevel(MobEnchantType.CONDUCTIVE);
        if (level <= 0) {
            return;
        }
        MobEffectInstance current = entity.getEffect(GoetyEffects.STORMS_WRATH.get());
        if (current == null || current.getDuration() < 40) {
            entity.addEffect(new MobEffectInstance(GoetyEffects.STORMS_WRATH.get(), REFRESH_TICKS + 60, level - 1,
                    false, false, true));
        }
    }
}