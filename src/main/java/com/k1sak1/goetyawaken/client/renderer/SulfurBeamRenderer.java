package com.k1sak1.goetyawaken.client.renderer;

import com.k1sak1.goetyawaken.common.entities.ai.prophet.IProphet;
import com.k1sak1.goetyawaken.common.entities.projectiles.SulfurBeam;
import com.k1sak1.goetyawaken.utils.SulfurBeamRender;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class SulfurBeamRenderer extends EntityRenderer<SulfurBeam> {

    public SulfurBeamRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(SulfurBeam entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource bufferSource, int packedLight) {
        Vec3 origin;
        Vec3 dir;
        IProphet prophet = entity.getOwnerProphet();
        if (prophet != null) {
            origin = prophet.prophetEyeBeamPos(partialTicks);
            float yaw = Mth.rotLerp(partialTicks, prophet.prophetMob().yRotO, prophet.prophetMob().getYRot());
            float pitch = Mth.lerp(partialTicks, prophet.prophetMob().xRotO, prophet.prophetMob().getXRot());
            dir = viewVector(pitch, yaw);
        } else {
            origin = entity.getBeamOrigin(partialTicks);
            float yaw = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot());
            float pitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
            dir = viewVector(pitch, yaw);
        }
        double currentX = Mth.lerp(partialTicks, entity.xo, entity.getX());
        double currentY = Mth.lerp(partialTicks, entity.yo, entity.getY());
        double currentZ = Mth.lerp(partialTicks, entity.zo, entity.getZ());
        poseStack.pushPose();
        poseStack.translate(origin.x - currentX, origin.y - currentY, origin.z - currentZ);
        float length = (float) SulfurBeamRender.traceLength(entity.level(), origin, dir);
        SulfurBeamRender.renderBeam(poseStack, bufferSource, dir, length, entity.getWidthScale(), entity.level(),
                null, this.entityRenderDispatcher.cameraOrientation());
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private static Vec3 viewVector(float pitchDeg, float yawDeg) {
        float pitchRad = pitchDeg * ((float) Math.PI / 180F);
        float yawRad = -yawDeg * ((float) Math.PI / 180F);
        float cosYaw = Mth.cos(yawRad);
        float sinYaw = Mth.sin(yawRad);
        float cosPitch = Mth.cos(pitchRad);
        float sinPitch = Mth.sin(pitchRad);
        return new Vec3(sinYaw * cosPitch, -sinPitch, cosYaw * cosPitch);
    }

    @Override
    public boolean shouldRender(SulfurBeam entity, net.minecraft.client.renderer.culling.Frustum frustum,
            double x, double y, double z) {
        return true;
    }

    @Override
    public ResourceLocation getTextureLocation(SulfurBeam entity) {
        return SulfurBeamRender.TEXTURE_MAIN;
    }
}
