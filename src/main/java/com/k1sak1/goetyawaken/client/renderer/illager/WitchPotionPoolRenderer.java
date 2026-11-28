package com.k1sak1.goetyawaken.client.renderer.illager;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.model.illager.WitchPotionFieldModel;
import com.k1sak1.goetyawaken.client.renderer.DecalTint;
import com.k1sak1.goetyawaken.client.renderer.ModRenderTypes;
import com.k1sak1.goetyawaken.common.entities.projectiles.WitchPotionPool;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class WitchPotionPoolRenderer extends EntityRenderer<WitchPotionPool> {

    private static final ResourceLocation RING = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/projectiles/witch_brew/pool_ring.png");
    private static final float GLOW_ALPHA = 0.55F;

    private final WitchPotionFieldModel model;

    public WitchPotionPoolRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new WitchPotionFieldModel();
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(WitchPotionPool entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        float[] tint = DecalTint.of(entity.getColor());
        float pulse = 0.94F + 0.06F * Mth.sin((entity.tickCount + partialTicks) * 0.25F);
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.56F, 0.0F);
        float scale = Math.max(0.02F, entity.radius() / 4.0F);
        poseStack.scale(scale, 1.0F, scale);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(RING));
        this.model.render(poseStack, consumer, 0xF000F0, OverlayTexture.NO_OVERLAY, tint[0], tint[1], tint[2], 1.0F);
        VertexConsumer glow = buffer.getBuffer(ModRenderTypes.entityEmissiveAlphaGlow(RING));
        this.model.render(poseStack, glow, 0xF000F0, OverlayTexture.NO_OVERLAY, tint[0], tint[1], tint[2],
                GLOW_ALPHA * pulse);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(WitchPotionPool entity) {
        return RING;
    }
}
