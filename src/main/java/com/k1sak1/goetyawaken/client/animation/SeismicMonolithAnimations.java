package com.k1sak1.goetyawaken.client.animation;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public class SeismicMonolithAnimations {

        public static final AnimationDefinition BURR_SPIN = AnimationDefinition.Builder.withLength(6.0F).looping()
                        .addAnimation("burr", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                                        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(1.0F, KeyframeAnimations.degreeVec(-180.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(2.0F, KeyframeAnimations.degreeVec(-180.0F, -180.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(3.0F, KeyframeAnimations.degreeVec(-180.0F, -180.0F, 180.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(4.0F, KeyframeAnimations.degreeVec(-360.0F, -180.0F, 180.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(5.0F, KeyframeAnimations.degreeVec(-360.0F, -360.0F, 180.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(6.0F, KeyframeAnimations.degreeVec(-360.0F, -360.0F, 360.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM)))
                        .addAnimation("core", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                                        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(0.5F, KeyframeAnimations.degreeVec(-180.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(1.0F, KeyframeAnimations.degreeVec(-180.0F, -180.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-180.0F, -180.0F, 180.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(2.0F, KeyframeAnimations.degreeVec(-360.0F, -180.0F, 180.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(2.5F, KeyframeAnimations.degreeVec(-360.0F, -360.0F, 180.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(3.0F, KeyframeAnimations.degreeVec(-360.0F, -360.0F, 360.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(3.5F, KeyframeAnimations.degreeVec(-540.0F, -360.0F, 360.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(4.0F, KeyframeAnimations.degreeVec(-540.0F, -540.0F, 360.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(4.5F, KeyframeAnimations.degreeVec(-540.0F, -540.0F, 540.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(5.0F, KeyframeAnimations.degreeVec(-720.0F, -540.0F, 540.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(5.5F, KeyframeAnimations.degreeVec(-720.0F, -720.0F, 540.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(6.0F, KeyframeAnimations.degreeVec(-720.0F, -720.0F, 720.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM)))
                        .addAnimation("core", new AnimationChannel(AnimationChannel.Targets.SCALE,
                                        new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(3.0F, KeyframeAnimations.scaleVec(1.12F, 1.12F, 1.12F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(6.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM)))
                        .build();

        public static final AnimationDefinition BURR_BREATH = AnimationDefinition.Builder.withLength(3.0F).looping()
                        .addAnimation("bar_px_g", new AnimationChannel(AnimationChannel.Targets.POSITION,
                                        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(1.0025F, KeyframeAnimations.posVec(-4.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(2.005F, KeyframeAnimations.posVec(-4.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(3.0075F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM)))
                        .addAnimation("bar_nx_g", new AnimationChannel(AnimationChannel.Targets.POSITION,
                                        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(1.0025F, KeyframeAnimations.posVec(4.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(2.005F, KeyframeAnimations.posVec(4.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(3.0075F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM)))
                        .addAnimation("bar_py_g", new AnimationChannel(AnimationChannel.Targets.POSITION,
                                        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(1.0025F, KeyframeAnimations.posVec(0.0F, 4.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(2.005F, KeyframeAnimations.posVec(0.0F, 4.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(3.0075F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM)))
                        .addAnimation("bar_ny_g", new AnimationChannel(AnimationChannel.Targets.POSITION,
                                        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(1.0025F, KeyframeAnimations.posVec(0.0F, -4.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(2.005F, KeyframeAnimations.posVec(0.0F, -4.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(3.0075F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM)))
                        .addAnimation("bar_pz_g", new AnimationChannel(AnimationChannel.Targets.POSITION,
                                        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(1.0025F, KeyframeAnimations.posVec(0.0F, 0.0F, 4.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(2.005F, KeyframeAnimations.posVec(0.0F, 0.0F, 4.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(3.0075F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM)))
                        .addAnimation("bar_nz_g", new AnimationChannel(AnimationChannel.Targets.POSITION,
                                        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(1.0025F, KeyframeAnimations.posVec(0.0F, 0.0F, -4.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(2.005F, KeyframeAnimations.posVec(0.0F, 0.0F, -4.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(3.0075F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM)))
                        .addAnimation("core", new AnimationChannel(AnimationChannel.Targets.SCALE,
                                        new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(1.0025F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(1.5038F, KeyframeAnimations.scaleVec(1.25F, 1.25F, 1.25F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(2.005F, KeyframeAnimations.scaleVec(1.25F, 1.25F, 1.25F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(3.0075F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM)))
                        .build();

        public static final AnimationDefinition EMERGE = AnimationDefinition.Builder.withLength(2.5F)
                        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                                        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -45.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM)))
                        .addAnimation("mid", new AnimationChannel(AnimationChannel.Targets.POSITION,
                                        new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, -25.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, -7.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM)))
                        .addAnimation("upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                                        new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, -27.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(1.75F, KeyframeAnimations.posVec(0.0F, -6.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(2.25F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM)))
                        .addAnimation("star", new AnimationChannel(AnimationChannel.Targets.SCALE,
                                        new Keyframe(2.25F, KeyframeAnimations.scaleVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(2.5F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM)))
                        .build();

        public static final AnimationDefinition CRUMBLE = AnimationDefinition.Builder.withLength(2.0F)
                        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                                        new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, -20.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, -46.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM)))
                        .addAnimation("mid", new AnimationChannel(AnimationChannel.Targets.POSITION,
                                        new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, -14.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, -25.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM)))
                        .addAnimation("upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                                        new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, -13.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM),
                                        new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, -26.0F, 0.0F),
                                                        AnimationChannel.Interpolations.CATMULLROM)))
                        .addAnimation("star", new AnimationChannel(AnimationChannel.Targets.SCALE,
                                        new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F),
                                                        AnimationChannel.Interpolations.LINEAR),
                                        new Keyframe(0.0407F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F),
                                                        AnimationChannel.Interpolations.LINEAR),
                                        new Keyframe(0.0417F, KeyframeAnimations.scaleVec(0.0F, 0.0F, 0.0F),
                                                        AnimationChannel.Interpolations.LINEAR)))
                        .build();
}