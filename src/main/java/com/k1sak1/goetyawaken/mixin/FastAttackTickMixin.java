package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.ally.golem.RedstoneMonstrosity;
import com.Polarice3.Goety.common.entities.hostile.illagers.HostileRedstoneMonstrosity;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantCapability;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantEventHandler;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class FastAttackTickMixin {

    @Shadow
    private void tickPassenger(Entity ridingEntity, Entity passengerEntity) {
    }

    @Inject(method = "tickNonPassenger", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/Entity;tickCount:I", opcode = 181, shift = At.Shift.AFTER), cancellable = true)
    private void fastAttackTick(Entity entity, CallbackInfo ci) {
        if (entity instanceof LivingEntity livingEntity && !(livingEntity instanceof Player) && entity.canUpdate()) {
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
                            ci.cancel();
                            entity.tick();
                            for (int i = 1; i < totalTicks && !entity.isRemoved(); i++) {
                                ++entity.tickCount;
                                entity.tick();
                            }
                            for (Entity passenger : entity.getPassengers()) {
                                this.tickPassenger(entity, passenger);
                            }
                        }
                    }
                    if (entity instanceof RedstoneMonstrosity || entity instanceof HostileRedstoneMonstrosity) {
                        this.clearZombieMeleeGoal((Mob) entity);
                    }
                }
            }
        }
    }

    private void clearZombieMeleeGoal(Mob mob) {
        boolean isMonstrosity = mob instanceof RedstoneMonstrosity || mob instanceof HostileRedstoneMonstrosity;
        if (!isMonstrosity) {
            return;
        }
        if (mob instanceof RedstoneMonstrosity rm && rm.isMeleeAttacking()) {
            return;
        }
        if (mob instanceof HostileRedstoneMonstrosity hrm && hrm.isMeleeAttacking()) {
            return;
        }
        for (WrappedGoal wrappedGoal : mob.goalSelector.getAvailableGoals()) {
            if (wrappedGoal.isRunning() && wrappedGoal.getGoal().getClass().getName().endsWith("$MeleeGoal")) {
                wrappedGoal.stop();
            }
        }
    }
}
