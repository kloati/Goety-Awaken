package com.k1sak1.goetyawaken.common.entities.projectiles;

import com.k1sak1.goetyawaken.common.entities.ai.prophet.IProphet;
import com.k1sak1.goetyawaken.utils.SulfurBeamHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nullable;

public class SulfurBeam extends Entity implements IEntityAdditionalSpawnData {

    public static final int HOLD_TICKS = 115;
    public static final int CLOSING_TICKS = 10;
    public static final int GROW_TICKS = 5;

    private static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.defineId(SulfurBeam.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CLOSING = SynchedEntityData.defineId(SulfurBeam.class,
            EntityDataSerializers.BOOLEAN);

    @Nullable
    private LivingEntity cachedOwner;

    public SulfurBeam(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.noCulling = true;
    }

    public void setOwner(@Nullable LivingEntity owner) {
        this.cachedOwner = owner;
        this.entityData.set(OWNER, owner != null ? owner.getId() : -1);
    }

    @Nullable
    public LivingEntity getOwnerEntity() {
        if (this.cachedOwner != null && this.cachedOwner.isAlive()) {
            return this.cachedOwner;
        }
        int id = this.entityData.get(OWNER);
        if (id != -1 && this.level().getEntity(id) instanceof LivingEntity living) {
            this.cachedOwner = living;
            return living;
        }
        return null;
    }

    public boolean isClosing() {
        return this.entityData.get(CLOSING);
    }

    public void setClosing(boolean closing) {
        this.entityData.set(CLOSING, closing);
    }

    public float getWidthScale() {
        if (this.tickCount < GROW_TICKS) {
            return 0.1F + 0.9F * this.tickCount / (float) GROW_TICKS;
        }
        if (!this.isClosing()) {
            return 1.0F;
        }
        float f = Mth.clamp((this.tickCount - HOLD_TICKS) / (float) CLOSING_TICKS, 0.0F, 1.0F);
        return 1.0F - f;
    }

    public void alignToOwner() {
        IProphet prophet = this.getOwnerProphet();
        if (prophet != null) {
            Vec3 origin = prophet.prophetEyeBeamPos(1.0F);
            Vec3 dir = prophet.prophetEyeBeamDir();
            this.setPos(origin.x, origin.y, origin.z);
            this.setRot(yawFromDir(dir), pitchFromDir(dir));
        }
    }

    @Nullable
    public IProphet getOwnerProphet() {
        LivingEntity owner = this.getOwnerEntity();
        return owner instanceof IProphet prophet ? prophet : null;
    }

    public Vec3 getBeamOrigin(float partialTick) {
        IProphet prophet = this.getOwnerProphet();
        if (prophet != null) {
            return prophet.prophetEyeBeamPos(partialTick);
        }
        return new Vec3(Mth.lerp(partialTick, this.xo, this.getX()), Mth.lerp(partialTick, this.yo, this.getY()),
                Mth.lerp(partialTick, this.zo, this.getZ()));
    }

    public Vec3 getBeamDir() {
        IProphet prophet = this.getOwnerProphet();
        if (prophet != null) {
            return prophet.prophetEyeBeamDir();
        }
        return this.getViewVector(1.0F);
    }

    public static float yawFromDir(Vec3 dir) {
        return (float) Math.toDegrees(Math.atan2(dir.x, -dir.z));
    }

    public static float pitchFromDir(Vec3 dir) {
        return (float) Math.toDegrees(Math.asin(Mth.clamp(dir.y, -1.0D, 1.0D)));
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(OWNER, -1);
        this.entityData.define(CLOSING, false);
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
        IProphet prophet = this.getOwnerProphet();
        if (!this.level().isClientSide && (prophet == null || !prophet.prophetMob().isAlive()
                || prophet.prophetMob().isRemoved())) {
            this.discard();
            return;
        }
        if (this.tickCount > HOLD_TICKS) {
            if (!this.isClosing()) {
                this.setClosing(true);
                if (!this.level().isClientSide) {
                    this.playSound(net.minecraft.sounds.SoundEvents.BEACON_DEACTIVATE, 1.4F, 1.2F);
                }
            }
        } else {
            this.alignToOwner();
        }
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel && prophet != null
                && !this.isClosing()) {
            Vec3 origin = this.getBeamOrigin(1.0F);
            Vec3 dir = this.getBeamDir();
            SulfurBeamHelper.serverTickBeam(serverLevel, prophet.prophetMob(), this, origin, dir, this.tickCount,
                    this.tickCount >= GROW_TICKS);
        }
        if (this.tickCount >= HOLD_TICKS + CLOSING_TICKS) {
            this.discard();
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public void writeSpawnData(FriendlyByteBuf buffer) {
        buffer.writeInt(this.entityData.get(OWNER));
        buffer.writeFloat(this.getYRot());
        buffer.writeFloat(this.getXRot());
    }

    @Override
    public void readSpawnData(FriendlyByteBuf additionalData) {
        this.entityData.set(OWNER, additionalData.readInt());
        this.setYRot(additionalData.readFloat());
        this.setXRot(additionalData.readFloat());
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
    }
}
