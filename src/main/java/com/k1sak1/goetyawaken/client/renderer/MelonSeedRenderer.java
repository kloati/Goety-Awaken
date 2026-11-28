package com.k1sak1.goetyawaken.client.renderer;

import com.k1sak1.goetyawaken.common.entities.projectiles.MelonSeed;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class MelonSeedRenderer extends EntityRenderer<MelonSeed> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("goetyawaken",
            "textures/entity/melon_seed.png");

    public MelonSeedRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.15F;
    }

    @Override
    public void render(MelonSeed entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.125F, 0.0F);
        poseStack.scale(0.25F, 0.25F, 0.25F);
        VertexConsumer vertex = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        Matrix4f matrix = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        this.quad(vertex, matrix, normal, -0.5F, -0.5F, 0.5F, 0.5F, -0.5F, 0.5F, 0.5F, 0.5F, 0.5F, -0.5F, 0.5F,
                0.5F, 0.0F, 0.0F, 1.0F, packedLight);
        this.quad(vertex, matrix, normal, 0.5F, -0.5F, -0.5F, -0.5F, -0.5F, -0.5F, -0.5F, 0.5F, -0.5F, 0.5F,
                0.5F, -0.5F, 0.0F, 0.0F, -1.0F, packedLight);
        this.quad(vertex, matrix, normal, -0.5F, -0.5F, -0.5F, -0.5F, -0.5F, 0.5F, -0.5F, 0.5F, 0.5F, -0.5F,
                0.5F, -0.5F, -1.0F, 0.0F, 0.0F, packedLight);
        this.quad(vertex, matrix, normal, 0.5F, -0.5F, 0.5F, 0.5F, -0.5F, -0.5F, 0.5F, 0.5F, -0.5F, 0.5F, 0.5F,
                0.5F, 1.0F, 0.0F, 0.0F, packedLight);
        this.quad(vertex, matrix, normal, -0.5F, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F, -0.5F, -0.5F, 0.5F,
                -0.5F, 0.0F, 1.0F, 0.0F, packedLight);
        this.quad(vertex, matrix, normal, -0.5F, -0.5F, -0.5F, 0.5F, -0.5F, -0.5F, 0.5F, -0.5F, 0.5F, -0.5F,
                -0.5F, 0.5F, 0.0F, -1.0F, 0.0F, packedLight);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private void quad(VertexConsumer vertex, Matrix4f matrix, Matrix3f normal, float x1, float y1, float z1,
            float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4,
            float nx, float ny, float nz, int packedLight) {
        vertex.vertex(matrix, x1, y1, z1).color(255, 255, 255, 255).uv(0.0F, 1.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, nx, ny, nz).endVertex();
        vertex.vertex(matrix, x2, y2, z2).color(255, 255, 255, 255).uv(1.0F, 1.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, nx, ny, nz).endVertex();
        vertex.vertex(matrix, x3, y3, z3).color(255, 255, 255, 255).uv(1.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, nx, ny, nz).endVertex();
        vertex.vertex(matrix, x4, y4, z4).color(255, 255, 255, 255).uv(0.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, nx, ny, nz).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(MelonSeed entity) {
        return TEXTURE;
    }
}
