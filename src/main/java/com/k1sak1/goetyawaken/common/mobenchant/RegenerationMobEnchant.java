package com.k1sak1.goetyawaken.common.mobenchant;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "goetyawaken")
public class RegenerationMobEnchant {

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity.level().isClientSide) {
            return;
        }
        MobEnchantCapability capability = MobEnchantEventHandler.getCapability(livingEntity);
        if (capability != null) {
            int level = capability.getMobEnchantLevel(MobEnchantType.REGENERATION);
            if (level > 0) {
                if (livingEntity.getHealth() >= livingEntity.getMaxHealth()) {
                    return;
                }
                int threshold = (60 + level - 1) / level;
                int accumulator = capability.getRegenerationTickAccumulator() + 1;
                if (accumulator >= threshold) {
                    accumulator = 0;
                    livingEntity.heal(1.0F);
                    if (livingEntity.level() instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(ParticleTypes.ENTITY_EFFECT,
                                livingEntity.getX(), livingEntity.getY() + livingEntity.getBbHeight() * 0.5D, livingEntity.getZ(),
                                4, 0.2D, 0.2D, 0.2D, 0.0D);
                    }
                }
                capability.setRegenerationTickAccumulator(accumulator);
            }
        }
    }
}