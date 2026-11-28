package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.ally.MagmaCubeServant;
import com.k1sak1.goetyawaken.utils.JellyRibbonHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MagmaCubeServant.class)
public class MagmaCubeServantMixin {

    @Inject(method = "jumpFromGround", at = @At("TAIL"))
    private void goetyawaken$jellyRibbonJumpBoost(CallbackInfo ci) {
        JellyRibbonHelper.applySlimeServantJumpBoost((MagmaCubeServant) (Object) this);
    }
}
