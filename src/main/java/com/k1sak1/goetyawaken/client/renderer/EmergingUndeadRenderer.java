package com.k1sak1.goetyawaken.client.renderer;

import com.k1sak1.goetyawaken.client.animation.EmergingAnimationApplier;
import com.k1sak1.goetyawaken.common.entities.util.EmergingUndead;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

public class EmergingUndeadRenderer extends EntityRenderer<EmergingUndead> {

    private static final ResourceLocation FALLBACK_TEXTURE = new ResourceLocation("textures/entity/zombie/zombie.png");

    private static final Vector3f ROOT_OFFSET = new Vector3f();

    private final Map<EmergingUndead, RenderState> states = new WeakHashMap<>();

    public EmergingUndeadRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(EmergingUndead entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        CompoundTag tag = entity.getStoredEntityNbt();
        if (!tag.contains("id", 8)) {
            return;
        }
        RenderState state = this.states.computeIfAbsent(entity, key -> new RenderState());
        if (state.fake == null || state.sourceTag != tag) {
            state.fake = this.createFake(tag);
            state.sourceTag = tag;
        }
        LivingEntity fake = state.fake;
        if (fake == null) {
            return;
        }
        this.syncFake(entity, fake);
        long timeMs = (long) (entity.getRenderAgeTicks(partialTick) * 50.0F);
        state.animation.timeMs = timeMs;
        EmergingAnimationApplier.ANIMATIONS.put(fake, state.animation);
        EmergingAnimationApplier.sampleAllOffset(timeMs, ROOT_OFFSET);
        poseStack.pushPose();
        poseStack.translate(-ROOT_OFFSET.x() / 16.0F, -ROOT_OFFSET.y() / 16.0F, ROOT_OFFSET.z() / 16.0F);
        this.renderFake(fake, Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot()), partialTick, poseStack, buffer,
                packedLight);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(EmergingUndead entity) {
        return FALLBACK_TEXTURE;
    }

    private LivingEntity createFake(CompoundTag tag) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return null;
        }
        Entity created = null;
        try {
            created = EntityType.create(tag.copy(), level).orElse(null);
        } catch (Exception ignored) {
        }
        if (created instanceof LivingEntity living && !(created instanceof Player)) {
            return living;
        }
        Zombie zombie = EntityType.ZOMBIE.create(level);
        return zombie;
    }

    private void syncFake(EmergingUndead entity, LivingEntity fake) {
        float yaw = entity.getYRot();
        float yawPrev = entity.yRotO;
        fake.setPos(entity.getX(), entity.getY(), entity.getZ());
        fake.xo = entity.xo;
        fake.yo = entity.yo;
        fake.zo = entity.zo;
        fake.tickCount = entity.tickCount;
        fake.setYRot(yaw);
        fake.yRotO = yawPrev;
        fake.setXRot(entity.getXRot());
        fake.xRotO = entity.xRotO;
        fake.yHeadRot = yaw;
        fake.yHeadRotO = yawPrev;
        fake.yBodyRot = yaw;
        fake.yBodyRotO = yawPrev;
    }

    @SuppressWarnings("unchecked")
    private void renderFake(LivingEntity fake, float yaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        EntityRenderer<LivingEntity> renderer = (EntityRenderer<LivingEntity>) Minecraft.getInstance()
                .getEntityRenderDispatcher().getRenderer(fake);
        renderer.render(fake, yaw, partialTick, poseStack, buffer, packedLight);
    }

    private static final class RenderState {
        private CompoundTag sourceTag;
        private LivingEntity fake;
        private final EmergingAnimationApplier.AnimationData animation = new EmergingAnimationApplier.AnimationData();
    }
}
