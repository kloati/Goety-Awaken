package com.k1sak1.goetyawaken.common.entities.util;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.common.entities.util.AbstractTrap;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class FangTrap extends AbstractTrap {

    public static final byte STATE_SPAWNING = 0;
    public static final byte STATE_ARMED = 1;
    public static final byte STATE_BITE = 2;
    public static final byte STATE_RETRACT = 3;

    public static final int LIFETIME = 3200;

    private static final int SPAWN_ANIM_TICKS = 25;

    private static final EntityDataAccessor<Byte> STATE = SynchedEntityData.defineId(FangTrap.class,
            EntityDataSerializers.BYTE);

    public final AnimationState spawnState = new AnimationState();
    public final AnimationState biteState = new AnimationState();
    public final AnimationState retractState = new AnimationState();

    private int age;
    private int stateTick;
    private int closeAtAge = 800;
    private float extraDamage;
    private int burning;
    private boolean absorb;
    private int slowDuration = 30;
    private int forcedBiteTicks = -1;
    private boolean clientStarted;

    public FangTrap(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setParticle(ModParticleTypes.NONE.get());
    }

    public FangTrap(Level level, double x, double y, double z) {
        this(ModEntityType.FANG_TRAP.get(), level);
        this.setPos(x, y, z);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(STATE, STATE_SPAWNING);
    }

    public byte getTrapState() {
        return this.entityData.get(STATE);
    }

    private void setTrapState(byte state) {
        this.entityData.set(STATE, state);
        this.stateTick = 0;
    }

    public void setExtraDamage(float extraDamage) {
        this.extraDamage = extraDamage;
    }

    public float getExtraDamage() {
        return this.extraDamage;
    }

    public void setCloseAtAge(int closeAtAge) {
        this.closeAtAge = closeAtAge;
    }

    public void setBurning(int burning) {
        this.burning = burning;
    }

    public int getBurning() {
        return this.burning;
    }

    public void setAbsorb(boolean absorb) {
        this.absorb = absorb;
    }

    public boolean isAbsorb() {
        return this.absorb;
    }

    public void setSlowDuration(int slowDuration) {
        this.slowDuration = slowDuration;
    }

    public int getSlowDuration() {
        return this.slowDuration;
    }

    public void forceClose(int delay) {
        if (this.getTrapState() != STATE_ARMED) {
            return;
        }
        if (delay <= 0) {
            this.bite();
        } else {
            this.forcedBiteTicks = delay;
        }
    }

    public void bite() {
        if (this.getTrapState() != STATE_ARMED) {
            return;
        }
        this.setTrapState(STATE_BITE);
        this.level().playSound(null, this.blockPosition(), ModSounds.MASTER_FANG_SNAP.get(), SoundSource.HOSTILE,
                1.0F, 1.0F);
    }

    @Override
    public void tick() {
        this.baseTick();
        if (this.level().isClientSide) {
            this.clientTick();
            return;
        }
        this.age++;
        if (this.age == 1 && !this.isSilent()) {
            this.level().playSound(null, this.blockPosition(), ModSounds.MASTER_FANG_SPAWN.get(), SoundSource.HOSTILE,
                    1.0F, this.random.nextFloat() * 0.2F + 0.85F);
        }
        this.stateTick++;
        switch (this.getTrapState()) {
            case STATE_SPAWNING -> {
                if (this.stateTick >= 25) {
                    this.setTrapState(STATE_ARMED);
                }
            }
            case STATE_ARMED -> {
                if (this.forcedBiteTicks >= 0) {
                    if (--this.forcedBiteTicks <= 0) {
                        this.bite();
                        break;
                    }
                }
                if (this.age >= this.closeAtAge) {
                    this.bite();
                } else {
                    this.checkTriggers();
                }
            }
            case STATE_BITE -> {
                if (this.stateTick == 3) {
                    this.dealDamage();
                }
                if (this.stateTick >= 18) {
                    this.setTrapState(STATE_RETRACT);
                }
            }
            case STATE_RETRACT -> {
                if (this.stateTick >= 5) {
                    this.discard();
                }
            }
            default -> {
            }
        }
    }

    private void clientTick() {
        if (!this.clientStarted) {
            byte state = this.getTrapState();
            if (state == STATE_BITE) {
                this.biteState.start(this.tickCount);
            } else if (state == STATE_RETRACT) {
                this.retractState.start(this.tickCount);
            } else if (state == STATE_SPAWNING) {
                this.spawnState.start(this.tickCount);
            } else {
                this.spawnState.start(this.tickCount - SPAWN_ANIM_TICKS);
            }
            this.clientStarted = true;
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (!this.level().isClientSide || !STATE.equals(key)) {
            return;
        }
        byte state = this.getTrapState();
        if (state == STATE_BITE) {
            this.spawnState.stop();
            this.biteState.start(this.tickCount);
        } else if (state == STATE_RETRACT) {
            this.biteState.stop();
            this.retractState.start(this.tickCount);
        } else if (state == STATE_SPAWNING) {
            this.spawnState.start(this.tickCount);
        }
    }

    private void checkTriggers() {
        AABB trigger = this.getBoundingBox();
        for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, trigger)) {
            if (this.canTrigger(entity)) {
                this.bite();
                return;
            }
        }
        for (Projectile projectile : this.level().getEntitiesOfClass(Projectile.class, trigger.inflate(3.0D))) {
            AABB swept = projectile.getBoundingBox().expandTowards(projectile.getDeltaMovement()).inflate(0.1D);
            if (swept.intersects(trigger) && this.canProjectileTrigger(projectile)) {
                this.bite();
                return;
            }
        }
    }

    private boolean canTrigger(LivingEntity entity) {
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return false;
        }
        LivingEntity owner = this.getOwner();
        if (owner == null) {
            return true;
        }
        if (entity == owner) {
            return false;
        }
        if (MobUtil.areAllies(owner, entity)) {
            return false;
        }
        if (entity instanceof IOwned owned && owned.getTrueOwner() == owner) {
            return false;
        }
        if (entity instanceof TraceableEntity traceable && traceable.getOwner() == owner) {
            return false;
        }
        return true;
    }

    private boolean canProjectileTrigger(Projectile projectile) {
        LivingEntity owner = this.getOwner();
        if (owner == null) {
            return true;
        }
        if (projectile.getOwner() == owner) {
            return false;
        }
        if (projectile.getOwner() instanceof LivingEntity living && MobUtil.areAllies(owner, living)) {
            return false;
        }
        return true;
    }

    private void dealDamage() {
        AABB area = this.getBoundingBox().inflate(0.15D, 0.0D, 0.15D).expandTowards(0.0D, 1.5D, 0.0D);
        LivingEntity owner = this.getOwner();
        for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity.isAlive() && !entity.isInvulnerable())) {
            if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) {
                continue;
            }
            if (owner != null && (entity == owner || MobUtil.areAllies(owner, entity))) {
                continue;
            }
            float damage = 10.0F + this.extraDamage;
            float healthBefore = entity.getHealth();
            boolean hurt;
            if (owner == null) {
                hurt = entity.hurt(this.damageSources().magic(), damage);
            } else {
                hurt = entity.hurt(this.damageSources().indirectMagic(this, owner), damage);
            }
            if (!hurt) {
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, this.slowDuration, 3));
                continue;
            }
            if (this.burning > 0) {
                entity.setSecondsOnFire(5 * this.burning);
            }
            if (this.absorb && owner instanceof Player player && player.isAlive()) {
                float dealt = healthBefore - entity.getHealth();
                if (dealt > 0.0F) {
                    player.heal(dealt);
                }
            }
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, this.slowDuration, 3));
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setTrapState(compound.getByte("TrapState"));
        this.age = compound.getInt("Age");
        this.closeAtAge = compound.getInt("CloseAtAge");
        this.extraDamage = compound.getFloat("ExtraDamage");
        this.burning = compound.getInt("Burning");
        this.absorb = compound.getBoolean("Absorb");
        this.slowDuration = compound.contains("SlowDuration") ? compound.getInt("SlowDuration") : 30;
        this.stateTick = compound.getInt("StateTick");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putByte("TrapState", this.getTrapState());
        compound.putInt("Age", this.age);
        compound.putInt("CloseAtAge", this.closeAtAge);
        compound.putFloat("ExtraDamage", this.extraDamage);
        compound.putInt("Burning", this.burning);
        compound.putBoolean("Absorb", this.absorb);
        compound.putInt("SlowDuration", this.slowDuration);
        compound.putInt("StateTick", this.stateTick);
    }

    @Override
    public boolean shouldBeSaved() {
        return true;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

}
