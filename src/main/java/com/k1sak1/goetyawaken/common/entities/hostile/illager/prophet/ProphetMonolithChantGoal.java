package com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet;

import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.common.entities.neutral.AbstractMonolith;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.IProphet;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.ProphetCaster;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class ProphetMonolithChantGoal extends Goal {

    private final IProphet prophet;

    public ProphetMonolithChantGoal(IProphet prophet) {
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
        AbstractMonolith monolith = this.prophet.prophetMonolith();
        if (monolith == null || !monolith.isAlive() || this.prophet.prophetIsTransforming()) {
            return false;
        }
        LivingEntity target = this.mob().getTarget();
        return (target == null || this.mob().distanceTo(target) > 6.0D || !this.mob().hasLineOfSight(target))
                && this.mob().getLastHurtByMobTimestamp() <= 0
                && this.caster().fightTicks() <= 0
                && this.mob().getHealth() >= this.mob().getMaxHealth();
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void tick() {
        AbstractMonolith monolith = this.prophet.prophetMonolith();
        if (monolith == null) {
            return;
        }
        ProphetCaster.empower(monolith);
        if (this.mob().distanceTo(monolith) <= 8.0D && this.mob().hasLineOfSight(monolith)) {
            if (!this.prophet.prophetIsAnimation(IProphet.PROPHET_PRAY)) {
                this.prophet.prophetSetAnimation(IProphet.PROPHET_PRAY);
            }
            MobUtil.instaLook(this.mob(), monolith);
            this.drawParticleBeam(this.mob(), monolith);
            if (this.mob().tickCount % 20 == 0) {
                monolith.heal(2.0F);
            }
            this.mob().getNavigation().stop();
            this.mob().getMoveControl().strafe(0.0F, 0.0F);
        } else {
            if (!this.prophet.prophetIsAnimation(IProphet.PROPHET_IDLE)) {
                this.prophet.prophetSetAnimation(IProphet.PROPHET_IDLE);
            }
            Vec3 vec3 = monolith.position();
            this.mob().getNavigation().moveTo(vec3.x, vec3.y, vec3.z, 1.0D);
        }
    }

    private void drawParticleBeam(LivingEntity source, LivingEntity target) {
        double d0 = target.getX() - source.getX();
        double d1 = (target.getY() + (double) target.getBbHeight() * 0.5F)
                - (source.getY() + (double) source.getBbHeight() * 0.5D);
        double d2 = target.getZ() - source.getZ();
        double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
        d0 = d0 / d3;
        d1 = d1 / d3;
        d2 = d2 / d3;
        double d4 = source.level().random.nextDouble();
        if (source.level() instanceof ServerLevel serverWorld) {
            while (d4 < d3) {
                d4 += 0.5D;
                serverWorld.sendParticles(ModParticleTypes.CHANT.get(), source.getX() + d0 * d4,
                        source.getY() + d1 * d4 + (double) source.getEyeHeight(), source.getZ() + d2 * d4, 1,
                        0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    public void stop() {
        this.caster().setFightTicks(MathHelper.secondsToTicks(10));
        if (!this.prophet.prophetIsTransforming() && this.prophet.prophetIsAnimation(IProphet.PROPHET_PRAY)) {
            this.prophet.prophetSetAnimation(IProphet.PROPHET_IDLE);
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
