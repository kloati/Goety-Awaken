package com.k1sak1.goetyawaken.common.entities.projectiles;

import com.Polarice3.Goety.client.particles.CircleExplodeParticleOption;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.client.particles.ShockwaveParticleOption;
import com.Polarice3.Goety.client.particles.SphereExplodeParticleOption;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SLightningPacket;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import com.k1sak1.goetyawaken.common.particle.RingParticle;
import com.k1sak1.goetyawaken.init.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import com.k1sak1.goetyawaken.common.particle.RingParticleData;
import com.k1sak1.goetyawaken.common.particle.RingBehavior;

public class RockClusterEntity extends BlockClusterEntity {

    private static final EntityDataAccessor<Integer> ROCK_PHASE = SynchedEntityData.defineId(RockClusterEntity.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> RISING_DURATION = SynchedEntityData
            .defineId(RockClusterEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HOVER_DURATION = SynchedEntityData
            .defineId(RockClusterEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> RISE_HEIGHT = SynchedEntityData.defineId(RockClusterEntity.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> MAX_DASH_SPEED = SynchedEntityData.defineId(RockClusterEntity.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Vector3f> DASH_DIRECTION = SynchedEntityData
            .defineId(RockClusterEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Float> EXTRA_DAMAGE = SynchedEntityData.defineId(RockClusterEntity.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> BURNING_LEVEL = SynchedEntityData.defineId(RockClusterEntity.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FROST_MODE = SynchedEntityData.defineId(RockClusterEntity.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> NECRO_MODE = SynchedEntityData.defineId(RockClusterEntity.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> STORM_MODE = SynchedEntityData.defineId(RockClusterEntity.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> WIND_MODE = SynchedEntityData.defineId(RockClusterEntity.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> WILD_MODE = SynchedEntityData.defineId(RockClusterEntity.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> POTATO_STAFF = SynchedEntityData.defineId(RockClusterEntity.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> TRACKING = SynchedEntityData.defineId(RockClusterEntity.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> YAW_ONLY = SynchedEntityData.defineId(RockClusterEntity.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> RADIUS_BONUS = SynchedEntityData.defineId(RockClusterEntity.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Optional<UUID>> TARGET_UUID = SynchedEntityData
            .defineId(RockClusterEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    public enum Phase {
        RISING,
        HOVER,
        DASH
    }

    private Phase phase = Phase.RISING;
    private int phaseTick;
    private boolean phaseInitialized;
    private double dashSpeed;
    private Vec3 dashDirection = Vec3.ZERO;
    private Vec3 targetPos;
    private double originY;
    private float spinAngle;
    private float prevSpinAngle;
    private float rollAngle;
    private float prevRollAngle;
    private double prevX;
    private double prevY;
    private double prevZ;
    private boolean clientInit;
    @Nullable
    private Set<BlockPos> clusterWorldPositions;

    public RockClusterEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.prevX = this.getX();
        this.prevY = this.getY();
        this.prevZ = this.getZ();
    }

    public RockClusterEntity(EntityType<?> type, Level level, LivingEntity owner) {
        super(type, level, owner);
        this.prevX = this.getX();
        this.prevY = this.getY();
        this.prevZ = this.getZ();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ROCK_PHASE, 0);
        this.entityData.define(RISING_DURATION, 30);
        this.entityData.define(HOVER_DURATION, 30);
        this.entityData.define(RISE_HEIGHT, 3);
        this.entityData.define(MAX_DASH_SPEED, 0.85F);
        this.entityData.define(DASH_DIRECTION, new Vector3f(0.0F, -1.0F, 0.0F));
        this.entityData.define(EXTRA_DAMAGE, 0.0F);
        this.entityData.define(BURNING_LEVEL, 0);
        this.entityData.define(FROST_MODE, false);
        this.entityData.define(NECRO_MODE, false);
        this.entityData.define(STORM_MODE, false);
        this.entityData.define(WIND_MODE, false);
        this.entityData.define(WILD_MODE, false);
        this.entityData.define(POTATO_STAFF, false);
        this.entityData.define(TRACKING, false);
        this.entityData.define(YAW_ONLY, false);
        this.entityData.define(RADIUS_BONUS, 0.0F);
        this.entityData.define(TARGET_UUID, Optional.empty());
    }

    public void startCluster(Map<BlockPos, BlockState> blocks, @Nullable Entity owner, float extraDamage,
            int burningLevel, boolean frostMode, boolean necroMode, boolean stormMode, boolean windMode,
            boolean wildMode, boolean potatoStaff, boolean tracking, boolean yawOnly,
            float maxDashSpeed, int riseHeight, @Nullable Entity targetEntity, float radiusBonus) {
        this.setOwner(owner);
        this.loadBlocksFromMap(blocks);
        this.setPhysicsEnabled(false);
        this.phaseInitialized = true;
        this.entityData.set(EXTRA_DAMAGE, extraDamage);
        this.entityData.set(BURNING_LEVEL, burningLevel);
        this.entityData.set(FROST_MODE, frostMode);
        this.entityData.set(NECRO_MODE, necroMode);
        this.entityData.set(STORM_MODE, stormMode);
        this.entityData.set(WIND_MODE, windMode);
        this.entityData.set(WILD_MODE, wildMode);
        this.entityData.set(POTATO_STAFF, potatoStaff);
        this.entityData.set(TRACKING, tracking);
        this.entityData.set(YAW_ONLY, yawOnly);
        this.entityData.set(RADIUS_BONUS, radiusBonus);
        this.entityData.set(MAX_DASH_SPEED, maxDashSpeed);
        this.originY = this.getY();
        if (targetEntity != null) {
            this.entityData.set(TARGET_UUID, Optional.of(targetEntity.getUUID()));
            if (targetEntity instanceof LivingEntity living) {
                this.targetPos = new Vec3(living.getX(), living.getY() + living.getBbHeight() * 0.5D, living.getZ());
            } else {
                this.targetPos = targetEntity.position();
            }
        } else {
            this.entityData.set(TARGET_UUID, Optional.empty());
            this.targetPos = null;
        }
        if (burningLevel > 0 && !frostMode) {
            this.setRemainingFireTicks(20 * (4 + 2 * burningLevel));
        }
        this.entityData.set(ROCK_PHASE, 0);
        this.phase = Phase.RISING;
        this.phaseTick = 0;
        Set<BlockPos> positions = new HashSet<>();
        for (BlockPos rel : this.getClusterBlocks().keySet()) {
            positions.add(BlockPos.containing(this.getClusterBlockCenter(rel)));
        }
        this.clusterWorldPositions = positions;
        if (this.level() instanceof ServerLevel serverLevel) {
            this.entityData.set(RISE_HEIGHT, this.computeHoverOffset(serverLevel, riseHeight));
        } else {
            this.entityData.set(RISE_HEIGHT, Mth.clamp(riseHeight, 1, 8));
        }
    }

    public void setPhaseDurations(int risingDuration, int hoverDuration) {
        this.entityData.set(RISING_DURATION, risingDuration);
        this.entityData.set(HOVER_DURATION, hoverDuration);
    }

    private int computeHoverOffset(ServerLevel serverLevel, int fallback) {
        int x = Mth.floor(this.getX());
        int z = Mth.floor(this.getZ());
        int surfaceY = serverLevel.getMinBuildHeight() - 1;
        for (int y = Mth.floor(this.getY()) - 1; y >= serverLevel.getMinBuildHeight(); --y) {
            BlockPos pos = new BlockPos(x, y, z);
            BlockState state = serverLevel.getBlockState(pos);
            if (!state.isAir() && !state.getCollisionShape(serverLevel, pos).isEmpty()) {
                surfaceY = y + 1;
                break;
            }
        }
        if (surfaceY < serverLevel.getMinBuildHeight()) {
            return Mth.clamp(fallback, 1, 8);
        }
        double bottomOffset = this.getBoundingBox().minY - this.getY();
        int[] offsets = { 3, 4, 5, 6, 7 };
        for (int i = offsets.length - 1; i > 0; --i) {
            int j = this.random.nextInt(i + 1);
            int t = offsets[i];
            offsets[i] = offsets[j];
            offsets[j] = t;
        }
        for (int offset : offsets) {
            if (this.isHoverSpaceClear(serverLevel, surfaceY + offset - bottomOffset)) {
                return offset - (int) bottomOffset;
            }
        }
        for (int offset = 7; offset >= 2; --offset) {
            if (this.isHoverSpaceClear(serverLevel, surfaceY + offset - bottomOffset)) {
                return offset - (int) bottomOffset;
            }
        }
        return Mth.clamp(fallback, 1, 8);
    }

    private boolean isHoverSpaceClear(ServerLevel serverLevel, double targetY) {
        double dy = targetY - this.getY();
        AABB box = this.getBoundingBox().move(0.0D, dy, 0.0D);
        BlockPos min = BlockPos.containing(box.minX - 1.0E-3D, box.minY - 1.0E-3D, box.minZ - 1.0E-3D);
        BlockPos max = BlockPos.containing(box.maxX + 1.0E-3D, box.maxY + 1.0E-3D, box.maxZ + 1.0E-3D);
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (this.isClusterWorldPos(pos)) {
                continue;
            }
            BlockState state = serverLevel.getBlockState(pos);
            if (!state.isAir() && !state.getCollisionShape(serverLevel, pos).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void tick() {
        this.baseTick();
        if (this.level().isClientSide) {
            this.clientTick();
        } else {
            this.serverTick();
        }
    }

    private void clientTick() {
        if (!this.clientInit) {
            this.clientInit = true;
            this.prevX = this.getX();
            this.prevY = this.getY();
            this.prevZ = this.getZ();
        }
        this.xOld = this.prevX;
        this.yOld = this.prevY;
        this.zOld = this.prevZ;
        int serverPhase = Mth.clamp(this.entityData.get(ROCK_PHASE), 0, Phase.values().length - 1);
        if (serverPhase > this.phase.ordinal()) {
            this.phase = Phase.values()[serverPhase];
            this.phaseTick = 0;
            this.dashSpeed = 0.0D;
        }
        switch (this.phase) {
            case RISING -> {
                this.move(MoverType.SELF, this.getDeltaMovement());
                ++this.phaseTick;
                if (this.phaseTick >= this.entityData.get(RISING_DURATION)) {
                    this.phase = Phase.HOVER;
                    this.phaseTick = 0;
                }
            }
            case HOVER -> {
                ++this.phaseTick;
                if (this.phaseTick >= this.entityData.get(HOVER_DURATION)) {
                    this.phase = Phase.DASH;
                    this.phaseTick = 0;
                    this.dashSpeed = 0.0D;
                }
            }
            case DASH -> {
                ++this.phaseTick;
                if (serverPhase < 2) {
                    this.dashSpeed = 0.0D;
                    break;
                }
                if (this.dashSpeed < this.entityData.get(MAX_DASH_SPEED)) {
                    this.dashSpeed = Math.min(this.entityData.get(MAX_DASH_SPEED), this.dashSpeed + 0.12D);
                }
                Vector3f v3 = this.entityData.get(DASH_DIRECTION);
                this.setPos(this.getX() + v3.x() * (float) this.dashSpeed,
                        this.getY() + v3.y() * (float) this.dashSpeed,
                        this.getZ() + v3.z() * (float) this.dashSpeed);
            }
        }
        this.prevSpinAngle = this.spinAngle;
        this.prevRollAngle = this.rollAngle;
        this.spinAngle += this.phase == Phase.DASH ? 6.0F : 2.0F;
        if (this.entityData.get(YAW_ONLY)) {
            this.rollAngle = 0.0F;
        } else {
            this.rollAngle += this.phase == Phase.DASH ? 4.0F : 1.0F;
        }
        this.prevX = this.getX();
        this.prevY = this.getY();
        this.prevZ = this.getZ();
    }

    private void serverTick() {
        this.lifetime++;
        if (!this.phaseInitialized) {
            this.phaseInitialized = true;
            this.entityData.set(RISING_DURATION, 30);
            this.entityData.set(HOVER_DURATION, 30);
            this.originY = this.getY();
        }
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockState mainState = this.getMainBlockState();
        switch (this.phase) {
            case RISING -> {
                double rise = 2.0D * this.entityData.get(RISE_HEIGHT)
                        * (this.entityData.get(RISING_DURATION) - this.phaseTick)
                        / (this.entityData.get(RISING_DURATION) * (this.entityData.get(RISING_DURATION) + 1.0D));
                this.setDeltaMovement(0.0D, rise, 0.0D);
                this.move(MoverType.SELF, this.getDeltaMovement());
                ++this.phaseTick;
                if (!mainState.isAir()) {
                    this.spawnClusterBlockParticles(serverLevel, mainState, 1, 0.3D);
                    if (this.phaseTick % 3 == 0) {
                        double originY = this.originY;
                        BlockPos origin = BlockPos.containing(this.getX(), originY - 0.5D, this.getZ());
                        BlockState groundState = serverLevel.getBlockState(origin);
                        BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK,
                                groundState.isAir() ? mainState : groundState);
                        serverLevel.sendParticles(dust, origin.getX() + 0.5D, originY, origin.getZ() + 0.5D,
                                3, 0.55D, 0.15D, 0.55D, 0.06D);
                    }
                }
                if (this.phaseTick >= this.entityData.get(RISING_DURATION)
                        || this.getY() >= this.originY + this.entityData.get(RISE_HEIGHT) - 1.0E-4D) {
                    this.phase = Phase.HOVER;
                    this.phaseTick = 0;
                    this.setDeltaMovement(Vec3.ZERO);
                    this.entityData.set(ROCK_PHASE, 1);
                }
            }
            case HOVER -> {
                ++this.phaseTick;
                if (!mainState.isAir() && this.phaseTick % 3 == 0) {
                    double angle = this.tickCount * 0.25D;
                    Vec3 center = this.getClusterCenter();
                    serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, mainState),
                            center.x + Math.cos(angle) * 0.55D, center.y + Math.sin(this.tickCount * 0.15D) * 0.15D,
                            center.z + Math.sin(angle) * 0.55D, 1, 0.0D, 0.0D, 0.0D, 0.02D);
                }
                if (this.phaseTick >= this.entityData.get(HOVER_DURATION)) {
                    this.phase = Phase.DASH;
                    this.phaseTick = 0;
                    this.dashSpeed = 0.0D;
                    this.dashDirection = this.computeDashDirection();
                    this.entityData.set(DASH_DIRECTION, new Vector3f((float) this.dashDirection.x,
                            (float) this.dashDirection.y, (float) this.dashDirection.z));
                    this.entityData.set(ROCK_PHASE, 2);
                    this.spawnDashRing(serverLevel);
                }
            }
            case DASH -> {
                ++this.phaseTick;
                if (this.dashSpeed < this.entityData.get(MAX_DASH_SPEED)) {
                    this.dashSpeed = Math.min(this.entityData.get(MAX_DASH_SPEED), this.dashSpeed + 0.12D);
                }
                if (this.entityData.get(TRACKING)) {
                    Entity trackingTarget = this.getTargetEntity();
                    if (trackingTarget instanceof LivingEntity living && living.isAlive()) {
                        Vec3 aim = new Vec3(living.getX(), living.getY() + living.getBbHeight() * 0.5D,
                                living.getZ()).subtract(this.position());
                        if (aim.lengthSqr() > 0.001D && this.dashDirection.dot(aim.normalize()) > 0.6D) {
                            double weight = 0.1D / (1.0D + this.getBlockCount());
                            Vec3 newDir = this.dashDirection.add(aim.normalize().scale(weight)).normalize();
                            this.dashDirection = newDir;
                            this.entityData.set(DASH_DIRECTION, new Vector3f((float) newDir.x, (float) newDir.y,
                                    (float) newDir.z));
                        }
                    }
                }
                Vec3 delta = this.dashDirection.scale(this.dashSpeed);
                boolean blocked = false;
                if (delta.lengthSqr() > 1.0E-6D) {
                    AABB movedBox = this.getBoundingBox().move(delta).inflate(-1.0E-3D);
                    for (VoxelShape shape : serverLevel.getBlockCollisions(this, movedBox)) {
                        BlockPos pos = BlockPos.containing(shape.bounds().getCenter());
                        if (!this.isClusterWorldPos(pos)) {
                            blocked = true;
                            break;
                        }
                    }
                }
                AABB movedBox = this.getBoundingBox().move(delta);
                if (blocked
                        || !serverLevel.getEntities(this, movedBox.inflate(0.1D), this::canHitEntity).isEmpty()) {
                    this.onImpact();
                    return;
                }
                this.setPos(this.getX() + delta.x, this.getY() + delta.y, this.getZ() + delta.z);
                if (!mainState.isAir()) {
                    this.spawnClusterBlockParticles(serverLevel, mainState, 2, 0.35D);
                    double trail = this.dashSpeed * 0.35D;
                    serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, mainState),
                            this.getX() - this.dashDirection.x * trail,
                            this.getY() + this.getBbHeight() / 2.0D - this.dashDirection.y * trail,
                            this.getZ() - this.dashDirection.z * trail, 1, -this.dashDirection.x * 0.08D,
                            -this.dashDirection.y * 0.08D, -this.dashDirection.z * 0.08D, 0.08D);
                }
                if (this.phaseTick > 200) {
                    this.explodeAt(this.position());
                }
            }
        }
        this.spawnElementParticles(serverLevel);
    }

    private void spawnClusterBlockParticles(ServerLevel serverLevel, BlockState state, int perBlock, double spread) {
        BlockParticleOption option = new BlockParticleOption(ParticleTypes.BLOCK, state);
        for (var entry : this.getClusterBlocks().entrySet()) {
            if (entry.getValue().isAir()) {
                continue;
            }
            Vec3 center = this.getClusterBlockCenter(entry.getKey());
            for (int i = 0; i < perBlock; ++i) {
                serverLevel.sendParticles(option,
                        center.x + (this.random.nextDouble() - 0.5D) * spread,
                        center.y + (this.random.nextDouble() - 0.5D) * spread,
                        center.z + (this.random.nextDouble() - 0.5D) * spread,
                        1, 0.0D, 0.0D, 0.0D, 0.02D);
            }
        }
    }

    private void spawnElementParticles(ServerLevel serverLevel) {
        if (this.tickCount % 2 != 0) {
            return;
        }
        ParticleOptions particle = null;
        if (this.entityData.get(FROST_MODE)) {
            particle = ParticleTypes.SNOWFLAKE;
        } else if (this.entityData.get(BURNING_LEVEL) > 0) {
            particle = ParticleTypes.FLAME;
        } else if (this.entityData.get(NECRO_MODE)) {
            particle = ParticleTypes.SOUL;
        }
        if (particle != null) {
            for (var entry : this.getClusterBlocks().entrySet()) {
                if (entry.getValue().isAir()) {
                    continue;
                }
                Vec3 center = this.getClusterBlockCenter(entry.getKey());
                serverLevel.sendParticles(particle, center.x, center.y, center.z, 1,
                        (this.random.nextDouble() - 0.5D) * 0.4D, (this.random.nextDouble() - 0.5D) * 0.4D,
                        (this.random.nextDouble() - 0.5D) * 0.4D, 0.01D);
            }
        }
        Vec3 clusterCenter = this.getClusterCenter();
        if (this.entityData.get(STORM_MODE)) {
            serverLevel.sendParticles(ModParticleTypes.SPELL_ELECTRIC.get(), clusterCenter.x, clusterCenter.y,
                    clusterCenter.z, 2, 0.8D, 0.8D, 0.8D, 0.05D);
        }
        if (this.entityData.get(WIND_MODE)) {
            float radius = (float) this.getBoundingBox().getXsize() * 0.5F + 0.5F;
            ServerParticleUtil.windParticle(serverLevel, ColorUtil.WHITE, radius, 0.0F, this.getId(),
                    this.position());
        }
        if (this.entityData.get(WILD_MODE)) {
            BlockState mainState = this.getMainBlockState();
            ColorUtil wildColor = new ColorUtil(mainState.getMapColor(serverLevel, this.blockPosition()).col);
            serverLevel.sendParticles(ModParticleTypes.BIG_CULT_SPELL.get(), clusterCenter.x, clusterCenter.y,
                    clusterCenter.z, 0, wildColor.red(), wildColor.green(), wildColor.blue(), 0.5F);
        }
    }

    private Vec3 computeDashDirection() {
        Entity target = this.getTargetEntity();
        if (target instanceof LivingEntity living && living.isAlive()) {
            Vec3 aim = new Vec3(living.getX(), living.getY() + living.getBbHeight() * 0.5D, living.getZ());
            Vec3 dir = aim.subtract(this.position());
            if (dir.lengthSqr() > 0.001D) {
                return dir.normalize();
            }
        }
        if (this.targetPos != null) {
            Vec3 dir = this.targetPos.subtract(this.position());
            if (dir.lengthSqr() > 0.001D) {
                return dir.normalize();
            }
        }
        return new Vec3(0.0D, -1.0D, 0.0D);
    }

    private void spawnDashRing(ServerLevel serverLevel) {
        ColorUtil tan = new ColorUtil(0xD2A84C);
        float yaw = (float) Mth.atan2(this.dashDirection.x, this.dashDirection.z);
        float horizontal = (float) this.dashDirection.horizontalDistance();
        float pitch;
        if (horizontal < 0.001F) {
            pitch = this.dashDirection.y > 0.0D ? (float) (-Math.PI / 2.0D) : (float) (Math.PI / 2.0D);
        } else {
            pitch = (float) Math.asin(Mth.clamp(-this.dashDirection.y / horizontal, -1.0D, 1.0D));
        }
        float radius = this.getExplosionRadius();
        serverLevel.sendParticles(new RingParticleData(yaw, pitch, 30, tan.red, tan.green, tan.blue,
                0.6F, radius * 10.0F, false, RingBehavior.GROW),
                this.getX(), this.getY() + this.getBoundingBox().getYsize() / 2.0D, this.getZ(),
                1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    public void onImpact() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            this.discard();
            return;
        }
        BlockState state = this.getMainBlockState();
        float damage = this.computeDamage();
        LivingEntity owner = this.getOwnerLiving();
        DamageSource damageSource = owner != null
                ? new DamageSource(this.damageSources().flyIntoWall().typeHolder(), owner)
                : this.damageSources().flyIntoWall();
        int burning = this.entityData.get(BURNING_LEVEL);
        boolean molten = this.containsBlock(Blocks.MAGMA_BLOCK);
        float radius = this.getExplosionRadius();
        for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(radius))) {
            if (target == owner || (owner != null && MobUtil.areAllies(owner, target))) {
                continue;
            }
            if (target.hurt(damageSource, damage)) {
                if (this.entityData.get(FROST_MODE)) {
                    target.addEffect(new MobEffectInstance(GoetyEffects.FREEZING.get(), 100 + 40 * burning, 0, false,
                            false, false));
                } else if (burning > 0) {
                    target.setSecondsOnFire(4 + 2 * burning);
                    if (molten) {
                        target.setSecondsOnFire(Math.max(target.getRemainingFireTicks() / 20, 5));
                    }
                }
                if (this.entityData.get(NECRO_MODE)) {
                    target.addEffect(new MobEffectInstance(GoetyEffects.SAPPED.get(), 100, 0, false, false, false));
                }
                if (this.entityData.get(STORM_MODE)) {
                    target.addEffect(new MobEffectInstance(GoetyEffects.SPASMS.get(), 100, 0, false, false, false));
                }
                if (this.entityData.get(WIND_MODE)) {
                    target.addEffect(new MobEffectInstance(GoetyEffects.PLUNGE.get(), 100, 0, false, false, false));
                }
                if (this.entityData.get(WILD_MODE)) {
                    if (this.entityData.get(POTATO_STAFF)) {
                        target.addEffect(new MobEffectInstance(ModEffects.POTENT_VENOM.get(), 100, 0, false, false,
                                false));
                    } else if (owner != null && CuriosFinder.hasWildRobe(owner)) {
                        target.addEffect(new MobEffectInstance(GoetyEffects.ACID_VENOM.get(), 100, 0, false, false,
                                false));
                    } else {
                        target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0, false, false, false));
                    }
                }
                double dx = this.getX() - target.getX();
                double dz = this.getZ() - target.getZ();
                double knockback = this.entityData.get(WIND_MODE) ? 1.5D : 0.5D;
                target.knockback(knockback, dx, dz);
                if (this.entityData.get(WIND_MODE)) {
                    target.setDeltaMovement(target.getDeltaMovement().add(0.0D, 1.2D, 0.0D));
                } else {
                    target.setDeltaMovement(target.getDeltaMovement().add(0.0D, 0.4D, 0.0D));
                }
            }
        }
        this.spawnExplosionEffects(serverLevel, state);
        this.discard();
    }

    private float computeDamage() {
        float potency = this.entityData.get(EXTRA_DAMAGE);
        float sum = 0.0F;
        int count = 0;
        for (var entry : this.getClusterBlocks().entrySet()) {
            BlockState s = entry.getValue();
            if (!s.isAir()) {
                float hardness = Math.max(0.0F, s.getDestroySpeed(this.level(), this.blockPosition()));
                float clampedHardness = Math.min(hardness, 10.0F);
                float hardnessBonus = Math.min(potency, 15.0F) * 0.5F;
                float effectiveHardness = Math.min(clampedHardness + hardnessBonus, 10.0F);
                sum += effectiveHardness;
                count++;
            }
        }
        if (count == 0) {
            return 6.0F;
        }
        float avgHardness = sum / count;
        float baseHardness = 6.0F + 10.0F * (float) Math.pow(Math.max(avgHardness - 0.4F, 0.0F) / 9.6F, 0.5);
        float countBonus = Math.min(0.8F * (count - 1), 4.0F);
        float dashSpeed = (float) this.dashSpeed;
        float speedFactor;
        if (dashSpeed <= 0.85F) {
            speedFactor = 1.0F;
        } else {
            float t = Math.min((dashSpeed - 0.85F) / 0.45F, 1.0F);
            speedFactor = 1.0F + 0.5F * (float) Math.sqrt(t);
        }
        float potencyDamage = Math.min(potency, 20.0F) * 1.5F + Math.max(potency - 20.0F, 0.0F) * 1.0F;
        float damage = baseHardness * speedFactor + countBonus + potencyDamage;
        return damage;
    }

    public void explodeAt(Vec3 pos) {
        if (this.level() instanceof ServerLevel serverLevel) {
            this.setPos(pos.x, pos.y, pos.z);
            this.spawnExplosionEffects(serverLevel, this.getMainBlockState());
        }
        this.discard();
    }

    private void spawnExplosionEffects(ServerLevel serverLevel, BlockState state) {
        ColorUtil tan = new ColorUtil(0xD2A84C);
        float radius = this.getExplosionRadius();
        serverLevel.sendParticles(new SphereExplodeParticleOption(0.0F, 0.0F, 0.0F, radius * 0.9F, 2),
                this.getX(), this.getY() + this.getBbHeight() / 2.0D, this.getZ(), 0, 0.0D, 0.0D, 0.0D, 0);
        serverLevel.sendParticles(new SphereExplodeParticleOption(tan.red, tan.green, tan.blue, radius * 0.9F, 2),
                this.getX(), this.getY() + this.getBbHeight() / 2.0D, this.getZ(), 0, 0.0D, 0.0D, 0.0D, 0);
        serverLevel.sendParticles(
                new ShockwaveParticleOption(tan.red, tan.green, tan.blue, radius, radius, 1, true),
                this.getX(), this.getY() + this.getBbHeight() / 2.0D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        if (!state.isAir()) {
            ServerParticleUtil.circularParticles(serverLevel, new BlockParticleOption(ParticleTypes.BLOCK, state),
                    this.getX(), this.getY() + this.getBbHeight() / 2.0D, this.getZ(), 1.5F);
            Vec3 clusterCenter = this.getClusterCenter();
            for (var entry : this.getClusterBlocks().entrySet()) {
                if (entry.getValue().isAir()) {
                    continue;
                }
                Vec3 blockCenter = this.getClusterBlockCenter(entry.getKey());
                BlockParticleOption option = new BlockParticleOption(ParticleTypes.BLOCK, entry.getValue());
                Vec3 radial = blockCenter.subtract(clusterCenter);
                if (radial.lengthSqr() < 1.0E-6D) {
                    radial = new Vec3(this.random.nextDouble() - 0.5D, this.random.nextDouble() - 0.5D,
                            this.random.nextDouble() - 0.5D);
                    if (radial.lengthSqr() < 1.0E-6D) {
                        radial = new Vec3(0.0D, 1.0D, 0.0D);
                    }
                }
                radial = radial.normalize();
                serverLevel.sendParticles(option, blockCenter.x, blockCenter.y, blockCenter.z, 4,
                        radial.x * 0.5D, radial.y * 0.5D, radial.z * 0.5D, 0.9D);
                for (int i = 0; i < 3; ++i) {
                    Vec3 dir = new Vec3(this.random.nextDouble() - 0.5D, this.random.nextDouble() - 0.5D,
                            this.random.nextDouble() - 0.5D);
                    if (dir.lengthSqr() < 1.0E-6D) {
                        dir = new Vec3(0.0D, 1.0D, 0.0D);
                    } else {
                        dir = dir.normalize();
                    }
                    double spread = i == 2 ? 0.3D : 0.45D;
                    double speed = i == 2 ? 0.5D : 0.7D;
                    serverLevel.sendParticles(option, blockCenter.x, blockCenter.y, blockCenter.z, 2,
                            dir.x * spread, dir.y * spread, dir.z * spread, speed);
                }
            }
            ColorUtil blockColor = new ColorUtil(state.getMapColor(serverLevel, this.blockPosition()).col);
            serverLevel.sendParticles(new CircleExplodeParticleOption(blockColor.red, blockColor.green,
                    blockColor.blue, 2.0F, 1), this.getX(), this.getY() + this.getBbHeight() / 2.0D, this.getZ(),
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (this.entityData.get(STORM_MODE)) {
            double ex = this.getX();
            double ey = this.getY() + this.getBbHeight() / 2.0D;
            double ez = this.getZ();
            serverLevel.sendParticles(ModParticleTypes.SPELL_ELECTRIC.get(), ex, ey, ez, 12, 0.9D, 0.9D, 0.9D,
                    0.2D);
            ColorUtil electricColor = new ColorUtil(0x8df2ff);
            Vec3 start = new Vec3(ex, ey, ez);
            for (int i = 0; i < 6; ++i) {
                Vec3 end = start.add(this.random.nextDouble() - 0.5D, this.random.nextDouble() - 0.5D,
                        this.random.nextDouble() - 0.5D);
                ModNetwork.sendToALL(new SLightningPacket(start, end, electricColor, 8));
            }
        }
        if (this.entityData.get(WIND_MODE)) {
            serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(),
                    this.getY() + this.getBbHeight() / 2.0D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            serverLevel.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + this.getBbHeight() / 2.0D,
                    this.getZ(), 4, 0.5D, 0.5D, 0.5D, 0.1D);
        }
        if (this.entityData.get(WILD_MODE)) {
            ColorUtil wildColor = new ColorUtil(state.getMapColor(serverLevel, this.blockPosition()).col);
            serverLevel.sendParticles(ModParticleTypes.BIG_CULT_SPELL.get(), this.getX(),
                    this.getY() + this.getBbHeight() / 2.0D, this.getZ(), 0, wildColor.red(), wildColor.green(),
                    wildColor.blue(), 0.8F);
            for (int i = 0; i < 8; ++i) {
                serverLevel.sendParticles(ModParticleTypes.BIG_CULT_SPELL.get(), this.getRandomX(1.5D),
                        this.getRandomY(), this.getRandomZ(1.5D), 0, wildColor.red(), wildColor.green(),
                        wildColor.blue(), 0.4F);
            }
        }
        serverLevel.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 3.0F,
                (1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F) * 0.7F);
        if (!state.isAir()) {
            serverLevel.playSound(null, this.blockPosition(), state.getSoundType().getBreakSound(),
                    SoundSource.BLOCKS, 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
        }
    }

    private boolean isClusterWorldPos(BlockPos pos) {
        if (this.clusterWorldPositions == null) {
            return false;
        }
        return this.clusterWorldPositions.contains(pos);
    }

    public Vec3 getClusterBlockCenter(BlockPos rel) {
        double xo = -0.5D + (Math.round(this.getBoundingBox().getXsize()) % 2L == 0L ? -0.5D : 0.0D);
        double yo = -0.5D + (Math.round(this.getBoundingBox().getYsize()) % 2L == 0L ? -0.5D : 0.0D);
        double zo = -0.5D + (Math.round(this.getBoundingBox().getZsize()) % 2L == 0L ? -0.5D : 0.0D);
        double halfH = this.getBoundingBox().getYsize() / 2.0D;
        return new Vec3(this.getX() + xo + 0.5D + rel.getX(),
                this.getY() + yo + halfH + 0.5D + rel.getY(),
                this.getZ() + zo + 0.5D + rel.getZ());
    }

    public Vec3 getClusterCenter() {
        return new Vec3(this.getX(), this.getY() + this.getBoundingBox().getYsize() / 2.0D, this.getZ());
    }

    public float getExplosionRadius() {
        return 0.75F + this.getBlockCount() * 0.15F + this.entityData.get(RADIUS_BONUS);
    }

    @Override
    protected AABB makeBoundingBox() {
        if (this.getClusterBlocks().isEmpty()) {
            return super.makeBoundingBox();
        }
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (BlockPos rel : this.getClusterBlocks().keySet()) {
            if (rel.getX() < minX)
                minX = rel.getX();
            if (rel.getY() < minY)
                minY = rel.getY();
            if (rel.getZ() < minZ)
                minZ = rel.getZ();
            if (rel.getX() > maxX)
                maxX = rel.getX();
            if (rel.getY() > maxY)
                maxY = rel.getY();
            if (rel.getZ() > maxZ)
                maxZ = rel.getZ();
        }
        float spanX = (float) (maxX - minX + 1);
        float spanY = (float) (maxY - minY + 1);
        float spanZ = (float) (maxZ - minZ + 1);
        double xo = -0.5D + (Math.round(spanX) % 2L == 0L ? -0.5D : 0.0D);
        double yo = -0.5D + (Math.round(spanY) % 2L == 0L ? -0.5D : 0.0D);
        double zo = -0.5D + (Math.round(spanZ) % 2L == 0L ? -0.5D : 0.0D);
        double halfH = spanY / 2.0D;
        double minX2 = this.getX() + xo + minX;
        double minY2 = this.getY() + yo + minY + halfH;
        double minZ2 = this.getZ() + zo + minZ;
        return new AABB(minX2, minY2, minZ2, minX2 + spanX, minY2 + spanY, minZ2 + spanZ);
    }

    public BlockState getMainBlockState() {
        for (BlockState state : this.getClusterBlocks().values()) {
            if (!state.isAir()) {
                return state;
            }
        }
        return Blocks.STONE.defaultBlockState();
    }

    @Nullable
    public Entity getTargetEntity() {
        UUID uuid = this.entityData.get(TARGET_UUID).orElse(null);
        if (uuid != null && this.level() instanceof ServerLevel serverLevel) {
            return serverLevel.getEntity(uuid);
        }
        return null;
    }

    @Nullable
    public LivingEntity getOwnerLiving() {
        Entity owner = this.getLauncher();
        return owner instanceof LivingEntity living ? living : null;
    }

    @Override
    public boolean canHitEntity(Entity target) {
        if (!target.canBeHitByProjectile() || target == this) {
            return false;
        }
        Entity owner = this.getLauncher();
        if (owner == null) {
            return true;
        }
        if (MobUtil.areAllies(owner, target)) {
            return false;
        }
        if (target instanceof RockClusterEntity other) {
            Entity otherOwner = other.getLauncher();
            if (otherOwner != null && (otherOwner == owner || MobUtil.areAllies(owner, otherOwner))) {
                return false;
            }
        }
        return true;
    }

    public int getRockPhase() {
        return this.entityData.get(ROCK_PHASE);
    }

    public Phase getPhaseEnum() {
        return this.phase;
    }

    public int getPhaseTick() {
        return this.phaseTick;
    }

    public int getBurningLevel() {
        return this.entityData.get(BURNING_LEVEL);
    }

    public boolean isFrostMode() {
        return this.entityData.get(FROST_MODE);
    }

    public boolean isNecroMode() {
        return this.entityData.get(NECRO_MODE);
    }

    public boolean isStormMode() {
        return this.entityData.get(STORM_MODE);
    }

    public boolean isWindMode() {
        return this.entityData.get(WIND_MODE);
    }

    public boolean isWildMode() {
        return this.entityData.get(WILD_MODE);
    }

    public boolean isPotatoStaff() {
        return this.entityData.get(POTATO_STAFF);
    }

    public boolean isTracking() {
        return this.entityData.get(TRACKING);
    }

    public boolean isYawOnly() {
        return this.entityData.get(YAW_ONLY);
    }

    public float getExtraDamage() {
        return this.entityData.get(EXTRA_DAMAGE);
    }

    @Override
    public float getClusterXRot(float pt) {
        return this.entityData.get(YAW_ONLY) ? 0.0F : Mth.lerp(pt, this.prevRollAngle, this.rollAngle);
    }

    @Override
    public float getClusterYRot(float pt) {
        return Mth.lerp(pt, this.prevSpinAngle, this.spinAngle);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("RockPhase")) {
            this.phase = Phase.values()[Mth.clamp(tag.getInt("RockPhase"), 0, Phase.values().length - 1)];
        }
        this.phaseTick = tag.getInt("RockPhaseTick");
        this.phaseInitialized = tag.getBoolean("RockPhaseInit");
        this.dashSpeed = tag.getDouble("RockDashSpeed");
        if (tag.contains("RockRiseHeight")) {
            this.entityData.set(RISE_HEIGHT, tag.getInt("RockRiseHeight"));
        }
        this.originY = tag.getDouble("RockOriginY");
        if (tag.contains("RockDashX") && tag.contains("RockDashY") && tag.contains("RockDashZ")) {
            this.dashDirection = new Vec3(tag.getDouble("RockDashX"), tag.getDouble("RockDashY"),
                    tag.getDouble("RockDashZ"));
        }
        if (tag.contains("RockTargetX")) {
            this.targetPos = new Vec3(tag.getDouble("RockTargetX"), tag.getDouble("RockTargetY"),
                    tag.getDouble("RockTargetZ"));
        }
        this.entityData.set(ROCK_PHASE, this.phase.ordinal());
        if (tag.contains("ClusterWorldPositions")) {
            Set<BlockPos> positions = new HashSet<>();
            for (long l : tag.getLongArray("ClusterWorldPositions")) {
                positions.add(BlockPos.of(l));
            }
            this.clusterWorldPositions = positions;
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("RockPhase", this.phase.ordinal());
        tag.putInt("RockPhaseTick", this.phaseTick);
        tag.putBoolean("RockPhaseInit", this.phaseInitialized);
        tag.putDouble("RockDashSpeed", this.dashSpeed);
        tag.putInt("RockRiseHeight", this.entityData.get(RISE_HEIGHT));
        tag.putDouble("RockOriginY", this.originY);
        tag.putDouble("RockDashX", this.dashDirection.x);
        tag.putDouble("RockDashY", this.dashDirection.y);
        tag.putDouble("RockDashZ", this.dashDirection.z);
        if (this.targetPos != null) {
            tag.putDouble("RockTargetX", this.targetPos.x);
            tag.putDouble("RockTargetY", this.targetPos.y);
            tag.putDouble("RockTargetZ", this.targetPos.z);
        }
        if (this.clusterWorldPositions != null) {
            long[] arr = new long[this.clusterWorldPositions.size()];
            int i = 0;
            for (BlockPos p : this.clusterWorldPositions) {
                arr[i++] = p.asLong();
            }
            tag.putLongArray("ClusterWorldPositions", arr);
        }
    }
}
