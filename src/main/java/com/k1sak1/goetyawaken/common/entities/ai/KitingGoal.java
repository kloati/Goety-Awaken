package com.k1sak1.goetyawaken.common.entities.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

public abstract class KitingGoal extends Goal {

    private static final float ORBIT_SPEED = 0.7F;
    private static final float ORBIT_SIDE = 1.2F;
    private static final float APPROACH_SPEED = 0.8F;
    private static final float APPROACH_SIDE = 0.4F;
    private static final float RETREAT_SPEED = 0.8F;
    private static final float HOLD_SPEED = 0.1F;
    private static final float HOLD_SIDE = 0.5F;
    private static final int STEER_INTERVAL = 15;
    private static final float STEER_CHANCE = 0.3F;

    private final Mob mob;
    private final double chaseDistance;
    private final double strafeDistance;
    private final double keepDistance;
    private final double speed;
    private final int orbitMinTicks;
    private final int orbitMaxTicks;
    private final int holdMinTicks;
    private final int holdMaxTicks;
    private boolean clockwise;
    private boolean orbiting;
    private float radialSign = 1.0F;
    private int phaseTicks;
    private int phaseDuration;
    private int steerTicks;

    protected KitingGoal(Mob mob, double chaseDistance, double strafeDistance, double keepDistance, double speed,
            int orbitMinTicks, int orbitMaxTicks, int holdMinTicks, int holdMaxTicks) {
        this.mob = mob;
        this.chaseDistance = chaseDistance;
        this.strafeDistance = strafeDistance;
        this.keepDistance = keepDistance;
        this.speed = speed;
        this.orbitMinTicks = orbitMinTicks;
        this.orbitMaxTicks = orbitMaxTicks;
        this.holdMinTicks = holdMinTicks;
        this.holdMaxTicks = holdMaxTicks;
    }

    protected abstract boolean canKite();

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive() && this.canKite();
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        this.enterOrbit();
    }

    @Override
    public void stop() {
        this.mob.getMoveControl().strafe(0.0F, 0.0F);
        this.mob.getNavigation().stop();
        this.orbiting = false;
        this.phaseTicks = 0;
        this.steerTicks = 0;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return;
        }
        this.mob.lookAt(target, 30.0F, 30.0F);
        double distanceSq = this.mob.distanceToSqr(target);
        if (!this.mob.getSensing().hasLineOfSight(target) || distanceSq > this.chaseDistance * this.chaseDistance) {
            if (this.mob.tickCount % 5 == 0) {
                this.mob.getNavigation().moveTo(target, this.speed);
            }
            this.phaseTicks = 0;
            this.steerTicks = 0;
            return;
        }
        this.mob.getNavigation().stop();
        if (++this.phaseTicks >= this.phaseDuration) {
            this.nextPhase();
        }
        if (++this.steerTicks >= STEER_INTERVAL) {
            if (this.mob.getRandom().nextFloat() < STEER_CHANCE) {
                this.clockwise = !this.clockwise;
            }
            this.steerTicks = 0;
        }
        float side = this.clockwise ? 1.0F : -1.0F;
        if (distanceSq > this.strafeDistance * this.strafeDistance) {
            this.mob.getMoveControl().strafe(APPROACH_SPEED, side * APPROACH_SIDE);
        } else if (distanceSq < this.keepDistance * this.keepDistance) {
            this.mob.getMoveControl().strafe(-RETREAT_SPEED, side * ORBIT_SIDE);
        } else if (this.orbiting) {
            this.mob.getMoveControl().strafe(this.radialSign * ORBIT_SPEED, side * ORBIT_SIDE);
        } else {
            this.mob.getMoveControl().strafe(HOLD_SPEED, side * HOLD_SIDE);
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    private void nextPhase() {
        if (this.orbiting) {
            this.enterHold();
        } else {
            this.enterOrbit();
        }
    }

    private void enterOrbit() {
        this.orbiting = true;
        this.phaseTicks = 0;
        this.steerTicks = 0;
        this.phaseDuration = this.orbitMinTicks
                + this.mob.getRandom().nextInt(this.orbitMaxTicks - this.orbitMinTicks + 1);
        this.radialSign = this.mob.getRandom().nextBoolean() ? -1.0F : 1.0F;
        if (this.mob.getRandom().nextFloat() < 0.4F) {
            this.clockwise = !this.clockwise;
        }
    }

    private void enterHold() {
        this.orbiting = false;
        this.phaseTicks = 0;
        this.steerTicks = 0;
        this.phaseDuration = this.holdMinTicks
                + this.mob.getRandom().nextInt(this.holdMaxTicks - this.holdMinTicks + 1);
    }
}
