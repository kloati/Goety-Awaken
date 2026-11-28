package com.k1sak1.goetyawaken.client.model;

import com.Polarice3.Goety.client.render.model.SkeletonVillagerModel;
import com.Polarice3.Goety.common.entities.neutral.AbstractSkeletonPillager;
import net.minecraft.client.model.geom.ModelPart;

public class ModSkeletonPillagerModel<T extends AbstractSkeletonPillager> extends SkeletonVillagerModel<T> {

    public ModSkeletonPillagerModel(ModelPart root) {
        super(root);
    }
}
