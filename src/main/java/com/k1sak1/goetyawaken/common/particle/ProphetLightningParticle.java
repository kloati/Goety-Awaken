package com.k1sak1.goetyawaken.common.particle;

import com.k1sak1.goetyawaken.client.renderer.ModRenderTypes;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class ProphetLightningParticle extends Particle {

    private static final float ROW_HEIGHT = 0.5F;
    private static final float TEXTURE_LENGTH = 4.0F;
    private static final float CORE_WIDTH = 1.05F;
    private static final float INNER_WIDTH = 2.10F;
    private static final float OUTER_WIDTH = 3.20F;
    private static final float HAZE_WIDTH = 2.80F;
    private static final float BRANCH_SCALE = 0.55F;
    private static final float CORE_SCROLL = 0.095F;
    private static final float INNER_SCROLL = 0.06F;
    private static final float OUTER_SCROLL = -0.032F;
    private static final float REVEAL_TICKS = ProphetLightningParticleOption.REVEAL_TICKS;
    private static final float WOBBLE_AMPLITUDE = 0.045F;
    private static final int MIN_BRANCHES = 5;
    private static final int MAX_BRANCHES = 8;

    private final List<Ribbon> ribbons = new ArrayList<>();
    private final float height;
    private final float width;
    private final float thickness;
    private final float r;
    private final float g;
    private final float b;
    private float flicker = 1.0F;

    protected ProphetLightningParticle(ClientLevel level, double x, double y, double z,
            float r, float g, float b, int duration, float height, float width, float thickness) {
        super(level, x, y, z);
        this.height = height;
        this.width = width;
        this.thickness = thickness;
        this.r = r;
        this.g = g;
        this.b = b;
        this.lifetime = Math.max(1, duration);
        this.alpha = 1.0F;
        this.hasPhysics = false;
        this.xd = 0.0D;
        this.yd = 0.0D;
        this.zd = 0.0D;
        setSize(0.01F, 0.01F);
        this.build();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.removed) {
            return;
        }
        float roll = this.random.nextFloat();
        this.flicker = roll < 0.18F ? 0.55F + this.random.nextFloat() * 0.18F
                : 0.85F + this.random.nextFloat() * 0.15F;
    }

    private void build() {
        int rows = Mth.ceil(this.height / ROW_HEIGHT);
        float spread = this.width * 0.35F;
        float[] mainX = new float[rows + 1];
        float[] mainY = new float[rows + 1];
        this.buildMain(mainX, mainY, rows, spread);
        this.ribbons.add(new Ribbon(mainX, mainY, null, null, 1.0F, false));
        this.buildBranches(mainX, rows, spread);
    }

    private void buildMain(float[] xs, float[] ys, int rows, float spread) {
        float x = this.lateral() * spread * 0.7F;
        float direction = this.random.nextBoolean() ? 1.0F : -1.0F;
        int blendStart = Math.round(rows * 0.72F);
        for (int i = 0; i <= rows; ++i) {
            if (i > 0) {
                if (this.random.nextFloat() < 0.13F) {
                    direction = -direction;
                }
                x += direction * spread * (0.02F + this.random.nextFloat() * 0.075F);
                x = Mth.clamp(x, -spread, spread);
                if (i > blendStart) {
                    float t = (float) (i - blendStart) / (float) Math.max(1, rows - blendStart);
                    x = Mth.lerp(t * t, x, 0.0F);
                }
            }
            xs[i] = x;
            ys[i] = this.height - i * ROW_HEIGHT;
        }
        ys[rows] = 0.0F;
    }

    private void buildBranches(float[] mainX, int rows, float spread) {
        int count = MIN_BRANCHES + this.random.nextInt(MAX_BRANCHES - MIN_BRANCHES + 1);
        int topRow = Math.max(2, Math.round(rows * 0.04F));
        int usable = Math.max(1, Math.round(rows * 0.38F));
        for (int i = 0; i < count; ++i) {
            int startRow = topRow + this.random.nextInt(usable);
            Ribbon primary = this.createBranch(mainX[startRow], this.height - startRow * ROW_HEIGHT, rows,
                    spread, startRow, 1.0F);
            this.ribbons.add(primary);
            if (this.random.nextFloat() < 0.35F && primary.xs.length > 5) {
                int sub = 2 + this.random.nextInt(primary.xs.length - 4);
                this.ribbons.add(this.createBranch(primary.xs[sub], primary.ys[sub], rows, spread * 0.65F,
                        startRow + sub, 0.55F));
            }
        }
    }

    private Ribbon createBranch(float startX, float startY, int rows, float spread, int startRow,
            float widthScale) {
        float direction = this.random.nextBoolean() ? 1.0F : -1.0F;
        int length = 5 + this.random.nextInt(9);
        int count = Math.max(3, Math.min(rows - 1 - startRow, length));
        float endY = Math.max(this.height * 0.34F, startY - count * ROW_HEIGHT);
        float endX = startX + direction * spread * (0.85F + this.random.nextFloat() * 0.6F);
        float[] xs = new float[count + 1];
        float[] ys = new float[count + 1];
        float[] widths = new float[count + 1];
        float[] alphas = new float[count + 1];
        for (int i = 0; i <= count; ++i) {
            float t = (float) i / (float) count;
            xs[i] = Mth.lerp(t, startX, endX) + this.lateral() * spread * 0.22F * (1.0F - t);
            ys[i] = Mth.lerp(t, startY, endY);
            widths[i] = widthScale * (1.0F - 0.85F * t);
            alphas[i] = (1.0F - t) * (1.0F - t * 0.35F);
        }
        return new Ribbon(xs, ys, widths, alphas, BRANCH_SCALE, true);
    }

    private float lateral() {
        return (this.random.nextFloat() - 0.5F) * 2.0F;
    }

    @Override
    public int getLightColor(float partialTicks) {
        return LightTexture.FULL_BRIGHT;
    }

    @Override
    public boolean shouldCull() {
        return false;
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        float progress = Mth.clamp((this.age + partialTicks) / (float) this.lifetime, 0.0F, 1.0F);
        float fade = progress < 0.72F ? 1.0F : 1.0F - (progress - 0.72F) / 0.28F;
        float envelope = Mth.clamp(fade, 0.0F, 1.0F) * this.flicker;
        if (envelope <= 0.001F) {
            return;
        }
        float reveal = Mth.clamp((this.age + partialTicks) / REVEAL_TICKS, 0.0F, 1.0F);
        float cutY = this.height * (1.0F - reveal);
        float branchFade = Mth.clamp((1.0F - progress) / 0.45F, 0.0F, 1.0F);
        float time = this.age + partialTicks;

        Vec3 cameraPos = camera.getPosition();
        float offsetX = (float) (Mth.lerp(partialTicks, this.xo, this.x) - cameraPos.x);
        float offsetY = (float) (Mth.lerp(partialTicks, this.yo, this.y) - cameraPos.y);
        float offsetZ = (float) (Mth.lerp(partialTicks, this.zo, this.z) - cameraPos.z);
        Quaternionf rotation = Axis.YP.rotation((float) Math.atan2(-offsetX, -offsetZ));
        Vector3f right = rotation.transform(new Vector3f(1.0F, 0.0F, 0.0F));
        int light = LightTexture.FULL_BRIGHT;

        for (Ribbon ribbon : this.ribbons) {
            float ribbonAlpha = envelope * (ribbon.branch ? branchFade : 1.0F);
            if (ribbonAlpha <= 0.001F) {
                continue;
            }
            this.renderRibbon(buffer, ribbon, cutY, ribbonAlpha, right, offsetX, offsetY, offsetZ, time, light);
        }
    }

    private void renderRibbon(VertexConsumer buffer, Ribbon ribbon, float cutY, float alpha, Vector3f right,
            float offsetX, float offsetY, float offsetZ, float time, int light) {
        float[] xs = ribbon.xs;
        float[] ys = ribbon.ys;
        for (int i = 0; i < xs.length - 1; ++i) {
            float ax = xs[i];
            float ay = ys[i];
            float bx = xs[i + 1];
            float by = ys[i + 1];
            if (Math.max(ay, by) < cutY) {
                continue;
            }
            float wa = ribbon.width(i);
            float wb = ribbon.width(i + 1);
            float aa = alpha * ribbon.alpha(i);
            float ab = alpha * ribbon.alpha(i + 1);
            if (Math.min(ay, by) < cutY) {
                float t = (cutY - ay) / (by - ay);
                ax = Mth.lerp(t, ax, bx);
                ay = cutY;
                wa = Mth.lerp(t, wa, wb);
                aa = Mth.lerp(t, aa, ab) * 0.75F;
            }
            if (aa <= 0.0005F && ab <= 0.0005F) {
                continue;
            }
            float wobbleA = Mth.sin(time * 0.7F + ay * 0.45F) * WOBBLE_AMPLITUDE;
            float wobbleB = Mth.sin(time * 0.7F + by * 0.45F) * WOBBLE_AMPLITUDE;
            this.emitBand(buffer, right, ax + wobbleA, ay, wa, aa, bx + wobbleB, by, wb, ab, OUTER_WIDTH,
                    this.r, this.g, this.b, 0.38F, time * OUTER_SCROLL, offsetX, offsetY, offsetZ, light);
            this.emitBand(buffer, right, ax + wobbleA, ay, wa, aa, bx + wobbleB, by, wb, ab, INNER_WIDTH,
                    this.r, this.g, this.b, 0.68F, time * INNER_SCROLL, offsetX, offsetY, offsetZ, light);
            this.emitBand(buffer, right, ax + wobbleA, ay, wa, aa, bx + wobbleB, by, wb, ab, CORE_WIDTH,
                    1.0F, 1.0F, 1.0F, 1.0F, time * CORE_SCROLL, offsetX, offsetY, offsetZ, light);
            this.emitBand(buffer, right, ax + wobbleA, ay, wa, aa, bx + wobbleB, by, wb, ab, HAZE_WIDTH,
                    1.0F, 0.97F, 0.88F, 0.18F, time * INNER_SCROLL, offsetX, offsetY, offsetZ, light);
        }
    }

    private void emitBand(VertexConsumer buffer, Vector3f right,
            float ax, float ay, float wa, float alphaA,
            float bx, float by, float wb, float alphaB,
            float baseWidth, float r, float g, float b, float layerAlpha, float scroll,
            float offsetX, float offsetY, float offsetZ, int light) {
        float scale = baseWidth * this.thickness;
        float halfA = scale * wa * 0.5F;
        float halfB = scale * wb * 0.5F;
        float v0 = wrap((this.height - ay) / TEXTURE_LENGTH + scroll);
        float v1 = wrap((this.height - by) / TEXTURE_LENGTH + scroll);
        if (Math.abs(v1 - v0) > 0.5F) {
            if (v1 > v0) {
                v0 += 1.0F;
            } else {
                v1 += 1.0F;
            }
        }
        float y0 = offsetY + ay;
        float y1 = offsetY + by;

        emitVertex(buffer, offsetX + right.x() * (ax - halfA), y0, offsetZ + right.z() * (ax - halfA),
                0.0F, v0, r, g, b, alphaA * layerAlpha, light);
        emitVertex(buffer, offsetX + right.x() * (ax + halfA), y0, offsetZ + right.z() * (ax + halfA),
                1.0F, v0, r, g, b, alphaA * layerAlpha, light);
        emitVertex(buffer, offsetX + right.x() * (bx + halfB), y1, offsetZ + right.z() * (bx + halfB),
                1.0F, v1, r, g, b, alphaB * layerAlpha, light);
        emitVertex(buffer, offsetX + right.x() * (bx - halfB), y1, offsetZ + right.z() * (bx - halfB),
                0.0F, v1, r, g, b, alphaB * layerAlpha, light);
    }

    private static float wrap(float value) {
        return value - Mth.floor(value);
    }

    private static void emitVertex(VertexConsumer buffer, float x, float y, float z, float u, float v,
            float r, float g, float b, float alpha, int light) {
        buffer.vertex(x, y, z).uv(u, v).color(r, g, b, alpha).uv2(light).endVertex();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ModRenderTypes.PARTICLE_LIGHTNING;
    }

    private static class Ribbon {
        private final float[] xs;
        private final float[] ys;
        private final float[] widths;
        private final float[] alphas;
        private final float scale;
        private final boolean branch;

        private Ribbon(float[] xs, float[] ys, float[] widths, float[] alphas, float scale, boolean branch) {
            this.xs = xs;
            this.ys = ys;
            this.widths = widths;
            this.alphas = alphas;
            this.scale = scale;
            this.branch = branch;
        }

        private float width(int index) {
            return this.widths == null ? this.scale : this.scale * this.widths[index];
        }

        private float alpha(int index) {
            return this.alphas == null ? 1.0F : this.alphas[index];
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static class Provider implements ParticleProvider<ProphetLightningParticleOption> {
        @Override
        public Particle createParticle(ProphetLightningParticleOption option, ClientLevel level, double x, double y,
                double z, double xSpeed, double ySpeed, double zSpeed) {
            return new ProphetLightningParticle(level, x, y, z, option.getR(), option.getG(), option.getB(),
                    option.getDuration(), option.getHeight(), option.getWidth(), option.getThickness());
        }
    }
}
