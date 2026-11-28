package com.k1sak1.goetyawaken.common.entities.ai.fangmaster;

import java.util.EnumSet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

public class FangMasterCastGoal extends Goal {

    private final IFangMaster master;
    private final Mob mob;

    public FangMasterCastGoal(IFangMaster master) {
        this.master = master;
        this.mob = master.fangMasterMob();
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    private FangMasterCaster caster() {
        return this.master.fangMasterCaster();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public boolean canUse() {
        return this.caster().canStart();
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
            this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }
    }

    @Override
    public boolean canContinueToUse() {
        if (!this.caster().isCasting()) {
            return false;
        }
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive();
    }

    @Override
    public void stop() {
        this.caster().abort();
    }
}
