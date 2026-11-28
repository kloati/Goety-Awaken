package com.k1sak1.goetyawaken.common.entities.util;

import com.Polarice3.Goety.client.particles.CircleExplodeParticleOption;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.client.particles.SphereExplodeParticleOption;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SLightningPacket;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.Polarice3.Goety.init.ModSounds;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AdvancedLightningField extends com.Polarice3.Goety.common.entities.util.AbstractTrap {

    private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(AdvancedLightningField.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_DAMAGE = SynchedEntityData.defineId(AdvancedLightningField.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_CHAIN = SynchedEntityData.defineId(AdvancedLightningField.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(AdvancedLightningField.class,
            EntityDataSerializers.INT);

    private static final int DAMAGE_INTERVAL = 10;

    public AdvancedLightningField(EntityType<? extends AdvancedLightningField> type, Level level) {
        super(type, level);
        this.setParticle(ModParticleTypes.NONE.get());
    }

    public AdvancedLightningField(Level level, double x, double y, double z) {
        this(ModEntityType.ADVANCED_LIGHTNING_FIELD.get(), level);
        this.setPos(x, y, z);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.getEntityData().define(DATA_RADIUS, 3.0F);
        this.getEntityData().define(DATA_DAMAGE, 1.5F);
        this.getEntityData().define(DATA_CHAIN, false);
        this.getEntityData().define(DATA_COLOR, 0xFFFFFF);
    }

    public void configure(float fieldRadius, float fieldDamage, int duration, boolean chain, int color) {
        this.getEntityData().set(DATA_RADIUS, fieldRadius);
        this.getEntityData().set(DATA_DAMAGE, fieldDamage);
        this.getEntityData().set(DATA_CHAIN, chain);
        this.getEntityData().set(DATA_COLOR, color);
        this.setDuration(duration);
    }

    public boolean isChainField() {
        return this.getEntityData().get(DATA_CHAIN);
    }

    public int getFieldColor() {
        return this.getEntityData().get(DATA_COLOR);
    }

    @Override
    public float radius() {
        return this.getEntityData().get(DATA_RADIUS);
    }

    public float fieldDamage() {
        return this.getEntityData().get(DATA_DAMAGE);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (this.tickCount == 1) {
            this.spawnInitial(serverLevel);
        }
        if (this.tickCount % 2 == 0) {
            this.spawnAmbient(serverLevel);
        }
        if (this.tickCount % 5 == 0) {
            this.spawnArc(serverLevel);
        }
        if (this.tickCount % DAMAGE_INTERVAL == 0) {
            this.damageEntities(serverLevel);
        }
        if (this.tickCount >= this.getDuration()) {
            this.discard();
        }
    }

    private void spawnInitial(ServerLevel serverLevel) {
        ColorUtil color = new ColorUtil(this.getFieldColor());
        serverLevel.sendParticles(new SphereExplodeParticleOption(color.red(), color.green(), color.blue(),
                this.radius(), 1), this.getX(), this.getY() + 0.15D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        serverLevel.sendParticles(new CircleExplodeParticleOption(color.red(), color.green(), color.blue(),
                this.radius(), 1), this.getX(), this.getY() + 0.15D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        serverLevel.playSound(null, this.blockPosition(), ModSounds.THUNDER_STRIKE_FAST.get(), SoundSource.HOSTILE,
                0.7F, 1.3F);
    }

    private void spawnAmbient(ServerLevel serverLevel) {
        float radius = this.radius();
        for (int i = 0; i < 8; ++i) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double distance = radius * Math.sqrt(this.random.nextDouble());
            double x = this.getX() + Math.cos(angle) * distance;
            double z = this.getZ() + Math.sin(angle) * distance;
            serverLevel.sendParticles((SimpleParticleType) ModParticleTypes.SPELL_ELECTRIC.get(), x,
                    this.getY() + 0.1D + this.random.nextDouble() * 0.3D, z, 1, 0.0D, 0.02D, 0.0D, 0.0D);
        }
        int rim = 4 + this.random.nextInt(3);
        for (int i = 0; i < rim; ++i) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double x = this.getX() + Math.cos(angle) * radius;
            double z = this.getZ() + Math.sin(angle) * radius;
            serverLevel.sendParticles((SimpleParticleType) ModParticleTypes.SPELL_ELECTRIC.get(), x,
                    this.getY() + 0.05D, z, 1, 0.0D, 0.02D, 0.0D, 0.01D);
        }
    }

    private void spawnArc(ServerLevel serverLevel) {
        double angle = this.random.nextDouble() * Math.PI * 2.0D;
        double distance = this.radius() * (0.4D + this.random.nextDouble() * 0.6D);
        Vec3 from = new Vec3(this.getX(), this.getY() + 0.25D, this.getZ());
        Vec3 to = new Vec3(this.getX() + Math.cos(angle) * distance,
                this.getY() + 0.15D + this.random.nextDouble() * 0.5D, this.getZ() + Math.sin(angle) * distance);
        ModNetwork.sendToALL(new SLightningPacket(from, to, new ColorUtil(this.getFieldColor()), 4));
    }

    private void damageEntities(ServerLevel serverLevel) {
        float radius = this.radius();
        AABB area = new AABB(this.getX() - radius, this.getY() - 1.0D, this.getZ() - radius,
                this.getX() + radius, this.getY() + 2.5D, this.getZ() + radius);
        LivingEntity owner = this.getOwner();
        for (LivingEntity living : serverLevel.getEntitiesOfClass(LivingEntity.class, area)) {
            if (living == owner || (owner != null && MobUtil.areAllies(owner, living))) {
                continue;
            }
            double dx = living.getX() - this.getX();
            double dz = living.getZ() - this.getZ();
            if (dx * dx + dz * dz > radius * radius) {
                continue;
            }
            if (living.hurt(ModDamageSource.lightning(this, owner), this.fieldDamage()) && this.isChainField()) {
                living.addEffect(new MobEffectInstance(GoetyEffects.SPASMS.get(), MathHelper.secondsToTicks(5), 0,
                        false, false, true));
            }
        }
    }
}
