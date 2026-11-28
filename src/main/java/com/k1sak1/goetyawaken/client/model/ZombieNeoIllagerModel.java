package com.k1sak1.goetyawaken.client.model;

import com.Polarice3.Goety.client.render.model.IllagerServantModel;
import com.k1sak1.goetyawaken.common.entities.ally.undead.zombie.ZombieNeoIllager;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.geom.ModelPart;

public class ZombieNeoIllagerModel extends IllagerServantModel<ZombieNeoIllager> {
    public ZombieNeoIllagerModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(ZombieNeoIllager entityIn, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        super.setupAnim(entityIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        this.arms.visible = false;
        AnimationUtils.animateZombieArms(this.LeftArm, this.RightArm, entityIn.isAggressive(), this.attackTime,
                ageInTicks);
    }

    @Override
    public void translateToHead(ModelPart modelPart, PoseStack poseStack) {
        if (this.young) {
            float f = 1.5F / 2.0F;
            poseStack.scale(f, f, f);
            poseStack.translate(0.0F, 1.0F, 0.0F);
        }
        super.translateToHead(modelPart, poseStack);
    }

    @Override
    public void translateToChest(ModelPart modelPart, PoseStack poseStack) {
        if (this.young) {
            float f = 1.0F / 2.0F;
            poseStack.scale(f, f, f);
            poseStack.translate(0.0F, 24.0F / 16.0F, 0.0F);
        }
        super.translateToChest(modelPart, poseStack);
    }

    @Override
    public void translateToLeg(ModelPart modelPart, PoseStack poseStack) {
        if (this.young) {
            float f = 1.0F / 2.0F;
            poseStack.scale(f, f, f);
            poseStack.translate(0.0F, 24.0F / 16.0F, 0.0F);
        }
        super.translateToLeg(modelPart, poseStack);
    }

    @Override
    public void translateToArms(ModelPart modelPart, PoseStack poseStack) {
        if (this.young) {
            float f = 1.0F / 2.0F;
            poseStack.scale(f, f, f);
            poseStack.translate(0.0F, 24.0F / 16.0F, 0.0F);
        }
        super.translateToArms(modelPart, poseStack);
    }
}