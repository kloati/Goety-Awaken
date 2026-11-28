package com.k1sak1.goetyawaken.common.entities.ai.hunter;

import com.k1sak1.goetyawaken.common.entities.ally.Integration.HunterServant;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;

public class HunterServantHuntGoal extends NearestAttackableTargetGoal<Animal> {
    private final HunterServant servant;

    public HunterServantHuntGoal(HunterServant servant) {
        super(servant, Animal.class, 10, true, false, servant::canHunt);
        this.servant = servant;
    }

    @Override
    public boolean canUse() {
        return this.servant.getHuntingCooldown() <= 0 && super.canUse();
    }
}
