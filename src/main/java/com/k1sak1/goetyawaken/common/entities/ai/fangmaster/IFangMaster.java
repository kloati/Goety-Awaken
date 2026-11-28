package com.k1sak1.goetyawaken.common.entities.ai.fangmaster;

import com.Polarice3.Goety.config.SpellConfig;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.common.entities.ai.IDifficultyLevel;

import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public interface IFangMaster extends com.k1sak1.goetyawaken.common.entities.ai.IDifficultyLevel {

    float ATTACK_REFERENCE_DAMAGE = 7.0F;
    float FANG_DAMAGE_PER_LEVEL = 0.10F;
    float TRAP_BASE_DAMAGE = 6.0F;
    float SPIKE_BASE_DAMAGE = 1.0F;
    float SPIKE_DAMAGE_PER_LEVEL = 0.07F;
    float SUMMON_BASE_DAMAGE = 4.0F;
    float SUMMON_DAMAGE_PER_LEVEL = 0.07F;

    Mob fangMasterMob();

    FangMasterCaster fangMasterCaster();

    @Override
    default int difficultyLevel() {
        Mob mob = this.fangMasterMob();
        int level = 0;
        if (mob.getHealth() < mob.getMaxHealth() * 0.5F) {
            ++level;
        }
        if (IDifficultyLevel.isHard(mob)) {
            ++level;
        }
        if (IDifficultyLevel.isHighRegional(mob)) {
            ++level;
        }
        LivingEntity target = mob.getTarget();
        if (target != null && target.isAlive()) {
            if (target instanceof Player player) {
                if (player.hasEffect(MobEffects.BAD_OMEN)) {
                    ++level;
                    MobEffectInstance omen = player.getEffect(MobEffects.BAD_OMEN);
                    if (omen != null && omen.getAmplifier() >= 4) {
                        ++level;
                    }
                }
            } else {
                ++level;
            }
        }
        return Mth.clamp(level, 0, 5);
    }

    default int fangMasterDifficulty() {
        return this.difficultyLevel();
    }

    default float getAttackPower() {
        AttributeInstance attack = this.fangMasterMob().getAttribute(Attributes.ATTACK_DAMAGE);
        return attack == null ? ATTACK_REFERENCE_DAMAGE : (float) attack.getValue();
    }

    default float getAttackScale() {
        return Math.max(0.0F, this.getAttackPower() / ATTACK_REFERENCE_DAMAGE);
    }

    default float getFangPowerScale() {
        return this.getAttackScale() * (1.0F + FANG_DAMAGE_PER_LEVEL * this.fangMasterDifficulty());
    }

    default float getFangDamage() {
        return Math.max(0.0F, goetyFangBaseDamage() * this.getFangPowerScale());
    }

    default int getFangExtraDamage() {
        return Math.round(this.getFangDamage() - goetyFangBaseDamage());
    }

    default float getExtraDamage() {
        return this.getFangDamage() - goetyFangBaseDamage();
    }

    default float getTrapExtraDamage() {
        return Math.max(-TRAP_BASE_DAMAGE, this.getFangDamage() - TRAP_BASE_DAMAGE);
    }

    default float getSpikeExtraDamage() {
        return SPIKE_BASE_DAMAGE * this.getAttackScale()
                * (1.0F + SPIKE_DAMAGE_PER_LEVEL * this.fangMasterDifficulty())
                - (float) (double) SpellConfig.SpikeDamage.get();
    }

    default float getSummonDamage() {
        return SUMMON_BASE_DAMAGE * this.getAttackScale()
                * (1.0F + SUMMON_DAMAGE_PER_LEVEL * this.fangMasterDifficulty());
    }

    static float goetyFangBaseDamage() {
        return (float) (double) SpellConfig.FangDamage.get() * WandUtil.damageMultiply();
    }

    FangMasterSpell fangMasterActiveSpell();

    void fangMasterSetActiveSpell(FangMasterSpell spell);

    void fangMasterSetCasting(boolean casting);

    boolean isCasting();

    boolean fangMasterIsCelebrating();

    AnimationState fangMasterModelState();

    AnimationState fangMasterIdleState();

    AnimationState fangMasterCastState();

    AnimationState fangMasterCheerState();

    default void tickFangMasterAnimations() {
        Mob mob = this.fangMasterMob();
        this.fangMasterModelState().startIfStopped(mob.tickCount);
        if (this.isCasting()) {
            this.fangMasterCastState().startIfStopped(mob.tickCount);
            this.fangMasterIdleState().stop();
            this.fangMasterCheerState().stop();
        } else if (this.fangMasterIsCelebrating()) {
            this.fangMasterCastState().stop();
            this.fangMasterCheerState().startIfStopped(mob.tickCount);
            this.fangMasterIdleState().stop();
        } else {
            this.fangMasterCastState().stop();
            this.fangMasterCheerState().stop();
            this.fangMasterIdleState().startIfStopped(mob.tickCount);
        }
    }
}
