package com.k1sak1.goetyawaken.common.entities.ai.cursechanter;

import com.Polarice3.Goety.init.ModSounds;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class CursechanterMeleeGoal<T extends PathfinderMob & ICursechanter> extends Goal {

    private final T enchanter;
    private int meleeTicks;

    public CursechanterMeleeGoal(T enchanter) {
        this.enchanter = enchanter;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.enchanter.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (this.enchanter.isPerformingAction()) {
            return false;
        }
        return this.enchanter.distanceToSqr(target) <= ICursechanter.MELEE_RANGE * ICursechanter.MELEE_RANGE;
    }

    @Override
    public boolean canContinueToUse() {
        return this.meleeTicks < ICursechanter.MELEE_END_TICKS;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.meleeTicks = 0;
        this.enchanter.getNavigation().stop();
        this.enchanter.setAnimationState(ICursechanter.ANIMATION_ATTACK);
    }

    @Override
    public void tick() {
        LivingEntity target = this.enchanter.getTarget();
        this.enchanter.getNavigation().stop();
        if (target != null) {
            this.enchanter.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }
        this.meleeTicks++;
        if (this.meleeTicks == ICursechanter.MELEE_HIT_TICK) {
            this.enchanter.playSound(ModSounds.ENCHANTER_ATTACK.get(), 1.0F, 1.0F);
            this.enchanter.playSound(ModSounds.BOOK_CLOSE.get(), 1.0F, 1.0F);
            if (target != null && target.isAlive() && this.enchanter.distanceToSqr(target) <= 9.0D) {
                this.enchanter.doHurtTarget(target);
            }
        }
    }

    @Override
    public void stop() {
        this.meleeTicks = 0;
        this.enchanter.setAnimationState(ICursechanter.ANIMATION_IDLE);
    }
}
