package com.k1sak1.goetyawaken.common.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class HailParticle extends TextureSheetParticle {

    private static final float GRAVITY = 0.04F;
    private static final float MIN_BOUNCE = 0.0F;
    private static final float MAX_BOUNCE = 0.3F;
    private static final float REST_SPEED = 0.045F;
    private static final float HORIZONTAL_DAMPING = 0.6F;
    private static final int FADE_TICKS = 10;
    private static final int REST_FADE_TICKS = 10;

    private final float bounce;
    private boolean resting;
    private int restingTicks;

    protected HailParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z);
        this.setSprite(sprites.get(level.random));
        this.lifetime = 80 + level.random.nextInt(41);
        this.bounce = MIN_BOUNCE + level.random.nextFloat() * (MAX_BOUNCE - MIN_BOUNCE);
        this.gravity = 0.0F;
        this.friction = 1.0F;
        this.hasPhysics = false;
        this.quadSize = 0.11F;
        this.xd = (level.random.nextDouble() - 0.5D) * 0.02D;
        this.yd = 0.0D;
        this.zd = (level.random.nextDouble() - 0.5D) * 0.02D;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        ++this.age;
        if (this.age >= this.lifetime) {
            this.remove();
            return;
        }
        if (this.resting) {
            ++this.restingTicks;
            this.setAlpha(Mth.clamp((REST_FADE_TICKS - this.restingTicks) / (float) REST_FADE_TICKS, 0.0F, 1.0F));
            if (this.restingTicks >= REST_FADE_TICKS) {
                this.remove();
            }
            return;
        }
        int fadeStart = this.lifetime - FADE_TICKS;
        this.setAlpha(this.age <= fadeStart ? 1.0F : Mth.clamp((this.lifetime - this.age) / (float) FADE_TICKS, 0.0F, 1.0F));
        this.yd -= GRAVITY;
        Vec3 from = new Vec3(this.x, this.y, this.z);
        Vec3 to = from.add(this.xd, this.yd, this.zd);
        BlockHitResult hit = this.level.clip(
                new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null));
        if (hit.getType() == HitResult.Type.MISS) {
            this.setPos(to.x, to.y, to.z);
            return;
        }
        Vec3 location = hit.getLocation();
        Direction face = hit.getDirection();
        this.setPos(location.x + face.getStepX() * 0.01D, location.y + face.getStepY() * 0.01D,
                location.z + face.getStepZ() * 0.01D);
        if (face.getAxis() == Direction.Axis.Y) {
            if (this.yd < 0.0D) {
                if (-this.yd <= REST_SPEED && this.xd * this.xd + this.zd * this.zd < 0.0004D) {
                    this.resting = true;
                    this.restingTicks = 0;
                    this.xd = 0.0D;
                    this.yd = 0.0D;
                    this.zd = 0.0D;
                } else {
                    this.yd = -this.yd * this.bounce;
                    this.xd *= HORIZONTAL_DAMPING;
                    this.zd *= HORIZONTAL_DAMPING;
                }
            } else {
                this.yd = 0.0D;
            }
        } else {
            this.xd = -this.xd * this.bounce;
            this.zd = -this.zd * this.bounce;
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public boolean shouldCull() {
        return false;
    }

    @OnlyIn(Dist.CLIENT)
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                double xSpeed, double ySpeed, double zSpeed) {
            return new HailParticle(level, x, y, z, this.sprites);
        }
    }
}
