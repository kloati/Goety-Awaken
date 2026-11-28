package com.k1sak1.goetyawaken.common.world;

import com.k1sak1.goetyawaken.common.blocks.NetherReactorCoreBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashSet;
import java.util.Set;

public final class NetherSpireBuilder {
    private NetherSpireBuilder() {
    }

    public static void build(ServerLevel level, BlockPos corePos) {
        BlockPos origin = corePos.offset(-8, -3, -8);
        Set<BlockPos> protectedBlocks = new HashSet<>(NetherReactorCoreBlock.allStructureBlocks(corePos));
        for (int y = 0; y < NetherSpirePattern.SIZE_Y; y++) {
            for (int z = 0; z < NetherSpirePattern.SIZE_Z; z++) {
                for (int x = 0; x < NetherSpirePattern.SIZE_X; x++) {
                    char cell = NetherSpirePattern.at(x, y, z);
                    if (cell == NetherSpirePattern.KEEP) {
                        continue;
                    }
                    BlockPos pos = origin.offset(x, y, z);
                    if (!level.isInWorldBounds(pos)) {
                        continue;
                    }
                    if (pos.equals(corePos) || protectedBlocks.contains(pos)) {
                        continue;
                    }
                    BlockState current = level.getBlockState(pos);
                    if (current.getDestroySpeed(level, pos) < 0.0F) {
                        continue;
                    }
                    if (cell == NetherSpirePattern.NETHERRACK) {
                        if (!current.is(Blocks.NETHERRACK)) {
                            level.setBlock(pos, Blocks.NETHERRACK.defaultBlockState(), Block.UPDATE_CLIENTS);
                        }
                    } else if (!current.isAir()) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }

    public static void decay(ServerLevel level, BlockPos corePos, RandomSource random) {
        BlockPos origin = corePos.offset(-8, -3, -8);
        for (int y = 2; y < NetherSpirePattern.SIZE_Y; y++) {
            for (int x = 0; x < NetherSpirePattern.SIZE_X; x++) {
                for (int z = 0; z < NetherSpirePattern.SIZE_Z; z++) {
                    BlockPos pos = origin.offset(x, y, z);
                    if (!level.isInWorldBounds(pos)) {
                        continue;
                    }
                    if (!level.getBlockState(pos).is(Blocks.NETHERRACK)) {
                        continue;
                    }
                    boolean exposed = false;
                    for (Direction direction : Direction.Plane.HORIZONTAL) {
                        int nx = x + direction.getStepX();
                        int nz = z + direction.getStepZ();
                        if (nx < 0 || nx >= NetherSpirePattern.SIZE_X || nz < 0
                                || nz >= NetherSpirePattern.SIZE_Z) {
                            exposed = true;
                            break;
                        }
                        if (level.getBlockState(pos.relative(direction)).isAir()) {
                            exposed = true;
                            break;
                        }
                    }
                    if (exposed && random.nextFloat() < 0.25F) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }
}
