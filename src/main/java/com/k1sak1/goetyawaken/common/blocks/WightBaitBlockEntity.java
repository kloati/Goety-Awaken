package com.k1sak1.goetyawaken.common.blocks;

import com.Polarice3.Goety.common.events.WightSpawner;
import com.k1sak1.goetyawaken.common.blocks.entity.AbstractPlayerTriggerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

public class WightBaitBlockEntity extends AbstractPlayerTriggerBlockEntity {

    public WightBaitBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WIGHT_BAIT_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    protected void onPlayerTriggered(ServerLevel level, ServerPlayer player, BlockPos pos) {
        WightSpawner wightSpawner = new WightSpawner();
        var silentSource = player.createCommandSourceStack().withSuppressedOutput();
        wightSpawner.forceSpawn(level, player, silentSource);
    }
}
