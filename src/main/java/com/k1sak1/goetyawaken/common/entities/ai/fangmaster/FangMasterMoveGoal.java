package com.k1sak1.goetyawaken.common.entities.ai.fangmaster;

import java.util.EnumSet;

import com.k1sak1.goetyawaken.common.entities.ai.KitingGoal;

import net.minecraft.world.entity.ai.goal.Goal;

public class FangMasterMoveGoal extends KitingGoal {

    private final IFangMaster master;

    public FangMasterMoveGoal(IFangMaster master) {
        super(master.fangMasterMob(), 16.0D, 12.0D, 5.0D, 1.25D, 12, 20, 20, 30);
        this.master = master;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    protected boolean canKite() {
        return !this.master.fangMasterCaster().isCasting() && !this.master.fangMasterIsCelebrating();
    }
}
