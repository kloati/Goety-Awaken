package com.k1sak1.goetyawaken.client.renderer.ally.Integration;

import blusunrize.immersiveengineering.client.render.IEBipedLayerRenderer;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import com.k1sak1.goetyawaken.client.model.ally.Integration.ImmersiveEngineerServantModel;
import com.k1sak1.goetyawaken.common.entities.ally.Integration.FusilierServant;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FusilierServantRenderer extends MobRenderer<FusilierServant, ImmersiveEngineerServantModel<FusilierServant>> {

    private static final ResourceLocation TEXTURE = new ResourceLocation("immersiveengineering",
            "textures/entity/illager/fusilier.png");

    public FusilierServantRenderer(EntityRendererProvider.Context context) {
        super(context, new ImmersiveEngineerServantModel<FusilierServant>(
                ImmersiveEngineerServantModel.createIllagerLayer().bakeRoot()) {
            @Override
            public void setupAnim(FusilierServant entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                    float netHeadYaw, float headPitch) {
                super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                if (entity.getArmPose() == AbstractIllagerServant.IllagerServantArmPose.NEUTRAL) {
                    ModelPart rightArm = this.root().getChild("right_arm");
                    rightArm.xRot = -0.87266F;
                }
            }
        }, 0.5F);
        this.model.getHat().visible = true;
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getItemInHandRenderer()));
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
        this.addLayer(new IEBipedLayerRenderer<>(this, context.getModelSet()));
    }

    @Override
    protected void scale(FusilierServant entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    public ResourceLocation getTextureLocation(FusilierServant entity) {
        return TEXTURE;
    }
}
