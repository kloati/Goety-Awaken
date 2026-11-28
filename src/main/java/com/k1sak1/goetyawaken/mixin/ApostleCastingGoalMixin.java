package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.k1sak1.goetyawaken.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.Polarice3.Goety.common.entities.boss.Apostle$CastingGoal")
public class ApostleCastingGoalMixin {

    @Redirect(method = "start", at = @At(value = "INVOKE", target = "Lcom/Polarice3/Goety/common/entities/boss/Apostle;stopUsingItem()V"))
    private void goetyawaken$keepBowDrawOnCast(Apostle apostle) {
        if (!Config.apostleCastKeepsBowDraw) {
            apostle.stopUsingItem();
        }
    }

    @Redirect(method = "canUse", at = @At(value = "INVOKE", target = "Lcom/Polarice3/Goety/common/entities/boss/Apostle;aboutToShoot()Z", remap = false))
    private boolean goetyawaken$allowCastWithDrawnBow(Apostle apostle) {
        return !Config.apostleCastKeepsBowDraw && apostle.aboutToShoot();
    }
}
