package com.k1sak1.goetyawaken.client.model.illager;

import com.Polarice3.Goety.client.render.layer.HierarchicalArmor;
import com.google.common.collect.ImmutableList;
import com.k1sak1.goetyawaken.client.animation.CursechanterAnimations;
import com.k1sak1.goetyawaken.common.entities.ai.cursechanter.ICursechanter;
import com.k1sak1.goetyawaken.common.entities.ally.undead.BoundCursechanter;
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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;

public class CursechanterModel<T extends LivingEntity> extends HierarchicalModel<T>
        implements ArmedModel, HeadedModel, HierarchicalArmor {

    private final ModelPart root;
    private final ModelPart illager;
    private final ModelPart upperBody;
    private final ModelPart head;
    private final ModelPart hat;
    private final ModelPart body;
    private final ModelPart clothes;
    private final ModelPart cape;
    private final ModelPart arms;
    private final ModelPart right_arm;
    private final ModelPart left_arm;
    private final ModelPart right_leg;
    private final ModelPart left_leg;

    public CursechanterModel(ModelPart root) {
        this.root = root;
        this.illager = root.getChild("illager");
        this.upperBody = this.illager.getChild("upperBody");
        this.head = this.upperBody.getChild("head");
        this.hat = this.head.getChild("hat");
        this.body = this.upperBody.getChild("body");
        this.clothes = this.body.getChild("clothes");
        this.cape = this.upperBody.getChild("cape");
        this.arms = this.upperBody.getChild("arms");
        this.right_arm = this.upperBody.getChild("right_arm");
        this.left_arm = this.upperBody.getChild("left_arm");
        this.right_leg = this.illager.getChild("right_leg");
        this.left_leg = this.illager.getChild("left_leg");
    }

public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition illager = partdefinition.addOrReplaceChild("illager", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition left_leg = illager.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 85).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, -12.0F, 0.0F));

		PartDefinition right_leg = illager.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 85).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-2.0F, -12.0F, 0.0F));

		PartDefinition upperBody = illager.addOrReplaceChild("upperBody", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -12.4998F, -0.0128F, -0.0255F, 0.0F, 0.0F));

		PartDefinition head = upperBody.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 28).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -11.5006F, 0.0247F, 0.0452F, 0.0F, 0.0F));

		PartDefinition nose = head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(24, 28).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.0F, 0.0F));

		PartDefinition hat = head.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(62, 0).addBox(-6.0F, -8.0F, -5.0F, 10.0F, 8.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(72, 71).addBox(-6.0F, 0.0F, -5.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(1.0F, -6.0F, 0.0F));

		PartDefinition crown_band = head.addOrReplaceChild("crown_band", CubeListBuilder.create(), PartPose.offset(0.0F, -5.9996F, 0.0F));

		PartDefinition right_arm = upperBody.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(18, 85).mirror().addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-5.0F, -9.5F, 0.0F));

		PartDefinition right_item = right_arm.addOrReplaceChild("right_item", CubeListBuilder.create(), PartPose.offset(-1.0F, 9.9998F, -1.9872F));

		PartDefinition left_arm = upperBody.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(18, 85).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(5.0F, -9.5F, 0.0F));

		PartDefinition arms = upperBody.addOrReplaceChild("arms", CubeListBuilder.create().texOffs(54, 85).mirror().addBox(-8.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(54, 85).addBox(4.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(90, 85).addBox(-4.0F, 2.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -8.5F, -1.0F, -0.7854F, 0.0F, 0.0F));

		PartDefinition body = upperBody.addOrReplaceChild("body", CubeListBuilder.create().texOffs(34, 28).addBox(-4.0F, -24.0F, -3.0F, 8.0F, 12.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 12.5F, 0.0F));

		PartDefinition clothes = body.addOrReplaceChild("clothes", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -24.0F, -3.0F, 8.0F, 20.0F, 6.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cape = upperBody.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(29, 0).addBox(-5.5F, -0.5F, -0.5F, 11.0F, 23.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -10.7735F, 3.2717F, 0.0916F, 0.0F, 0.0F));

		PartDefinition collar = upperBody.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(46, 70).addBox(-5.0F, -3.0F, 2.0F, 10.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(102, 8).addBox(5.0F, -3.0F, 0.0F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(116, 8).addBox(-6.0F, -3.0F, 0.0F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -11.5002F, 0.0247F));

		PartDefinition book = illager.addOrReplaceChild("book", CubeListBuilder.create().texOffs(54, 48).addBox(-1.5F, -0.5F, -6.0F, 3.0F, 1.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.0F, -20.8927F, -6.5188F, 0.0F, 0.715F, 1.5708F));

		PartDefinition book_page_1 = book.addOrReplaceChild("book_page_1", CubeListBuilder.create().texOffs(85, 48).addBox(0.0F, -7.5F, -5.0F, 0.0F, 7.5F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -0.5F, 0.0F));

		PartDefinition book_left_cover = book.addOrReplaceChild("book_left_cover", CubeListBuilder.create().texOffs(0, 48).addBox(0.0F, -8.0F, -6.0F, 1.0F, 8.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(0.5F, -0.5F, 0.0F));

		PartDefinition book_left_pages = book_left_cover.addOrReplaceChild("book_left_pages", CubeListBuilder.create().texOffs(64, 28).addBox(-0.5F, -7.0F, -5.0F, 0.49F, 7.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition book_right_cover = book.addOrReplaceChild("book_right_cover", CubeListBuilder.create().texOffs(27, 48).addBox(-1.0F, -8.0F, -6.0F, 1.0F, 8.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.5F, -0.5F, 0.0F));

		PartDefinition book_right_pages = book_right_cover.addOrReplaceChild("book_right_pages", CubeListBuilder.create().texOffs(87, 28).addBox(0.01F, -7.0F, -5.0F, 0.49F, 7.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition book_page_2 = book.addOrReplaceChild("book_page_2", CubeListBuilder.create().texOffs(106, 48).addBox(0.0F, -7.5F, -5.0F, 0.0F, 7.5F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -0.5F, 0.0F));

		PartDefinition book_page_3 = book.addOrReplaceChild("book_page_3", CubeListBuilder.create().texOffs(0, 103).addBox(0.0F, -7.5F, -5.0F, 0.0F, 7.5F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -0.5F, 0.0F));

		PartDefinition book_page_4 = book.addOrReplaceChild("book_page_4", CubeListBuilder.create().texOffs(22, 103).addBox(0.0F, -7.5F, -5.0F, 0.0F, 7.5F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -0.5F, 0.0F));

		PartDefinition paper_origin = book.addOrReplaceChild("paper_origin", CubeListBuilder.create(), PartPose.offset(0.0F, -0.1073F, -2.4812F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        if (!entity.isDeadOrDying()) {
            this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
            this.head.xRot = headPitch * ((float) Math.PI / 180.0F);
        }
        if (this.riding) {
            this.right_leg.xRot = -1.4137167F;
            this.right_leg.yRot = 0.31415927F;
            this.right_leg.zRot = 0.07853982F;
            this.left_leg.xRot = -1.4137167F;
            this.left_leg.yRot = -0.31415927F;
            this.left_leg.zRot = -0.07853982F;
        } else if (entity instanceof BoundCursechanter) {
            this.animateWalk(CursechanterAnimations.walk_cape, limbSwing, limbSwingAmount, 2.5F, 20.0F);
        } else {
            this.animateWalk(CursechanterAnimations.walk, limbSwing, limbSwingAmount, 2.5F, 20.0F);
        }
        boolean showSideArms = entity instanceof ICursechanter cursechanter
                && (cursechanter.isCasting() || cursechanter.isCelebratingNow());
        if (entity instanceof ICursechanter cursechanter) {
            this.animate(cursechanter.getIdleAnimationState(), CursechanterAnimations.idle, ageInTicks);
            this.animate(cursechanter.getAttackAnimationState(), CursechanterAnimations.attack, ageInTicks);
            this.animate(cursechanter.getRangeAttackAnimationState(), CursechanterAnimations.range_attack,
                    ageInTicks);
            this.animate(cursechanter.getCelebrateAnimationState(), CursechanterAnimations.celebrate, ageInTicks);
            this.animate(cursechanter.getCastEnchantAnimationState(), CursechanterAnimations.cast_enchant,
                    ageInTicks);
            this.animate(cursechanter.getCastCurseAnimationState(), CursechanterAnimations.cast_curse, ageInTicks);
        }
        if (!showSideArms) {
            this.right_arm.xRot = -0.7854F;
            this.left_arm.xRot = -0.7854F;
        }
        this.arms.visible = !showSideArms;
        this.right_arm.visible = showSideArms;
        this.left_arm.visible = showSideArms;
        boolean chestArmor = entity.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ArmorItem;
        this.clothes.visible = !chestArmor;
        if (entity instanceof BoundCursechanter) {
            this.right_leg.visible = false;
            this.left_leg.visible = false;
        }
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
        this.illager.translateAndRotate(poseStack);
        this.upperBody.translateAndRotate(poseStack);
        if (arm == HumanoidArm.RIGHT) {
            this.right_arm.translateAndRotate(poseStack);
        } else {
            this.left_arm.translateAndRotate(poseStack);
        }
    }

    @Override
    public void translateToHead(ModelPart modelPart, PoseStack poseStack) {
        this.illager.translateAndRotate(poseStack);
        this.upperBody.translateAndRotate(poseStack);
        this.head.translateAndRotate(poseStack);
        modelPart.translateAndRotate(poseStack);
        poseStack.translate(-0.0625F, 0.0625F, 0.0F);
        poseStack.scale(1.05F, 1.05F, 1.05F);
    }

    @Override
    public void translateToChest(ModelPart modelPart, PoseStack poseStack) {
        this.illager.translateAndRotate(poseStack);
        this.upperBody.translateAndRotate(poseStack);
        modelPart.translateAndRotate(poseStack);
        poseStack.translate(0.0F, -1.5F, 0.0F);
        poseStack.scale(1.05F, 1.05F, 1.05F);
    }

    @Override
    public void translateToLeg(ModelPart modelPart, PoseStack poseStack) {
        this.illager.translateAndRotate(poseStack);
        modelPart.translateAndRotate(poseStack);
    }

    @Override
    public void translateToArms(ModelPart modelPart, PoseStack poseStack) {
        this.illager.translateAndRotate(poseStack);
        this.upperBody.translateAndRotate(poseStack);
        modelPart.translateAndRotate(poseStack);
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
        return ImmutableList.of(this.hat);
    }
}
