package com.k1sak1.goetyawaken.client.model.illager;

import com.Polarice3.Goety.client.render.layer.HierarchicalArmor;
import com.google.common.collect.ImmutableList;
import com.k1sak1.goetyawaken.client.animation.AnglerServantAnimations;
import com.k1sak1.goetyawaken.common.entities.ally.illager.AnglerServant;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ArmorItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AnglerServantModel<T extends AnglerServant> extends HierarchicalModel<T>
        implements HierarchicalArmor, ArmedModel, HeadedModel {
    private final ModelPart root;
    private final ModelPart upperBody;
    private final ModelPart head;
    private final ModelPart hat;
    private final ModelPart nose;
    private final ModelPart body;
    private final ModelPart jacket;
    private final ModelPart arms;
    private final ModelPart hold;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart rightArmArmor;
    private final ModelPart leftArmArmor;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public AnglerServantModel(ModelPart root) {
        this.root = root;
        this.upperBody = root.getChild("upper_body");
        this.head = this.upperBody.getChild("head");
        this.hat = this.head.getChild("hat");
        this.nose = this.head.getChild("nose");
        this.body = this.upperBody.getChild("body");
        this.jacket = this.body.getChild("jacket");
        this.arms = this.upperBody.getChild("arms");
        this.hold = this.arms.getChild("hold");
        this.rightArmArmor = this.arms.getChild("right_arm_armor");
        this.leftArmArmor = this.arms.getChild("left_arm_armor");
        this.leftArm = this.upperBody.getChild("left_arm");
        this.rightArm = this.upperBody.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition upperBody = partdefinition.addOrReplaceChild("upper_body", CubeListBuilder.create(),
                PartPose.offset(0.0F, 12.0F, 0.0F));

        PartDefinition head = upperBody.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -12.0F, 0.0F));

        PartDefinition hat = head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        hat.addOrReplaceChild("headwear2",
                CubeListBuilder.create().texOffs(30, 47).addBox(-8.0F, -8.0F, -6.0F, 16.0F, 16.0F, 1.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, -1.5708F, 0.0F, 0.0F));

        hat.addOrReplaceChild("headwear",
                CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F,
                        new CubeDeformation(0.51F)),
                PartPose.offset(0.0F, -24.0F, 0.0F));

        head.addOrReplaceChild("nose",
                CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -2.0F, 0.0F));

        PartDefinition body = upperBody.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(16, 20).addBox(-4.0F, 0.6404F, -3.1005F, 8.0F, 12.0F, 6.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -12.6404F, 0.1005F));

        body.addOrReplaceChild("jacket",
                CubeListBuilder.create().texOffs(0, 38).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 20.0F, 6.0F,
                        new CubeDeformation(0.5F)),
                PartPose.ZERO);

        PartDefinition arms = upperBody.addOrReplaceChild("arms",
                CubeListBuilder.create().texOffs(0, 66)
                        .addBox(-4.0F, 2.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(40, 34)
                        .addBox(-8.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(40, 34).mirror()
                        .addBox(4.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(0.0F, -9.6904F, -0.9495F, -0.7505F, 0.0F, 0.0F));

        arms.addOrReplaceChild("hold", CubeListBuilder.create(), PartPose.offset(0.0F, 6.0F, -1.0F));
        arms.addOrReplaceChild("right_arm_armor", CubeListBuilder.create(), PartPose.offset(-5.0F, 0.0F, 0.0F));
        arms.addOrReplaceChild("left_arm_armor", CubeListBuilder.create(), PartPose.offset(5.0F, 0.0F, 0.0F));

        upperBody.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(44, 18).mirror()
                        .addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(5.0F, -10.6404F, 0.1005F));

        upperBody.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(44, 18).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(-5.0F, -10.6404F, 0.1005F));

        partdefinition.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(0, 22).mirror()
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(2.0F, 12.0F, 0.0F));

        partdefinition.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(-2.0F, 12.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
            float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        if (this.riding) {
            this.rightArm.xRot = (-(float) Math.PI / 5F);
            this.rightArm.yRot = 0.0F;
            this.rightArm.zRot = 0.0F;
            this.leftArm.xRot = (-(float) Math.PI / 5F);
            this.leftArm.yRot = 0.0F;
            this.leftArm.zRot = 0.0F;
            this.rightLeg.xRot = -1.4137167F;
            this.rightLeg.yRot = ((float) Math.PI / 10F);
            this.rightLeg.zRot = 0.07853982F;
            this.leftLeg.xRot = -1.4137167F;
            this.leftLeg.yRot = (-(float) Math.PI / 10F);
            this.leftLeg.zRot = -0.07853982F;
        } else {
            this.rightArm.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 2.0F * limbSwingAmount * 0.5F;
            this.rightArm.yRot = 0.0F;
            this.rightArm.zRot = 0.0F;
            this.leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
            this.leftArm.yRot = 0.0F;
            this.leftArm.zRot = 0.0F;
            this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount * 0.5F;
            this.rightLeg.yRot = 0.0F;
            this.rightLeg.zRot = 0.0F;
            this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount * 0.5F;
            this.leftLeg.yRot = 0.0F;
            this.leftLeg.zRot = 0.0F;
        }
        this.nose.setPos(0.0F, -2.0F, 0.0F);
        float f = 0.01F * (float) (entity.getId() % 10);
        this.nose.xRot = Mth.sin((float) entity.tickCount * f) * 4.5F * ((float) Math.PI / 180F);
        this.nose.yRot = 0.0F;
        this.nose.zRot = Mth.cos((float) entity.tickCount * f) * 2.5F * ((float) Math.PI / 180F);
        this.arms.visible = true;
        this.leftArm.visible = false;
        this.rightArm.visible = false;
        this.hat.visible = !(entity.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof ArmorItem);
        this.jacket.visible = !(entity.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ArmorItem);
        this.animate(entity.castAnimationState, AnglerServantAnimations.CAST, ageInTicks);
    }

    public float getArmsXRot() {
        return this.arms.xRot;
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public ModelPart getHead() {
        return this.head;
    }

    public ModelPart getNose() {
        return this.nose;
    }

    @Override
    public void translateToHand(HumanoidArm arm, PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.upperBody.translateAndRotate(poseStack);
        this.arms.translateAndRotate(poseStack);
        this.hold.translateAndRotate(poseStack);
    }

    @Override
    public void translateToHead(ModelPart part, PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.upperBody.translateAndRotate(poseStack);
        part.translateAndRotate(poseStack);
    }

    @Override
    public void translateToChest(ModelPart part, PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.upperBody.translateAndRotate(poseStack);
        part.translateAndRotate(poseStack);
    }

    @Override
    public void translateToLeg(ModelPart part, PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        part.translateAndRotate(poseStack);
    }

    @Override
    public void translateToArms(ModelPart part, PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.upperBody.translateAndRotate(poseStack);
        this.arms.translateAndRotate(poseStack);
        part.translateAndRotate(poseStack);
    }

    @Override
    public Iterable<ModelPart> rightHandArmors() {
        return ImmutableList.of(this.rightArmArmor);
    }

    @Override
    public Iterable<ModelPart> leftHandArmors() {
        return ImmutableList.of(this.leftArmArmor);
    }

    @Override
    public Iterable<ModelPart> rightLegPartArmors() {
        return ImmutableList.of(this.rightLeg);
    }

    @Override
    public Iterable<ModelPart> leftLegPartArmors() {
        return ImmutableList.of(this.leftLeg);
    }

    @Override
    public Iterable<ModelPart> bodyPartArmors() {
        return ImmutableList.of(this.body);
    }

    @Override
    public Iterable<ModelPart> headPartArmors() {
        return ImmutableList.of(this.head);
    }
}
