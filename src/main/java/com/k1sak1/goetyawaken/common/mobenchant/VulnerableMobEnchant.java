package com.k1sak1.goetyawaken.common.mobenchant;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "goetyawaken")
public class VulnerableMobEnchant {

    private static final float DAMAGE_PERCENT_PER_LEVEL = 0.10F;

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || event.getAmount() <= 0.0F) {
            return;
        }
        MobEnchantCapability capability = MobEnchantEventHandler.getCapability(entity);
        if (capability == null) {
            return;
        }
        int level = capability.getMobEnchantLevel(MobEnchantType.VULNERABLE);
        if (level <= 0) {
            return;
        }
        event.setAmount(event.getAmount() * (1.0F + DAMAGE_PERCENT_PER_LEVEL * level));
    }
}