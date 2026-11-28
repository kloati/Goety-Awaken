package com.k1sak1.goetyawaken.client.renderer.illager;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.model.illager.CursechanterModel;
import com.k1sak1.goetyawaken.common.entities.ally.undead.BoundCursechanter;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class CursechanterGlowLayer<T extends LivingEntity, M extends CursechanterModel<T>>
        extends RenderLayer<T, M> {
    private static final ResourceLocation GLOW_TEXTURE = GoetyAwaken
            .location("textures/entity/mob/illager/cursechanter/cursechanter_glow.png");
    private static final ResourceLocation BOUND_GLOW_TEXTURE = GoetyAwaken
            .location("textures/entity/mob/illager/cursechanter/bound_cursechanter_glow.png");

    public CursechanterGlowLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
            T entity, float limbSwing, float limbSwingAmount, float partialTick,
            float ageInTicks, float netHeadYaw, float headPitch) {
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.eyes(getTextureLocation(entity)));
        this.getParentModel().renderToBuffer(poseStack, consumer, 15728640,
                OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    protected ResourceLocation getTextureLocation(T entity) {
        return entity instanceof BoundCursechanter ? BOUND_GLOW_TEXTURE : GLOW_TEXTURE;
    }
}
