package com.k1sak1.goetyawaken.client.renderer.ally.Integration;

import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import com.k1sak1.goetyawaken.client.model.ally.Integration.ImmersiveEngineerServantModel;
import com.k1sak1.goetyawaken.common.entities.ally.Integration.CommandoServant;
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
public class CommandoServantRenderer extends MobRenderer<CommandoServant, ImmersiveEngineerServantModel<CommandoServant>> {

    private static final ResourceLocation TEXTURE = new ResourceLocation("immersiveengineering",
            "textures/entity/illager/commando.png");

    public CommandoServantRenderer(EntityRendererProvider.Context context) {
        super(context, new ImmersiveEngineerServantModel<CommandoServant>(
                ImmersiveEngineerServantModel.createIllagerLayer().bakeRoot()) {
            @Override
            public void setupAnim(CommandoServant entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                    float netHeadYaw, float headPitch) {
                super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                boolean isLefthanded = entity.isLeftHanded();
                ModelPart rightArm = this.root().getChild("right_arm");
                ModelPart leftArm = this.root().getChild("left_arm");
                ModelPart head = this.root().getChild("head");
                if (entity.isBlocking()) {
                    if (isLefthanded) {
                        rightArm.xRot = rightArm.xRot * 0.5F - 0.9424779F;
                        rightArm.yRot = (float) (-Math.PI / 6);
                    } else {
                        leftArm.xRot = leftArm.xRot * 0.5F - 0.9424779F;
                        leftArm.yRot = (float) (Math.PI / 6);
                    }
                }
                if (entity.getArmPose() == AbstractIllagerServant.IllagerServantArmPose.NEUTRAL
                        && entity.isAiming()) {
                    if (isLefthanded) {
                        leftArm.xRot = -1.39626F + head.xRot;
                        leftArm.yRot = 0.08726F + head.yRot;
                    } else {
                        rightArm.xRot = -1.39626F + head.xRot;
                        rightArm.yRot = -0.08726F + head.yRot;
                    }
                }
            }
        }, 0.5F);
        this.model.getHat().visible = true;
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getItemInHandRenderer()));
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    protected void scale(CommandoServant entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    public ResourceLocation getTextureLocation(CommandoServant entity) {
        return TEXTURE;
    }
}
