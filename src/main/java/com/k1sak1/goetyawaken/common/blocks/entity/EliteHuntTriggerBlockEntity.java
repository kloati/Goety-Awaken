package com.k1sak1.goetyawaken.common.blocks.entity;

import com.k1sak1.goetyawaken.common.blocks.ModBlockEntities;
import com.k1sak1.goetyawaken.common.events.eliteassault.EliteAssaultSpawner;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

public class EliteHuntTriggerBlockEntity extends AbstractPlayerTriggerBlockEntity {

    public EliteHuntTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELITE_HUNT_TRIGGER_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    protected void onPlayerTriggered(ServerLevel level, ServerPlayer player, BlockPos pos) {
        EliteAssaultSpawner.triggerAssault(player);
    }
}
