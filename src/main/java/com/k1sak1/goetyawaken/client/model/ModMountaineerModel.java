package com.k1sak1.goetyawaken.client.model;

import com.k1sak1.goetyawaken.client.model.illager.MountaineerModel;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.Mountaineer;
import net.minecraft.client.model.geom.ModelPart;

public class ModMountaineerModel<T extends Mountaineer> extends MountaineerModel<T> {

    public ModMountaineerModel(ModelPart root) {
        super(root);
    }
}
