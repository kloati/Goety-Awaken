package com.k1sak1.goetyawaken.client.renderer.undead;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.ClientEventHandler;
import com.k1sak1.goetyawaken.client.model.undead.BoundPreacherModel;
import com.k1sak1.goetyawaken.common.entities.ally.undead.BoundPreacher;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class BoundPreacherRenderer extends MobRenderer<BoundPreacher, BoundPreacherModel<BoundPreacher>> {
    private static final ResourceLocation BOUND_PREACHER = GoetyAwaken
            .location("textures/entity/mob/undead/bound/bound_preacher.png");
    private static final ResourceLocation BOUND_PREACHER_CASTING = GoetyAwaken
            .location("textures/entity/mob/undead/bound/bound_preacher_casting.png");

    public BoundPreacherRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn,
                new BoundPreacherModel<>(renderManagerIn.bakeLayer(ClientEventHandler.BOUND_PREACHER_LAYER)),
                0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(BoundPreacher entity) {
        if (entity.isCastingSpell()) {
            return BOUND_PREACHER_CASTING;
        }
        return BOUND_PREACHER;
    }

    @Override
    protected void scale(BoundPreacher entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
        float f = 0.9375F;
        matrixStackIn.scale(f, f, f);
    }

    @Override
    protected void setupRotations(BoundPreacher pEntityLiving, PoseStack pMatrixStack, float pAgeInTicks,
            float pRotationYaw, float pPartialTicks) {
        super.setupRotations(pEntityLiving, pMatrixStack, pAgeInTicks, pRotationYaw,
                pPartialTicks);
        float f = pEntityLiving.getSwimAmount(pPartialTicks);
        if (f > 0.0F) {
            pMatrixStack.mulPose(
                    Axis.XP.rotationDegrees(Mth.lerp(f, pEntityLiving.getXRot(), -10.0F -
                            pEntityLiving.getXRot())));
        }
    }
}
