package com.k1sak1.goetyawaken.common.entities.ai.towerwitch;

import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class TowerWitchCastGoal extends Goal {

    private final ITowerWitch witch;
    private final Mob mob;

    public TowerWitchCastGoal(ITowerWitch witch) {
        this.witch = witch;
        this.mob = witch.towerWitchMob();
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private TowerWitchCaster caster() {
        return this.witch.towerWitchCaster();
    }

    @Override
    public boolean canUse() {
        return this.caster().canStart();
    }

    @Override
    public boolean canContinueToUse() {
        return this.caster().isCasting();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.caster().begin();
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target != null) {
            MobUtil.instaLook(this.mob, target);
        }
    }

    @Override
    public void stop() {
        this.caster().abort();
    }
}
