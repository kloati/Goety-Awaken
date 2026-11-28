package com.k1sak1.goetyawaken.utils;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.ClientShaders;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

@OnlyIn(Dist.CLIENT)
public final class SulfurBeamRender {

    public static final ResourceLocation TEXTURE_MAIN = GoetyAwaken
            .location("textures/entity/mob/illager/prophet/beam_blood_main.png");
    public static final ResourceLocation TEXTURE_GLOW = GoetyAwaken
            .location("textures/entity/mob/illager/prophet/beam_blood_glow.png");
    public static final ResourceLocation TEXTURE_CORE = GoetyAwaken
            .location("textures/entity/mob/illager/prophet/beam_blood_core.png");

    public static final double MAX_DISTANCE = 64.0D;
    public static final float WIDTH_BORDER = 0.85F;
    public static final float WIDTH_MAIN = 0.62F;
    public static final float WIDTH_CORE = 0.3F;

    private static final float[] COLOR_BORDER = { 0.22F, 0.02F, 0.02F, 0.95F };
    private static final float[] COLOR_MAIN = { 0.72F, 0.08F, 0.08F, 1.0F };
    private static final float[] COLOR_CORE = { 1.0F, 0.24F, 0.2F, 0.85F };

    private static final RenderStateShard.TransparencyStateShard ALPHA_ADDITIVE = new RenderStateShard.TransparencyStateShard(
            "sulfur_alpha_additive", () -> {
                RenderSystem.enableBlend();
                RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            }, () -> {
                RenderSystem.disableBlend();
                RenderSystem.defaultBlendFunc();
            });
    private static final RenderStateShard.TransparencyStateShard TRANSLUCENT = new RenderStateShard.TransparencyStateShard(
            "sulfur_translucent", () -> {
                RenderSystem.enableBlend();
                RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                        GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                        GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            }, () -> {
                RenderSystem.disableBlend();
                RenderSystem.defaultBlendFunc();
            });
    private static final RenderStateShard.CullStateShard NO_CULL = new RenderStateShard.CullStateShard(false);
    private static final RenderStateShard.WriteMaskStateShard COLOR_WRITE = new RenderStateShard.WriteMaskStateShard(
            true, false);
    private static final RenderStateShard.TexturingStateShard SCROLL_TEXTURING = new RenderStateShard.TexturingStateShard(
            "sulfur_beam_scroll", () -> setupScrollTexturing(), () -> RenderSystem.resetTextureMatrix());
    private static final RenderStateShard.ShaderStateShard SULFUR_SHADER = new RenderStateShard.ShaderStateShard(
            () -> shaderPackActive() || ClientShaders.RENDERTYPE_SULFUR_BEAM == null
                    ? GameRenderer.getRendertypeEntityTranslucentShader()
                    : ClientShaders.RENDERTYPE_SULFUR_BEAM);
    private static final RenderStateShard.ShaderStateShard EMISSIVE_SHADER = new RenderStateShard.ShaderStateShard(
            () -> GameRenderer.getRendertypeEntityTranslucentEmissiveShader());

    private static boolean shaderPackActiveFlag;
    private static Boolean lastShaderPackState;

    public static void resetCachedRenderTypes() {
    }

    private static boolean shaderPackActive() {
        return shaderPackActiveFlag;
    }

    private static void refreshShaderPackState() {
        boolean active = false;
        try {
            Class<?> irisApiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object instance = irisApiClass.getMethod("getInstance").invoke(null);
            Object result = irisApiClass.getMethod("isShaderPackInUse").invoke(instance);
            if (result instanceof Boolean b) {
                active = b;
            }
        } catch (Throwable ignored) {
            active = false;
        }
        lastShaderPackState = active;
        shaderPackActiveFlag = active;
    }

    private static RenderType createLayerType(ResourceLocation texture,
            RenderStateShard.ShaderStateShard shader, RenderStateShard.TransparencyStateShard transparency,
            boolean scroll) {
        RenderType.CompositeState.CompositeStateBuilder builder = RenderType.CompositeState.builder()
                .setShaderState(shader)
                .setWriteMaskState(COLOR_WRITE)
                .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                .setTransparencyState(transparency)
                .setCullState(NO_CULL);
        if (scroll) {
            builder.setTexturingState(SCROLL_TEXTURING);
        }
        return RenderType.create("sulfur_beam_layer", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256,
                false, true, builder.createCompositeState(false));
    }

    private static final RenderType BORDER_TYPE = createLayerType(TEXTURE_GLOW, SULFUR_SHADER, TRANSLUCENT, false);
    private static final RenderType MAIN_TYPE = createLayerType(TEXTURE_MAIN, SULFUR_SHADER, TRANSLUCENT, true);
    private static final RenderType CORE_TYPE = createLayerType(TEXTURE_CORE, EMISSIVE_SHADER, ALPHA_ADDITIVE, true);
    private static final RenderType FLASH_TYPE = createLayerType(TEXTURE_GLOW, EMISSIVE_SHADER, ALPHA_ADDITIVE, false);

    private SulfurBeamRender() {
    }

    private static void setupScrollTexturing() {
        long millis = Util.getMillis();
        float f = (float) (millis % 4000L) / 4000.0F;
        Matrix4f matrix4f = new Matrix4f().translation(0.0F, -f * 12.0F, 0.0F);
        RenderSystem.setTextureMatrix(matrix4f);
    }

    public static double traceLength(Level level, Vec3 origin, Vec3 dir) {
        return traceLength(level, origin, dir, MAX_DISTANCE);
    }

    public static double traceLength(Level level, Vec3 origin, Vec3 dir, double maxDistance) {
        Vec3 end = origin.add(dir.scale(maxDistance));
        BlockHitResult hit = level.clip(new ClipContext(origin, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, null));
        return hit.getType() == HitResult.Type.MISS ? maxDistance : origin.distanceTo(hit.getLocation());
    }

    public static void renderBeam(PoseStack poseStack, MultiBufferSource bufferSource, Vec3 dir, float length,
            float widthScale, Level level, Camera camera, Quaternionf cameraOrientation) {
        if (length <= 0.01F || widthScale <= 0.001F) {
            return;
        }
        refreshShaderPackState();
        long time = level.getGameTime();
        setShaderTime(ClientShaders.RENDERTYPE_SULFUR_BEAM, (float) time);
        poseStack.pushPose();
        float aDeg = (float) Math.toDegrees(Math.atan2(dir.x, dir.z));
        float bDeg = (float) Math.toDegrees(Math.acos(Mth.clamp(dir.y, -1.0D, 1.0D)));
        poseStack.mulPose(Axis.YP.rotationDegrees(aDeg));
        poseStack.mulPose(Axis.XP.rotationDegrees(bDeg));
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        Matrix3f matrix3f = pose.normal();
        renderTube(bufferSource.getBuffer(BORDER_TYPE), matrix4f, matrix3f, WIDTH_BORDER * widthScale,
                length, COLOR_BORDER);
        renderTube(bufferSource.getBuffer(MAIN_TYPE), matrix4f, matrix3f, WIDTH_MAIN * widthScale, length,
                COLOR_MAIN);
        renderTube(bufferSource.getBuffer(CORE_TYPE), matrix4f, matrix3f, WIDTH_CORE * widthScale, length,
                COLOR_CORE);
        poseStack.translate(0.0F, length, 0.0F);
        poseStack.mulPose(cameraOrientation);
        pose = poseStack.last();
        matrix4f = pose.pose();
        matrix3f = pose.normal();
        float flashSize = 0.85F * widthScale;
        int alpha = (int) (200 * widthScale);
        quad(bufferSource.getBuffer(FLASH_TYPE), matrix4f, matrix3f, flashSize, 255, 90, 70, alpha, 0.0F, 0.0F, 1.0F,
                1.0F);
        poseStack.popPose();
    }

    private static void renderTube(VertexConsumer consumer, Matrix4f matrix4f, Matrix3f matrix3f, float width,
            float length, float[] color) {
        int r = (int) (color[0] * 255.0F);
        int g = (int) (color[1] * 255.0F);
        int b = (int) (color[2] * 255.0F);
        int a = (int) (color[3] * 255.0F);
        float v = length * 0.5F;
        sideQuad(consumer, matrix4f, matrix3f, -width, -width, width, -width, length, v, r, g, b, a);
        sideQuad(consumer, matrix4f, matrix3f, width, -width, width, width, length, v, r, g, b, a);
        sideQuad(consumer, matrix4f, matrix3f, width, width, -width, width, length, v, r, g, b, a);
        sideQuad(consumer, matrix4f, matrix3f, -width, width, -width, -width, length, v, r, g, b, a);
    }

    private static void sideQuad(VertexConsumer consumer, Matrix4f matrix4f, Matrix3f matrix3f, float x1, float z1,
            float x2, float z2, float length, float v, int r, int g, int b, int a) {
        consumer.vertex(matrix4f, x1, 0.0F, z1).color(r, g, b, a).uv(0.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 1.0F, 0.0F)
                .endVertex();
        consumer.vertex(matrix4f, x2, 0.0F, z2).color(r, g, b, a).uv(1.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 1.0F, 0.0F)
                .endVertex();
        consumer.vertex(matrix4f, x2, length, z2).color(r, g, b, a).uv(1.0F, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 1.0F, 0.0F)
                .endVertex();
        consumer.vertex(matrix4f, x1, length, z1).color(r, g, b, a).uv(0.0F, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 1.0F, 0.0F)
                .endVertex();
    }

    private static void quad(VertexConsumer consumer, Matrix4f matrix4f, Matrix3f matrix3f, float size, int r, int g,
            int b, int a, float u0, float v0, float u1, float v1) {
        consumer.vertex(matrix4f, -size, -size, 0.0F).color(r, g, b, a).uv(u1, v1)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 0.0F, 1.0F)
                .endVertex();
        consumer.vertex(matrix4f, size, -size, 0.0F).color(r, g, b, a).uv(u0, v1)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 0.0F, 1.0F)
                .endVertex();
        consumer.vertex(matrix4f, size, size, 0.0F).color(r, g, b, a).uv(u0, v0)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 0.0F, 1.0F)
                .endVertex();
        consumer.vertex(matrix4f, -size, size, 0.0F).color(r, g, b, a).uv(u1, v0)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 0.0F, 1.0F)
                .endVertex();
    }

    private static void setShaderTime(ShaderInstance shader, float time) {
        if (shader != null) {
            com.mojang.blaze3d.shaders.Uniform uniform = shader.getUniform("Time");
            if (uniform != null) {
                uniform.set(time);
            }
        }
    }
}
