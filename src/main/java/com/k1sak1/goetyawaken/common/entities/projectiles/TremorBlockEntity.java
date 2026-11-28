package com.k1sak1.goetyawaken.common.entities.projectiles;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.utils.SeismicElement;
import com.k1sak1.goetyawaken.init.ModEffects;
import com.k1sak1.goetyawaken.utils.ModDamageSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;

public class TremorBlockEntity extends Entity {

    public static final int VARIANT_PLAIN = 0;
    public static final int VARIANT_WILD_POWER = 1;
    public static final int VARIANT_POTATO = 2;
    private static final int POTENT_VENOM_TICKS = 100;
    private static final int BURN_SECONDS_PER_LEVEL = 2;
    private static final int BASE_BURN_SECONDS = 4;
    private static final float ARMOR_DAMAGE_CAP = 30.0F;
    private static final float ARMOR_DAMAGE_FACTOR = 0.01F;
    private static final float WIND_KNOCKBACK_MULTIPLIER = 2.0F;

    private static final EntityDataAccessor<BlockState> BLOCK_STATE = SynchedEntityData
            .defineId(TremorBlockEntity.class, EntityDataSerializers.BLOCK_STATE);
    private static final EntityDataAccessor<Optional<UUID>> OWNER_ID = SynchedEntityData
            .defineId(TremorBlockEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData
            .defineId(TremorBlockEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> ELEMENT = SynchedEntityData
            .defineId(TremorBlockEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> EFFECT_DURATION = SynchedEntityData
            .defineId(TremorBlockEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BURNING = SynchedEntityData
            .defineId(TremorBlockEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> LAUNCH = SynchedEntityData
            .defineId(TremorBlockEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> FLOATING = SynchedEntityData
            .defineId(TremorBlockEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> WILD_VARIANT = SynchedEntityData
            .defineId(TremorBlockEntity.class, EntityDataSerializers.INT);

    private static final double GRAVITY = 0.04D;
    private static final int MAX_LIFETIME = 20;

    public TremorBlockEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.noCulling = true;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(BLOCK_STATE, Blocks.STONE.defaultBlockState());
        this.entityData.define(OWNER_ID, Optional.empty());
        this.entityData.define(DAMAGE, 0.0F);
        this.entityData.define(ELEMENT, 0);
        this.entityData.define(EFFECT_DURATION, 100);
        this.entityData.define(BURNING, 0);
        this.entityData.define(LAUNCH, 0.5F);
        this.entityData.define(FLOATING, false);
        this.entityData.define(WILD_VARIANT, VARIANT_PLAIN);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("BlockState")) {
            this.setBlockState(NbtUtils.readBlockState(this.level().holderLookup(Registries.BLOCK),
                    tag.getCompound("BlockState")));
        }
        if (tag.hasUUID("Owner")) {
            this.setOwnerId(tag.getUUID("Owner"));
        }
        this.setDamage(tag.getFloat("Damage"));
        this.setElement(SeismicElement.byId(tag.getInt("Element")));
        this.setEffectDuration(tag.getInt("EffectDuration"));
        this.setBurning(tag.getInt("Burning"));
        this.setLaunch(tag.getFloat("Launch"));
        this.setWildVariant(tag.getInt("WildVariant"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.put("BlockState", NbtUtils.writeBlockState(this.getBlockState()));
        UUID owner = this.getOwnerId();
        if (owner != null) {
            tag.putUUID("Owner", owner);
        }
        tag.putFloat("Damage", this.getDamage());
        tag.putInt("Element", this.getElement().ordinal());
        tag.putInt("EffectDuration", this.getEffectDuration());
        tag.putInt("Burning", this.getBurning());
        tag.putFloat("Launch", this.getLaunch());
        tag.putInt("WildVariant", this.getWildVariant());
    }

    public BlockState getBlockState() {
        return this.entityData.get(BLOCK_STATE);
    }

    public void setBlockState(BlockState state) {
        this.entityData.set(BLOCK_STATE, state);
    }

    @Nullable
    public UUID getOwnerId() {
        return this.entityData.get(OWNER_ID).orElse(null);
    }

    public void setOwnerId(@Nullable UUID uuid) {
        this.entityData.set(OWNER_ID, Optional.ofNullable(uuid));
    }

    public void setOwner(@Nullable LivingEntity owner) {
        if (owner != null) {
            this.setOwnerId(owner.getUUID());
        }
    }

    @Nullable
    public LivingEntity getOwnerEntity() {
        UUID uuid = this.getOwnerId();
        if (uuid != null && this.level() instanceof ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(uuid);
            if (entity instanceof LivingEntity living) {
                return living;
            }
        }
        return null;
    }

    public float getDamage() {
        return this.entityData.get(DAMAGE);
    }

    public void setDamage(float damage) {
        this.entityData.set(DAMAGE, damage);
    }

    public SeismicElement getElement() {
        return SeismicElement.byId(this.entityData.get(ELEMENT));
    }

    public void setElement(SeismicElement element) {
        this.entityData.set(ELEMENT, element.ordinal());
    }

    public int getEffectDuration() {
        return this.entityData.get(EFFECT_DURATION);
    }

    public void setEffectDuration(int ticks) {
        this.entityData.set(EFFECT_DURATION, ticks);
    }

    public int getBurning() {
        return this.entityData.get(BURNING);
    }

    public void setBurning(int burning) {
        this.entityData.set(BURNING, burning);
    }

    public float getLaunch() {
        return this.entityData.get(LAUNCH);
    }

    public void setLaunch(float launch) {
        this.entityData.set(LAUNCH, launch);
    }

    public boolean isFloating() {
        return this.entityData.get(FLOATING);
    }

    public void setFloating(boolean floating) {
        this.entityData.set(FLOATING, floating);
    }

    public int getWildVariant() {
        return this.entityData.get(WILD_VARIANT);
    }

    public void setWildVariant(int variant) {
        this.entityData.set(WILD_VARIANT, variant);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > MAX_LIFETIME) {
            this.discard();
            return;
        }
        if (!this.isFloating()) {
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x, motion.y - GRAVITY, motion.z);
            this.move(MoverType.SELF, this.getDeltaMovement());
            if (this.onGround()) {
                this.discard();
                return;
            }
        }
        if (this.level().isClientSide) {
            if (this.tickCount % 2 == 0) {
                this.spawnBlockParticle();
            }
            return;
        }
        this.spawnElementParticles();
        this.hitTargets();
    }

    private void spawnBlockParticle() {
        this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, this.getBlockState()),
                this.getX(), this.getY() + this.getBbHeight() / 2.0D, this.getZ(), 0.0D, 0.0D, 0.0D);
    }

    private void hitTargets() {
        LivingEntity owner = this.getOwnerEntity();
        for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox())) {
            if (target == owner || !target.isAlive() || target.isSpectator()) {
                continue;
            }
            if (MobUtil.areAllies(owner, target) || (!this.isFloating() && !this.isGroundBound(target))) {
                continue;
            }
            if (target.hurt(ModDamageSource.seismicWave(this.level(), this, owner), this.damageAgainst(target))) {
                this.applyElementEffect(target);
                this.launch(target);
            }
            this.discard();
            return;
        }
    }

    private boolean isGroundBound(LivingEntity target) {
        if (target.onGround()) {
            return true;
        }
        BlockPos support = BlockPos.containing(target.getX(), target.getBoundingBox().minY - 0.06D, target.getZ());
        return !this.level().getBlockState(support).getCollisionShape(this.level(), support).isEmpty();
    }

    private float damageAgainst(LivingEntity target) {
        float base = this.getDamage() > 0.0F ? this.getDamage() : (float) Config.seismicWaveBaseDamage;
        int armor = target.getArmorValue();
        float armorFactor = 1.0F + Math.min(armor, ARMOR_DAMAGE_CAP) * ARMOR_DAMAGE_FACTOR;
        float multiplier = WandUtil.damageMultiply();
        if (multiplier <= 0.0F) {
            multiplier = 1.0F;
        }
        return base * armorFactor * multiplier;
    }

    private void spawnElementParticles() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (this.tickCount % 3 != 0 || this.random.nextFloat() >= 0.3F) {
            return;
        }
        double x = this.getX();
        double y = this.getY() + 0.5D;
        double z = this.getZ();
        switch (this.getElement()) {
            case STORM -> serverLevel.sendParticles(
                    com.Polarice3.Goety.client.particles.ModParticleTypes.SPELL_ELECTRIC.get(), x, y, z, 1, 0.35D,
                    0.35D, 0.35D, 0.02D);
            case WIND -> {
                serverLevel.sendParticles(ParticleTypes.CLOUD, x, y, z, 1, 0.35D, 0.35D, 0.35D, 0.02D);
                ServerParticleUtil.windParticle(serverLevel, ColorUtil.WHITE, 1.0F, 0.0F, this.getId(),
                        this.position());
            }
            case NETHER -> {
                serverLevel.sendParticles(ParticleTypes.FLAME, x, y, z, 1, 0.3D, 0.3D, 0.3D, 0.01D);
                serverLevel.sendParticles(ParticleTypes.LAVA, x, y, z, 1, 0.2D, 0.2D, 0.2D, 0.0D);
            }
            case FROST -> {
                serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, x, y, z, 1, 0.3D, 0.3D, 0.3D, 0.01D);
                serverLevel.sendParticles(ParticleTypes.ITEM_SNOWBALL, x, y, z, 1, 0.2D, 0.2D, 0.2D, 0.0D);
            }
            case ABYSS -> {
                serverLevel.sendParticles(ParticleTypes.BUBBLE, x, y, z, 1, 0.3D, 0.3D, 0.3D, 0.02D);
                serverLevel.sendParticles(ParticleTypes.SPLASH, x, y, z, 1, 0.3D, 0.3D, 0.3D, 0.02D);
            }
            case NECRO -> {
                serverLevel.sendParticles(ParticleTypes.SOUL, x, y, z, 1, 0.3D, 0.3D, 0.3D, 0.01D);
                if (this.random.nextFloat() < 0.2F) {
                    serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 1, 0.2D, 0.2D, 0.2D,
                            0.0D);
                }
            }
            case WILD -> {
                ColorUtil color = new ColorUtil(
                        this.getBlockState().getMapColor(serverLevel, this.blockPosition()).col);
                serverLevel.sendParticles(
                        com.Polarice3.Goety.client.particles.ModParticleTypes.BIG_CULT_SPELL.get(), x, y, z, 0,
                        color.red, color.green, color.blue, 0.4F);
                if (this.getWildVariant() == VARIANT_POTATO) {
                    serverLevel.sendParticles(ParticleTypes.ITEM_SLIME, x, y, z, 1, 0.2D, 0.2D, 0.2D, 0.0D);
                }
            }
            case VOID -> {
                if (this.random.nextBoolean()) {
                    serverLevel.sendParticles(ParticleTypes.PORTAL, x, y, z, 1, 0.3D, 0.3D, 0.3D, 0.05D);
                } else {
                    serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, x, y, z, 1, 0.2D, 0.2D, 0.2D, 0.0D);
                }
            }
            case ILL -> serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 1, 0.3D, 0.3D, 0.3D,
                    0.01D);
            default -> serverLevel.sendParticles(ParticleTypes.CRIT, x, y, z, 1, 0.3D, 0.3D, 0.3D, 0.02D);
        }
    }

    private void applyElementEffect(LivingEntity target) {
        int duration = this.getEffectDuration();
        switch (this.getElement()) {
            case STORM ->
                target.addEffect(new MobEffectInstance(GoetyEffects.SPASMS.get(), duration, 0, false, false, false));
            case NETHER ->
                target.setSecondsOnFire(BASE_BURN_SECONDS + this.getBurning() * BURN_SECONDS_PER_LEVEL);
            case FROST ->
                target.addEffect(new MobEffectInstance(GoetyEffects.FREEZING.get(), duration, 0, false, false, false));
            case ABYSS -> {
                target.clearFire();
                target.setAirSupply(0);
            }
            case NECRO ->
                target.addEffect(new MobEffectInstance(GoetyEffects.SAPPED.get(), duration, 0, false, false, false));
            case WILD -> {
                if (this.getWildVariant() == VARIANT_POTATO) {
                    target.addEffect(new MobEffectInstance(ModEffects.POTENT_VENOM.get(), POTENT_VENOM_TICKS, 0,
                            false, false, false));
                } else if (this.getWildVariant() == VARIANT_WILD_POWER) {
                    target.addEffect(new MobEffectInstance(GoetyEffects.ACID_VENOM.get(), duration, 0, false, false,
                            false));
                } else {
                    target.addEffect(new MobEffectInstance(MobEffects.POISON, duration, 0, false, false, false));
                }
            }
            case VOID -> target.addEffect(
                    new MobEffectInstance(GoetyEffects.ENDER_GROUND.get(), duration, 0, false, false, false));
            default -> {
            }
        }
    }

    private void launch(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double horizontal = Math.max(0.001D, Math.sqrt(dx * dx + dz * dz));
        double strength = this.getLaunch() * 0.5D;
        double vertical = this.getElement() == SeismicElement.WIND
                ? this.getLaunch() * WIND_KNOCKBACK_MULTIPLIER
                : this.getLaunch();
        MobUtil.push(target, dx / horizontal * strength, vertical, dz / horizontal * strength);
        target.hurtMarked = true;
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
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double size = this.getBoundingBox().getSize() * 4.0D;
        if (Double.isNaN(size)) {
            size = 4.0D;
        }
        size *= 64.0D;
        return distance < size * size;
    }

    @Override
    public BlockPos getBlockPosBelowThatAffectsMyMovement() {
        return this.blockPosition();
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}