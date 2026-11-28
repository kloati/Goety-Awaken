package com.k1sak1.goetyawaken.common.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class SulfurScorchParticle extends TextureSheetParticle {

    private static final float FADE_PORTION = 0.35F;
    private static final float PEAK_ALPHA = 0.62F;
    private static final Vector3f[] BASE_CORNERS = {
            new Vector3f(-1.0F, 0.0F, -1.0F),
            new Vector3f(-1.0F, 0.0F, 1.0F),
            new Vector3f(1.0F, 0.0F, 1.0F),
            new Vector3f(1.0F, 0.0F, -1.0F)
    };

    private final Quaternionf orientation = new Quaternionf();
    private final Vector3f scratch = new Vector3f();
    private final Vector3f[] corners = {
            new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f()
    };

    public SulfurScorchParticle(ClientLevel level, double x, double y, double z, Direction face, float rotation,
            float scale, int life, SpriteSet sprites) {
        super(level, x, y, z);
        this.lifetime = life;
        this.gravity = 0.0F;
        this.friction = 1.0F;
        this.hasPhysics = false;
        this.setParticleSpeed(0.0D, 0.0D, 0.0D);
        this.quadSize = scale;
        this.pickSprite(sprites);
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.orientation.set(face.getRotation());
        this.orientation.mul(new Quaternionf().rotationY(rotation));
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        ++this.age;
        if (this.age >= this.lifetime) {
            this.remove();
        }
    }

    @Override
    public void render(VertexConsumer consumer, Camera camera, float partialTicks) {
        float smoothAge = this.age + partialTicks;
        float remaining = Mth.clamp((this.lifetime - smoothAge) / (this.lifetime * FADE_PORTION), 0.0F, 1.0F);
        float alpha = PEAK_ALPHA * remaining;
        if (alpha <= 0.01F) {
            return;
        }
        Vec3 cameraPos = camera.getPosition();
        float centerX = (float) (Mth.lerp(partialTicks, this.xo, this.x) - cameraPos.x());
        float centerY = (float) (Mth.lerp(partialTicks, this.yo, this.y) - cameraPos.y());
        float centerZ = (float) (Mth.lerp(partialTicks, this.zo, this.z) - cameraPos.z());
        float half = this.getQuadSize(partialTicks) * 0.5F;
        for (int i = 0; i < 4; ++i) {
            this.scratch.set(BASE_CORNERS[i]);
            this.orientation.transform(this.scratch);
            this.scratch.mul(half);
            this.corners[i].set(centerX + this.scratch.x(), centerY + this.scratch.y(),
                    centerZ + this.scratch.z());
        }
        float u0 = this.getU0();
        float u1 = this.getU1();
        float v0 = this.getV0();
        float v1 = this.getV1();
        int light = this.getLightColor(partialTicks);
        vertex(consumer, this.corners[0], u0, v0, alpha, light);
        vertex(consumer, this.corners[1], u0, v1, alpha, light);
        vertex(consumer, this.corners[2], u1, v1, alpha, light);
        vertex(consumer, this.corners[3], u1, v0, alpha, light);
    }

    private static void vertex(VertexConsumer consumer, Vector3f position, float u, float v, float alpha, int light) {
        consumer.vertex(position.x(), position.y(), position.z()).uv(u, v).color(1.0F, 1.0F, 1.0F, alpha)
                .uv2(light).endVertex();
    }

    @Override
    protected int getLightColor(float partialTicks) {
        return LightTexture.FULL_BRIGHT;
    }

    @Override
    public boolean shouldCull() {
        return false;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SulfurScorchParticleOption> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SulfurScorchParticleOption option, ClientLevel level, double x, double y,
                double z, double xSpeed, double ySpeed, double zSpeed) {
            return new SulfurScorchParticle(level, x, y, z, option.getFace(), option.getRotation(),
                    option.getScale(), option.getLife(), this.sprites);
        }
    }
}
