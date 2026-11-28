package com.k1sak1.goetyawaken.client.renderer.illager;

import com.Polarice3.Goety.Goety;
import com.k1sak1.goetyawaken.common.entities.projectiles.WitchIceSpike;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class WitchIceSpikeRenderer extends ArrowRenderer<WitchIceSpike> {

    public static final ResourceLocation TEXTURE_LOCATION = Goety.location(
            "textures/entity/projectiles/ice_spike.png");

    public WitchIceSpikeRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(WitchIceSpike entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())));
        float shake = (float) entity.shakeTime - partialTicks;
        if (shake > 0.0F) {
            float tilt = -Mth.sin(shake * 3.0F) * shake;
            poseStack.mulPose(Axis.ZP.rotationDegrees(tilt));
        }
        poseStack.mulPose(Axis.XP.rotationDegrees(45.0F));
        poseStack.scale(0.05625F, 0.05625F, 0.05625F);
        poseStack.translate(-4.0D, 0.0D, 0.0D);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutout(this.getTextureLocation(entity)));
        this.body(consumer, poseStack, 15728880, 0.15F);
        poseStack.popPose();
    }

    private void body(VertexConsumer consumer, PoseStack poseStack, int packedLight, float alpha) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix = pose.pose();
        Matrix3f normal = pose.normal();
        this.vertex(matrix, normal, consumer, -7, -2, -2, 0.0F, 0.15625F, -1, 0, 0, packedLight, alpha);
        this.vertex(matrix, normal, consumer, -7, -2, 2, 0.15625F, 0.15625F, -1, 0, 0, packedLight, alpha);
        this.vertex(matrix, normal, consumer, -7, 2, 2, 0.15625F, 0.3125F, -1, 0, 0, packedLight, alpha);
        this.vertex(matrix, normal, consumer, -7, 2, -2, 0.0F, 0.3125F, -1, 0, 0, packedLight, alpha);
        this.vertex(matrix, normal, consumer, -7, 2, -2, 0.0F, 0.15625F, 1, 0, 0, packedLight, alpha);
        this.vertex(matrix, normal, consumer, -7, 2, 2, 0.15625F, 0.15625F, 1, 0, 0, packedLight, alpha);
        this.vertex(matrix, normal, consumer, -7, -2, 2, 0.15625F, 0.3125F, 1, 0, 0, packedLight, alpha);
        this.vertex(matrix, normal, consumer, -7, -2, -2, 0.0F, 0.3125F, 1, 0, 0, packedLight, alpha);
        for (int i = 0; i < 4; ++i) {
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            this.vertex(matrix, normal, consumer, -8, -2, 0, 0.0F, 0.0F, 0, 1, 0, packedLight, alpha);
            this.vertex(matrix, normal, consumer, 8, -2, 0, 0.5F, 0.0F, 0, 1, 0, packedLight, alpha);
            this.vertex(matrix, normal, consumer, 8, 2, 0, 0.5F, 0.15625F, 0, 1, 0, packedLight, alpha);
            this.vertex(matrix, normal, consumer, -8, 2, 0, 0.0F, 0.15625F, 0, 1, 0, packedLight, alpha);
        }
    }

    private void vertex(Matrix4f matrix, Matrix3f normal, VertexConsumer consumer, int x, int y, int z, float u,
            float v, int nx, int ny, int nz, int packedLight, float alpha) {
        consumer.vertex(matrix, (float) x, (float) y, (float) z).color(1.0F, 1.0F, 1.0F, alpha).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, (float) nx, (float) nz,
                        (float) ny)
                .endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(WitchIceSpike entity) {
        return TEXTURE_LOCATION;
    }
}
