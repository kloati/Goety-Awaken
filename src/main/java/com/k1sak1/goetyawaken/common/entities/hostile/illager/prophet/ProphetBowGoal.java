package com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet;

import com.k1sak1.goetyawaken.common.entities.ai.prophet.IProphet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;

import java.util.EnumSet;

public class ProphetBowGoal extends Goal {

    private final IProphet prophet;
    private boolean fired;
    private boolean strafingClockwise;
    private boolean strafingBackwards;
    private int strafingTime = -1;

    public ProphetBowGoal(IProphet prophet) {
        this.prophet = prophet;
        this.setFlags(EnumSet.of(Goal.Flag.LOOK, Goal.Flag.MOVE));
    }

    private Mob mob() {
        return this.prophet.prophetMob();
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob().getTarget();
        if (target == null || !target.isAlive() || this.prophet.prophetIsTransforming()
                || !this.prophet.prophetIsAnimation(IProphet.PROPHET_IDLE) || this.mob().isUsingItem()
                || this.prophet.prophetCaster().bowCooldown() > 0 || !this.isHoldingBow()) {
            return false;
        }
        double distance = this.mob().distanceTo(target);
        return distance >= 5.0D && distance <= 32.0D && this.mob().hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.mob().getTarget();
        return target != null && target.isAlive() && !this.prophet.prophetIsTransforming()
                && this.mob().isUsingItem();
    }

    @Override
    public void start() {
        this.fired = false;
        this.strafingTime = -1;
        this.prophet.prophetSetAnimation(IProphet.PROPHET_BOW);
        this.mob().startUsingItem(
                ProjectileUtil.getWeaponHoldingHand(this.mob(), item -> item instanceof BowItem));
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob().getTarget();
        if (target == null) {
            return;
        }
        this.prophet.prophetFaceTarget(target, 20.0F);
        double distance = this.mob().distanceTo(target);
        if (distance > 20.0D) {
            this.mob().getNavigation().moveTo(target, 1.0D);
            this.strafingTime = -1;
        } else {
            this.mob().getNavigation().stop();
            ++this.strafingTime;
            if (this.strafingTime >= 20) {
                if (this.mob().getRandom().nextFloat() < 0.3F) {
                    this.strafingClockwise = !this.strafingClockwise;
                }
                if (this.mob().getRandom().nextFloat() < 0.3F) {
                    this.strafingBackwards = !this.strafingBackwards;
                }
                this.strafingTime = 0;
            }
            if (distance > 16.0D) {
                this.strafingBackwards = false;
            } else if (distance < 8.0D) {
                this.strafingBackwards = true;
            }
            this.mob().getMoveControl().strafe(this.strafingBackwards ? -0.5F : 0.5F,
                    this.strafingClockwise ? 0.5F : -0.5F);
        }
        if (this.mob().getTicksUsingItem() >= 20) {
            this.mob().stopUsingItem();
            this.fireArrow(target);
            this.fired = true;
            this.prophet.prophetCaster().setBowCooldown(45);
        }
    }

    private void fireArrow(LivingEntity target) {
        this.prophet.prophetShootArrow(target);
    }

    private boolean isHoldingBow() {
        return this.mob().isHolding(item -> item.getItem() instanceof BowItem);
    }

    @Override
    public void stop() {
        this.mob().stopUsingItem();
        if (!this.fired && this.prophet.prophetCaster().bowCooldown() <= 0) {
            this.prophet.prophetCaster().setBowCooldown(20);
        }
        this.prophet.prophetResetAnimationToIdle();
        this.mob().getMoveControl().strafe(0.0F, 0.0F);
        this.strafingTime = -1;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
