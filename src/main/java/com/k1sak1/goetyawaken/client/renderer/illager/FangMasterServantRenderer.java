package com.k1sak1.goetyawaken.client.renderer.illager;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.common.entities.ally.illager.FangMasterServant;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class FangMasterServantRenderer extends AbstractFangMasterRenderer<FangMasterServant> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/mob/illager/fang_master/fang_master_servant.png");

    public FangMasterServantRenderer(EntityRendererProvider.Context context) {
        super(context, false);
    }

    @Override
    public ResourceLocation getTextureLocation(FangMasterServant entity) {
        return TEXTURE;
    }
}
