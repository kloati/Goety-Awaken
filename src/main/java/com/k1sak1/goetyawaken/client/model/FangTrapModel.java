package com.k1sak1.goetyawaken.client.model;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.animation.FangTrapAnimations;
import com.k1sak1.goetyawaken.common.entities.util.FangTrap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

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

public class FangTrapModel<T extends FangTrap> extends HierarchicalModel<T> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(GoetyAwaken.MODID, "fang_trap"), "main");

    private final ModelPart root;
    private final ModelPart all;
    private final ModelPart jaw_left;
    private final ModelPart jaw_right;
    private final ModelPart tooth;

    public FangTrapModel(ModelPart root) {
        this.root = root;
        this.all = root.getChild("all");
        this.jaw_left = this.all.getChild("jaw_left");
        this.jaw_right = this.all.getChild("jaw_right");
        this.tooth = this.all.getChild("tooth");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition all = partdefinition.addOrReplaceChild("all",
                CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -12.0F, -5.0F, 10.0F, 12.0F, 10.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition jaw_left = all.addOrReplaceChild("jaw_left", CubeListBuilder.create(),
                PartPose.offset(-2.0F, -12.0F, 0.0F));

        PartDefinition cube_r1 = jaw_left.addOrReplaceChild("cube_r1",
                CubeListBuilder.create().texOffs(40, 0).addBox(-1.0F, -14.0F, -1.0F, 4.0F, 14.0F, 8.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.0F, -14.0F, -3.0F, 3.1416F, 3.1416F, 0.0F));

        PartDefinition jaw_right = all.addOrReplaceChild("jaw_right", CubeListBuilder.create(),
                PartPose.offset(2.0F, -12.0F, 0.0F));

        PartDefinition cube_r2 = jaw_right.addOrReplaceChild("cube_r2",
                CubeListBuilder.create().texOffs(40, 0).addBox(-3.0F, -14.0F, -1.0F, 4.0F, 14.0F, 8.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -14.0F, 3.0F, 3.1416F, 0.0F, 0.0F));

        PartDefinition tooth = all.addOrReplaceChild("tooth",
                CubeListBuilder.create().texOffs(31, 26).addBox(0.0F, -5.0F, -1.0F, 1.0F, 5.0F, 1.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offset(-1.0F, -12.0F, 0.0F));

        PartDefinition cube_r3 = tooth.addOrReplaceChild("cube_r3",
                CubeListBuilder.create().texOffs(42, 27).addBox(-3.0F, -4.0F, -1.0F, 4.0F, 4.0F, 1.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(1.5F, -5.0F, -2.5F, -1.5708F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
            float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        this.animate(entity.spawnState, FangTrapAnimations.生成, ageInTicks);
        this.animate(entity.biteState, FangTrapAnimations.咬合, ageInTicks);
        this.animate(entity.retractState, FangTrapAnimations.消失, ageInTicks);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
            float red, float green, float blue, float alpha) {
        this.all.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
