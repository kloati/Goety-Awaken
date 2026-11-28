package com.k1sak1.goetyawaken.common.blocks.entity;

import com.Polarice3.Goety.common.entities.util.SummonCircleBoss;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class AbstractMiniBossGeneratorBlockEntity extends AbstractPlayerTriggerBlockEntity {

    protected AbstractMiniBossGeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected final void onPlayerTriggered(ServerLevel level, ServerPlayer player, BlockPos pos) {
        Mob boss = this.createBoss(level);
        boss.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        boss.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.TRIGGERED, null, null);
        boss.setPersistenceRequired();
        boss.setTarget(player);
        level.addFreshEntity(new SummonCircleBoss(level, pos, boss));
    }

    protected abstract Mob createBoss(ServerLevel level);
}
