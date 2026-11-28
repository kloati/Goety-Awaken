package com.k1sak1.goetyawaken.client.renderer.illager;

import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.k1sak1.goetyawaken.client.model.illager.FangMasterModel;
import com.k1sak1.goetyawaken.common.entities.ai.fangmaster.IFangMaster;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.Mob;

public abstract class AbstractFangMasterRenderer<T extends Mob & IFangMaster>
        extends MobRenderer<T, FangMasterModel<T>> {

    protected AbstractFangMasterRenderer(EntityRendererProvider.Context context, boolean hideLegs) {
        super(context, new FangMasterModel<>(context.bakeLayer(FangMasterModel.LAYER_LOCATION), hideLegs), 0.55F);
        this.addLayer(new ItemInHandLayer<T, FangMasterModel<T>>(this, context.getItemInHandRenderer()) {
            @Override
            public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                    float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw,
                    float headPitch) {
                if (entity.isCasting() || entity.fangMasterIsCelebrating()) {
                    super.render(poseStack, buffer, packedLight, entity, limbSwing, limbSwingAmount, partialTicks,
                            ageInTicks, netHeadYaw, headPitch);
                }
            }
        });
        this.addLayer(new HierarchicalArmorLayer(this, context));
        this.addLayer(new FangMasterGlowLayer<>(this));
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(1.10F, 1.10F, 1.10F);
    }
}
