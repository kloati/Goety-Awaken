package com.k1sak1.goetyawaken.client.renderer;

import com.k1sak1.goetyawaken.client.renderer.illager.AnglerServantRenderer;
import com.k1sak1.goetyawaken.common.entities.ally.illager.AnglerServant;
import com.k1sak1.goetyawaken.common.entities.projectiles.AnglerFishingHook;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.ForgeHooksClient;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class AnglerFishingHookRenderer extends EntityRenderer<AnglerFishingHook> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/fishing_hook.png");
    private static final RenderType RENDER_TYPE = RenderType.entityCutout(TEXTURE);
    private static final float[][] LINE_POINTS = new float[17][2];

    static {
        for (int i = 0; i <= 16; ++i) {
            LINE_POINTS[i][0] = (float) i / 16.0F;
            LINE_POINTS[i][1] = (float) (i + 1) / 16.0F;
        }
    }

    public AnglerFishingHookRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(AnglerFishingHook hook, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        AnglerServant angler = hook.getAnglerOwner();
        if (angler == null) {
            return;
        }
        poseStack.pushPose();
        this.renderBobber(poseStack, buffer, packedLight);
        this.renderLine(hook, angler, partialTicks, poseStack, buffer);
        poseStack.popPose();
        super.render(hook, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private void renderBobber(PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.scale(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        Matrix3f matrix3f = pose.normal();
        VertexConsumer consumer = buffer.getBuffer(RENDER_TYPE);
        vertex(consumer, matrix4f, matrix3f, packedLight, 0.0F, 0, 0, 1);
        vertex(consumer, matrix4f, matrix3f, packedLight, 1.0F, 0, 1, 1);
        vertex(consumer, matrix4f, matrix3f, packedLight, 1.0F, 1, 1, 0);
        vertex(consumer, matrix4f, matrix3f, packedLight, 0.0F, 1, 0, 0);
        poseStack.popPose();
    }

    private void renderLine(AnglerFishingHook hook, AnglerServant angler, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer) {
        Vec3 anchor = this.getRodTip(angler, partialTicks);
        double x2 = Mth.lerp((double) partialTicks, hook.xo, hook.getX());
        double y2 = Mth.lerp((double) partialTicks, hook.yo, hook.getY()) + 0.25D;
        double z2 = Mth.lerp((double) partialTicks, hook.zo, hook.getZ());
        float x = (float) (anchor.x - x2);
        float y = (float) (anchor.y - y2) - 0.1875F;
        float z = (float) (anchor.z - z2);
        VertexConsumer consumer = buffer.getBuffer(RenderType.lineStrip());
        PoseStack.Pose pose = poseStack.last();
        for (int i = 0; i <= 16; ++i) {
            stringVertex(x, y, z, consumer, pose, LINE_POINTS[i][0], LINE_POINTS[i][1]);
        }
    }

    private Vec3 getRodTip(AnglerServant angler, float partialTicks) {
        float bodyRot;
        if (angler.getVehicle() instanceof Boat boat) {
            bodyRot = Mth.rotLerp(partialTicks, boat.yRotO, boat.getYRot());
        } else {
            bodyRot = Mth.rotLerp(partialTicks, angler.yBodyRotO, angler.yBodyRot);
        }
        Vec3 offset;
        if (this.entityRenderDispatcher.getRenderer(angler) instanceof AnglerServantRenderer renderer) {
            PoseStack poseStack = new PoseStack();
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0F, -1.501F, 0.0F);
            renderer.getModel().translateToHand(HumanoidArm.RIGHT, poseStack);
            poseStack.mulPose(Axis.XP.rotationDegrees(
                    -renderer.getModel().getArmsXRot() * (180.0F / (float) Math.PI)));
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            ItemStack rod = angler.getMainHandItem();
            BakedModel model = Minecraft.getInstance().getItemRenderer().getModel(rod, angler.level(), angler, 0);
            ForgeHooksClient.handleCameraTransforms(poseStack, model, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                    false);
            Vector3f tip = poseStack.last().pose().transformPosition(new Vector3f(0.375F, 0.41F, 0.0F));
            offset = new Vec3(tip.x, tip.y, tip.z);
        } else {
            offset = new Vec3(-0.35D, angler.getEyeHeight() - 0.45D, -0.8D);
        }
        offset = offset.yRot((180.0F - bodyRot) * ((float) Math.PI / 180F));
        double x = Mth.lerp((double) partialTicks, angler.xo, angler.getX()) + offset.x;
        double y = Mth.lerp((double) partialTicks, angler.yo, angler.getY()) + offset.y;
        double z = Mth.lerp((double) partialTicks, angler.zo, angler.getZ()) + offset.z;
        return new Vec3(x, y, z);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix4f, Matrix3f matrix3f, int packedLight, float x,
            int y, int u, int v) {
        consumer.vertex(matrix4f, x - 0.5F, (float) y - 0.5F, 0.0F).color(255, 255, 255, 255).uv((float) u, (float) v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(matrix3f, 0.0F, 1.0F, 0.0F)
                .endVertex();
    }

    private static void stringVertex(float x, float y, float z, VertexConsumer consumer, PoseStack.Pose pose,
            float from, float to) {
        float px = x * from;
        float py = y * (from * from + from) * 0.5F + 0.25F;
        float pz = z * from;
        float nx = x * to - px;
        float ny = y * (to * to + to) * 0.5F + 0.25F - py;
        float nz = z * to - pz;
        float length = Mth.sqrt(nx * nx + ny * ny + nz * nz);
        nx /= length;
        ny /= length;
        nz /= length;
        consumer.vertex(pose.pose(), px, py, pz).color(0, 0, 0, 255).normal(pose.normal(), nx, ny, nz).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(AnglerFishingHook entity) {
        return TEXTURE;
    }
}
