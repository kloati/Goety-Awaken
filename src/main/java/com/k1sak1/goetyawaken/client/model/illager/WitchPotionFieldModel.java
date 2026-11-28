package com.k1sak1.goetyawaken.client.model.illager;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class WitchPotionFieldModel {

    private static final float HALF = 4.0F;
    private static final float HEIGHT = 1.5F;

    public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, float red,
            float green, float blue, float alpha) {
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        vertex(consumer, pose, normal, -HALF, HEIGHT, -HALF, 0.0F, 0.0F, packedLight, packedOverlay, red, green, blue,
                alpha);
        vertex(consumer, pose, normal, -HALF, HEIGHT, HALF, 0.0F, 1.0F, packedLight, packedOverlay, red, green, blue,
                alpha);
        vertex(consumer, pose, normal, HALF, HEIGHT, HALF, 1.0F, 1.0F, packedLight, packedOverlay, red, green, blue,
                alpha);
        vertex(consumer, pose, normal, HALF, HEIGHT, -HALF, 1.0F, 0.0F, packedLight, packedOverlay, red, green, blue,
                alpha);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f pose, Matrix3f normal, float x, float y, float z,
            float u, float v, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        consumer.vertex(pose, x, y, z)
                .color(red, green, blue, alpha)
                .uv(u, v)
                .overlayCoords(packedOverlay)
                .uv2(packedLight)
                .normal(normal, 0.0F, 1.0F, 0.0F)
                .endVertex();
    }
}
