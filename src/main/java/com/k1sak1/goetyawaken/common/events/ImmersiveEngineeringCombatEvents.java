package com.k1sak1.goetyawaken.common.events;

import blusunrize.immersiveengineering.common.entities.IEProjectileEntity;
import com.k1sak1.goetyawaken.common.entities.ally.Integration.BulwarkServant;
import com.k1sak1.goetyawaken.common.entities.ally.Integration.CommandoServant;
import com.k1sak1.goetyawaken.common.entities.ally.Integration.FusilierServant;
import com.k1sak1.goetyawaken.config.AttributesConfig;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ImmersiveEngineeringCombatEvents {

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide) {
            return;
        }
        Entity direct = event.getSource().getDirectEntity();
        if (!(direct instanceof IEProjectileEntity projectile)) {
            return;
        }
        Entity owner = projectile.getOwner();
        float bonus = 0.0F;
        if (owner instanceof BulwarkServant) {
            bonus = AttributesConfig.BulwarkServantRangeDamage.get().floatValue();
        } else if (owner instanceof CommandoServant) {
            bonus = AttributesConfig.CommandoServantRangeDamage.get().floatValue();
        } else if (owner instanceof FusilierServant) {
            bonus = AttributesConfig.FusilierServantRangeDamage.get().floatValue();
        }
        if (bonus > 0.0F) {
            event.setAmount(event.getAmount() + bonus);
        }
    }
}
