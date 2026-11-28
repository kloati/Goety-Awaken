package com.k1sak1.goetyawaken.common.entities.projectiles;

import com.Polarice3.Goety.client.particles.CircleExplodeParticleOption;
import com.Polarice3.Goety.client.particles.DustCloudParticleOption;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.client.particles.SphereExplodeParticleOption;
import com.Polarice3.Goety.common.entities.projectiles.ScatterBomb;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import com.Polarice3.Goety.utils.SpellExplosion;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class NewScatterBomb extends ScatterBomb {
    private static final EntityDataAccessor<Float> DATA_EXTRA_DAMAGE = SynchedEntityData.defineId(NewScatterBomb.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_EXTRA_RADIUS = SynchedEntityData.defineId(NewScatterBomb.class,
            EntityDataSerializers.FLOAT);

    public NewScatterBomb(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
    }

    public NewScatterBomb(double x, double y, double z, Level level) {
        this(entityType(), level);
        this.setPos(x, y, z);
    }

    public static EntityType<? extends NewScatterBomb> entityType() {
        return ModEntityType.NEW_SCATTER_BOMB.get();
    }

    public NewScatterBomb(LivingEntity owner, Level level) {
        this(owner.getX(), owner.getEyeY() - 0.1F, owner.getZ(), level);
        this.setOwner(owner);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_EXTRA_DAMAGE, 0.0F);
        this.entityData.define(DATA_EXTRA_RADIUS, 0.0F);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("ExtraDamage")) {
            this.setExtraDamage(compound.getFloat("ExtraDamage"));
        }
        if (compound.contains("ExtraRadius")) {
            this.setExtraRadius(compound.getFloat("ExtraRadius"));
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putFloat("ExtraDamage", this.getExtraDamage());
        compound.putFloat("ExtraRadius", this.getExtraRadius());
    }

    public float getExtraDamage() {
        return this.entityData.get(DATA_EXTRA_DAMAGE);
    }

    public void setExtraDamage(float extraDamage) {
        this.entityData.set(DATA_EXTRA_DAMAGE, extraDamage);
    }

    public float getExtraRadius() {
        return this.entityData.get(DATA_EXTRA_RADIUS);
    }

    public void setExtraRadius(float extraRadius) {
        this.entityData.set(DATA_EXTRA_RADIUS, extraRadius);
    }

    public float getExplosionRadius() {
        return 4.5F + this.getExtraRadius();
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (!this.level().isClientSide()) {
            this.playSound(SoundEvents.GENERIC_EXPLODE, 4.0F,
                    (1.0F + (this.level().random.nextFloat() - this.level().random.nextFloat()) * 0.2F) * 0.7F);
            float damage = (float) Config.scatterBombBaseDamage + this.getExtraDamage();
            if (this.getOwner() instanceof Mob mob && mob.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
                damage = (float) mob.getAttributeValue(Attributes.ATTACK_DAMAGE) / 2.0F;
            }
            float radius = this.getExplosionRadius();
            new SpellExplosion(this.level(), this, this.damageSources().explosion(this, this.getOwner()), this.getX(),
                    this.getY(), this.getZ(), radius, damage) {
                @Override
                public void explodeHurt(Entity target, DamageSource damageSource, double x, double y, double z,
                        double seen, float actualDamage) {
                    super.explodeHurt(target, damageSource, x, y, z, seen, actualDamage);
                    target.invulnerableTime = 15;
                }
            };
            if (this.level() instanceof ServerLevel serverLevel) {
                ServerParticleUtil.addParticlesAroundSelf(serverLevel, ModParticleTypes.BIG_FIRE.get(), this);
                ServerParticleUtil.addAuraParticles(serverLevel, ModParticleTypes.BIG_FIRE_GROUND.get(), this, 2.0F);
                ColorUtil colorUtil = new ColorUtil(0xffe183);
                serverLevel.sendParticles(
                        new CircleExplodeParticleOption(colorUtil.red, colorUtil.green, colorUtil.blue, radius, 1),
                        this.getX(), BlockFinder.moveDownToGround(this), this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
                serverLevel.sendParticles(
                        new SphereExplodeParticleOption(colorUtil.red, colorUtil.green, colorUtil.blue, radius, 1),
                        this.getX(), BlockFinder.moveDownToGround(this) + 0.5F, this.getZ(), 1, 0, 0, 0, 0);
                DustCloudParticleOption cloudParticleOptions = new DustCloudParticleOption(
                        new Vector3f(Vec3.fromRGB24(0x814342).toVector3f()), 1.0F);
                ServerParticleUtil.circularParticles(serverLevel, cloudParticleOptions, this.getX(),
                        this.getY() + 0.25D, this.getZ(), 0, 0.14D, 0, 1.0F);
            }
            this.discard();
        }
    }
}
