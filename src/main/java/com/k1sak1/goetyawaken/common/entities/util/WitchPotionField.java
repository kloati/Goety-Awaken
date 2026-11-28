package com.k1sak1.goetyawaken.common.entities.util;

import com.Polarice3.Goety.client.particles.CircleExplodeParticleOption;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.client.particles.SphereExplodeParticleOption;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.projectiles.Hellfire;
import com.Polarice3.Goety.common.entities.util.AbstractTrap;
import com.Polarice3.Goety.common.entities.util.FirePillar;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ai.towerwitch.TowerWitchBrews;
import com.k1sak1.goetyawaken.common.entities.projectiles.WitchIceSpike;
import com.k1sak1.goetyawaken.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class WitchPotionField extends AbstractTrap {

    public static final byte FIRE = 0;
    public static final byte FROST = 1;

    private static final EntityDataAccessor<Byte> DATA_SUBTYPE = SynchedEntityData.defineId(WitchPotionField.class,
            EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(WitchPotionField.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_GIANT = SynchedEntityData.defineId(WitchPotionField.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_LEVEL = SynchedEntityData.defineId(WitchPotionField.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(WitchPotionField.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_MULT = SynchedEntityData.defineId(WitchPotionField.class,
            EntityDataSerializers.FLOAT);

    public WitchPotionField(EntityType<? extends WitchPotionField> type, Level level) {
        super(type, level);
        this.setParticle(ModParticleTypes.NONE.get());
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.getEntityData().define(DATA_SUBTYPE, FIRE);
        this.getEntityData().define(DATA_RADIUS, 2.5F);
        this.getEntityData().define(DATA_GIANT, false);
        this.getEntityData().define(DATA_LEVEL, 0);
        this.getEntityData().define(DATA_COLOR, 0xFF331E);
        this.getEntityData().define(DATA_MULT, 1.0F);
    }

    public void configure(byte subType, float fieldRadius, boolean giant, int level, int color, float mult) {
        this.getEntityData().set(DATA_SUBTYPE, subType);
        this.getEntityData().set(DATA_RADIUS, fieldRadius);
        this.getEntityData().set(DATA_GIANT, giant);
        this.getEntityData().set(DATA_LEVEL, level);
        this.getEntityData().set(DATA_COLOR, color);
        this.getEntityData().set(DATA_MULT, mult);
    }

    public float damageMultiplier() {
        return this.getEntityData().get(DATA_MULT);
    }

    public byte getSubType() {
        return this.getEntityData().get(DATA_SUBTYPE);
    }

    public boolean isGiant() {
        return this.getEntityData().get(DATA_GIANT);
    }

    public int getLevel() {
        return this.getEntityData().get(DATA_LEVEL);
    }

    public int getColor() {
        return this.getEntityData().get(DATA_COLOR);
    }

    @Override
    public float radius() {
        return this.getEntityData().get(DATA_RADIUS);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        if (this.tickCount == 1) {
            this.spawnInitial(server);
        }
        if (this.tickCount % 10 == 0) {
            this.applyFieldDamage(server);
        }
        if (this.getSubType() == FIRE && (this.tickCount == 20 || this.tickCount == 60)) {
            this.spawnCenterPillar(server);
        }
        if (this.getSubType() == FROST && this.tickCount % 8 == 0) {
            this.spawnFlyingSpikes(server);
        }
        if (this.tickCount % 2 == 0) {
            this.spawnAmbientParticles(server);
        }
        if (this.tickCount >= this.getDuration()) {
            this.discard();
        }
    }

    private void spawnInitial(ServerLevel server) {
        ColorUtil color = new ColorUtil(this.getColor());
        server.sendParticles(new SphereExplodeParticleOption(color.red(), color.green(), color.blue(), this.radius(), 1),
                this.getX(), this.getY() + 0.2D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        server.sendParticles(new CircleExplodeParticleOption(color.red(), color.green(), color.blue(), this.radius(), 1),
                this.getX(), this.getY() + 0.2D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        if (this.getSubType() == FIRE) {
            this.spawnPillars(server);
            this.spawnHellfire(server);
            server.playSound(null, this.blockPosition(), ModSounds.BREW_POOL_FIRE.get(), SoundSource.HOSTILE, 1.0F,
                    1.0F);
        } else {
            this.spawnBurstSpikes(server);
            this.freezeTerrain(server);
            server.playSound(null, this.blockPosition(), ModSounds.BREW_POOL_FROST.get(), SoundSource.HOSTILE, 1.0F,
                    1.0F);
        }
    }

    private void spawnPillars(ServerLevel server) {
        int count = this.getLevel() <= 2 ? 4 : 8;
        float side = this.radius() * 2.0F;
        float perimeter = side * 4.0F;
        float extra = this.pillarDamage();
        LivingEntity owner = this.getOwner();
        for (int i = 0; i < count; i++) {
            float step = perimeter / count * (i + 0.5F);
            double[] point = perimeterPoint(step, side);
            FirePillar pillar = new FirePillar(server, this.getX() + point[0], this.getY(), this.getZ() + point[1]);
            pillar.setOwner(owner);
            int warm = 8 + i * 2;
            pillar.setDuration(100 - warm);
            pillar.setWarmUp(warm);
            pillar.setExtraDamage(extra);
            server.addFreshEntity(pillar);
        }
    }

    private double[] perimeterPoint(float distance, float side) {
        float half = side / 2.0F;
        float d = distance % (side * 4.0F);
        if (d < side) {
            return new double[] { -half + d, -half };
        }
        d -= side;
        if (d < side) {
            return new double[] { half, -half + d };
        }
        d -= side;
        if (d < side) {
            return new double[] { half - d, half };
        }
        d -= side;
        return new double[] { -half, half - d };
    }

    private float pillarDamage() {
        return 3.0F * this.multiplier() + 0.5F + 0.15F * this.getLevel() - 3.0F;
    }

    private float multiplier() {
        return this.damageMultiplier();
    }

    private void spawnHellfire(ServerLevel server) {
        Hellfire hellfire = new Hellfire(server, this.getX(), this.getY(), this.getZ(), this.getOwner());
        hellfire.lifeTicks = 100;
        server.addFreshEntity(hellfire);
    }

    private void spawnCenterPillar(ServerLevel server) {
        FirePillar pillar = new FirePillar(server, this.getX(), this.getY(), this.getZ());
        pillar.setOwner(this.getOwner());
        pillar.setDuration(24);
        pillar.setWarmUp(0);
        pillar.setExtraDamage(this.pillarDamage());
        server.addFreshEntity(pillar);
    }

    private void spawnBurstSpikes(ServerLevel server) {
        int count = 24 + 6 * this.getLevel();
        float damage = 1.5F * this.multiplier();
        for (int i = 0; i < count; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double elevation = Math.min(1.0D, 0.20D + this.random.nextDouble() * 0.85D);
            double horizontal = Math.sqrt(1.0D - elevation * elevation);
            float speed = 0.35F + this.random.nextFloat() * 0.55F;
            this.shootSpike(server, this.getX(), this.getY() + 0.2D, this.getZ(),
                    Math.cos(angle) * horizontal, elevation, Math.sin(angle) * horizontal, speed, damage);
        }
    }

    private void spawnFlyingSpikes(ServerLevel server) {
        float damage = 2.0F * this.multiplier();
        for (int i = 0; i < 2; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double dist = this.random.nextDouble() * this.radius() * 0.8D;
            double x = this.getX() + Math.cos(angle) * dist;
            double z = this.getZ() + Math.sin(angle) * dist;
            double dir = this.random.nextDouble() * Math.PI * 2.0D;
            float speed = 0.35F + this.random.nextFloat() * 0.25F;
            this.shootSpike(server, x, this.getY() + 0.2D, z, Math.cos(dir) * 0.4D, 1.0D, Math.sin(dir) * 0.4D,
                    speed, damage);
        }
    }

    private void spawnAmbientParticles(ServerLevel server) {
        float radius = this.radius();
        boolean fire = this.getSubType() == FIRE;
        for (int i = 0; i < 10; i++) {
            double dx = (this.random.nextDouble() * 2.0D - 1.0D) * radius;
            double dz = (this.random.nextDouble() * 2.0D - 1.0D) * radius;
            if (!this.inside(dx, dz, radius)) {
                continue;
            }
            double x = this.getX() + dx;
            double z = this.getZ() + dz;
            if (fire) {
                server.sendParticles(ParticleTypes.FLAME, x, this.getY() + 0.1D + this.random.nextDouble() * 0.2D, z,
                        1, 0.0D, 0.02D, 0.0D, 0.01D);
                if (this.random.nextFloat() < 0.25F) {
                    server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, this.getY() + 0.3D, z, 1, 0.0D, 0.02D,
                            0.0D, 0.0D);
                }
            } else {
                server.sendParticles(ParticleTypes.SNOWFLAKE, x, this.getY() + 0.1D + this.random.nextDouble() * 0.3D,
                        z, 1, 0.0D, 0.01D, 0.0D, 0.0D);
            }
        }
    }

    private void shootSpike(ServerLevel server, double x, double y, double z, double dx, double dy, double dz,
            float speed, float damage) {
        WitchIceSpike spike = new WitchIceSpike(ModEntityType.WITCH_ICE_SPIKE.get(), server);
        spike.setOwner(this.getOwner());
        spike.moveTo(x, y, z, 0.0F, 0.0F);
        spike.setExtraDamage(damage);
        spike.shoot(dx, dy, dz, speed, 1.0F);
        server.addFreshEntity(spike);
    }

    private void freezeTerrain(ServerLevel server) {
        int range = (int) Math.ceil(this.radius()) + 1;
        BlockPos center = this.blockPosition();
        for (int dx = -range; dx <= range; dx++) {
            for (int dz = -range; dz <= range; dz++) {
                if (dx * dx + dz * dz > range * range) {
                    continue;
                }
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    BlockState state = server.getBlockState(pos);
                    if (state.getFluidState().is(FluidTags.WATER) && state.getFluidState().isSource()) {
                        server.setBlockAndUpdate(pos, Blocks.FROSTED_ICE.defaultBlockState());
                        server.scheduleTick(pos, Blocks.FROSTED_ICE, 200 + this.random.nextInt(200));
                    }
                }
            }
        }
    }

    private void applyFieldDamage(ServerLevel server) {
        LivingEntity owner = this.getOwner();
        float radius = this.radius();
        float mult = this.multiplier();
        AABB area = new AABB(this.getX() - radius, this.getY() - 1.0D, this.getZ() - radius,
                this.getX() + radius, this.getY() + 2.5D, this.getZ() + radius);
        for (LivingEntity living : server.getEntitiesOfClass(LivingEntity.class, area)) {
            if (living == owner || (owner != null && MobUtil.areAllies(owner, living))) {
                continue;
            }
            double dx = living.getX() - this.getX();
            double dz = living.getZ() - this.getZ();
            if (!this.inside(dx, dz, radius)) {
                continue;
            }
            if (this.getSubType() == FIRE) {
                living.hurt(ModDamageSource.fireBreath(this, this.getOwner()), 3.0F * mult);
                living.setSecondsOnFire(3);
            } else {
                living.hurt(ModDamageSource.indirectFreeze(this, this.getOwner()), 2.25F * mult);
                living.addEffect(TowerWitchBrews.scaledHidden(GoetyEffects.FREEZING.get(), 40, this.getLevel()), this);
                living.addEffect(TowerWitchBrews.scaledHidden(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,
                        60, this.getLevel()), this);
            }
        }
    }

    private boolean inside(double dx, double dz, float radius) {
        if (this.getSubType() == FIRE) {
            return Math.abs(dx) <= radius && Math.abs(dz) <= radius;
        }
        double inradius = radius * 0.8660254D;
        double a = Math.abs(dx);
        double b = Math.abs(dx * 0.5D + dz * 0.8660254D);
        double c = Math.abs(-dx * 0.5D + dz * 0.8660254D);
        return Math.max(a, Math.max(b, c)) <= inradius;
    }
}
