package com.k1sak1.goetyawaken.common.entities.util;

import com.Polarice3.Goety.client.particles.AoEParticleOption;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.client.particles.SphereExplodeParticleOption;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SLightningPacket;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.IProphet;
import com.k1sak1.goetyawaken.common.particle.ProphetLightningParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class AdvancedLightningTrap extends com.Polarice3.Goety.common.entities.util.AbstractTrap {

    private static final float STRIKE_HEIGHT = 36.0F;
    private static final float STRIKE_WIDTH = 6.0F;
    private static final int STRIKE_LIFETIME = 14;
    private static final float THICKNESS_BASE = 0.35F;
    private static final float THICKNESS_PER_DAMAGE = 0.055F;
    private static final float THICKNESS_MIN = 0.35F;
    private static final float THICKNESS_MAX = 2.2F;
    private static final int STRIKE_REVEAL_TICKS = ProphetLightningParticleOption.REVEAL_TICKS;
    private static final int FIELD_DURATION = 100;
    private static final float FIELD_DAMAGE_RATIO = 0.3F;
    private static final double CHAIN_RANGE = 6.0D;

    private float damage = 5.0F;
    private float blastRadius = 3.0F;
    private boolean chainMode;
    private boolean lingeringMode;

    public AdvancedLightningTrap(EntityType<?> type, Level level) {
        super(type, level);
        this.setParticle(ModParticleTypes.NONE.get());
        this.setDuration(40);
    }

    public AdvancedLightningTrap(Level level, double x, double y, double z) {
        this(ModEntityType.ADVANCED_LIGHTNING_TRAP.get(), level);
        this.setPos(x, y, z);
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    public void setBlastRadius(float blastRadius) {
        this.blastRadius = blastRadius;
    }

    public boolean isChainMode() {
        return this.chainMode;
    }

    public void setChainMode(boolean chainMode) {
        this.chainMode = chainMode;
    }

    public boolean isLingeringMode() {
        return this.lingeringMode;
    }

    public void setLingeringMode(boolean lingeringMode) {
        this.lingeringMode = lingeringMode;
    }

    @Override
    public float radius() {
        return this.blastRadius;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount == 1 && this.level() instanceof ServerLevel serverLevel) {
            ColorUtil colorUtil = new ColorUtil(this.strikeColor());
            serverLevel.sendParticles(new AoEParticleOption(this.radius(), this.radius() / this.getDuration(), 0.0F,
                    this.getDuration()), this.getX(), this.getY() + 0.1F, this.getZ(), 0, colorUtil.red(),
                    colorUtil.green(), colorUtil.blue(), 1.0F);
        }
        if (this.tickCount == Math.max(1, this.getDuration() - STRIKE_REVEAL_TICKS)
                && this.level() instanceof ServerLevel serverLevel) {
            this.spawnLightning(serverLevel);
        }
        if (this.tickCount >= this.getDuration()) {
            if (this.level() instanceof ServerLevel serverLevel) {
                this.explode(serverLevel);
            }
            this.discard();
        }
    }

    private void spawnLightning(ServerLevel serverLevel) {
        ColorUtil colorUtil = new ColorUtil(this.strikeColor());
        serverLevel.sendParticles(new ProphetLightningParticleOption(colorUtil.red(), colorUtil.green(),
                colorUtil.blue(), STRIKE_LIFETIME, STRIKE_HEIGHT, STRIKE_WIDTH, this.strikeThickness()),
                this.getX(), this.getY(), this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    private void explode(ServerLevel serverLevel) {
        List<LivingEntity> hit = this.damageEntities();
        ColorUtil colorUtil = new ColorUtil(this.strikeColor());
        serverLevel.sendParticles(new SphereExplodeParticleOption(colorUtil.red(), colorUtil.green(), colorUtil.blue(),
                this.radius(), 1), this.getX(), this.getY() + 0.5D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        for (int i = 0; i < 24; ++i) {
            double angle = serverLevel.random.nextDouble() * Math.PI * 2.0D;
            double speed = 0.2D + serverLevel.random.nextDouble() * 0.45D;
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.3D, this.getZ(), 0,
                    Math.cos(angle) * speed, 0.1D + serverLevel.random.nextDouble() * 0.35D, Math.sin(angle) * speed,
                    1.0D);
        }
        for (int i = 0; i < 20; ++i) {
            double x = this.getX() + (serverLevel.random.nextDouble() - 0.5D) * this.radius() * 1.6D;
            double y = this.getY() + 0.15D + serverLevel.random.nextDouble() * 1.8D;
            double z = this.getZ() + (serverLevel.random.nextDouble() - 0.5D) * this.radius() * 1.6D;
            serverLevel.sendParticles((SimpleParticleType) ModParticleTypes.SPELL_ELECTRIC.get(), x, y, z, 1,
                    0.0D, 0.05D, 0.0D, 0.02D);
        }
        Vec3 arcOrigin = new Vec3(this.getX(), this.getY() + 0.3D, this.getZ());
        for (int i = 0; i < 16; ++i) {
            Vec3 arcEnd = arcOrigin.add((serverLevel.random.nextDouble() - 0.5D) * this.radius() * 2.0D,
                    0.2D + serverLevel.random.nextDouble() * 1.6D,
                    (serverLevel.random.nextDouble() - 0.5D) * this.radius() * 2.0D);
            ModNetwork.sendToALL(new SLightningPacket(arcOrigin, arcEnd, colorUtil, 8));
        }
        this.playSound(ModSounds.THUNDER_STRIKE_FAST.get(), 1.0F, 1.0F);
        if (this.chainMode) {
            this.applySpasms(hit);
            this.chainFrom(hit);
        }
        if (this.lingeringMode) {
            this.spawnField(serverLevel);
        }
    }

    private List<LivingEntity> damageEntities() {
        List<LivingEntity> hit = new ArrayList<>();
        double r = this.radius();
        Vec3 center = new Vec3(this.getX(), this.getY() + 1.0D, this.getZ());
        AABB box = new AABB(center.x - r, center.y - r, center.z - r, center.x + r, center.y + r, center.z + r);
        LivingEntity owner = this.getOwner();
        for (Entity entity : this.level().getEntities(this, box, EntitySelector.NO_CREATIVE_OR_SPECTATOR)) {
            if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
                continue;
            }
            Vec3 body = living.position().add(0.0D, living.getBbHeight() * 0.5D, 0.0D);
            if (body.distanceToSqr(center) > r * r) {
                continue;
            }
            if (owner != null && (living == owner || MobUtil.areAllies(owner, living))) {
                continue;
            }
            DamageSource source = owner != null ? ModDamageSource.lightning(this, owner)
                    : this.damageSources().lightningBolt();
            if (living.hurt(source, this.damage)) {
                hit.add(living);
            }
        }
        return hit;
    }

    private void applySpasms(List<LivingEntity> targets) {
        for (LivingEntity target : targets) {
            target.addEffect(new MobEffectInstance(GoetyEffects.SPASMS.get(), MathHelper.secondsToTicks(5), 0, false,
                    false, true));
        }
    }

    private void chainFrom(List<LivingEntity> hit) {
        LivingEntity owner = this.getOwner();
        if (owner == null || hit.isEmpty()) {
            return;
        }
        LivingEntity start = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity target : hit) {
            if (!target.isAlive()) {
                continue;
            }
            double distance = target.distanceToSqr(this.getX(), this.getY(), this.getZ());
            if (distance < best) {
                best = distance;
                start = target;
            }
        }
        if (start == null) {
            return;
        }
        WandUtil.chainLightning(start, owner, new ColorUtil(this.strikeColor()), CHAIN_RANGE, this.damage * 0.5F);
    }

    private void spawnField(ServerLevel serverLevel) {
        AdvancedLightningField field = new AdvancedLightningField(serverLevel, this.getX(), this.getY(), this.getZ());
        field.setOwner(this.getOwner());
        field.configure(this.radius(), this.damage * FIELD_DAMAGE_RATIO, FIELD_DURATION, this.chainMode,
                this.strikeColor());
        serverLevel.addFreshEntity(field);
    }

    private float strikeThickness() {
        return Mth.clamp(THICKNESS_BASE + this.damage * THICKNESS_PER_DAMAGE, THICKNESS_MIN, THICKNESS_MAX);
    }

    private int strikeColor() {
        if (this.getOwner() instanceof IProphet prophet) {
            return prophet.prophetIsSecondPhase() ? 0xDC143C : 0xFFD700;
        }
        return 0xFFFFFF;
    }
}
