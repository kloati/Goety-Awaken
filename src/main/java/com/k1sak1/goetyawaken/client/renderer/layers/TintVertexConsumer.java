package com.k1sak1.goetyawaken.client.renderer.layers;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;

public class TintVertexConsumer implements VertexConsumer {

    private final VertexConsumer delegate;
    private final int tintRed;
    private final int tintGreen;
    private final int tintBlue;
    private final int tintAlpha;

    public TintVertexConsumer(VertexConsumer delegate, float red, float green, float blue, float alpha) {
        this.delegate = delegate;
        this.tintRed = Mth.clamp(Math.round(red * 255.0F), 0, 255);
        this.tintGreen = Mth.clamp(Math.round(green * 255.0F), 0, 255);
        this.tintBlue = Mth.clamp(Math.round(blue * 255.0F), 0, 255);
        this.tintAlpha = Mth.clamp(Math.round(alpha * 255.0F), 0, 255);
    }

    @Override
    public VertexConsumer vertex(double x, double y, double z) {
        this.delegate.vertex(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer color(int red, int green, int blue, int alpha) {
        this.delegate.color(red * this.tintRed / 255, green * this.tintGreen / 255, blue * this.tintBlue / 255,
                alpha * this.tintAlpha / 255);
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
        this.delegate.defaultColor(red * this.tintRed / 255, green * this.tintGreen / 255,
                blue * this.tintBlue / 255, alpha * this.tintAlpha / 255);
    }

    @Override
    public void unsetDefaultColor() {
        this.delegate.unsetDefaultColor();
    }
}
