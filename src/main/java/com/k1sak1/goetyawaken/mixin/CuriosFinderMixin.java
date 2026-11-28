package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.k1sak1.goetyawaken.common.entities.ally.illager.ApostleServant;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CuriosFinder.class, remap = false)
public class CuriosFinderMixin {

    @Inject(method = "hasUnholySet", at = @At("HEAD"), cancellable = true, remap = false)
    private static void goetyawaken$apostleServantUnholySet(LivingEntity entity,
            CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof ApostleServant || entity instanceof Apostle) {
            cir.setReturnValue(true);
        }
    }
}
