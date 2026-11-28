package com.k1sak1.goetyawaken.client.model;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.Polarice3.Goety.client.render.model.IllagerServantModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.LivingEntity;

public class PillagerServantArmorModel<T extends LivingEntity> extends IllagerServantModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(GoetyAwaken.location("pillager_servant_armor"), "main");

    public PillagerServantArmorModel(ModelPart root) {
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
        PartDefinition helmet = head.addOrReplaceChild("helmet", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-5.0F, -11.0F, -5.0F, 10.0F, 5.0F, 10.0F, new CubeDeformation(0.0F)),
                PartPose.ZERO);
        helmet.addOrReplaceChild("wing_left", CubeListBuilder.create()
                .texOffs(77, 23).addBox(0.0F, 0.0F, -4.5F, 2.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-5.0F, -6.0F, 0.5F, 0.0F, 0.0F, 0.7854F));
        helmet.addOrReplaceChild("brim", CubeListBuilder.create()
                .texOffs(62, 21).addBox(-5.0F, 0.0F, -2.0F, 10.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -6.0F, 5.0F, 0.7854F, 0.0F, 0.0F));
        helmet.addOrReplaceChild("wing_right", CubeListBuilder.create()
                .texOffs(77, 33).addBox(0.0F, 0.0F, -4.5F, 2.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(5.0F, -6.0F, 0.5F, 0.0F, 0.0F, -0.7854F));

        PartDefinition body = partdefinition.addOrReplaceChild("plate_body", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("plate", CubeListBuilder.create()
                .texOffs(0, 47).addBox(-4.0F, 9.0F, -3.0F, 8.0F, 8.0F, 6.0F, new CubeDeformation(0.5F)),
                PartPose.ZERO);

        return LayerDefinition.create(meshdefinition, 104, 64);
    }
}