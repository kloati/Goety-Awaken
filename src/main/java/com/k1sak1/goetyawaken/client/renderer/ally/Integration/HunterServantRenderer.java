package com.k1sak1.goetyawaken.client.renderer.ally.Integration;

import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.k1sak1.goetyawaken.client.model.ally.Integration.HunterServantModel;
import com.k1sak1.goetyawaken.common.entities.ally.Integration.HunterServant;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HunterServantRenderer extends MobRenderer<HunterServant, HunterServantModel<HunterServant>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("hunters_return",
            "textures/entity/hunter/hunter.png");
    private static final ResourceLocation SLEEP_TEXTURE = new ResourceLocation("hunters_return",
            "textures/entity/hunter/hunter_sleep.png");

    public HunterServantRenderer(EntityRendererProvider.Context context) {
        super(context, new HunterServantModel<>(context.bakeLayer(HunterServantModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    public ResourceLocation getTextureLocation(HunterServant entity) {
        return entity.isSleeping() ? SLEEP_TEXTURE : TEXTURE;
    }
}
