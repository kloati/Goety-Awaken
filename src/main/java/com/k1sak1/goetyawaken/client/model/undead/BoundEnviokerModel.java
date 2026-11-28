package com.k1sak1.goetyawaken.client.model.undead;

import com.Polarice3.Goety.client.render.layer.HierarchicalArmor;
import com.Polarice3.Goety.common.entities.ally.undead.bound.AbstractBoundIllager;
import com.Polarice3.Goety.utils.MathHelper;
import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ArmorItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BoundEnviokerModel<T extends AbstractBoundIllager> extends HierarchicalModel<T>
        implements ArmedModel, HeadedModel, HierarchicalArmor {
    public final ModelPart root;
    public final ModelPart body;
    public final ModelPart clothes;
    public final ModelPart head;
    public final ModelPart hat;
    public final ModelPart arms;
    public final ModelPart RightArm;
    public final ModelPart LeftArm;
    public final ModelPart RightLeg;
    public final ModelPart LeftLeg;

    public BoundEnviokerModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.hat = this.head.getChild("hat");
        this.body = root.getChild("body");
        this.clothes = this.body.getChild("clothes");
        this.arms = root.getChild("arms");
        this.RightArm = root.getChild("right_arm");
        this.LeftArm = root.getChild("left_arm");
        this.LeftLeg = root.getChild("left_leg");
        this.RightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition partdefinition1 = partdefinition.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        partdefinition1.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(24, 0)
                .addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -2.0F, 0.0F));
        partdefinition1.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0)
                .addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.5F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition partdefinition2 = partdefinition.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(40, 46)
                        .addBox(-3.05F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(1, 83).addBox(-5.0F, -0.25F, -3.0F, 6.0F, 2.0F, 6.0F,
                                new CubeDeformation(0.0F))
                        .texOffs(1, 75).addBox(-5.0F, -2.25F, -3.0F, 6.0F, 2.0F, 6.0F,
                                new CubeDeformation(0.0F))
                        .texOffs(39, 62).addBox(-4.5F, -1.5F, -2.5F, 4.0F, 7.0F, 5.0F,
                                new CubeDeformation(0.0F)),
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 22).mirror()
                .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(2.0F, 12.0F, 0.0F));
        PartDefinition partdefinition3 = partdefinition.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(40, 46).mirror()
                        .addBox(-0.95F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                        .mirror(false)
                        .texOffs(1, 75).mirror().addBox(-1.0F, -2.25F, -3.0F, 6.0F, 2.0F, 6.0F,
                                new CubeDeformation(0.0F))
                        .mirror(false)
                        .texOffs(1, 83).mirror().addBox(-1.0F, -0.25F, -3.0F, 6.0F, 2.0F, 6.0F,
                                new CubeDeformation(0.0F))
                        .mirror(false)
                        .texOffs(39, 62).mirror().addBox(0.5F, -1.5F, -2.5F, 4.0F, 7.0F, 5.0F,
                                new CubeDeformation(0.0F))
                        .mirror(false),
                PartPose.offset(5.0F, 2.0F, 0.0F));
        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 22)
                .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-2.0F, 12.0F, 0.0F));
        partdefinition.addOrReplaceChild("arms", CubeListBuilder.create().texOffs(44, 22)
                .addBox(-8.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(1, 83).addBox(-10.05F, -0.25F, -3.0F, 6.0F, 2.0F, 6.0F,
                        new CubeDeformation(0.0F))
                .texOffs(1, 83).mirror().addBox(4.05F, -0.25F, -3.0F, 6.0F, 2.0F, 6.0F,
                        new CubeDeformation(0.0F))
                .mirror(false)
                .texOffs(39, 62).addBox(-9.5F, -1.5F, -2.5F, 4.0F, 7.0F, 5.0F,
                        new CubeDeformation(0.0F))
                .texOffs(39, 62).mirror().addBox(5.5F, -1.5F, -2.5F, 4.0F, 7.0F, 5.0F,
                        new CubeDeformation(0.0F))
                .mirror(false)
                .texOffs(44, 22).mirror().addBox(4.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F,
                        new CubeDeformation(0.0F))
                .mirror(false)
                .texOffs(1, 75).addBox(-10.05F, -2.25F, -3.0F, 6.0F, 2.0F, 6.0F,
                        new CubeDeformation(0.0F))
                .texOffs(1, 75).mirror().addBox(4.05F, -2.25F, -3.0F, 6.0F, 2.0F, 6.0F,
                        new CubeDeformation(0.0F))
                .mirror(false)
                .texOffs(40, 38).addBox(-4.0F, 2.0F, -2.0F, 8.0F, 4.0F, 4.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 3.0F, -1.0F, -0.75F, 0.0F, 0.0F));
        PartDefinition partdefinition4 = partdefinition.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(16, 20).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        partdefinition4.addOrReplaceChild("clothes", CubeListBuilder.create().texOffs(0, 92)
                .addBox(-4.0F, -10.5F, -3.0F, 8.0F, 21.0F, 6.0F, new CubeDeformation(0.5F))
                .texOffs(0, 38).addBox(-4.0F, -10.5F, -3.0F, 8.0F, 21.0F, 6.0F,
                        new CubeDeformation(0.25F)),
                PartPose.offset(0.0F, 10.5F, 0.0F));
        return LayerDefinition.create(meshdefinition, 64, 128);
    }

    @Override
    public void setupAnim(T entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
            float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        float f4 = Math.min(limbSwingAmount / 0.3F, 1.0F);
        this.body.xRot = f4 * MathHelper.modelDegrees(40.0F);
        this.body.xRot += Mth.cos(ageInTicks * 0.09F) * 0.1F + 0.1F;
        if (this.riding) {
            this.RightArm.xRot = (-(float) Math.PI / 5F);
            this.RightArm.yRot = 0.0F;
            this.RightArm.zRot = 0.0F;
            this.LeftArm.xRot = (-(float) Math.PI / 5F);
            this.LeftArm.yRot = 0.0F;
            this.LeftArm.zRot = 0.0F;
            this.RightLeg.xRot = -1.4137167F;
            this.RightLeg.yRot = ((float) Math.PI / 10F);
            this.RightLeg.zRot = 0.07853982F;
            this.LeftLeg.xRot = -1.4137167F;
            this.LeftLeg.yRot = (-(float) Math.PI / 10F);
            this.LeftLeg.zRot = -0.07853982F;
        } else {
            this.RightArm.xRot = Mth.cos(limbSwing * 0.6662F + 3.1415927F) * 2.0F * limbSwingAmount * 0.5F;
            this.RightArm.yRot = 0.0F;
            this.RightArm.zRot = 0.0F;
            this.LeftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
            this.LeftArm.yRot = 0.0F;
            this.LeftArm.zRot = 0.0F;
            this.RightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount * 0.5F;
            this.RightLeg.yRot = 0.0F;
            this.RightLeg.zRot = 0.0F;
            this.LeftLeg.xRot = Mth.cos(limbSwing * 0.6662F + 3.1415927F) * 1.4F * limbSwingAmount * 0.5F;
            this.LeftLeg.yRot = 0.0F;
            this.LeftLeg.zRot = 0.0F;
        }
        AbstractBoundIllager.BoundArmPose boundArmPose = entityIn.getArmPose();
        if (boundArmPose == AbstractBoundIllager.BoundArmPose.ATTACKING) {
            if (entityIn.getMainHandItem().isEmpty()) {
                AnimationUtils.animateZombieArms(this.LeftArm, this.RightArm, true, this.attackTime, ageInTicks);
            } else {
                AnimationUtils.swingWeaponDown(this.RightArm, this.LeftArm, entityIn, this.attackTime, ageInTicks);
            }
        } else if (boundArmPose == AbstractBoundIllager.BoundArmPose.SPELLCASTING) {
            this.RightArm.z = 0.0F;
            this.RightArm.x = -5.0F;
            this.LeftArm.z = 0.0F;
            this.LeftArm.x = 5.0F;
            this.RightArm.xRot = Mth.cos(ageInTicks * 0.6662F) * 0.25F;
            this.LeftArm.xRot = Mth.cos(ageInTicks * 0.6662F) * 0.25F;
            this.RightArm.zRot = 2.3561945F;
            this.LeftArm.zRot = -2.3561945F;
            this.RightArm.yRot = 0.0F;
            this.LeftArm.yRot = 0.0F;
        } else if (boundArmPose == AbstractBoundIllager.BoundArmPose.BOW_AND_ARROW) {
            this.RightArm.yRot = -0.1F + this.head.yRot;
            this.RightArm.xRot = -1.5707964F + this.head.xRot;
            this.LeftArm.xRot = -0.9424779F + this.head.xRot;
            this.LeftArm.yRot = this.head.yRot - 0.4F;
            this.LeftArm.zRot = 1.5707964F;
        } else if (boundArmPose == AbstractBoundIllager.BoundArmPose.CROSSBOW_HOLD) {
            AnimationUtils.animateCrossbowHold(this.RightArm, this.LeftArm, this.head, true);
        } else if (boundArmPose == AbstractBoundIllager.BoundArmPose.CROSSBOW_CHARGE) {
            AnimationUtils.animateCrossbowCharge(this.RightArm, this.LeftArm, entityIn, true);
        } else if (boundArmPose == AbstractBoundIllager.BoundArmPose.CELEBRATING) {
            this.RightArm.z = 0.0F;
            this.RightArm.x = -5.0F;
            this.RightArm.xRot = Mth.cos(ageInTicks * 0.6662F) * 0.05F;
            this.RightArm.zRot = 2.3561945F;
            this.RightArm.yRot = 0.0F;
            this.LeftArm.z = 0.0F;
            this.LeftArm.x = 5.0F;
            this.LeftArm.xRot = Mth.cos(ageInTicks * 0.6662F) * 0.05F;
            this.LeftArm.zRot = -2.3561945F;
            this.LeftArm.yRot = 0.0F;
        } else if (boundArmPose == AbstractBoundIllager.BoundArmPose.CROSSED && this.arms.visible) {
            this.RightArm.xRot = -0.75F;
            this.RightArm.zRot = 0.0F;
            this.RightArm.yRot = 0.0F;
            this.LeftArm.xRot = -0.75F;
            this.LeftArm.zRot = 0.0F;
            this.LeftArm.yRot = 0.0F;
        }
        boolean flag = boundArmPose == AbstractBoundIllager.BoundArmPose.CROSSED;
        this.arms.visible = flag;
        this.LeftArm.visible = !flag;
        this.RightArm.visible = !flag;
        boolean flag2 = entityIn.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ArmorItem
                || entityIn.getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof ArmorItem;
        this.clothes.visible = !flag2;
        this.RightLeg.visible = false;
        this.LeftLeg.visible = false;
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void translateToHand(HumanoidArm arm, PoseStack poseStack) {
        this.getArm(arm).translateAndRotate(poseStack);
    }

    @Override
    public void translateToHead(ModelPart modelPart, PoseStack poseStack) {
        modelPart.translateAndRotate(poseStack);
    }

    @Override
    public void translateToChest(ModelPart modelPart, PoseStack poseStack) {
        modelPart.translateAndRotate(poseStack);
        poseStack.scale(1.05F, 1.05F, 1.05F);
    }

    @Override
    public void translateToLeg(ModelPart modelPart, PoseStack poseStack) {
        modelPart.translateAndRotate(poseStack);
    }

    @Override
    public void translateToArms(ModelPart modelPart, PoseStack poseStack) {
        modelPart.translateAndRotate(poseStack);
        poseStack.scale(1.05F, 1.05F, 1.05F);
    }

    private ModelPart getArm(HumanoidArm p_102923_) {
        return p_102923_ == HumanoidArm.LEFT ? this.LeftArm : this.RightArm;
    }

    public ModelPart getHead() {
        return this.head;
    }

    public Iterable<ModelPart> rightHandArmors() {
        return ImmutableList.of(this.RightArm);
    }

    public Iterable<ModelPart> leftHandArmors() {
        return ImmutableList.of(this.LeftArm);
    }

    public Iterable<ModelPart> rightLegPartArmors() {
        return ImmutableList.of(this.RightLeg);
    }

    public Iterable<ModelPart> leftLegPartArmors() {
        return ImmutableList.of(this.LeftLeg);
    }

    public Iterable<ModelPart> bodyPartArmors() {
        return ImmutableList.of(this.body);
    }

    public Iterable<ModelPart> headPartArmors() {
        return ImmutableList.of(this.head);
    }
}
