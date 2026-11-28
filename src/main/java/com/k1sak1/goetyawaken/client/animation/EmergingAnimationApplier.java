package com.k1sak1.goetyawaken.client.animation;

import com.k1sak1.goetyawaken.utils.ModelPartResolver;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class EmergingAnimationApplier {

    public static final Map<Entity, AnimationData> ANIMATIONS = new WeakHashMap<>();

    private static final Vector3f CACHE = new Vector3f();

    private EmergingAnimationApplier() {
    }

    public static final class AnimationData {
        public long timeMs;
    }

    public static void applyIfAnimated(LivingEntityRenderer<?, ?> renderer, LivingEntity entity) {
        if (ANIMATIONS.isEmpty()) {
            return;
        }
        AnimationData data = ANIMATIONS.get(entity);
        if (data == null) {
            return;
        }
        applyToModel(renderer.getModel(), data.timeMs);
    }

    public static void applyToModel(EntityModel<?> model, long timeMs) {
        Map<String, ModelPart> parts = ModelPartResolver.resolve(model);
        if (parts.isEmpty()) {
            return;
        }
        float seconds = (float) timeMs / 1000.0F;
        boolean resetPositions = model instanceof HierarchicalModel<?>;
        for (Map.Entry<String, List<AnimationChannel>> entry : EmergingUndeadAnimations.EMERGE.boneAnimations()
                .entrySet()) {
            if ("all".equals(entry.getKey())) {
                continue;
            }
            ModelPart part = parts.get(entry.getKey());
            if (part == null) {
                continue;
            }
            List<AnimationChannel> channels = entry.getValue();
            if (resetPositions) {
                for (AnimationChannel channel : channels) {
                    if (channel.target() == AnimationChannel.Targets.POSITION) {
                        PartPose initial = part.getInitialPose();
                        part.setPos(initial.x, initial.y, initial.z);
                        break;
                    }
                }
            }
            for (AnimationChannel channel : channels) {
                channel.target().apply(part, sample(channel, seconds));
            }
        }
    }

    public static void sampleAllOffset(long timeMs, Vector3f dest) {
        dest.set(0.0F, 0.0F, 0.0F);
        List<AnimationChannel> channels = EmergingUndeadAnimations.EMERGE.boneAnimations().get("all");
        if (channels == null) {
            return;
        }
        float seconds = (float) timeMs / 1000.0F;
        for (AnimationChannel channel : channels) {
            if (channel.target() == AnimationChannel.Targets.POSITION) {
                dest.set(sample(channel, seconds));
            }
        }
    }

    private static Vector3f sample(AnimationChannel channel, float seconds) {
        Keyframe[] keyframes = channel.keyframes();
        int start = Math.max(0,
                Mth.binarySearch(0, keyframes.length, index -> seconds <= keyframes[index].timestamp()) - 1);
        int end = Math.min(keyframes.length - 1, start + 1);
        Keyframe first = keyframes[start];
        Keyframe second = keyframes[end];
        float elapsed = seconds - first.timestamp();
        float delta = end != start ? Mth.clamp(elapsed / (second.timestamp() - first.timestamp()), 0.0F, 1.0F) : 0.0F;
        second.interpolation().apply(CACHE, delta, keyframes, start, end, 1.0F);
        return CACHE;
    }
}
