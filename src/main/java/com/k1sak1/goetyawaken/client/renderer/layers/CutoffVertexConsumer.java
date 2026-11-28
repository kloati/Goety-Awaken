package com.k1sak1.goetyawaken.client.renderer.layers;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class CutoffVertexConsumer implements VertexConsumer {

    private static final float SOFTNESS = 0.3F;

    private final VertexConsumer delegate;
    private final float cutoffY;
    private final Vector4f scratch = new Vector4f();
    private float vertexY;

    public CutoffVertexConsumer(VertexConsumer delegate, float cutoffY) {
        this.delegate = delegate;
        this.cutoffY = cutoffY;
    }

    @Override
    public VertexConsumer vertex(double x, double y, double z) {
        this.vertexY = (float) y;
        this.delegate.vertex(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer color(int red, int green, int blue, int alpha) {
        float fade = Mth.clamp((this.cutoffY - this.vertexY) / SOFTNESS, 0.0F, 1.0F);
        this.delegate.color(Math.round(red * fade), Math.round(green * fade), Math.round(blue * fade),
                Math.round(alpha * fade));
        return this;
    }

    @Override
    public VertexConsumer uv(float u, float v) {
        this.delegate.uv(u, v);
        return this;
    }

    @Override
    public VertexConsumer overlayCoords(int u, int v) {
        this.delegate.overlayCoords(u, v);
        return this;
    }

    @Override
    public VertexConsumer uv2(int u, int v) {
        this.delegate.uv2(u, v);
        return this;
    }

    @Override
    public VertexConsumer normal(float x, float y, float z) {
        this.delegate.normal(x, y, z);
        return this;
    }

    @Override
    public void endVertex() {
        this.delegate.endVertex();
    }

    @Override
    public void defaultColor(int red, int green, int blue, int alpha) {
        this.delegate.defaultColor(red, green, blue, alpha);
    }

    @Override
    public void unsetDefaultColor() {
        this.delegate.unsetDefaultColor();
    }

    @Override
    public VertexConsumer vertex(Matrix4f matrix, float x, float y, float z) {
        this.scratch.set(x, y, z, 1.0F);
        matrix.transform(this.scratch);
        this.vertexY = this.scratch.y();
        this.delegate.vertex(matrix, x, y, z);
        return this;
    }
}
