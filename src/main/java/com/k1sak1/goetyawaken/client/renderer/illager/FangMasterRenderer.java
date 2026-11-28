package com.k1sak1.goetyawaken.client.renderer.illager;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.FangMaster;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class FangMasterRenderer extends AbstractFangMasterRenderer<FangMaster> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/mob/illager/fang_master/fang_master.png");

    public FangMasterRenderer(EntityRendererProvider.Context context) {
        super(context, false);
    }

    @Override
    public ResourceLocation getTextureLocation(FangMaster entity) {
        return TEXTURE;
    }
}
