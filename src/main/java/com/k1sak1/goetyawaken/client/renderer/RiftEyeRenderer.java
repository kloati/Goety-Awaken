package com.k1sak1.goetyawaken.client.renderer;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.ClientEventHandler;
import com.k1sak1.goetyawaken.client.events.RiftEyeHaloTrails;
import com.k1sak1.goetyawaken.client.model.RiftEyeModel;
import com.k1sak1.goetyawaken.client.renderer.trail.HaloTrailView;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.RiftEye;
import com.k1sak1.goetyawaken.common.entities.projectiles.SulfurBeam;
import com.k1sak1.goetyawaken.utils.SulfurBeamRender;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class RiftEyeRenderer extends EntityRenderer<RiftEye> {

    private static final ResourceLocation TEXTURE = GoetyAwaken
            .location("textures/entity/mob/illager/prophet/prophet_stage2.png");

    private final RiftEyeModel<RiftEye> model;
    private final HaloTrailView haloTrailView = new HaloTrailView();

    public RiftEyeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new RiftEyeModel<>(context.bakeLayer(ClientEventHandler.RIFT_EYE_LAYER));
    }

    @Override
    public void render(RiftEye entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource bufferSource, int packedLight) {
        this.haloTrailView.update(entity, partialTicks, poseStack);
        Vec3 facing = entity.getRenderFacing(partialTicks);
        Vec3 base = new Vec3(Mth.lerp(partialTicks, entity.xo, entity.getX()),
                Mth.lerp(partialTicks, entity.yo, entity.getY()),
                Mth.lerp(partialTicks, entity.zo, entity.getZ()));
        Vec3 anchor = entity.getRenderPos(partialTicks);
        poseStack.pushPose();
        poseStack.translate(anchor.x - base.x, anchor.y - base.y, anchor.z - base.z);
        if (isBeamVisible(entity)) {
            Vec3 origin = entity.getEyeBeamOrigin(partialTicks);
            poseStack.pushPose();
            poseStack.translate(origin.x - anchor.x, origin.y - anchor.y, origin.z - anchor.z);
            float length = (float) SulfurBeamRender.traceLength(entity.level(), origin, facing,
                    SulfurBeamRender.MAX_DISTANCE);
            SulfurBeamRender.renderBeam(poseStack, bufferSource, facing, length,
                    beamWidthScale(entity, entity.getClientStageTick()), entity.level(), null,
                    this.entityRenderDispatcher.cameraOrientation());
            poseStack.popPose();
        }
        poseStack.pushPose();
        float aDeg = (float) Math.toDegrees(Math.atan2(facing.x, facing.z));
        float bDeg = (float) Math.toDegrees(-Math.asin(Mth.clamp(facing.y, -1.0D, 1.0D)));
        poseStack.mulPose(Axis.YP.rotationDegrees(aDeg));
        poseStack.mulPose(Axis.XP.rotationDegrees(bDeg));
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.scale(1.4F, 1.4F, 1.4F);
        poseStack.translate(0.0F, -0.375F, 0.0F);
        this.model.setupAnim(entity, 0.0F, 0.0F, entity.tickCount + partialTicks, 0.0F, 0.0F);
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F,
                1.0F, 1.0F);
        if (entity.getStage() <= 1 && !entity.isDecorative()) {
            for (int i = 0; i < RiftEyeHaloTrails.HALO_COUNT; ++i) {
                if (!this.model.isHaloVisible(i)) {
                    RiftEyeHaloTrails.clear(entity, i);
                    continue;
                }
                PoseStack haloPose = new PoseStack();
                haloPose.last().pose().set(poseStack.last().pose());
                this.model.translateToHalo(i, haloPose);
                Vec3 haloWorld = this.haloTrailView.toWorld(haloPose);
                RiftEyeHaloTrails.capture(entity, i, haloWorld);
            }
        }
        poseStack.popPose();
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private static boolean isBeamVisible(RiftEye entity) {
        if (entity.isDecorative()) {
            return false;
        }
        int stage = entity.getStage();
        if (entity.isFocusMode()) {
            return stage == 1 || stage == 2;
        }
        return stage == 1;
    }

    private static float beamWidthScale(RiftEye entity, int stageTick) {
        if (entity.isFocusMode()) {
            if (entity.getStage() == 2) {
                return Mth.clamp(1.0F - stageTick / (float) RiftEye.CLOSE_TICKS, 0.0F, 1.0F);
            }
            if (stageTick < SulfurBeam.GROW_TICKS) {
                return 0.1F + 0.9F * stageTick / (float) SulfurBeam.GROW_TICKS;
            }
            return 1.0F;
        }
        if (stageTick < SulfurBeam.GROW_TICKS) {
            return 0.1F + 0.9F * stageTick / (float) SulfurBeam.GROW_TICKS;
        }
        int closeStart = RiftEye.ON_TICKS - SulfurBeam.CLOSING_TICKS;
        if (stageTick > closeStart) {
            return Mth.clamp(1.0F - (stageTick - closeStart) / (float) SulfurBeam.CLOSING_TICKS, 0.0F, 1.0F);
        }
        return 1.0F;
    }

    @Override
    public boolean shouldRender(RiftEye entity, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public ResourceLocation getTextureLocation(RiftEye entity) {
        return TEXTURE;
    }
}
