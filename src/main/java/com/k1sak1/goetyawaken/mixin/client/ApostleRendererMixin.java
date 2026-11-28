package com.k1sak1.goetyawaken.mixin.client;

import com.Polarice3.Goety.client.render.ApostleRenderer;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.k1sak1.goetyawaken.client.renderer.ApostleTextureHelper;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ApostleRenderer.class, remap = false)
public abstract class ApostleRendererMixin {

    @Inject(method = "getTextureLocation(Lcom/Polarice3/Goety/common/entities/boss/Apostle;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true, remap = false)
    private void goetyawaken$useUrTsarTexture(Apostle apostle, CallbackInfoReturnable<ResourceLocation> cir) {
        if (ApostleTextureHelper.isUrTsarApostle(apostle)) {
            cir.setReturnValue(ApostleTextureHelper.getTexture(apostle.isSecondPhase()));
        }
    }
}
