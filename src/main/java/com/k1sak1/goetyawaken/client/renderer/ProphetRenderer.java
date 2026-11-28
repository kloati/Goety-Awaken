package com.k1sak1.goetyawaken.client.renderer;

import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.Prophet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class ProphetRenderer<T extends Prophet> extends AbstractProphetRenderer<T> {

    protected static final ResourceLocation TEXTURE_STAGE1 = ProphetRenderTextures.HOSTILE_STAGE1;
    protected static final ResourceLocation TEXTURE_STAGE2 = ProphetRenderTextures.HOSTILE_STAGE2;
    protected static final ResourceLocation GLOW_STAGE1 = ProphetRenderTextures.GLOW_STAGE1;
    protected static final ResourceLocation GLOW_STAGE2 = ProphetRenderTextures.GLOW_STAGE2;

    public ProphetRenderer(EntityRendererProvider.Context context) {
        super(context, entity -> entity.prophetIsSecondPhase() ? GLOW_STAGE2 : GLOW_STAGE1);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return entity.prophetIsSecondPhase() ? TEXTURE_STAGE2 : TEXTURE_STAGE1;
    }
}
