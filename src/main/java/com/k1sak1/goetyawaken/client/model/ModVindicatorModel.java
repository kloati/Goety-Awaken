package com.k1sak1.goetyawaken.client.model;

import net.minecraft.client.model.IllagerModel;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.client.model.geom.ModelPart;

public class ModVindicatorModel<T extends Vindicator> extends IllagerModel<T> {

    public ModVindicatorModel(ModelPart root) {
        super(root);
    }
}
