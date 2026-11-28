package com.k1sak1.goetyawaken.client.renderer.illager;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.common.entities.ally.undead.BoundFangMaster;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class BoundFangMasterRenderer extends AbstractFangMasterRenderer<BoundFangMaster> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/mob/illager/fang_master/bound_fang_master.png");
    private static final ResourceLocation CASTING_TEXTURE = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/mob/illager/fang_master/bound_fang_master_casting.png");

    public BoundFangMasterRenderer(EntityRendererProvider.Context context) {
        super(context, true);
    }

    @Override
    public ResourceLocation getTextureLocation(BoundFangMaster entity) {
        return entity.isCastingSpell() ? CASTING_TEXTURE : TEXTURE;
    }
}
