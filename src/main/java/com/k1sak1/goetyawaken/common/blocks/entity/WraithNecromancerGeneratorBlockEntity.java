package com.k1sak1.goetyawaken.common.blocks.entity;

import com.k1sak1.goetyawaken.common.blocks.ModBlockEntities;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.hostile.undead.necromancer.WraithNecromancer;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;

public class WraithNecromancerGeneratorBlockEntity extends AbstractMiniBossGeneratorBlockEntity {

    public WraithNecromancerGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WRAITH_NECROMANCER_GENERATOR_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    protected Mob createBoss(ServerLevel level) {
        return new WraithNecromancer(ModEntityType.WRAITH_NECROMANCER.get(), level);
    }
}
