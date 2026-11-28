package com.k1sak1.goetyawaken.common.entities.projectiles;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.ally.illager.raider.AllyVex;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SThunderBoltPacket;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.EntityFinder;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.k1sak1.goetyawaken.common.particle.RingParticle;
import com.k1sak1.goetyawaken.common.particle.TyphoonElementParticleOption;
import com.k1sak1.goetyawaken.common.particle.TyphoonParticleOption;
import com.k1sak1.goetyawaken.utils.SeismicElement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import com.k1sak1.goetyawaken.common.particle.RingParticleData;
import com.k1sak1.goetyawaken.common.particle.RingBehavior;

public class TyphoonEntity extends Entity {

    private static final EntityDataAccessor<Integer> DATA_ELEMENT = SynchedEntityData
            .defineId(TyphoonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData
            .defineId(TyphoonEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_CALM_RADIUS = SynchedEntityData
            .defineId(TyphoonEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_LIFE = SynchedEntityData
            .defineId(TyphoonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_FLAGS = SynchedEntityData
            .defineId(TyphoonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<UUID>> OWNER_UNIQUE_ID = SynchedEntityData
            .defineId(TyphoonEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    private static final ResourceKey<DamageType> OBLIVION_GALE_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE,
            new ResourceLocation("goetyawaken", "oblivion_gale"));

    public static final double BASE_RADIUS = 24.0D;
    public static final double CALM_RATIO = 0.15D;
    public static final int BASE_LIFE = 900;
    public static final int FORM_TICKS = 40;
    public static final int BURST_LEAD = 20;
    private static final int DAMAGE_INTERVAL = 15;
    private static final int WATER_FLAG = 1;
    private static final double PULL_STRENGTH = 0.05D;
    private static final double BALANCE_GAP = 1.5D;
    private static final float EYE_HEIGHT = 8.0F;
    private static final float R_MID_RATIO = 0.5F;
    private static final float OMEGA0 = 0.20F;

    private float damagePerSecond = 2.0F;
    private float burstDamage = 4.0F;
    private boolean wildPower;
    private boolean burstDone;
    private int burningLevel;
    private int nextGustTick = 25;
    private int nextRumbleTick = 48;

    @OnlyIn(Dist.CLIENT)
    private com.k1sak1.goetyawaken.client.audio.TyphoonAmbientSound ambientSound;

    @OnlyIn(Dist.CLIENT)
    private com.k1sak1.goetyawaken.client.audio.TyphoonAmbientSound ambientSoundAux;

    public TyphoonEntity(EntityType<? extends TyphoonEntity> type, Level level) {
        super(type, level);
        this.noCulling = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_ELEMENT, SeismicElement.NONE.ordinal());
        this.entityData.define(DATA_RADIUS, (float) BASE_RADIUS);
        this.entityData.define(DATA_CALM_RADIUS, (float) (BASE_RADIUS * CALM_RATIO));
        this.entityData.define(DATA_LIFE, BASE_LIFE);
        this.entityData.define(DATA_FLAGS, 0);
        this.entityData.define(OWNER_UNIQUE_ID, Optional.empty());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        this.setElement(SeismicElement.byId(compound.getInt("Element")));
        this.setStormRadius(compound.getFloat("Radius"));
        this.setCalmRadius(compound.getFloat("CalmRadius"));
        this.setLifeTicks(compound.getInt("LifeTicks"));
        this.setWaterForm(compound.getBoolean("WaterForm"));
        this.damagePerSecond = compound.getFloat("Damage");
        this.burstDamage = compound.getFloat("BurstDamage");
        this.wildPower = compound.getBoolean("WildPower");
        this.burningLevel = compound.getInt("BurningLevel");
        this.burstDone = compound.getBoolean("BurstDone");
        if (compound.hasUUID("Owner")) {
            this.setOwnerId(compound.getUUID("Owner"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        compound.putInt("Element", this.getElement().ordinal());
        compound.putFloat("Radius", this.getStormRadius());
        compound.putFloat("CalmRadius", this.getCalmRadius());
        compound.putInt("LifeTicks", this.getLifeTicks());
        compound.putBoolean("WaterForm", this.isWaterForm());
        compound.putFloat("Damage", this.damagePerSecond);
        compound.putFloat("BurstDamage", this.burstDamage);
        compound.putBoolean("WildPower", this.wildPower);
        compound.putInt("BurningLevel", this.burningLevel);
        compound.putBoolean("BurstDone", this.burstDone);
        if (this.getOwnerId() != null) {
            compound.putUUID("Owner", this.getOwnerId());
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.clientTick();
        } else {
            this.serverTick();
        }
    }

    private void serverTick() {
        int life = this.getLifeTicks();
        if (this.tickCount >= life) {
            this.discard();
            return;
        }
        float ramp = Mth.clamp(this.tickCount / (float) FORM_TICKS, 0.0F, 1.0F);
        if (!this.burstDone && this.tickCount >= life - BURST_LEAD) {
            this.burstDone = true;
            this.doBurst();
        }
        if (!this.burstDone) {
            if (this.tickCount >= this.nextGustTick) {
                this.playGust(ramp);
                this.nextGustTick = this.tickCount + 30 + this.random.nextInt(13);
            }
            if (this.tickCount >= this.nextRumbleTick) {
                this.playRumble(ramp);
                this.nextRumbleTick = this.tickCount + 52 + this.random.nextInt(21);
            }
        }
        if (this.burstDone) {
            return;
        }
        double radius = this.getStormRadius();
        double calm = this.effectiveCalmRadius();
        if (radius <= calm) {
            return;
        }
        LivingEntity owner = this.getTrueOwner();
        AABB area = this.getBoundingBox().inflate(radius, EYE_HEIGHT, radius);
        List<Entity> entities = this.level().getEntities(this, area, e -> true);
        List<LivingEntity> damaged = new ArrayList<>();
        for (Entity entity : entities) {
            double dx = entity.getX() - this.getX();
            double dz = entity.getZ() - this.getZ();
            double horiz = Math.sqrt(dx * dx + dz * dz);
            double dy = entity.getY() - this.getY();
            if (horiz > radius || dy > EYE_HEIGHT || dy < -4.0D) {
                continue;
            }
            if (entity instanceof LivingEntity living) {
                if (this.isProtected(owner, living)) {
                    continue;
                }
                if (ramp > 0.15F) {
                    this.applyWind(living, horiz, calm, ramp);
                }
                if (this.tickCount >= FORM_TICKS && this.tickCount % DAMAGE_INTERVAL == 0 && horiz > calm
                        && MobUtil.validEntity(living)) {
                    float multiplier = 1.0F;
                    if (this.getElement() == SeismicElement.WIND) {
                        multiplier = 1.25F;
                    }
                    if (this.getElement() == SeismicElement.FROST && living.isFullyFrozen()) {
                        multiplier *= 1.5F;
                    }
                    if (this.getElement() == SeismicElement.ABYSS && living.isInWater()) {
                        multiplier *= 1.2F;
                    }
                    boolean hit = living.hurt(this.windDamage(owner), this.damagePerSecond * multiplier);
                    if (this.getElement() == SeismicElement.WILD) {
                        living.hurt(ModDamageSource.swarm(this, owner), this.damagePerSecond * 0.2F);
                    }
                    if (hit) {
                        damaged.add(living);
                        this.applyElementEffect(living, owner);
                    }
                }
            } else if (ramp > 0.3F) {
                if (entity instanceof ItemEntity item) {
                    this.applyItemWind(item, horiz, calm, ramp);
                } else if (entity instanceof ExperienceOrb orb) {
                    this.applyOrbPull(orb, horiz, ramp);
                } else if (entity instanceof Projectile projectile && !this.isAllyProjectile(projectile, owner)) {
                    this.applyProjectileWind(projectile, horiz, calm, ramp);
                }
            }
        }
        if (this.getElement() == SeismicElement.NECRO && !damaged.isEmpty() && owner != null && owner.isAlive()) {
            owner.heal(Math.min(0.25F * damaged.size(), 1.0F));
        }
        if (this.tickCount >= FORM_TICKS && this.tickCount % 10 == 0) {
            this.applyEyeBlessing(owner, calm);
            this.decayBeneficialEffects(owner, radius, calm);
        }
        if (this.tickCount >= FORM_TICKS && this.getElement() == SeismicElement.STORM && this.tickCount % 40 == 0) {
            this.stormStrikes(owner, radius, calm);
        }
        if (this.tickCount >= FORM_TICKS && this.getElement() == SeismicElement.ILL && this.tickCount % 80 == 0) {
            this.summonIllusionVexes(owner, calm);
        }
    }

    private double swirlDirection() {
        return this.getId() % 2 == 0 ? 1.0D : -1.0D;
    }

    private DamageSource windDamage(@Nullable LivingEntity owner) {
        if (owner != null) {
            return ModDamageSource.getIndirectEntityDamageSource(this.level(), OBLIVION_GALE_DAMAGE, this, owner);
        }
        return ModDamageSource.getDamageSource(this.level(), OBLIVION_GALE_DAMAGE);
    }

    private void applyWind(LivingEntity living, double horiz, double calm, float ramp) {
        if (horiz <= calm) {
            return;
        }
        if (living.getType().is(ModTags.EntityTypes.UNBLOWABLE_ENTITIES)) {
            return;
        }
        double nx = (living.getX() - this.getX()) / horiz;
        double nz = (living.getZ() - this.getZ()) / horiz;
        double tx = -nz;
        double tz = nx;
        float resist = (float) Mth.clamp(1.0D - living.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0.0D, 1.0D);
        if (living.isInWater()) {
            resist *= 0.5F;
        }
        if (living.isFullyFrozen()) {
            resist *= 0.6F;
        }
        if (living.isOnFire()) {
            resist *= 1.25F;
        }
        if (resist <= 0.0F) {
            return;
        }
        double out = (horiz > calm + BALANCE_GAP) ? -1.0D : 0.75D;
        double tangentFactor = (this.getElement() == SeismicElement.WIND) ? 1.2D : 1.0D;
        double direction = this.swirlDirection();
        double strength = PULL_STRENGTH * ramp;
        double pushX = tx * strength * Math.PI * tangentFactor * direction + nx * out * strength;
        double pushZ = tz * strength * Math.PI * tangentFactor * direction + nz * out * strength;
        Vec3 motion = living.getDeltaMovement();
        double vy;
        double liftTop = this.getY()
                + (this.getElement() == SeismicElement.WIND ? EYE_HEIGHT * 1.6D : EYE_HEIGHT);
        if (this.isWaterForm() && living.isInWater()) {
            vy = Math.min(motion.y * 0.4D, 0.0D) - 0.04D * ramp;
        } else if (living.getY() < liftTop) {
            double lift = 0.04D * ramp * (this.getElement() == SeismicElement.WIND ? 1.15D : 1.0D);
            vy = Mth.clamp(Math.max(motion.y * 0.5D, lift), -0.5D, 0.15D);
        } else {
            vy = Math.min(motion.y, 0.0D);
        }
        living.setDeltaMovement(motion.x + pushX * resist, vy, motion.z + pushZ * resist);
        living.hasImpulse = true;
        if (living instanceof Player player) {
            player.hurtMarked = true;
        }
    }

    private void applyItemWind(ItemEntity item, double horiz, double calm, float ramp) {
        if (horiz <= calm) {
            return;
        }
        double nx = (item.getX() - this.getX()) / horiz;
        double nz = (item.getZ() - this.getZ()) / horiz;
        double out = (horiz > calm + BALANCE_GAP) ? -1.0D : 0.6D;
        double direction = this.swirlDirection();
        double strength = 0.03D * ramp;
        Vec3 motion = item.getDeltaMovement();
        item.setDeltaMovement(motion.x + (-nz * strength * Math.PI * direction + nx * out * strength),
                Math.min(motion.y, 0.06D),
                motion.z + (nx * strength * Math.PI * direction + nz * out * strength));
        item.hasImpulse = true;
    }

    private void applyOrbPull(ExperienceOrb orb, double horiz, float ramp) {
        if (horiz <= 0.5D) {
            return;
        }
        double nx = (orb.getX() - this.getX()) / horiz;
        double nz = (orb.getZ() - this.getZ()) / horiz;
        double pull = 0.05D * ramp;
        Vec3 motion = orb.getDeltaMovement();
        orb.setDeltaMovement(motion.x - nx * pull, motion.y, motion.z - nz * pull);
        orb.hasImpulse = true;
    }

    private void applyProjectileWind(Projectile projectile, double horiz, double calm, float ramp) {
        if (horiz <= calm) {
            return;
        }
        double nx = (projectile.getX() - this.getX()) / horiz;
        double nz = (projectile.getZ() - this.getZ()) / horiz;
        double direction = this.swirlDirection();
        projectile.setDeltaMovement(projectile.getDeltaMovement().scale(0.7D)
                .add(-nz * 0.10D * ramp * direction, 0.0D, nx * 0.10D * ramp * direction));
        projectile.hasImpulse = true;
    }

    private boolean isAllyProjectile(Projectile projectile, @Nullable LivingEntity owner) {
        if (owner == null) {
            return false;
        }
        Entity projOwner = projectile.getOwner();
        return projOwner != null && (projOwner == owner || MobUtil.areAllies(owner, projOwner));
    }

    private boolean isProtected(@Nullable LivingEntity owner, LivingEntity living) {
        if (owner == null) {
            return false;
        }
        if (living == owner || MobUtil.areAllies(owner, living)) {
            return true;
        }
        return living instanceof OwnableEntity ownable && owner.getUUID().equals(ownable.getOwnerUUID());
    }

    private float[] ribbonColor(float red, float green, float blue) {
        if (this.getElement() == SeismicElement.ABYSS) {
            return new float[] { 0.32F, 0.78F, 1.0F };
        }
        if (this.isWaterForm()) {
            return new float[] { Mth.lerp(0.6F, red, 0.32F), Mth.lerp(0.6F, green, 0.78F),
                    Mth.lerp(0.6F, blue, 1.0F) };
        }
        return new float[] { red, green, blue };
    }

    private static MobEffectInstance quiet(MobEffect effect, int duration) {
        return new MobEffectInstance(effect, duration, 0, true, false, true);
    }

    private void applyElementEffect(LivingEntity target, @Nullable LivingEntity owner) {
        int duration = this.wildPower ? 90 : 60;
        switch (this.getElement()) {
            case STORM -> target.addEffect(quiet(GoetyEffects.STORMS_WRATH.get(), duration));
            case FROST -> {
                target.addEffect(quiet(GoetyEffects.FREEZING.get(), duration));
                target.setTicksFrozen(Math.min(target.getTicksFrozen() + 40, 600));
            }
            case NETHER -> {
                target.setSecondsOnFire((this.wildPower ? 5 : 3) + this.burningLevel * 2);
                target.addEffect(quiet(GoetyEffects.FLAMMABLE.get(), duration));
            }
            case ABYSS -> {
                target.clearFire();
                target.setAirSupply(target.getAirSupply() - 60);
                target.addEffect(quiet(MobEffects.MOVEMENT_SLOWDOWN, duration));
            }
            case NECRO -> {
                target.addEffect(quiet(MobEffects.WITHER, duration));
                target.addEffect(quiet(GoetyEffects.CURSED.get(), duration));
            }
            case WILD -> target.addEffect(quiet(this.wildPower ? GoetyEffects.ACID_VENOM.get()
                    : MobEffects.POISON, duration));
            case VOID -> {
                target.addEffect(quiet(GoetyEffects.ENDER_FLUX.get(), duration));
                if (this.random.nextFloat() < 0.08F) {
                    this.teleportInRing(target);
                }
            }
            case ILL -> target.addEffect(quiet(MobEffects.DARKNESS, duration));
            default -> {
            }
        }
    }

    private void teleportInRing(LivingEntity target) {
        double calm = this.effectiveCalmRadius();
        double radius = this.getStormRadius();
        double angle = this.random.nextDouble() * Math.PI * 2.0D;
        double r = calm + 1.5D + this.random.nextDouble() * Math.max(1.0D, radius - calm - 2.5D);
        target.teleportTo(this.getX() + Math.cos(angle) * r, target.getY(), this.getZ() + Math.sin(angle) * r);
    }

    private void applyEyeBlessing(@Nullable LivingEntity owner, double calm) {
        if (owner == null) {
            return;
        }
        AABB area = this.getBoundingBox().inflate(calm, EYE_HEIGHT, calm);
        for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class, area)) {
            double dx = living.getX() - this.getX();
            double dz = living.getZ() - this.getZ();
            if (dx * dx + dz * dz > calm * calm) {
                continue;
            }
            if (this.isProtected(owner, living)) {
                living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, true, true));
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 0, true, true));
                living.addEffect(new MobEffectInstance(GoetyEffects.SWIRLING.get(), 40, 0, true, true));
            } else if (MobUtil.validEntity(living)) {
                living.addEffect(quiet(GoetyEffects.FLIMSY.get(), 40));
            }
        }
    }

    private void decayBeneficialEffects(@Nullable LivingEntity owner, double radius, double calm) {
        AABB area = this.getBoundingBox().inflate(radius, EYE_HEIGHT, radius);
        for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class, area)) {
            if (this.isProtected(owner, living)) {
                continue;
            }
            if (!MobUtil.validEntity(living)) {
                continue;
            }
            double dx = living.getX() - this.getX();
            double dz = living.getZ() - this.getZ();
            double horiz = Math.sqrt(dx * dx + dz * dz);
            if (horiz < calm || horiz > radius) {
                continue;
            }
            Map<MobEffect, MobEffectInstance> activeEffects = living.getActiveEffectsMap();
            for (MobEffectInstance instance : new ArrayList<>(living.getActiveEffects())) {
                if (!instance.getEffect().isBeneficial() || instance.getDuration() <= 0) {
                    continue;
                }
                int reduced = instance.getDuration() - 30;
                MobEffect effect = instance.getEffect();
                if (reduced <= 0) {
                    living.removeEffect(effect);
                } else {
                    activeEffects.put(effect, new MobEffectInstance(effect, reduced, instance.getAmplifier(),
                            instance.isAmbient(), instance.isVisible(), instance.showIcon()));
                }
            }
        }
    }

    private void stormStrikes(@Nullable LivingEntity owner, double radius, double calm) {
        AABB area = this.getBoundingBox().inflate(radius, EYE_HEIGHT, radius);
        List<LivingEntity> targets = new ArrayList<>();
        for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class, area)) {
            if (this.isProtected(owner, living)) {
                continue;
            }
            if (!MobUtil.validEntity(living)) {
                continue;
            }
            double dx = living.getX() - this.getX();
            double dz = living.getZ() - this.getZ();
            double horiz = Math.sqrt(dx * dx + dz * dz);
            if (horiz < calm || horiz > radius) {
                continue;
            }
            targets.add(living);
        }
        if (targets.isEmpty()) {
            return;
        }
        int count = Math.min(2, targets.size());
        Vec3 from = new Vec3(this.getX(), this.getY() + 12.0D, this.getZ());
        for (int i = 0; i < count; i++) {
            LivingEntity target = targets.get(this.random.nextInt(targets.size()));
            Vec3 to = new Vec3(target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ());
            ModNetwork.sendToALL(new SThunderBoltPacket(from, to, new ColorUtil(0xC8BDFD), 10));
            target.hurt(ModDamageSource.indirectShock(this, owner), this.damagePerSecond * 0.6F);
            target.addEffect(quiet(GoetyEffects.SPASMS.get(), 40));
        }
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                com.Polarice3.Goety.init.ModSounds.THUNDERBOLT.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private void summonIllusionVexes(@Nullable LivingEntity owner, double calm) {
        if (owner == null || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        int count = 1 + this.random.nextInt(2);
        for (int i = 0; i < count; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double r = calm + 1.0D + this.random.nextDouble() * 3.0D;
            BlockPos pos = BlockPos.containing(this.getX() + Math.cos(angle) * r, this.getY() + 1.0D,
                    this.getZ() + Math.sin(angle) * r);
            AllyVex vex = new AllyVex(com.Polarice3.Goety.common.entities.ModEntityType.VEX_SERVANT.get(),
                    serverLevel);
            vex.setTrueOwner(owner);
            vex.moveTo(pos, 0.0F, 0.0F);
            vex.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null,
                    null);
            vex.setBoundOrigin(pos);
            vex.setLimitedLife(160);
            serverLevel.addFreshEntity(vex);
        }
        serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.EVOKER_CAST_SPELL,
                SoundSource.PLAYERS, 0.8F, 1.0F);
    }

    private void doBurst() {
        double calm = this.effectiveCalmRadius();
        double radius = this.getStormRadius() + 3.0D;
        LivingEntity owner = this.getTrueOwner();
        AABB area = this.getBoundingBox().inflate(radius, EYE_HEIGHT + 2.0D, radius);
        for (Entity entity : this.level().getEntities(this, area, e -> true)) {
            double dx = entity.getX() - this.getX();
            double dz = entity.getZ() - this.getZ();
            double horiz = Math.sqrt(dx * dx + dz * dz);
            if (horiz <= calm || horiz > radius || horiz < 0.05D) {
                continue;
            }
            double nx = dx / horiz;
            double nz = dz / horiz;
            if (entity instanceof LivingEntity living) {
                if (this.isProtected(owner, living)) {
                    continue;
                }
                if (!MobUtil.validEntity(living)) {
                    continue;
                }
                if (living.hurt(this.windDamage(owner), this.burstDamage)) {
                    this.applyElementEffect(living, owner);
                }
                float resist = (float) Mth.clamp(1.0D - living.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE),
                        0.0D, 1.0D);
                living.setDeltaMovement(living.getDeltaMovement().add(nx * 1.2D * resist, 0.35D * resist,
                        nz * 1.2D * resist));
                living.hasImpulse = true;
                if (living instanceof Player player) {
                    player.hurtMarked = true;
                }
            } else if (entity instanceof Projectile projectile && !this.isAllyProjectile(projectile, owner)) {
                projectile.setDeltaMovement(projectile.getDeltaMovement().add(nx * 1.2D, 0.3D, nz * 1.2D));
                projectile.hasImpulse = true;
            }
        }
        if (this.getElement() != SeismicElement.NETHER) {
            this.extinguishFires(this.getStormRadius() + 3.0D);
        }

    }

    private void extinguishFires(double radius) {
        int r = (int) Math.ceil(radius);
        BlockPos center = this.blockPosition();
        for (int dx = -r; dx <= r; dx += 2) {
            for (int dz = -r; dz <= r; dz += 2) {
                if (dx * dx + dz * dz > radius * radius) {
                    continue;
                }
                for (int dy = -1; dy <= 3; dy++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    BlockState state = this.level().getBlockState(pos);
                    if (state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE)) {
                        this.level().removeBlock(pos, false);
                    }
                }
            }
        }
        AABB area = this.getBoundingBox().inflate(radius, EYE_HEIGHT, radius);
        for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class, area)) {
            living.clearFire();
        }
    }

    private void playGust(float ramp) {
        double angle = this.random.nextDouble() * Math.PI * 2.0D;
        double edge = this.getStormRadius() * (0.75D + this.random.nextDouble() * 0.35D);
        double x = this.getX() + Math.cos(angle) * edge;
        double z = this.getZ() + Math.sin(angle) * edge;
        float volume = 1.5F + ramp;
        float pitch = 0.72F + this.random.nextFloat() * 0.28F;
    }

    private void playRumble(float ramp) {
        float volume = 2.0F + 1.2F * ramp;
        float pitch = 0.50F + this.random.nextFloat() * 0.12F;
        this.level().playSound(null, this.getX(), this.getY() + 1.0D, this.getZ(),
                com.Polarice3.Goety.init.ModSounds.SQUALL_GOLEM_WIND_SLOW.get(), SoundSource.PLAYERS, volume, pitch);
    }

    @OnlyIn(Dist.CLIENT)
    private void manageAmbientSound() {
        if (this.tickCount < 2) {
            return;
        }
        if (this.tickCount < this.getLifeTicks() + 40) {
            this.ambientSound = this.ensureAmbientSound(this.ambientSound,
                    com.Polarice3.Goety.init.ModSounds.FLIGHT.get(), 1.0F, 1.0F);
            this.ambientSoundAux = this.ensureAmbientSound(this.ambientSoundAux,
                    this.getElement() == SeismicElement.FROST
                            ? com.Polarice3.Goety.init.ModSounds.ICE_STORM_LOOP.get()
                            : com.Polarice3.Goety.init.ModSounds.WHIRLWIND.get(),
                    0.45F, 0.92F);
        }
    }

    @OnlyIn(Dist.CLIENT)
    private com.k1sak1.goetyawaken.client.audio.TyphoonAmbientSound ensureAmbientSound(
            com.k1sak1.goetyawaken.client.audio.TyphoonAmbientSound current, net.minecraft.sounds.SoundEvent event,
            float layerScale, float pitchScale) {
        if (current != null && !current.isStopped()
                && net.minecraft.client.Minecraft.getInstance().getSoundManager().isActive(current)) {
            return current;
        }
        com.k1sak1.goetyawaken.client.audio.TyphoonAmbientSound sound = new com.k1sak1.goetyawaken.client.audio.TyphoonAmbientSound(
                this, event, layerScale, pitchScale);
        net.minecraft.client.Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
        return sound;
    }

    private void clientTick() {
        this.manageAmbientSound();
        int life = this.getLifeTicks();
        int age = this.tickCount;
        if (age >= life) {
            return;
        }
        SeismicElement element = this.getElement();
        float red = element.red();
        float green = element.green();
        float blue = element.blue();
        float radius = this.getStormRadius();
        float calm = (float) this.effectiveCalmRadius();
        float rMid = radius * R_MID_RATIO;
        int sign = this.getId() % 2 == 0 ? 1 : -1;
        float ramp = Mth.clamp(age / (float) FORM_TICKS, 0.0F, 1.0F);
        float fade = Mth.clamp((life - age) / (float) BURST_LEAD, 0.0F, 1.0F);
        double cx = this.getX();
        double cy = this.getY();
        double cz = this.getZ();
        if (age < FORM_TICKS && age % 2 == 0) {
            this.spawnEnvironmentAbsorb(cx, cy, cz, radius, ramp);
        }
        if (age == life - BURST_LEAD) {
            this.clientBurst(red, green, blue, radius, calm, cx, cy, cz);
        }
        if (age >= 6 && ramp > 0.03F) {
            float activity = ramp * (age > life - BURST_LEAD ? fade : 1.0F);
            float density = Math.max(1.0F, radius * radius / 64.0F) * activity;
            if (age % 2 == 0) {
                this.spawnRibbon(false, red, green, blue, radius, calm, sign, cx, cy, cz);
            }
            int elements = Mth.ceil(density * 5.0F);
            for (int i = 0; i < elements; i++) {
                this.spawnElementParticle(radius, calm, sign, cx, cy, cz);
            }
            int bulk = Mth.ceil(density * 5.0F);
            for (int i = 0; i < bulk; i++) {
                this.spawnBulkSprite(radius, calm, rMid, sign, cx, cy, cz);
            }
            int arms = Mth.ceil(density * 8.0F);
            for (int i = 0; i < arms; i++) {
                this.spawnArmStream(radius, calm, sign, cx, cy, cz);
            }
            if (age % 10 == 0) {
                this.spawnConvergingRibbon((age / 10) % 3, red, green, blue, radius, calm, sign, cx, cy, cz);
            }
        }
        if (age % 8 == 0 && age < life - 30) {
            this.spawnEyeMote(red, green, blue, calm, sign, cx, cy, cz);
        }
    }

    private float[] orbitFor(double r0, double y0, double cy, float rMid, int sign) {
        double height = y0 - cy;
        double radiusSpeed;
        double riseSpeed;
        double omegaFactor;
        if (height < 1.0D) {
            radiusSpeed = -(0.05D + this.random.nextDouble() * 0.06D);
            riseSpeed = 0.06D + this.random.nextDouble() * 0.05D;
            omegaFactor = 0.7D;
        } else if (height < 12.0D) {
            radiusSpeed = Mth.clamp((rMid - r0) * 0.004D, -0.04D, 0.04D);
            riseSpeed = 0.16D + this.random.nextDouble() * 0.10D;
            omegaFactor = 1.0D;
        } else {
            radiusSpeed = 0.05D + this.random.nextDouble() * 0.06D;
            riseSpeed = 0.03D + this.random.nextDouble() * 0.03D;
            omegaFactor = 1.0D;
        }
        if (this.random.nextDouble() < 0.3D) {
            riseSpeed = -(0.02D + this.random.nextDouble() * 0.04D);
        }
        double omega = OMEGA0 * (r0 <= rMid ? 1.0D : (rMid * rMid) / (r0 * r0));
        float yawSpeed = (float) (omega * (0.85D + this.random.nextDouble() * 0.3D) * omegaFactor * sign);
        return new float[] { yawSpeed, (float) radiusSpeed, (float) riseSpeed };
    }

    private static final double ARM_OMEGA = 0.035D;
    private static final double ARM_PITCH = 0.35D;
    private static final double ELEMENT_OMEGA = 0.155D;

    private double bandPhase() {
        return this.tickCount * ARM_OMEGA;
    }

    private double railAngle(int armIndex, double r0, float radius, int sign) {
        return this.bandPhase() + armIndex * (Math.PI * 2.0D / 3.0D)
                + sign * Math.log(radius / Math.max(r0, 0.5D)) / ARM_PITCH
                + (this.random.nextDouble() - 0.5D) * 0.16D;
    }

    private float[] railOrbit(double r0, int sign) {
        float yawSpeed = (float) (ARM_OMEGA * sign);
        float radiusSpeed = (float) (-ARM_PITCH * r0 * ARM_OMEGA);
        return new float[] { yawSpeed, radiusSpeed };
    }

    private float[] elementOrbit(double r0, int sign) {
        float yawSpeed = (float) (ELEMENT_OMEGA * (0.9D + this.random.nextDouble() * 0.2D) * sign);
        float radiusSpeed = (float) (-ARM_PITCH * r0 * ARM_OMEGA);
        return new float[] { yawSpeed, radiusSpeed };
    }

    private double swirlSpawnAngle() {
        if (this.random.nextFloat() < 0.65F) {
            double base = this.bandPhase() + this.random.nextInt(3) * (Math.PI * 2.0D / 3.0D);
            return base + (this.random.nextDouble() - 0.5D) * 0.9D;
        }
        return this.random.nextDouble() * Math.PI * 2.0D;
    }

    private void spawnConvergingRibbon(int armIndex, float red, float green, float blue, float radius, float calm,
            int sign, double cx, double cy, double cz) {
        float[] ribbon = this.ribbonColor(red, green, blue);
        int life = 90 + this.random.nextInt(40);
        int sample = Math.min(62, life - 10);
        double startRadius = radius * (1.30D + this.random.nextDouble() * 0.30D);
        double endRadius = calm + 1.0D + this.random.nextDouble() * 2.0D;
        double radiusSpeed = -(startRadius - endRadius) / life;
        double sweep = 4.5D + this.random.nextDouble() * 2.0D;
        float yawSpeed = (float) (sweep / life * sign);
        double angle = this.bandPhase() + armIndex * (Math.PI * 2.0D / 3.0D)
                + (this.random.nextDouble() - 0.5D) * 0.15D;
        double y0 = cy + 0.5D + this.random.nextDouble() * 1.2D;
        float riseSpeed = 0.005F + this.random.nextFloat() * 0.015F;
        float trailHeight = 1.5F + this.random.nextFloat() * 0.9F;
        double spawnX = cx + Math.cos(angle) * startRadius;
        double spawnZ = cz + Math.sin(angle) * startRadius;
        this.level().addAlwaysVisibleParticle(new TyphoonParticleOption(ribbon[0], ribbon[1], ribbon[2], sample,
                trailHeight, life, (float) (cx - spawnX), (float) (cz - spawnZ), (float) angle,
                (float) startRadius, yawSpeed, (float) radiusSpeed, riseSpeed), spawnX, y0, spawnZ, 0.0D, 0.0D,
                0.0D);
    }

    private void spawnArmStream(float radius, float calm, int sign, double cx, double cy, double cz) {
        int armIndex = this.random.nextInt(3);
        double rim = radius * (1.02D + this.random.nextDouble() * 0.35D);
        double inner = calm + 1.0D;
        double r0 = inner + (rim - inner) * Math.sqrt(this.random.nextDouble());
        double angle = this.railAngle(armIndex, r0, radius, sign);
        float[] rail = this.railOrbit(r0, sign);
        double y0 = cy + 0.3D + this.random.nextDouble() * this.random.nextDouble() * 8.0D;
        float riseSpeed = 0.01F + this.random.nextFloat() * 0.03F;
        int life = 28 + this.random.nextInt(14);
        double spawnX = cx + Math.cos(angle) * r0;
        double spawnZ = cz + Math.sin(angle) * r0;
        ParticleOptions innerParticle = this.random.nextFloat() < 0.3F ? this.pickElementParticle()
                : ParticleTypes.CLOUD;
        this.level().addAlwaysVisibleParticle(new TyphoonElementParticleOption(innerParticle, (float) (cx - spawnX),
                (float) (cz - spawnZ), (float) angle, (float) r0, rail[0], rail[1], riseSpeed, life),
                spawnX, y0, spawnZ, 0.0D, 0.0D, 0.0D);
    }

    private void spawnRibbon(boolean micro, float red, float green, float blue, float radius, float calm, int sign,
            double cx, double cy, double cz) {
        int armIndex = this.random.nextInt(3);
        double rim = radius * (1.0D + this.random.nextDouble() * 0.15D);
        double inner = calm + 0.5D;
        double r0 = inner + (rim - inner) * Math.sqrt(this.random.nextDouble());
        double angle = this.railAngle(armIndex, r0, radius, sign);
        float[] rail = this.railOrbit(r0, sign);
        double y0 = cy + 0.2D + this.random.nextDouble() * this.random.nextDouble() * 12.0D;
        float riseSpeed = 0.01F + this.random.nextFloat() * 0.04F;
        float[] ribbon = this.ribbonColor(red, green, blue);
        float cr = ribbon[0];
        float cg = ribbon[1];
        float cb = ribbon[2];
        int life;
        int sample;
        float trailHeight;
        if (micro) {
            life = 14 + this.random.nextInt(8);
            sample = 2 + this.random.nextInt(2);
            trailHeight = 0.45F;
            riseSpeed = 0.03F;
            cr = Mth.lerp(0.25F, cr, 1.0F);
            cg = Mth.lerp(0.25F, cg, 1.0F);
            cb = Mth.lerp(0.25F, cb, 1.0F);
        } else {
            life = 30 + this.random.nextInt(20);
            sample = 10 + this.random.nextInt(6);
            trailHeight = 0.8F + this.random.nextFloat() * 0.7F;
        }
        double spawnX = cx + Math.cos(angle) * r0;
        double spawnZ = cz + Math.sin(angle) * r0;
        this.level().addAlwaysVisibleParticle(new TyphoonParticleOption(cr, cg, cb, sample, trailHeight, life,
                (float) (cx - spawnX), (float) (cz - spawnZ), (float) angle, (float) r0, rail[0], rail[1],
                riseSpeed), spawnX, y0, spawnZ, 0.0D, 0.0D, 0.0D);
    }

    private void spawnElementParticle(float radius, float calm, int sign, double cx, double cy, double cz) {
        int armIndex = this.random.nextInt(3);
        double rim = radius * (1.0D + this.random.nextDouble() * 0.12D);
        double inner = calm + 0.8D;
        double r0 = inner + (rim - inner) * Math.sqrt(this.random.nextDouble());
        double angle = this.railAngle(armIndex, r0, radius, sign);
        float[] orbit = this.elementOrbit(r0, sign);
        double y0 = cy + 0.3D + this.random.nextDouble() * this.random.nextDouble() * 10.0D;
        float riseSpeed = 0.02F + this.random.nextFloat() * 0.04F;
        int life = 22 + this.random.nextInt(14);
        double spawnX = cx + Math.cos(angle) * r0;
        double spawnZ = cz + Math.sin(angle) * r0;
        this.level().addAlwaysVisibleParticle(new TyphoonElementParticleOption(this.pickElementParticle(),
                (float) (cx - spawnX), (float) (cz - spawnZ), (float) angle, (float) r0, orbit[0], orbit[1],
                riseSpeed, life), spawnX, y0, spawnZ, 0.0D, 0.0D, 0.0D);
    }

    private void spawnBulkSprite(float radius, float calm, float rMid, int sign, double cx, double cy,
            double cz) {
        double angle = this.swirlSpawnAngle();
        double r0 = calm + 0.5D + (radius - calm - 0.5D) * (0.15D + 0.85D * Math.sqrt(this.random.nextDouble()));
        double y0 = cy + 0.3D + this.random.nextDouble() * this.random.nextDouble() * 12.0D;
        float[] orbit = this.orbitFor(r0, y0, cy, rMid, sign);
        int life = 16 + this.random.nextInt(12);
        double spawnX = cx + Math.cos(angle) * r0;
        double spawnZ = cz + Math.sin(angle) * r0;
        this.level().addAlwaysVisibleParticle(new TyphoonElementParticleOption(ParticleTypes.CLOUD,
                (float) (cx - spawnX), (float) (cz - spawnZ), (float) angle, (float) r0, orbit[0], orbit[1],
                orbit[2], life), spawnX, y0, spawnZ, 0.0D, 0.0D, 0.0D);
    }

    private void spawnEyeMote(float red, float green, float blue, float calm, int sign, double cx, double cy,
            double cz) {
        double angle = this.random.nextDouble() * Math.PI * 2.0D;
        double r0 = this.random.nextDouble() * calm * 0.8D;
        double y0 = cy + 0.3D;
        float yawSpeed = (float) ((0.2D + this.random.nextDouble() * 0.2D) * sign);
        float riseSpeed = 0.02F + this.random.nextFloat() * 0.03F;
        int life = 50 + this.random.nextInt(20);
        float cr = Mth.lerp(0.7F, red, 1.0F);
        float cg = Mth.lerp(0.7F, green, 1.0F);
        float cb = Mth.lerp(0.7F, blue, 1.0F);
        double spawnX = cx + Math.cos(angle) * r0;
        double spawnZ = cz + Math.sin(angle) * r0;
        this.level().addAlwaysVisibleParticle(new TyphoonParticleOption(cr, cg, cb, 3, 0.3F, life,
                (float) (cx - spawnX), (float) (cz - spawnZ), (float) angle, (float) r0, yawSpeed, 0.005F,
                riseSpeed), spawnX, y0, spawnZ, 0.0D, 0.0D, 0.0D);
    }

    private void spawnEnvironmentAbsorb(double cx, double cy, double cz, float radius, float ramp) {
        double angle = this.random.nextDouble() * Math.PI * 2.0D;
        double ringRadius = radius * (1.0D - ramp * 0.75D) + 2.0D;
        double sx = cx + Math.cos(angle) * ringRadius;
        double sz = cz + Math.sin(angle) * ringRadius;
        double sy = cy + 1.0D + this.random.nextDouble();
        BlockState state = this.level().getBlockState(BlockPos.containing(cx, cy - 0.5D, cz)
                .offset((int) Math.cos(angle) * (int) ringRadius, 0, (int) Math.sin(angle) * (int) ringRadius));
        if (!state.isAir()) {
            this.level().addAlwaysVisibleParticle(new BlockParticleOption(ParticleTypes.BLOCK, state), sx, sy, sz,
                    (cx - sx) * 0.04D, 0.02D, (cz - sz) * 0.04D);
        }
    }

    private void clientBurst(float red, float green, float blue, float radius, float calm, double cx, double cy,
            double cz) {
        this.level().addAlwaysVisibleParticle(new RingParticleData(0.0F, (float) Math.PI / 2.0F, 30, red,
                green, blue, 0.5F, radius * 20.0F, false, RingBehavior.GROW), cx, cy + 0.1D, cz,
                0.0D, 0.0D, 0.0D);
        for (int i = 0; i < 140; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double speed = 0.5D + this.random.nextDouble() * 0.8D;
            double vx = Math.cos(angle) * speed;
            double vz = Math.sin(angle) * speed;
            this.level().addAlwaysVisibleParticle(ParticleTypes.CLOUD, cx + vx * 0.3D,
                    cy + 0.5D + this.random.nextDouble() * 2.0D, cz + vz * 0.3D, vx, 0.05D, vz);
        }
        ParticleOptions elementParticle = this.pickElementParticle();
        for (int i = 0; i < 90; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double speed = 0.4D + this.random.nextDouble() * 0.6D;
            double vx = Math.cos(angle) * speed;
            double vz = Math.sin(angle) * speed;
            this.level().addAlwaysVisibleParticle(elementParticle, cx + vx * 0.3D,
                    cy + 0.5D + this.random.nextDouble() * 3.0D, cz + vz * 0.3D, vx, 0.05D, vz);
        }
    }

    private ParticleOptions pickElementParticle() {
        if (this.isWaterForm()) {
            return this.random.nextFloat() < 0.6F
                    ? com.Polarice3.Goety.client.particles.ModParticleTypes.WATER_TRAIL.get()
                    : ParticleTypes.BUBBLE;
        }
        return switch (this.getElement()) {
            case STORM -> ParticleTypes.ELECTRIC_SPARK;
            case FROST -> this.random.nextFloat() < 0.7F ? ParticleTypes.SNOWFLAKE : ParticleTypes.WHITE_ASH;
            case NETHER -> ParticleTypes.FLAME;
            case ABYSS -> com.Polarice3.Goety.client.particles.ModParticleTypes.WATER_TRAIL.get();
            case NECRO -> ParticleTypes.SCULK_SOUL;
            case WILD -> this.random.nextBoolean()
                    ? com.Polarice3.Goety.client.particles.ModParticleTypes.FLY.get()
                    : ParticleTypes.SPORE_BLOSSOM_AIR;
            case VOID -> this.random.nextBoolean() ? ParticleTypes.PORTAL : ParticleTypes.REVERSE_PORTAL;
            case ILL -> ParticleTypes.TOTEM_OF_UNDYING;
            default -> ParticleTypes.CLOUD;
        };
    }

    public SeismicElement getElement() {
        return SeismicElement.byId(this.entityData.get(DATA_ELEMENT));
    }

    public void setElement(SeismicElement element) {
        this.entityData.set(DATA_ELEMENT, element.ordinal());
    }

    public float getStormRadius() {
        return this.entityData.get(DATA_RADIUS);
    }

    public void setStormRadius(float radius) {
        this.entityData.set(DATA_RADIUS, radius);
    }

    public float getCalmRadius() {
        return this.entityData.get(DATA_CALM_RADIUS);
    }

    public void setCalmRadius(float radius) {
        this.entityData.set(DATA_CALM_RADIUS, radius);
    }

    public double effectiveCalmRadius() {
        if (this.getElement() == SeismicElement.WIND) {
            return this.getStormRadius() * 0.10D;
        }
        return this.getCalmRadius();
    }

    public int getLifeTicks() {
        return this.entityData.get(DATA_LIFE);
    }

    public void setLifeTicks(int life) {
        this.entityData.set(DATA_LIFE, life);
    }

    public boolean isWaterForm() {
        return (this.entityData.get(DATA_FLAGS) & WATER_FLAG) != 0;
    }

    public void setWaterForm(boolean water) {
        this.entityData.set(DATA_FLAGS, water ? WATER_FLAG : 0);
    }

    public void setDamage(float damage) {
        this.damagePerSecond = damage;
    }

    public void setBurstDamage(float burstDamage) {
        this.burstDamage = burstDamage;
    }

    public void setWildPower(boolean wildPower) {
        this.wildPower = wildPower;
    }

    public void setBurningLevel(int burningLevel) {
        this.burningLevel = burningLevel;
    }

    @Nullable
    public UUID getOwnerId() {
        return this.entityData.get(OWNER_UNIQUE_ID).orElse(null);
    }

    public void setOwnerId(@Nullable UUID uuid) {
        this.entityData.set(OWNER_UNIQUE_ID, Optional.ofNullable(uuid));
    }

    public void setTrueOwner(LivingEntity owner) {
        if (owner != null) {
            this.setOwnerId(owner.getUUID());
        }
    }

    @Nullable
    public LivingEntity getTrueOwner() {
        UUID uuid = this.getOwnerId();
        if (uuid == null) {
            return null;
        }
        try {
            return EntityFinder.getLivingEntityByUuiD(uuid);
        } catch (IllegalArgumentException exception) {
            return null;
        }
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
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
