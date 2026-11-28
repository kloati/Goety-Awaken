package com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet;

import com.k1sak1.goetyawaken.common.entities.ai.prophet.IProphet;
import net.minecraft.world.entity.ai.goal.Goal;

public class ProphetTransitionGoal extends Goal {

    private final IProphet prophet;

    public ProphetTransitionGoal(IProphet prophet) {
        this.prophet = prophet;
    }

    @Override
    public boolean canUse() {
        return this.prophet.prophetCaster().canStartTransform() && this.prophet.prophetMob().getTarget() != null;
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }

    @Override
    public void start() {
        this.prophet.prophetCaster().startTransform();
    }
}
