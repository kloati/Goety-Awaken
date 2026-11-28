package com.k1sak1.goetyawaken.client.renderer;

import com.Polarice3.Goety.client.render.ModRenderType;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.ClientEventHandler;
import com.k1sak1.goetyawaken.client.events.ProphetHaloTrails;
import com.k1sak1.goetyawaken.client.model.ProphetModel;
import com.k1sak1.goetyawaken.client.renderer.trail.HaloTrailView;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.IProphet;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.Prophet;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.function.Function;

public abstract class AbstractProphetRenderer<T extends Mob & IProphet> extends MobRenderer<T, ProphetModel<T>> {

    protected static final ResourceLocation DEATH_DISSOLVE_STAGE1 = GoetyAwaken
            .location("textures/entity/mob/illager/prophet/prophet_death_dissolve_1.png");
    protected static final ResourceLocation DEATH_DISSOLVE_STAGE2 = GoetyAwaken
            .location("textures/entity/mob/illager/prophet/prophet_death_dissolve_2.png");

    private final HaloTrailView haloTrailView = new HaloTrailView();

    protected AbstractProphetRenderer(EntityRendererProvider.Context context,
            Function<T, ResourceLocation> glowTexture) {
        super(context, new ProphetModel<>(context.bakeLayer(ClientEventHandler.PROPHET_LAYER)), 0.63F);
        this.addLayer(new ProphetGlowLayer<>(this, glowTexture));
        this.addLayer(new ProphetItemLayer<>(this, context.getItemRenderer()));
        this.addLayer(new ProphetHaloTrailLayer<>(this));
    }

    @Override
    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource bufferSource, int packedLight) {
        this.haloTrailView.update(entity, partialTicks, poseStack);
        if (entity.isDeadOrDying() && entity.deathTime > 0) {
            this.renderDeath(entity, partialTicks, poseStack, bufferSource, packedLight);
            return;
        }
        this.model.deathVisualTicks = -1.0F;
        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    @Override
    protected float getFlipDegrees(T entity) {
        return 0.0F;
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTick) {
        float scale = 1.26F;
        if (entity.isDeadOrDying() && entity.deathTime > 0) {
            float progress = Prophet.deathBreakupProgress(entity.deathTime + partialTick);
            scale *= 1.0F - 0.25F * progress * progress;
        }
        poseStack.scale(scale, scale, scale);
    }

    private void renderDeath(T entity, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource,
            int packedLight) {
        float visualTicks = entity.deathTime + partialTicks;
        if (visualTicks >= Prophet.DEATH_TOTAL_TICKS) {
            return;
        }
        float progress = Prophet.deathBreakupProgress(visualTicks);
        this.model.deathVisualTicks = visualTicks;
        float bodyRot = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float bob = this.getBob(entity, partialTicks);
        float headYaw = Mth.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot) - bodyRot;
        float headPitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        poseStack.pushPose();
        this.setupRotations(entity, poseStack, bob, bodyRot, partialTicks);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        this.scale(entity, poseStack, partialTicks);
        poseStack.translate(0.0D, -1.501D, 0.0D);
        this.model.setupAnim(entity, 0.0F, 0.0F, bob, headYaw, headPitch);
        float dissolve = Mth.clamp(Math.max(progress, 0.004F), 0.0F, 1.0F);
        ResourceLocation dissolveTexture = entity.prophetIsSecondPhase() ? DEATH_DISSOLVE_STAGE2
                : DEATH_DISSOLVE_STAGE1;
        VertexConsumer dissolveConsumer = bufferSource
                .getBuffer(RenderType.dragonExplosionAlpha(dissolveTexture));
        this.model.renderToBuffer(poseStack, dissolveConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F,
                1.0F, 1.0F);
        this.model.renderToBuffer(poseStack, dissolveConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F,
                1.0F, dissolve);
        VertexConsumer bodyConsumer = bufferSource
                .getBuffer(RenderType.entityDecal(this.getTextureLocation(entity)));
        this.model.renderToBuffer(poseStack, bodyConsumer, packedLight,
                OverlayTexture.pack(0.0F, entity.hurtTime > 0), 1.0F - progress, 1.0F - progress, 1.0F - progress,
                1.0F);
        float glow = 1.0F - Mth.clamp(visualTicks / (float) Prophet.DEATH_GLOW_FADE_TICKS, 0.0F, 1.0F);
        if (glow > 0.01F) {
            VertexConsumer glowConsumer = bufferSource.getBuffer(
                    ModRenderType.wraith(this.deathGlowTexture(entity)));
            this.model.renderToBuffer(poseStack, glowConsumer, LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, glow);
        }
        poseStack.popPose();
    }

    protected ResourceLocation deathGlowTexture(T entity) {
        return entity.prophetIsSecondPhase() ? ProphetRenderTextures.GLOW_STAGE2
                : ProphetRenderTextures.GLOW_STAGE1;
    }

    public static class ProphetGlowLayer<T extends Mob & IProphet> extends RenderLayer<T, ProphetModel<T>> {

        private final Function<T, ResourceLocation> glowTexture;

        public ProphetGlowLayer(RenderLayerParent<T, ProphetModel<T>> renderer,
                Function<T, ResourceLocation> glowTexture) {
            super(renderer);
            this.glowTexture = glowTexture;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, T entity,
                float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw,
                float headPitch) {
            if (entity.isInvisible()) {
                return;
            }
            VertexConsumer vertexConsumer = bufferSource.getBuffer(
                    ModRenderType.wraith(getTextureLocation(entity)));
            this.getParentModel().renderToBuffer(poseStack, vertexConsumer, LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        }

        @Override
        public ResourceLocation getTextureLocation(T entity) {
            return this.glowTexture.apply(entity);
        }
    }

    public static class ProphetHaloTrailLayer<T extends Mob & IProphet> extends RenderLayer<T, ProphetModel<T>> {

        private final AbstractProphetRenderer<T> renderer;

        public ProphetHaloTrailLayer(AbstractProphetRenderer<T> renderer) {
            super(renderer);
            this.renderer = renderer;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, T entity,
                float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw,
                float headPitch) {
            if (!entity.prophetIsAnimation(IProphet.PROPHET_BEAM)
                    && !entity.prophetIsAnimation(IProphet.PROPHET_BLAST_FIRE)) {
                return;
            }
            for (int i = 0; i < ProphetHaloTrails.HALO_COUNT; ++i) {
                if (!this.getParentModel().isHaloVisible(i)) {
                    ProphetHaloTrails.clear(entity, i);
                    continue;
                }
                PoseStack haloPose = new PoseStack();
                haloPose.last().pose().set(poseStack.last().pose());
                this.getParentModel().translateToHalo(i, haloPose);
                Vec3 haloWorld = this.renderer.haloTrailView.toWorld(haloPose);
                ProphetHaloTrails.capture(entity, i, haloWorld);
            }
        }
    }

    public static class ProphetItemLayer<T extends Mob & IProphet> extends RenderLayer<T, ProphetModel<T>> {

        private final ItemRenderer itemRenderer;

        public ProphetItemLayer(RenderLayerParent<T, ProphetModel<T>> renderer, ItemRenderer itemRenderer) {
            super(renderer);
            this.itemRenderer = itemRenderer;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, T entity,
                float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw,
                float headPitch) {
            if (!entity.prophetIsCasting() && !entity.prophetIsAnimation(IProphet.PROPHET_BOW)) {
                return;
            }
            ItemStack stack = entity.getMainHandItem();
            if (stack.isEmpty()) {
                return;
            }
            poseStack.pushPose();
            this.getParentModel().translateToHand(poseStack);
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.translate(0.0F, 0.125F, -0.75F);
            this.itemRenderer.renderStatic(entity, stack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, false, poseStack,
                    bufferSource, entity.level(), packedLight, OverlayTexture.NO_OVERLAY, entity.getId());
            poseStack.popPose();
        }
    }
}
