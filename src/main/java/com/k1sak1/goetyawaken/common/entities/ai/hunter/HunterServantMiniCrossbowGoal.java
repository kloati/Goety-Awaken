package com.k1sak1.goetyawaken.common.entities.ai.hunter;

import com.k1sak1.goetyawaken.common.entities.ally.Integration.HunterServant;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;

import java.util.EnumSet;

public class HunterServantMiniCrossbowGoal extends Goal {
    public static final UniformInt PATHFINDING_DELAY_RANGE = TimeUtil.rangeOfSeconds(1, 2);
    private static final double MELEE_RANGE_SQR = 16.0D;
    private final HunterServant servant;
    private final double speedModifier;
    private final float attackRadiusSqr;
    private CrossbowState crossbowState = CrossbowState.UNCHARGED;
    private InteractionHand currentHand;
    private InteractionHand lastFiredHand;
    private int seeTime;
    private int attackDelay;
    private int updatePathDelay;

    public HunterServantMiniCrossbowGoal(HunterServant servant, double speedModifier, float attackRadius) {
        this.servant = servant;
        this.speedModifier = speedModifier;
        this.attackRadiusSqr = attackRadius * attackRadius;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.isValidTarget() || !this.hasCrossbow()) {
            return false;
        }
        if (this.servant.getMainHandItem().getItem() instanceof BowItem) {
            return false;
        }
        return !this.prefersMelee();
    }

    @Override
    public boolean canContinueToUse() {
        return this.isValidTarget() && this.hasCrossbow() && !this.prefersMelee();
    }

    private boolean isValidTarget() {
        LivingEntity target = this.servant.getTarget();
        return target != null && target.isAlive();
    }

    private boolean hasCrossbow() {
        return this.servant.isHolding(item -> item.getItem() instanceof CrossbowItem);
    }

    private boolean prefersMelee() {
        LivingEntity target = this.servant.getTarget();
        if (target == null) {
            return false;
        }
        ItemStack mainHand = this.servant.getMainHandItem();
        boolean meleeWeapon = mainHand.getItem() instanceof SwordItem || mainHand.getItem() instanceof AxeItem
                || mainHand.getItem() instanceof TridentItem;
        return meleeWeapon && this.servant.distanceToSqr(target) <= MELEE_RANGE_SQR;
    }

    private InteractionHand selectHand() {
        ItemStack mainHand = this.servant.getMainHandItem();
        ItemStack offHand = this.servant.getOffhandItem();
        boolean mainCrossbow = mainHand.getItem() instanceof CrossbowItem;
        boolean offCrossbow = offHand.getItem() instanceof CrossbowItem;
        if (mainCrossbow && offCrossbow) {
            return this.lastFiredHand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND
                    : InteractionHand.MAIN_HAND;
        }
        if (mainCrossbow) {
            return InteractionHand.MAIN_HAND;
        }
        return offCrossbow ? InteractionHand.OFF_HAND : null;
    }

    @Override
    public void start() {
        super.start();
        this.servant.setAggressive(true);
        this.crossbowState = CrossbowState.UNCHARGED;
        this.currentHand = this.selectHand();
        this.seeTime = 0;
        this.attackDelay = 0;
        this.updatePathDelay = 0;
    }

    @Override
    public void stop() {
        super.stop();
        this.servant.setAggressive(false);
        this.seeTime = 0;
        this.attackDelay = 0;
        if (this.crossbowState == CrossbowState.CHARGING) {
            InteractionHand hand = this.currentHand != null ? this.currentHand
                    : ProjectileUtil.getWeaponHoldingHand(this.servant, item -> item instanceof CrossbowItem);
            ItemStack stack = this.servant.getItemInHand(hand);
            if (this.servant.isUsingItem()) {
                this.servant.stopUsingItem();
            }
            this.servant.setChargingCrossbow(false);
            if (stack.getItem() instanceof CrossbowItem) {
                CrossbowItem.setCharged(stack, false);
            }
        }
        this.crossbowState = CrossbowState.UNCHARGED;
        this.currentHand = null;
        this.servant.getNavigation().stop();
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
        if (this.currentHand == null) {
            this.currentHand = this.selectHand();
        }
        if (this.currentHand == null) {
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
        double distanceSqr = this.servant.distanceToSqr(target);
        boolean shouldMove = (distanceSqr > (double) this.attackRadiusSqr || this.seeTime < 5) && this.attackDelay == 0;
        if (shouldMove) {
            --this.updatePathDelay;
            if (this.updatePathDelay <= 0) {
                this.servant.getNavigation().moveTo(target,
                        this.canRun() ? this.speedModifier : this.speedModifier * 0.75D);
                this.updatePathDelay = PATHFINDING_DELAY_RANGE.sample(this.servant.getRandom());
            }
        } else {
            this.updatePathDelay = 0;
            this.servant.getNavigation().stop();
        }
        this.servant.getLookControl().setLookAt(target, 30.0F, 30.0F);
        this.tickCrossbow(target, hasLineOfSight, shouldMove);
    }

    private void tickCrossbow(LivingEntity target, boolean hasLineOfSight, boolean shouldMove) {
        ItemStack stack = this.servant.getItemInHand(this.currentHand);
        if (!(stack.getItem() instanceof CrossbowItem)) {
            this.currentHand = this.selectHand();
            this.crossbowState = CrossbowState.UNCHARGED;
            return;
        }
        if (this.crossbowState == CrossbowState.UNCHARGED) {
            if (!shouldMove) {
                if (CrossbowItem.isCharged(stack)) {
                    this.crossbowState = CrossbowState.CHARGED;
                    this.attackDelay = 12 + this.servant.getRandom().nextInt(4);
                    return;
                }
                this.servant.startUsingItem(this.currentHand);
                this.servant.setChargingCrossbow(true);
                this.crossbowState = CrossbowState.CHARGING;
            }
            return;
        }
        if (this.crossbowState == CrossbowState.CHARGING) {
            if (!this.servant.isUsingItem()) {
                this.servant.setChargingCrossbow(false);
                this.crossbowState = CrossbowState.UNCHARGED;
                return;
            }
            ItemStack useStack = this.servant.getUseItem();
            if (this.servant.getTicksUsingItem() >= useStack.getUseDuration()) {
                this.servant.releaseUsingItem();
                this.servant.setChargingCrossbow(false);
                CrossbowItem.setCharged(useStack, true);
                this.crossbowState = CrossbowState.CHARGED;
                this.attackDelay = 12 + this.servant.getRandom().nextInt(4);
            }
            return;
        }
        if (this.crossbowState == CrossbowState.CHARGED) {
            if (this.attackDelay > 0) {
                --this.attackDelay;
                return;
            }
            this.crossbowState = CrossbowState.READY_TO_ATTACK;
        }
        if (this.crossbowState == CrossbowState.READY_TO_ATTACK && hasLineOfSight) {
            CrossbowItem.performShooting(this.servant.level(), this.servant, this.currentHand, stack, 1.2F,
                    14 - this.servant.level().getDifficulty().getId() * 4);
            CrossbowItem.setCharged(stack, false);
            ((CrossbowAttackMob) this.servant).onCrossbowAttackPerformed();
            this.lastFiredHand = this.currentHand;
            this.currentHand = this.selectHand();
            this.crossbowState = CrossbowState.UNCHARGED;
            this.attackDelay = 5 + this.servant.getRandom().nextInt(5);
        }
    }

    private boolean canRun() {
        return this.crossbowState == CrossbowState.UNCHARGED;
    }

    private enum CrossbowState {
        UNCHARGED,
        CHARGING,
        CHARGED,
        READY_TO_ATTACK
    }
}
