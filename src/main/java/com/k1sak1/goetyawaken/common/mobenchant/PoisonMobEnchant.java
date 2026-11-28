package com.k1sak1.goetyawaken.common.mobenchant;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "goetyawaken")
public class PoisonMobEnchant {

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide) {
            return;
        }
        if (event.getAmount() <= 0.0F) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return;
        }
        MobEnchantCapability capability = MobEnchantEventHandler.getCapability(attacker);
        if (capability != null) {
            int level = capability.getMobEnchantLevel(MobEnchantType.POISON);
            if (level > 0 && attacker.getRandom().nextFloat() < (float) level * 0.125F) {
                event.getEntity().addEffect(new MobEffectInstance(MobEffects.POISON, 60 * level, level - 1), attacker);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity livingEntity = event.getEntity();
        if (!livingEntity.level().isClientSide) {
            return;
        }
        MobEnchantCapability capability = MobEnchantEventHandler.getCapability(livingEntity);
        if (capability != null && capability.getMobEnchantLevel(MobEnchantType.POISON) > 0) {
            if (livingEntity.getRandom().nextFloat() < 0.1F) {
                livingEntity.level().addParticle(ParticleTypes.ENTITY_EFFECT,
                        livingEntity.getRandomX(0.5D), livingEntity.getRandomY(), livingEntity.getRandomZ(0.5D),
                        0.4D, 0.8D, 0.4D);
            }
        }
    }
}