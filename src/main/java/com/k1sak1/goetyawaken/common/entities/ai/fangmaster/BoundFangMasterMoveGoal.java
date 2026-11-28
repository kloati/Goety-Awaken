package com.k1sak1.goetyawaken.common.entities.ai.fangmaster;

import java.util.EnumSet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

public class BoundFangMasterMoveGoal extends Goal {

    private static final double CHASE_DISTANCE = 16.0D;
    private static final double ORBIT_RADIUS = 9.0D;
    private static final double KEEP_DISTANCE = 5.0D;
    private static final float SPEED = 1.0F;
    private static final int REPLAN_TICKS = 10;
    private static final int DIRECTION_TICKS = 100;

    private final IFangMaster master;
    private final Mob mob;
    private boolean clockwise = true;
    private int replanTicks;
    private int directionTicks;

    public BoundFangMasterMoveGoal(IFangMaster master) {
        this.master = master;
        this.mob = master.fangMasterMob();
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    private boolean canMove() {
        return !this.master.fangMasterCaster().isCasting() && !this.master.fangMasterIsCelebrating();
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive() && this.canMove();
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        this.replanTicks = 0;
        this.directionTicks = 0;
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
        this.replanTicks = 0;
        this.directionTicks = 0;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return;
        }
        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (++this.directionTicks >= DIRECTION_TICKS) {
            this.clockwise = !this.clockwise;
            this.directionTicks = 0;
        }
        if (++this.replanTicks < REPLAN_TICKS) {
            return;
        }
        this.replanTicks = 0;
        double distance = this.mob.distanceTo(target);
        if (distance > CHASE_DISTANCE || !this.mob.getSensing().hasLineOfSight(target)) {
            this.mob.getNavigation().moveTo(target, SPEED);
            return;
        }
        double angle = Math.atan2(this.mob.getZ() - target.getZ(), this.mob.getX() - target.getX());
        if (distance >= KEEP_DISTANCE) {
            angle += (this.clockwise ? 1.0D : -1.0D) * 0.45D;
        }
        double x = target.getX() + Math.cos(angle) * ORBIT_RADIUS;
        double z = target.getZ() + Math.sin(angle) * ORBIT_RADIUS;
        double y = target.getY() + 1.0D;
        this.mob.getNavigation().moveTo(x, y, z, SPEED);
    }
}
