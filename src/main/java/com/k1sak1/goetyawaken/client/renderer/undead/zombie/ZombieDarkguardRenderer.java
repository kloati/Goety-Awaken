package com.k1sak1.goetyawaken.client.renderer.undead.zombie;

import com.k1sak1.goetyawaken.client.ClientEventHandler;
import com.k1sak1.goetyawaken.client.model.ZombieDarkguardModel;
import com.k1sak1.goetyawaken.common.entities.hostile.undead.zombie.ZombieDarkguard;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ZombieDarkguardRenderer extends MobRenderer<ZombieDarkguard, ZombieDarkguardModel> {
    private static final ResourceLocation BLACKGUARD_HOSTILE_TEXTURE = new ResourceLocation("goety",
            "textures/entity/servants/zombie/blackguard_hostile.png");

    public ZombieDarkguardRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn,
                new ZombieDarkguardModel(
                        renderManagerIn
                                .bakeLayer(ClientEventHandler.BLACKGUARD_LAYER)),
                0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(ZombieDarkguard entity) {
        return BLACKGUARD_HOSTILE_TEXTURE;
    }
}
