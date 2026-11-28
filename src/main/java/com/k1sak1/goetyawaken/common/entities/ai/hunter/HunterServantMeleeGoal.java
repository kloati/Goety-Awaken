package com.k1sak1.goetyawaken.common.entities.ai.hunter;

import com.k1sak1.goetyawaken.common.entities.ally.Integration.HunterServant;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;

import java.util.EnumSet;

public class HunterServantMeleeGoal extends Goal {
    private final HunterServant servant;
    private final double speedModifier;
    private final int attackIntervalMin;
    private final int animationLength;
    private final int actionPoint;
    private int attackTime;
    private int swingTime = -1;

    public HunterServantMeleeGoal(HunterServant servant, double speedModifier, int attackIntervalMin,
            int animationLength, int actionPoint) {
        this.servant = servant;
        this.speedModifier = speedModifier;
        this.attackIntervalMin = attackIntervalMin;
        this.animationLength = animationLength;
        this.actionPoint = actionPoint;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.canUseWeapon()) {
            return false;
        }
        LivingEntity target = this.servant.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        return !this.hasOffhandCrossbow() || this.servant.distanceToSqr(target) <= 16.0D;
    }

    @Override
    public boolean canContinueToUse() {
        if (!this.canUseWeapon()) {
            return false;
        }
        LivingEntity target = this.servant.getTarget();
        return target != null && target.isAlive()
                && (!this.hasOffhandCrossbow() || this.servant.distanceToSqr(target) <= 16.0D);
    }

    private boolean canUseWeapon() {
        ItemStack mainHand = this.servant.getMainHandItem();
        return mainHand.getItem() instanceof SwordItem || mainHand.getItem() instanceof AxeItem
                || mainHand.getItem() instanceof TridentItem;
    }

    private boolean hasOffhandCrossbow() {
        return this.servant.getOffhandItem().getItem() instanceof CrossbowItem;
    }

    @Override
    public void start() {
        super.start();
        this.attackTime = 0;
        this.servant.setAggressive(true);
    }

    @Override
    public void stop() {
        super.stop();
        this.servant.setAggressive(false);
        this.servant.getNavigation().stop();
        this.swingTime = -1;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.servant.getTarget();
        if (target == null) {
            return;
        }
        this.servant.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (this.swingTime >= 0) {
            ++this.swingTime;
            if (this.swingTime == this.actionPoint) {
                this.servant.doHurtTarget(target);
            }
            if (this.swingTime >= this.animationLength) {
                this.swingTime = -1;
                this.attackTime = this.attackIntervalMin;
            }
            return;
        }
        double distanceSqr = this.servant.getPerceivedTargetDistanceSquareForMeleeAttack(target);
        double reach = this.servant.getBbWidth() * 2.0F * this.servant.getBbWidth() * 2.0F + target.getBbWidth();
        if (distanceSqr <= reach) {
            this.servant.getNavigation().stop();
            if (this.attackTime <= 0) {
                this.swingTime = 0;
                this.servant.level().broadcastEntityEvent(this.servant, (byte) 4);
            } else {
                --this.attackTime;
            }
        } else {
            if (this.attackTime > 0) {
                --this.attackTime;
            }
            this.servant.getNavigation().moveTo(target, this.speedModifier);
        }
    }
}
