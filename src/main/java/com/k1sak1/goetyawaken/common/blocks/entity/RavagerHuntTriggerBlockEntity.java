package com.k1sak1.goetyawaken.common.blocks.entity;

import com.Polarice3.Goety.common.events.IllagerSpawner;
import com.k1sak1.goetyawaken.common.blocks.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

public class RavagerHuntTriggerBlockEntity extends AbstractPlayerTriggerBlockEntity {

    public RavagerHuntTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RAVAGER_HUNT_TRIGGER_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    protected void onPlayerTriggered(ServerLevel level, ServerPlayer player, BlockPos pos) {
        IllagerSpawner illagerSpawner = new IllagerSpawner();
        var silentSource = player.createCommandSourceStack().withSuppressedOutput();
        illagerSpawner.forceSpawn(level, player, silentSource);
    }
}
