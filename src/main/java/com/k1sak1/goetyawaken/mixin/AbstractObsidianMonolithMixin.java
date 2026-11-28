package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.Polarice3.Goety.common.entities.util.SummonCircle;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.ApostlePiglinHelper;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.IApostle;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(targets = "com.Polarice3.Goety.common.entities.neutral.AbstractObsidianMonolith")
public class AbstractObsidianMonolithMixin {

    @ModifyVariable(method = "aiStep", at = @At("STORE"), ordinal = 0)
    private SummonCircle goetyawaken$prepareApostlePiglin(SummonCircle circle) {
        LivingEntity owner = ((Owned) (Object) this).getTrueOwner();
        if (owner instanceof IApostle apostle) {
            ApostlePiglinHelper.prepareCircle(circle, apostle);
        }
        return circle;
    }
}
