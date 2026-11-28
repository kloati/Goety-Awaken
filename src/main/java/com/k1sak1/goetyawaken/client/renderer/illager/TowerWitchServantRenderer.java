package com.k1sak1.goetyawaken.client.renderer.illager;

import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.model.illager.TowerWitchModel;
import com.k1sak1.goetyawaken.client.renderer.layers.TowerWitchBottleLayer;
import com.k1sak1.goetyawaken.common.entities.ally.illager.TowerWitchServant;
import com.k1sak1.goetyawaken.common.entities.ai.towerwitch.ITowerWitch;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CrossedArmsItemLayer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class TowerWitchServantRenderer
        extends MobRenderer<TowerWitchServant, TowerWitchModel<TowerWitchServant>> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/mob/illager/tower_witch/tower_witch_servant.png");
    private static final ResourceLocation HOSTILE_TEXTURE = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/mob/illager/tower_witch/tower_witch.png");
    private static final ResourceLocation GLOW_TEXTURE = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/mob/illager/tower_witch/tower_witch_glow.png");

    public TowerWitchServantRenderer(EntityRendererProvider.Context context) {
        super(context, new TowerWitchModel<>(context.bakeLayer(TowerWitchModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new CrossedArmsItemLayer<>(this, context.getItemInHandRenderer()));
        this.addLayer(new TowerWitchBottleLayer<>(this, context));
        this.addLayer(new HierarchicalArmorLayer(this, context));
        this.addLayer(new TowerWitchServantGlowLayer(this));
    }

    @Override
    public void render(TowerWitchServant entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        this.model.setHoldingItem(!entity.getMainHandItem().isEmpty());
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    protected void scale(TowerWitchServant entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(ITowerWitch.TOWER_WITCH_SCALE, ITowerWitch.TOWER_WITCH_SCALE, ITowerWitch.TOWER_WITCH_SCALE);
    }

    @Override
    public ResourceLocation getTextureLocation(TowerWitchServant entity) {
        return entity.isHostile() ? HOSTILE_TEXTURE : TEXTURE;
    }

    public ResourceLocation getGlowTextureLocation() {
        return GLOW_TEXTURE;
    }

    static class TowerWitchServantGlowLayer extends EyesLayer<TowerWitchServant, TowerWitchModel<TowerWitchServant>> {
        private static final RenderType GLOW = RenderType.eyes(GLOW_TEXTURE);

        public TowerWitchServantGlowLayer(
                RenderLayerParent<TowerWitchServant, TowerWitchModel<TowerWitchServant>> renderer) {
            super(renderer);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, TowerWitchServant entity,
                float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw,
                float headPitch) {
            VertexConsumer consumer = buffer.getBuffer(this.renderType());
            this.getParentModel().renderToBuffer(poseStack, consumer, 0xF000F0, OverlayTexture.NO_OVERLAY, 1.0F,
                    1.0F, 1.0F, 1.0F);
        }

        @Override
        public RenderType renderType() {
            return GLOW;
        }
    }
}
