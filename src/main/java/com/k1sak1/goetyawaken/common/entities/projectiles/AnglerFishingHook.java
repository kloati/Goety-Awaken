package com.k1sak1.goetyawaken.common.entities.projectiles;

import java.util.List;

import javax.annotation.Nullable;

import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ai.angler.AnglerWater;
import com.k1sak1.goetyawaken.common.entities.ally.illager.AnglerServant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

public class AnglerFishingHook extends Projectile {
    protected static final EntityDataAccessor<Boolean> DATA_BITING = SynchedEntityData
            .defineId(AnglerFishingHook.class, EntityDataSerializers.BOOLEAN);

    protected static final int MAX_OUT_OF_WATER_TIME = 10;
    protected static final int MAX_BOBBING_TIME = 1200;
    protected static final int MAX_DRY_TIME = 200;

    protected final RandomSource syncronizedRandom = RandomSource.create();

    protected final int luck;
    protected final int lureSpeed;
    protected boolean biting;
    protected int nibble;
    protected int timeUntilLured;
    protected int timeUntilHooked;
    protected int outOfWaterTime;
    protected int life;
    protected int bobTick;
    protected int dryTick;
    protected float fishAngle;
    protected boolean openWater = true;
    protected FishHookState currentState = FishHookState.FLYING;


    public AnglerFishingHook(EntityType<? extends AnglerFishingHook> type, Level level) {
        super(type, level);
        this.luck = 0;
        this.lureSpeed = 0;
        this.noCulling = true;
    }

    public AnglerFishingHook(AnglerServant angler, Level level, int luck, int lureSpeed, Vec3 castPos) {
        super(ModEntityType.ANGLER_FISHING_HOOK.get(), level);
        this.luck = Math.max(0, luck);
        this.lureSpeed = Math.max(0, lureSpeed);
        this.noCulling = true;
        this.setOwner(angler);
        angler.setFishingHook(this);
        this.moveTo(castPos.x, castPos.y, castPos.z, angler.getYRot(), angler.getXRot());
    }

    @Override
    protected void defineSynchedData() {
        this.getEntityData().define(DATA_BITING, false);
    }

    @Override
    public void setOwner(@Nullable Entity owner) {
        super.setOwner(owner);
        if (this.getAnglerOwner() != null) {
            this.getAnglerOwner().setFishingHook(this);
        }
    }

    @Nullable
    public AnglerServant getAnglerOwner() {
        return this.getOwner() instanceof AnglerServant angler ? angler : null;
    }

    public boolean isBiting() {
        return this.biting;
    }

    public boolean isOpenWaterFishing() {
        return this.openWater;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 4096.0D;
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int posRotationIncrements,
            boolean teleport) {
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this,
                this.getOwner() == null ? this.getId() : this.getOwner().getId());
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        if (this.getAnglerOwner() == null) {
            this.discard();
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        AnglerServant angler = this.getAnglerOwner();
        if (angler != null && angler.getFishingHook() == this) {
            angler.setFishingHook(null);
        }
        super.remove(reason);
    }

    @Override
    public void onClientRemoval() {
        AnglerServant angler = this.getAnglerOwner();
        if (angler != null && angler.getFishingHook() == this) {
            angler.setFishingHook(null);
        }
        super.onClientRemoval();
    }

    public int retrieve(ItemStack rod) {
        AnglerServant angler = this.getAnglerOwner();
        if (this.level().isClientSide || angler == null || this.shouldStopFishing(angler)) {
            return 0;
        }
        int rodDamage = 0;
        if (this.nibble > 0) {
            LootParams params = new LootParams.Builder((ServerLevel) this.level())
                    .withParameter(LootContextParams.ORIGIN, this.position())
                    .withParameter(LootContextParams.TOOL, rod)
                    .withParameter(LootContextParams.THIS_ENTITY, this)
                    .withParameter(LootContextParams.KILLER_ENTITY, angler)
                    .withLuck((float) this.luck + angler.getLuck())
                    .create(LootContextParamSets.FISHING);
            MinecraftServer server = this.level().getServer();
            if (server != null) {
                LootTable lootTable = server.getLootData().getLootTable(BuiltInLootTables.FISHING);
                List<ItemStack> items = lootTable.getRandomItems(params);
                for (ItemStack stack : items) {
                    if (!angler.storage.addCatch(stack)) {
                        angler.spawnAtLocation(stack);
                    }
                    this.level().addFreshEntity(new ExperienceOrb(this.level(), angler.getX(),
                            angler.getY() + 0.5D, angler.getZ(), this.random.nextInt(6) + 1));
                }
                rodDamage = 1;
            }
        }
        if (this.onGround()) {
            rodDamage = 2;
        }
        this.discard();
        return rodDamage;
    }

    @Override
    public void tick() {
        if (this.isRemoved()) {
            return;
        }
        this.syncronizedRandom.setSeed(this.getUUID().getLeastSignificantBits() ^ this.level().getGameTime());
        super.tick();
        AnglerServant angler = this.getAnglerOwner();
        if (angler == null) {
            this.discard();
            return;
        }
        if (!this.level().isClientSide && this.shouldStopFishing(angler)) {
            return;
        }
        if (!this.level().isClientSide && !(angler.getVehicle() instanceof Boat)) {
            angler.getLookControl().setLookAt(this);
        }
        if (this.onGround()) {
            ++this.life;
            if (this.life >= 100) {
                this.discard();
                return;
            }
        } else {
            this.life = 0;
        }
        if (this.currentState == FishHookState.BOBBING) {
            if (this.outOfWaterTime >= MAX_OUT_OF_WATER_TIME) {
                this.bobTick = 0;
                if (++this.dryTick > MAX_DRY_TIME) {
                    this.discard();
                    return;
                }
            } else {
                this.dryTick = 0;
                if (++this.bobTick > MAX_BOBBING_TIME) {
                    this.discard();
                    return;
                }
            }
        }
        this.fishingTick();
    }

    protected boolean shouldStopFishing(AnglerServant angler) {
        if (!angler.isRemoved() && angler.isAlive()
                && (AnglerServant.isFishingRod(angler.getMainHandItem())
                        || AnglerServant.isFishingRod(angler.getOffhandItem()))
                && this.distanceToSqr(angler) < AnglerServant.MAX_HOOK_DISTANCE_SQR) {
            return false;
        }
        this.discard();
        return true;
    }

    protected void fishingTick() {
        BlockPos pos = this.blockPosition();
        FluidState fluidState = this.level().getFluidState(pos);
        float fluidHeight = this.getFluidHeight(fluidState, pos);
        boolean onWaterSurface = fluidHeight > 0.0F;

        if (this.currentState == FishHookState.FLYING) {

            if (onWaterSurface) {
                this.waterSurfaceTick();
                return;
            }
        } else if (this.currentState == FishHookState.BOBBING) {
            if (onWaterSurface) {
                this.bobbingTick(pos, fluidHeight);
                this.checkOpenWater(pos);
                this.bitingTick(pos);
                if (this.isRemoved()) {
                    return;
                }
            } else {
                this.outOfWaterTime = Math.min(MAX_OUT_OF_WATER_TIME, this.outOfWaterTime + 1);
            }
        }

        this.fallTick(fluidState);
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.updateRotation();
        this.setDeltaMovement(this.getDeltaMovement().scale(0.92D));
        this.reapplyPosition();
    }

    protected void waterSurfaceTick() {
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.3D, 0.2D, 0.3D));
        this.currentState = FishHookState.BOBBING;
    }

    protected void fallTick(FluidState fluidState) {
        if (!fluidState.is(FluidTags.WATER)) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.03D, 0.0D));
        }
    }

    protected void bobbingTick(BlockPos pos, float fluidHeight) {
        Vec3 movement = this.getDeltaMovement();
        double d = this.getY() + movement.y - (double) pos.getY() - (double) fluidHeight;
        if (Math.abs(d) < 0.01D) {
            d += Math.signum(d) * 0.1D;
        }
        this.setDeltaMovement(movement.x * 0.9D, movement.y - d * (double) this.random.nextFloat() * 0.2D,
                movement.z * 0.9D);
    }

    protected void checkOpenWater(BlockPos pos) {
        if (this.nibble <= 0 && this.timeUntilHooked <= 0) {
            this.openWater = true;
        } else {
            this.openWater = this.openWater && this.outOfWaterTime < MAX_OUT_OF_WATER_TIME
                    && AnglerWater.isOpenWater(this.level(), pos);
        }
    }

    protected void bitingTick(BlockPos pos) {
        this.outOfWaterTime = Math.max(0, this.outOfWaterTime - 1);
        if (this.biting) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D,
                    -0.1D * (double) this.syncronizedRandom.nextFloat() * (double) this.syncronizedRandom.nextFloat(),
                    0.0D));
        }
        if (!this.level().isClientSide) {
            this.catchingFish(pos);
        }
    }

    protected void catchingFish(BlockPos pos) {
        ServerLevel serverLevel = (ServerLevel) this.level();
        int time = 1;
        BlockPos above = pos.above();
        if (this.random.nextFloat() < 0.25F && serverLevel.isRainingAt(above)) {
            ++time;
        }
        if (this.random.nextFloat() < 0.5F && !serverLevel.canSeeSky(above)) {
            --time;
        }

        if (this.nibble > 0) {
            --this.nibble;
            this.onNibble(serverLevel);
            if (this.nibble <= 0) {
                this.getEntityData().set(DATA_BITING, false);
                this.timeUntilLured = 0;
                this.timeUntilHooked = 0;
            }
        } else if (this.timeUntilHooked > 0) {
            this.timeUntilHooked -= time;
            if (this.timeUntilHooked > 0) {
                this.fishAngle += (float) this.random.triangle(0.0D, 9.188D);
                float angle = this.fishAngle * ((float) Math.PI / 180.0F);
                float sin = Mth.sin(angle);
                float cos = Mth.cos(angle);
                double x = this.getX() + (double) (sin * (float) this.timeUntilHooked * 0.1F);
                double y = (double) ((float) Mth.floor(this.getY()) + 1.0F);
                double z = this.getZ() + (double) (cos * (float) this.timeUntilHooked * 0.1F);
                BlockState state = serverLevel.getBlockState(BlockPos.containing(x, y - 1.0D, z));
                this.spawnFishingParticle(serverLevel, state, x, y, z, sin, cos);
            } else {
                this.spawnNibbleParticle(serverLevel);
                this.nibble = Mth.nextInt(this.random, 20, 40);
                this.getEntityData().set(DATA_BITING, true);
            }
        } else if (this.timeUntilLured > 0) {
            this.timeUntilLured -= time;
            float chance = 0.15F;
            if (this.timeUntilLured < 20) {
                chance += (float) (20 - this.timeUntilLured) * 0.05F;
            } else if (this.timeUntilLured < 40) {
                chance += (float) (40 - this.timeUntilLured) * 0.02F;
            } else if (this.timeUntilLured < 60) {
                chance += (float) (60 - this.timeUntilLured) * 0.01F;
            }
            if (this.random.nextFloat() < chance) {
                float splashAngle = Mth.nextFloat(this.random, 0.0F, 360.0F) * ((float) Math.PI / 180.0F);
                float splashRadius = Mth.nextFloat(this.random, 25.0F, 60.0F);
                double x = this.getX() + (double) (Mth.sin(splashAngle) * splashRadius) * 0.1D;
                double y = (double) ((float) Mth.floor(this.getY()) + 1.0F);
                double z = this.getZ() + (double) (Mth.cos(splashAngle) * splashRadius) * 0.1D;
                BlockState state = serverLevel.getBlockState(BlockPos.containing(x, y - 1.0D, z));
                this.spawnSplashParticle(serverLevel, state, x, y, z);
            }
            if (this.timeUntilLured <= 0) {
                this.fishAngle = Mth.nextFloat(this.random, 0.0F, 360.0F);
                this.timeUntilHooked = Mth.nextInt(this.random, 20, 80);
            }
        } else {
            this.timeUntilLured = Mth.nextInt(this.random, 100, 600) - this.lureSpeed * 100;
        }
    }

    protected void spawnSplashParticle(ServerLevel level, BlockState state, double x, double y, double z) {
        if (state.is(Blocks.WATER)) {
            level.sendParticles(ParticleTypes.SPLASH, x, y, z, 2 + this.random.nextInt(2), 0.1F, 0.0D, 0.1F, 0.0D);
        }
    }

    protected void spawnNibbleParticle(ServerLevel level) {
        double y = this.getY() + 0.5D;
        float width = this.getBbWidth();
        this.playSound(SoundEvents.FISHING_BOBBER_SPLASH, 0.25F,
                1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
        level.sendParticles(ParticleTypes.BUBBLE, this.getX(), y, this.getZ(), (int) (1.0F + width * 20.0F),
                (double) width, 0.0D, (double) width, 0.2D);
        level.sendParticles(ParticleTypes.FISHING, this.getX(), y, this.getZ(), (int) (1.0F + width * 20.0F),
                (double) width, 0.0D, (double) width, 0.2D);
    }

    protected void spawnFishingParticle(ServerLevel level, BlockState state, double x, double y, double z, float sin,
            float cos) {
        if (state.is(Blocks.WATER)) {
            if (this.random.nextFloat() < 0.15F) {
                level.sendParticles(ParticleTypes.BUBBLE, x, y - 0.1D, z, 1, (double) sin, 0.1D, (double) cos, 0.0D);
            }
            float sinOffset = sin * 0.04F;
            float cosOffset = cos * 0.04F;
            level.sendParticles(ParticleTypes.FISHING, x, y, z, 0, (double) cosOffset, 0.01D, (double) (-sinOffset),
                    1.0D);
            level.sendParticles(ParticleTypes.FISHING, x, y, z, 0, (double) (-cosOffset), 0.01D, (double) sinOffset,
                    1.0D);
        }
    }

    protected void onNibble(ServerLevel level) {
        AnglerServant angler = this.getAnglerOwner();
        if (angler == null) {
            return;
        }
        int retrieveTime = Mth.nextInt(this.random, 2, 10);
        if (this.nibble <= retrieveTime) {
            ItemStack rod = angler.getMainHandItem();
            int damage = this.retrieve(rod);
            if (damage > 0 && !rod.isEmpty()) {
                rod.hurtAndBreak(damage, angler, (entity) -> entity.broadcastBreakEvent(InteractionHand.MAIN_HAND));
            }
            angler.swing(InteractionHand.MAIN_HAND);
            level.playSound(null, angler.getX(), angler.getY(), angler.getZ(), SoundEvents.FISHING_BOBBER_RETRIEVE,
                    SoundSource.NEUTRAL, 1.0F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        }
    }

    protected float getFluidHeight(FluidState fluidState, BlockPos pos) {
        return fluidState.is(FluidTags.WATER) ? fluidState.getHeight(this.level(), pos) : 0.0F;
    }


    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (DATA_BITING.equals(key)) {
            this.biting = this.getEntityData().get(DATA_BITING);
            if (this.biting) {
                this.setDeltaMovement(this.getDeltaMovement().x,
                        -0.4D * (double) Mth.nextFloat(this.syncronizedRandom, 0.6F, 1.0F), this.getDeltaMovement().z);
            }
        }
        super.onSyncedDataUpdated(key);
    }

    protected enum FishHookState {
        FLYING,
        BOBBING
    }


}

