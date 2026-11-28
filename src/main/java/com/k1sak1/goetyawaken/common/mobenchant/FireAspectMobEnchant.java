package com.k1sak1.goetyawaken.common.mobenchant;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "goetyawaken")
public class FireAspectMobEnchant {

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
            int level = capability.getMobEnchantLevel(MobEnchantType.FIRE_ASPECT);
            if (level > 0) {
                LivingEntity target = event.getEntity();
                if (!target.fireImmune()) {
                    target.setSecondsOnFire(4 * level);
                }
            }
        }
    }
}