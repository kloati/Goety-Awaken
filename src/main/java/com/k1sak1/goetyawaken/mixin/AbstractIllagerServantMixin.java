package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.api.IArmorEnhanceable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractIllagerServant.class)
public abstract class AbstractIllagerServantMixin {

    @Inject(method = "canWearArmor", at = @At("HEAD"), cancellable = true, remap = false)
    private void blockEnhancedServantArmor(CallbackInfoReturnable<Boolean> cir) {
        if (Config.enableArmorEnhancement && this instanceof IArmorEnhanceable enhanced && enhanced.hasArmorEnhancement()) {
            cir.setReturnValue(false);
        }
    }
}
