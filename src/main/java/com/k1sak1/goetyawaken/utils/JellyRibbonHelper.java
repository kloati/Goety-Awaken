package com.k1sak1.goetyawaken.utils;

import com.Polarice3.Goety.common.entities.ally.SlimeServant;
import com.k1sak1.goetyawaken.common.items.curios.JellyRibbonItem;
import com.k1sak1.goetyawaken.common.entities.ally.SnowGolemServant;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class JellyRibbonHelper {
    public static final double RESTITUTION = 0.9D;
    public static final double VERTICAL_MIN_SPEED = 0.65D;
    public static final double HORIZONTAL_MIN_SPEED = 0.5D;
    public static final double AXIS_MIN_COMPONENT = 0.25D;
    public static final double SERVANT_JUMP_BOOST = 1.4D;
    public static final float DAMAGE_RESISTANCE = 0.8F;

    private JellyRibbonHelper() {
    }

    public static void handleMoveImpact(Entity self, MoverType type, Vec3 preVelocity) {
        if (type != MoverType.SELF) {
            return;
        }
        if (!(self instanceof LivingEntity living)) {
            return;
        }
        if (!living.isAlive() || living.isPassenger()) {
            return;
        }

        boolean fallingImpact = self.verticalCollisionBelow && preVelocity.y <= -VERTICAL_MIN_SPEED;
        double horizontalSpeed = Math.sqrt(preVelocity.x * preVelocity.x + preVelocity.z * preVelocity.z);
        boolean wallImpact = self.horizontalCollision && horizontalSpeed >= HORIZONTAL_MIN_SPEED;
        if (!fallingImpact && !wallImpact) {
            return;
        }
        if (!JellyRibbonItem.hasJellyRibbon(living) && !isMelonSnowGolem(living)) {
            return;
        }

        Vec3 postVelocity = self.getDeltaMovement();
        boolean bouncedVertical = false;
        boolean bouncedHorizontal = false;

        double newY = postVelocity.y;
        if (fallingImpact) {
            newY = -preVelocity.y * RESTITUTION;
            bouncedVertical = true;
        }

        double newX = postVelocity.x;
        double newZ = postVelocity.z;
        if (wallImpact) {
            if (Math.abs(preVelocity.x) >= AXIS_MIN_COMPONENT && Mth.equal(postVelocity.x, 0.0D)) {
                newX = -preVelocity.x * RESTITUTION;
                bouncedHorizontal = true;
            }
            if (Math.abs(preVelocity.z) >= AXIS_MIN_COMPONENT && Mth.equal(postVelocity.z, 0.0D)) {
                newZ = -preVelocity.z * RESTITUTION;
                bouncedHorizontal = true;
            }
        }

        if (!bouncedVertical && !bouncedHorizontal) {
            return;
        }

        self.setDeltaMovement(newX, newY, newZ);
        self.hasImpulse = true;

        if (!self.level().isClientSide()) {
            double impactSpeed = Math.max(bouncedVertical ? Math.abs(preVelocity.y) : 0.0D,
                    bouncedHorizontal ? horizontalSpeed : 0.0D);
            playImpactEffects(living, impactSpeed);
        }
    }

    private static boolean isMelonSnowGolem(LivingEntity living) {
        return living instanceof SnowGolemServant servant && servant.isMelonHead();
    }

    public static boolean isSlimeServantOfRibbonWearer(LivingEntity living) {
        if (living instanceof SlimeServant slime) {
            LivingEntity owner = slime.getTrueOwner();
            return owner != null && JellyRibbonItem.hasJellyRibbon(owner);
        }
        return false;
    }

    public static void applySlimeServantJumpBoost(SlimeServant servant) {
        LivingEntity owner = servant.getTrueOwner();
        if (owner == null || !JellyRibbonItem.hasJellyRibbon(owner)) {
            return;
        }
        Vec3 velocity = servant.getDeltaMovement();
        if (velocity.y > 0.0D) {
            servant.setDeltaMovement(velocity.x, velocity.y * SERVANT_JUMP_BOOST, velocity.z);
        }
    }

    private static void playImpactEffects(LivingEntity living, double impactSpeed) {
        Level level = living.level();
        float volume = (float) Math.min(0.5D + impactSpeed * 0.15D, 1.0D);
        float pitch = 0.9F + living.getRandom().nextFloat() * 0.2F;
        level.playSound(null, living.getX(), living.getY(), living.getZ(), SoundEvents.SLIME_BLOCK_FALL,
                SoundSource.PLAYERS, volume, pitch);
        if (level instanceof ServerLevel serverLevel) {
            int count = Mth.clamp((int) (4.0D + impactSpeed * 4.0D), 4, 16);
            serverLevel.sendParticles(ParticleTypes.ITEM_SLIME, living.getX(), living.getY() + 0.1D,
                    living.getZ(), count, 0.3D, 0.1D, 0.3D, 0.05D);
        }
    }
}
