package com.k1sak1.goetyawaken.common.entities.ai.hunter;

import baguchan.hunters_return.item.BoomerangItem;
import com.k1sak1.goetyawaken.common.entities.ally.Integration.HunterServant;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;

public class HunterServantBoomerangGoal extends Goal {
    private final HunterServant servant;
    private final int attackIntervalMin;
    private final float attackRadiusSqr;
    private int attackTime = -1;
    private int seeTime;

    public HunterServantBoomerangGoal(HunterServant servant, int attackIntervalMin, float attackRadius) {
        this.servant = servant;
        this.attackIntervalMin = attackIntervalMin;
        this.attackRadiusSqr = attackRadius * attackRadius;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.servant.getTarget();
        return !this.servant.isHolding(item -> item.getItem() instanceof BowItem
                || item.getItem() instanceof CrossbowItem)
                && target != null && target.isAlive() && target.distanceToSqr(this.servant) > 16.0D;
    }

    @Override
    public void stop() {
        super.stop();
        this.seeTime = 0;
        this.attackTime = -1;
        this.servant.stopUsingItem();
    }

    @Override
    public void tick() {
        LivingEntity target = this.servant.getTarget();
        if (target == null) {
            return;
        }
        boolean hasLineOfSight = this.servant.getSensing().hasLineOfSight(target);
        boolean hadLineOfSight = this.seeTime > 0;
        if (hasLineOfSight != hadLineOfSight) {
            this.seeTime = 0;
        }
        if (hasLineOfSight) {
            ++this.seeTime;
        } else {
            --this.seeTime;
        }
        if (this.servant.isHolding(item -> item.getItem() instanceof BoomerangItem)) {
            if (this.attackTime > 0 && this.seeTime >= -60) {
                --this.attackTime;
            } else if (this.attackTime <= 0) {
                if (!hasLineOfSight && this.seeTime < -60) {
                    this.attackTime = this.attackIntervalMin;
                } else if (hasLineOfSight) {
                    this.servant.performBoomerangAttack(target);
                    this.attackTime = this.attackIntervalMin;
                }
            }
        } else {
            this.attackTime = this.attackIntervalMin;
        }
    }
}
