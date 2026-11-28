package com.k1sak1.goetyawaken.client.model;

import com.k1sak1.goetyawaken.client.animation.RiftEyeAnimations;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.RiftEye;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.Entity;

public class RiftEyeModel<T extends Entity> extends HierarchicalModel<T> {
        private final ModelPart root;
        private final ModelPart eye;
        private final ModelPart eye1;
        private final ModelPart halo;
        private final ModelPart halo1;
        private final ModelPart halo2;
        private final ModelPart halo3;
        private final ModelPart halo4;

        public RiftEyeModel(ModelPart root) {
                this.root = root;
                this.eye = root.getChild("eye");
                this.eye1 = this.eye.getChild("eye1");
                this.halo = root.getChild("halo");
                this.halo1 = this.halo.getChild("halo1");
                this.halo2 = this.halo.getChild("halo2");
                this.halo3 = this.halo.getChild("halo3");
                this.halo4 = this.halo.getChild("halo4");
        }

        public static LayerDefinition createBodyLayer() {
                MeshDefinition meshdefinition = new MeshDefinition();
                PartDefinition partdefinition = meshdefinition.getRoot();

                PartDefinition eye = partdefinition.addOrReplaceChild("eye", CubeListBuilder.create().texOffs(31, 107)
                                .addBox(-24.25F, -9.75F, 0.0F, 47.0F, 19.0F, 0.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(0.0F, 6.0F, 0.0F));

                PartDefinition eye1 = eye.addOrReplaceChild("eye1",
                                CubeListBuilder.create().texOffs(80, 90).addBox(-6.5F,
                                                -6.5F, 0.0F, 13.0F, 13.0F, 0.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(-0.75F, -0.25F, -0.2F));

                PartDefinition halo = partdefinition.addOrReplaceChild("halo", CubeListBuilder.create(),
                                PartPose.offset(0.0F, 6.0F, 0.0F));

                PartDefinition halo1 = halo.addOrReplaceChild("halo1",
                                CubeListBuilder.create().texOffs(34, 88).addBox(-4.0F,
                                                -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(-4.5F, -4.5603F, -0.158F));

                PartDefinition halo2 = halo.addOrReplaceChild("halo2",
                                CubeListBuilder.create().texOffs(51, 88).addBox(-4.0F,
                                                -3.0F, 0.0F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(4.5F, -5.5603F, -0.158F));

                PartDefinition halo3 = halo.addOrReplaceChild("halo3",
                                CubeListBuilder.create().texOffs(34, 96).addBox(-3.0F,
                                                -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(-5.5F, 4.4397F, -0.158F));

                PartDefinition halo4 = halo.addOrReplaceChild("halo4",
                                CubeListBuilder.create().texOffs(51, 96).addBox(-4.0F,
                                                -3.0F, 0.0F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(4.5F, 3.4397F, -0.158F));

                return LayerDefinition.create(meshdefinition, 128, 128);
        }

        @Override
        public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
                        float headPitch) {
                this.root().getAllParts().forEach(ModelPart::resetPose);
                if (entity instanceof RiftEye eye) {
                        this.halo.visible = !eye.isDecorative();
                        float openSpeed = eye.isFocusMode()
                                        ? (float) RiftEye.START_TICKS / Math.max(1, eye.getWarmUpTicks())
                                        : 1.0F;
                        this.animate(eye.beamStartAnimationState, RiftEyeAnimations.BEAM_START, ageInTicks, openSpeed);
                        this.animate(eye.beamOnAnimationState, RiftEyeAnimations.BEAM_ON, ageInTicks, 1.0F);
                        this.animate(eye.beamCloseAnimationState, RiftEyeAnimations.BEAM_CLOSE, ageInTicks, 1.0F);
                }
        }

        public boolean isHaloVisible(int index) {
                if (!this.halo.visible || this.halo.xScale <= 0.01F || this.halo.yScale <= 0.01F
                                || this.halo.zScale <= 0.01F) {
                        return false;
                }
                ModelPart part;
                switch (index) {
                        case 0 -> part = this.halo1;
                        case 1 -> part = this.halo2;
                        case 2 -> part = this.halo3;
                        default -> part = this.halo4;
                }
                return part.visible && part.xScale > 0.01F && part.yScale > 0.01F && part.zScale > 0.01F;
        }

        @Override
        public ModelPart root() {
                return this.root;
        }

        public void translateToHalo(int index, PoseStack poseStack) {
                this.root.translateAndRotate(poseStack);
                this.halo.translateAndRotate(poseStack);
                switch (index) {
                        case 0 -> this.halo1.translateAndRotate(poseStack);
                        case 1 -> this.halo2.translateAndRotate(poseStack);
                        case 2 -> this.halo3.translateAndRotate(poseStack);
                        default -> this.halo4.translateAndRotate(poseStack);
                }
        }
}
