package com.k1sak1.goetyawaken.client.model;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.animation.RitualCircleAnimations;
import com.k1sak1.goetyawaken.common.entities.util.RitualCircle;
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

public class RitualCircleModel<T extends RitualCircle> extends HierarchicalModel<T> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(GoetyAwaken.MODID, "ritual_circle"), "main");

    private final ModelPart root;
    private final ModelPart all;
    private final ModelPart inner_circle;
    private final ModelPart outer_circle;

    public RitualCircleModel(ModelPart root) {
        this.root = root;
        this.all = root.getChild("all");
        this.inner_circle = this.all.getChild("inner_circle");
        this.outer_circle = this.all.getChild("outer_circle");
    }

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition all = partdefinition.addOrReplaceChild("all",
				CubeListBuilder.create().texOffs(-256, 0).addBox(-128.0F, 0.0F, -128.0F, 256.0F, 0.0F, 256.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition inner = all.addOrReplaceChild("inner_circle", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		inner.addOrReplaceChild("inner_0", CubeListBuilder.create().texOffs(-14, 320).addBox(-1.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-5.0F, 0.0F, 98.0F));
		inner.addOrReplaceChild("inner_1", CubeListBuilder.create().texOffs(52, 272).addBox(-1.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-43.0F, 0.0F, 88.0F, 0.0000F, -0.3927F, 0.0000F));
		inner.addOrReplaceChild("inner_2", CubeListBuilder.create().texOffs(30, 304).addBox(-1.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-73.0F, 0.0F, 66.0F, 0.0000F, -0.7854F, 0.0000F));
		inner.addOrReplaceChild("inner_3", CubeListBuilder.create().texOffs(30, 256).addBox(-1.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-92.0F, 0.0F, 33.0F, 0.0000F, -1.1781F, 0.0000F));
		inner.addOrReplaceChild("inner_4", CubeListBuilder.create().texOffs(30, 272).addBox(-1.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-98.0F, 0.0F, -7.0F, 0.0000F, -1.5708F, 0.0000F));
		inner.addOrReplaceChild("inner_5", CubeListBuilder.create().texOffs(8, 304).addBox(-1.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-89.0F, 0.0F, -43.0F, 0.0000F, -1.9635F, 0.0000F));
		inner.addOrReplaceChild("inner_6", CubeListBuilder.create().texOffs(74, 288).addBox(-1.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-66.0F, 0.0F, -74.0F, 0.0000F, -2.3562F, 0.0000F));
		inner.addOrReplaceChild("inner_7", CubeListBuilder.create().texOffs(52, 304).addBox(-1.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-37.0F, 0.0F, -93.0F, 0.0000F, -2.7489F, 0.0000F));
		inner.addOrReplaceChild("inner_8", CubeListBuilder.create().texOffs(8, 288).addBox(-1.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.0F, 0.0F, -99.0F, 0.0000F, -3.1416F, 0.0000F));
		inner.addOrReplaceChild("inner_9", CubeListBuilder.create().texOffs(8, 256).addBox(-11.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(43.0F, 0.0F, 88.0F, 0.0000F, 0.3927F, 0.0000F));
		inner.addOrReplaceChild("inner_10", CubeListBuilder.create().texOffs(-14, 304).addBox(-11.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(73.0F, 0.0F, 66.0F, 0.0000F, 0.7854F, 0.0000F));
		inner.addOrReplaceChild("inner_11", CubeListBuilder.create().texOffs(26, 320).addBox(-11.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(92.0F, 0.0F, 33.0F, 0.0000F, 1.1781F, 0.0000F));
		inner.addOrReplaceChild("inner_12", CubeListBuilder.create().texOffs(30, 304).addBox(-11.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(98.0F, 0.0F, -7.0F, 0.0000F, 1.5708F, 0.0000F));
		inner.addOrReplaceChild("inner_13", CubeListBuilder.create().texOffs(74, 256).addBox(-11.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(89.0F, 0.0F, -43.0F, 0.0000F, 1.9635F, 0.0000F));
		inner.addOrReplaceChild("inner_14", CubeListBuilder.create().texOffs(74, 288).addBox(-11.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(66.0F, 0.0F, -74.0F, 0.0000F, 2.3562F, 0.0000F));
		inner.addOrReplaceChild("inner_15", CubeListBuilder.create().texOffs(-14, 272).addBox(-11.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(37.0F, 0.0F, -93.0F, 0.0000F, 2.7489F, 0.0000F));

		PartDefinition outer = all.addOrReplaceChild("outer_circle", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		outer.addOrReplaceChild("outer_0", CubeListBuilder.create().texOffs(30, 256).addBox(-1.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-5.0F, 0.0F, 131.0F));
		outer.addOrReplaceChild("outer_1", CubeListBuilder.create().texOffs(-14, 304).addBox(-1.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-55.0F, 0.0F, 119.0F, 0.0000F, -0.3927F, 0.0000F));
		outer.addOrReplaceChild("outer_2", CubeListBuilder.create().texOffs(74, 288).addBox(-1.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-96.0F, 0.0F, 90.0F, 0.0000F, -0.7854F, 0.0000F));
		outer.addOrReplaceChild("outer_3", CubeListBuilder.create().texOffs(52, 288).addBox(-1.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-124.0F, 0.0F, 45.0F, 0.0000F, -1.1781F, 0.0000F));
		outer.addOrReplaceChild("outer_4", CubeListBuilder.create().texOffs(74, 256).addBox(-1.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-132.0F, 0.0F, -7.0F, 0.0000F, -1.5708F, 0.0000F));
		outer.addOrReplaceChild("outer_5", CubeListBuilder.create().texOffs(-14, 256).addBox(-1.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-120.0F, 0.0F, -55.0F, 0.0000F, -1.9635F, 0.0000F));
		outer.addOrReplaceChild("outer_6", CubeListBuilder.create().texOffs(74, 320).addBox(-1.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-89.0F, 0.0F, -97.0F, 0.0000F, -2.3562F, 0.0000F));
		outer.addOrReplaceChild("outer_7", CubeListBuilder.create().texOffs(8, 304).addBox(-1.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-48.0F, 0.0F, -123.0F, 0.0000F, -2.7489F, 0.0000F));
		outer.addOrReplaceChild("outer_8", CubeListBuilder.create().texOffs(30, 304).addBox(-1.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.0F, 0.0F, -131.0F, 0.0000F, -3.1416F, 0.0000F));
		outer.addOrReplaceChild("outer_9", CubeListBuilder.create().texOffs(8, 288).addBox(-9.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(48.0F, 0.0F, -123.0F, 0.0000F, 2.7489F, 0.0000F));
		outer.addOrReplaceChild("outer_10", CubeListBuilder.create().texOffs(74, 256).addBox(-9.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(89.0F, 0.0F, -97.0F, 0.0000F, 2.3562F, 0.0000F));
		outer.addOrReplaceChild("outer_11", CubeListBuilder.create().texOffs(8, 304).addBox(-9.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(120.0F, 0.0F, -55.0F, 0.0000F, 1.9635F, 0.0000F));
		outer.addOrReplaceChild("outer_12", CubeListBuilder.create().texOffs(8, 288).addBox(-9.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(132.0F, 0.0F, -7.0F, 0.0000F, 1.5708F, 0.0000F));
		outer.addOrReplaceChild("outer_13", CubeListBuilder.create().texOffs(52, 272).addBox(-9.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(124.0F, 0.0F, 45.0F, 0.0000F, 1.1781F, 0.0000F));
		outer.addOrReplaceChild("outer_14", CubeListBuilder.create().texOffs(30, 288).addBox(-9.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(96.0F, 0.0F, 90.0F, 0.0000F, 0.7854F, 0.0000F));
		outer.addOrReplaceChild("outer_15", CubeListBuilder.create().texOffs(74, 256).addBox(-9.0F, 0.0F, -1.0F, 10.0F, 0.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(55.0F, 0.0F, 119.0F, 0.0000F, 0.3927F, 0.0000F));

		return LayerDefinition.create(meshdefinition, 512, 334);
	}

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
            float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        this.animate(entity.spinState, RitualCircleAnimations.SPIN, ageInTicks, entity.getSpinSpeed());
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
