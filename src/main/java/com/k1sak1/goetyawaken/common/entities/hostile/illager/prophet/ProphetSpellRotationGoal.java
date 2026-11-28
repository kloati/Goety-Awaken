package com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet;

import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.ColorUtil;
import com.k1sak1.goetyawaken.common.particle.EyeGatherParticleOption;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.IProphet;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.ProphetCaster;
import com.k1sak1.goetyawaken.utils.ProphetSummonHelper;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;

public class ProphetSpellRotationGoal extends Goal {

    private final IProphet prophet;
    private final Deque<ProphetSpell> spellQueue = new ArrayDeque<>();
    private ProphetSpell currentSpell;
    private int castTick;

    public ProphetSpellRotationGoal(IProphet prophet) {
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
        if (this.prophet.prophetIsTransforming() || this.caster().globalCooldown() > 0 || this.mob().isUsingItem()) {
            return false;
        }
        LivingEntity target = this.mob().getTarget();
        if (target == null || !target.isAlive() || !this.mob().hasLineOfSight(target)) {
            return false;
        }
        this.currentSpell = this.pickSpell();
        return this.currentSpell != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.castTick > 0 && !this.prophet.prophetIsTransforming();
    }

    @Override
    public void start() {
        if (this.currentSpell == null || this.caster().spellCooldown(this.currentSpell) > 0) {
            this.currentSpell = null;
            this.castTick = 0;
            this.caster().setGlobalCooldown(Math.max(this.caster().globalCooldown(), 20));
            return;
        }
        this.castTick = this.currentSpell.getDurationTicks();
        this.caster().setGlobalCooldown(this.currentSpell.getDurationTicks() + 80
                - this.caster().spellCooldownReduction());
        switch (this.currentSpell) {
            case SUMMON -> {
                this.prophet.prophetSetAnimation(IProphet.PROPHET_SUMMON);
                this.mob().playSound(ModSounds.APOSTLE_PREPARE_SUMMON.get(), 2.0F, 1.0F);
            }
            case FIRE_RAIN, LIGHTNING_TRAP, RIFT_EYE_WAVE -> {
                this.prophet.prophetSetAnimation(IProphet.PROPHET_SPELL);
                this.mob().playSound(ModSounds.APOSTLE_PREPARE_SPELL.get(), 2.0F, 1.0F);
            }
            case BLAST_FIRE -> {
                this.prophet.prophetSetAnimation(IProphet.PROPHET_BLAST_FIRE);
                this.mob().playSound(ModSounds.SHOCK_CAST.get(), 2.0F, 1.0F);
            }
            case BEAM -> {
                this.prophet.prophetSetAnimation(IProphet.PROPHET_BEAM);
                this.mob().playSound(ModSounds.APOSTLE_PREPARE_SUMMON.get(), 2.0F, 0.8F);
            }
        }
        this.stare();
    }

    @Override
    public void tick() {
        int elapsed = this.currentSpell.getDurationTicks() - this.castTick;
        --this.castTick;
        LivingEntity target = this.mob().getTarget();
        if (this.currentSpell == ProphetSpell.BEAM && elapsed >= 10 && target != null) {
            this.mob().getNavigation().stop();
            this.mob().getMoveControl().strafe(0.0F, 0.0F);
            this.prophet.prophetLockBeamAim(target);
        } else {
            this.stare();
        }
        this.telegraphParticles(elapsed);
        switch (this.currentSpell) {
            case SUMMON -> {
                if (elapsed == 18) {
                    ProphetSummonHelper.performSummonWave(this.prophet, 0);
                } else if (elapsed == 44) {
                    ProphetSummonHelper.performSummonWave(this.prophet, 1);
                } else if (elapsed == 68) {
                    ProphetSummonHelper.performSummonWave(this.prophet, 2);
                } else if (elapsed == 90) {
                    ProphetSummonHelper.performSummonWave(this.prophet, 3);
                }
            }
            case FIRE_RAIN -> {
                if (elapsed == 50) {
                    this.caster().castFireRain();
                }
            }
            case LIGHTNING_TRAP -> {
                if (elapsed == 50) {
                    this.caster().castLightningTraps();
                }
            }
            case RIFT_EYE_WAVE -> {
                if (elapsed == 50) {
                    this.caster().castRiftEyeWave();
                }
            }
            case BLAST_FIRE -> {
                if (elapsed == 25) {
                    this.caster().castHaloBlast(3);
                } else if (elapsed == 36) {
                    this.caster().castHaloBlast(1);
                } else if (elapsed == 46) {
                    this.caster().castHaloBlast(2);
                } else if (elapsed == 56) {
                    this.caster().castHaloBlast(0);
                }
            }
            case BEAM -> {
                if (elapsed == 50) {
                    this.caster().spawnSulfurBeam();
                }
                if (elapsed >= 5 && elapsed <= 195) {
                    this.beamWindParticles(elapsed);
                }
            }
        }
    }

    private void beamWindParticles(int elapsed) {
        if (!(this.mob().level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Vec3 eye = this.prophet.prophetEyeBeamPos(1.0F);
        float ratio = Mth.clamp((elapsed - 5) / 45.0F, 0.0F, 1.0F);
        int count = 1 + (int) (ratio * 2.0F);
        for (int i = 0; i < count; ++i) {
            double angle = this.mob().getRandom().nextDouble() * Math.PI * 2.0D;
            double distance = 4.0D + this.mob().getRandom().nextDouble() * 6.0D;
            double px = this.mob().getX() + Math.cos(angle) * distance;
            double pz = this.mob().getZ() + Math.sin(angle) * distance;
            double py = this.mob().getY() + 0.2D + this.mob().getRandom().nextDouble() * 3.2D;
            ColorUtil color = this.mob().getRandom().nextInt(3) == 0 ? ColorUtil.BLACK : ColorUtil.DARK_RED;
            serverLevel.sendParticles(new EyeGatherParticleOption(color, 5 + (int) (ratio * 3.0F), 0.16F, 14,
                    this.mob().getId()), px, py, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        serverLevel.sendParticles(new DustParticleOptions(new Vector3f(1.0F, 0.2F, 0.15F), 0.6F + ratio),
                eye.x, eye.y, eye.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    private void telegraphParticles(int elapsed) {
        int teleEnd = switch (this.currentSpell) {
            case SUMMON -> 18;
            case FIRE_RAIN, LIGHTNING_TRAP, RIFT_EYE_WAVE -> 50;
            case BLAST_FIRE -> 25;
            default -> 0;
        };
        if (elapsed >= teleEnd || !(this.mob().level() instanceof ServerLevel serverLevel)) {
            return;
        }
        float progress = elapsed / (float) teleEnd;
        float[] color = this.telegraphColor();
        double angle = this.mob().tickCount * 0.35D;
        double radius = 1.4D + 0.7D * progress;
        double y = this.mob().getY() + 0.28D + progress * 2.24D;
        float size = 0.7F + 0.9F * progress;
        for (int i = 0; i < 2; ++i) {
            double a = angle + i * Math.PI;
            double x = this.mob().getX() + Math.cos(a) * radius;
            double z = this.mob().getZ() + Math.sin(a) * radius;
            serverLevel.sendParticles(new DustParticleOptions(new Vector3f(color[0], color[1], color[2]), size), x, y,
                    z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (elapsed % 3 == 0) {
            switch (this.currentSpell) {
                case SUMMON -> serverLevel.sendParticles(ParticleTypes.SOUL, this.mob().getX(),
                        this.mob().getY() + 0.28D, this.mob().getZ(), 1, 0.6D, 0.1D, 0.6D, 0.01D);
                case FIRE_RAIN -> serverLevel.sendParticles(ParticleTypes.FLAME, this.mob().getX(),
                        this.mob().getY() + 3.5D, this.mob().getZ(), 1, 0.5D, 0.2D, 0.5D, 0.01D);
                case LIGHTNING_TRAP -> serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.mob().getX(),
                        this.mob().getY() + 1.4D, this.mob().getZ(), 2, 0.5D, 0.5D, 0.5D, 0.0D);
                case RIFT_EYE_WAVE -> serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, this.mob().getX(),
                        this.mob().getY() + 0.28D, this.mob().getZ(), 1, 0.7D, 0.05D, 0.7D, 0.0D);
                case BLAST_FIRE -> serverLevel.sendParticles(ParticleTypes.FLAME, this.mob().getX(),
                        this.mob().getY() + 4.48D, this.mob().getZ(), 1, 0.35D, 0.15D, 0.35D, 0.02D);
                default -> {
                }
            }
        }
    }

    private float[] telegraphColor() {
        return switch (this.currentSpell) {
            case SUMMON -> new float[] { 0.55F, 0.2F, 0.85F };
            case FIRE_RAIN -> new float[] { 1.0F, 0.35F, 0.1F };
            case LIGHTNING_TRAP -> new float[] { 0.35F, 0.85F, 1.0F };
            case RIFT_EYE_WAVE -> new float[] { 0.75F, 0.1F, 0.1F };
            case BLAST_FIRE -> new float[] { 0.15F, 0.05F, 0.05F };
            default -> new float[] { 1.0F, 1.0F, 1.0F };
        };
    }

    private void stare() {
        LivingEntity target = this.mob().getTarget();
        this.mob().getNavigation().stop();
        this.mob().getMoveControl().strafe(0.0F, 0.0F);
        if (target != null) {
            this.prophet.prophetFaceTarget(target, 15.0F);
        }
    }

    @Override
    public void stop() {
        if (this.currentSpell != null) {
            this.caster().setSpellCooldown(this.currentSpell, Math.max(0,
                    this.currentSpell.getCooldownTicks() - this.caster().spellCooldownReduction()));
        }
        this.caster().setGlobalCooldown(Math.max(0, 80 - this.caster().spellCooldownReduction()));
        this.prophet.prophetResetAnimationToIdle();
        this.currentSpell = null;
        this.castTick = 0;
    }

    private ProphetSpell pickSpell() {
        if (this.spellQueue.isEmpty()) {
            this.rebuildQueue();
        }
        while (!this.spellQueue.isEmpty()) {
            ProphetSpell spell = this.spellQueue.pollFirst();
            if (spell != null && this.caster().isSpellAvailable(spell)) {
                return spell;
            }
        }
        return null;
    }

    private void rebuildQueue() {
        List<ProphetSpell> list = new ArrayList<>(List.of(ProphetSpell.values()));
        Collections.shuffle(list, new Random(this.mob().getRandom().nextLong()));
        this.spellQueue.addAll(list);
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
