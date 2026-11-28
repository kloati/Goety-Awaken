package com.k1sak1.goetyawaken.common.entities.ai.apostle;

import com.Polarice3.Goety.common.entities.hostile.cultists.SpellCastingCultist;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.k1sak1.goetyawaken.common.entities.ai.IDifficultyLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public interface IApostle extends IDifficultyLevel {

    Mob apostleMob();

    boolean apostleSecondPhase();

    boolean apostleInNether();

    boolean apostleCasting();

    void apostleSetCasting(boolean casting);

    boolean apostleSettingUpSecond();

    boolean apostleAboutToShoot();

    int apostleTeleportTime();

    LivingEntity apostleTarget();

    boolean apostleIsSpellcasting();

    void apostleSetSpellType(SpellCastingCultist.SpellType spellType);

    default int apostlePiglinEnchantLevel(RandomSource random) {
        return 10 + random.nextInt(10);
    }

    @Override
    default int difficultyLevel() {
        Mob mob = this.apostleMob();
        float maxHealth = mob.getMaxHealth();
        float health = mob.getHealth();
        boolean secondPhase = this.apostleSecondPhase();
        int level = 0;
        if (!secondPhase && health < maxHealth * 0.75F) {
            ++level;
        }
        if (secondPhase) {
            ++level;
            if (health < maxHealth * 0.5F) {
                ++level;
            }
            if (health < maxHealth * 0.25F) {
                ++level;
            }
        }
        level += IDifficultyLevel.worldLevel(mob);
        LivingEntity target = this.apostleTarget();
        if (IDifficultyLevel.isValidTarget(mob, target)) {
            if (target instanceof Player player) {
                if (IDifficultyLevel.hasAdvancedResearch(player)) {
                    ++level;
                }
                if (CuriosFinder.hasUnholyHat(player) || CuriosFinder.hasUnholyRobe(player)) {
                    ++level;
                }
            } else {
                ++level;
            }
        }
        return Mth.clamp(level, 0, 8);
    }
}
