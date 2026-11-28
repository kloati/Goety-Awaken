package com.k1sak1.goetyawaken.client.renderer;

import com.Polarice3.Goety.client.render.ModRenderType;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantCapability;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantEventHandler;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.LinkedHashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = GoetyAwaken.MODID, value = Dist.CLIENT)
public class CursechanterBeamRenderer {

    private static final ResourceLocation BEAM_TEXTURE = new ResourceLocation("goety",
            "textures/particle/enchanted_beam.png");
    private static final int SEGMENTS = 24;
    private static final float TETHER_WIDTH = 0.35F;
    private static final int BENEFICIAL_COLOR = 0xE04177D9;
    private static final int CURSE_COLOR = 0xE0D94141;
    private static final float ARC_PERIOD = 50.0F;
    private static final float ARC_AMOUNT = 0.35F;
    private static final float UV_TILING = 1.5F;

    @SubscribeEvent
    public static void renderBeams(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null) {
            return;
        }
        float partialTick = event.getPartialTick();
        Vec3 origin = event.getCamera().getPosition();
        Frustum frustum = event.getFrustum();
        MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();
        boolean drewAny = false;
        for (Entity entity : level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity enchanted) || enchanted.isRemoved()) {
                continue;
            }
            MobEnchantCapability cap = MobEnchantEventHandler.getCapability(enchanted);
            if (cap == null || !cap.hasEnchantLinks()) {
                continue;
            }
            Map<Integer, Boolean> owners = new LinkedHashMap<>();
            for (MobEnchantType type : MobEnchantType.values()) {
                int ownerId = cap.getEnchantOwnerEntityId(type);
                if (ownerId != -1) {
                    owners.merge(ownerId, type.isCurse(), (a, b) -> a || b);
                }
            }
            for (Map.Entry<Integer, Boolean> entry : owners.entrySet()) {
                int color = entry.getValue() ? CURSE_COLOR : BENEFICIAL_COLOR;
                drewAny |= renderLink(level, enchanted, entry.getKey(), color, partialTick, origin,
                        frustum, event.getPoseStack(), bufferSource);
            }
        }
        if (drewAny) {
            bufferSource.endBatch(ModRenderType.enchantedBeam(BEAM_TEXTURE));
        }
    }

    private static boolean renderLink(ClientLevel level, LivingEntity enchanted, int ownerId, int color,
            float partialTick, Vec3 origin, Frustum frustum, PoseStack poseStack,
            MultiBufferSource.BufferSource bufferSource) {
        Entity enchanter = level.getEntity(ownerId);
        if (!(enchanter instanceof LivingEntity) || enchanter.isRemoved()) {
            return false;
        }
        Vec3 source = getSourcePos(enchanter, partialTick);
        Vec3 target = getTargetPos(enchanted, partialTick);
        if (!frustum.isVisible(beamBounds(source, target))) {
            return false;
        }
        renderBeam(enchanted, source, target, origin, partialTick, poseStack, bufferSource, color);
        return true;
    }

    private static AABB beamBounds(Vec3 source, Vec3 target) {
        double pad = TETHER_WIDTH * source.distanceTo(target) + TETHER_WIDTH;
        return new AABB(source, target).inflate(pad);
    }

    private static Vec3 getTargetPos(LivingEntity enchanted, float partialTick) {
        return lerpPosition(enchanted, partialTick).add(0.0D, enchanted.getBbHeight() * 0.5D, 0.0D);
    }

    private static Vec3 getSourcePos(Entity enchanter, float partialTick) {
        double x = Mth.lerp(partialTick, enchanter.xo, enchanter.getX());
        double y = Mth.lerp(partialTick, enchanter.yo, enchanter.getY()) + enchanter.getBbHeight() * 0.5D;
        double z = Mth.lerp(partialTick, enchanter.zo, enchanter.getZ());
        return new Vec3(x, y, z);
    }

    private static Vec3 lerpPosition(Entity entity, float partialTick) {
        return new Vec3(Mth.lerp(partialTick, entity.xo, entity.getX()),
                Mth.lerp(partialTick, entity.yo, entity.getY()),
                Mth.lerp(partialTick, entity.zo, entity.getZ()));
    }

    private static void renderBeam(LivingEntity enchanted, Vec3 source, Vec3 target, Vec3 origin, float partialTick,
            PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, int color) {
        float time = (float) enchanted.tickCount + partialTick + (float) enchanted.getId() * 7.0F;
        float arcPhase = time % ARC_PERIOD / ARC_PERIOD;
        VertexConsumer consumer = bufferSource.getBuffer(ModRenderType.enchantedBeam(BEAM_TEXTURE));
        renderRibbon(origin, source, target, arcPhase, TETHER_WIDTH, color, poseStack, consumer);
    }

    private static Vec3 hermite(Vec3 p0, Vec3 p1, Vec3 t0, Vec3 t1, float t) {
        float t2 = t * t;
        float t3 = t2 * t;
        float h00 = 2.0F * t3 - 3.0F * t2 + 1.0F;
        float h10 = t3 - 2.0F * t2 + t;
        float h01 = -2.0F * t3 + 3.0F * t2;
        float h11 = t3 - t2;
        return p0.scale(h00).add(t0.scale(h10)).add(p1.scale(h01)).add(t1.scale(h11));
    }

    private static void renderRibbon(Vec3 origin, Vec3 from, Vec3 to, float arcPhase, float width, int argb,
            PoseStack poseStack, VertexConsumer consumer) {
        double distance = to.distanceTo(from);
        if (distance < 1.0E-4D) {
            return;
        }
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double arc = (double) (Mth.sin(arcPhase * (float) Math.PI) * ARC_AMOUNT) * distance;
        Vec3 tangent0 = new Vec3(0.0D, arc, 0.0D);
        Vec3 tangent1 = new Vec3(0.0D, -0.125D * distance, 0.0D);
        Matrix4f pose = poseStack.last().pose();
        float half = width * 0.5F;
        float red = (argb >> 16 & 255) / 255.0F;
        float green = (argb >> 8 & 255) / 255.0F;
        float blue = (argb & 255) / 255.0F;
        float alpha = (argb >> 24 & 255) / 255.0F;
        Vec3 previous = from;
        for (int i = 0; i < SEGMENTS; ++i) {
            float t1 = (float) (i + 1) / SEGMENTS;
            float t0 = (float) i / SEGMENTS;
            Vec3 current = hermite(from, to, tangent0, tangent1, t1);
            Vec3 segment = current.subtract(previous);
            Vec3 toCamera = previous.subtract(camera);
            if (segment.lengthSqr() < 1.0E-8D || toCamera.lengthSqr() < 1.0E-8D) {
                previous = current;
                continue;
            }
            Vec3 side = segment.normalize().cross(toCamera.normalize());
            if (side.lengthSqr() < 1.0E-8D) {
                previous = current;
                continue;
            }
            side = side.normalize().scale(half);
            float v0 = t0 * (float) distance * UV_TILING;
            float v1 = t1 * (float) distance * UV_TILING;
            vertex(consumer, pose, previous.add(side).subtract(origin), 0.0F, v0, red, green, blue, alpha);
            vertex(consumer, pose, previous.subtract(side).subtract(origin), 1.0F, v0, red, green, blue, alpha);
            vertex(consumer, pose, current.subtract(side).subtract(origin), 1.0F, v1, red, green, blue, alpha);
            vertex(consumer, pose, current.add(side).subtract(origin), 0.0F, v1, red, green, blue, alpha);
            previous = current;
        }
    }

    private static void vertex(VertexConsumer consumer, Matrix4f pose, Vec3 position, float u, float v,
            float red, float green, float blue, float alpha) {
        consumer.vertex(pose, (float) position.x, (float) position.y, (float) position.z)
                .color(red, green, blue, alpha)
                .uv(u, v)
                .endVertex();
    }
}
