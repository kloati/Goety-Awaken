package com.k1sak1.goetyawaken.common.entities.ally.Integration;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;

public final class ImmersiveServantGoals {

    private ImmersiveServantGoals() {
    }

    public static void removeHostileTargetGoals(GoalSelector targetSelector) {
        List<Goal> goals = new ArrayList<>();
        for (WrappedGoal wrapped : targetSelector.getAvailableGoals()) {
            if (wrapped.getPriority() >= 2 && wrapped.getPriority() <= 3
                    && wrapped.getGoal() instanceof NearestAttackableTargetGoal) {
                goals.add(wrapped.getGoal());
            }
        }
        for (Goal goal : goals) {
            targetSelector.removeGoal(goal);
        }
    }
}
