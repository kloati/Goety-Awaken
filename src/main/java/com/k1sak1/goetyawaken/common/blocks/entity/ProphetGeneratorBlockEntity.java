package com.k1sak1.goetyawaken.common.blocks.entity;

import com.k1sak1.goetyawaken.common.blocks.ModBlockEntities;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.util.SummonProphet;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

public class ProphetGeneratorBlockEntity extends AbstractPlayerTriggerBlockEntity {

    public ProphetGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PROPHET_GENERATOR_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    protected void onPlayerTriggered(ServerLevel level, ServerPlayer player, BlockPos pos) {
        SummonProphet summon = new SummonProphet(ModEntityType.SUMMON_PROPHET.get(), level);
        summon.moveTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        level.addFreshEntity(summon);
    }
}
