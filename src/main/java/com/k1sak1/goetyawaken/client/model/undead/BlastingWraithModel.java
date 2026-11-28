package com.k1sak1.goetyawaken.client.model.undead;

import com.k1sak1.goetyawaken.client.animation.undead.BlastingWraithAnimation;
import com.k1sak1.goetyawaken.common.entities.neutral.BlastingWraith;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

public class BlastingWraithModel<T extends LivingEntity> extends HierarchicalModel<T> {
        private final ModelPart root;
        private final ModelPart all;
        private final ModelPart Ghost;
        private final ModelPart head;
        private final ModelPart hat;
        private final ModelPart hat_r1;
        private final ModelPart right_arm;
        private final ModelPart right_bone;
        private final ModelPart right_robe;
        private final ModelPart left_arm;
        private final ModelPart left_bone;
        private final ModelPart left_robe;
        private final ModelPart body;
        private final ModelPart robe;
        private final ModelPart spine;
        private final ModelPart ribs;
        private T entity;

        public BlastingWraithModel(ModelPart root) {
                super(RenderType::entityTranslucent);
                this.root = root;
                this.all = root.getChild("all");
                this.Ghost = this.all.getChild("Ghost");
                this.head = this.Ghost.getChild("head");
                this.hat = this.head.getChild("hat");
                this.hat_r1 = this.hat.getChild("hat_r1");
                this.right_arm = this.Ghost.getChild("right_arm");
                this.right_bone = this.right_arm.getChild("right_bone");
                this.right_robe = this.right_arm.getChild("right_robe");
                this.left_arm = this.Ghost.getChild("left_arm");
                this.left_bone = this.left_arm.getChild("left_bone");
                this.left_robe = this.left_arm.getChild("left_robe");
                this.body = this.Ghost.getChild("body");
                this.robe = this.body.getChild("robe");
                this.spine = this.body.getChild("spine");
                this.ribs = this.body.getChild("ribs");
        }

        public static LayerDefinition createBodyLayer() {
                MeshDefinition meshdefinition = new MeshDefinition();
                PartDefinition partdefinition = meshdefinition.getRoot();

                PartDefinition all = partdefinition.addOrReplaceChild("all", CubeListBuilder.create(),
                                PartPose.offset(0.0F, 6.0F, 15.0F));

                PartDefinition Ghost = all.addOrReplaceChild("Ghost", CubeListBuilder.create(),
                                PartPose.offset(0.0F, 18.0F, -15.0F));

                PartDefinition head = Ghost
                                .addOrReplaceChild("head",
                                                CubeListBuilder.create().texOffs(2, 3).addBox(-3.0F, -7.0F, -2.0F, 6.0F,
                                                                7.0F, 6.0F, new CubeDeformation(0.0F)),
                                                PartPose.offset(0.0F, -24.0F, -1.0F));

                PartDefinition hat = head
                                .addOrReplaceChild("hat",
                                                CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -3.0F,
                                                                8.0F, 12.0F, 8.0F, new CubeDeformation(0.25F)),
                                                PartPose.offset(0.0F, 1.0F, 0.0F));

                PartDefinition hat_r1 = hat.addOrReplaceChild("hat_r1",
                                CubeListBuilder.create().texOffs(0, 51).addBox(-5.0F, -4.7F, -0.6F, 10.0F, 4.0F, 9.0F,
                                                new CubeDeformation(-0.75F)),
                                PartPose.offsetAndRotation(0.0F, -5.3F, 2.6F, -0.6981F, 0.0F, 0.0F));

                PartDefinition right_arm = Ghost.addOrReplaceChild("right_arm", CubeListBuilder.create(),
                                PartPose.offset(-6.0F, -22.0F, 0.0F));

                PartDefinition right_bone = right_arm.addOrReplaceChild("right_bone",
                                CubeListBuilder.create().texOffs(0, 16).mirror()
                                                .addBox(-0.5F, -2.0F, -0.5F, 1.0F, 12.0F, 1.0F,
                                                                new CubeDeformation(-0.01F))
                                                .mirror(false),
                                PartPose.offset(0.0F, 0.0F, 0.0F));

                PartDefinition right_robe = right_arm.addOrReplaceChild(
                                "right_robe", CubeListBuilder.create().texOffs(0, 33).addBox(-2.0F, -3.0F, -2.0F, 4.0F,
                                                14.0F, 4.0F, new CubeDeformation(-0.01F)),
                                PartPose.offset(0.0F, 0.0F, 0.0F));

                PartDefinition left_arm = Ghost.addOrReplaceChild("left_arm", CubeListBuilder.create(),
                                PartPose.offset(6.0F, -22.0F, 0.0F));

                PartDefinition left_bone = left_arm.addOrReplaceChild(
                                "left_bone", CubeListBuilder.create().texOffs(0, 16).addBox(-0.5F, -2.0F, -0.5F, 1.0F,
                                                12.0F, 1.0F, new CubeDeformation(-0.01F)),
                                PartPose.offset(0.0F, 0.0F, 0.0F));

                PartDefinition left_robe = left_arm.addOrReplaceChild(
                                "left_robe", CubeListBuilder.create().texOffs(16, 33).addBox(-2.0F, -3.0F, -2.0F, 4.0F,
                                                14.0F, 4.0F, new CubeDeformation(-0.01F)),
                                PartPose.offset(0.0F, 0.0F, 0.0F));

                PartDefinition body = Ghost.addOrReplaceChild("body", CubeListBuilder.create(),
                                PartPose.offset(0.0F, -24.0F, 0.0F));

                PartDefinition robe = body.addOrReplaceChild(
                                "robe", CubeListBuilder.create().texOffs(35, 34).addBox(-4.0F, -1.0F, -2.0F, 8.0F,
                                                20.0F, 4.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(0.0F, 0.0F, 0.0F));

                PartDefinition spine = body.addOrReplaceChild(
                                "spine", CubeListBuilder.create().texOffs(0, 16).addBox(-0.5F, -1.0F, -1.5F, 1.0F,
                                                12.0F, 1.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(0.0F, 0.0F, 0.0F));

                PartDefinition ribs = body
                                .addOrReplaceChild("ribs",
                                                CubeListBuilder.create().texOffs(8, 17).addBox(-3.0F, 0.0F, -4.0F, 6.0F,
                                                                12.0F, 4.0F, new CubeDeformation(0.0F)),
                                                PartPose.offset(0.0F, 0.0F, 0.0F));

                return LayerDefinition.create(meshdefinition, 64, 64);
        }

        @Override
        public void setupAnim(T pEntity, float pLimbSwing, float pLimbSwingAmount, float pAgeInTicks, float pNetHeadYaw,
                        float pHeadPitch) {
                this.root().getAllParts().forEach(ModelPart::resetPose);
                this.entity = pEntity;
                if (pEntity instanceof BlastingWraith wraith) {
                        this.animate(wraith.spawnAnimationState, BlastingWraithAnimation.SPAWN, pAgeInTicks);
                        this.animate(wraith.windupAnimationState, BlastingWraithAnimation.WINDUP, pAgeInTicks);
                        this.animate(wraith.chargeAnimationState, BlastingWraithAnimation.CHARGE, pAgeInTicks);
                }
        }

        @Override
        public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight,
                        int packedOverlay,
                        float red, float green, float blue, float alpha) {
                if (this.entity instanceof BlastingWraith wraith) {
                        alpha = wraith.getRenderAlpha();
                }
                all.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        }

        @Override
        public ModelPart root() {
                return this.root;
        }
}
