package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.ApostleThreadContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.Polarice3.Goety.common.entities.boss.Apostle$ApostleBowGoal")
public class ApostleBowGoalMixin {

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void goetyawaken$skipTickWhileCasting(CallbackInfo ci) {
        Apostle apostle = ApostleThreadContext.get();
        if (apostle != null && apostle.isCasting()) {
            ci.cancel();
        }
    }

    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lcom/Polarice3/Goety/common/entities/boss/Apostle;aboutToShoot()Z", ordinal = 1, remap = false))
    private boolean goetyawaken$keepMovingWhileShooting(Apostle apostle) {
        return !Config.apostleShootWhileMoving && apostle.aboutToShoot();
    }

    @Redirect(method = "stop", at = @At(value = "INVOKE", target = "Lcom/Polarice3/Goety/common/entities/boss/Apostle;stopUsingItem()V"))
    private void goetyawaken$keepBowDrawOnStop(Apostle apostle) {
        if (!Config.apostleCastKeepsBowDraw || !apostle.isCasting()) {
            apostle.stopUsingItem();
        }
    }
}
