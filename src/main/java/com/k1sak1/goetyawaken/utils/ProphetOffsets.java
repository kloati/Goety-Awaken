package com.k1sak1.goetyawaken.utils;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class ProphetOffsets {

    public static final float MODEL_SCALE = 1.26F;

    public static final double EYE_MODEL_X = 1.25D;
    public static final double EYE_MODEL_Y = -22.25D;
    public static final double EYE_MODEL_Z = 17.0D;

    public static final float HALO4_TIME = 1.25F;
    public static final float HALO2_TIME = 1.7917F;
    public static final float HALO3_TIME = 2.2917F;
    public static final float HALO1_TIME = 2.7917F;

    private static final double[][] HALO_OFFSETS = {
            { -8.5D, 0.4397D, -0.158D },
            { 9.5D, -0.5603D, -0.158D },
            { -10.5D, -0.5603D, -0.158D },
            { 9.5D, -1.5603D, -0.158D }
    };

    private ProphetOffsets() {
    }

    public static Vec3 modelToWorldOffset(float bodyRotDeg, double modelX, double modelY, double modelZ) {
        double localX = -modelX / 16.0D;
        double localY = 1.501D - modelY / 16.0D;
        double localZ = modelZ / 16.0D;
        double angle = Math.toRadians(180.0D - bodyRotDeg);
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        return new Vec3((localX * cos + localZ * sin) * MODEL_SCALE, localY * MODEL_SCALE,
                (-localX * sin + localZ * cos) * MODEL_SCALE);
    }

    public static Vec3 backEyeOffset(float bodyRotDeg) {
        return modelToWorldOffset(bodyRotDeg, EYE_MODEL_X, EYE_MODEL_Y, EYE_MODEL_Z);
    }

    public static Vec3 haloModelOffset(int haloIndex, float timeSec) {
        double animY;
        double animZ;
        if (timeSec <= 0.0F) {
            animY = 0.0D;
            animZ = 0.0D;
        } else if (timeSec < 0.2917F) {
            double f = timeSec / 0.2917D;
            animY = 19.0D * f;
            animZ = 7.0D * f;
        } else if (timeSec <= 2.8333F) {
            animY = 19.0D;
            animZ = 7.0D;
        } else if (timeSec < 2.9583F) {
            double f = (timeSec - 2.8333D) / (2.9583D - 2.8333D);
            animY = 19.0D * (1.0D - f);
            animZ = 7.0D * (1.0D - f);
        } else {
            animY = 0.0D;
            animZ = 0.0D;
        }
        double rotZ = Math.toRadians(720.0D * (timeSec / 3.5D));
        double[] offset = HALO_OFFSETS[Mth.clamp(haloIndex, 0, 3)];
        double rx = offset[0] * Math.cos(rotZ) - offset[1] * Math.sin(rotZ);
        double ry = offset[0] * Math.sin(rotZ) + offset[1] * Math.cos(rotZ);
        double relX = 0.25D + rx;
        double relY = 0.5603D + animY + ry;
        double relZ = 0.158D + animZ + offset[2];
        double bone3Cos = Math.cos(0.3491D);
        double bone3Sin = Math.sin(0.3491D);
        double rotY = relY * bone3Cos - relZ * bone3Sin;
        double rotZFinal = relY * bone3Sin + relZ * bone3Cos;
        return new Vec3(0.25D + relX, -11.0603D + rotY, 8.342D + rotZFinal);
    }

    public static Vec3 haloWorldOffset(int haloIndex, float timeSec, float bodyRotDeg) {
        Vec3 model = haloModelOffset(haloIndex, timeSec);
        return modelToWorldOffset(bodyRotDeg, model.x, model.y, model.z);
    }
}
