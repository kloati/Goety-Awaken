package com.k1sak1.goetyawaken.client.renderer.illager;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.ClientEventHandler;
import com.k1sak1.goetyawaken.client.model.SoulBoundRoyalguardModel;
import com.k1sak1.goetyawaken.common.entities.ally.illager.SoulBoundRoyalguardServant;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.resources.ResourceLocation;

public class SoulBoundRoyalguardServantRenderer
        extends MobRenderer<SoulBoundRoyalguardServant, SoulBoundRoyalguardModel<SoulBoundRoyalguardServant>> {
    private static final ResourceLocation TEXTURE = GoetyAwaken
            .location("textures/entity/mob/illager/soul_bound_royalguard/soul_bound_royalguard_servant.png");

    public SoulBoundRoyalguardServantRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn,
                new SoulBoundRoyalguardModel<>(
                        renderManagerIn.bakeLayer(ClientEventHandler.SOUL_BOUND_ROYALGUARD_LAYER)),
                0.5F);
        this.addLayer(new CustomHeadLayer<SoulBoundRoyalguardServant, SoulBoundRoyalguardModel<SoulBoundRoyalguardServant>>(
                this, renderManagerIn.getModelSet(), renderManagerIn.getItemInHandRenderer()));
        this.addLayer(new SoulBoundRoyalguardGlowLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(SoulBoundRoyalguardServant entity) {
        return TEXTURE;
    }
}
