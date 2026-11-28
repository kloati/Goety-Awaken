package com.k1sak1.goetyawaken.client.model.ally.Integration;

import com.Polarice3.Goety.client.render.layer.HierarchicalArmor;
import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant.IllagerServantArmPose;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.animation.HunterServantAnimations;
import com.k1sak1.goetyawaken.common.entities.ally.Integration.HunterServant;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public class HunterServantModel<T extends HunterServant> extends HierarchicalModel<T>
        implements ArmedModel, HeadedModel, HierarchicalArmor {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(GoetyAwaken.MODID, "hunter_servant"), "main");

    private final ModelPart everything;
    private final ModelPart body;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart head;
    private final ModelPart root;

    public HunterServantModel(ModelPart root) {
        this.root = root;
        this.everything = root.getChild("everything");
        this.body = this.everything.getChild("body");
        this.leftLeg = this.everything.getChild("left_leg");
        this.rightLeg = this.everything.getChild("right_leg");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.head = this.body.getChild("head");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition everything = root.addOrReplaceChild("everything", CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        everything.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(49, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(2.0F, -12.0F, 0.0F));
        everything.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(44, 44).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(-2.0F, -12.0F, 0.0F));
        PartDefinition body = everything.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 18)
                        .addBox(-4.0F, -12.0F, -3.0F, 8.0F, 12.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(28, 13).addBox(-4.0F, -11.75F, -2.5F, 8.0F, 14.0F, 5.0F,
                                new CubeDeformation(0.75F)),
                PartPose.offset(0.0F, -12.0F, 0.0F));
        body.addOrReplaceChild("cape",
                CubeListBuilder.create().texOffs(28, 32).addBox(-4.5F, 0.0F, 0.0F, 9.0F, 15.0F, 1.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -12.0F, 3.0F, 0.1309F, 0.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 0).addBox(-1.0F, -3.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -12.0F, 0.0F));
        head.addOrReplaceChild("hat",
                CubeListBuilder.create().texOffs(65, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F,
                        new CubeDeformation(0.15F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("leftEye",
                CubeListBuilder.create().texOffs(6, 7).addBox(0.0F, -1.4604F, 0.74F, 1.0F, 1.0F, 0.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(1.0F, -2.5F, -4.75F));
        head.addOrReplaceChild("rightEye",
                CubeListBuilder.create().texOffs(6, 7).addBox(-1.0F, -1.4604F, 0.74F, 1.0F, 1.0F, 0.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(-1.0F, -2.5F, -4.75F));
        PartDefinition rightEyebrows = head.addOrReplaceChild("righteyebrows", CubeListBuilder.create(),
                PartPose.offset(-2.5F, -4.9604F, -3.5196F));
        rightEyebrows.addOrReplaceChild("righteyebrows_r1",
                CubeListBuilder.create().texOffs(39, 0).addBox(-1.5F, -1.0F, -0.5902F, 5.0F, 2.0F, 1.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, -0.0902F, 0.0F, (float) Math.PI, 0.0F));
        PartDefinition leftEyebrows = head.addOrReplaceChild("lefteyebrows", CubeListBuilder.create(),
                PartPose.offset(2.5F, -4.9604F, -3.5196F));
        leftEyebrows.addOrReplaceChild("lefteyebrows_r1",
                CubeListBuilder.create().texOffs(39, 0).mirror().addBox(-3.5F, -1.0F, -0.5902F, 5.0F, 2.0F, 1.0F,
                        new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(0.0F, 0.0F, -0.0902F, 0.0F, (float) Math.PI, 0.0F));
        PartDefinition leftArm = body.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(16, 44).mirror()
                        .addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(5.0F, -10.0F, 0.0F));
        leftArm.addOrReplaceChild("left_arm_r1",
                CubeListBuilder.create().texOffs(17, 18)
                        .addBox(5.0F, 2.25F, -2.5F, 2.0F, 0.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(48, 32).mirror()
                        .addBox(0.0F, -0.75F, -2.5F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(-1.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.1745F));
        leftArm.addOrReplaceChild("leftHand", CubeListBuilder.create(), PartPose.offset(1.0F, 9.5F, 0.0F));
        PartDefinition rightArm = body.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(0, 36).mirror()
                        .addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-5.0F, -10.0F, 0.0F));
        rightArm.addOrReplaceChild("right_arm_r1",
                CubeListBuilder.create().texOffs(19, 0)
                        .addBox(-7.0F, 2.25F, -3.0F, 2.0F, 0.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(24, 0).mirror()
                        .addBox(-5.0F, -0.75F, -3.0F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(1.0F, -2.0F, 0.5F, 0.0F, 0.0F, -0.1745F));
        rightArm.addOrReplaceChild("rightHand", CubeListBuilder.create(), PartPose.offset(-1.0F, 11.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
            float headPitch) {
        IllagerServantArmPose pose = entity.getArmPose();
        this.root.getAllParts().forEach(ModelPart::resetPose);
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
        } else if (entity.chargeAnimationState.isStarted()) {
            if (entity.getMainArm() == HumanoidArm.RIGHT) {
                this.animateWalk(HunterServantAnimations.HUNTER_RIGHT_WALK_ATTACK, limbSwing, limbSwingAmount, 1.0F,
                        1.5F);
            } else {
                this.animateWalk(HunterServantAnimations.HUNTER_LEFT_WALK_ATTACK, limbSwing, limbSwingAmount, 1.0F,
                        1.5F);
            }
        } else if (!entity.isSleeping()) {
            this.animateWalk(HunterServantAnimations.HUNTER_WALK, limbSwing, limbSwingAmount, 1.0F, 1.5F);
        }

        if (pose == IllagerServantArmPose.CROSSBOW_HOLD) {
            AnimationUtils.animateCrossbowHold(this.rightArm, this.leftArm, this.head, true);
        } else if (pose == IllagerServantArmPose.CROSSBOW_CHARGE) {
            animateCrossbowCharge(this.rightArm, this.leftArm, entity, true);
        } else if (entity.getMainArm() == HumanoidArm.RIGHT) {
            this.animate(entity.shootAnimationState, HunterServantAnimations.HUNTER_RIGHT_SHOT, ageInTicks);
            this.animate(entity.chargeAnimationState, HunterServantAnimations.HUNTER_RIGHT_ATTACK_RANGE_CHARGE,
                    ageInTicks);
            this.animate(entity.attackAnimationState, HunterServantAnimations.HUNTER_RIGHT_ATTACK_MELEE, ageInTicks,
                    1.5F);
            this.animate(entity.thrownAnimationState, HunterServantAnimations.HUNTER_LEFT_ATTACK_MELEE, ageInTicks);
        } else {
            this.animate(entity.shootAnimationState, HunterServantAnimations.HUNTER_LEFT_SHOT, ageInTicks);
            this.animate(entity.chargeAnimationState, HunterServantAnimations.HUNTER_LEFT_ATTACK_RANGE_CHARGE,
                    ageInTicks);
            this.animate(entity.attackAnimationState, HunterServantAnimations.HUNTER_LEFT_ATTACK_MELEE, ageInTicks,
                    1.5F);
            this.animate(entity.thrownAnimationState, HunterServantAnimations.HUNTER_RIGHT_ATTACK_MELEE, ageInTicks);
        }
    }

    public static void animateCrossbowCharge(ModelPart rightArm, ModelPart leftArm, HunterServant entity,
            boolean rightHanded) {
        ModelPart main = rightHanded ? rightArm : leftArm;
        ModelPart off = rightHanded ? leftArm : rightArm;
        main.yRot = rightHanded ? -0.8F : 0.8F;
        main.xRot = -0.97079635F;
        off.xRot = main.xRot;
        float useDuration = (float) entity.getUseItem().getUseDuration();
        float useTicks = Mth.clamp((float) entity.getTicksUsingItem(), 0.0F, useDuration);
        float progress = useTicks / useDuration;
        off.yRot = Mth.lerp(progress, 0.4F, 0.85F) * (float) (rightHanded ? 1 : -1);
        off.xRot = Mth.lerp(progress, off.xRot, (-(float) Math.PI / 2F));
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public ModelPart getHead() {
        return this.head;
    }

    @Override
    public void translateToHand(HumanoidArm arm, PoseStack poseStack) {
        this.everything.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        this.getArm(arm).translateAndRotate(poseStack);
    }

    private ModelPart getArm(HumanoidArm arm) {
        return arm == HumanoidArm.LEFT ? this.leftArm : this.rightArm;
    }

    @Override
    public void translateToHead(ModelPart modelPart, PoseStack poseStack) {
        this.everything.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        modelPart.translateAndRotate(poseStack);
        poseStack.translate(0.0F, -0.1F, 0.0F);
    }

    @Override
    public void translateToChest(ModelPart modelPart, PoseStack poseStack) {
        this.everything.translateAndRotate(poseStack);
        modelPart.translateAndRotate(poseStack);
        poseStack.translate(0.0F, -0.75F, 0.0F);
        poseStack.scale(1.05F, 1.05F, 1.05F);
    }

    @Override
    public void translateToLeg(ModelPart modelPart, PoseStack poseStack) {
        this.everything.translateAndRotate(poseStack);
        modelPart.translateAndRotate(poseStack);
    }

    @Override
    public void translateToArms(ModelPart modelPart, PoseStack poseStack) {
        this.everything.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        modelPart.translateAndRotate(poseStack);
    }

    @Override
    public Iterable<ModelPart> rightHandArmors() {
        return java.util.List.of(this.rightArm);
    }

    @Override
    public Iterable<ModelPart> leftHandArmors() {
        return java.util.List.of(this.leftArm);
    }

    @Override
    public Iterable<ModelPart> rightLegPartArmors() {
        return java.util.List.of(this.rightLeg);
    }

    @Override
    public Iterable<ModelPart> leftLegPartArmors() {
        return java.util.List.of(this.leftLeg);
    }

    @Override
    public Iterable<ModelPart> bodyPartArmors() {
        return java.util.List.of(this.body);
    }

    @Override
    public Iterable<ModelPart> headPartArmors() {
        return java.util.List.of(this.head);
    }
}
