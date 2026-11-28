package com.k1sak1.goetyawaken.client.model.illager;

import com.Polarice3.Goety.client.render.layer.HierarchicalArmor;
import com.google.common.collect.ImmutableList;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.animation.FangMasterAnimations;
import com.k1sak1.goetyawaken.common.entities.ai.fangmaster.FangMasterSpell;
import com.k1sak1.goetyawaken.common.entities.ai.fangmaster.IFangMaster;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.animation.AnimationDefinition;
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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ArmorItem;

public class FangMasterModel<T extends Mob & IFangMaster> extends HierarchicalModel<T>
        implements ArmedModel, HeadedModel, HierarchicalArmor {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(GoetyAwaken.MODID, "fang_master"), "main");

    private final ModelPart root;
    private final ModelPart all;
    private final ModelPart body;
    private final ModelPart bone;
    private final ModelPart head;
    private final ModelPart right_arm;
    private final ModelPart left_arm;
    private final ModelPart arm;
    private final ModelPart bone2;
    private final ModelPart right_leg;
    private final ModelPart left_leg;
    private final boolean hideLegs;

    public FangMasterModel(ModelPart root) {
        this(root, false);
    }

    public FangMasterModel(ModelPart root, boolean hideLegs) {
        this.root = root;
        this.all = root.getChild("all");
        this.body = this.all.getChild("body");
        this.bone = this.body.getChild("bone");
        this.head = this.body.getChild("head");
        this.right_arm = this.body.getChild("right_arm");
        this.left_arm = this.body.getChild("left_arm");
        this.arm = this.body.getChild("arm");
        this.bone2 = this.body.getChild("bone2");
        this.right_leg = this.all.getChild("right_leg");
        this.left_leg = this.all.getChild("left_leg");
        this.hideLegs = hideLegs;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition all = partdefinition.addOrReplaceChild("all", CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition body = all.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(16, 20).addBox(-4.0F, -12.0F, -3.0F, 8.0F, 12.0F, 6.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -12.0F, 0.0F));

        PartDefinition bone = body.addOrReplaceChild("bone",
                CubeListBuilder.create().texOffs(0, 38).addBox(-4.0F, -24.0F, -3.0F, 8.0F, 23.0F, 6.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 12.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(24, 0)
                        .addBox(-1.0F, -3.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(32, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.51F))
                        .texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(41, 69).addBox(-1.0F, -8.0F, -4.8F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.3F)),
                PartPose.offset(0.0F, -12.0F, 0.0F));

        PartDefinition right_arm = body.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(39, 77)
                        .addBox(-4.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.6F))
                        .texOffs(40, 46).addBox(-4.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-4.0F, -12.0F, 0.0F));

        PartDefinition left_arm = body.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(39, 77).mirror()
                        .addBox(0.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.6F)).mirror(false)
                        .texOffs(40, 46).mirror().addBox(0.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F,
                                new CubeDeformation(0.0F))
                        .mirror(false),
                PartPose.offset(4.0F, -12.0F, 0.0F));

        PartDefinition arm = body.addOrReplaceChild("arm",
                CubeListBuilder.create().texOffs(44, 22)
                        .addBox(-8.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(44, 22).mirror().addBox(4.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F,
                                new CubeDeformation(0.0F))
                        .mirror(false)
                        .texOffs(39, 77).addBox(-8.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.6F))
                        .texOffs(39, 77).mirror().addBox(4.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F,
                                new CubeDeformation(0.6F))
                        .mirror(false)
                        .texOffs(40, 38).addBox(-4.0F, 4.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, -0.7854F, 0.0F, 0.0F));

        PartDefinition bone2 = body.addOrReplaceChild("bone2",
                CubeListBuilder.create().texOffs(0, 88).addBox(-5.0F, 0.0F, 0.0F, 10.0F, 23.0F, 1.0F,
                        new CubeDeformation(0.5F)),
                PartPose.offset(0.0F, -12.0F, 3.0F));

        PartDefinition right_leg = all.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(-2.0F, -12.0F, 0.0F));

        PartDefinition left_leg = all.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(0, 22).mirror()
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(2.0F, -12.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
            float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        this.animate(entity.fangMasterModelState(), FangMasterAnimations.模型, ageInTicks);
        if (entity.isCasting()) {
            this.animate(entity.fangMasterCastState(), definitionFor(entity.fangMasterActiveSpell()), ageInTicks);
        } else if (entity.fangMasterIsCelebrating()) {
            this.animate(entity.fangMasterCheerState(), FangMasterAnimations.欢呼, ageInTicks);
        } else {
            this.animate(entity.fangMasterIdleState(), FangMasterAnimations.空闲, ageInTicks);
        }
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);
        this.right_leg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount * 0.5F;
        this.left_leg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount * 0.5F;
        this.right_leg.visible = !this.hideLegs;
        this.left_leg.visible = !this.hideLegs;

        boolean armsOut = entity.isCasting() || entity.fangMasterIsCelebrating();
        if (!armsOut) {
            this.right_arm.xRot = -0.7854F;
            this.left_arm.xRot = -0.7854F;
        }
        this.right_arm.visible = armsOut;
        this.left_arm.visible = armsOut;
        this.arm.visible = !armsOut;
        this.bone.visible = !(entity.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ArmorItem);
    }

    private static AnimationDefinition definitionFor(FangMasterSpell spell) {
        return switch (spell) {
            case LINE, SWORD, TRIDENT, SHADOW_FANG -> FangMasterAnimations.尖牙1_发射飞剑;
            case RING, SOW, HARVEST, SQUARE, TRIANGLE, SPIKES -> FangMasterAnimations.尖牙2;
            case FLOWER, VORTEX, CONVERGE -> FangMasterAnimations.目标附近尖牙;
            case VEX -> FangMasterAnimations.召唤;
            case SERPENT -> FangMasterAnimations.召唤_尖牙;
            default -> FangMasterAnimations.空闲;
        };
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer buffer, int packedLight,
            int packedOverlay, float red, float green, float blue, float alpha) {
        this.all.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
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
    public void translateToHead(ModelPart part, PoseStack poseStack) {
        this.all.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        part.translateAndRotate(poseStack);
    }

    @Override
    public void translateToChest(ModelPart part, PoseStack poseStack) {
        this.all.translateAndRotate(poseStack);
        part.translateAndRotate(poseStack);
        poseStack.translate(0.0F, -12.0F / 16.0F, 0.0F);
        poseStack.scale(1.05F, 1.05F, 1.05F);
    }

    @Override
    public void translateToLeg(ModelPart part, PoseStack poseStack) {
        this.all.translateAndRotate(poseStack);
        part.translateAndRotate(poseStack);
    }

    @Override
    public void translateToArms(ModelPart part, PoseStack poseStack) {
        this.all.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        part.translateAndRotate(poseStack);
        poseStack.translate((part == this.left_arm ? 1.0F : -1.0F) / 16.0F, 2.0F / 16.0F, 0.0F);
        poseStack.scale(1.05F, 1.05F, 1.05F);
    }

    @Override
    public Iterable<ModelPart> rightHandArmors() {
        return ImmutableList.of(this.right_arm);
    }

    @Override
    public Iterable<ModelPart> leftHandArmors() {
        return ImmutableList.of(this.left_arm);
    }

    @Override
    public Iterable<ModelPart> rightLegPartArmors() {
        return ImmutableList.of(this.right_leg);
    }

    @Override
    public Iterable<ModelPart> leftLegPartArmors() {
        return ImmutableList.of(this.left_leg);
    }

    @Override
    public Iterable<ModelPart> bodyPartArmors() {
        return ImmutableList.of(this.body);
    }

    @Override
    public Iterable<ModelPart> headPartArmors() {
        return ImmutableList.of(this.head);
    }

    @Override
    public void translateToHand(HumanoidArm arm, PoseStack poseStack) {
        this.all.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        if (arm == HumanoidArm.RIGHT) {
            this.right_arm.translateAndRotate(poseStack);
        } else {
            this.left_arm.translateAndRotate(poseStack);
        }
    }
}
