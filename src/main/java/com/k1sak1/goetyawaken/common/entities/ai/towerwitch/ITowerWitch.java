package com.k1sak1.goetyawaken.common.entities.ai.towerwitch;

import com.Polarice3.Goety.utils.CuriosFinder;
import com.k1sak1.goetyawaken.common.entities.ai.IDifficultyLevel;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public interface ITowerWitch extends com.k1sak1.goetyawaken.common.entities.ai.IDifficultyLevel {

    float TOWER_WITCH_SCALE = 1.15F;

    Mob towerWitchMob();

    TowerWitchCaster towerWitchCaster();

    @Override
    default int difficultyLevel() {
        Mob mob = this.towerWitchMob();
        float maxHealth = mob.getMaxHealth();
        float health = mob.getHealth();
        int level = 0;
        if (IDifficultyLevel.isHard(mob)) {
            ++level;
        }
        if (IDifficultyLevel.isHighRegional(mob)) {
            ++level;
        }
        if (health <= maxHealth * 0.70F) {
            ++level;
        }
        if (health <= maxHealth * 0.40F) {
            ++level;
        }
        if (health <= maxHealth * 0.10F) {
            ++level;
        }
        LivingEntity target = mob.getTarget();
        if (target instanceof Player player && CuriosFinder.isWitchFriendly(player)) {
            ++level;
        }
        if (IDifficultyLevel.isValidNonPlayerTarget(mob)) {
            ++level;
        }
        return level;
    }

    default int towerWitchDifficulty() {
        return this.difficultyLevel();
    }

    default float towerWitchMultiplier() {
        Mob mob = this.towerWitchMob();
        float attack = (float) mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
        return attack / 6.0F * (1.0F + 0.18F * this.towerWitchDifficulty());
    }

    boolean towerWitchCloudAllowed();

    default boolean towerWitchIdleAlert() {
        return false;
    }

    int towerWitchAnim();

    void towerWitchSetAnim(int anim);

    void towerWitchBumpAnimSeq();

    byte towerWitchBottle();

    byte towerWitchGiant();

    int towerWitchColor();

    void towerWitchSetBottle(byte bottle, byte giant, int color);

    AnimationState towerWitchState(int anim);
}
