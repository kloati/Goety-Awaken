package com.k1sak1.goetyawaken.client.model;

import com.Polarice3.Goety.client.render.model.SkeletonVillagerModel;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.k1sak1.goetyawaken.GoetyAwaken;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class SkeletonPillagerArmorModel<T extends Owned> extends SkeletonVillagerModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(GoetyAwaken.location("skeleton_pillager_armor"), "main");

    public SkeletonPillagerArmorModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition headBone = partdefinition.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition bodyBone = partdefinition.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("clothes", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("headwear", CubeListBuilder.create(), PartPose.ZERO);
        headBone.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        headBone.addOrReplaceChild("collar", CubeListBuilder.create(), PartPose.ZERO);
        bodyBone.addOrReplaceChild("clothes", CubeListBuilder.create(), PartPose.ZERO);



        PartDefinition head = partdefinition.addOrReplaceChild("plate_head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("helmet", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-5.0F, -11.0F, -5.0F, 10.0F, 5.0F, 10.0F, new CubeDeformation(0.0F)),
                PartPose.ZERO);
        head.addOrReplaceChild("wing_left", CubeListBuilder.create()
                .texOffs(66, 36).addBox(-2.0F, 0.0F, -4.0F, 2.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(5.0F, -6.0F, 0.0F, 0.0F, 0.0F, -0.7854F));
        head.addOrReplaceChild("brim", CubeListBuilder.create()
                .texOffs(66, 34).addBox(-5.0F, 0.0F, -2.0F, 10.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -6.0F, 5.0F, 0.7854F, 0.0F, 0.0F));
        head.addOrReplaceChild("wing_right", CubeListBuilder.create()
                .texOffs(77, 46).addBox(0.0F, 0.0F, -5.0F, 2.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-5.0F, -6.0F, 1.0F, 0.0F, 0.0F, 0.7854F));

        PartDefinition body = partdefinition.addOrReplaceChild("plate_body", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("plate", CubeListBuilder.create()
                .texOffs(0, 47).addBox(-4.0F, 8.0F, -3.0F, 8.0F, 8.0F, 6.0F, new CubeDeformation(0.1F)),
                PartPose.ZERO);

        PartDefinition clothes = partdefinition.addOrReplaceChild("plate_clothes", CubeListBuilder.create(), PartPose.ZERO);
        clothes.addOrReplaceChild("coat", CubeListBuilder.create()
                .texOffs(76, 1).addBox(-4.0F, -3.0F, -3.0F, 8.0F, 8.0F, 6.0F, new CubeDeformation(0.05F)),
                PartPose.ZERO);

        return LayerDefinition.create(meshdefinition, 104, 64);
    }
}