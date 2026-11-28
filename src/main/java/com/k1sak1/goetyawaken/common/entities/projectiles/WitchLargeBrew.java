package com.k1sak1.goetyawaken.common.entities.projectiles;

import com.Polarice3.Goety.common.effects.brew.BrewEffectInstance;
import com.Polarice3.Goety.common.entities.util.BrewGas;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.k1sak1.goetyawaken.client.renderer.trail.TrailPosition;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ai.towerwitch.ITowerWitch;
import com.k1sak1.goetyawaken.common.entities.ai.towerwitch.TowerWitchBrew;
import com.k1sak1.goetyawaken.common.entities.ai.towerwitch.TowerWitchBrews;
import com.k1sak1.goetyawaken.common.entities.util.WitchPotionField;
import com.k1sak1.goetyawaken.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkHooks;

import java.util.ArrayList;
import java.util.List;

public class WitchLargeBrew extends net.minecraft.world.entity.projectile.ThrowableProjectile {

    private static final EntityDataAccessor<Byte> DATA_KIND = SynchedEntityData.defineId(WitchLargeBrew.class,
            EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> DATA_GIANT = SynchedEntityData.defineId(WitchLargeBrew.class,
            EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(WitchLargeBrew.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_MULT = SynchedEntityData.defineId(WitchLargeBrew.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_LEVEL = SynchedEntityData.defineId(WitchLargeBrew.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_SCALE = SynchedEntityData.defineId(WitchLargeBrew.class,
            EntityDataSerializers.FLOAT);

    private static final int MAX_TRAILS = 6;

    @OnlyIn(Dist.CLIENT)
    private List<TrailPosition> trailPositions;

    private final List<MobEffectInstance> bottleEffects = new ArrayList<>();
    private final List<BrewEffectInstance> bottleBrews = new ArrayList<>();
    private boolean pendingPosition;
    private double pendingX;
    private double pendingY;
    private double pendingZ;

    public WitchLargeBrew(EntityType<? extends WitchLargeBrew> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        this.getEntityData().define(DATA_KIND, TowerWitchBrew.NONE);
        this.getEntityData().define(DATA_GIANT, (byte) 0);
        this.getEntityData().define(DATA_COLOR, 0xFFFFFF);
        this.getEntityData().define(DATA_MULT, 1.0F);
        this.getEntityData().define(DATA_LEVEL, 0);
        this.getEntityData().define(DATA_SCALE, 1.0F);
    }

    public void setBrew(TowerWitchBrew brew) {
        this.getEntityData().set(DATA_KIND, brew.kind);
        this.getEntityData().set(DATA_GIANT, brew.giant);
        this.getEntityData().set(DATA_COLOR, brew.color);
        this.bottleEffects.clear();
        this.bottleEffects.addAll(brew.effects);
        this.bottleBrews.clear();
        this.bottleBrews.addAll(brew.brews);
        if (this.getOwner() instanceof ITowerWitch witch) {
            this.getEntityData().set(DATA_MULT, witch.towerWitchMultiplier());
            this.getEntityData().set(DATA_LEVEL, witch.towerWitchDifficulty());
            float scale = ITowerWitch.TOWER_WITCH_SCALE * (brew.giant != 0 ? 1.5F : 1.0F);
            this.getEntityData().set(DATA_SCALE, scale);
        }
    }

    public float getRenderScale() {
        return this.getEntityData().get(DATA_SCALE);
    }

    public byte getKind() {
        return this.getEntityData().get(DATA_KIND);
    }

    public boolean isGiant() {
        return this.getEntityData().get(DATA_GIANT) != 0;
    }

    public int getColor() {
        return this.getEntityData().get(DATA_COLOR);
    }

    @Override
    protected float getGravity() {
        return 0.03F;
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps, boolean teleport) {
        if (!this.level().isClientSide) {
            super.lerpTo(x, y, z, yRot, xRot, steps, teleport);
            return;
        }
        this.pendingX = x;
        this.pendingY = y;
        this.pendingZ = z;
        this.pendingPosition = true;
        this.setYRot(yRot);
        this.setXRot(xRot);
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide) {
            super.tick();
            return;
        }
        this.baseTick();
        if (this.pendingPosition) {
            this.pendingPosition = false;
            this.setPos(this.pendingX, this.pendingY, this.pendingZ);
        }
        this.initializeTrail();
        this.updateTrail();
        Vec3 velocity = this.getDeltaMovement();
        this.setDeltaMovement(velocity.x * 0.99D, velocity.y * 0.99D - this.getGravity(), velocity.z * 0.99D);
    }

    @OnlyIn(Dist.CLIENT)
    private List<TrailPosition> getTrailPositions() {
        if (this.trailPositions == null) {
            this.trailPositions = new ArrayList<>();
        }
        return this.trailPositions;
    }

    @OnlyIn(Dist.CLIENT)
    public List<TrailPosition> getPublicTrailPoints() {
        return this.getTrailPositions();
    }

    @OnlyIn(Dist.CLIENT)
    private void initializeTrail() {
        if (this.getTrailPositions().isEmpty()) {
            this.getTrailPositions().add(new TrailPosition(this.position(), 0));
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void updateTrail() {
        this.getTrailPositions().add(0, new TrailPosition(this.position(), 0));
        while (this.getTrailPositions().size() > MAX_TRAILS) {
            this.getTrailPositions().remove(this.getTrailPositions().size() - 1);
        }
    }

    @Override
    public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
        if (this.level().isClientSide && this.trailPositions != null) {
            this.trailPositions.clear();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        if (this.level().isClientSide) {
            return;
        }
        if (this.level() instanceof ServerLevel server) {
            Vec3 location = result.getLocation();
            this.impact(server, location);
        }
        this.discard();
    }

    private void impact(ServerLevel server, Vec3 location) {
        float mult = this.getEntityData().get(DATA_MULT);
        int level = this.getEntityData().get(DATA_LEVEL);
        boolean giant = this.isGiant();
        float damageScale = giant ? 1.5F : 1.0F;
        float radius = (giant ? 2.8F : 2.0F);
        Entity owner = this.getOwner();
        LivingEntity livingOwner = owner instanceof LivingEntity living ? living : null;
        float base = this.getKind() == TowerWitchBrew.FIRE ? 8.0F : 5.0F;
        AABB area = new AABB(location.x - radius, location.y - radius, location.z - radius,
                location.x + radius, location.y + radius, location.z + radius);
        for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, area)) {
            if (target == livingOwner || (livingOwner != null && MobUtil.areAllies(livingOwner, target))) {
                continue;
            }
            double distance = target.position().distanceTo(location);
            if (distance > radius) {
                continue;
            }
            float falloff = (float) (1.0D - 0.5D * distance / radius);
            target.hurt(ModDamageSource.magicBolt(this, owner), base * damageScale * mult * falloff);
            if (this.getKind() == TowerWitchBrew.BREW) {
                for (MobEffectInstance effect : this.bottleEffects) {
                    MobEffect type = effect.getEffect();
                    if (type.isInstantenous()) {
                        type.applyInstantenousEffect(this, owner, target, effect.getAmplifier(), falloff);
                    } else {
                        target.addEffect(new MobEffectInstance(type, (int) (effect.getDuration() * falloff),
                                effect.getAmplifier()), this);
                    }
                }
            }
            for (BrewEffectInstance instance : this.bottleBrews) {
                instance.getEffect().applyInstantenousEffect(this, owner, target, instance.getAmplifier(), falloff);
            }
        }
        if (!this.bottleBrews.isEmpty()) {
            BlockPos pos = BlockPos.containing(location);
            for (BrewEffectInstance instance : this.bottleBrews) {
                instance.getEffect().applyBlockEffect(server, pos, livingOwner, instance.getDuration(),
                        instance.getAmplifier(), 3);
            }
        }
        this.spawnPayload(server, location, mult, level, giant);
    }

    private void spawnPayload(ServerLevel server, Vec3 location, float mult, int level, boolean giant) {
        int color = this.getColor();
        float radiusScale = giant ? 1.3F : 1.0F;
        float damageScale = giant ? 1.5F : 1.0F;
        int life = (int) ((giant ? 150 : 120) * (giant ? 1.25F : 1.0F));
        switch (this.getKind()) {
            case TowerWitchBrew.POISON -> {
                WitchPotionPool pool = new WitchPotionPool(ModEntityType.WITCH_POTION_POOL.get(), server);
                pool.setPos(location.x, location.y, location.z);
                pool.setOwner(this.getOwner() instanceof LivingEntity living ? living : null);
                float start = giant ? 2.6F : 1.8F;
                float end = (giant ? 5.6F : 4.4F) * (1.0F + 0.05F * level);
                pool.initPoison(start, end, 30, life, 3.0F * mult * damageScale, color,
                        TowerWitchBrews.scaled(net.minecraft.world.effect.MobEffects.WEAKNESS, 80, level));
                pool.setPoison(new MobEffectInstance(MobEffects.POISON, TowerWitchBrews.scaledDuration(100, level),
                        TowerWitchBrews.scaledAmplifier(level), false, false, true));
                server.addFreshEntity(pool);
            }
            case TowerWitchBrew.FIRE -> {
                WitchPotionField field = new WitchPotionField(ModEntityType.WITCH_POTION_FIELD.get(), server);
                field.setPos(location.x, location.y, location.z);
                field.setOwner(this.getOwner() instanceof LivingEntity living ? living : null);
                field.setDuration(giant ? 150 : 120);
                field.configure((byte) WitchPotionField.FIRE, (giant ? 4.2F : 2.5F) * (1.0F + 0.05F * level),
                        giant, level, color, mult * damageScale);
                server.addFreshEntity(field);
            }
            case TowerWitchBrew.FROST -> {
                WitchPotionField field = new WitchPotionField(ModEntityType.WITCH_POTION_FIELD.get(), server);
                field.setPos(location.x, location.y, location.z);
                field.setOwner(this.getOwner() instanceof LivingEntity living ? living : null);
                field.setDuration(giant ? 130 : 100);
                field.configure((byte) WitchPotionField.FROST, (giant ? 4.8F : 3.0F) * (1.0F + 0.05F * level),
                        giant, level, color, mult * damageScale);
                server.addFreshEntity(field);
            }
            case TowerWitchBrew.CLOUD -> this.spawnCloud(server, location, level);
            default -> {
                WitchPotionPool pool = new WitchPotionPool(ModEntityType.WITCH_POTION_POOL.get(), server);
                pool.setPos(location.x, location.y, location.z);
                pool.setOwner(this.getOwner() instanceof LivingEntity living ? living : null);
                pool.initBrew(3.4F * radiusScale * (1.0F + 0.05F * level), life, 1.5F * mult * damageScale, color,
                        null);
                for (MobEffectInstance effect : this.bottleEffects) {
                    pool.addEffect(effect);
                }
                for (BrewEffectInstance instance : this.bottleBrews) {
                    pool.addBrewEffect(instance);
                }
                server.addFreshEntity(pool);
            }
        }
    }

    private void spawnCloud(ServerLevel server, Vec3 location, int level) {
        this.playImpactSound(server, location);
        BlockPos pos = BlockPos.containing(location);
        BrewGas gas = new BrewGas(server, pos.getX(), pos.getY(), pos.getZ());
        int duration = (int) Math.min(240, (this.isGiant() ? 150 : 120) + 60 * (level / 2));
        int area = this.isGiant() ? 9 : 7;
        LivingEntity owner = this.getOwner() instanceof LivingEntity living ? living : null;
        gas.setGas(this.bottleEffects, this.bottleBrews, duration, area, owner);
        server.addFreshEntity(gas);
        server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, location.x, location.y + 0.3D, location.z, 24, 0.8D,
                0.3D, 0.8D, 0.02D);
    }

    private void playImpactSound(ServerLevel server, Vec3 location) {
        SoundEvent sound = switch (this.getKind()) {
            case TowerWitchBrew.FIRE -> ModSounds.BREW_POOL_FIRE.get();
            case TowerWitchBrew.FROST -> ModSounds.BREW_POOL_FROST.get();
            default -> ModSounds.BREW_POOL_ACID.get();
        };
        server.playSound(null, BlockPos.containing(location), sound, SoundSource.HOSTILE, 1.0F, 1.0F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("BrewKind", this.getKind());
        tag.putByte("BrewGiant", this.getEntityData().get(DATA_GIANT));
        tag.putInt("BrewColor", this.getColor());
        tag.putFloat("BrewMult", this.getEntityData().get(DATA_MULT));
        tag.putInt("BrewLevel", this.getEntityData().get(DATA_LEVEL));
        tag.putFloat("BrewScale", this.getEntityData().get(DATA_SCALE));
        if (!this.bottleEffects.isEmpty()) {
            ListTag list = new ListTag();
            for (MobEffectInstance effect : this.bottleEffects) {
                list.add(effect.save(new CompoundTag()));
            }
            tag.put("BottleEffects", list);
        }
        if (!this.bottleBrews.isEmpty()) {
            ListTag list = new ListTag();
            for (BrewEffectInstance instance : this.bottleBrews) {
                list.add(instance.save(new CompoundTag()));
            }
            tag.put("BottleBrews", list);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.getEntityData().set(DATA_KIND, tag.getByte("BrewKind"));
        this.getEntityData().set(DATA_GIANT, tag.getByte("BrewGiant"));
        this.getEntityData().set(DATA_COLOR, tag.getInt("BrewColor"));
        this.getEntityData().set(DATA_MULT, tag.getFloat("BrewMult"));
        this.getEntityData().set(DATA_LEVEL, tag.getInt("BrewLevel"));
        this.getEntityData().set(DATA_SCALE, tag.contains("BrewScale") ? tag.getFloat("BrewScale") : 1.0F);
        if (tag.contains("BottleEffects", 9)) {
            ListTag list = tag.getList("BottleEffects", 10);
            for (int i = 0; i < list.size(); i++) {
                MobEffectInstance effect = MobEffectInstance.load(list.getCompound(i));
                if (effect != null) {
                    this.bottleEffects.add(effect);
                }
            }
        }
        if (tag.contains("BottleBrews", 9)) {
            ListTag list = tag.getList("BottleBrews", 10);
            for (int i = 0; i < list.size(); i++) {
                BrewEffectInstance instance = BrewEffectInstance.load(list.getCompound(i));
                if (instance != null) {
                    this.bottleBrews.add(instance);
                }
            }
        }
    }

    @Override
    public Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
