package com.k1sak1.goetyawaken.client.animation;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public class RiftEyeAnimations {
    public static final AnimationDefinition BEAM_START = AnimationDefinition.Builder.withLength(1.5F)
            .addAnimation("halo", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.0F, KeyframeAnimations.scaleVec(0.0F, 0.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.5F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F),
                            AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("halo1", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.5F, KeyframeAnimations.posVec(-15.0F, 15.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("halo2", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.5F, KeyframeAnimations.posVec(15.0F, 15.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("halo3", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.5F, KeyframeAnimations.posVec(-15.0F, -15.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("halo4", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.5F, KeyframeAnimations.posVec(15.0F, -15.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("eye", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 0.0F, 1.0F),
                            AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.5F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F),
                            AnimationChannel.Interpolations.LINEAR)))
            .build();

    public static final AnimationDefinition BEAM_ON = AnimationDefinition.Builder.withLength(2.0F).looping()
            .addAnimation("halo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 360.0F),
                            AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("halo1", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(-15.0F, 15.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("halo2", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(15.0F, 15.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("halo3", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(-15.0F, -15.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("halo4", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(15.0F, -15.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR)))
            .build();

    public static final AnimationDefinition BEAM_CLOSE = AnimationDefinition.Builder.withLength(1.0F)
            .addAnimation("halo", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F),
                            AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.0F, KeyframeAnimations.scaleVec(0.0F, 0.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("halo1", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(-20.0F, 20.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.0F, KeyframeAnimations.posVec(4.0F, -4.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("halo2", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(20.0F, 20.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.0F, KeyframeAnimations.posVec(-4.0F, -4.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("halo3", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(-20.0F, -20.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.0F, KeyframeAnimations.posVec(4.0F, 4.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("halo4", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(20.0F, -20.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.0F, KeyframeAnimations.posVec(-4.0F, 4.0F, 0.0F),
                            AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("eye", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F),
                            AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0F, 0.0F, 1.0F),
                            AnimationChannel.Interpolations.LINEAR)))
            .build();
}
