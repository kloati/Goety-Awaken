package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.hostile.illagers.Envioker;
import com.k1sak1.goetyawaken.common.entities.ai.envioker.GoetyEnviokerSwordGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Envioker.class)
public abstract class EnviokerMixin {

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void goetyawaken$addSwordGoal(CallbackInfo ci) {
        Envioker self = (Envioker) (Object) this;
        boolean present = self.goalSelector.getAvailableGoals().stream()
                .anyMatch(wrapped -> wrapped.getGoal() instanceof GoetyEnviokerSwordGoal);
        if (!present) {
            self.goalSelector.addGoal(8, new GoetyEnviokerSwordGoal(self));
        }
    }
}
