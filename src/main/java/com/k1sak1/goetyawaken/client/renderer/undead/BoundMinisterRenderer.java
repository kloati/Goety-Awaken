package com.k1sak1.goetyawaken.client.renderer.undead;

import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.common.entities.ally.undead.bound.AbstractBoundIllager;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.ClientEventHandler;
import com.k1sak1.goetyawaken.client.model.undead.BoundMinisterModel;
import com.k1sak1.goetyawaken.common.entities.ally.undead.BoundMinister;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import javax.annotation.Nullable;

public class BoundMinisterRenderer extends MobRenderer<BoundMinister, BoundMinisterModel<BoundMinister>> {
    private static final ResourceLocation BOUND_MINISTER = GoetyAwaken
            .location("textures/entity/mob/undead/bound/bound_minister.png");
    private static final ResourceLocation BOUND_MINISTER_CASTING = GoetyAwaken
            .location("textures/entity/mob/undead/bound/bound_minister_casting.png");

    public BoundMinisterRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn,
                new BoundMinisterModel<>(renderManagerIn.bakeLayer(ClientEventHandler.BOUND_MINISTER_LAYER)),
                0.5F);
        this.addLayer(new ItemInHandLayer<>(this, renderManagerIn.getItemInHandRenderer()) {
            public void render(PoseStack matrixStackIn, MultiBufferSource bufferIn, int packedLightIn,
                    BoundMinister entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks,
                    float ageInTicks, float netHeadYaw, float headPitch) {
                if (entitylivingbaseIn.getArmPose() != AbstractBoundIllager.BoundArmPose.CROSSED) {
                    super.render(matrixStackIn, bufferIn, packedLightIn, entitylivingbaseIn, limbSwing, limbSwingAmount,
                            partialTicks, ageInTicks, netHeadYaw, headPitch);
                }
            }
        });
        this.addLayer(new CustomHeadLayer<>(this,
                renderManagerIn.getModelSet(), renderManagerIn.getItemInHandRenderer()));
        this.addLayer(new HierarchicalArmorLayer<>(this, renderManagerIn));
    }

    protected void scale(BoundMinister entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
        matrixStackIn.scale(1.0F, 1.0F, 1.0F);
    }

    protected void setupRotations(BoundMinister pEntityLiving, PoseStack pMatrixStack, float pAgeInTicks,
            float pRotationYaw, float pPartialTicks) {
        super.setupRotations(pEntityLiving, pMatrixStack, pAgeInTicks, pRotationYaw, pPartialTicks);
        float f = pEntityLiving.getSwimAmount(pPartialTicks);
        if (f > 0.0F) {
            pMatrixStack.mulPose(
                    Axis.XP.rotationDegrees(Mth.lerp(f, pEntityLiving.getXRot(), -10.0F - pEntityLiving.getXRot())));
        }
    }

    @Nullable
    @Override
    protected RenderType getRenderType(BoundMinister boundMinister, boolean b, boolean b1, boolean b2) {
        if (boundMinister.deathTime > 0) {
            return RenderType.entityCutoutNoCull(this.getTextureLocation(boundMinister));
        }
        return super.getRenderType(boundMinister, b, b1, b2);
    }

    @Override
    public ResourceLocation getTextureLocation(BoundMinister entity) {
        if (entity.isCastingSpell()) {
            return BOUND_MINISTER_CASTING;
        }
        return BOUND_MINISTER;
    }
}
