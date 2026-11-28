package com.k1sak1.goetyawaken.common.ritual;

import com.Polarice3.Goety.init.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.util.RandomSource;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.Tags;

public final class NetherConversionRules {
    public record SurfaceConversion(BlockState state, BlockState aboveState) {
    }

    private NetherConversionRules() {
    }

    public static SurfaceConversion surface(ServerLevel level, BlockPos pos, BlockState state, BlockState above,
            RandomSource random) {
        if (state.is(Tags.Blocks.ORES_IRON) || state.is(Tags.Blocks.ORES_GOLD)) {
            return new SurfaceConversion(Blocks.NETHER_GOLD_ORE.defaultBlockState(), null);
        }
        if (state.is(Tags.Blocks.ORES_COAL) || state.is(Tags.Blocks.ORES_COPPER)) {
            return new SurfaceConversion(Blocks.NETHER_QUARTZ_ORE.defaultBlockState(), null);
        }
        if (state.is(BlockTags.LOGS_THAT_BURN)) {
            return new SurfaceConversion(withAxis(Blocks.BASALT.defaultBlockState(), state), null);
        }
        if (canBeReplaced(level, pos, state) && !state.isAir()
                && !(state.getBlock() instanceof LiquidBlock)
                && !(state.getBlock() instanceof BaseFireBlock)) {
            boolean placeFire = false;
            if (state.getBlock() instanceof IPlantable plantable) {
                if (!Blocks.NETHERRACK.defaultBlockState().canSustainPlant(level, pos.below(), Direction.UP,
                        plantable)) {
                    placeFire = true;
                }
            } else if (random.nextFloat() <= 0.15F) {
                placeFire = true;
            }
            if (placeFire) {
                return new SurfaceConversion(BaseFireBlock.getState(level, pos), null);
            }
            return new SurfaceConversion(null, null);
        }
        if (state.is(Blocks.WATER)) {
            return new SurfaceConversion(Blocks.MAGMA_BLOCK.defaultBlockState(), null);
        }
        if (state.is(Blocks.DRIPSTONE_BLOCK)) {
            return new SurfaceConversion(Blocks.BASALT.defaultBlockState(), null);
        }
        if (state.is(Blocks.ICE) || state.is(Blocks.PACKED_ICE) || state.is(Blocks.BLUE_ICE)) {
            return new SurfaceConversion(Blocks.BASALT.defaultBlockState(), null);
        }
        if (state.getBlock() instanceof SnowyDirtBlock) {
            BlockState blockstate = Blocks.CRIMSON_NYLIUM.defaultBlockState();
            Holder<Biome> holder = level.getBiome(pos);
            if (!holder.is(BiomeTags.IS_FOREST) && !holder.is(Tags.Biomes.IS_SWAMP)
                    && !holder.is(Biomes.CRIMSON_FOREST)) {
                blockstate = Blocks.NETHERRACK.defaultBlockState();
            }
            return new SurfaceConversion(blockstate, fireAboveIfUnsupported(level, pos, blockstate, above));
        }
        if (state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.ROOTED_DIRT)
                || state.is(Blocks.DIRT_PATH) || state.is(Blocks.FARMLAND)) {
            return new SurfaceConversion(Blocks.NETHERRACK.defaultBlockState(), null);
        }
        if (state.is(Blocks.GRAVEL)) {
            return new SurfaceConversion(Blocks.SOUL_SAND.defaultBlockState(), null);
        }
        if (state.is(Blocks.CLAY)) {
            return new SurfaceConversion(Blocks.NETHERRACK.defaultBlockState(), null);
        }
        if (state.is(Blocks.DEEPSLATE) || state.is(Blocks.TUFF)) {
            return new SurfaceConversion(Blocks.BLACKSTONE.defaultBlockState(), null);
        }
        if (state.is(Tags.Blocks.STONE)) {
            return new SurfaceConversion(Blocks.BLACKSTONE.defaultBlockState(), null);
        }
        if (state.is(Blocks.MUD) || state.is(Tags.Blocks.SAND)) {
            BlockState blockstate = Blocks.SOUL_SAND.defaultBlockState();
            return new SurfaceConversion(blockstate, fireAboveIfUnsupported(level, pos, blockstate, above));
        }
        if (state.is(Tags.Blocks.SANDSTONE)) {
            BlockState blockstate = Blocks.SOUL_SOIL.defaultBlockState();
            return new SurfaceConversion(blockstate, fireAboveIfUnsupported(level, pos, blockstate, above));
        }
        if (state.is(ModTags.Blocks.NETHER_SPREAD_REPLACEABLE)) {
            BlockState blockstate = Blocks.NETHERRACK.defaultBlockState();
            return new SurfaceConversion(blockstate, fireAboveIfUnsupported(level, pos, blockstate, above));
        }
        BlockState endState = endMapping(state);
        if (endState != null) {
            return new SurfaceConversion(endState, null);
        }
        return null;
    }

    public static BlockState subsurface(BlockState state) {
        if (state.isAir() || !state.getFluidState().isEmpty() || state.hasBlockEntity()
                || state.getBlock() instanceof BaseFireBlock) {
            return null;
        }
        if (state.is(Tags.Blocks.ORES_IRON) || state.is(Tags.Blocks.ORES_GOLD)) {
            return Blocks.NETHER_GOLD_ORE.defaultBlockState();
        }
        if (state.is(Tags.Blocks.ORES_COAL) || state.is(Tags.Blocks.ORES_COPPER)) {
            return Blocks.NETHER_QUARTZ_ORE.defaultBlockState();
        }
        if (state.is(BlockTags.LOGS_THAT_BURN)) {
            return withAxis(Blocks.BASALT.defaultBlockState(), state);
        }
        if (state.is(Blocks.DRIPSTONE_BLOCK)) {
            return Blocks.BASALT.defaultBlockState();
        }
        if (state.is(Blocks.ICE) || state.is(Blocks.PACKED_ICE) || state.is(Blocks.BLUE_ICE)) {
            return Blocks.BASALT.defaultBlockState();
        }
        if (state.getBlock() instanceof SnowyDirtBlock) {
            return Blocks.NETHERRACK.defaultBlockState();
        }
        if (state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.ROOTED_DIRT)
                || state.is(Blocks.DIRT_PATH) || state.is(Blocks.FARMLAND)) {
            return Blocks.NETHERRACK.defaultBlockState();
        }
        if (state.is(Tags.Blocks.STONE) || state.is(Blocks.DEEPSLATE) || state.is(Blocks.TUFF)) {
            return Blocks.BLACKSTONE.defaultBlockState();
        }
        if (state.is(Blocks.MUD) || state.is(Tags.Blocks.SAND)) {
            return Blocks.SOUL_SAND.defaultBlockState();
        }
        if (state.is(Tags.Blocks.SANDSTONE)) {
            return Blocks.SOUL_SOIL.defaultBlockState();
        }
        if (state.is(ModTags.Blocks.NETHER_SPREAD_REPLACEABLE)) {
            return Blocks.NETHERRACK.defaultBlockState();
        }
        if (state.is(Blocks.GRAVEL)) {
            return Blocks.SOUL_SAND.defaultBlockState();
        }
        if (state.is(Blocks.CLAY) || state.is(Blocks.MOSS_BLOCK) || state.is(Blocks.CALCITE)) {
            return Blocks.NETHERRACK.defaultBlockState();
        }
        return endMapping(state);
    }

    private static BlockState fireAboveIfUnsupported(ServerLevel level, BlockPos pos, BlockState newState,
            BlockState above) {
        if (above.getBlock() instanceof IPlantable plantable
                && !newState.canSustainPlant(level, pos, Direction.UP, plantable)) {
            return BaseFireBlock.getState(level, pos.above());
        }
        return null;
    }

    private static BlockState endMapping(BlockState state) {
        if (state.is(Blocks.END_STONE)) {
            return Blocks.NETHERRACK.defaultBlockState();
        }
        if (state.is(Blocks.END_STONE_BRICKS)) {
            return Blocks.NETHER_BRICKS.defaultBlockState();
        }
        if (state.is(Blocks.END_STONE_BRICK_STAIRS)) {
            return copyProperties(state, Blocks.NETHER_BRICK_STAIRS.defaultBlockState());
        }
        if (state.is(Blocks.END_STONE_BRICK_SLAB)) {
            return copyProperties(state, Blocks.NETHER_BRICK_SLAB.defaultBlockState());
        }
        if (state.is(Blocks.END_STONE_BRICK_WALL)) {
            return copyProperties(state, Blocks.NETHER_BRICK_WALL.defaultBlockState());
        }
        if (state.is(Blocks.PURPUR_BLOCK)) {
            return Blocks.BLACKSTONE.defaultBlockState();
        }
        if (state.is(Blocks.PURPUR_PILLAR)) {
            return copyProperties(state, Blocks.BASALT.defaultBlockState());
        }
        if (state.is(Blocks.PURPUR_STAIRS)) {
            return copyProperties(state, Blocks.BLACKSTONE_STAIRS.defaultBlockState());
        }
        if (state.is(Blocks.PURPUR_SLAB)) {
            return copyProperties(state, Blocks.BLACKSTONE_SLAB.defaultBlockState());
        }
        if (state.is(Blocks.CHORUS_FLOWER)) {
            return Blocks.NETHER_WART_BLOCK.defaultBlockState();
        }
        if (state.is(Blocks.CHORUS_PLANT)) {
            return Blocks.CRIMSON_STEM.defaultBlockState();
        }
        return null;
    }

    private static boolean canBeReplaced(ServerLevel level, BlockPos pos, BlockState state) {
        return state.canBeReplaced(new DirectionalPlaceContext(level, pos, Direction.DOWN, ItemStack.EMPTY,
                Direction.UP));
    }

    private static BlockState withAxis(BlockState target, BlockState source) {
        if (source.hasProperty(RotatedPillarBlock.AXIS)) {
            return target.setValue(RotatedPillarBlock.AXIS, source.getValue(RotatedPillarBlock.AXIS));
        }
        return target;
    }

    private static BlockState copyProperties(BlockState from, BlockState to) {
        for (Property<?> property : from.getProperties()) {
            if (to.hasProperty(property)) {
                to = copyProperty(from, to, property);
            }
        }
        return to;
    }

    private static <T extends Comparable<T>> BlockState copyProperty(BlockState from, BlockState to,
            Property<T> property) {
        return to.setValue(property, from.getValue(property));
    }
}
