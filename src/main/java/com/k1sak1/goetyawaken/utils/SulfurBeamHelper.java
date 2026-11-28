package com.k1sak1.goetyawaken.utils;

import com.k1sak1.goetyawaken.common.particle.RingParticleData;
import com.k1sak1.goetyawaken.common.particle.RingBehavior;

import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.common.particle.RingParticle;
import com.k1sak1.goetyawaken.common.particle.SulfurScorchParticleOption;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public final class SulfurBeamHelper {

    public static final double MAX_DISTANCE = 64.0D;
    public static final float DAMAGE = 6.0F;
    public static final int DAMAGE_INTERVAL = 4;
    public static final double BEAM_RADIUS = 0.75D;
    public static final int SCORCH_LIFETIME = 200;
    public static final float SCORCH_MIN_SIZE = 0.78F;
    public static final float SCORCH_MAX_SIZE = 1.10F;
    public static final double SCORCH_SPACING = 0.12D;

    private static final double SCORCH_OFFSET = 0.04D;
    private static final int RING_INTERVAL = 4;
    private static final int RING_LIFE = 14;
    private static final double RING_SPEED = 1.4D;
    private static final float RING_RADIUS = 1.7F;
    private static final float RING_GHOST_RADIUS = 2.4F;
    private static final int RING_GHOST_LIFE = 18;
    private static final double SURFACE_RADIUS = 0.75D;

    private static final Map<ServerLevel, List<ScorchMark>> SCORCH_MARKS = new WeakHashMap<>();

    private record ScorchMark(Vec3 pos, long expiry) {
    }

    private SulfurBeamHelper() {
    }

    public static void serverTickBeam(ServerLevel level, @Nullable LivingEntity owner, Entity beam, Vec3 origin,
            Vec3 dir, int tickCount) {
        serverTickBeam(level, owner, beam, origin, dir, tickCount, true);
    }

    public static void serverTickBeam(ServerLevel level, @Nullable LivingEntity owner, Entity beam, Vec3 origin,
            Vec3 dir, int tickCount, boolean damageEnabled) {
        serverTickBeam(level, owner, beam, origin, dir, tickCount, damageEnabled, -1.0F, 1);
    }

    public static void serverTickBeam(ServerLevel level, @Nullable LivingEntity owner, Entity beam, Vec3 origin,
            Vec3 dir, int tickCount, boolean damageEnabled, float damageOverride, int burningLevel) {
        serverTickBeam(level, owner, beam, origin, dir, tickCount, damageEnabled, damageOverride, burningLevel,
                DAMAGE_INTERVAL);
    }

    public static void serverTickBeam(ServerLevel level, @Nullable LivingEntity owner, Entity beam, Vec3 origin,
            Vec3 dir, int tickCount, boolean damageEnabled, float damageOverride, int burningLevel,
            int damageInterval) {
        Vec3 end = origin.add(dir.scale(MAX_DISTANCE));
        Entity clipOwner = owner != null ? owner : beam;
        BlockHitResult blockHit = level.clip(new ClipContext(origin, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, clipOwner));
        double distance = blockHit.getType() == HitResult.Type.MISS
                ? MAX_DISTANCE
                : origin.distanceTo(blockHit.getLocation()) + 1.0D;
        if (damageEnabled && tickCount % damageInterval == 0) {
            applyDamage(level, owner, beam, origin, dir, distance, damageOverride, burningLevel);
        }
        if (blockHit.getType() == HitResult.Type.BLOCK) {
            spawnScorch(level, owner, blockHit, burningLevel > 0);
        }
        boolean hitBlock = blockHit.getType() == HitResult.Type.BLOCK;
        spawnBeamParticles(level, origin, dir, distance, hitBlock);
        spawnOuterParticles(level, origin, dir, distance, tickCount);
    }

    private static void applyDamage(ServerLevel level, @Nullable LivingEntity owner, Entity beam, Vec3 origin,
            Vec3 dir, double distance, float damageOverride, int burningLevel) {
        Set<LivingEntity> targets = new HashSet<>();
        double traveled = 0.0D;
        while (traveled <= distance) {
            Vec3 at = origin.add(dir.scale(traveled));
            AABB box = new AABB(at, at).inflate(BEAM_RADIUS);
            for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, box)) {
                if (canHurt(owner, living)) {
                    targets.add(living);
                }
            }
            traveled += 1.0D;
        }
        float damage = damageOverride;
        if (damage < 0.0F) {
            damage = DAMAGE;
            if (owner != null && owner.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE)) {
                damage = (float) (owner.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.5D);
            }
        }
        for (LivingEntity living : targets) {
            living.hurt(ModDamageSource.sulfurFire(level, owner, beam), damage);
            if (burningLevel > 0) {
                living.setSecondsOnFire(burningLevel * 2);
            }
        }
    }

    private static boolean canHurt(@Nullable LivingEntity owner, LivingEntity target) {
        if (!target.isAlive() || target.isSpectator()) {
            return false;
        }
        if (target == owner) {
            return false;
        }
        return owner == null || !MobUtil.areAllies(owner, target);
    }

    private static void spawnScorch(ServerLevel level, @Nullable LivingEntity owner, BlockHitResult blockHit,
            boolean ignite) {
        BlockPos pos = blockHit.getBlockPos();
        Direction face = blockHit.getDirection();
        if (ignite && face == Direction.UP) {
            BlockPos above = pos.above();
            if (level.isEmptyBlock(above) && (!(owner != null && owner.isRemoved())
                    ? ForgeEventFactory.getMobGriefingEvent(level, owner)
                    : level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING))) {
                level.setBlockAndUpdate(above, BaseFireBlock.getState(level, above));
            }
        }
        Vec3 hit = blockHit.getLocation();
        long now = level.getGameTime();
        List<ScorchMark> marks = SCORCH_MARKS.computeIfAbsent(level, key -> new ArrayList<>());
        marks.removeIf(mark -> mark.expiry() <= now);
        double spacing = SCORCH_SPACING * SCORCH_SPACING;
        for (ScorchMark mark : marks) {
            if (mark.pos().distanceToSqr(hit) < spacing) {
                return;
            }
        }
        Vec3 center = scorchCenter(hit, face);
        marks.add(new ScorchMark(center, now + SCORCH_LIFETIME));
        level.sendParticles(new SulfurScorchParticleOption(face, scorchRotation(center), scorchScale(center),
                SCORCH_LIFETIME), center.x, center.y, center.z, 0, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    private static Vec3 scorchCenter(Vec3 hit, Direction face) {
        return hit.add(face.getStepX() * SCORCH_OFFSET, face.getStepY() * SCORCH_OFFSET,
                face.getStepZ() * SCORCH_OFFSET);
    }

    private static float scorchScale(Vec3 at) {
        double value = Math.abs(Math.sin(at.x * 39.346D + at.z * 11.135D) * 24634.6345D);
        float t = (float) (value - Math.floor(value));
        return SCORCH_MIN_SIZE + t * (SCORCH_MAX_SIZE - SCORCH_MIN_SIZE);
    }

    private static void spawnOuterParticles(ServerLevel level, Vec3 origin, Vec3 dir, double distance,
            int tickCount) {
        double maxLen = Math.min(distance, MAX_DISTANCE);
        if (maxLen < 1.5D) {
            return;
        }
        Vec3 axis = dir.normalize();
        Vec3 helper = Math.abs(axis.y) > 0.9D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 u = axis.cross(helper).normalize();
        Vec3 v = axis.cross(u).normalize();
        if (tickCount % RING_INTERVAL == 0) {
            double along = (tickCount * RING_SPEED) % maxLen;
            Vec3 at = origin.add(axis.scale(along));
            float yaw = (float) Math.atan2(axis.x, axis.z);
            float pitch = (float) -Math.asin(Mth.clamp(axis.y, -1.0D, 1.0D));
            level.sendParticles(new RingParticleData(yaw, pitch, RING_LIFE, 1.0F, 0.28F, 0.12F, 0.55F,
                    RING_RADIUS * 10.0F, false, RingBehavior.GROW), at.x, at.y, at.z, 1, 0.0D,
                    0.0D, 0.0D, 0.0D);
            double ghostAlong = Math.max(0.0D, along - 3.0D);
            Vec3 ghostAt = origin.add(axis.scale(ghostAlong));
            level.sendParticles(new RingParticleData(yaw, pitch, RING_GHOST_LIFE, 1.0F, 0.2F, 0.08F, 0.35F,
                    RING_GHOST_RADIUS * 10.0F, false, RingBehavior.GROW), ghostAt.x, ghostAt.y,
                    ghostAt.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            for (int k = 0; k < 5; ++k) {
                double a = level.random.nextDouble() * Math.PI * 2.0D;
                Vec3 off = u.scale(Math.cos(a) * RING_RADIUS).add(v.scale(Math.sin(a) * RING_RADIUS));
                Vec3 spark = at.add(off);
                Vec3 vel = axis.scale(0.4D).add(off.normalize().scale(0.15D));
                level.sendParticles(ParticleTypes.SMALL_FLAME, spark.x, spark.y, spark.z, 0, vel.x, vel.y, vel.z,
                        1.0F);
            }
        }
        int streak = 2 + level.random.nextInt(2);
        for (int i = 0; i < streak; ++i) {
            double along = level.random.nextDouble() * maxLen;
            double a = level.random.nextDouble() * Math.PI * 2.0D;
            double radius = SURFACE_RADIUS + level.random.nextDouble() * 0.35D;
            Vec3 off = u.scale(Math.cos(a) * radius).add(v.scale(Math.sin(a) * radius));
            Vec3 at = origin.add(axis.scale(along)).add(off);
            Vec3 vel = axis.scale(0.9D + level.random.nextDouble() * 0.6D);
            level.sendParticles(ParticleTypes.SMALL_FLAME, at.x, at.y, at.z, 0, vel.x, vel.y, vel.z, 1.0F);
        }
        if (tickCount % 2 == 0) {
            double along = level.random.nextDouble() * maxLen;
            double a = level.random.nextDouble() * Math.PI * 2.0D;
            double radius = 0.6D + level.random.nextDouble() * 0.7D;
            Vec3 off = u.scale(Math.cos(a) * radius).add(v.scale(Math.sin(a) * radius));
            Vec3 at = origin.add(axis.scale(along)).add(off);
            Vec3 vel = off.normalize().scale(0.04D).add(0.0D, 0.05D + level.random.nextDouble() * 0.06D, 0.0D);
            level.sendParticles(ParticleTypes.SMALL_FLAME, at.x, at.y, at.z, 0, vel.x, vel.y, vel.z, 1.0F);
        }
    }

    private static float scorchRotation(Vec3 at) {
        double value = Math.abs(Math.sin(at.x * 12.9898D + at.z * 78.233D) * 43758.5453D);
        return (float) ((value - Math.floor(value)) * Math.PI * 2.0D);
    }

    private static void spawnBeamParticles(ServerLevel level, Vec3 origin, Vec3 dir, double distance,
            boolean hitBlock) {
        double step = 1.5D;
        double traveled = 0.0D;
        while (traveled < distance) {
            Vec3 at = origin.add(dir.scale(traveled));
            int choice = level.random.nextInt(10);
            if (choice < 5) {
                level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 1, 0.05D, 0.05D, 0.05D, 0.02D);
            } else {
                level.sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, 1, 0.05D, 0.05D, 0.05D, 0.01D);
            }
            traveled += step;
        }
        Vec3 hit = origin.add(dir.scale(distance));
        level.sendParticles(ParticleTypes.LAVA, hit.x, hit.y, hit.z, 2, 0.15D, 0.15D, 0.15D, 0.0D);
        level.sendParticles(ParticleTypes.FLAME, hit.x, hit.y, hit.z, 3, 0.25D, 0.25D, 0.25D, 0.02D);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, hit.x, hit.y, hit.z, 2, 0.2D, 0.2D, 0.2D, 0.01D);
        if (hitBlock) {
            for (int i = 0; i < 3; ++i) {
                Vec3 rand = new Vec3(level.random.nextGaussian(), level.random.nextGaussian(),
                        level.random.nextGaussian());
                if (rand.lengthSqr() < 1.0E-6D) {
                    continue;
                }
                Vec3 vel = rand.normalize().scale(0.3D + level.random.nextDouble() * 0.35D);
                level.sendParticles(ParticleTypes.SMALL_FLAME, hit.x, hit.y, hit.z, 0, vel.x, vel.y, vel.z, 1.0F);
            }
            if (level.random.nextInt(2) == 0) {
                level.sendParticles(ParticleTypes.LARGE_SMOKE, hit.x, hit.y, hit.z, 0,
                        0.12D + level.random.nextDouble() * 0.1D, 0.08D,
                        0.12D + level.random.nextDouble() * 0.1D, 0.01D);
            }
        }
    }
}
