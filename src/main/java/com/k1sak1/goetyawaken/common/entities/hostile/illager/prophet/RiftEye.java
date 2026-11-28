package com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet;

import com.k1sak1.goetyawaken.common.particle.RingParticleData;
import com.k1sak1.goetyawaken.common.particle.RingBehavior;

import java.util.UUID;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.client.particles.GatherTrailParticleOption;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.SEHelper;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.particle.EyeGatherParticleOption;
import com.k1sak1.goetyawaken.common.particle.RingParticle;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.ApostleSpellHelper;
import com.k1sak1.goetyawaken.common.entities.projectiles.SeismicWaveEntity;
import com.k1sak1.goetyawaken.common.entities.projectiles.TremorBlockEntity;
import com.k1sak1.goetyawaken.common.magic.spells.nether.RiftEyeFocusSpell;
import com.k1sak1.goetyawaken.utils.SeismicElement;
import com.k1sak1.goetyawaken.utils.SulfurBeamHelper;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Minecraft;
import com.k1sak1.goetyawaken.client.audio.RiftEyeBeamSound;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class RiftEye extends Entity {

    public static final int START_TICKS = 30;
    public static final int ON_TICKS = 115;
    public static final int CLOSE_TICKS = 20;

    public static final double FOCUS_EYE_FORWARD = 1.5D;
    public static final double FOCUS_EYE_VERTICAL = 1.0D;
    public static final double FOCUS_BEAM_FORWARD = 1.62D;
    public static final int FOCUS_MIN_WARM_UP = 1;

    private static final int FOCUS_CHANNEL_GRACE_TICKS = 3;

    private static final EntityDataAccessor<Integer> STAGE = SynchedEntityData.defineId(RiftEye.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> FACING = SynchedEntityData.defineId(RiftEye.class,
            EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.defineId(RiftEye.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DECORATIVE = SynchedEntityData.defineId(RiftEye.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> MODE = SynchedEntityData.defineId(RiftEye.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> WARM_UP = SynchedEntityData.defineId(RiftEye.class,
            EntityDataSerializers.INT);

    public final AnimationState beamStartAnimationState = new AnimationState();
    public final AnimationState beamOnAnimationState = new AnimationState();
    public final AnimationState beamCloseAnimationState = new AnimationState();

    private int stageTick;
    private boolean waveTriggered;
    private boolean clientBeamSound;
    private Vec3 clientFacingPrev;
    private int clientStage = -1;
    private int clientStageTick;
    private float beamDamage = SulfurBeamHelper.DAMAGE;
    private int burningLevel = 1;
    private int channelTick = -1;
    private boolean beamEntered;
    private boolean cooldownApplied;
    private int cooldownTicks;
    @Nullable
    private Item cooldownItem;
    @Nullable
    private Vec3 clientFacing;

    @Nullable
    private LivingEntity cachedOwner;

    @Nullable
    private UUID ownerUUID;

    public RiftEye(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.noCulling = true;
    }

    public void setOwner(@Nullable LivingEntity owner) {
        this.cachedOwner = owner;
        this.ownerUUID = owner != null ? owner.getUUID() : null;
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
        if (this.ownerUUID != null && this.level() instanceof ServerLevel serverLevel) {
            if (serverLevel.getEntity(this.ownerUUID) instanceof LivingEntity living) {
                this.cachedOwner = living;
                this.entityData.set(OWNER, living.getId());
                return living;
            }
        }
        return null;
    }

    public void setFocusMode(int warmUpTicks, float beamDamage, int burningLevel) {
        this.entityData.set(MODE, RiftEyeMode.FOCUS.ordinal());
        this.entityData.set(WARM_UP, Math.max(FOCUS_MIN_WARM_UP, warmUpTicks));
        this.beamDamage = beamDamage;
        this.burningLevel = Math.max(0, burningLevel);
    }

    public void setCooldownOnEnd(@Nullable Item item, int ticks) {
        this.cooldownItem = item;
        this.cooldownTicks = ticks;
    }

    public boolean isFocusMode() {
        return this.entityData.get(MODE) == RiftEyeMode.FOCUS.ordinal();
    }

    public boolean hasEnteredBeam() {
        return this.beamEntered;
    }

    public boolean hasAppliedCooldown() {
        return this.cooldownApplied;
    }

    public int getWarmUpTicks() {
        return this.isFocusMode() ? this.entityData.get(WARM_UP) : START_TICKS;
    }

    public int getStage() {
        return this.entityData.get(STAGE);
    }

    public void setStage(int stage) {
        this.entityData.set(STAGE, stage);
    }

    public boolean isDecorative() {
        return this.entityData.get(DECORATIVE);
    }

    public void setDecorative(boolean decorative) {
        this.entityData.set(DECORATIVE, decorative);
    }

    public void requestClose() {
        if (this.getStage() < 2) {
            if (this.isFocusMode()) {
                this.applyFocusCooldown();
            }
            this.setStage(2);
            this.stageTick = 0;
            if (this.isFocusMode() && !this.isDecorative() && !this.level().isClientSide) {
                this.playSound(SoundEvents.BEACON_DEACTIVATE, 1.4F, 1.2F);
            }
        }
    }

    public int getClientStageTick() {
        return this.clientStageTick;
    }

    public Vec3 getFacingDir() {
        if (this.clientFacing != null) {
            return this.clientFacing;
        }
        Vector3f vector3f = this.entityData.get(FACING);
        Vec3 vec3 = new Vec3(vector3f.x(), vector3f.y(), vector3f.z());
        if (vec3.lengthSqr() < 1.0E-6D) {
            return new Vec3(0.0D, 1.0D, 0.0D);
        }
        return vec3.normalize();
    }

    public void setFacingDir(Vec3 dir) {
        Vec3 normalized = dir.normalize();
        this.entityData.set(FACING, normalized.toVector3f());
    }

    public void setFacing(float yawDeg, float pitchDeg) {
        float yaw = (float) Math.toRadians(yawDeg);
        float pitch = (float) Math.toRadians(pitchDeg);
        double x = -Math.sin(yaw) * Math.cos(pitch);
        double y = -Math.sin(pitch);
        double z = Math.cos(yaw) * Math.cos(pitch);
        this.setFacingDir(new Vec3(x, y, z));
    }

    public Vec3 getEyeBeamOrigin() {
        LivingEntity owner = this.getOwnerEntity();
        if (this.isFocusMode() && owner != null) {
            Vec3 look = this.getFacingDir();
            return owner.getEyePosition().add(look.scale(FOCUS_BEAM_FORWARD)).add(0.0D, FOCUS_EYE_VERTICAL, 0.0D);
        }
        return this.position().add(this.getFacingDir().scale(0.1D));
    }

    public Vec3 getRenderFacing(float partialTick) {
        LivingEntity owner = this.getOwnerEntity();
        if (this.isFocusMode() && owner != null) {
            Vec3 view = owner.getViewVector(partialTick);
            if (view.lengthSqr() > 1.0E-6D) {
                return view.normalize();
            }
        }
        if (this.clientFacing == null) {
            return this.getFacingDir();
        }
        if (this.clientFacingPrev == null) {
            return this.clientFacing;
        }
        Vec3 lerped = this.clientFacingPrev.lerp(this.clientFacing, partialTick);
        if (lerped.lengthSqr() < 1.0E-6D) {
            return this.clientFacing;
        }
        return lerped.normalize();
    }

    public Vec3 getRenderPos(float partialTick) {
        LivingEntity owner = this.getOwnerEntity();
        if (this.isFocusMode() && owner != null) {
            return owner.getEyePosition(partialTick).add(this.getRenderFacing(partialTick).scale(FOCUS_EYE_FORWARD))
                    .add(0.0D, FOCUS_EYE_VERTICAL, 0.0D);
        }
        return new Vec3(Mth.lerp(partialTick, this.xo, this.getX()), Mth.lerp(partialTick, this.yo, this.getY()),
                Mth.lerp(partialTick, this.zo, this.getZ()));
    }

    public Vec3 getEyeBeamOrigin(float partialTick) {
        Vec3 base = this.getRenderPos(partialTick);
        if (this.isFocusMode()) {
            return base.add(this.getRenderFacing(partialTick).scale(FOCUS_BEAM_FORWARD - FOCUS_EYE_FORWARD));
        }
        return base.add(this.getFacingDir().scale(0.1D));
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(STAGE, 0);
        this.entityData.define(FACING, new Vector3f(0.0F, 1.0F, 0.0F));
        this.entityData.define(OWNER, -1);
        this.entityData.define(DECORATIVE, false);
        this.entityData.define(MODE, RiftEyeMode.PROPHET.ordinal());
        this.entityData.define(WARM_UP, START_TICKS);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.setDecorative(tag.getBoolean("Decorative"));
        this.setStage(tag.getInt("Stage"));
        this.stageTick = tag.getInt("StageTick");
        this.waveTriggered = tag.getBoolean("WaveTriggered");
        if (tag.contains("FacingX")) {
            this.entityData.set(FACING, new Vector3f((float) tag.getDouble("FacingX"),
                    (float) tag.getDouble("FacingY"), (float) tag.getDouble("FacingZ")));
        }
        if (tag.hasUUID("OwnerUUID")) {
            this.ownerUUID = tag.getUUID("OwnerUUID");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("Decorative", this.isDecorative());
        tag.putInt("Stage", this.getStage());
        tag.putInt("StageTick", this.stageTick);
        tag.putBoolean("WaveTriggered", this.waveTriggered);
        Vec3 facing = this.getFacingDir();
        tag.putDouble("FacingX", facing.x);
        tag.putDouble("FacingY", facing.y);
        tag.putDouble("FacingZ", facing.z);
        if (this.ownerUUID != null) {
            tag.putUUID("OwnerUUID", this.ownerUUID);
        }
    }

    @Override
    public boolean shouldBeSaved() {
        return !this.isFocusMode() && super.shouldBeSaved();
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 65536.0D;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            if (this.isFocusMode()) {
                this.focusFollow(true);
            }
            this.clientTick();
            return;
        }
        if (this.isFocusMode()) {
            this.focusFollow(false);
            this.focusChannelTick();
        }
        ++this.stageTick;
        switch (this.getStage()) {
            case 0 -> this.startStageTick();
            case 1 -> this.onStageTick();
            case 2 -> this.closeStageTick();
            default -> {
            }
        }
    }

    private void focusFollow(boolean clientSide) {
        LivingEntity owner = this.getOwnerEntity();
        if (owner == null) {
            return;
        }
        Vec3 look = owner.getViewVector(1.0F);
        if (clientSide) {
            this.clientFacingPrev = this.clientFacing;
            this.clientFacing = look;
        }
        Vec3 pos = owner.getEyePosition().add(look.scale(FOCUS_EYE_FORWARD)).add(0.0D, FOCUS_EYE_VERTICAL, 0.0D);
        this.setPos(pos.x, pos.y, pos.z);
        if (!clientSide) {
            this.setFacingDir(look);
        }
    }

    private void focusChannelTick() {
        if (this.getStage() >= 2) {
            return;
        }
        if (this.isCasterChanneling()) {
            this.channelTick = this.tickCount;
            return;
        }
        if (this.channelTick < 0 || this.tickCount - this.channelTick > FOCUS_CHANNEL_GRACE_TICKS) {
            if (this.getStage() < 1) {
                this.discard();
            } else {
                this.requestClose();
            }
        }
    }

    private boolean isCasterChanneling() {
        LivingEntity owner = this.getOwnerEntity();
        if (owner == null || !owner.isAlive() || owner.isRemoved() || !owner.isUsingItem()) {
            return false;
        }
        ItemStack use = owner.getUseItem();
        return use.getItem() instanceof IWand
                && WandUtil.getSpellOnHand(owner, owner.getUsedItemHand()) instanceof RiftEyeFocusSpell;
    }

    private void applyFocusCooldown() {
        if (this.cooldownApplied || !this.beamEntered || this.cooldownItem == null || this.cooldownTicks <= 0) {
            return;
        }
        this.cooldownApplied = true;
        if (this.getOwnerEntity() instanceof Player player) {
            SEHelper.addCooldown(player, this.cooldownItem, this.cooldownTicks);
        }
    }

    private void startStageTick() {
        this.chargeParticles();
        int warmUp = this.getWarmUpTicks();
        if (this.stageTick == 1) {
            if (!this.isDecorative()) {
                this.playSound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 1.5F, 0.6F);
            }
            this.sendRing(1.0F, 30, RingBehavior.GROW);
        } else if (this.stageTick == warmUp / 2) {
            if (!this.isDecorative()) {
                this.playSound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 1.5F, 0.9F);
            }
        }
        if (this.stageTick >= warmUp) {
            this.setStage(1);
            this.stageTick = 0;
            if (this.isFocusMode()) {
                this.beamEntered = true;
            }
            this.onBeamOn();
        }
    }

    private void onStageTick() {
        if (this.isFocusMode()) {
            if (this.level() instanceof ServerLevel serverLevel) {
                LivingEntity owner = this.getOwnerEntity();
                int interval = owner != null && CuriosFinder.hasUnholySet(owner)
                        ? 3 : SulfurBeamHelper.DAMAGE_INTERVAL;
                SulfurBeamHelper.serverTickBeam(serverLevel, owner, this, this.getEyeBeamOrigin(),
                        this.getFacingDir(), this.stageTick, true, this.beamDamage, this.burningLevel, interval);
            }
            return;
        }
        if (!this.isDecorative()) {
            if (!this.waveTriggered) {
                this.triggerSeismicWave();
                this.waveTriggered = true;
            }
            if (this.level() instanceof ServerLevel serverLevel) {
                Vec3 origin = this.getEyeBeamOrigin();
                Vec3 dir = this.getFacingDir();
                float netherBonus = this.netherApostleBonus();
                LivingEntity owner = this.getOwnerEntity();
                if (netherBonus == 1.0F) {
                    SulfurBeamHelper.serverTickBeam(serverLevel, owner, this, origin, dir, this.stageTick);
                } else {
                    float baseDamage = owner != null && owner.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE)
                            ? (float) (owner.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.5D)
                            : SulfurBeamHelper.DAMAGE;
                    SulfurBeamHelper.serverTickBeam(serverLevel, owner, this, origin, dir, this.stageTick, true,
                            baseDamage * netherBonus, this.burningLevel);
                }
            }
        }
        if (this.stageTick >= ON_TICKS) {
            this.setStage(2);
            this.stageTick = 0;
            if (!this.isDecorative()) {
                this.playSound(ModSounds.WALL_DISAPPEAR.get(), 1.5F, 0.8F);
            }
        }
    }

    private void closeStageTick() {
        if (this.stageTick >= CLOSE_TICKS) {
            this.discard();
        }
    }

    private void onBeamOn() {
        if (!this.isDecorative()) {
            this.playSound(ModSounds.SHOCK_CAST.get(), 2.0F, 0.5F);
        }
        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 center = this.position();
            for (int i = 0; i < 20; ++i) {
                double angle = this.random.nextDouble() * Math.PI * 2.0D;
                double distance = this.random.nextDouble() * 2.0D;
                double x = center.x + Math.cos(angle) * distance;
                double z = center.z + Math.sin(angle) * distance;
                serverLevel.sendParticles(ParticleTypes.FLAME, x, center.y + 0.2D, z, 1, 0.02D, 0.06D, 0.02D, 0.02D);
            }
            serverLevel.sendParticles(ParticleTypes.LAVA, center.x, center.y + 0.3D, center.z, 8, 0.4D, 0.2D, 0.4D,
                    0.0D);
        }
    }

    private void chargeParticles() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Vec3 center = this.position().add(0.0D, 0.3D, 0.0D);
        float progress = Mth.clamp(this.stageTick / (float) this.getWarmUpTicks(), 0.0F, 1.0F);
        ServerParticleUtil.gatheringParticles(
                new GatherTrailParticleOption(ColorUtil.DARK_RED, this.position()), this, serverLevel, 2);
        if (!this.isDecorative()) {
            int gather = 1 + (int) (progress * 2.0F);
            for (int i = 0; i < gather; ++i) {
                double angle = this.random.nextDouble() * Math.PI * 2.0D;
                double distance = 3.0D + this.random.nextDouble() * 4.0D;
                double px = this.getX() + Math.cos(angle) * distance;
                double pz = this.getZ() + Math.sin(angle) * distance;
                double py = this.getY() - 0.5D + this.random.nextDouble() * 3.0D;
                ColorUtil color = this.random.nextInt(3) == 0 ? ColorUtil.BLACK : ColorUtil.DARK_RED;
                serverLevel.sendParticles(new EyeGatherParticleOption(color, 5 + (int) (progress * 3.0F), 0.16F, 14,
                        this.getId()), px, py, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        double ringRadius = 2.0D * (1.0F - progress) + 0.4D;
        for (int i = 0; i < 3; ++i) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double x = center.x + Math.cos(angle) * ringRadius;
            double z = center.z + Math.sin(angle) * ringRadius;
            double ox = center.x - x;
            double oz = center.z - z;
            serverLevel.sendParticles(new DustParticleOptions(new Vector3f(1.0F, 0.2F, 0.15F), 0.7F), x,
                    center.y + 0.1D, z, 0, ox * 0.25D, 0.0D, oz * 0.25D, 1.0F);
        }
    }

    private float netherApostleBonus() {
        LivingEntity owner = this.getOwnerEntity();
        return owner != null && ApostleSpellHelper.isApostleLike(owner)
                && this.level().dimension() == Level.NETHER ? 1.5F : 1.0F;
    }

    private void triggerSeismicWave() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        LivingEntity owner = this.getOwnerEntity();
        Entity waveOwner = owner != null ? owner : this;
        float damageScale = 1.0F;
        if (owner != null && owner.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE)) {
            damageScale = (float) (owner.getAttributeValue(Attributes.ATTACK_DAMAGE) / 4.0D);
        }
        int radius = Math.max(1, (int) Math.round(Config.seismicWaveBaseRadius));
        SeismicWaveEntity wave = new SeismicWaveEntity(ModEntityType.SEISMIC_WAVE.get(), serverLevel);
        wave.setup(waveOwner, Mth.floor(this.getX()), Mth.floor(this.getZ()), this.getY(), radius,
                (float) (Config.seismicWaveBaseDamage * damageScale * this.netherApostleBonus()), 200, 0, 0.5F, 0.25F,
                TremorBlockEntity.VARIANT_PLAIN,
                SeismicElement.NETHER);
        serverLevel.addFreshEntity(wave);
        this.playSound(ModSounds.WALL_SPAWN.get(), 2.0F, 0.5F);
    }

    private void sendRing(float scale, int duration, RingBehavior behavior) {
        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 facing = this.getFacingDir();
            float yaw = (float) Math.atan2(facing.x, facing.z);
            float pitch = (float) Math.asin(Mth.clamp(facing.y, -1.0D, 1.0D));
            serverLevel.sendParticles(new RingParticleData(yaw, pitch, duration, 1.0F, 0.3F, 0.1F, 0.9F, scale,
                    false, behavior), this.getX(), this.getY(), this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void clientTick() {
        ++this.clientStageTick;
        int stage = this.getStage();
        if (this.clientStage != stage) {
            this.clientStage = stage;
            this.clientStageTick = 0;
            switch (stage) {
                case 0 -> this.beamStartAnimationState.start(this.tickCount);
                case 1 -> this.beamOnAnimationState.start(this.tickCount);
                case 2 -> this.beamCloseAnimationState.start(this.tickCount);
                default -> {
                }
            }
        }
        if (this.isFocusMode() && stage == 1) {
            if (!this.clientBeamSound) {
                this.clientBeamSound = true;
                Minecraft.getInstance().getSoundManager().play(new RiftEyeBeamSound(this));
            }
        } else {
            this.clientBeamSound = false;
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (STAGE.equals(accessor) && this.level().isClientSide) {
            this.clientStage = -1;
        }
    }

    public enum RiftEyeMode {
        PROPHET,
        FOCUS
    }
}
