package com.k1sak1.goetyawaken.common.mobenchant;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "goetyawaken")
public class SoulStealMobEnchant {

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide) {
            return;
        }
        DamageSource damageSource = event.getSource();
        if (damageSource == null
                || !(damageSource.getDirectEntity() instanceof LivingEntity killer)) {
            return;
        }
        MobEnchantCapability capability = MobEnchantEventHandler.getCapability(killer);
        if (capability != null) {
            int level = capability.getMobEnchantLevel(MobEnchantType.SOUL_STEAL);
            if (level > 0) {
                killer.heal(2.0F * (float) level);
                if (victim.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.SOUL,
                            victim.getX(), victim.getY() + victim.getBbHeight() * 0.5D, victim.getZ(),
                            8, 0.2D, 0.3D, 0.2D, 0.02D);
                }
            }
        }
    }
}