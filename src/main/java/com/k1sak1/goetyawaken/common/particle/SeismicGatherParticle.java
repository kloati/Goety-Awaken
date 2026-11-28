package com.k1sak1.goetyawaken.common.particle;

import com.Polarice3.Goety.client.particles.WindTrailParticle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class SeismicGatherParticle extends WindTrailParticle {

    private static final ResourceLocation TEXTURE = new ResourceLocation("goety",
            "textures/particle/gathering_trail.png");

    private final Entity owner;
    private final int width;
    private final float height;
    private final float coreHeight;
    private float yaw, radius;
    private final float yawSpeed, minRadius, startRadius;

    public SeismicGatherParticle(ClientLevel world, double x, double y, double z, double xd, double yd, double zd,
            float red, float green, float blue, int width, float height, int life, float coreHeight, int ownerId) {
        super(world, x, y, z, xd, yd, zd, red, green, blue);
        this.width = width;
        this.height = height;
        this.lifetime = life;
        this.coreHeight = coreHeight;
        this.owner = this.level.getEntity(ownerId);
        if (this.owner != null) {
            this.yaw = (float) (Mth.atan2(x - this.owner.getX(), z - this.owner.getZ()));
            this.radius = (float) new Vec3(x - this.owner.getX(), 0, z - this.owner.getZ()).length();
            Vec3 start = this.owner.position().add(this.radius * Math.cos(this.yaw), 0,
                    this.radius * Math.sin(this.yaw));
            this.x = start.x();
            this.y = this.owner.getY() + 0.1D;
            this.z = start.z();
        }
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.yawSpeed = (this.random.nextBoolean() ? 1 : -1) * (0.15F + this.random.nextFloat() * 0.1F);
        this.minRadius = 0.15F;
        this.startRadius = this.radius;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        int activeDuration = Math.max(1, this.lifetime - (sampleSize() - 1) * sampleStep());
        if (this.age < activeDuration) {
            this.yaw += this.yawSpeed;
            float progress = Mth.clamp((float) this.age / (float) Math.max(activeDuration - 1, 1), 0.0F, 1.0F);
            this.radius = Mth.lerp(progress, this.startRadius, this.minRadius);
            if (this.owner != null) {
                Vec3 pos = this.owner.position().add(this.radius * Math.cos(this.yaw), 0,
                        this.radius * Math.sin(this.yaw));
                this.x = pos.x();
                this.y = Mth.lerp(progress, this.owner.getY() + 0.1D, this.owner.getY() + this.coreHeight);
                this.z = pos.z();
            }
        }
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
        return this.height;
    }

    @Override
    public int sampleSize() {
        return this.width;
    }

    @Override
    public int getLightColor(float pPartialTick) {
        return LightTexture.FULL_BRIGHT;
    }

    @Override
    public void render(com.mojang.blaze3d.vertex.VertexConsumer consumer, net.minecraft.client.Camera camera,
            float partialTick) {
        if (this.trailPointer > -1) {
            net.minecraft.client.renderer.MultiBufferSource.BufferSource bufferSource = net.minecraft.client.Minecraft
                    .getInstance().renderBuffers().bufferSource();
            com.mojang.blaze3d.vertex.VertexConsumer vertexConsumer = bufferSource
                    .getBuffer(RenderType.entityTranslucentEmissive(this.getTexture()));
            Vec3 cameraPos = camera.getPosition();
            double x = Mth.lerp(partialTick, this.xo, this.x);
            double y = Mth.lerp(partialTick, this.yo, this.y);
            double z = Mth.lerp(partialTick, this.zo, this.z);
            com.mojang.blaze3d.vertex.PoseStack poseStack = new com.mojang.blaze3d.vertex.PoseStack();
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
                com.mojang.blaze3d.vertex.PoseStack.Pose last = poseStack.last();
                org.joml.Matrix4f matrix4f = last.pose();
                org.joml.Matrix3f matrix3f = last.normal();
                vertexConsumer.vertex(matrix4f, (float) draw1.x + (float) bottomAngleVec.x,
                        (float) draw1.y + (float) bottomAngleVec.y, (float) draw1.z + (float) bottomAngleVec.z)
                        .color(this.rCol, this.gCol, this.bCol, this.trailA).uv(u1, 1.0F)
                        .overlayCoords(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                        .uv2(this.getLightColor(partialTick)).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
                vertexConsumer.vertex(matrix4f, (float) sample.x + (float) bottomAngleVec.x,
                        (float) sample.y + (float) bottomAngleVec.y, (float) sample.z + (float) bottomAngleVec.z)
                        .color(this.rCol, this.gCol, this.bCol, this.trailA).uv(u2, 1.0F)
                        .overlayCoords(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                        .uv2(this.getLightColor(partialTick)).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
                vertexConsumer.vertex(matrix4f, (float) sample.x + (float) topAngleVec.x,
                        (float) sample.y + (float) topAngleVec.y, (float) sample.z + (float) topAngleVec.z)
                        .color(this.rCol, this.gCol, this.bCol, this.trailA).uv(u2, 0.0F)
                        .overlayCoords(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                        .uv2(this.getLightColor(partialTick)).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
                vertexConsumer.vertex(matrix4f, (float) draw1.x + (float) topAngleVec.x,
                        (float) draw1.y + (float) topAngleVec.y, (float) draw1.z + (float) topAngleVec.z)
                        .color(this.rCol, this.gCol, this.bCol, this.trailA).uv(u1, 0.0F)
                        .overlayCoords(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                        .uv2(this.getLightColor(partialTick)).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
                ++samples;
                drawFrom = sample;
            }
            bufferSource.endBatch();
            poseStack.popPose();
        }
    }

    public static class Provider implements ParticleProvider<SeismicGatherParticleOption> {
        public Provider(SpriteSet sprites) {
        }

        @Override
        public Particle createParticle(SeismicGatherParticleOption typeIn, ClientLevel worldIn, double x, double y,
                double z, double xSpeed, double ySpeed, double zSpeed) {
            return new SeismicGatherParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, typeIn.getRed(),
                    typeIn.getGreen(), typeIn.getBlue(), typeIn.getWidth(), typeIn.getHeight(), typeIn.getLife(),
                    typeIn.getCoreHeight(), typeIn.getOwnerId());
        }
    }
}
