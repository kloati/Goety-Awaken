package com.k1sak1.goetyawaken.client.model;

import com.k1sak1.goetyawaken.GoetyAwaken;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.LivingEntity;

public class MountaineerServantArmorModel<T extends LivingEntity> extends com.Polarice3.Goety.client.render.model.MountaineerModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(GoetyAwaken.location("mountaineer_servant_armor"), "main");

    public MountaineerServantArmorModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition headBone = partdefinition.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition bodyBone = partdefinition.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("collar", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("nose", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("clothes", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("arms", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        headBone.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        headBone.addOrReplaceChild("collar", CubeListBuilder.create(), PartPose.ZERO);
        bodyBone.addOrReplaceChild("clothes", CubeListBuilder.create(), PartPose.ZERO);



        PartDefinition head = partdefinition.addOrReplaceChild("plate_head", CubeListBuilder.create(), PartPose.ZERO);

        PartDefinition body = partdefinition.addOrReplaceChild("plate_body", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("back_pack", CubeListBuilder.create()
                .texOffs(34, 3).addBox(-3.5F, 0.0F, 2.6F, 7.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.ZERO);
        body.addOrReplaceChild("strap_right", CubeListBuilder.create()
                .texOffs(74, 31).addBox(3.5F, 6.0F, 2.6F, 2.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.ZERO);
        body.addOrReplaceChild("strap_left", CubeListBuilder.create()
                .texOffs(74, 48).addBox(-5.5F, 3.0F, 2.6F, 2.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.ZERO);

        PartDefinition leftArm = partdefinition.addOrReplaceChild("plate_left_arm", CubeListBuilder.create(), PartPose.offset(4.0F, 2.0F, 0.0F));
        leftArm.addOrReplaceChild("plate", CubeListBuilder.create()
                .texOffs(64, 18).addBox(0.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.5F)),
                PartPose.ZERO);
        leftArm.addOrReplaceChild("guard", CubeListBuilder.create()
                .texOffs(77, 11).addBox(0.0F, 4.0F, 0.0F, 4.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.ZERO);

        PartDefinition rightArm = partdefinition.addOrReplaceChild("plate_right_arm", CubeListBuilder.create(), PartPose.offset(-4.0F, 2.0F, 0.0F));
        rightArm.addOrReplaceChild("plate", CubeListBuilder.create()
                .texOffs(64, 18).mirror().addBox(-4.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.5F)).mirror(false),
                PartPose.ZERO);
        rightArm.addOrReplaceChild("guard", CubeListBuilder.create()
                .texOffs(96, 11).addBox(-4.0F, 4.0F, 0.0F, 4.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.ZERO);

        return LayerDefinition.create(meshdefinition, 114, 64);
    }
}