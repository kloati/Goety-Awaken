package com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet;

import java.util.EnumSet;

import com.k1sak1.goetyawaken.common.entities.ai.KitingGoal;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.IProphet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

public class ProphetRetreatGoal extends KitingGoal {

    private final IProphet prophet;

    public ProphetRetreatGoal(IProphet prophet) {
        super(prophet.prophetMob(), 16.0D, 12.0D, 4.0D, 1.15D, 10, 15, 30, 40);
        this.prophet = prophet;
        this.setFlags(EnumSet.of(Goal.Flag.LOOK, Goal.Flag.MOVE));
    }

    @Override
    protected boolean canKite() {
        LivingEntity target = this.prophet.prophetMob().getTarget();
        if (target == null || this.prophet.prophetIsTransforming()
                || !this.prophet.prophetIsAnimation(IProphet.PROPHET_IDLE)) {
            return false;
        }
        return !this.prophet.prophetMob().hasLineOfSight(target)
                || !this.prophet.prophetCaster().hasUsableSpell();
    }
}
