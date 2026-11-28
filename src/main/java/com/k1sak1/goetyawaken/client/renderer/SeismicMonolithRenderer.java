package com.k1sak1.goetyawaken.client.renderer;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.model.SeismicMonolithModel;
import com.k1sak1.goetyawaken.common.entities.ally.SeismicMonolith;
import com.k1sak1.goetyawaken.utils.SeismicElement;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class SeismicMonolithRenderer extends EntityRenderer<SeismicMonolith> {

    private static final String BASE_PATH = "textures/entity/projectiles/seismic_monolith/seismic_monolith";
    private static final float MODEL_TRANSLATE = -1.501F;
    private static final float MODEL_HEIGHT = 6.8125F;
    private static final float CHARGE_MIN_REVEAL = 0.06F;
    private static final float CHARGE_ALPHA = 0.8F;
    private static final float CHARGE_ALPHA_MIN = 1.0F;
    private static final float GLOW_ALPHA = 0.8F;
    private static final float GLOW_PULSE_MIN = 0.95F;
    private static final float GLOW_BRIGHTNESS = 1.35F;

    private final SeismicMonolithModel<SeismicMonolith> model;

    public SeismicMonolithRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
        this.model = new SeismicMonolithModel<>(context.bakeLayer(SeismicMonolithModel.LAYER_LOCATION));
    }

    private static ResourceLocation texture(SeismicElement element) {
        String suffix = element.getSuffix();
        if (suffix.isEmpty()) {
            return GoetyAwaken.location(BASE_PATH + ".png");
        }
        return GoetyAwaken.location(BASE_PATH + "_" + suffix + ".png");
    }

    private static ResourceLocation glowTexture() {
        return GoetyAwaken.location(BASE_PATH + "_glow.png");
    }

    private static ResourceLocation chargeTexture() {
        return GoetyAwaken.location(BASE_PATH + "_charge.png");
    }

    private static ResourceLocation crackTexture(SeismicMonolith.Crackiness crackiness) {
        return switch (crackiness) {
            case LOW -> GoetyAwaken.location(BASE_PATH + "_crack_1.png");
            case MEDIUM -> GoetyAwaken.location(BASE_PATH + "_crack_2.png");
            case HIGH -> GoetyAwaken.location(BASE_PATH + "_crack_3.png");
            default -> null;
        };
    }

    @Override
    public void render(SeismicMonolith entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        SeismicElement element = entity.getElement();
        float age = entity.getAgeLerped(partialTicks);
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(entity.getYRot()));
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, MODEL_TRANSLATE, 0.0F);
        this.model.setupAnim(entity, age, 0.0F, entity.tickCount + partialTicks, entity.getYRot(),
                entity.getXRot());

        VertexConsumer base = buffer.getBuffer(RenderType.entityCutoutNoCull(texture(element)));
        this.model.renderToBuffer(poseStack, base, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);

        if (!entity.isEmerging() && !entity.isInvisible()) {
            float glowRed = Math.min(element.red() * GLOW_BRIGHTNESS, 1.0F);
            float glowGreen = Math.min(element.green() * GLOW_BRIGHTNESS, 1.0F);
            float glowBlue = Math.min(element.blue() * GLOW_BRIGHTNESS, 1.0F);
            float clock = entity.tickCount + partialTicks;
            float pulse = GLOW_PULSE_MIN + (1.0F - GLOW_PULSE_MIN) * (0.5F + 0.5F * Mth.sin(clock * 0.08F));
            float glowAlpha = GLOW_ALPHA * pulse;
            VertexConsumer glowLayer = buffer.getBuffer(ModRenderTypes.entityEmissiveGlow(glowTexture()));
            this.model.renderToBuffer(poseStack, glowLayer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                    glowRed * glowAlpha, glowGreen * glowAlpha, glowBlue * glowAlpha, glowAlpha);

            float charge = entity.getChargeRatio(partialTicks);
            if (entity.isCharging() && charge > 0.0F) {
                float cutoff = this.revealCutoff(entity, partialTicks, charge);
                float alpha = CHARGE_ALPHA * (CHARGE_ALPHA_MIN + (1.0F - CHARGE_ALPHA_MIN) * charge);
                VertexConsumer chargeLayer = buffer
                        .getBuffer(ModRenderTypes.entityEmissiveGlow(chargeTexture()));
                this.model.renderOverlay(poseStack, chargeLayer, LightTexture.FULL_BRIGHT,
                        OverlayTexture.NO_OVERLAY, glowRed * alpha, glowGreen * alpha, glowBlue * alpha, alpha,
                        cutoff);
            }

            ResourceLocation crack = crackTexture(entity.getCrackiness());
            if (crack != null) {
                VertexConsumer crackConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(crack));
                this.model.renderToBuffer(poseStack, crackConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F,
                        1.0F, 1.0F, 1.0F);
            }
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private float revealCutoff(SeismicMonolith entity, float partialTicks, float charge) {
        double baseY = Mth.lerp(partialTicks, entity.yo, entity.getY());
        float revealed = CHARGE_MIN_REVEAL + (1.0F - CHARGE_MIN_REVEAL) * charge;
        return (float) (baseY - this.entityRenderDispatcher.camera.getPosition().y) + revealed * MODEL_HEIGHT;
    }

    @Override
    public ResourceLocation getTextureLocation(SeismicMonolith entity) {
        return texture(entity.getElement());
    }
}
