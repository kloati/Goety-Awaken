package com.k1sak1.goetyawaken.client.model;

import com.k1sak1.goetyawaken.client.animation.ProphetAnimations;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.IProphet;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.Prophet;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class ProphetModel<T extends Entity & IProphet> extends HierarchicalModel<T> {
        public float deathVisualTicks = -1.0F;
        private final ModelPart root;
        private final ModelPart eye;
        private final ModelPart eye1;
        private final ModelPart all;
        private final ModelPart body;
        private final ModelPart bone4;
        private final ModelPart arm3;
        private final ModelPart head;
        private final ModelPart nose;
        private final ModelPart bone3;
        private final ModelPart halo;
        private final ModelPart halo1;
        private final ModelPart halo2;
        private final ModelPart halo3;
        private final ModelPart halo4;
        private final ModelPart bone;
        private final ModelPart arm1;
        private final ModelPart arm2;
        private final ModelPart cape;
        private final ModelPart leg2;
        private final ModelPart leg1;

        public ProphetModel(ModelPart root) {
                this.root = root;
                this.eye = root.getChild("eye");
                this.eye1 = this.eye.getChild("eye1");
                this.all = root.getChild("all");
                this.body = this.all.getChild("body");
                this.bone4 = this.body.getChild("bone4");
                this.arm3 = this.bone4.getChild("arm3");
                this.head = this.body.getChild("head");
                this.nose = this.head.getChild("nose");
                this.bone3 = this.head.getChild("bone3");
                this.halo = this.bone3.getChild("halo");
                this.halo1 = this.halo.getChild("halo1");
                this.halo2 = this.halo.getChild("halo2");
                this.halo3 = this.halo.getChild("halo3");
                this.halo4 = this.halo.getChild("halo4");
                this.bone = this.body.getChild("bone");
                this.arm1 = this.body.getChild("arm1");
                this.arm2 = this.body.getChild("arm2");
                this.cape = this.body.getChild("cape");
                this.leg2 = this.all.getChild("leg2");
                this.leg1 = this.all.getChild("leg1");
        }

        public static LayerDefinition createBodyLayer() {
                MeshDefinition meshdefinition = new MeshDefinition();
                PartDefinition partdefinition = meshdefinition.getRoot();

                PartDefinition eye = partdefinition.addOrReplaceChild("eye", CubeListBuilder.create().texOffs(31, 107)
                                .addBox(-24.25F, -9.75F, 0.0F, 47.0F, 19.0F, 0.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(1.25F, -22.25F, 17.0F));

                PartDefinition eye1 = eye.addOrReplaceChild("eye1",
                                CubeListBuilder.create().texOffs(80, 90).addBox(-6.5F,
                                                -6.5F, 0.0F, 13.0F, 13.0F, 0.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(-0.75F, -0.25F, -0.2F));

                PartDefinition all = partdefinition.addOrReplaceChild("all", CubeListBuilder.create(),
                                PartPose.offset(0.0F, 24.0F, 0.0F));

                PartDefinition body = all.addOrReplaceChild("body",
                                CubeListBuilder.create().texOffs(16, 20).addBox(-4.0F,
                                                -11.0F, -2.0F, 8.0F, 12.0F, 6.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(0.0F, -13.0F, -1.0F));

                PartDefinition bone4 = body.addOrReplaceChild("bone4",
                                CubeListBuilder.create().texOffs(16, 71)
                                                .addBox(3.0F, -24.0F, -3.0F, 6.0F, 5.0F, 6.0F,
                                                                new CubeDeformation(0.1F))
                                                .texOffs(16, 71).mirror()
                                                .addBox(-9.0F, -24.0F, -3.0F, 6.0F, 5.0F, 6.0F,
                                                                new CubeDeformation(0.1F))
                                                .mirror(false),
                                PartPose.offset(0.0F, 13.0F, 1.0F));

                PartDefinition arm3 = bone4.addOrReplaceChild("arm3",
                                CubeListBuilder.create().texOffs(44, 22)
                                                .addBox(-3.0F, 0.0F, -1.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F))
                                                .texOffs(40, 38)
                                                .addBox(1.0F, 4.0F, -1.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
                                                .texOffs(44, 22).mirror()
                                                .addBox(9.0F, 0.0F, -1.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F))
                                                .mirror(false),
                                PartPose.offsetAndRotation(-5.0F, -23.0F, 0.0F, -0.7854F, 0.0F, 0.0F));

                PartDefinition head = body.addOrReplaceChild("head",
                                CubeListBuilder.create().texOffs(0, 0)
                                                .addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F,
                                                                new CubeDeformation(0.0F))
                                                .texOffs(32, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F,
                                                                new CubeDeformation(0.6F)),
                                PartPose.offset(0.0F, -11.0F, 1.0F));

                PartDefinition cube_r1 = head.addOrReplaceChild("cube_r1",
                                CubeListBuilder.create().texOffs(37, 64).addBox(-7.0F, 0.6F, 1.0F, 8.0F, 2.0F, 3.0F,
                                                new CubeDeformation(0.6F)),
                                PartPose.offsetAndRotation(3.0F, -10.6F, 4.0F, -0.2618F, 0.0F, 0.0F));

                PartDefinition nose = head.addOrReplaceChild("nose",
                                CubeListBuilder.create().texOffs(24, 0)
                                                .addBox(-1.0F, 0.0F, -2.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                                                .texOffs(0, 0).addBox(-1.0F, 2.0F, -2.8F, 1.0F, 1.0F, 1.0F,
                                                                new CubeDeformation(-0.2F)),
                                PartPose.offset(0.0F, -3.0F, -4.0F));

                PartDefinition bone3 = head.addOrReplaceChild("bone3", CubeListBuilder.create(),
                                PartPose.offsetAndRotation(0.25F, -11.0603F, 8.342F, 0.3491F, 0.0F, 0.0F));

                PartDefinition halo = bone3.addOrReplaceChild("halo", CubeListBuilder.create(),
                                PartPose.offset(0.25F, 0.5603F, 0.158F));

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

                PartDefinition bone = body.addOrReplaceChild("bone",
                                CubeListBuilder.create().texOffs(65, 55)
                                                .addBox(-4.0F, -24.0F, -3.0F, 8.0F, 23.0F, 6.0F,
                                                                new CubeDeformation(0.4F))
                                                .texOffs(0, 49).addBox(-4.0F, -13.0F, -3.0F, 8.0F, 12.0F, 6.0F,
                                                                new CubeDeformation(0.0F))
                                                .texOffs(96, 48).addBox(-4.0F, -24.0F, -3.0F, 8.0F, 11.0F, 6.0F,
                                                                new CubeDeformation(0.3F))
                                                .texOffs(-8, 74).addBox(-5.0F, -1.0F, -4.0F, 10.0F, 0.0F, 8.0F,
                                                                new CubeDeformation(0.0F))
                                                .texOffs(65, 25).addBox(4.0F, -17.0F, -3.0F, 2.0F, 10.0F, 6.0F,
                                                                new CubeDeformation(0.0F))
                                                .texOffs(90, 25).addBox(4.0F, -17.0F, -3.0F, 2.0F, 10.0F, 6.0F,
                                                                new CubeDeformation(0.1F))
                                                .texOffs(65, 41).addBox(4.0F, -16.0F, -3.0F, 2.0F, 8.0F, 5.0F,
                                                                new CubeDeformation(-0.1F)),
                                PartPose.offset(0.0F, 13.0F, 1.0F));

                PartDefinition arm1 = body.addOrReplaceChild("arm1",
                                CubeListBuilder.create().texOffs(40, 46)
                                                .addBox(-4.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F,
                                                                new CubeDeformation(0.0F))
                                                .texOffs(16, 71).mirror()
                                                .addBox(-5.0F, 0.0F, -3.0F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.1F))
                                                .mirror(false),
                                PartPose.offset(-4.0F, -11.0F, 1.0F));

                PartDefinition arm2 = body.addOrReplaceChild("arm2",
                                CubeListBuilder.create().texOffs(40, 46).mirror()
                                                .addBox(0.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                                                .mirror(false)
                                                .texOffs(16, 71).addBox(-1.0F, 0.0F, -3.0F, 6.0F, 5.0F, 6.0F,
                                                                new CubeDeformation(0.1F)),
                                PartPose.offset(4.0F, -11.0F, 1.0F));

                PartDefinition cape = body.addOrReplaceChild("cape", CubeListBuilder.create(),
                                PartPose.offset(0.0F, -12.0F, 4.0F));

                PartDefinition cube_r2 = cape
                                .addOrReplaceChild("cube_r2",
                                                CubeListBuilder.create().texOffs(0, 85).addBox(-6.0F, 0.0F, -0.5F,
                                                                12.0F, 22.0F, 3.0F,
                                                                new CubeDeformation(0.0F)),
                                                PartPose.offsetAndRotation(0.0F, 1.0F, -0.5F, 0.1309F, 0.0F, 0.0F));

                PartDefinition leg2 = all.addOrReplaceChild("leg2",
                                CubeListBuilder.create().texOffs(0, 22).mirror()
                                                .addBox(0.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                                                .mirror(false),
                                PartPose.offset(0.0F, -12.0F, 0.0F));

                PartDefinition leg1 = all.addOrReplaceChild("leg1",
                                CubeListBuilder.create().texOffs(0, 22).addBox(-4.0F, 0.0F,
                                                -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(0.0F, -12.0F, 0.0F));

                return LayerDefinition.create(meshdefinition, 128, 128);
        }

        @Override
        public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
                        float headPitch) {
                this.root().getAllParts().forEach(ModelPart::resetPose);
                float f = 0.01F * (float) (entity.getId() % 10 + 1);
                this.nose.xRot = Mth.sin((float) entity.tickCount * f) * 4.5F * ((float) Math.PI / 180F);
                this.nose.yRot = 0.0F;
                this.nose.zRot = Mth.cos((float) entity.tickCount * f) * 2.5F * ((float) Math.PI / 180F);
                IProphet prophet = entity;
                if (prophet.prophetIsAnimation(IProphet.PROPHET_IDLE)
                        || prophet.prophetIsAnimation(IProphet.PROPHET_BOW)) {
                        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
                        this.head.xRot = headPitch * ((float) Math.PI / 180F);
                }
                this.animate(prophet.prophetSaceState(), ProphetAnimations.SACE, ageInTicks);
                if (this.deathVisualTicks >= 0.0F) {
                        this.applyDeathPose();
                        return;
                }
                this.animate(prophet.prophetIdleState(), ProphetAnimations.IDLE, ageInTicks);
                this.animate(prophet.prophetSummonState(), ProphetAnimations.SUMMON, ageInTicks);
                this.animate(prophet.prophetSpellState(), ProphetAnimations.SPELL, ageInTicks);
                this.animate(prophet.prophetBlastFireState(), ProphetAnimations.BLAST_FIRE, ageInTicks);
                this.animate(prophet.prophetBeamState(), ProphetAnimations.BEAM, ageInTicks);
                this.animate(prophet.prophetPrayState(), ProphetAnimations.PRAY, ageInTicks);
                this.stopIfFinished(prophet.prophetSummonState(), ProphetAnimations.SUMMON);
                this.stopIfFinished(prophet.prophetSpellState(), ProphetAnimations.SPELL);
                this.stopIfFinished(prophet.prophetBlastFireState(), ProphetAnimations.BLAST_FIRE);
                this.stopIfFinished(prophet.prophetBeamState(), ProphetAnimations.BEAM);
                this.applyLegWalk(limbSwing, limbSwingAmount);
                if (prophet.prophetIsAnimation(IProphet.PROPHET_IDLE) && !prophet.prophetIsTransforming()) {
                        this.applyCapeWalk(limbSwing, limbSwingAmount);
                }
                if (prophet.prophetIsAnimation(IProphet.PROPHET_BOW)) {
                        this.applyBowAnim();
                }
                if (prophet.prophetIsAnimation(IProphet.PROPHET_BEAM)) {
                        this.eye.xRot = prophet.prophetMob().getXRot() * ((float) Math.PI / 180F);
                        this.eye.visible = true;
                } else {
                        this.eye.visible = false;
                }
                boolean castPose = prophet.prophetIsAnimation(IProphet.PROPHET_BOW)
                        || prophet.prophetSummonState().isStarted()
                        || prophet.prophetSpellState().isStarted()
                        || prophet.prophetBlastFireState().isStarted()
                        || prophet.prophetBeamState().isStarted();
                if (castPose) {
                        this.bone4.visible = false;
                        this.arm1.visible = true;
                        this.arm2.visible = true;
                } else {
                        this.bone4.visible = true;
                        this.arm1.visible = false;
                        this.arm2.visible = false;
                }
        }

        private void stopIfFinished(AnimationState state, AnimationDefinition definition) {
                if (state.isStarted() && state.getAccumulatedTime() >= (long) (definition.lengthInSeconds() * 1000.0F)) {
                        state.stop();
                }
        }

        private void applyDeathPose() {
                float t = this.deathVisualTicks;
                float enter = Mth.clamp(t / (float) Prophet.DEATH_POSE_FADE_TICKS, 0.0F, 1.0F);
                float wave = Mth.sin(t * 0.2094F);
                this.bone4.visible = false;
                this.arm1.visible = true;
                this.arm2.visible = true;
                this.eye.visible = false;
                this.head.yRot = 0.0F;
                this.head.xRot = -25.0F * ((float) Math.PI / 180F) * enter;
                this.arm1.xRot = (-170.0F + 27.5F * wave) * ((float) Math.PI / 180F) * enter;
                this.arm1.yRot = -2.0F * ((float) Math.PI / 180F) * enter;
                this.arm1.zRot = -10.0F * ((float) Math.PI / 180F) * enter;
                this.arm2.xRot = (-167.5F - 25.0F * wave) * ((float) Math.PI / 180F) * enter;
                this.arm2.yRot = -4.0F * ((float) Math.PI / 180F) * enter;
                this.arm2.zRot = 20.0F * ((float) Math.PI / 180F) * enter;
                ModelPart[] halos = { this.halo1, this.halo2, this.halo3, this.halo4 };
                for (int i = 0; i < halos.length; ++i) {
                        float scale = 1.0F - Mth.clamp((t - Prophet.DEATH_HALO_BREAK_TICKS[i])
                                / (float) Prophet.DEATH_HALO_BREAK_FADE_TICKS, 0.0F, 1.0F);
                        halos[i].xScale = scale;
                        halos[i].yScale = scale;
                        halos[i].zScale = scale;
                }
        }

        private void applyLegWalk(float limbSwing, float limbSwingAmount) {
                float f = limbSwing * 0.6662F;
                this.leg2.xRot = Mth.cos(f) * 1.4F * limbSwingAmount * 0.5F;
                this.leg1.xRot = Mth.cos(f + (float) Math.PI) * 1.4F * limbSwingAmount * 0.5F;
        }

        private void applyCapeWalk(float limbSwing, float limbSwingAmount) {
                float f = limbSwing * 0.6662F;
                float amount = Mth.clamp(limbSwingAmount, 0.0F, 1.0F);
                this.cape.xRot = (0.2793F + 0.0698F * Mth.cos(f)) * amount;
        }

        private void applyBowAnim() {
                this.arm2.xRot = -1.5707964F + this.head.xRot;
                this.arm2.yRot = 0.1F - this.head.yRot;
                this.arm1.xRot = -0.9424779F + this.head.xRot;
                this.arm1.yRot = -0.2F - this.head.yRot;
                this.arm1.zRot = -1.5707964F;
        }

        public boolean isHaloVisible(int index) {
                ModelPart part;
                switch (index) {
                        case 0 -> part = this.halo1;
                        case 1 -> part = this.halo2;
                        case 2 -> part = this.halo3;
                        default -> part = this.halo4;
                }
                return part.visible && part.xScale > 0.01F && part.yScale > 0.01F && part.zScale > 0.01F;
        }

        public void translateToHalo(int index, PoseStack poseStack) {
                this.all.translateAndRotate(poseStack);
                this.body.translateAndRotate(poseStack);
                this.head.translateAndRotate(poseStack);
                this.bone3.translateAndRotate(poseStack);
                this.halo.translateAndRotate(poseStack);
                switch (index) {
                        case 0 -> this.halo1.translateAndRotate(poseStack);
                        case 1 -> this.halo2.translateAndRotate(poseStack);
                        case 2 -> this.halo3.translateAndRotate(poseStack);
                        default -> this.halo4.translateAndRotate(poseStack);
                }
        }

        public void translateToHand(PoseStack poseStack) {
                this.all.translateAndRotate(poseStack);
                this.body.translateAndRotate(poseStack);
                this.arm2.translateAndRotate(poseStack);
                poseStack.translate(2.0F / 16.0F, 0.0F, 0.0F);
        }

        @Override
        public ModelPart root() {
                return this.root;
        }
}
