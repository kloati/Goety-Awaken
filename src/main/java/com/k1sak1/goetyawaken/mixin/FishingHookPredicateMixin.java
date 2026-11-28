package com.k1sak1.goetyawaken.mixin;

import com.k1sak1.goetyawaken.common.entities.projectiles.AnglerFishingHook;

import net.minecraft.advancements.critereon.FishingHookPredicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FishingHookPredicate.class)
public class FishingHookPredicateMixin {
    @Shadow
    @Final
    private boolean inOpenWater;

    @Inject(method = "matches(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;)Z", at = @At("RETURN"), cancellable = true)
    private void goetyawaken$matches(Entity entity, ServerLevel level, Vec3 position,
            CallbackInfoReturnable<Boolean> callback) {
        if (entity instanceof AnglerFishingHook hook) {
            callback.setReturnValue(this.inOpenWater == hook.isOpenWaterFishing());
        }
    }
}
