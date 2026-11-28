package com.k1sak1.goetyawaken.mixin.client;

import com.Polarice3.Goety.client.render.ModRenderType;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.k1sak1.goetyawaken.client.renderer.ApostleTextureHelper;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "com.Polarice3.Goety.client.render.ApostleRenderer$ApostleGlowLayer", remap = false)
public abstract class ApostleGlowLayerMixin {

    @WrapOperation(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILcom/Polarice3/Goety/common/entities/boss/Apostle;FFFFFF)V", at = @At(value = "INVOKE", target = "Lcom/Polarice3/Goety/client/render/ModRenderType;wraith(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;"), remap = false)
    private static RenderType goetyawaken$useUrTsarGlow(ResourceLocation location,
            Operation<RenderType> operation, PoseStack poseStack, MultiBufferSource buffer, int packedLight,
            Apostle apostle, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
            float netHeadYaw, float headPitch) {
        if (ApostleTextureHelper.isUrTsarApostle(apostle)) {
            return ModRenderType.wraith(ApostleTextureHelper.getGlowTexture(apostle.isSecondPhase()));
        }
        return operation.call(location);
    }
}
