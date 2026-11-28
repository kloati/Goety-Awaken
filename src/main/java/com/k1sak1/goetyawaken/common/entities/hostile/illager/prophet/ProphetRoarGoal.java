package com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet;

import com.Polarice3.Goety.client.particles.AoEParticleOption;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.ColorUtil;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.IProphet;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.ProphetCaster;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class ProphetRoarGoal extends Goal {

    private final IProphet prophet;
    private int warmup;

    public ProphetRoarGoal(IProphet prophet) {
        this.prophet = prophet;
        this.setFlags(EnumSet.of(Goal.Flag.LOOK, Goal.Flag.MOVE, Goal.Flag.TARGET));
    }

    private Mob mob() {
        return this.prophet.prophetMob();
    }

    private ProphetCaster caster() {
        return this.prophet.prophetCaster();
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob().getTarget();
        return target != null && target.isAlive() && !this.prophet.prophetIsTransforming()
                && !this.mob().isUsingItem() && this.caster().roarCooldown() <= 0
                && this.caster().roarSpellTicks() <= 0 && this.mob().distanceTo(target) < 4.0F;
    }

    @Override
    public boolean canContinueToUse() {
        return this.warmup > 0;
    }

    @Override
    public void start() {
        this.warmup = 20;
        int cooldown = Math.max(0, 120 - this.caster().spellCooldownReduction());
        this.caster().setRoarCooldown(cooldown);
        this.caster().setRoarSpellTicks(cooldown);
        this.prophet.prophetSetAnimation(IProphet.PROPHET_SPELL);
        this.mob().playSound(ModSounds.APOSTLE_PREPARE_SPELL.get(), 1.0F, 1.0F);
        if (this.mob().level() instanceof ServerLevel serverLevel) {
            ColorUtil colorUtil = ColorUtil.DARK_RED;
            serverLevel.sendParticles(new AoEParticleOption(this.caster().getRoarRadius(), 40, this.mob().getId()),
                    this.mob().getX(), this.mob().getY() + 0.25D, this.mob().getZ(), 0, colorUtil.red(),
                    colorUtil.green(), colorUtil.blue(), 1.0F);
        }
    }

    @Override
    public void tick() {
        --this.warmup;
        if (this.warmup == 0) {
            this.caster().castRoarSpell();
            this.mob().playSound(ModSounds.APOSTLE_CAST_SPELL.get(), 1.0F, 1.0F);
        }
        this.stare();
        this.caster().roarGatherParticles();
        if (this.prophet.prophetIsSecondPhase() && this.warmup == 10) {
            this.caster().spawnRoarTrap();
        }
    }

    private void stare() {
        LivingEntity target = this.mob().getTarget();
        this.mob().getNavigation().stop();
        this.mob().getMoveControl().strafe(0.0F, 0.0F);
        if (target != null) {
            this.prophet.prophetFaceTarget(target, 30.0F);
        }
    }

    @Override
    public void stop() {
        this.warmup = 0;
        this.prophet.prophetResetAnimationToIdle();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public boolean isInterruptable() {
        return false;
    }
}
