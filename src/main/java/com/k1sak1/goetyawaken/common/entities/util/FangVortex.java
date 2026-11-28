package com.k1sak1.goetyawaken.common.entities.util;

import java.util.UUID;

import javax.annotation.Nullable;

import com.Polarice3.Goety.api.entities.ISpellEntity;
import com.Polarice3.Goety.common.entities.projectiles.Fangs;
import com.Polarice3.Goety.common.entities.projectiles.MasterFangs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class FangVortex extends Entity implements ISpellEntity {

    public static final int DEFAULT_LIFETIME = 200;

    private static final int GROUP_INTERVAL = 40;
    private static final int GROUP_LINES = 4;
    private static final int INTERVAL = 1;
    private static final double BASE_START_RADIUS = 10.5D;
    private static final double END_RADIUS = 2.24D;
    private static final double RADIUS_STEP = 0.14D;
    private static final double ANGLE_STEP = 8.0D;

    private LivingEntity owner;
    private UUID ownerUUID;
    private float extraDamage;
    private float baseAngle;
    private int lifetime = DEFAULT_LIFETIME;
    private boolean dungeonFangs;
    private int burning;
    private boolean absorb;
    private double startRadius = BASE_START_RADIUS;
    private int steps = 60;
    private int age;

    public FangVortex(EntityType<? extends FangVortex> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.noCulling = true;
    }

    public FangVortex(Level level, LivingEntity owner, float extraDamage) {
        this(com.k1sak1.goetyawaken.common.entities.ModEntityType.FANG_VORTEX.get(), level);
        this.setOwner(owner);
        this.extraDamage = extraDamage;
    }

    public void setOwner(@Nullable LivingEntity owner) {
        this.owner = owner;
        this.ownerUUID = owner == null ? null : owner.getUUID();
    }

    @Nullable
    public LivingEntity getOwner() {
        if (this.owner == null && this.ownerUUID != null && this.level() instanceof ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(this.ownerUUID);
            if (entity instanceof LivingEntity living) {
                this.owner = living;
            }
        }
        return this.owner;
    }

    public void setBaseAngle(float baseAngle) {
        this.baseAngle = baseAngle;
    }

    public void setLifetime(int lifetime) {
        this.lifetime = lifetime;
    }

    public int getLifetime() {
        return this.lifetime;
    }

    public void setDungeonFangs(boolean dungeonFangs) {
        this.dungeonFangs = dungeonFangs;
    }

    public boolean isDungeonFangs() {
        return this.dungeonFangs;
    }

    public void setBurning(int burning) {
        this.burning = burning;
    }

    public void setAbsorb(boolean absorb) {
        this.absorb = absorb;
    }

    public void setStartRadius(double startRadius) {
        this.startRadius = Math.max(END_RADIUS, startRadius);
        this.steps = (int) Math.ceil((this.startRadius - END_RADIUS) / RADIUS_STEP) + 1;
    }

    public double getStartRadius() {
        return this.startRadius;
    }

    public int getSteps() {
        return this.steps;
    }

    @Override
    protected void defineSynchedData() {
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
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (this.age >= this.lifetime) {
            this.discard();
            return;
        }
        for (int group = 0; group * GROUP_INTERVAL <= this.age; group++) {
            int local = this.age - group * GROUP_INTERVAL;
            if (local % INTERVAL != 0) {
                continue;
            }
            int step = local / INTERVAL;
            if (step >= this.steps) {
                continue;
            }
            for (int line = 0; line < GROUP_LINES; line++) {
                this.spawnFang(group, line, step);
            }
        }
        ++this.age;
    }

    private void spawnFang(int group, int line, int step) {
        double radius = this.startRadius - step * RADIUS_STEP;
        double angle = Math.toRadians(
                this.baseAngle + group * 45.0D + line * 90.0D + step * ANGLE_STEP);
        double x = this.getX() + Math.cos(angle) * radius;
        double z = this.getZ() + Math.sin(angle) * radius;
        double ground = this.groundY(x, z, this.getY() + 1.0D);
        if (Double.isNaN(ground)) {
            return;
        }
        float yaw = (float) (angle + Math.PI + Math.PI / 2.0D);
        if (this.dungeonFangs) {
            MasterFangs fang = new MasterFangs(this.level(), Math.floor(x) + 0.5D, ground,
                    Math.floor(z) + 0.5D, yaw, 0, this.getOwner());
            fang.setDamage(Math.round(this.extraDamage));
            fang.setBurning(this.burning);
            fang.setAbsorbing(this.absorb);
            this.level().addFreshEntity(fang);
            return;
        }
        Fangs fang = new Fangs(this.level(), Math.floor(x) + 0.5D, ground, Math.floor(z) + 0.5D, yaw, 0,
                this.getOwner());
        fang.setDamage(Math.round(this.extraDamage));
        fang.setBurning(this.burning);
        fang.setAbsorbing(this.absorb);
        fang.lifeTicks = 10;
        this.level().addFreshEntity(fang);
    }

    private double groundY(double x, double z, double refY) {
        BlockPos pos = BlockPos.containing(x, refY, z);
        for (int i = 0; i < 6; i++) {
            BlockPos below = pos.below();
            if (this.level().getBlockState(below).isFaceSturdy(this.level(), below, Direction.UP)) {
                return pos.getY();
            }
            pos = pos.below();
        }
        return Double.NaN;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        if (compound.hasUUID("Owner")) {
            this.ownerUUID = compound.getUUID("Owner");
        }
        this.extraDamage = compound.getFloat("ExtraDamage");
        this.baseAngle = compound.getFloat("BaseAngle");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        if (this.ownerUUID != null) {
            compound.putUUID("Owner", this.ownerUUID);
        }
        compound.putFloat("ExtraDamage", this.extraDamage);
        compound.putFloat("BaseAngle", this.baseAngle);
    }
}
