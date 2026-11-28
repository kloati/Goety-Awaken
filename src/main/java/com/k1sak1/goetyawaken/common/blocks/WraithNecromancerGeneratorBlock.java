package com.k1sak1.goetyawaken.common.blocks;

import com.k1sak1.goetyawaken.common.blocks.entity.WraithNecromancerGeneratorBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class WraithNecromancerGeneratorBlock extends AbstractInvisibleTriggerBlock {

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WraithNecromancerGeneratorBlockEntity(pos, state);
    }
}
