package com.k1sak1.goetyawaken.common.entities.ai;

import com.Polarice3.Goety.common.research.ResearchList;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public interface IDifficultyLevel {

    float HIGH_REGIONAL_DIFFICULTY = 5.5F;

    default int difficultyLevel() {
        return 0;
    }

    static int worldLevel(Mob mob) {
        int level = 0;
        if (mob.level().dimension() == Level.NETHER) {
            ++level;
        }
        if (isHard(mob)) {
            ++level;
        }
        if (isHighRegional(mob)) {
            ++level;
        }
        return level;
    }

    static int researchTargetLevel(Mob mob) {
        LivingEntity target = mob.getTarget();
        if (!isValidTarget(mob, target)) {
            return 0;
        }
        if (target instanceof Player player) {
            return hasAdvancedResearch(player) ? 1 : 0;
        }
        return 1;
    }

    static boolean isHard(Mob mob) {
        return mob.level().getDifficulty() == Difficulty.HARD;
    }

    static boolean isHighRegional(Mob mob) {
        return mob.level().getCurrentDifficultyAt(mob.blockPosition()).getEffectiveDifficulty() > HIGH_REGIONAL_DIFFICULTY;
    }

    static boolean isValidTarget(Mob mob, LivingEntity target) {
        return target != null && target.isAlive() && mob.canAttack(target);
    }

    static boolean isValidNonPlayerTarget(Mob mob) {
        LivingEntity target = mob.getTarget();
        return isValidTarget(mob, target) && !(target instanceof Player);
    }

    static boolean hasAdvancedResearch(Player player) {
        return SEHelper.hasResearch(player, ResearchList.BYGONE) || SEHelper.hasResearch(player, ResearchList.FORBIDDEN);
    }
}
