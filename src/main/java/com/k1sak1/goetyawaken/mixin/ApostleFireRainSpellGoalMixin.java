package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.projectiles.HellCloud;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.IApostle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.Polarice3.Goety.common.entities.boss.Apostle$FireRainSpellGoal")
public class ApostleFireRainSpellGoalMixin {

    @Redirect(method = "castSpell", at = @At(value = "INVOKE", target = "Lcom/Polarice3/Goety/common/entities/projectiles/HellCloud;setRadius(F)V", remap = false), remap = false)
    private void goetyawaken$scaleHellCloudRadius(HellCloud cloud, float radius) {
        if (Config.apostleHellCloudRadiusScaling && cloud.getOwner() instanceof IApostle apostle) {
            cloud.setRadius(Math.min(6.0F, 2.0F + 0.5F * apostle.difficultyLevel()));
        } else {
            cloud.setRadius(radius);
        }
    }
}
