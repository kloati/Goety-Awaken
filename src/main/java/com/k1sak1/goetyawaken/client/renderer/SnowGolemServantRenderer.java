package com.k1sak1.goetyawaken.client.renderer;

import com.k1sak1.goetyawaken.client.renderer.layers.SnowGolemHeadLayer;
import com.k1sak1.goetyawaken.common.entities.ally.SnowGolemServant;
import net.minecraft.client.model.SnowGolemModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SnowGolemServantRenderer
        extends MobRenderer<SnowGolemServant, SnowGolemModel<SnowGolemServant>> {
    private static final ResourceLocation SNOW_TEXTURE = new ResourceLocation("textures/entity/snow_golem.png");
    private static final ResourceLocation POWDER_TEXTURE = new ResourceLocation("goetyawaken",
            "textures/entity/snow_golem_servant_powder.png");

    public SnowGolemServantRenderer(EntityRendererProvider.Context context) {
        super(context, new SnowGolemModel<>(context.bakeLayer(ModelLayers.SNOW_GOLEM)), 0.5F);
        this.addLayer(new SnowGolemHeadLayer(this, context.getBlockRenderDispatcher()));
    }

    @Override
    public ResourceLocation getTextureLocation(SnowGolemServant golem) {
        return golem.isPowderBody() ? POWDER_TEXTURE : SNOW_TEXTURE;
    }
}
