package com.k1sak1.goetyawaken.client.renderer;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.common.entities.projectiles.FangTrapArrow;

import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FangTrapArrowRenderer extends ArrowRenderer<FangTrapArrow> {

    private static final ResourceLocation TEXTURE = GoetyAwaken
            .location("textures/entity/projectiles/fang_trap_arrow.png");

    public FangTrapArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(FangTrapArrow entity) {
        return TEXTURE;
    }
}
