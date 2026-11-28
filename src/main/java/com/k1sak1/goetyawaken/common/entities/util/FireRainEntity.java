package com.k1sak1.goetyawaken.common.entities.util;

import com.k1sak1.goetyawaken.common.particle.RingParticleData;
import com.k1sak1.goetyawaken.common.particle.RingBehavior;

import com.Polarice3.Goety.client.particles.AoEParticleOption;
import com.k1sak1.goetyawaken.common.particle.RingParticle;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.ApostleSpellHelper;
import com.k1sak1.goetyawaken.common.entities.projectiles.FireRainArrow;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.UUID;

public class FireRainEntity extends Entity {

    private static final int ARROW_INTERVAL = 1;
    private static final int AOE_INTERVAL = 40;
    private static final int RING_INTERVAL = 10;
    private static final double ARROW_HEIGHT_MIN = 16.0D;
    private static final double ARROW_HEIGHT_RANDOM = 6.0D;

    protected double centerX;
    protected double centerY;
    protected double centerZ;
    protected float radius = 3.0F;
    private int durationTicks = 140;
    protected float arrowDamage = 4.0F;
    private int arrowFireSeconds = 4;
    private int arrowBonus;
    private int lifeTicks;

    @Nullable
    private UUID ownerUUID;
    @Nullable
    private LivingEntity cachedOwner;

    public FireRainEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.noCulling = true;
    }

    public void setup(double x, double y, double z, float radius, int durationTicks, float arrowDamage,
            @Nullable LivingEntity owner) {
        this.setPos(x, y, z);
        this.centerX = x;
        this.centerY = y;
        this.centerZ = z;
        this.radius = radius;
        this.durationTicks = durationTicks;
        this.arrowDamage = arrowDamage;
        if (owner != null) {
            this.ownerUUID = owner.getUUID();
            this.cachedOwner = owner;
        }
    }

    @Nullable
    protected LivingEntity getOwnerEntity() {
        if (this.cachedOwner != null && this.cachedOwner.isAlive()) {
            return this.cachedOwner;
        }
        if (this.ownerUUID != null && this.level() instanceof ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(this.ownerUUID);
            if (entity instanceof LivingEntity living) {
                this.cachedOwner = living;
                return living;
            }
        }
        return null;
    }

    public boolean isOwnedBy(LivingEntity entity) {
        return this.getOwnerEntity() == entity;
    }

    public void setArrowFireSeconds(int fireSeconds) {
        this.arrowFireSeconds = Math.max(0, fireSeconds);
    }

    public void setArrowBonus(int arrowBonus) {
        this.arrowBonus = Math.max(0, arrowBonus);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        ++this.lifeTicks;
        if (this.lifeTicks <= this.durationTicks) {
            if (this.lifeTicks % ARROW_INTERVAL == 0) {
                int count = 3 + this.random.nextInt(2) + this.arrowBonus;
                for (int i = 0; i < count; ++i) {
                    this.spawnMissile();
                }
            }
            this.spawnRegionParticles();
        }
        if (this.level() instanceof ServerLevel serverLevel && this.lifeTicks <= this.durationTicks
                && (this.lifeTicks - 1) % AOE_INTERVAL == 0) {
            int life = Math.min(AOE_INTERVAL, this.durationTicks - this.lifeTicks + 1);
            serverLevel.sendParticles(new AoEParticleOption(this.radius, life, this.getId()), this.centerX,
                    this.centerY + 0.35D, this.centerZ, 0, 1.0F, 0.3F, 0.1F, 1.0F);
        }
        if (this.lifeTicks >= this.durationTicks) {
            this.discardRegion();
        }
    }

    protected void spawnMissile() {
        double x = this.centerX;
        double z = this.centerZ;
        double y = this.centerY + ARROW_HEIGHT_MIN;
        for (int attempt = 0; attempt < 6; ++attempt) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double distance = this.radius * Math.sqrt(this.random.nextDouble());
            x = this.centerX + Math.cos(angle) * distance;
            z = this.centerZ + Math.sin(angle) * distance;
            y = this.centerY + ARROW_HEIGHT_MIN + this.random.nextDouble() * ARROW_HEIGHT_RANDOM;
            if (this.level().isEmptyBlock(BlockPos.containing(x, y, z))) {
                break;
            }
        }
        LivingEntity owner = this.getOwnerEntity();
        FireRainArrow arrow = owner != null
                ? new FireRainArrow(this.level(), owner)
                : new FireRainArrow(this.level(), x, y, z);
        arrow.setPos(x, y, z);
        arrow.setBaseDamage(this.arrowDamage);
        if (owner != null && ApostleSpellHelper.isApostleLike(owner)) {
            arrow.setApostleRain(true);
            ApostleSpellHelper.applyTitleEffect(arrow, owner);
            arrow.applyFirestreamBonus(owner);
        }
        arrow.setFireSeconds(this.arrowFireSeconds);
        arrow.shoot(0.0D, -1.0D, 0.0D, 1.8F, 0.0F);
        this.level().addFreshEntity(arrow);
    }

    private void spawnRegionParticles() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        for (int i = 0; i < 6; ++i) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double x = this.centerX + Math.cos(angle) * this.radius;
            double z = this.centerZ + Math.sin(angle) * this.radius;
            serverLevel.sendParticles(ParticleTypes.FLAME, x, this.centerY + 0.15D, z, 1, 0.01D, 0.03D, 0.01D,
                    0.01D);
        }
        for (int i = 0; i < 2; ++i) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double distance = this.radius * Math.sqrt(this.random.nextDouble());
            double x = this.centerX + Math.cos(angle) * distance;
            double z = this.centerZ + Math.sin(angle) * distance;
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, x, this.centerY + 0.2D, z, 1, 0.0D, 0.02D, 0.0D,
                    0.0D);
            if (this.random.nextInt(3) == 0) {
                serverLevel.sendParticles(ParticleTypes.LAVA, x, this.centerY + 0.1D, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        if ((this.lifeTicks - 1) % RING_INTERVAL == 0 && this.lifeTicks <= this.durationTicks
                && this.lifeTicks + RING_INTERVAL - 1 <= this.durationTicks) {
            serverLevel.sendParticles(new RingParticleData(0.0F, Mth.HALF_PI, RING_INTERVAL, 1.0F, 0.45F, 0.1F,
                    0.85F, this.radius * 10.0F, false, RingBehavior.GROW), this.centerX,
                    this.centerY + 0.2D, this.centerZ, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private void discardRegion() {
        if (this.level() instanceof ServerLevel serverLevel) {
            for (int i = 0; i < 20; ++i) {
                double angle = this.random.nextDouble() * Math.PI * 2.0D;
                double distance = this.radius * Math.sqrt(this.random.nextDouble());
                double x = this.centerX + Math.cos(angle) * distance;
                double z = this.centerZ + Math.sin(angle) * distance;
                serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, x, this.centerY + 0.2D, z, 1, 0.0D, 0.05D,
                        0.0D, 0.0D);
            }
        }
        this.discard();
    }

    @Override
    public Vec3 getDeltaMovement() {
        return Vec3.ZERO;
    }
}

