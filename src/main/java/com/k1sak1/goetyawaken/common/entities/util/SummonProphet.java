package com.k1sak1.goetyawaken.common.entities.util;

import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.Prophet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;

public class SummonProphet extends AbstractProphetSummon {

    public SummonProphet(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void spawnSummon(ServerLevel serverLevel) {
        Prophet prophet = new Prophet(ModEntityType.PROPHET.get(), serverLevel);
        prophet.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
        prophet.setPersistenceRequired();
        prophet.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(this.blockPosition()),
                MobSpawnType.MOB_SUMMONED, null, null);
        serverLevel.addFreshEntity(prophet);
    }
}
