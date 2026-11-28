package com.k1sak1.goetyawaken.common.entities.ai.hunter;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.Optional;

public class WakeUpGoal extends Goal {
    private final PathfinderMob creature;

    public WakeUpGoal(PathfinderMob creature) {
        this.creature = creature;
    }

    @Override
    public boolean canUse() {
        if (this.creature.level().isDay() && this.creature.isSleeping()) {
            return true;
        }
        Optional<BlockPos> sleepingPos = this.creature.getSleepingPos();
        return sleepingPos.isPresent() && this.creature.getY() <= (double) sleepingPos.get().getY() + 0.4D
                && !sleepingPos.get().closerThan(this.creature.blockPosition(), 1.14D)
                && this.creature.isSleeping();
    }

    @Override
    public void start() {
        super.start();
        this.creature.stopSleeping();
    }
}
