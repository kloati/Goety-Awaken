package com.k1sak1.goetyawaken.client.events;

import com.k1sak1.goetyawaken.client.renderer.trail.TrailPosition;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.RiftEye;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

public final class RiftEyeHaloTrails {

    public static final int HALO_COUNT = 4;
    public static final int MAX_POINTS = 8;

    private static final WeakHashMap<RiftEye, HaloTrailData> TRAILS = new WeakHashMap<>();

    private RiftEyeHaloTrails() {
    }

    private static final class HaloTrailData {
        private final List<List<TrailPosition>> lists = new ArrayList<>(HALO_COUNT);
        private final int[] lastTicks = new int[HALO_COUNT];

        private HaloTrailData() {
            for (int i = 0; i < HALO_COUNT; ++i) {
                this.lists.add(new ArrayList<>());
                this.lastTicks[i] = Integer.MIN_VALUE;
            }
        }
    }

    public static void capture(RiftEye eye, int index, Vec3 position) {
        if (index < 0 || index >= HALO_COUNT) {
            return;
        }
        HaloTrailData data = TRAILS.computeIfAbsent(eye, riftEye -> new HaloTrailData());
        List<TrailPosition> list = data.lists.get(index);
        if (eye.tickCount != data.lastTicks[index]) {
            data.lastTicks[index] = eye.tickCount;
            list.add(0, new TrailPosition(position));
            while (list.size() > MAX_POINTS) {
                list.remove(list.size() - 1);
            }
        } else if (list.isEmpty()) {
            list.add(new TrailPosition(position));
        } else {
            list.set(0, new TrailPosition(position));
        }
    }

    public static List<TrailPosition> get(RiftEye eye, int index) {
        HaloTrailData data = TRAILS.get(eye);
        if (data == null || index < 0 || index >= HALO_COUNT) {
            return null;
        }
        return data.lists.get(index);
    }

    public static boolean hasTrails(RiftEye eye) {
        return TRAILS.containsKey(eye);
    }

    public static void clear(RiftEye eye) {
        TRAILS.remove(eye);
    }

    public static void clear(RiftEye eye, int index) {
        HaloTrailData data = TRAILS.get(eye);
        if (data == null || index < 0 || index >= HALO_COUNT) {
            return;
        }
        data.lists.get(index).clear();
    }
}
