package com.k1sak1.goetyawaken.client.renderer.illager;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.model.illager.FangMasterModel;
import com.k1sak1.goetyawaken.common.entities.ai.fangmaster.IFangMaster;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

public class FangMasterGlowLayer<T extends Mob & IFangMaster>
        extends EyesLayer<T, FangMasterModel<T>> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/mob/illager/fang_master/fang_master_glow.png");
    private static final RenderType GLOW = RenderType.eyes(TEXTURE);

    public FangMasterGlowLayer(RenderLayerParent<T, FangMasterModel<T>> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
            float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw,
            float headPitch) {
        VertexConsumer consumer = buffer.getBuffer(this.renderType());
        this.getParentModel().renderToBuffer(poseStack, consumer, 0xF000F0, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F,
                1.0F, 1.0F);
    }

    @Override
    public RenderType renderType() {
        return GLOW;
    }
}
