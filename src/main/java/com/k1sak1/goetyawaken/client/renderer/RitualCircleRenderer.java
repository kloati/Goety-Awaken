package com.k1sak1.goetyawaken.client.renderer;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.model.RitualCircleModel;
import com.k1sak1.goetyawaken.common.entities.util.RitualCircle;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class RitualCircleRenderer<T extends RitualCircle> extends EntityRenderer<T> {

    private static final ResourceLocation[] TEXTURES = {
            new ResourceLocation(GoetyAwaken.MODID, "textures/entity/misc/ritual_circle.png"),
            new ResourceLocation(GoetyAwaken.MODID, "textures/entity/misc/prophet_aura_circle.png")
    };

    private final RitualCircleModel<T> model;

    public RitualCircleRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new RitualCircleModel<>(context.bakeLayer(RitualCircleModel.LAYER_LOCATION));
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        float alpha = Mth.clamp(entity.getAlpha(), 0.0F, 1.0F);
        if (alpha <= 0.01F) {
            return;
        }
        LivingEntity owner = entity.getOwner();
        if (owner != null && entity.isFollowOwner()) {
            poseStack.translate(
                    Mth.lerp(partialTicks, owner.xo, owner.getX()) - Mth.lerp(partialTicks, entity.xo, entity.getX()),
                    Mth.lerp(partialTicks, owner.yo, owner.getY()) - Mth.lerp(partialTicks, entity.yo, entity.getY()),
                    Mth.lerp(partialTicks, owner.zo, owner.getZ()) - Mth.lerp(partialTicks, entity.zo, entity.getZ()));
        }
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.55F, 0.0F);
        float scale = Math.max(0.01F, entity.getScale()) * expandScale(entity, partialTicks);
        poseStack.scale(scale, 1.0F, scale);
        float[] tint = DecalTint.of(entity.getColor());
        ResourceLocation texture = textureFor(entity);
        this.model.setupAnim(entity, 0.0F, 0.0F, entity.tickCount + partialTicks, 0.0F, 0.0F);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(texture));
        this.model.renderToBuffer(poseStack, consumer, 0xF000F0, OverlayTexture.NO_OVERLAY, tint[0], tint[1],
                tint[2], alpha);
        VertexConsumer glow = buffer.getBuffer(ModRenderTypes.entityEmissiveAlphaGlow(texture));
        this.model.renderToBuffer(poseStack, glow, 0xF000F0, OverlayTexture.NO_OVERLAY, tint[0], tint[1], tint[2],
                Math.min(1.0F, alpha * 1.2F));
        poseStack.popPose();
    }

    private static float expandScale(RitualCircle entity, float partialTicks) {
        int expandTicks = entity.getExpandTicks();
        if (expandTicks <= 0) {
            return 1.0F;
        }
        float progress = Mth.clamp((entity.tickCount + partialTicks) / (float) expandTicks, 0.0F, 1.0F);
        float smooth = progress * progress * (3.0F - 2.0F * progress);
        return 0.15F + 0.85F * smooth;
    }

    private static ResourceLocation textureFor(RitualCircle circle) {
        int style = Mth.clamp(circle.getStyle(), 0, TEXTURES.length - 1);
        return TEXTURES[style];
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return textureFor(entity);
    }
}
