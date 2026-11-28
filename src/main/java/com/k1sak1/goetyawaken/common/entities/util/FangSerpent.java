package com.k1sak1.goetyawaken.common.entities.util;

import java.util.UUID;

import javax.annotation.Nullable;

import com.Polarice3.Goety.api.entities.ISpellEntity;
import com.Polarice3.Goety.common.entities.projectiles.Fangs;
import com.Polarice3.Goety.common.entities.projectiles.MasterFangs;
import com.Polarice3.Goety.utils.MobUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FangSerpent extends Entity implements ISpellEntity {

    private static final double MAX_STEP = 2.0D;
    private static final double MAX_DROP = 2.0D;

    private LivingEntity owner;
    private UUID ownerUUID;
    private float extraDamage;
    private float trapExtraDamage;
    private int burning;
    private boolean absorb;
    private int trapSlowDuration = 30;
    private int age;
    private int stuckTicks;
    private int coilTicks;
    private int delayTicks;
    private int lifetime = 160;
    private boolean dungeonFangs;
    private boolean hasContacted;
    private boolean focusControlled;
    private int retargetRange = 32;
    private UUID trackedTargetUUID;
    private LivingEntity trackedTarget;
    private Vec3 contactPoint;
    private Vec3 destination;
    private boolean positionTarget;

    public FangSerpent(EntityType<? extends FangSerpent> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.noCulling = true;
    }

    public FangSerpent(Level level, LivingEntity owner, float extraDamage, float trapExtraDamage) {
        this(com.k1sak1.goetyawaken.common.entities.ModEntityType.FANG_SERPENT.get(), level);
        this.setOwner(owner);
        this.extraDamage = extraDamage;
        this.trapExtraDamage = trapExtraDamage;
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

    public void setDelayTicks(int delayTicks) {
        this.delayTicks = delayTicks;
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

    public void setTrapSlowDuration(int trapSlowDuration) {
        this.trapSlowDuration = trapSlowDuration;
    }

    public void setRetargetRange(int retargetRange) {
        this.retargetRange = retargetRange;
    }

    public void setTrackedTarget(@Nullable LivingEntity target) {
        this.focusControlled = true;
        this.trackedTarget = target;
        this.trackedTargetUUID = target == null ? null : target.getUUID();
        this.destination = target == null ? null : target.position();
        this.positionTarget = target == null;
    }

    public void setTrackedPosition(Vec3 position) {
        this.focusControlled = true;
        this.trackedTarget = null;
        this.trackedTargetUUID = null;
        this.destination = position;
        this.positionTarget = true;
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
        if (this.delayTicks > 0) {
            --this.delayTicks;
            return;
        }
        if (this.hasContacted) {
            this.tickCoil();
            return;
        }
        Vec3 targetPos = this.resolveDestination();
        if (targetPos == null) {
            this.discard();
            return;
        }
        if (++this.age >= this.lifetime) {
            this.burstAt(this.position());
            this.discard();
            return;
        }
        if (!this.positionTarget && this.trackedTarget != null && this.trackedTarget.isAlive()
                && this.getBoundingBox().intersects(this.trackedTarget.getBoundingBox())) {
            this.hasContacted = true;
            this.contactPoint = this.trackedTarget.position();
            this.coilTicks = 0;
            return;
        }
        if (this.positionTarget && this.reached(targetPos)) {
            this.burstAt(targetPos);
            this.discard();
            return;
        }
        this.moveTowards(targetPos);
        if (this.age % 2 == 0) {
            this.spawnBlockParticles();
        }
    }

    @Nullable
    private Vec3 resolveDestination() {
        LivingEntity owner = this.getOwner();
        if (owner == null || !owner.isAlive()) {
            return null;
        }
        if (!this.focusControlled) {
            if (owner instanceof Mob mob) {
                LivingEntity target = mob.getTarget();
                if (isValidTarget(owner, target)) {
                    this.trackedTarget = target;
                    this.positionTarget = false;
                    this.destination = target.position();
                    return this.destination;
                }
            }
            return null;
        }
        if (this.trackedTargetUUID != null && this.level() instanceof ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(this.trackedTargetUUID);
            if (entity instanceof LivingEntity living && living.isAlive()) {
                this.trackedTarget = living;
                this.positionTarget = false;
                this.destination = living.position();
                return this.destination;
            }
            this.trackedTarget = null;
            this.trackedTargetUUID = null;
            LivingEntity next = selectTarget(owner, this.retargetRange);
            if (next != null) {
                this.setTrackedTarget(next);
                return this.destination;
            }
            this.setTrackedPosition(selectPosition(owner, this.retargetRange));
            return this.destination;
        }
        if (this.positionTarget) {
            return this.destination;
        }
        if (this.trackedTarget != null && this.trackedTarget.isAlive()) {
            this.destination = this.trackedTarget.position();
            return this.destination;
        }
        LivingEntity target = selectTarget(owner, this.retargetRange);
        if (target != null) {
            this.setTrackedTarget(target);
            return this.destination;
        }
        this.setTrackedPosition(selectPosition(owner, this.retargetRange));
        return this.destination;
    }

    @Nullable
    public static LivingEntity selectTarget(LivingEntity owner, int range) {
        if (owner instanceof Mob mob) {
            LivingEntity target = mob.getTarget();
            if (isValidTarget(owner, target)) {
                return target;
            }
        }
        Vec3 src = owner.getEyePosition(1.0F);
        Vec3 look = owner.getViewVector(1.0F);
        Vec3 end = src.add(look.scale(range));
        AABB area = owner.getBoundingBox().expandTowards(look.scale(range)).inflate(3.0D);
        EntityHitResult result = ProjectileUtil.getEntityHitResult(owner.level(), owner, src, end, area,
                entity -> entity instanceof LivingEntity && entity != owner && entity.isPickable()
                        && !entity.isSpectator() && owner.hasLineOfSight(entity));
        if (result != null && result.getEntity() instanceof LivingEntity living && isValidTarget(owner, living)) {
            return living;
        }
        return null;
    }

    private static boolean isValidTarget(LivingEntity owner, @Nullable LivingEntity target) {
        return target != null && target.isAlive() && target != owner && !MobUtil.areAllies(owner, target);
    }

    public static Vec3 selectPosition(LivingEntity owner, int range) {
        Vec3 src = owner.getEyePosition(1.0F);
        Vec3 look = owner.getViewVector(1.0F);
        Vec3 end = src.add(look.scale(range));
        BlockHitResult hit = owner.level().clip(new ClipContext(src, end, ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE, owner));
        Vec3 point = hit.getType() == HitResult.Type.MISS ? end : hit.getLocation();
        double ground = groundAt(owner.level(), point.x, point.z, point.y + 1.0D);
        if (!Double.isNaN(ground)) {
            return new Vec3(point.x, ground, point.z);
        }
        return point;
    }

    private static double groundAt(Level level, double x, double z, double refY) {
        BlockPos pos = BlockPos.containing(x, refY + 0.5D, z);
        for (int i = 0; i < 10; i++) {
            BlockPos below = pos.below();
            if (level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
                return pos.getY();
            }
            pos = below;
        }
        return Double.NaN;
    }

    private boolean reached(Vec3 target) {
        return Math.abs(target.x - this.getX()) <= 0.6D && Math.abs(target.z - this.getZ()) <= 0.6D
                && Math.abs(target.y - this.getY()) <= 1.5D;
    }

    private void burstAt(Vec3 position) {
        this.spawnRing(position.x, position.z, position.y);
        this.spawnCenterFang(position.x, position.z, position.y);
    }

    private void moveTowards(Vec3 target) {
        float desired = (float) (Mth.atan2(target.z - this.getZ(), target.x - this.getX())
                * (180.0F / (float) Math.PI));
        float delta = Mth.wrapDegrees(desired - this.getYRot());
        this.setYRot(this.getYRot() + Mth.clamp(delta, -5.0F, 5.0F));

        float wiggle = 0.6F * Mth.sin(this.age * 0.35F);
        double rad = this.getYRot() * (float) Math.PI / 180.0F;
        double px = Math.cos(rad + Math.PI / 2.0D);
        double pz = Math.sin(rad + Math.PI / 2.0D);
        double nx = this.getX() + Math.cos(rad) * 0.30D + px * wiggle * 0.05D;
        double nz = this.getZ() + Math.sin(rad) * 0.30D + pz * wiggle * 0.05D;
        double oldX = this.getX();
        double oldZ = this.getZ();

        boolean movedTo = this.tryMoveTo(nx, nz)
                || this.tryMoveTo(nx, oldZ)
                || this.tryMoveTo(oldX, nz);
        double moved = movedTo ? Math.hypot(this.getX() - oldX, this.getZ() - oldZ) : 0.0D;

        if (moved < 0.05D) {
            if (++this.stuckTicks >= 40) {
                this.spawnRing(this.getX(), this.getZ(), this.getY());
                this.discard();
                return;
            }
        } else {
            this.stuckTicks = 0;
        }

        if (this.age % 2 == 0) {
            double side = ((this.age / 2) % 2 == 0) ? 0.25D : -0.25D;
            this.spawnBodyFang(side);
        }
    }

    private boolean tryMoveTo(double x, double z) {
        double surface = this.surfaceY(x, z, this.getY());
        if (!Double.isNaN(surface) && this.canMoveTo(x, surface, z)) {
            this.setPos(x, surface, z);
            return true;
        }
        if (this.canMoveTo(x, this.getY(), z)) {
            this.setPos(x, this.getY(), z);
            return true;
        }
        return false;
    }

    private double surfaceY(double x, double z, double refY) {
        int blockX = Mth.floor(x);
        int blockZ = Mth.floor(z);
        int minY = Mth.floor(refY - MAX_DROP);
        int maxY = Mth.floor(refY + MAX_STEP);
        for (int blockY = maxY; blockY >= minY; --blockY) {
            BlockPos pos = new BlockPos(blockX, blockY, blockZ);
            VoxelShape shape = this.level().getBlockState(pos).getCollisionShape(this.level(), pos);
            if (shape.isEmpty()) {
                continue;
            }
            double top = blockY + shape.max(Direction.Axis.Y);
            if (top <= refY + MAX_STEP + 1.0E-4D && top >= refY - MAX_DROP - 1.0E-4D) {
                if (blockY > refY) {
                    BlockPos below = pos.below();
                    VoxelShape belowShape = this.level().getBlockState(below)
                            .getCollisionShape(this.level(), below);
                    if (belowShape.isEmpty() || belowShape.max(Direction.Axis.Y) < 1.0D - 1.0E-4D) {
                        continue;
                    }
                }
                return top;
            }
        }
        return Double.NaN;
    }

    private void spawnBlockParticles() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(this.getX(), this.getY() - 0.1D, this.getZ());
        BlockState state = this.level().getBlockState(pos);
        if (state.isAir()) {
            pos = pos.below();
            state = this.level().getBlockState(pos);
        }
        if (state.isAir()) {
            double rad = this.getYRot() * (float) Math.PI / 180.0F;
            pos = BlockPos.containing(this.getX() + Math.cos(rad) * 0.7D, this.getY() + 0.5D,
                    this.getZ() + Math.sin(rad) * 0.7D);
            state = this.level().getBlockState(pos);
        }
        if (state.isAir()) {
            return;
        }
        serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                this.getX(), this.getY() + 0.15D, this.getZ(), 3, 0.3D, 0.05D, 0.3D, 0.0D);
    }

    private boolean canMoveTo(double x, double z, double y) {
        AABB box = this.getBoundingBox().move(x - this.getX(), y - this.getY(), z - this.getZ());
        for (net.minecraft.world.phys.shapes.VoxelShape shape : this.level().getBlockCollisions(this, box)) {
            if (!shape.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private double groundY(double x, double z, double refY) {
        BlockPos pos = BlockPos.containing(x, refY + 0.5D, z);
        for (int i = 0; i < 5; i++) {
            BlockPos below = pos.below();
            if (this.level().getBlockState(below).isFaceSturdy(this.level(), below, Direction.UP)) {
                return pos.getY();
            }
            pos = below;
        }
        return Double.NaN;
    }

    private void spawnBodyFang(double side) {
        double rad = this.getYRot() * (float) Math.PI / 180.0F;
        double px = Math.cos(rad + Math.PI / 2.0D);
        double pz = Math.sin(rad + Math.PI / 2.0D);
        double x = this.getX() + px * side;
        double z = this.getZ() + pz * side;
        BlockPos pos = BlockPos.containing(x, this.getY() + 0.5D, z);
        double ground = this.groundY(x, z, this.getY() + 1.0D);
        if (Double.isNaN(ground) || Math.abs(ground - this.getY()) > 0.6D) {
            return;
        }
        float yaw = side > 0.0D ? (float) rad : (float) (rad + Math.PI);
        if (this.dungeonFangs) {
            MasterFangs fang = new MasterFangs(this.level(), pos.getX() + 0.5D, ground, pos.getZ() + 0.5D, yaw, 0,
                    this.getOwner());
            fang.setDamage(Math.round(this.extraDamage));
            fang.setBurning(this.burning);
            fang.setAbsorbing(this.absorb);
            this.level().addFreshEntity(fang);
            return;
        }
        Fangs fang = new Fangs(this.level(), pos.getX() + 0.5D, ground, pos.getZ() + 0.5D, yaw, 0, this.getOwner());
        fang.setDamage(Math.round(this.extraDamage));
        fang.setBurning(this.burning);
        fang.setAbsorbing(this.absorb);
        this.level().addFreshEntity(fang);
    }

    private void tickCoil() {
        if (++this.coilTicks < 10) {
            return;
        }
        if (this.contactPoint != null) {
            this.spawnRing(this.contactPoint.x, this.contactPoint.z, this.contactPoint.y);
            this.spawnCenterFang(this.contactPoint.x, this.contactPoint.z, this.contactPoint.y);
        }
        this.discard();
    }

    private void spawnRing(double cx, double cz, double refY) {
        for (int i = 0; i < 5; i++) {
            double angle = Math.toRadians(90.0D + i * 72.0D);
            double x = cx + Math.cos(angle) * 2.4D;
            double z = cz + Math.sin(angle) * 2.4D;
            double ground = this.groundY(x, z, refY + 1.0D);
            if (Double.isNaN(ground)) {
                continue;
            }
            FangTrap trap = new FangTrap(this.level(), x, ground, z);
            trap.setOwner(this.getOwner());
            trap.setExtraDamage(this.trapExtraDamage);
            trap.setBurning(this.burning);
            trap.setAbsorb(this.absorb);
            trap.setSlowDuration(this.trapSlowDuration);
            float yaw = (float) Math.toDegrees(angle) - 90.0F;
            trap.setYRot(yaw);
            trap.yRotO = yaw;
            this.level().addFreshEntity(trap);
        }
    }

    private void spawnCenterFang(double x, double z, double refY) {
        double ground = this.groundY(x, z, refY + 1.0D);
        if (Double.isNaN(ground)) {
            return;
        }
        MasterFangs fang = new MasterFangs(this.level(), Math.floor(x) + 0.5D, ground,
                Math.floor(z) + 0.5D, 0.0F, 0, this.getOwner());
        fang.setDamage(Math.round(this.extraDamage));
        fang.setBurning(this.burning);
        fang.setAbsorbing(this.absorb);
        this.level().addFreshEntity(fang);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        if (compound.hasUUID("Owner")) {
            this.ownerUUID = compound.getUUID("Owner");
        }
        this.extraDamage = compound.getFloat("ExtraDamage");
        this.trapExtraDamage = compound.getFloat("TrapExtraDamage");
        this.delayTicks = compound.getInt("DelayTicks");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        if (this.ownerUUID != null) {
            compound.putUUID("Owner", this.ownerUUID);
        }
        compound.putFloat("ExtraDamage", this.extraDamage);
        compound.putFloat("TrapExtraDamage", this.trapExtraDamage);
        compound.putInt("DelayTicks", this.delayTicks);
    }
}
