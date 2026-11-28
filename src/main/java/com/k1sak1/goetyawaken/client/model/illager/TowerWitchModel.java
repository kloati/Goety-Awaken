package com.k1sak1.goetyawaken.client.model.illager;

import com.Polarice3.Goety.client.render.layer.HierarchicalArmor;
import com.google.common.collect.ImmutableList;
import com.k1sak1.goetyawaken.client.animation.TowerWitchAnimations;
import com.k1sak1.goetyawaken.common.entities.ai.towerwitch.ITowerWitch;
import com.k1sak1.goetyawaken.common.entities.ai.towerwitch.TowerWitchCaster;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.ArmedModel;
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
import net.minecraft.world.entity.Mob;

public class TowerWitchModel<T extends Mob> extends HierarchicalModel<T>
        implements ArmedModel, HierarchicalArmor {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation("goetyawaken", "tower_witch_miniboss"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head_and_body;
    private final ModelPart Head;
    private final ModelPart headcape;
    private final ModelPart hat;
    private final ModelPart hat2;
    private final ModelPart hat3;
    private final ModelPart hat4;
    private final ModelPart nose;
    private final ModelPart cape;
    private final ModelPart arms;
    private final ModelPart poison;
    private final ModelPart leg0;
    private final ModelPart leg1;
    protected boolean holdingItem;

    public TowerWitchModel(ModelPart root) {
        super();
        this.root = root;
        this.body = root.getChild("body");
        this.head_and_body = this.body.getChild("head_and_body");
        this.Head = this.head_and_body.getChild("Head");
        this.headcape = this.Head.getChild("headcape");
        this.hat = this.Head.getChild("hat");
        this.hat2 = this.hat.getChild("hat2");
        this.hat3 = this.hat2.getChild("hat3");
        this.hat4 = this.hat3.getChild("hat4");
        this.nose = this.Head.getChild("nose");
        this.cape = this.head_and_body.getChild("cape");
        this.arms = this.head_and_body.getChild("arms");
        this.poison = this.arms.getChild("poison");
        this.leg0 = this.body.getChild("leg0");
        this.leg1 = this.body.getChild("leg1");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition head_and_body = body.addOrReplaceChild("head_and_body", CubeListBuilder.create()
                .texOffs(16, 20).addBox(-4.0F, -12.0F, -3.0F, 8.0F, 12.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(0, 38).addBox(-4.0F, -12.0F, -3.0F, 8.0F, 20.0F, 6.0F, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.2007F, 0.0F, 0.0F));

        PartDefinition Head = head_and_body.addOrReplaceChild("Head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -12.0F, -1.0F, 0.1745F, 0.0F, 0.0F));

        PartDefinition headcape = Head.addOrReplaceChild("headcape", CubeListBuilder.create()
                .texOffs(0, 98).addBox(-4.5F, -0.5F, -9.5F, 9.0F, 11.0F, 9.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -10.0F, 5.0F));

        headcape.addOrReplaceChild("headcape_r1", CubeListBuilder.create()
                .texOffs(27, 99).addBox(-4.5F, 0.0F, 0.0F, 9.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -0.5F, -0.5F, -0.829F, 0.0F, 0.0F));

        PartDefinition hat = Head.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(16, 76).addBox(-6.0F, -3.0187F, -6.0F, 12.0F, 2.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(16, 63).addBox(-6.0F, -1.0187F, -6.0F, 12.0F, 1.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(16, 63).addBox(-6.0F, -0.0187F, -6.0F, 12.0F, 1.0F, 12.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -8.0313F, 0.0F));

        PartDefinition hat2 = hat.addOrReplaceChild("hat2", CubeListBuilder.create()
                .texOffs(0, 76).addBox(-5.0F, -7.0F, -5.0F, 7.0F, 4.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offset(1.75F, 0.0313F, 2.0F));

        PartDefinition hat3 = hat2.addOrReplaceChild("hat3", CubeListBuilder.create()
                .texOffs(0, 87).addBox(-3.25F, -8.0F, -3.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -3.0F, 0.0F));

        hat3.addOrReplaceChild("hat4", CubeListBuilder.create()
                .texOffs(0, 95).addBox(-1.5F, -7.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -3.0F, 0.0F));

        Head.addOrReplaceChild("nose", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0).addBox(0.0F, 1.0F, -6.9F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offset(0.0F, -2.0F, 0.0F));

        PartDefinition cape = head_and_body.addOrReplaceChild("cape", CubeListBuilder.create(),
                PartPose.offset(0.0F, -12.0F, 4.0F));

        cape.addOrReplaceChild("cape_r1", CubeListBuilder.create()
                .texOffs(36, 107).addBox(-6.0F, 0.0F, -0.1F, 12.0F, 20.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.9671F, 0.0F, 3.1416F));

        PartDefinition arms = head_and_body.addOrReplaceChild("arms", CubeListBuilder.create()
                .texOffs(44, 22).addBox(-8.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(43, 46).addBox(-8.4F, -2.5F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.5F))
                .texOffs(44, 22).mirror().addBox(4.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F))
                .mirror(false)
                .texOffs(43, 46).mirror().addBox(4.4F, -2.5F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.5F))
                .mirror(false)
                .texOffs(40, 38).addBox(-4.0F, 2.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -9.0F, -1.0F, -0.7854F, 0.0F, 0.0F));

        arms.addOrReplaceChild("poison", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 9.6F, 2.0F, 0.7854F, 0.0F, 0.0F));

        body.addOrReplaceChild("leg0", CubeListBuilder.create()
                .texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-2.0F, 12.0F, 1.0F));

        body.addOrReplaceChild("leg1", CubeListBuilder.create()
                .texOffs(0, 22).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .mirror(false),
                PartPose.offset(2.0F, 12.0F, 1.0F));

        return LayerDefinition.create(meshdefinition, 100, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
            float headPitch) {
        ITowerWitch witch = (ITowerWitch) entity;
        int anim = witch.towerWitchAnim();
        this.root().getAllParts().forEach(ModelPart::resetPose);
        if (anim == TowerWitchCaster.ANIM_WALK) {
            float amount = Math.max(limbSwingAmount, 0.2F);
            this.animateWalk(TowerWitchAnimations.WALK, limbSwing, amount, 1.2F, 2.0F);
        } else {
            this.animate(witch.towerWitchState(anim), definition(anim), ageInTicks, 1.0F);
        }
        this.Head.yRot += netHeadYaw * ((float) Math.PI / 180F);
        this.Head.xRot += headPitch * ((float) Math.PI / 180F);
        float f1 = 0.01F * (float) (entity.getId() % 10);
        this.nose.xRot += Mth.sin((float) entity.tickCount * f1) * 4.5F * ((float) Math.PI / 180F);
        this.nose.zRot = Mth.cos((float) entity.tickCount * f1) * 2.5F * ((float) Math.PI / 180F);
        if (this.holdingItem) {
            this.nose.xRot -= 0.9F;
        }
    }

    private static AnimationDefinition definition(int anim) {
        return switch (anim) {
            case TowerWitchCaster.ANIM_IDLE2 -> TowerWitchAnimations.IDLE2;
            case TowerWitchCaster.ANIM_THROW -> TowerWitchAnimations.THROW;
            case TowerWitchCaster.ANIM_THROW_GIANT -> TowerWitchAnimations.THROW_GIANT;
            case TowerWitchCaster.ANIM_DRINK -> TowerWitchAnimations.DRINK;
            case TowerWitchCaster.ANIM_SUMMON -> TowerWitchAnimations.SUMMON;
            default -> TowerWitchAnimations.IDLE;
        };
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight,
            int packedOverlay, float red, float green, float blue, float alpha) {
        this.body.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    public ModelPart getNose() {
        return this.nose;
    }

    public ModelPart getHead() {
        return this.Head;
    }

    public ModelPart getPoison() {
        return this.poison;
    }

    public void setHoldingItem(boolean holding) {
        this.holdingItem = holding;
    }

    public void translateToBottle(PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        this.head_and_body.translateAndRotate(poseStack);
        this.arms.translateAndRotate(poseStack);
        this.poison.translateAndRotate(poseStack);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void translateToHead(ModelPart part, PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        this.head_and_body.translateAndRotate(poseStack);
        this.Head.translateAndRotate(poseStack);
        part.translateAndRotate(poseStack);
    }

    @Override
    public void translateToChest(ModelPart part, PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        this.head_and_body.translateAndRotate(poseStack);
        part.translateAndRotate(poseStack);
    }

    @Override
    public void translateToLeg(ModelPart part, PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        part.translateAndRotate(poseStack);
    }

    @Override
    public void translateToArms(ModelPart part, PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        this.head_and_body.translateAndRotate(poseStack);
        this.arms.translateAndRotate(poseStack);
        part.translateAndRotate(poseStack);
    }

    @Override
    public void translateToHand(HumanoidArm arm, PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        this.head_and_body.translateAndRotate(poseStack);
        this.arms.translateAndRotate(poseStack);
    }

    @Override
    public Iterable<ModelPart> rightHandArmors() {
        return ImmutableList.of();
    }

    @Override
    public Iterable<ModelPart> leftHandArmors() {
        return ImmutableList.of();
    }

    @Override
    public Iterable<ModelPart> rightLegPartArmors() {
        return ImmutableList.of(this.leg0);
    }

    @Override
    public Iterable<ModelPart> leftLegPartArmors() {
        return ImmutableList.of(this.leg1);
    }

    @Override
    public Iterable<ModelPart> bodyPartArmors() {
        return ImmutableList.of(this.body);
    }

    @Override
    public Iterable<ModelPart> headPartArmors() {
        return ImmutableList.of(this.Head);
    }
}
