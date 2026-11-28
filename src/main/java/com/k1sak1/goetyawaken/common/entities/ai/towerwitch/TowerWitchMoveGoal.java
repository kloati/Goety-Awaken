package com.k1sak1.goetyawaken.common.entities.ai.towerwitch;

import java.util.EnumSet;

import com.k1sak1.goetyawaken.common.entities.ai.KitingGoal;

import net.minecraft.world.entity.ai.goal.Goal;

public class TowerWitchMoveGoal extends KitingGoal {

    private final ITowerWitch witch;

    public TowerWitchMoveGoal(ITowerWitch witch) {
        super(witch.towerWitchMob(), 16.0D, 14.0D, 5.0D, 1.2D, 10, 15, 25, 35);
        this.witch = witch;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    protected boolean canKite() {
        return !this.witch.towerWitchCaster().isCasting();
    }
}
