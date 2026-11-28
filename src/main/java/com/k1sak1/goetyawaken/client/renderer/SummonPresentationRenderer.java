package com.k1sak1.goetyawaken.client.renderer;

import com.Polarice3.Goety.Goety;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class SummonPresentationRenderer<T extends Entity> extends EntityRenderer<T> {
    public static final ResourceLocation TEXTURE = Goety.location("textures/entity/cultist/summon_apostle.png");
    public static final ResourceLocation RING = Goety.location("textures/entity/cultist/summon_apostle_ring.png");

    public SummonPresentationRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(T entityIn, float entityYaw, float partialTicks, PoseStack matrixStackIn,
            MultiBufferSource bufferIn, int packedLightIn) {
        float f1 = (float) entityIn.tickCount + partialTicks;
        float f2 = Mth.clamp(f1 * 0.1F, 0.0F, 3.0F);
        matrixStackIn.pushPose();
        VertexConsumer consumer = bufferIn.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        matrixStackIn.translate(0.0F, 0.001F, 0.0F);
        matrixStackIn.scale(f2, f2, f2);
        matrixStackIn.mulPose(Axis.YP.rotationDegrees(90.0F + f1));
        PoseStack.Pose pose = matrixStackIn.last();
        this.drawRing(pose.pose(), pose.normal(), consumer);
        matrixStackIn.popPose();
        matrixStackIn.pushPose();
        VertexConsumer consumer2 = bufferIn.getBuffer(RenderType.entityCutoutNoCull(RING));
        matrixStackIn.translate(0.0F, 2.0F, 0.0F);
        matrixStackIn.scale(f2, f2, f2);
        matrixStackIn.mulPose(Axis.YP.rotationDegrees(90.0F - (f1 / 2)));
        PoseStack.Pose pose2 = matrixStackIn.last();
        this.drawRing(pose2.pose(), pose2.normal(), consumer2);
        matrixStackIn.popPose();
        matrixStackIn.pushPose();
        matrixStackIn.translate(0.0F, 4.0F, 0.0F);
        matrixStackIn.scale(f2, f2, f2);
        matrixStackIn.mulPose(Axis.YP.rotationDegrees(90.0F + (f1 / 2)));
        PoseStack.Pose pose3 = matrixStackIn.last();
        this.drawRing(pose3.pose(), pose3.normal(), consumer2);
        matrixStackIn.popPose();
    }

    public void drawRing(Matrix4f matrix4f, Matrix3f matrix3f, VertexConsumer consumer) {
        this.drawVertex(matrix4f, matrix3f, consumer, -1.0F, 0.0F, -1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F);
        this.drawVertex(matrix4f, matrix3f, consumer, -1.0F, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F);
        this.drawVertex(matrix4f, matrix3f, consumer, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F);
        this.drawVertex(matrix4f, matrix3f, consumer, 1.0F, 0.0F, -1.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F);
    }

    public void drawVertex(Matrix4f matrix4f, Matrix3f matrix3f, VertexConsumer vertexConsumer, float x, float y,
            float z, float u, float v, float normalX, float normalY, float normalZ) {
        vertexConsumer.vertex(matrix4f, x, y, z).color(255, 255, 255, 255).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                .normal(matrix3f, normalX, normalY, normalZ).endVertex();
    }

    @Override
    public boolean shouldRender(T entity, Frustum frustum, double x, double y, double z) {
        if (entity.noCulling) {
            return true;
        }
        double size = 32.0D;
        AABB aabb = entity.getBoundingBoxForCulling().inflate(16.0D);
        if (aabb.hasNaN() || aabb.getSize() == 0.0D) {
            aabb = new AABB(entity.getX() - size, entity.getY() - size, entity.getZ() - size,
                    entity.getX() + size, entity.getY() + size, entity.getZ() + size);
        }
        return frustum.isVisible(aabb);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return TEXTURE;
    }
}
