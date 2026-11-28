package com.k1sak1.goetyawaken.client.renderer.ally.Integration;

import com.Polarice3.Goety.client.render.model.IllagerServantModel;
import com.k1sak1.goetyawaken.common.entities.ally.Integration.ImitatorServant;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ImitatorServantEyesLayer extends EyesLayer<ImitatorServant, IllagerServantModel<ImitatorServant>> {
    private static final RenderType IMITATOR_EYES = RenderType.eyes(new ResourceLocation("imitator",
            "textures/entity/illager/imitator_eyes.png"));

    public ImitatorServantEyesLayer(RenderLayerParent<ImitatorServant, IllagerServantModel<ImitatorServant>> parent) {
        super(parent);
    }

    @Override
    public RenderType renderType() {
        return IMITATOR_EYES;
    }
}
