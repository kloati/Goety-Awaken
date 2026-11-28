package com.k1sak1.goetyawaken.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

public class ModRenderTypes {

        public static final ParticleRenderType PARTICLE_ADDITIVE = new ParticleRenderType() {
                @Override
                public void begin(BufferBuilder builder, TextureManager textureManager) {
                        RenderSystem.enableDepthTest();
                        RenderSystem.depthMask(false);
                        RenderSystem.setShader(GameRenderer::getParticleShader);
                        RenderSystem.enableBlend();
                        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
                        RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
                        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
                }

                @Override
                public void end(Tesselator tesselator) {
                        tesselator.end();
                }

                @Override
                public String toString() {
                        return "goetyawaken:particle_additive";
                }
        };

        public static final ParticleRenderType PARTICLE_LIGHTNING = new ParticleRenderType() {
                private static final ResourceLocation STRIP_TEXTURE = new ResourceLocation("goetyawaken",
                                "textures/particle/lightning_strip.png");

                @Override
                public void begin(BufferBuilder builder, TextureManager textureManager) {
                        RenderSystem.enableDepthTest();
                        RenderSystem.depthMask(false);
                        RenderSystem.disableCull();
                        RenderSystem.setShader(GameRenderer::getParticleShader);
                        RenderSystem.enableBlend();
                        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
                        RenderSystem.setShaderTexture(0, STRIP_TEXTURE);
                        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
                }

                @Override
                public void end(Tesselator tesselator) {
                        tesselator.end();
                        RenderSystem.enableCull();
                }

                @Override
                public String toString() {
                        return "goetyawaken:particle_lightning";
                }
        };

        protected static final RenderStateShard.ShaderStateShard RENDERTYPE_EYES_SHADER = new RenderStateShard.ShaderStateShard(
                        GameRenderer::getRendertypeEyesShader);
        protected static final RenderStateShard.TransparencyStateShard ADDITIVE_TRANSPARENCY = new RenderStateShard.TransparencyStateShard(
                        "additive_transparency", () -> {
                                RenderSystem.enableBlend();
                                RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
                        }, () -> {
                                RenderSystem.disableBlend();
                                RenderSystem.defaultBlendFunc();
                        });
        protected static final RenderStateShard.TransparencyStateShard TRANSLUCENT_TRANSPARENCY = new RenderStateShard.TransparencyStateShard(
                        "translucent_transparency", () -> {
                                RenderSystem.enableBlend();
                                RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                                                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                                                GlStateManager.SourceFactor.ONE,
                                                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                        }, () -> {
                                RenderSystem.disableBlend();
                                RenderSystem.defaultBlendFunc();
                        });
        protected static final RenderStateShard.CullStateShard NO_CULL = new RenderStateShard.CullStateShard(false);
        protected static final RenderStateShard.WriteMaskStateShard COLOR_WRITE = new RenderStateShard.WriteMaskStateShard(
                        true, false);
        protected static final RenderStateShard.OverlayStateShard OVERLAY = new RenderStateShard.OverlayStateShard(
                        true);

        protected static final RenderStateShard.TransparencyStateShard ALPHA_ADDITIVE_TRANSPARENCY = new RenderStateShard.TransparencyStateShard(
                        "alpha_additive_transparency", () -> {
                                RenderSystem.enableBlend();
                                RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA,
                                                GlStateManager.DestFactor.ONE);
                        }, () -> {
                                RenderSystem.disableBlend();
                                RenderSystem.defaultBlendFunc();
                        });
        protected static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_EMISSIVE_SHADER = new RenderStateShard.ShaderStateShard(
                        GameRenderer::getRendertypeEntityTranslucentEmissiveShader);

        private static final Function<ResourceLocation, RenderType> ENTITY_EMISSIVE_GLOW = Util
                        .memoize(location -> RenderType.create("goetyawaken:entity_emissive_glow",
                                        DefaultVertexFormat.NEW_ENTITY,
                                        VertexFormat.Mode.QUADS,
                                        256,
                                        true,
                                        true,
                                        RenderType.CompositeState.builder()
                                                        .setShaderState(RENDERTYPE_ENTITY_EMISSIVE_SHADER)
                                                        .setTextureState(new RenderStateShard.TextureStateShard(
                                                                        location, false, false))
                                                        .setTransparencyState(ADDITIVE_TRANSPARENCY)
                                                        .setCullState(NO_CULL)
                                                        .setWriteMaskState(COLOR_WRITE)
                                                        .setOverlayState(OVERLAY)
                                                        .createCompositeState(false)));

        public static RenderType entityEmissiveGlow(ResourceLocation location) {
                return ENTITY_EMISSIVE_GLOW.apply(location);
        }

        private static final Function<ResourceLocation, RenderType> ENTITY_EMISSIVE_ALPHA_GLOW = Util
                        .memoize(location -> RenderType.create("goetyawaken:entity_emissive_alpha_glow",
                                        DefaultVertexFormat.NEW_ENTITY,
                                        VertexFormat.Mode.QUADS,
                                        256,
                                        false,
                                        true,
                                        RenderType.CompositeState.builder()
                                                        .setShaderState(RENDERTYPE_ENTITY_EMISSIVE_SHADER)
                                                        .setTextureState(new RenderStateShard.TextureStateShard(
                                                                        location, false, false))
                                                        .setTransparencyState(ALPHA_ADDITIVE_TRANSPARENCY)
                                                        .setCullState(NO_CULL)
                                                        .setWriteMaskState(COLOR_WRITE)
                                                        .setOverlayState(OVERLAY)
                                                        .createCompositeState(false)));

        public static RenderType entityEmissiveAlphaGlow(ResourceLocation location) {
                return ENTITY_EMISSIVE_ALPHA_GLOW.apply(location);
        }

        private static final Function<ResourceLocation, RenderType> BRIGHT_EMISSIVE = Util.memoize((texture) -> {
                RenderStateShard.TextureStateShard textureState = new RenderStateShard.TextureStateShard(texture, false,
                                false);
                return RenderType.create("goetyawaken:bright_emissive",
                                DefaultVertexFormat.NEW_ENTITY,
                                VertexFormat.Mode.QUADS,
                                256,
                                false,
                                true,
                                RenderType.CompositeState.builder()
                                                .setShaderState(RENDERTYPE_EYES_SHADER)
                                                .setTextureState(textureState)
                                                .setTransparencyState(ADDITIVE_TRANSPARENCY)
                                                .setCullState(NO_CULL)
                                                .setWriteMaskState(COLOR_WRITE)
                                                .setOverlayState(OVERLAY)
                                                .createCompositeState(false));
        });

        public static RenderType brightEmissive(ResourceLocation texture) {
                return BRIGHT_EMISSIVE.apply(texture);
        }

        protected static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_TRANSLUCENT_SHADER = new RenderStateShard.ShaderStateShard(
                        GameRenderer::getRendertypeEntityTranslucentShader);
        protected static final RenderStateShard.LightmapStateShard LIGHTMAP = new RenderStateShard.LightmapStateShard(
                        true);

        private static final Function<ResourceLocation, RenderType> ENTITY_TRANSLUCENT_NO_DEPTH = Util
                        .memoize(location -> RenderType.create("entity_translucent_no_depth",
                                        DefaultVertexFormat.NEW_ENTITY,
                                        VertexFormat.Mode.QUADS,
                                        256,
                                        false,
                                        true,
                                        RenderType.CompositeState.builder()
                                                        .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                                                        .setTextureState(new RenderStateShard.TextureStateShard(
                                                                        location, false, false))
                                                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                                                        .setCullState(NO_CULL)
                                                        .setWriteMaskState(COLOR_WRITE)
                                                        .setLightmapState(LIGHTMAP)
                                                        .setOverlayState(OVERLAY)
                                                        .createCompositeState(true)));

        public static RenderType entityTranslucentNoDepth(ResourceLocation location) {
                return ENTITY_TRANSLUCENT_NO_DEPTH.apply(location);
        }
}