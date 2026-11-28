package com.k1sak1.goetyawaken.common.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class TyphoonElementParticle extends Particle {

    @Nullable
    private final Particle inner;
    private final double centerX;
    private final double centerZ;
    private float yaw;
    private float radius;
    private final float yawSpeed;
    private final float radiusSpeed;
    private final float riseSpeed;

    public TyphoonElementParticle(ClientLevel world, double x, double y, double z, float centerX, float centerZ,
            float yaw, float radius, float yawSpeed, float radiusSpeed, float riseSpeed, int life,
            net.minecraft.core.particles.ParticleOptions innerOptions) {
        super(world, x, y, z);
        this.centerX = x + centerX;
        this.centerZ = z + centerZ;
        this.yaw = yaw;
        this.radius = Math.max(0.1F, radius);
        this.yawSpeed = yawSpeed;
        this.radiusSpeed = radiusSpeed;
        this.riseSpeed = riseSpeed;
        this.lifetime = life;
        this.hasPhysics = false;
        this.x = this.centerX + this.radius * Mth.cos(this.yaw);
        this.z = this.centerZ + this.radius * Mth.sin(this.yaw);
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.inner = Minecraft.getInstance().particleEngine.createParticle(innerOptions, this.x, y, this.z, 0.0D,
                0.0D, 0.0D);
        if (this.inner == null) {
            this.remove();
        }
    }

    @Override
    public void tick() {
        if (this.inner == null || !this.inner.isAlive()) {
            this.remove();
            return;
        }
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.yaw += this.yawSpeed;
        this.radius = Math.max(0.1F, this.radius + this.radiusSpeed);
        this.y += this.riseSpeed;
        this.x = this.centerX + this.radius * Mth.cos(this.yaw);
        this.z = this.centerZ + this.radius * Mth.sin(this.yaw);
        this.inner.setPos(this.x, this.y, this.z);
        if (this.age++ >= this.lifetime) {
            this.remove();
        }
    }

    @Override
    public void render(com.mojang.blaze3d.vertex.VertexConsumer consumer, net.minecraft.client.Camera camera,
            float partialTick) {
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.NO_RENDER;
    }

    @Override
    public boolean shouldCull() {
        return false;
    }

    public static class Provider implements ParticleProvider<TyphoonElementParticleOption> {
        @Override
        public Particle createParticle(TyphoonElementParticleOption typeIn, ClientLevel worldIn, double x, double y,
                double z, double xSpeed, double ySpeed, double zSpeed) {
            return new TyphoonElementParticle(worldIn, x, y, z, typeIn.getCenterX(), typeIn.getCenterZ(),
                    typeIn.getYaw(), typeIn.getRadius(), typeIn.getYawSpeed(), typeIn.getRadiusSpeed(),
                    typeIn.getRiseSpeed(), typeIn.getLife(), typeIn.getInner());
        }
    }
}
