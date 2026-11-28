package com.k1sak1.goetyawaken.common.ritual;

import com.Polarice3.Goety.init.ModSounds;
import com.k1sak1.goetyawaken.GoetyAwaken;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.Tags;

import java.util.List;

public final class NetherConversionTask {
    private static final double SPREAD_BLOCKS_PER_TICK = 0.32D;
    private static final int COLUMNS_PER_TICK = 64;
    private static final int LEVEL_EVENT_BUDGET = 4;
    private static final int BLOCK_FLAGS = 2 | 16;
    private static final int CHORUS_BLOCKS_PER_TICK = 8;
    private static final int WAIT_LOG_INTERVAL = 600;

    private final ServerLevel level;
    private final BlockPos center;
    private final int centerX;
    private final int centerZ;
    private final int radiusSq;
    private final int[] columnXs;
    private final int[] columnZs;
    private final int[] columnOrder;
    private final Long2IntOpenHashMap remainingColumns;
    private final LongOpenHashSet biomeFilledChunks = new LongOpenHashSet();
    private final LongOpenHashSet ticketedChunks = new LongOpenHashSet();
    private final LongArrayList pendingReleases = new LongArrayList();
    private final Long2IntOpenHashMap releaseTicks = new Long2IntOpenHashMap();

    private int columnIndex;
    private int activeTicks;
    private int lastWaitLogTick;
    private int levelEventBudget;
    private boolean finished;
    private BlockPos lastConvertedPos;
    private boolean chorusPending;
    private int chorusX;
    private int chorusZ;
    private int chorusY;
    private long chorusChunkKey;

    private Holder<Biome> crimsonForest;
    private Holder<Biome> soulSandValley;
    private Holder<Biome> basaltDeltas;
    private Holder<Biome> netherWastes;

    public static void start(ServerLevel level, BlockPos center, int radius) {
        NetherConversionManager.start(level, center, radius);
    }

    NetherConversionTask(ServerLevel level, BlockPos center, int radius) {
        this.level = level;
        this.center = center.immutable();
        this.centerX = this.center.getX();
        this.centerZ = this.center.getZ();
        this.radiusSq = radius * radius;

        int centerX = this.centerX;
        int centerZ = this.centerZ;
        int boxSide = radius * 2 + 1;
        int[] xs = new int[boxSide * boxSide];
        int[] zs = new int[boxSide * boxSide];
        int size = 0;
        for (int dz = -radius; dz <= radius; dz++) {
            int remaining = this.radiusSq - dz * dz;
            if (remaining < 0) {
                continue;
            }
            int maxDx = (int) Math.sqrt(remaining);
            for (int dx = -maxDx; dx <= maxDx; dx++) {
                xs[size] = centerX + dx;
                zs[size] = centerZ + dz;
                size++;
            }
        }

        int[] counts = new int[this.radiusSq + 1];
        for (int i = 0; i < size; i++) {
            int dx = xs[i] - centerX;
            int dz = zs[i] - centerZ;
            counts[dx * dx + dz * dz]++;
        }
        int[] starts = new int[this.radiusSq + 2];
        int total = 0;
        for (int distanceSq = 0; distanceSq <= this.radiusSq; distanceSq++) {
            starts[distanceSq] = total;
            total += counts[distanceSq];
        }
        starts[this.radiusSq + 1] = total;
        int[] cursor = starts.clone();
        int[] order = new int[size];
        for (int i = 0; i < size; i++) {
            int dx = xs[i] - centerX;
            int dz = zs[i] - centerZ;
            int distanceSq = dx * dx + dz * dz;
            order[cursor[distanceSq]++] = i;
        }
        RandomSource random = level.random;
        for (int distanceSq = 0; distanceSq <= this.radiusSq; distanceSq++) {
            int from = starts[distanceSq];
            int to = starts[distanceSq + 1];
            for (int i = to - 1; i > from; i--) {
                int j = from + random.nextInt(i - from + 1);
                int swap = order[i];
                order[i] = order[j];
                order[j] = swap;
            }
        }
        this.columnXs = xs;
        this.columnZs = zs;
        this.columnOrder = order;
        this.remainingColumns = new Long2IntOpenHashMap();
        for (int i = 0; i < size; i++) {
            this.remainingColumns.addTo(ChunkPos.asLong(xs[i] >> 4, zs[i] >> 4), 1);
        }
    }

    boolean tick(long deadline) {
        if (this.finished) {
            return false;
        }
        MinecraftServer server = this.level.getServer();
        if (server == null || !server.isRunning() || server.getLevel(this.level.dimension()) != this.level) {
            this.abandon();
            return false;
        }
        this.activeTicks++;
        this.levelEventBudget = LEVEL_EVENT_BUDGET;
        this.releaseDueTickets();
        if (this.columnIndex >= this.columnOrder.length) {
            return this.finishTask();
        }
        double allowedRadius = this.activeTicks * SPREAD_BLOCKS_PER_TICK;
        double allowedSq = allowedRadius * allowedRadius;
        int converted = 0;
        while (this.columnIndex < this.columnOrder.length) {
            if (this.chorusPending) {
                LevelChunk chorusChunk = this.getLoadedChunk(this.chorusChunkKey);
                if (chorusChunk == null) {
                    return true;
                }
                if (!this.continueChorus(chorusChunk)) {
                    return true;
                }
                this.chorusPending = false;
                this.finishColumn(this.chorusChunkKey, chorusChunk);
                return true;
            }
            int index = this.columnOrder[this.columnIndex];
            int x = this.columnXs[index];
            int z = this.columnZs[index];
            int dx = x - this.centerX;
            int dz = z - this.centerZ;
            if (dx * dx + dz * dz > allowedSq) {
                return true;
            }
            long chunkKey = ChunkPos.asLong(x >> 4, z >> 4);
            LevelChunk chunk = this.ensureChunk(chunkKey);
            if (chunk == null) {
                return true;
            }
            if (!this.convertColumn(chunk, x, z)) {
                this.chorusPending = true;
                this.chorusChunkKey = chunkKey;
                return true;
            }
            this.finishColumn(chunkKey, chunk);
            converted++;
            if (converted >= COLUMNS_PER_TICK || System.nanoTime() >= deadline) {
                return true;
            }
        }
        return this.finishTask();
    }

    private LevelChunk ensureChunk(long chunkKey) {
        if (!this.ticketedChunks.contains(chunkKey)) {
            NetherConversionManager.acquireChunk(this.level, chunkKey);
            this.ticketedChunks.add(chunkKey);
        }
        return this.getLoadedChunk(chunkKey);
    }

    private LevelChunk getLoadedChunk(long chunkKey) {
        int chunkX = ChunkPos.getX(chunkKey);
        int chunkZ = ChunkPos.getZ(chunkKey);
        LevelChunk chunk = this.level.getChunkSource().getChunkNow(chunkX, chunkZ);
        if (chunk == null || !chunk.getFullStatus().isOrAfter(FullChunkStatus.BLOCK_TICKING)) {
            if (this.activeTicks - this.lastWaitLogTick >= WAIT_LOG_INTERVAL) {
                this.lastWaitLogTick = this.activeTicks;
                GoetyAwaken.LOGGER.info("Waiting for chunk [{}, {}] for nether conversion", chunkX, chunkZ);
            }
            return null;
        }
        return chunk;
    }

    private void finishColumn(long chunkKey, LevelChunk chunk) {
        this.columnIndex++;
        if (this.biomeFilledChunks.add(chunkKey)) {
            this.applyBiomes(chunk);
        }
        int remaining = this.remainingColumns.addTo(chunkKey, -1);
        if (remaining > 0) {
            return;
        }
        this.remainingColumns.remove(chunkKey);
        if (this.lastConvertedPos != null) {
            this.level.playSound(null, this.lastConvertedPos, ModSounds.NETHER_SPREAD.get(), SoundSource.BLOCKS,
                    0.35F, 0.9F + this.level.random.nextFloat() * 0.2F);
        }
        this.ticketedChunks.remove(chunkKey);
        this.pendingReleases.add(chunkKey);
        this.releaseTicks.put(chunkKey, this.activeTicks + 1);
    }

    private void releaseDueTickets() {
        if (this.pendingReleases.isEmpty()) {
            return;
        }
        for (int i = this.pendingReleases.size() - 1; i >= 0; i--) {
            long chunkKey = this.pendingReleases.getLong(i);
            if (this.releaseTicks.get(chunkKey) <= this.activeTicks) {
                NetherConversionManager.releaseChunk(this.level, chunkKey);
                this.releaseTicks.remove(chunkKey);
                this.pendingReleases.removeLong(i);
            }
        }
    }

    private boolean finishTask() {
        if (!this.pendingReleases.isEmpty()) {
            return true;
        }
        this.finished = true;
        return false;
    }

    private boolean convertColumn(LevelChunk chunk, int x, int z) {
        int minY = this.level.getMinBuildHeight();
        int topY = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (topY < minY) {
            return true;
        }
        BlockPos top = new BlockPos(x, topY, z);
        BlockState topState = chunk.getBlockState(top);
        if (topState.is(Blocks.CHORUS_PLANT) || topState.is(Blocks.CHORUS_FLOWER)) {
            this.chorusX = x;
            this.chorusZ = z;
            this.chorusY = topY;
            return this.continueChorus(chunk);
        }
        BlockPos surface = this.findSurface(chunk, x, z, topY);
        if (surface == null) {
            return true;
        }
        this.convertSurface(chunk, surface);
        return true;
    }

    private boolean continueChorus(LevelChunk chunk) {
        int minY = this.level.getMinBuildHeight();
        int budget = CHORUS_BLOCKS_PER_TICK;
        int y = this.chorusY;
        while (y >= minY && budget > 0) {
            BlockPos pos = new BlockPos(this.chorusX, y, this.chorusZ);
            BlockState state = chunk.getBlockState(pos);
            if (!state.is(Blocks.CHORUS_PLANT) && !state.is(Blocks.CHORUS_FLOWER)) {
                break;
            }
            BlockState mapped = state.is(Blocks.CHORUS_FLOWER)
                    ? Blocks.NETHER_WART_BLOCK.defaultBlockState()
                    : Blocks.CRIMSON_STEM.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
            this.placeBlock(pos, mapped, false);
            budget--;
            y--;
        }
        this.chorusY = y;
        if (y >= minY && budget == 0) {
            BlockState remaining = chunk.getBlockState(new BlockPos(this.chorusX, y, this.chorusZ));
            if (remaining.is(Blocks.CHORUS_PLANT) || remaining.is(Blocks.CHORUS_FLOWER)) {
                return false;
            }
        }
        if (y >= minY) {
            BlockPos ground = new BlockPos(this.chorusX, y, this.chorusZ);
            BlockState groundState = chunk.getBlockState(ground);
            if (!groundState.isAir() && !groundState.hasBlockEntity()) {
                this.convertSurface(chunk, this.adjustPlant(chunk, ground));
            }
        }
        return true;
    }

    private int convertSurface(LevelChunk chunk, BlockPos surface) {
        BlockState surfaceState = chunk.getBlockState(surface);
        if (surfaceState.isAir() || surfaceState.hasBlockEntity()) {
            return 0;
        }
        BlockState above = chunk.getBlockState(surface.above());
        NetherConversionRules.SurfaceConversion conversion = NetherConversionRules.surface(this.level, surface,
                surfaceState, above, this.level.random);
        int blocks = 0;
        if (conversion != null) {
            if (conversion.state() != null) {
                this.placeBlock(surface, conversion.state(), true);
                blocks++;
            }
            if (conversion.aboveState() != null) {
                this.placeBlock(surface.above(), conversion.aboveState(), false);
                blocks++;
            }
        }
        BlockPos below = surface.below();
        if (below.getY() >= this.level.getMinBuildHeight()) {
            BlockState belowState = chunk.getBlockState(below);
            BlockState mapped = NetherConversionRules.subsurface(belowState);
            if (mapped != null) {
                this.placeBlock(below, mapped, false);
                blocks++;
            }
        }
        return blocks;
    }

    private BlockPos findSurface(LevelChunk chunk, int x, int z, int topY) {
        int minY = this.level.getMinBuildHeight();
        int maxY = this.level.getMaxBuildHeight() - 1;
        BlockPos top = new BlockPos(x, topY, z);
        if (Math.abs(topY - this.center.getY()) <= 24) {
            return this.adjustPlant(chunk, top);
        }
        int max = Math.min(maxY, this.center.getY() + 8);
        int min = Math.max(minY, this.center.getY() - 16);
        for (int y = max; y >= min; y--) {
            BlockPos candidate = new BlockPos(x, y, z);
            BlockState state = chunk.getBlockState(candidate);
            if (!state.isAir() && state.getFluidState().isEmpty()
                    && !(state.getBlock() instanceof BaseFireBlock)) {
                return this.adjustPlant(chunk, candidate);
            }
        }
        return this.adjustPlant(chunk, top);
    }

    private BlockPos adjustPlant(LevelChunk chunk, BlockPos pos) {
        BlockState state = chunk.getBlockState(pos);
        if (state.getBlock() instanceof IPlantable || state.getBlock() instanceof SnowLayerBlock) {
            BlockPos below = pos.below();
            if (below.getY() >= this.level.getMinBuildHeight()) {
                return below;
            }
        }
        return pos;
    }

    private void placeBlock(BlockPos pos, BlockState state, boolean surface) {
        this.level.setBlock(pos, state, BLOCK_FLAGS);
        if (!surface) {
            return;
        }
        this.lastConvertedPos = pos;
        if (this.level.random.nextInt(6) == 0) {
            this.level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5D, pos.getY() + 1.05D, pos.getZ() + 0.5D,
                    1, 0.25D, 0.1D, 0.25D, 0.005D);
        }
        if (this.levelEventBudget > 0 && this.level.random.nextInt(10) == 0) {
            this.level.levelEvent(2001, pos, Block.getId(state));
            this.levelEventBudget--;
        }
    }

    private void applyBiomes(LevelChunk chunk) {
        try {
            if (this.netherWastes == null) {
                Registry<Biome> registry = this.level.registryAccess().registryOrThrow(Registries.BIOME);
                this.crimsonForest = registry.getHolder(Biomes.CRIMSON_FOREST).orElse(null);
                this.soulSandValley = registry.getHolder(Biomes.SOUL_SAND_VALLEY).orElse(null);
                this.basaltDeltas = registry.getHolder(Biomes.BASALT_DELTAS).orElse(null);
                this.netherWastes = registry.getHolder(Biomes.NETHER_WASTES).orElse(null);
            }
            if (this.netherWastes == null) {
                return;
            }
            chunk.fillBiomesFromNoise(this.makeBiomeResolver(chunk),
                    this.level.getChunkSource().randomState().sampler());
            chunk.setUnsaved(true);
            this.level.getChunkSource().chunkMap.resendBiomesForChunks(List.of((ChunkAccess) chunk));
        } catch (Exception exception) {
            GoetyAwaken.LOGGER.error("Failed to convert biomes for chunk {}", chunk.getPos(), exception);
        }
    }

    private BiomeResolver makeBiomeResolver(ChunkAccess chunk) {
        int centerX = this.centerX;
        int centerZ = this.centerZ;
        int radiusSq = this.radiusSq;
        return (quartX, quartY, quartZ, sampler) -> {
            Holder<Biome> original = chunk.getNoiseBiome(quartX, quartY, quartZ);
            int minX = QuartPos.toBlock(quartX);
            int minZ = QuartPos.toBlock(quartZ);
            int dx = centerX < minX ? minX - centerX : (centerX > minX + 3 ? centerX - (minX + 3) : 0);
            int dz = centerZ < minZ ? minZ - centerZ : (centerZ > minZ + 3 ? centerZ - (minZ + 3) : 0);
            if (dx * dx + dz * dz <= radiusSq) {
                return this.mapBiome(original);
            }
            return original;
        };
    }

    private Holder<Biome> mapBiome(Holder<Biome> original) {
        if (original.is(BiomeTags.IS_NETHER)) {
            return original;
        }
        if (this.level.dimension() == Level.END) {
            return this.netherWastes;
        }
        if (original.is(BiomeTags.IS_FOREST) || original.is(Tags.Biomes.IS_SWAMP)) {
            return this.crimsonForest != null ? this.crimsonForest : this.netherWastes;
        }
        if (original.is(Tags.Biomes.IS_SANDY)) {
            return this.soulSandValley != null ? this.soulSandValley : this.netherWastes;
        }
        if (original.is(BiomeTags.IS_MOUNTAIN)) {
            return this.basaltDeltas != null ? this.basaltDeltas : this.netherWastes;
        }
        return this.netherWastes;
    }

    void cancel() {
        if (this.finished) {
            return;
        }
        this.finished = true;
        for (int i = 0; i < this.pendingReleases.size(); i++) {
            NetherConversionManager.releaseChunk(this.level, this.pendingReleases.getLong(i));
        }
        this.pendingReleases.clear();
        this.releaseTicks.clear();
        for (long chunkKey : this.ticketedChunks) {
            NetherConversionManager.releaseChunk(this.level, chunkKey);
        }
        this.ticketedChunks.clear();
        this.biomeFilledChunks.clear();
        this.chorusPending = false;
    }

    void abandon() {
        this.finished = true;
        this.pendingReleases.clear();
        this.releaseTicks.clear();
        this.ticketedChunks.clear();
        this.biomeFilledChunks.clear();
        this.chorusPending = false;
    }
}
