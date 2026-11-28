package com.k1sak1.goetyawaken.common.entities.ai.cursechanter;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class CursechanterRangedGoal<T extends PathfinderMob & ICursechanter> extends Goal {

    private final T enchanter;
    private int castTicks;
    private boolean fired;

    public CursechanterRangedGoal(T enchanter) {
        this.enchanter = enchanter;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.enchanter.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (this.enchanter.isPerformingAction() || this.enchanter.getRangedCool() > 0) {
            return false;
        }
        double distanceSqr = this.enchanter.distanceToSqr(target);
        double range = ICursechanter.RANGED_RANGE;
        if (distanceSqr <= ICursechanter.MELEE_RANGE * ICursechanter.MELEE_RANGE || distanceSqr > range * range) {
            return false;
        }
        return this.enchanter.hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        return this.castTicks <= ICursechanter.RANGED_CAST_TICKS;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.castTicks = 0;
        this.fired = false;
        this.enchanter.getNavigation().stop();
        this.enchanter.setCasting(true);
        this.enchanter.setAnimationState(ICursechanter.ANIMATION_RANGE_ATTACK);
    }

    @Override
    public void tick() {
        LivingEntity target = this.enchanter.getTarget();
        this.enchanter.getNavigation().stop();
        if (target != null) {
            this.enchanter.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }
        this.castTicks++;
        if (!this.fired && this.castTicks >= ICursechanter.RANGED_APPLY_TICK && target != null) {
            this.fired = true;
            this.enchanter.performRangedAttack(target, 1.2F);
        }
    }

    @Override
    public void stop() {
        LivingEntity target = this.enchanter.getTarget();
        if (!this.fired && this.castTicks >= ICursechanter.RANGED_APPLY_TICK && target != null
                && target.isAlive()) {
            this.enchanter.performRangedAttack(target, 1.2F);
        }
        this.castTicks = 0;
        this.fired = false;
        this.enchanter.setRangedCool(ICursechanter.RANGED_COOLDOWN);
        this.enchanter.setCasting(false);
        this.enchanter.setAnimationState(ICursechanter.ANIMATION_IDLE);
    }
}
