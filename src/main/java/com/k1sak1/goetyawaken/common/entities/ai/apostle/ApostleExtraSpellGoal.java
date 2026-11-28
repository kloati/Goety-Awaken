package com.k1sak1.goetyawaken.common.entities.ai.apostle;

import com.Polarice3.Goety.common.entities.hostile.cultists.SpellCastingCultist;
import com.Polarice3.Goety.init.ModSounds;
import com.k1sak1.goetyawaken.Config;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class ApostleExtraSpellGoal extends Goal {

    private static final int COOLDOWN = 600;
    private static final int WARMUP = 50;

    private final IApostle apostle;
    private int spellWarmup;
    private int lastCastTick = -COOLDOWN;
    private ExtraSpell currentSpell;
    private ExtraSpell lastSpell;

    public ApostleExtraSpellGoal(IApostle apostle) {
        this.apostle = apostle;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private Mob mob() {
        return this.apostle.apostleMob();
    }

    private int difficulty() {
        return this.apostle.difficultyLevel();
    }

    @Override
    public boolean canUse() {
        if (!Config.apostleFirestreamArrowRain && !Config.apostleRiftEyeWave) {
            return false;
        }
        if (this.apostle.apostleCasting() || this.apostle.apostleIsSpellcasting()
                || this.apostle.apostleSettingUpSecond() || this.apostle.apostleTeleportTime() > 0) {
            return false;
        }
        LivingEntity target = this.apostle.apostleTarget();
        if (target == null || !target.isAlive() || !this.mob().hasLineOfSight(target)) {
            return false;
        }
        if (this.mob().tickCount < this.lastCastTick + COOLDOWN) {
            return false;
        }
        this.currentSpell = this.pickSpell();
        return this.currentSpell != null;
    }

    private ExtraSpell pickSpell() {
        boolean firestream = Config.apostleFirestreamArrowRain && this.difficulty() >= 2;
        boolean rift = Config.apostleRiftEyeWave && this.apostle.apostleSecondPhase() && this.difficulty() >= 3;
        if (firestream && rift) {
            return this.lastSpell == ExtraSpell.FIRESTREAM ? ExtraSpell.RIFT_EYE : ExtraSpell.FIRESTREAM;
        }
        if (firestream) {
            return ExtraSpell.FIRESTREAM;
        }
        return rift ? ExtraSpell.RIFT_EYE : null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.spellWarmup > 0 && !this.apostle.apostleSettingUpSecond()
                && this.apostle.apostleTeleportTime() <= 0;
    }

    @Override
    public void start() {
        if (this.currentSpell == null) {
            return;
        }
        this.spellWarmup = WARMUP;
        this.lastCastTick = this.mob().tickCount;
        this.lastSpell = this.currentSpell;
        this.apostle.apostleSetCasting(true);
        this.mob().getNavigation().stop();
        if (!Config.apostleCastKeepsBowDraw && this.mob().isUsingItem()) {
            this.mob().stopUsingItem();
        }
        this.apostle.apostleSetSpellType(this.currentSpell == ExtraSpell.FIRESTREAM
                ? SpellCastingCultist.SpellType.CLOUD
                : SpellCastingCultist.SpellType.FIRE);
        this.mob().playSound(ModSounds.APOSTLE_PREPARE_SPELL.get(), 2.0F, 1.0F);
    }

    @Override
    public void tick() {
        LivingEntity target = this.apostle.apostleTarget();
        if (target != null) {
            this.mob().getLookControl().setLookAt(target, 30.0F, 30.0F);
        }
        --this.spellWarmup;
        if (this.spellWarmup == 0) {
            this.castSpell(target);
            this.apostle.apostleSetSpellType(SpellCastingCultist.SpellType.NONE);
            this.apostle.apostleSetCasting(false);
            this.mob().playSound(ModSounds.APOSTLE_CAST_SPELL.get(), 1.0F, 1.0F);
            this.currentSpell = null;
        }
    }

    private void castSpell(LivingEntity target) {
        if (target == null || this.currentSpell == null) {
            return;
        }
        if (this.currentSpell == ExtraSpell.FIRESTREAM) {
            ApostleSpellHelper.castFirestreamRain(this.mob(), target);
        } else {
            ApostleSpellHelper.castRiftEyeWave(this.mob(), target);
        }
    }

    @Override
    public void stop() {
        super.stop();
        this.spellWarmup = 0;
        this.currentSpell = null;
        this.apostle.apostleSetCasting(false);
        this.apostle.apostleSetSpellType(SpellCastingCultist.SpellType.NONE);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    private enum ExtraSpell {
        FIRESTREAM,
        RIFT_EYE
    }
}
