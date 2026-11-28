package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.ApostleThreadContext;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.IApostle;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "com.Polarice3.Goety.common.entities.boss.Apostle$FireTornadoSpellGoal")
public class ApostleFireTornadoSpellGoalMixin {

    @ModifyExpressionValue(method = "canUse", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 1))
    private int goetyawaken$raiseTornadoCap(int original) {
        Apostle apostle = ApostleThreadContext.get();
        if (!Config.apostleTornadoCapScaling || apostle == null) {
            return original;
        }
        int cap = ((IApostle) apostle).difficultyLevel() >= 3 ? 2 : 1;
        return original < cap ? 0 : original;
    }
}
