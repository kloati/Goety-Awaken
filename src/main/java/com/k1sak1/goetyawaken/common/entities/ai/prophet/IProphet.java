package com.k1sak1.goetyawaken.common.entities.ai.prophet;

import com.Polarice3.Goety.common.entities.neutral.AbstractMonolith;
import com.Polarice3.Goety.common.entities.neutral.AbstractObsidianMonolith;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.k1sak1.goetyawaken.common.entities.ai.IDifficultyLevel;
import com.k1sak1.goetyawaken.common.entities.projectiles.FireRainArrow;
import com.k1sak1.goetyawaken.utils.ProphetOffsets;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.UUID;

public interface IProphet extends com.k1sak1.goetyawaken.common.entities.ai.IDifficultyLevel {

    String PROPHET_IDLE = "idle";
    String PROPHET_SUMMON = "summon";
    String PROPHET_SPELL = "spell";
    String PROPHET_BLAST_FIRE = "blast_fire";
    String PROPHET_BEAM = "beam";
    String PROPHET_PRAY = "pray";
    String PROPHET_BOW = "bow";

    UUID PROPHET_TRANSFORM_KNOCKBACK_UUID = UUID.fromString("6a0e2f4c-6f0d-4c0e-9a57-3f1c2b8d4e10");
    AttributeModifier PROPHET_TRANSFORM_KNOCKBACK = new AttributeModifier(PROPHET_TRANSFORM_KNOCKBACK_UUID,
            "prophet_transform_knockback", 1.0D, AttributeModifier.Operation.ADDITION);

    Mob prophetMob();

    ProphetCaster prophetCaster();

    AnimationState prophetSaceState();

    AnimationState prophetIdleState();

    AnimationState prophetSummonState();

    AnimationState prophetSpellState();

    AnimationState prophetBlastFireState();

    AnimationState prophetBeamState();

    AnimationState prophetPrayState();

    boolean prophetIsAnimation(String animation);

    void prophetSetAnimation(String animation);

    boolean prophetIsTransforming();

    void prophetSetTransforming(boolean transforming);

    boolean prophetIsTransformed();

    void prophetSetTransformed(boolean transformed);

    int prophetStage();

    void prophetSetStage(int stage);

    void prophetStopGoals();

    default void prophetUpdateTransformAttributes(boolean transforming) {
        AttributeInstance knockback = this.prophetMob().getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (knockback == null) {
            return;
        }
        if (transforming) {
            if (!knockback.hasModifier(PROPHET_TRANSFORM_KNOCKBACK)) {
                knockback.addTransientModifier(PROPHET_TRANSFORM_KNOCKBACK);
            }
        } else {
            knockback.removeModifier(PROPHET_TRANSFORM_KNOCKBACK_UUID);
        }
    }

    default void prophetResetAnimationToIdle() {
        if (!this.prophetIsTransforming()) {
            this.prophetSetAnimation(PROPHET_IDLE);
        }
    }

    default float prophetResistDamage(DamageSource source, float damage) {
        if (source.is(DamageTypeTags.WITCH_RESISTANT_TO)) {
            damage *= 0.75F;
        }
        if (ModDamageSource.hellfireAttacks(source)) {
            damage *= 0.5F;
        }
        if (source.is(ModTags.DamageTypes.SHOCK_ATTACKS)) {
            damage *= 0.5F;
        }
        if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            damage *= 0.5F;
        }
        return damage;
    }

    default boolean prophetIsSecondPhase() {
        return this.prophetStage() >= 1;
    }

    default boolean prophetIsCasting() {
        return this.prophetIsAnimation(PROPHET_SUMMON) || this.prophetIsAnimation(PROPHET_SPELL)
                || this.prophetIsAnimation(PROPHET_BLAST_FIRE) || this.prophetIsAnimation(PROPHET_BEAM);
    }

    default boolean prophetIsPreaching() {
        return false;
    }

    @Override
    default int difficultyLevel() {
        Mob mob = this.prophetMob();
        float maxHealth = mob.getMaxHealth();
        float health = mob.getHealth();
        boolean secondPhase = this.prophetIsSecondPhase();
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
        level += IDifficultyLevel.researchTargetLevel(mob);
        return Mth.clamp(level, 0, 7);
    }

    default int prophetDifficultyLevel() {
        return this.difficultyLevel();
    }

    @Nullable
    AbstractMonolith prophetMonolith();

    void prophetSetMonolith(@Nullable AbstractMonolith monolith);

    default boolean prophetAcceptsMonolith(AbstractMonolith monolith) {
        return monolith instanceof AbstractObsidianMonolith obsidian
                && (obsidian.getTrueOwner() == null || MobUtil.areAllies(this.prophetMob(), obsidian));
    }

    default Vec3 prophetEyeBeamPos(float partialTick) {
        Mob mob = this.prophetMob();
        float bodyRot = Mth.rotLerp(partialTick, mob.yBodyRotO, mob.yBodyRot);
        Vec3 offset = ProphetOffsets.backEyeOffset(bodyRot);
        double x = Mth.lerp(partialTick, mob.xo, mob.getX()) + offset.x;
        double y = Mth.lerp(partialTick, mob.yo, mob.getY()) + offset.y;
        double z = Mth.lerp(partialTick, mob.zo, mob.getZ()) + offset.z;
        return new Vec3(x, y, z);
    }

    default Vec3 prophetEyeBeamDir() {
        return this.prophetMob().getViewVector(1.0F);
    }

    default Vec3 prophetHaloWorldPos(int haloIndex, float timeSec) {
        Mob mob = this.prophetMob();
        Vec3 offset = ProphetOffsets.haloWorldOffset(haloIndex, timeSec, mob.yBodyRot);
        return mob.position().add(offset);
    }

    default LivingEntity prophetTarget() {
        return this.prophetMob().getTarget();
    }

    default void prophetFaceTarget(LivingEntity target, float maxDeg) {
        this.prophetLockAim(target, maxDeg, this.prophetMob().getEyePosition());
    }

    default void prophetLockBeamAim(LivingEntity target) {
        this.prophetLockAim(target, 1.0F, this.prophetEyeBeamPos(1.0F));
    }

    default void prophetShootArrow(LivingEntity target) {
        Mob mob = this.prophetMob();
        FireRainArrow arrow = new FireRainArrow(mob.level(), mob);
        arrow.applyFirestreamBonus(mob);
        double dx = target.getX() - mob.getX();
        double dy = target.getY(0.5D) - mob.getY(0.5D);
        double dz = target.getZ() - mob.getZ();
        float atkScale = mob.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE)
                ? (float) (mob.getAttributeValue(Attributes.ATTACK_DAMAGE) / 4.0D)
                : 1.0F;
        arrow.setBaseDamage((4.0F + this.prophetDifficultyLevel()) * atkScale);
        arrow.shoot(dx, dy, dz, 2.4F, 1.0F);
        mob.level().addFreshEntity(arrow);
        mob.playSound(ModSounds.APOSTLE_SHOOT.get(), 1.0F,
                1.0F / (mob.getRandom().nextFloat() * 0.4F + 0.8F));
    }

    private void prophetLockAim(LivingEntity target, float maxDeg, Vec3 from) {
        Mob mob = this.prophetMob();
        Vec3 dir = target.getEyePosition().subtract(from);
        if (dir.lengthSqr() < 1.0E-6D) {
            return;
        }
        float yaw = (float) Math.toDegrees(Math.atan2(dir.z, dir.x)) - 90.0F;
        float pitch = (float) (-Math.toDegrees(Math.atan2(dir.y, Math.sqrt(dir.x * dir.x + dir.z * dir.z))));
        float yawDiff = Mth.degreesDifference(mob.getYRot(), yaw);
        mob.setYRot(mob.getYRot() + Mth.clamp(yawDiff, -maxDeg, maxDeg));
        float pitchDiff = Mth.degreesDifference(mob.getXRot(), pitch);
        mob.setXRot(Mth.clamp(mob.getXRot() + Mth.clamp(pitchDiff, -maxDeg, maxDeg), -90.0F, 90.0F));
        mob.setYHeadRot(mob.getYRot());
        mob.yBodyRot = mob.getYRot();
        Vec3 view = mob.getViewVector(1.0F);
        mob.getLookControl().setLookAt(mob.getX() + view.x * 16.0D, mob.getEyeY() + view.y * 16.0D,
                mob.getZ() + view.z * 16.0D, 360.0F, 360.0F);
    }
}
