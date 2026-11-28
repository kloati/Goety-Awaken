package com.k1sak1.goetyawaken.client.renderer.illager;

import com.k1sak1.goetyawaken.client.model.illager.WitchLargeBrewModel;
import com.k1sak1.goetyawaken.common.entities.projectiles.WitchLargeBrew;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class WitchLargeBrewRenderer extends EntityRenderer<WitchLargeBrew> {

    private final WitchLargeBrewModel model;

    public WitchLargeBrewRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new WitchLargeBrewModel(context.bakeLayer(WitchLargeBrewModel.LAYER_LOCATION));
        this.shadowRadius = 0.15F;
    }

    @Override
    public void render(WitchLargeBrew entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        byte kind = entity.getKind();
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.22D, 0.0D);
        Vec3 velocity = entity.getDeltaMovement();
        if (velocity.lengthSqr() > 1.0E-6D) {
            Vec3 dir = velocity.normalize();
            float theta = (float) Math.toDegrees(Math.acos(Mth.clamp(-dir.y, -1.0D, 1.0D)));
            float alpha = (float) Math.toDegrees(Math.atan2(-dir.x, -dir.z));
            poseStack.mulPose(Axis.YP.rotationDegrees(alpha));
            poseStack.mulPose(Axis.XP.rotationDegrees(theta));
        }
        float roll = entity.tickCount + partialTicks;
        poseStack.mulPose(Axis.ZP.rotationDegrees(roll * 4.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(roll * 2.2F));
        poseStack.mulPose(Axis.YP.rotationDegrees(roll * 1.4F));
        float scale = entity.getRenderScale();
        poseStack.scale(scale, scale, scale);
        this.model.renderGlass(poseStack, buffer.getBuffer(RenderType.entityTranslucent(WitchBrewVisuals.glass(kind))),
                packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        WitchBrewVisuals.renderLiquid(this.model, poseStack, buffer, kind, entity.getColor());
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(WitchLargeBrew entity) {
        return WitchBrewVisuals.glass(entity.getKind());
    }
}
