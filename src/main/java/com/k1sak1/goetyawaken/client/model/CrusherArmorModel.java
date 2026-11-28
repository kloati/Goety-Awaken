package com.k1sak1.goetyawaken.client.model;

import com.Polarice3.Goety.client.render.model.CrusherModel;
import com.k1sak1.goetyawaken.GoetyAwaken;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.Mob;

public class CrusherArmorModel<T extends Mob> extends CrusherModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new net.minecraft.resources.ResourceLocation(GoetyAwaken.MODID, "crusher_armor"), "main");

    public CrusherArmorModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition headBone = partdefinition.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition bodyBone = partdefinition.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("clothes", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        headBone.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        headBone.addOrReplaceChild("collar", CubeListBuilder.create(), PartPose.ZERO);
        bodyBone.addOrReplaceChild("clothes", CubeListBuilder.create(), PartPose.ZERO);



        PartDefinition head = partdefinition.addOrReplaceChild("plate_head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("helmet", CubeListBuilder.create()
                .texOffs(62, 46).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(1.0F)),
                PartPose.ZERO);

        PartDefinition body = partdefinition.addOrReplaceChild("plate_body", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("plate_left", CubeListBuilder.create()
                .texOffs(85, 24).addBox(-5.0F, 3.0F, -4.0F, 4.0F, 3.0F, 0.0F, new CubeDeformation(0.5F)),
                PartPose.ZERO);
        body.addOrReplaceChild("plate_right", CubeListBuilder.create()
                .texOffs(77, 24).addBox(1.0F, 3.0F, -4.0F, 4.0F, 3.0F, 0.0F, new CubeDeformation(0.5F)),
                PartPose.ZERO);

        return LayerDefinition.create(meshdefinition, 94, 64);
    }
}