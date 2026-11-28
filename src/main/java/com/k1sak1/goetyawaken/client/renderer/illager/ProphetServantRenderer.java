package com.k1sak1.goetyawaken.client.renderer.illager;

import com.k1sak1.goetyawaken.client.renderer.AbstractProphetRenderer;
import com.k1sak1.goetyawaken.client.renderer.ProphetRenderTextures;
import com.k1sak1.goetyawaken.common.entities.ally.illager.ProphetServant;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class ProphetServantRenderer<T extends ProphetServant> extends AbstractProphetRenderer<T> {

    public ProphetServantRenderer(EntityRendererProvider.Context context) {
        super(context, entity -> entity.prophetIsSecondPhase() ? ProphetRenderTextures.GLOW_STAGE2
                : ProphetRenderTextures.GLOW_STAGE1);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return entity.prophetIsSecondPhase() ? ProphetRenderTextures.SERVANT_STAGE2
                : ProphetRenderTextures.SERVANT_STAGE1;
    }
}
