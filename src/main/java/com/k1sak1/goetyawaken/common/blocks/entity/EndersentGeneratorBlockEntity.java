package com.k1sak1.goetyawaken.common.blocks.entity;

import com.Polarice3.Goety.common.entities.util.SummonCircleBoss;
import com.k1sak1.goetyawaken.common.blocks.ModBlockEntities;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ally.ender.EndersentServant;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.state.BlockState;

public class EndersentGeneratorBlockEntity extends AbstractPlayerTriggerBlockEntity {

    public EndersentGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ENDERSENT_GENERATOR_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    protected void onPlayerTriggered(ServerLevel level, ServerPlayer player, BlockPos pos) {
        int eyeType = level.getRandom().nextIntBetweenInclusive(1, 10);
        EndersentServant endersent = new EndersentServant(ModEntityType.ENDERSENT_SERVANT.get(), level);
        endersent.setPos(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
        endersent.setEyeType(eyeType);
        endersent.isEnhanced = true;
        endersent.setHostile(true);
        endersent.applyEnhancedModifiers();
        endersent.setPersistenceRequired();
        endersent.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.TRIGGERED, null, null);
        level.addFreshEntity(new SummonCircleBoss(level, pos.above(), endersent));
    }
}
