package com.k1sak1.goetyawaken.common.entities.ai.hunter;

import com.k1sak1.goetyawaken.common.entities.ally.Integration.HunterServant;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class HunterServantHornGoal extends Goal {
    private final HunterServant servant;
    private int callTime;

    public HunterServantHornGoal(HunterServant servant) {
        this.servant = servant;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return this.servant.canUseHorn();
    }

    @Override
    public boolean canContinueToUse() {
        return this.callTime > 0 && this.servant.isHoldingHorn();
    }

    @Override
    public void start() {
        super.start();
        this.callTime = this.servant.getHornUseTime();
        this.servant.startUsingItem(this.servant.getHornHand());
        this.servant.buffAlliesWithHorn();
        this.servant.startHornCooldown();
    }

    @Override
    public void tick() {
        super.tick();
        --this.callTime;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void stop() {
        super.stop();
        this.servant.stopUsingItem();
        this.callTime = 0;
    }
}
