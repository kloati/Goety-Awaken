package com.k1sak1.goetyawaken.common.entities.ai.hunter;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;

public class HunterServantDodgeMoveControl extends MoveControl {
    public HunterServantDodgeMoveControl(Mob mob) {
        super(mob);
    }

    public void dodge(float forward, float strafe) {
        this.operation = Operation.STRAFE;
        this.speedModifier = 1.1D;
        this.strafeForwards = forward;
        this.strafeRight = strafe;
    }
}
