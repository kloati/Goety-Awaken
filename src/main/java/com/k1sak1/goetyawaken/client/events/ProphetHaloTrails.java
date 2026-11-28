package com.k1sak1.goetyawaken.client.events;

import com.k1sak1.goetyawaken.client.renderer.trail.TrailPosition;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.IProphet;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

public final class ProphetHaloTrails {

    public static final int HALO_COUNT = 4;
    public static final int MAX_POINTS = 8;

    private static final WeakHashMap<IProphet, HaloTrailData> TRAILS = new WeakHashMap<>();

    private ProphetHaloTrails() {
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

    public static void capture(IProphet prophet, int index, Vec3 position) {
        if (index < 0 || index >= HALO_COUNT) {
            return;
        }
        HaloTrailData data = TRAILS.computeIfAbsent(prophet, halo -> new HaloTrailData());
        List<TrailPosition> list = data.lists.get(index);
        int tickCount = prophet.prophetMob().tickCount;
        if (tickCount != data.lastTicks[index]) {
            data.lastTicks[index] = tickCount;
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

    public static List<TrailPosition> get(IProphet prophet, int index) {
        HaloTrailData data = TRAILS.get(prophet);
        if (data == null || index < 0 || index >= HALO_COUNT) {
            return null;
        }
        return data.lists.get(index);
    }

    public static boolean hasTrails(IProphet prophet) {
        return TRAILS.containsKey(prophet);
    }

    public static void clear(IProphet prophet) {
        TRAILS.remove(prophet);
    }

    public static void clear(IProphet prophet, int index) {
        HaloTrailData data = TRAILS.get(prophet);
        if (data == null || index < 0 || index >= HALO_COUNT) {
            return;
        }
        data.lists.get(index).clear();
    }
}
