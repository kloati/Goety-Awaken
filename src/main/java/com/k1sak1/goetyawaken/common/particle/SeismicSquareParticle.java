package com.k1sak1.goetyawaken.common.particle;

import com.Polarice3.Goety.client.render.ModRenderType;
import com.Polarice3.Goety.utils.Easing;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class SeismicSquareParticle extends Particle {

    private static final float FADE_START = 0.70F;
    private static final float PEAK_ALPHA = 0.92F;
    private static final float MIN_HALF_SIZE = 0.02F;
    private static final int SIDE_SAMPLES = 8;
    private static final int TOTAL_SAMPLES = SIDE_SAMPLES * 4;

    private float halfSize;
    private float height;
    private float band;
    private float phase;

    public SeismicSquareParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
        this.gravity = 0.0F;
        this.hasPhysics = false;
        this.xd = 0.0D;
        this.yd = 0.0D;
        this.zd = 0.0D;
        this.halfSize = 1.0F;
        this.height = 0.75F;
        this.band = 1.25F;
        this.phase = 0.0F;
        this.lifetime = 20;
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        float smoothAge = this.age + this.phase + partialTicks;
        float ratio = Mth.clamp(smoothAge / this.lifetime, 0.0F, 1.0F);
        float half = this.halfSize * ratio;
        if (half <= MIN_HALF_SIZE) {
            return;
        }
        float fade = Mth.clamp((ratio - FADE_START) / (1.0F - FADE_START), 0.0F, 1.0F);
        float alpha = PEAK_ALPHA * Easing.IN_CUBIC.interpolate(fade, 1.0F, 0.0F);
        if (alpha <= 0.0F) {
            return;
        }
        int red = Math.round(this.rCol * 255.0F);
        int green = Math.round(this.gCol * 255.0F);
        int blue = Math.round(this.bCol * 255.0F);
        int bottom = FastColor.ARGB32.color(Math.round(alpha * 255.0F), red, green, blue);
        int top = FastColor.ARGB32.color(0, red, green, blue);
        float inner = Math.max(MIN_HALF_SIZE, half - this.band);
        float innerScale = inner / half;

        MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
        Vec3 camPos = camera.getPosition();
        PoseStack stack = new PoseStack();
        stack.pushPose();
        stack.translate(this.x - camPos.x, this.y - camPos.y, this.z - camPos.z);
        PoseStack.Pose pose = stack.last();
        VertexConsumer consumer = bufferSource.getBuffer(ModRenderType.DRAGON_RAYS_QUADS);

        float[] current = new float[2];
        float[] next = new float[2];
        for (int i = 0; i < TOTAL_SAMPLES; i++) {
            this.boundaryPoint(i, half, current);
            this.boundaryPoint(i + 1, half, next);
            float currentInnerX = current[0] * innerScale;
            float currentInnerZ = current[1] * innerScale;
            float nextInnerX = next[0] * innerScale;
            float nextInnerZ = next[1] * innerScale;

            consumer.vertex(pose.pose(), current[0], 0.0F, current[1]).color(bottom).endVertex();
            consumer.vertex(pose.pose(), next[0], 0.0F, next[1]).color(bottom).endVertex();
            consumer.vertex(pose.pose(), nextInnerX, 0.0F, nextInnerZ).color(bottom).endVertex();
            consumer.vertex(pose.pose(), currentInnerX, 0.0F, currentInnerZ).color(bottom).endVertex();

            consumer.vertex(pose.pose(), current[0], 0.0F, current[1]).color(bottom).endVertex();
            consumer.vertex(pose.pose(), next[0], 0.0F, next[1]).color(bottom).endVertex();
            consumer.vertex(pose.pose(), next[0], this.height, next[1]).color(top).endVertex();
            consumer.vertex(pose.pose(), current[0], this.height, current[1]).color(top).endVertex();
        }

        stack.popPose();
        bufferSource.endBatch();
    }

    private void boundaryPoint(int index, float half, float[] out) {
        int wrapped = Math.floorMod(index, TOTAL_SAMPLES);
        int side = wrapped / SIDE_SAMPLES;
        int local = wrapped % SIDE_SAMPLES;
        float t = local / (float) SIDE_SAMPLES;
        float edge = -half + 2.0F * half * t;
        switch (side) {
            case 0 -> {
                out[0] = edge;
                out[1] = -half;
            }
            case 1 -> {
                out[0] = half;
                out[1] = edge;
            }
            case 2 -> {
                out[0] = -edge;
                out[1] = half;
            }
            default -> {
                out[0] = -half;
                out[1] = -edge;
            }
        }
    }

    @Override
    public boolean shouldCull() {
        return false;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.CUSTOM;
    }

    public static class Provider implements ParticleProvider<SeismicSquareParticleOption> {
        @Override
        public Particle createParticle(SeismicSquareParticleOption option, ClientLevel level, double x, double y,
                double z, double xSpeed, double ySpeed, double zSpeed) {
            SeismicSquareParticle particle = new SeismicSquareParticle(level, x, y, z);
            particle.rCol = option.getRed();
            particle.gCol = option.getGreen();
            particle.bCol = option.getBlue();
            particle.halfSize = option.getHalfSize();
            particle.height = option.getHeight();
            particle.band = option.getBand();
            particle.phase = option.getPhase();
            particle.lifetime = option.getLifespan();
            return particle;
        }
    }
}
