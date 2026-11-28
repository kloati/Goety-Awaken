package com.k1sak1.goetyawaken.common.entities.ai.cursechanter;

import com.k1sak1.goetyawaken.init.ModSounds;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

import javax.annotation.Nullable;
import java.util.EnumSet;

public class CursechanterCurseGoal<T extends PathfinderMob & ICursechanter> extends Goal {

    private final T enchanter;
    private int castTicks;
    private boolean applied;
    @Nullable
    private LivingEntity target;

    public CursechanterCurseGoal(T enchanter) {
        this.enchanter = enchanter;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.enchanter.isCelebratingNow() || this.enchanter.isPerformingAction()) {
            return false;
        }
        if (this.enchanter.getCurseCool() > 0) {
            return false;
        }
        LivingEntity found = this.enchanter.findCurseTarget();
        if (found == null) {
            return false;
        }
        this.target = found;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.castTicks <= ICursechanter.CURSE_CAST_TICKS;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.castTicks = 0;
        this.applied = false;
        this.enchanter.getNavigation().stop();
        this.enchanter.setCasting(true);
        this.enchanter.setAnimationState(ICursechanter.ANIMATION_CAST_CURSE);
    }

    @Override
    public void tick() {
        this.enchanter.getNavigation().stop();
        if (this.target != null && this.target.isAlive()) {
            this.enchanter.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
        }
        this.castTicks++;
        if (this.castTicks == 3) {
            this.enchanter.playSound(ModSounds.CURSECHANTER_THROW_BOOK.get(), 1.0F, 0.9F);
        } else if (this.castTicks == 9) {
            this.enchanter.playSound(ModSounds.CURSECHANTER_BOOK_FLOAT.get(), 1.0F, 0.9F);
        } else if (this.castTicks == 35) {
            this.enchanter.playSound(ModSounds.CURSECHANTER_CAST.get(), 1.0F, 0.8F);
        } else if (this.castTicks == 92) {
            this.enchanter.playSound(ModSounds.CURSECHANTER_CLOSE_BOOK.get(), 1.0F, 0.9F);
        }
        if (!this.applied && this.castTicks >= ICursechanter.CURSE_APPLY_TICK) {
            this.applied = true;
            applyCurse();
        }
    }

    private void applyCurse() {
        LivingEntity applyTarget = this.target;
        if (applyTarget != null && this.enchanter.canCurse(applyTarget)) {
            this.enchanter.applyCurse(applyTarget);
        }
    }

    @Override
    public void stop() {
        if (!this.applied && this.castTicks >= ICursechanter.CURSE_APPLY_TICK) {
            applyCurse();
        }
        this.castTicks = 0;
        this.applied = false;
        this.target = null;
        this.enchanter.setCurseCool(ICursechanter.CURSE_COOLDOWN);
        this.enchanter.setCasting(false);
        this.enchanter.setAnimationState(ICursechanter.ANIMATION_IDLE);
    }
}
