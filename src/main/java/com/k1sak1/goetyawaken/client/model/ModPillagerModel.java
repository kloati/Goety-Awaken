package com.k1sak1.goetyawaken.client.model;

import net.minecraft.client.model.IllagerModel;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.client.model.geom.ModelPart;

public class ModPillagerModel<T extends Pillager> extends IllagerModel<T> {

    public ModPillagerModel(ModelPart root) {
        super(root);
    }
}
