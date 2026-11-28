package com.k1sak1.goetyawaken.common.entities.projectiles;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.blocks.fluids.ModFluids;
import com.Polarice3.Goety.common.entities.neutral.AbstractMonolith;
import com.Polarice3.Goety.common.entities.neutral.TotemicBomb;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.common.particle.SeismicSquareParticleOption;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ally.SeismicMonolith;
import com.k1sak1.goetyawaken.utils.SeismicElement;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nullable;
import java.util.UUID;

public class SeismicWaveEntity extends Entity {

    public static final double DEFAULT_RING_INTERVAL = 4.0D;
    private static final int HEIGHT_SCALE = 16;
    private static final int MAX_SURFACE_SCAN = 512;
    private static final float INDICATOR_HEIGHT = 0.75F;
    private static final float INDICATOR_BAND = 1.25F;
    private static final double INDICATOR_LIFT = 0.05D;
    private static final float SHAKE_MAGNITUDE = 0.10F;
    private static final int MAX_CLIMB = 4;
    private static final double FLUID_TREMOR_LIFT = 0.6D;
    private static final double TREMOR_POP_UP = 0.2366D;
    private static final int TREMOR_FIRE_TICKS = 60;

    public record Surface(double y, BlockState state, FluidState fluid, boolean onFluid) {
    }

    private final Long2IntMap ringIndex = new Long2IntOpenHashMap();
    private final it.unimi.dsi.fastutil.ints.IntOpenHashSet chargedMonoliths = new it.unimi.dsi.fastutil.ints.IntOpenHashSet();
    private final LongOpenHashSet forcedCells = new LongOpenHashSet();
    private final java.util.Set<UUID> forcedTremor = new java.util.HashSet<>();
    private boolean built;

    private int originX;
    private int originZ;
    private double originY;
    private int maxRadius;
    private float baseDamage;
    private int effectDuration;
    private int burningLevel;
    private float launch;
    private double ringInterval = DEFAULT_RING_INTERVAL;
    private int wildVariant;
    private SeismicElement element = SeismicElement.NONE;
    private int currentRadius = -1;
    private double ringTimer;
    private boolean finished;

    @Nullable
    private UUID ownerUUID;
    @Nullable
    private Entity cachedOwner;
    private int sourceMonolith = -1;

    public SeismicWaveEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.noCulling = true;
    }

    public void setup(@Nullable Entity owner, int x, int z, double y, int maxRadius, float baseDamage,
            int effectDuration, int burningLevel, float launch, float waveSpeed, int wildVariant,
            SeismicElement element) {
        this.ownerUUID = owner == null ? null : owner.getUUID();
        this.cachedOwner = owner;
        this.sourceMonolith = owner == null ? -1 : owner.getId();
        this.originX = x;
        this.originZ = z;
        this.originY = y;
        this.maxRadius = Math.max(1, maxRadius);
        this.baseDamage = baseDamage;
        this.effectDuration = effectDuration;
        this.burningLevel = burningLevel;
        this.launch = launch;
        this.ringInterval = waveSpeed > 0.0F ? 1.0D / waveSpeed : DEFAULT_RING_INTERVAL;
        this.wildVariant = wildVariant;
        this.element = element;
        this.setPos(x + 0.5D, y, z + 0.5D);
        this.xo = this.getX();
        this.yo = this.getY();
        this.zo = this.getZ();
    }

    @Nullable
    public Entity getOwnerEntity() {
        Entity direct = this.cachedOwner;
        if (direct == null && this.ownerUUID != null && this.level() instanceof ServerLevel serverLevel) {
            direct = serverLevel.getEntity(this.ownerUUID);
            this.cachedOwner = direct;
        }
        return trueOwnerOf(direct);
    }

    @Nullable
    private static Entity trueOwnerOf(@Nullable Entity entity) {
        if (entity instanceof com.Polarice3.Goety.api.entities.IOwned owned) {
            LivingEntity trueOwner = owned.getTrueOwner();
            if (trueOwner != null) {
                return trueOwner;
            }
        }
        return entity;
    }

    public SeismicElement getElement() {
        return this.element;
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
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    public boolean isOnFire() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return false;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    private static long cellKey(int relX, int relZ) {
        return (long) relX << 32 | relZ & 0xFFFFFFFFL;
    }

    private static int toHeight(double y) {
        return (int) Math.round(y * HEIGHT_SCALE);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (this.finished) {
            this.discard();
            return;
        }
        if (!this.built) {
            this.built = true;
            this.broadcastStart();
        }
        this.ringTimer -= 1.0D;
        if (this.ringTimer > 0.0D) {
            return;
        }
        this.ringTimer += this.ringInterval;
        this.revealRing(++this.currentRadius);
        if (this.currentRadius >= this.maxRadius) {
            this.finish();
        }
    }

    private void broadcastStart() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        int spreadTicks = (int) Math.round(this.maxRadius * this.ringInterval);
        serverLevel.sendParticles(
                SeismicSquareParticleOption.waveIndicator(this.maxRadius, INDICATOR_HEIGHT, INDICATOR_BAND,
                        (float) this.ringInterval, spreadTicks),
                this.originX + 0.5D, this.originY + INDICATOR_LIFT, this.originZ + 0.5D, 1, 0.0D, 0.0D, 0.0D,
                0.0D);
        float shake = SHAKE_MAGNITUDE;
        if (shake > 0.0F) {
            com.Polarice3.Goety.common.entities.util.CameraShake.cameraShake(serverLevel, this.position(),
                    this.maxRadius * 0.8F, shake, 8, 12);
        }
        serverLevel.playSound(null, this.originX + 0.5D, this.originY, this.originZ + 0.5D,
                ModSounds.WALL_SPAWN.get(), SoundSource.PLAYERS, 1.6F, 0.7F);
        serverLevel.playSound(null, this.originX + 0.5D, this.originY, this.originZ + 0.5D,
                SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0F, 0.6F);
    }

    private void revealRing(int radius) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (radius == 0) {
            Surface surface = this.resolveSurface(serverLevel, this.originX, this.originZ,
                    (int) Math.floor(this.originY) + 1);
            if (surface != null) {
                this.spawnTremor(serverLevel, this.originX, this.originZ, surface);
                this.monolithInteract(serverLevel, this.originX, this.originZ, surface);
            }
            return;
        }
        this.guaranteeEntityTremors(serverLevel, radius);
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
                    continue;
                }
                int worldX = this.originX + dx;
                int worldZ = this.originZ + dz;
                Surface surface = this.terrainSurface(serverLevel, worldX, worldZ, dx, dz);
                if (surface == null) {
                    continue;
                }
                this.ringIndex.put(cellKey(dx, dz), radius);
                if (!this.forcedCells.contains(cellKey(dx, dz))) {
                    this.spawnTremor(serverLevel, worldX, worldZ, surface);
                }
                if (this.element == SeismicElement.ILL && (Math.abs(dx) + Math.abs(dz)) % 3 == 0) {
                    this.spawnFang(serverLevel, worldX, worldZ, surface);
                }
                this.monolithInteract(serverLevel, worldX, worldZ, surface);
            }
        }
        if (radius % 4 == 0) {
            serverLevel.playSound(null, this.originX + 0.5D + radius, this.originY, this.originZ + 0.5D,
                    ModSounds.STONE_DRAG.get(), SoundSource.PLAYERS, 0.8F,
                    0.8F + serverLevel.random.nextFloat() * 0.4F);
        }
    }

    @Nullable
    private Surface terrainSurface(ServerLevel level, int worldX, int worldZ, int dx, int dz) {
        int neighbour = Math.abs(dx) >= Math.abs(dz)
                ? this.ringIndex.getOrDefault(cellKey(dx - (dx > 0 ? 1 : -1), dz), Integer.MIN_VALUE)
                : this.ringIndex.getOrDefault(cellKey(dx, dz - (dz > 0 ? 1 : -1)), Integer.MIN_VALUE);
        Surface here = this.resolveSurface(level, worldX, worldZ, (int) Math.floor(this.originY) + 1
                + MAX_CLIMB);
        if (here == null) {
            return null;
        }
        double reference = neighbour == Integer.MIN_VALUE
                ? this.originY
                : this.heightFor(level, worldX, worldZ, dx, dz);
        if (Math.abs(here.y() - reference) > MAX_CLIMB) {
            return null;
        }
        if (here.onFluid() && !fluidAllows(this.element, here.fluid())) {
            return null;
        }
        return here;
    }

    private double heightFor(ServerLevel level, int worldX, int worldZ, int dx, int dz) {
        int innerX = dx - (dx > 0 ? 1 : dx < 0 ? -1 : 0);
        int innerZ = dz - (dz > 0 ? 1 : dz < 0 ? -1 : 0);
        Surface inner = this.resolveSurface(level, this.originX + innerX, this.originZ + innerZ,
                (int) Math.floor(this.originY) + 1 + MAX_CLIMB);
        return inner == null ? this.originY : inner.y();
    }

    @Nullable
    private Surface resolveSurface(ServerLevel level, int worldX, int worldZ, int fromY) {
        int minY = level.getMinBuildHeight();
        int start = Math.min(fromY, level.getMaxBuildHeight() - 1);
        int scanned = 0;
        for (int y = start; y >= minY && scanned < MAX_SURFACE_SCAN; --y, ++scanned) {
            BlockPos pos = new BlockPos(worldX, y, worldZ);
            BlockState state = level.getBlockState(pos);
            if (!state.getCollisionShape(level, pos).isEmpty()) {
                return new Surface(y + 1.0D, state, Fluids.EMPTY.defaultFluidState(), false);
            }
            FluidState fluid = state.getFluidState();
            if (fluid.isEmpty()) {
                continue;
            }
            boolean water = fluid.is(FluidTags.WATER) && fluid.isSource();
            boolean lava = fluid.is(FluidTags.LAVA);
            if (water || lava || isVoidFluid(fluid)) {
                return new Surface(y + 1.0D, state, fluid, true);
            }
        }
        return null;
    }

    private static boolean isVoidFluid(FluidState fluid) {
        return fluid.getType() == ModFluids.VOID_FLUID_SOURCE.get()
                || fluid.getType() == ModFluids.VOID_FLUID_FLOWING.get();
    }

    private static boolean fluidAllows(SeismicElement element, FluidState fluid) {
        if (fluid.isEmpty()) {
            return true;
        }
        if (fluid.is(FluidTags.WATER)) {
            return element == SeismicElement.ABYSS;
        }
        if (fluid.is(FluidTags.LAVA)) {
            return element == SeismicElement.NETHER;
        }
        if (isVoidFluid(fluid)) {
            return element == SeismicElement.VOID;
        }
        return true;
    }

    private void guaranteeEntityTremors(ServerLevel serverLevel, int radius) {
        double half = radius + 1.5D;
        AABB band = new AABB(this.originX + 0.5D - half, this.originY - 8.0D, this.originZ + 0.5D - half,
                this.originX + 0.5D + half, this.originY + 8.0D, this.originZ + 0.5D + half);
        Entity owner = this.getOwnerEntity();
        for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, band)) {
            if (target == owner || !target.isAlive() || target.isSpectator()) {
                continue;
            }
            int tx = Mth.floor(target.getX());
            int tz = Mth.floor(target.getZ());
            if (Math.max(Math.abs(tx - this.originX), Math.abs(tz - this.originZ)) > radius) {
                continue;
            }
            if (!this.forcedTremor.add(target.getUUID())) {
                continue;
            }
            Surface surface = this.resolveSurface(serverLevel, tx, tz, Mth.floor(target.getY()) + 1);
            if (surface == null) {
                continue;
            }
            this.forcedCells.add(cellKey(tx - this.originX, tz - this.originZ));
            this.spawnTremor(serverLevel, tx, tz, surface);
        }
    }

    private void spawnTremor(ServerLevel serverLevel, int worldX, int worldZ, Surface surface) {
        TremorBlockEntity block = new TremorBlockEntity(ModEntityType.TREMOR_BLOCK.get(), serverLevel);
        block.setBlockState(surface.state());
        block.setOwner(this.getOwnerEntity() instanceof LivingEntity living ? living : null);
        block.setDamage(this.baseDamage);
        block.setElement(this.element);
        block.setEffectDuration(this.effectDuration);
        block.setBurning(this.burningLevel);
        block.setLaunch(this.launch);
        block.setFloating(surface.onFluid());
        block.setWildVariant(this.wildVariant);
        block.setPos(worldX + 0.5D, surface.y() - 0.4D + (surface.onFluid() ? FLUID_TREMOR_LIFT : 0.0D),
                worldZ + 0.5D);
        block.setDeltaMovement(0.0D, TREMOR_POP_UP - serverLevel.random.nextDouble() * 0.04D, 0.0D);
        if (this.element == SeismicElement.NETHER) {
            block.setRemainingFireTicks(TREMOR_FIRE_TICKS);
        }
        if (!serverLevel.addFreshEntity(block)) {
            return;
        }
        serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, surface.state()),
                worldX + 0.5D, surface.y() + 0.1D, worldZ + 0.5D, 2, 0.25D, 0.05D, 0.25D, 0.02D);
        switch (this.element) {
            case STORM -> serverLevel.sendParticles(
                    com.Polarice3.Goety.client.particles.ModParticleTypes.SPELL_ELECTRIC.get(),
                    worldX + 0.5D, surface.y() + 0.3D, worldZ + 0.5D, 1, 0.1D, 0.1D, 0.1D, 0.0D);
            case WIND -> serverLevel.sendParticles(ParticleTypes.CLOUD, worldX + 0.5D, surface.y() + 0.3D,
                    worldZ + 0.5D, 2, 0.2D, 0.1D, 0.2D, 0.02D);
            case NETHER -> {
                serverLevel.sendParticles(ParticleTypes.FLAME, worldX + 0.5D, surface.y() + 0.3D, worldZ + 0.5D,
                        3, 0.2D, 0.1D, 0.2D, 0.01D);
                serverLevel.sendParticles(ParticleTypes.LAVA, worldX + 0.5D, surface.y() + 0.3D, worldZ + 0.5D,
                        1, 0.1D, 0.0D, 0.1D, 0.0D);
            }
            case FROST -> serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, worldX + 0.5D, surface.y() + 0.3D,
                    worldZ + 0.5D, 2, 0.2D, 0.1D, 0.2D, 0.01D);
            case ABYSS -> serverLevel.sendParticles(ParticleTypes.BUBBLE, worldX + 0.5D, surface.y() + 0.3D,
                    worldZ + 0.5D, 3, 0.2D, 0.1D, 0.2D, 0.01D);
            case NECRO -> serverLevel.sendParticles(ParticleTypes.SOUL, worldX + 0.5D, surface.y() + 0.3D,
                    worldZ + 0.5D, 2, 0.2D, 0.1D, 0.2D, 0.01D);
            case WILD -> serverLevel.sendParticles(ParticleTypes.ITEM_SLIME, worldX + 0.5D, surface.y() + 0.3D,
                    worldZ + 0.5D, 2, 0.2D, 0.1D, 0.2D, 0.01D);
            case VOID -> serverLevel.sendParticles(ParticleTypes.PORTAL, worldX + 0.5D, surface.y() + 0.3D,
                    worldZ + 0.5D, 3, 0.2D, 0.1D, 0.2D, 0.02D);
            case ILL -> serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, worldX + 0.5D, surface.y() + 0.3D,
                    worldZ + 0.5D, 2, 0.2D, 0.1D, 0.2D, 0.01D);
            default -> {
            }
        }
    }

    private void spawnFang(ServerLevel serverLevel, int worldX, int worldZ, Surface surface) {
        if (!(this.getOwnerEntity() instanceof LivingEntity living)) {
            return;
        }
        float yaw = (float) (Mth.atan2(this.originX + 0.5D - (worldX + 0.5D),
                this.originZ + 0.5D - (worldZ + 0.5D)) * 180.0F / (float) Math.PI);
        serverLevel.addFreshEntity(new EvokerFangs(serverLevel, worldX + 0.5D, surface.y(), worldZ + 0.5D,
                yaw, 10, living));
    }

    private void monolithInteract(ServerLevel serverLevel, int worldX, int worldZ, Surface surface) {
        AABB box = new AABB(worldX - 0.5D, surface.y() - 2.0D, worldZ - 0.5D,
                worldX + 1.5D, surface.y() + 6.0D, worldZ + 1.5D);
        Entity owner = this.getOwnerEntity();
        for (SeismicMonolith monolith : serverLevel.getEntitiesOfClass(SeismicMonolith.class, box)) {
            if (monolith.getId() == this.sourceMonolith || monolith == owner) {
                continue;
            }
            if (!this.chargedMonoliths.add(monolith.getId())) {
                continue;
            }
            monolith.receiveWaveCharge();
        }
        for (AbstractMonolith monolith : serverLevel.getEntitiesOfClass(AbstractMonolith.class, box)) {
            if (monolith instanceof SeismicMonolith) {
                continue;
            }
            if (owner instanceof LivingEntity waveOwner && (monolith == waveOwner
                    || monolith.getTrueOwner() == waveOwner
                    || MobUtil.areAllies(waveOwner, monolith)
                    || (waveOwner instanceof IOwned waveOwned && waveOwned.getMasterOwner() != null
                            && monolith.getMasterOwner() == waveOwned.getMasterOwner()))) {
                continue;
            }
            if (monolith instanceof TotemicBomb bomb) {
                bomb.tickCount = MathHelper.secondsToTicks(bomb.getLifeSpan());
            } else {
                monolith.hurt(monolith.damageSources().genericKill(), monolith.getMaxHealth());
            }
        }
    }

    private void finish() {
        if (this.finished) {
            return;
        }
        this.finished = true;
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, this.originX + 0.5D, this.originY, this.originZ + 0.5D,
                    ModSounds.WALL_DISAPPEAR.get(), SoundSource.PLAYERS, 1.0F, 0.8F);
        }
        this.discard();
    }
}