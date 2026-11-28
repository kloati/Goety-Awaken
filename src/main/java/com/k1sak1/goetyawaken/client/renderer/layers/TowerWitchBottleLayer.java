package com.k1sak1.goetyawaken.client.renderer.layers;

import com.k1sak1.goetyawaken.client.model.illager.TowerWitchModel;
import com.k1sak1.goetyawaken.client.model.illager.WitchLargeBrewModel;
import com.k1sak1.goetyawaken.client.renderer.illager.WitchBrewVisuals;
import com.k1sak1.goetyawaken.common.entities.ai.towerwitch.ITowerWitch;
import com.k1sak1.goetyawaken.common.entities.ai.towerwitch.TowerWitchBrew;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Mob;

public class TowerWitchBottleLayer<T extends Mob, M extends TowerWitchModel<T>> extends RenderLayer<T, M> {

    private final WitchLargeBrewModel model;

    public TowerWitchBottleLayer(RenderLayerParent<T, M> parent, EntityRendererProvider.Context context) {
        super(parent);
        this.model = new WitchLargeBrewModel(context.bakeLayer(WitchLargeBrewModel.LAYER_LOCATION));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing,
            float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        ITowerWitch witch = (ITowerWitch) entity;
        byte kind = witch.towerWitchBottle();
        if (kind == TowerWitchBrew.NONE) {
            return;
        }
        ModelPart poison = this.getParentModel().getPoison();
        if (poison.xScale <= 1.0E-3F) {
            return;
        }
        poseStack.pushPose();
        this.getParentModel().translateToBottle(poseStack);
        this.model.renderGlass(poseStack, buffer.getBuffer(RenderType.entityTranslucent(WitchBrewVisuals.glass(kind))),
                packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        WitchBrewVisuals.renderLiquid(this.model, poseStack, buffer, kind, witch.towerWitchColor());
        poseStack.popPose();
    }
}
