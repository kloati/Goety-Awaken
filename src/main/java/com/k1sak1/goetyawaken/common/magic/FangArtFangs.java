package com.k1sak1.goetyawaken.common.magic;

import com.Polarice3.Goety.utils.WandUtil;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class FangArtFangs {

    public static final float COLUMN_SPREAD = (float) (Math.PI / 6.0D);
    private static final int LINE_LENGTH = 16;

    private static final int[][] EXTENDED_LINE = createLine(LINE_LENGTH);

    private FangArtFangs() {
    }

    public static void spawnLine(LivingEntity caster, Vec3 target) {
        Vec3 origin = caster.position();
        for (int column = -1; column <= 1; ++column) {
            Vec3 rotated = rotate(origin, target, column * COLUMN_SPREAD);
            WandUtil.spawnFangPattern(caster, EXTENDED_LINE, rotated, 1, 0, 0, false, 0);
        }
    }

    public static void spawnColumns(LivingEntity caster, Vec3 target, int range, int potency, int burning, boolean absorb,
            int soulEater) {
        double minY = Math.min(target.y(), caster.getY());
        double maxY = Math.max(target.y(), caster.getY()) + 1.0D;
        float baseAngle = (float) Mth.atan2(target.z() - caster.getZ(), target.x() - caster.getX());
        for (int column = -1; column <= 1; ++column) {
            float angle = baseAngle + column * COLUMN_SPREAD;
            for (int l = 0; l < range; ++l) {
                double distance = 1.25D * (l + 1);
                WandUtil.spawnFangs(caster, caster.getX() + Mth.cos(angle) * distance,
                        caster.getZ() + Mth.sin(angle) * distance, minY, maxY, angle, l, potency, burning, absorb,
                        soulEater);
            }
        }
    }

    private static Vec3 rotate(Vec3 center, Vec3 point, float radians) {
        double dx = point.x - center.x;
        double dz = point.z - center.z;
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        return new Vec3(center.x + dx * cos - dz * sin, point.y, center.z + dx * sin + dz * cos);
    }

    private static int[][] createLine(int length) {
        int[][] line = new int[length][2];
        for (int i = 0; i < length; ++i) {
            line[i][0] = i;
            line[i][1] = i % 2 == 0 ? 0 : -1;
        }
        return line;
    }
}
