package com.k1sak1.goetyawaken.mixin.client;

import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantCapability;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantEventHandler;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantType;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class FastAttackClientTickMixin {

    @Inject(method = "tickNonPassenger", at = @At("TAIL"))
    private void fastAttackClientTick(Entity entity, CallbackInfo ci) {
        if (entity instanceof LivingEntity livingEntity && !(livingEntity instanceof Player)) {
            MobEnchantCapability capability = MobEnchantEventHandler.getCapability(livingEntity);
            if (capability != null) {
                int level = capability.getMobEnchantLevel(MobEnchantType.FAST_ATTACK);
                if (level > 0) {
                    float factor = 1.0F + level * (float) Config.fastAttackSpeedPerLevel;
                    if (factor > 1.0F) {
                        float accumulated = capability.getFastAttackAccumulator() + factor;
                        int totalTicks = (int) accumulated;
                        capability.setFastAttackAccumulator(accumulated - totalTicks);
                        if (totalTicks > 1) {
                            entity.tickCount += totalTicks - 1;
                        }
                    }
                }
            }
        }
    }
}