package com.k1sak1.goetyawaken.client.renderer.trail;

import com.k1sak1.goetyawaken.client.renderer.TrailRenderPipeline;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.List;

public final class HaloTrailRibbon {

    private static final float WIDTH = 0.15F;
    private static final float MIN_VECTOR_SQR = 1.0E-6F;
    private static final Vec3 UP = new Vec3(0.0D, 1.0D, 0.0D);

    private HaloTrailRibbon() {
    }

    public static void render(PoseStack poseStack, List<TrailPosition> points,
            TrailRenderPipeline.TrailBufferBuilder builder) {
        int size = points.size();
        if (size < 2) {
            return;
        }
        TrailRenderPipeline.TrailBufferBuilder.VertexPlacer placer = builder.getVertexPlacer();
        if (placer == null) {
            return;
        }

        Matrix4f pose = poseStack.last().pose();
        Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        Vec3[] centers = new Vec3[size];
        Vec3[] sides = new Vec3[size];
        float[] halfWidths = new float[size];
        Vec3 lastSide = null;
        float lastT = size - 1.0F;

        for (int i = 0; i < size; i++) {
            centers[i] = points.get(i).getPosition();
            halfWidths[i] = WIDTH * (1.0F - i / lastT) * 0.5F;
        }

        for (int i = 0; i < size; i++) {
            Vec3 previous = centers[Math.max(0, i - 1)];
            Vec3 next = centers[Math.min(size - 1, i + 1)];
            Vec3 tangent = next.subtract(previous);
            Vec3 side = null;
            if (tangent.lengthSqr() > MIN_VECTOR_SQR) {
                tangent = tangent.normalize();
                Vec3 toEye = eye.subtract(centers[i]);
                if (toEye.lengthSqr() > MIN_VECTOR_SQR) {
                    side = tangent.cross(toEye);
                }
                if (side == null || side.lengthSqr() < MIN_VECTOR_SQR) {
                    side = tangent.cross(UP);
                }
                side = side.lengthSqr() > MIN_VECTOR_SQR ? side.normalize() : null;
            }
            if (side == null) {
                side = lastSide;
            } else {
                lastSide = side;
            }
            sides[i] = side;
        }

        VertexConsumer consumer = builder.getVertexConsumer();
        for (int i = 0; i + 1 < size; i++) {
            Vec3 sideStart = sides[i];
            Vec3 sideEnd = sides[i + 1];
            if (sideStart == null || sideEnd == null) {
                continue;
            }
            Vec3 start = centers[i];
            Vec3 end = centers[i + 1];
            Vec3 startOuter = start.add(sideStart.scale(halfWidths[i]));
            Vec3 startInner = start.subtract(sideStart.scale(halfWidths[i]));
            Vec3 endOuter = end.add(sideEnd.scale(halfWidths[i + 1]));
            Vec3 endInner = end.subtract(sideEnd.scale(halfWidths[i + 1]));

            float startV = i / lastT;
            float endV = (i + 1) / lastT;
            addVertex(placer, consumer, builder, pose, startOuter, 0.0F, startV);
            addVertex(placer, consumer, builder, pose, startInner, 1.0F, startV);
            addVertex(placer, consumer, builder, pose, endInner, 1.0F, endV);
            addVertex(placer, consumer, builder, pose, endOuter, 0.0F, endV);
        }
    }

    private static void addVertex(TrailRenderPipeline.TrailBufferBuilder.VertexPlacer placer,
            VertexConsumer consumer, TrailRenderPipeline.TrailBufferBuilder builder, Matrix4f pose,
            Vec3 point, float u, float v) {
        Vector4f transformed = new Vector4f((float) point.x, (float) point.y, (float) point.z, 1.0F).mul(pose);
        placer.addVertex(consumer, builder, transformed.x(), transformed.y(), transformed.z(), u, v, 0);
    }
}
