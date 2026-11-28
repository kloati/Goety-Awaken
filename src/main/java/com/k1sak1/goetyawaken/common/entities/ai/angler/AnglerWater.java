package com.k1sak1.goetyawaken.common.entities.ai.angler;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import com.k1sak1.goetyawaken.common.entities.ally.illager.AnglerBoats;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public final class AnglerWater {
    public static final int RADIUS = 8;
    public static final int CROWD_DISTANCE = 10;
    public static final int RELOCATE_MIN = 4;
    public static final int RELOCATE_MAX = 24;
    public static final int RELOCATE_SAMPLES = 8;
    private static final int[] LAYERS = {0, -1, 1, -2, 2, -3, 3};
    private static final int[] DIR_X = {1, 1, 0, -1, -1, -1, 0, 1};
    private static final int[] DIR_Z = {0, 1, 1, 1, 0, -1, -1, -1};
    private static final int PER_TICK = 64;
    private static final int TOTAL_BUDGET = 1200;
    private static final int MAX_CANDIDATES = 24;
    private static final int OPEN_CHECK_LIMIT = 6;

    private AnglerWater() {
    }

    public static boolean isWater(Level level, BlockPos pos) {
        return level.hasChunkAt(pos) && level.getBlockState(pos).getFluidState().is(FluidTags.WATER);
    }

    public static boolean cheapOpenWater(Level level, BlockPos pos) {
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                BlockPos probe = pos.offset(dx, 0, dz);
                if (!level.hasChunkAt(probe)) {
                    return false;
                }
                BlockState state = level.getBlockState(probe);
                if (!state.getFluidState().is(FluidTags.WATER) || !state.getCollisionShape(level, probe).isEmpty()) {
                    return false;
                }
            }
        }
        BlockPos above = pos.above();
        if (!level.hasChunkAt(above)) {
            return false;
        }
        return level.getBlockState(above).getCollisionShape(level, above).isEmpty();
    }

    public static boolean isOpenWater(Level level, BlockPos pos) {
        OpenType type = OpenType.INVALID;
        for (int y = -1; y <= 2; ++y) {
            OpenType area = typeForArea(level, pos.offset(-2, y, -2), pos.offset(2, y, 2));
            if (area == OpenType.INVALID) {
                return false;
            }
            if (area == OpenType.ABOVE_WATER && type == OpenType.INVALID) {
                return false;
            }
            if (area == OpenType.INSIDE_WATER && type == OpenType.ABOVE_WATER) {
                return false;
            }
            type = area;
        }
        return true;
    }

    private static OpenType typeForArea(Level level, BlockPos first, BlockPos second) {
        OpenType result = null;
        for (BlockPos pos : BlockPos.betweenClosed(first, second)) {
            OpenType type = typeForBlock(level, pos);
            if (result == null) {
                result = type;
            } else if (result != type) {
                return OpenType.INVALID;
            }
        }
        return result == null ? OpenType.INVALID : result;
    }

    private static OpenType typeForBlock(Level level, BlockPos pos) {
        if (!level.hasChunkAt(pos)) {
            return OpenType.INVALID;
        }
        BlockState state = level.getBlockState(pos);
        if (!state.isAir() && !state.is(Blocks.LILY_PAD)) {
            FluidState fluid = state.getFluidState();
            if (fluid.is(FluidTags.WATER) && fluid.isSource()
                    && state.getCollisionShape(level, pos).isEmpty()) {
                return OpenType.INSIDE_WATER;
            }
            return OpenType.INVALID;
        }
        return OpenType.ABOVE_WATER;
    }

    private enum OpenType {
        ABOVE_WATER,
        INSIDE_WATER,
        INVALID
    }

    public static final class Search {
        private final List<BlockPos> candidates = new ArrayList<>();
        private final int maxRadius;
        private int ring;
        private int layer;
        private int step;
        private int visits;
        private boolean finished;

        public Search(int maxRadius) {
            this.maxRadius = maxRadius;
        }

        public boolean finished() {
            return this.finished;
        }

        public void tick(Level level, BlockPos anchor, Predicate<BlockPos> accept) {
            if (this.finished) {
                return;
            }
            int budget = PER_TICK;
            while (budget > 0 && !this.finished) {
                if (this.visits >= TOTAL_BUDGET || this.ring > this.maxRadius) {
                    this.finished = true;
                    break;
                }
                int perimeter = this.ring == 0 ? 1 : 8 * this.ring;
                if (this.step >= perimeter) {
                    this.step = 0;
                    ++this.layer;
                    if (this.layer >= LAYERS.length) {
                        this.layer = 0;
                        ++this.ring;
                    }
                    continue;
                }
                int half = this.ring;
                int index = this.step;
                int dx;
                int dz;
                if (this.ring == 0) {
                    dx = 0;
                    dz = 0;
                } else if (index < 2 * half) {
                    dx = -half + index;
                    dz = -half;
                } else if (index < 4 * half) {
                    dx = half;
                    dz = -half + (index - 2 * half);
                } else if (index < 6 * half) {
                    dx = half - (index - 4 * half);
                    dz = half;
                } else {
                    dx = -half;
                    dz = half - (index - 6 * half);
                }
                ++this.step;
                --budget;
                ++this.visits;
                BlockPos pos = anchor.offset(dx, LAYERS[this.layer], dz);
                if (!isWater(level, pos)) {
                    continue;
                }
                if (accept != null && !accept.test(pos)) {
                    continue;
                }
                this.candidates.add(pos.immutable());
                if (this.candidates.size() >= MAX_CANDIDATES) {
                    this.finished = true;
                }
            }
        }

        @Nullable
        public BlockPos best(Level level, BlockPos anchor, boolean requireShore) {
            if (this.candidates.isEmpty()) {
                return null;
            }
            List<BlockPos> sorted = new ArrayList<>(this.candidates);
            sorted.sort(Comparator.comparingDouble(pos -> pos.distSqr(anchor)));
            BlockPos fallback = null;
            int checked = 0;
            for (BlockPos pos : sorted) {
                if (++checked > OPEN_CHECK_LIMIT) {
                    break;
                }
                boolean shore = !requireShore || AnglerBoats.standableNear(level, pos) != null;
                if (cheapOpenWater(level, pos)) {
                    if (shore) {
                        return pos;
                    }
                    if (fallback == null) {
                        fallback = pos;
                    }
                } else if (shore && fallback == null) {
                    fallback = pos;
                }
            }
            return fallback;
        }
    }

    public static final class Relocate {
        private static final int RING_COUNT = ((RELOCATE_MAX - RELOCATE_MIN) / 2) + 1;
        private final int phase;
        private int ringIndex;
        private int sample;
        private boolean finished;
        @Nullable
        private BlockPos result;
        @Nullable
        private BlockPos fallback;

        public Relocate(RandomSource random) {
            this.phase = random.nextInt(RELOCATE_SAMPLES);
        }

        public boolean finished() {
            return this.finished;
        }

        @Nullable
        public BlockPos result() {
            return this.result != null ? this.result : this.fallback;
        }

        public void tick(Level level, BlockPos oldSpot, int ringsPerCall, boolean requireShore,
                Predicate<BlockPos> accept) {
            if (this.finished) {
                return;
            }
            int rings = 0;
            while (!this.finished && rings < ringsPerCall) {
                if (this.ringIndex >= RING_COUNT) {
                    this.finished = true;
                    break;
                }
                if (this.sample >= RELOCATE_SAMPLES) {
                    this.sample = 0;
                    ++this.ringIndex;
                    ++rings;
                    continue;
                }
                int distance = RELOCATE_MIN + this.ringIndex * 2;
                int direction = (this.sample + this.phase) % RELOCATE_SAMPLES;
                ++this.sample;
                BlockPos pos = findWater(level, oldSpot, DIR_X[direction] * distance, DIR_Z[direction] * distance);
                if (pos == null) {
                    continue;
                }
                if (accept != null && !accept.test(pos)) {
                    continue;
                }
                if (requireShore && AnglerBoats.standableNear(level, pos) == null) {
                    continue;
                }
                if (cheapOpenWater(level, pos)) {
                    this.result = pos;
                    this.finished = true;
                } else if (this.fallback == null) {
                    this.fallback = pos;
                }
            }
            if (this.ringIndex >= RING_COUNT) {
                this.finished = true;
            }
        }

        @Nullable
        private static BlockPos findWater(Level level, BlockPos oldSpot, int dx, int dz) {
            for (int dy : LAYERS) {
                BlockPos pos = oldSpot.offset(dx, dy, dz);
                if (!level.hasChunkAt(pos) || !isWater(level, pos)) {
                    continue;
                }
                BlockPos above = pos.above();
                if (!level.hasChunkAt(above)
                        || !level.getBlockState(above).getCollisionShape(level, above).isEmpty()) {
                    continue;
                }
                return pos.immutable();
            }
            return null;
        }
    }
}
