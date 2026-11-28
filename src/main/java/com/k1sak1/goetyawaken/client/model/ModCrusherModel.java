package com.k1sak1.goetyawaken.client.model;

import com.Polarice3.Goety.client.render.model.CrusherModel;
import net.minecraft.world.entity.Mob;
import net.minecraft.client.model.geom.ModelPart;

public class ModCrusherModel<T extends Mob> extends CrusherModel<T> {

    public ModCrusherModel(ModelPart root) {
        super(root);
    }
}
