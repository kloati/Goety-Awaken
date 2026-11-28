package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.ApostleThreadContext;
import com.k1sak1.goetyawaken.common.magic.focus.ApostleFocusCaster;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.Polarice3.Goety.common.entities.boss.Apostle$StrafeCastGoal")
public class ApostleStrafeCastGoalMixin {

    @Inject(method = "canUse", at = @At("RETURN"), cancellable = true)
    private void goetyawaken$blockStrafeDuringFocus(CallbackInfoReturnable<Boolean> cir) {
        Apostle apostle = ApostleThreadContext.get();
        if (cir.getReturnValueZ() && apostle instanceof ApostleFocusCaster caster && caster.isFocusCasting()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "canContinueToUse", at = @At("RETURN"), cancellable = true)
    private void goetyawaken$blockStrafeContinueDuringFocus(CallbackInfoReturnable<Boolean> cir) {
        Apostle apostle = ApostleThreadContext.get();
        if (cir.getReturnValueZ() && apostle instanceof ApostleFocusCaster caster && caster.isFocusCasting()) {
            cir.setReturnValue(false);
        }
    }
}
