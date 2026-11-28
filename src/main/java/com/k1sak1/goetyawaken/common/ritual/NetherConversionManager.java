package com.k1sak1.goetyawaken.common.ritual;

import com.k1sak1.goetyawaken.GoetyAwaken;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = GoetyAwaken.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class NetherConversionManager {
    private static final long TICK_BUDGET_NANOS = 3_000_000L;
    private static final long TASK_BUDGET_NANOS = 2_500_000L;
    private static final int TICKET_DISTANCE = 1;

    private static final Map<ResourceKey<Level>, List<NetherConversionTask>> TASKS = new HashMap<>();
    private static final Map<ResourceKey<Level>, Long2IntMap> TICKETS = new HashMap<>();

    private NetherConversionManager() {
    }

    public static void start(ServerLevel level, BlockPos center, int radius) {
        if (level.dimension() == Level.NETHER) {
            return;
        }
        TASKS.computeIfAbsent(level.dimension(), key -> new ArrayList<>())
                .add(new NetherConversionTask(level, center, radius));
    }

    static void acquireChunk(ServerLevel level, long chunkKey) {
        Long2IntMap counts = TICKETS.computeIfAbsent(level.dimension(), key -> new Long2IntOpenHashMap());
        int count = counts.get(chunkKey);
        if (count == 0) {
            ChunkPos pos = new ChunkPos(chunkKey);
            level.getChunkSource().addRegionTicket(TicketType.FORCED, pos, TICKET_DISTANCE, pos);
        }
        counts.put(chunkKey, count + 1);
    }

    static void releaseChunk(ServerLevel level, long chunkKey) {
        Long2IntMap counts = TICKETS.get(level.dimension());
        if (counts == null) {
            return;
        }
        int count = counts.get(chunkKey);
        if (count <= 0) {
            return;
        }
        if (count == 1) {
            counts.remove(chunkKey);
            ChunkPos pos = new ChunkPos(chunkKey);
            level.getChunkSource().removeRegionTicket(TicketType.FORCED, pos, TICKET_DISTANCE, pos);
        } else {
            counts.put(chunkKey, count - 1);
        }
        if (counts.isEmpty()) {
            TICKETS.remove(level.dimension());
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || TASKS.isEmpty()) {
            return;
        }
        long deadline = System.nanoTime() + TICK_BUDGET_NANOS;
        boolean timeUp = false;
        for (List<NetherConversionTask> tasks : TASKS.values()) {
            Iterator<NetherConversionTask> iterator = tasks.iterator();
            while (iterator.hasNext()) {
                NetherConversionTask task = iterator.next();
                long taskDeadline = Math.min(deadline, System.nanoTime() + TASK_BUDGET_NANOS);
                try {
                    if (!task.tick(taskDeadline)) {
                        iterator.remove();
                    }
                } catch (Exception exception) {
                    GoetyAwaken.LOGGER.error("Nether conversion task failed", exception);
                    task.cancel();
                    iterator.remove();
                }
                if (System.nanoTime() >= deadline || !event.haveTime()) {
                    timeUp = true;
                    break;
                }
            }
            if (timeUp) {
                break;
            }
        }
        TASKS.entrySet().removeIf(entry -> entry.getValue().isEmpty());
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            abandon(serverLevel.dimension());
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        for (ResourceKey<Level> dimension : new ArrayList<>(TASKS.keySet())) {
            abandon(dimension);
        }
        TICKETS.clear();
    }

    private static void abandon(ResourceKey<Level> dimension) {
        List<NetherConversionTask> tasks = TASKS.remove(dimension);
        if (tasks != null) {
            for (NetherConversionTask task : tasks) {
                task.abandon();
            }
        }
        TICKETS.remove(dimension);
    }
}
