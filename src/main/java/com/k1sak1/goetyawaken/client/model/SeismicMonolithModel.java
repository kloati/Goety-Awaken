package com.k1sak1.goetyawaken.client.model;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.animation.SeismicMonolithAnimations;
import com.k1sak1.goetyawaken.common.entities.ally.SeismicMonolith;
import com.k1sak1.goetyawaken.client.renderer.layers.CutoffVertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

public class SeismicMonolithModel<T extends SeismicMonolith> extends HierarchicalModel<T> {

        public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
                        GoetyAwaken.location("seismic_monolith"), "main");

        private static final Vector3f ANIMATION_CACHE = new Vector3f();
        private static final float MILLIS_PER_TICK = 50.0F;

        private final ModelPart root;
        private final ModelPart body;
        private final ModelPart lower;
        private final ModelPart mid;
        private final ModelPart upper;
        private final ModelPart capital;
        private final ModelPart abacus;
        private final ModelPart base;
        private final ModelPart star;
        private final ModelPart burr;
        private final ModelPart bar_px_g;
        private final ModelPart bar_nx_g;
        private final ModelPart bar_py_g;
        private final ModelPart bar_ny_g;
        private final ModelPart bar_pz_g;
        private final ModelPart bar_nz_g;
        private final ModelPart core;

        public SeismicMonolithModel(ModelPart root) {
                this.root = root;
                this.body = root.getChild("body");
                this.lower = this.body.getChild("lower");
                this.mid = this.lower.getChild("mid");
                this.upper = this.mid.getChild("upper");
                this.capital = this.upper.getChild("capital");
                this.abacus = this.upper.getChild("abacus");
                this.base = this.body.getChild("base");
                this.star = root.getChild("star");
                this.burr = this.star.getChild("burr");
                this.bar_px_g = this.burr.getChild("bar_px_g");
                this.bar_nx_g = this.burr.getChild("bar_nx_g");
                this.bar_py_g = this.burr.getChild("bar_py_g");
                this.bar_ny_g = this.burr.getChild("bar_ny_g");
                this.bar_pz_g = this.burr.getChild("bar_pz_g");
                this.bar_nz_g = this.burr.getChild("bar_nz_g");
                this.core = this.star.getChild("core");
        }

        public static LayerDefinition createBodyLayer() {
                MeshDefinition meshdefinition = new MeshDefinition();
                PartDefinition partdefinition = meshdefinition.getRoot();

                PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create(),
                                PartPose.offset(0.0F, 24.0F, 0.0F));

                PartDefinition lower = body.addOrReplaceChild(
                                "lower", CubeListBuilder.create().texOffs(0, 40).addBox(-9.0F, -40.0F, -9.0F, 18.0F,
                                                26.0F, 18.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(0.0F, 0.0F, 0.0F));

                PartDefinition mid = lower.addOrReplaceChild(
                                "mid", CubeListBuilder.create().texOffs(74, 40).addBox(-8.0F, -64.0F, -8.0F, 16.0F,
                                                24.0F, 16.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(0.0F, 0.0F, 0.0F));

                PartDefinition upper = mid.addOrReplaceChild(
                                "upper", CubeListBuilder.create().texOffs(140, 40).addBox(-7.0F, -82.0F, -7.0F, 14.0F,
                                                18.0F, 14.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(0.0F, 0.0F, 0.0F));

                PartDefinition capital = upper.addOrReplaceChild(
                                "capital", CubeListBuilder.create().texOffs(198, 40).addBox(-7.0F, -85.0F, -7.0F, 14.0F,
                                                3.0F, 14.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(0.0F, 0.0F, 0.0F));

                PartDefinition abacus = upper.addOrReplaceChild(
                                "abacus", CubeListBuilder.create().texOffs(196, 86).addBox(-7.0F, -88.0F, -7.0F, 14.0F,
                                                3.0F, 14.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(0.0F, 0.0F, 0.0F));

                PartDefinition base = body.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0)
                                .addBox(-17.0F, -4.0F, -17.0F, 34.0F, 4.0F, 34.0F, new CubeDeformation(0.0F))
                                .texOffs(136, 0)
                                .addBox(-15.0F, -7.0F, -15.0F, 30.0F, 3.0F, 30.0F, new CubeDeformation(0.0F))
                                .texOffs(0, 86)
                                .addBox(-13.0F, -10.0F, -13.0F, 26.0F, 3.0F, 26.0F, new CubeDeformation(0.0F))
                                .texOffs(106, 86).addBox(-11.0F, -14.0F, -11.0F, 22.0F, 4.0F, 22.0F,
                                                new CubeDeformation(0.0F)),
                                PartPose.offset(0.0F, 0.0F, 0.0F));

                PartDefinition star = partdefinition.addOrReplaceChild("star", CubeListBuilder.create(),
                                PartPose.offset(0.0F, -79.0F, 0.0F));

                PartDefinition burr = star.addOrReplaceChild("burr", CubeListBuilder.create(),
                                PartPose.offset(0.0F, 0.0F, 0.0F));

                PartDefinition bar_px_g = burr.addOrReplaceChild(
                                "bar_px_g", CubeListBuilder.create().texOffs(16, 117).addBox(-3.0F, -3.0F, -3.0F, 6.0F,
                                                6.0F, 6.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(-6.0F, 0.0F, 0.0F));

                PartDefinition bar_nx_g = burr.addOrReplaceChild(
                                "bar_nx_g", CubeListBuilder.create().texOffs(40, 117).addBox(-3.0F, -3.0F, -3.0F, 6.0F,
                                                6.0F, 6.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(6.0F, 0.0F, 0.0F));

                PartDefinition bar_py_g = burr.addOrReplaceChild(
                                "bar_py_g", CubeListBuilder.create().texOffs(64, 117).addBox(-3.0F, -3.0F, -3.0F, 6.0F,
                                                6.0F, 6.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(0.0F, -6.0F, 0.0F));

                PartDefinition bar_ny_g = burr.addOrReplaceChild(
                                "bar_ny_g", CubeListBuilder.create().texOffs(88, 117).addBox(-3.0F, -3.0F, -3.0F, 6.0F,
                                                6.0F, 6.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(0.0F, 6.0F, 0.0F));

                PartDefinition bar_pz_g = burr.addOrReplaceChild(
                                "bar_pz_g", CubeListBuilder.create().texOffs(112, 117).addBox(-3.0F, -3.0F, -3.0F, 6.0F,
                                                6.0F, 6.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(0.0F, 0.0F, 6.0F));

                PartDefinition bar_nz_g = burr.addOrReplaceChild(
                                "bar_nz_g", CubeListBuilder.create().texOffs(136, 117).addBox(-3.0F, -3.0F, -3.0F, 6.0F,
                                                6.0F, 6.0F, new CubeDeformation(0.0F)),
                                PartPose.offset(0.0F, 0.0F, -6.0F));

                PartDefinition core = star
                                .addOrReplaceChild("core",
                                                CubeListBuilder.create().texOffs(0, 117).addBox(-2.0F, -2.0F, -2.0F,
                                                                4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                                                PartPose.offset(0.0F, 0.0F, 0.0F));

                return LayerDefinition.create(meshdefinition, 256, 256);
        }

        @Override
        public ModelPart root() {
                return this.root;
        }

        @Override
        public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
                        float headPitch) {
                this.root().getAllParts().forEach(ModelPart::resetPose);

                float partial = ageInTicks - entity.tickCount;
                float speed = entity.getAnimationSpeed(partial);
                float clock = entity.tickCount + partial;
                this.animate(entity.spinAnimationState, SeismicMonolithAnimations.BURR_SPIN, clock, speed);
                this.animate(entity.breathAnimationState, SeismicMonolithAnimations.BURR_BREATH, clock, speed);

                float age = entity.getAgeLerped(partial);
                if (entity.isDescendingNow()) {
                        long descendMillis = (long) (Mth.clamp(entity.localEmergingTime() - age, 0.0F,
                                        SeismicMonolith.DESCEND_TIME) * MILLIS_PER_TICK);
                        KeyframeAnimations.animate(this, SeismicMonolithAnimations.CRUMBLE, descendMillis, 1.0F,
                                        ANIMATION_CACHE);
                } else if (entity.isEmerging()) {
                        long emergeMillis = (long) (Mth.clamp(age, 0.0F, entity.localEmergingTime())
                                        * MILLIS_PER_TICK);
                        KeyframeAnimations.animate(this, SeismicMonolithAnimations.EMERGE, emergeMillis, 1.0F,
                                        ANIMATION_CACHE);
                }
        }

        @Override
        public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay,
                        float red, float green, float blue, float alpha) {
                this.body.render(poseStack, consumer, packedLight, packedOverlay, red, green, blue, alpha);
                this.star.render(poseStack, consumer, packedLight, packedOverlay, red, green, blue, alpha);
        }

        public ModelPart getBody() {
                return this.body;
        }

        public ModelPart getStar() {
                return this.star;
        }

        public void renderOverlay(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay,
                        float red, float green, float blue, float alpha, float cutoffWorldY) {
                CutoffVertexConsumer wrapper = new CutoffVertexConsumer(consumer, cutoffWorldY);
                this.body.render(poseStack, wrapper, packedLight, packedOverlay, red, green, blue, alpha);
                this.star.render(poseStack, wrapper, packedLight, packedOverlay, red, green, blue, alpha);
        }
}