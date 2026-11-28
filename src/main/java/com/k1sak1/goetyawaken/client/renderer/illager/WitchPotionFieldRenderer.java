package com.k1sak1.goetyawaken.client.renderer.illager;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.model.illager.WitchPotionFieldModel;
import com.k1sak1.goetyawaken.client.renderer.ModRenderTypes;
import com.k1sak1.goetyawaken.common.entities.util.WitchPotionField;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class WitchPotionFieldRenderer extends EntityRenderer<WitchPotionField> {

    private static final ResourceLocation FIRE = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/projectiles/witch_brew/field_fire.png");
    private static final ResourceLocation FROST = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/projectiles/witch_brew/field_frost.png");
    private static final float GLOW_ALPHA = 0.45F;

    private final WitchPotionFieldModel model;

    public WitchPotionFieldRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new WitchPotionFieldModel();
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(WitchPotionField entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        ResourceLocation texture = this.getTextureLocation(entity);
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.55F, 0.0F);
        float scale = Math.max(0.05F, entity.radius() / 4.0F);
        poseStack.scale(scale, 1.0F, scale);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(texture));
        this.model.render(poseStack, consumer, 0xF000F0, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        VertexConsumer glow = buffer.getBuffer(ModRenderTypes.entityEmissiveAlphaGlow(texture));
        this.model.render(poseStack, glow, 0xF000F0, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, GLOW_ALPHA);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(WitchPotionField entity) {
        return entity.getSubType() == WitchPotionField.FIRE ? FIRE : FROST;
    }
}
