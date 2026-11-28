package com.k1sak1.goetyawaken.client.renderer.undead.zombie;

import com.k1sak1.goetyawaken.client.model.RoyalguardModel;
import com.k1sak1.goetyawaken.client.ClientEventHandler;
import com.k1sak1.goetyawaken.common.entities.ally.undead.zombie.ZombieRoyalGuardServant;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.resources.ResourceLocation;

public class ZombieRoyalGuardServantRenderer
        extends MobRenderer<ZombieRoyalGuardServant, RoyalguardModel<ZombieRoyalGuardServant>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("goety",
            "textures/entity/servants/zombie/blackguard_illager.png");

    public ZombieRoyalGuardServantRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn,
                new RoyalguardModel<>(renderManagerIn.bakeLayer(ClientEventHandler.ROYALGUARD_LAYER)), 0.5F);
        this.addLayer(new CustomHeadLayer<ZombieRoyalGuardServant, RoyalguardModel<ZombieRoyalGuardServant>>(this,
                renderManagerIn.getModelSet(), renderManagerIn.getItemInHandRenderer()));
    }

    @Override
    public ResourceLocation getTextureLocation(ZombieRoyalGuardServant entity) {
        return TEXTURE;
    }
}
