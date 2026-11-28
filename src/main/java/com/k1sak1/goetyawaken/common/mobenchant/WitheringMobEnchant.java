package com.k1sak1.goetyawaken.common.mobenchant;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "goetyawaken")
public class WitheringMobEnchant {

    private static final int INTERVAL_TICKS = 40;
    private static final float DAMAGE_PER_LEVEL = 1.0F;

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
        int level = capability.getMobEnchantLevel(MobEnchantType.WITHERING);
        if (level <= 0) {
            return;
        }
        if (entity.level().getGameTime() % INTERVAL_TICKS != 0L) {
            return;
        }
        entity.hurt(entity.damageSources().wither(), DAMAGE_PER_LEVEL * level);
        entity.addEffect(new MobEffectInstance(MobEffects.WITHER, INTERVAL_TICKS, level - 1, false, false, true));
    }
}