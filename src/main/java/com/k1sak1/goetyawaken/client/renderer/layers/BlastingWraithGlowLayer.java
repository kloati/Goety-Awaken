package com.k1sak1.goetyawaken.client.renderer.layers;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.model.undead.BlastingWraithModel;
import com.k1sak1.goetyawaken.common.entities.neutral.BlastingWraith;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class BlastingWraithGlowLayer<T extends BlastingWraith> extends EyesLayer<T, BlastingWraithModel<T>> {
    private static final ResourceLocation GLOW_TEXTURE = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/projectiles/blasting_wraith/blasting_wraith_glow.png");

    public BlastingWraithGlowLayer(RenderLayerParent<T, BlastingWraithModel<T>> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing,
            float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!entity.isInvisible()) {
            VertexConsumer vertexConsumer = buffer.getBuffer(this.renderType());
            this.getParentModel().renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY,
                    1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @Override
    public RenderType renderType() {
        return RenderType.eyes(GLOW_TEXTURE);
    }
}
