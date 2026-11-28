package com.k1sak1.goetyawaken.client.renderer.undead;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.model.undead.BlastingWraithModel;
import com.k1sak1.goetyawaken.client.renderer.layers.BlastingWraithGlowLayer;
import com.k1sak1.goetyawaken.common.entities.neutral.BlastingWraith;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;

public class BlastingWraithRenderer extends MobRenderer<BlastingWraith, BlastingWraithModel<BlastingWraith>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/projectiles/blasting_wraith/blasting_wraith.png");
    private static final ResourceLocation VOID_TEXTURE = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/projectiles/blasting_wraith/blasting_wraith_void.png");
    private static final ResourceLocation WILD_TEXTURE = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/projectiles/blasting_wraith/blasting_wraith_wild.png");
    private static final ResourceLocation NETHER_TEXTURE = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/projectiles/blasting_wraith/blasting_wraith_nether.png");
    private static final ResourceLocation NAMELESS_TEXTURE = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/projectiles/blasting_wraith/blasting_wraith_nameless.png");

    public BlastingWraithRenderer(EntityRendererProvider.Context context) {
        super(context,
                new BlastingWraithModel<>(
                        context.bakeLayer(com.k1sak1.goetyawaken.client.ClientEventHandler.BLASTING_WRAITH_LAYER)),
                0.5F);
        this.addLayer(new BlastingWraithGlowLayer<>(this));
    }

    @Override
    public void render(BlastingWraith entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Nullable
    @Override
    protected RenderType getRenderType(BlastingWraith entity, boolean bodyVisible, boolean translucent,
            boolean glowing) {
        return RenderType.entityTranslucent(this.getTextureLocation(entity));
    }

    @Override
    public ResourceLocation getTextureLocation(BlastingWraith entity) {
        return switch (entity.getVariant()) {
            case VOID -> VOID_TEXTURE;
            case WILD -> WILD_TEXTURE;
            case NETHER -> NETHER_TEXTURE;
            case NAMELESS -> NAMELESS_TEXTURE;
            default -> TEXTURE;
        };
    }
}
