package com.k1sak1.goetyawaken.common.particle;

import com.Polarice3.Goety.client.particles.WindTrailParticle;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class TyphoonParticle extends WindTrailParticle {

    private static final ResourceLocation TEXTURE = new ResourceLocation("goety",
            "textures/particle/gathering_trail.png");

    private final double centerX;
    private final double centerZ;
    private final int sampleCount;
    private final float trailHeight;
    private float yaw;
    private float radius;
    private final float yawSpeed;
    private final float radiusSpeed;
    private final float riseSpeed;

    public TyphoonParticle(ClientLevel world, double x, double y, double z, double xd, double yd, double zd,
            float red, float green, float blue, int sample, float height, int life, float centerX, float centerZ,
            float yaw, float radius, float yawSpeed, float radiusSpeed, float riseSpeed) {
        super(world, x, y, z, xd, yd, zd, red, green, blue);
        this.centerX = x + centerX;
        this.centerZ = z + centerZ;
        this.sampleCount = Math.max(1, Math.min(63, sample));
        this.trailHeight = height;
        this.lifetime = life;
        this.yaw = yaw;
        this.radius = Math.max(0.1F, radius);
        this.yawSpeed = yawSpeed;
        this.radiusSpeed = radiusSpeed;
        this.riseSpeed = riseSpeed;
        this.x = this.centerX + this.radius * Mth.cos(this.yaw);
        this.z = this.centerZ + this.radius * Mth.sin(this.yaw);
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.gravity = 0.0F;
        this.hasPhysics = false;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.yaw += this.yawSpeed;
        this.radius = Math.max(0.1F, this.radius + this.radiusSpeed);
        this.y += this.riseSpeed;
        this.x = this.centerX + this.radius * Mth.cos(this.yaw);
        this.z = this.centerZ + this.radius * Mth.sin(this.yaw);
        float progress = Mth.clamp((float) this.age / (float) Math.max(this.lifetime, 1), 0.0F, 1.0F);
        this.trailA = 1.0F - progress * progress;
        if (this.age++ >= this.lifetime) {
            this.remove();
        }
        this.trail();
    }

    @Override
    public ResourceLocation getTexture() {
        return TEXTURE;
    }

    @Override
    public float getTrailHeight() {
        return this.trailHeight;
    }

    @Override
    public int sampleSize() {
        return this.sampleCount;
    }

    @Override
    public int getLightColor(float pPartialTick) {
        return LightTexture.FULL_BRIGHT;
    }

    @Override
    public void render(VertexConsumer consumer, Camera camera, float partialTick) {
        if (this.trailPointer > -1) {
            MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
            VertexConsumer vertexConsumer = bufferSource
                    .getBuffer(RenderType.entityTranslucentEmissive(this.getTexture()));
            Vec3 cameraPos = camera.getPosition();
            double x = Mth.lerp(partialTick, this.xo, this.x);
            double y = Mth.lerp(partialTick, this.yo, this.y);
            double z = Mth.lerp(partialTick, this.zo, this.z);
            PoseStack poseStack = new PoseStack();
            poseStack.pushPose();
            poseStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);
            int samples = 0;
            Vec3 drawFrom = new Vec3(x, y, z);
            float zRot = this.getCameraRot(camera);
            Vec3 topAngleVec = (new Vec3(0.0, this.getTrailHeight() / 2.0D, 0.0)).zRot(zRot);
            Vec3 bottomAngleVec = (new Vec3(0.0, this.getTrailHeight() / -2.0D, 0.0)).zRot(zRot);
            while (samples < this.sampleSize()) {
                Vec3 sample = this.getTrailPosition(samples * this.sampleStep(), partialTick);
                Vec3 draw1 = drawFrom;
                float u1 = (float) samples / (float) this.sampleSize();
                float u2 = u1 + 1.0F / (float) this.sampleSize();
                PoseStack.Pose last = poseStack.last();
                Matrix4f matrix4f = last.pose();
                Matrix3f matrix3f = last.normal();
                vertexConsumer.vertex(matrix4f, (float) draw1.x + (float) bottomAngleVec.x,
                        (float) draw1.y + (float) bottomAngleVec.y, (float) draw1.z + (float) bottomAngleVec.z)
                        .color(this.rCol, this.gCol, this.bCol, this.trailA).uv(u1, 1.0F)
                        .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(this.getLightColor(partialTick))
                        .normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
                vertexConsumer.vertex(matrix4f, (float) sample.x + (float) bottomAngleVec.x,
                        (float) sample.y + (float) bottomAngleVec.y, (float) sample.z + (float) bottomAngleVec.z)
                        .color(this.rCol, this.gCol, this.bCol, this.trailA).uv(u2, 1.0F)
                        .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(this.getLightColor(partialTick))
                        .normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
                vertexConsumer.vertex(matrix4f, (float) sample.x + (float) topAngleVec.x,
                        (float) sample.y + (float) topAngleVec.y, (float) sample.z + (float) topAngleVec.z)
                        .color(this.rCol, this.gCol, this.bCol, this.trailA).uv(u2, 0.0F)
                        .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(this.getLightColor(partialTick))
                        .normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
                vertexConsumer.vertex(matrix4f, (float) draw1.x + (float) topAngleVec.x,
                        (float) draw1.y + (float) topAngleVec.y, (float) draw1.z + (float) topAngleVec.z)
                        .color(this.rCol, this.gCol, this.bCol, this.trailA).uv(u1, 0.0F)
                        .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(this.getLightColor(partialTick))
                        .normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
                ++samples;
                drawFrom = sample;
            }
            bufferSource.endBatch();
            poseStack.popPose();
        }
    }

    public static class Provider implements ParticleProvider<TyphoonParticleOption> {
        @Override
        public Particle createParticle(TyphoonParticleOption typeIn, ClientLevel worldIn, double x, double y,
                double z, double xSpeed, double ySpeed, double zSpeed) {
            return new TyphoonParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, typeIn.getRed(),
                    typeIn.getGreen(), typeIn.getBlue(), typeIn.getSample(), typeIn.getHeight(), typeIn.getLife(),
                    typeIn.getCenterX(), typeIn.getCenterZ(), typeIn.getYaw(), typeIn.getRadius(),
                    typeIn.getYawSpeed(), typeIn.getRadiusSpeed(), typeIn.getRiseSpeed());
        }
    }
}
