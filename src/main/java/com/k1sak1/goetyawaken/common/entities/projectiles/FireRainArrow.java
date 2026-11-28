package com.k1sak1.goetyawaken.common.entities.projectiles;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.projectiles.DeathArrow;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.k1sak1.goetyawaken.client.renderer.trail.TrailPosition;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.ApostleSpellHelper;
import com.k1sak1.goetyawaken.common.entities.ai.prophet.IProphet;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class FireRainArrow extends DeathArrow {

    private static final int STUCK_LIFETIME = 20;
    private static final int MAX_TRAILS = 8;
    private static final int FIRESTREAM_EFFECT_TICKS = 100;
    private static final EntityDataAccessor<Boolean> DATA_HAS_TRAIL = SynchedEntityData
            .defineId(FireRainArrow.class, EntityDataSerializers.BOOLEAN);

    @OnlyIn(Dist.CLIENT)
    private List<TrailPosition> trailPositions;
    private final IntOpenHashSet hitEntities = new IntOpenHashSet();
    private int stuckTicks;
    private int fireSeconds = 4;
    private boolean firestreamBonus;
    private boolean healOwner;
    private boolean apostleRain;
    @Nullable
    private MobEffect firestreamEffect;

    public FireRainArrow(EntityType<? extends Arrow> type, Level level) {
        super(type, level);
        this.pickup = AbstractArrow.Pickup.DISALLOWED;
        this.setPierceLevel((byte) 3);
    }

    public FireRainArrow(Level level, LivingEntity shooter) {
        super(ModEntityType.FIRE_RAIN_ARROW.get(), level);
        this.setPos(shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ());
        this.setOwner(shooter);
        this.pickup = AbstractArrow.Pickup.DISALLOWED;
        this.setPierceLevel((byte) 3);
    }

    public FireRainArrow(Level level, double x, double y, double z) {
        super(ModEntityType.FIRE_RAIN_ARROW.get(), level);
        this.setPos(x, y, z);
        this.pickup = AbstractArrow.Pickup.DISALLOWED;
        this.setPierceLevel((byte) 3);
    }

    @Override
    public EntityType<?> getType() {
        return ModEntityType.FIRE_RAIN_ARROW.get();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_HAS_TRAIL, false);
    }

    public boolean hasTrail() {
        return this.entityData.get(DATA_HAS_TRAIL);
    }

    public void setHasTrail(boolean hasTrail) {
        this.entityData.set(DATA_HAS_TRAIL, hasTrail);
    }

    public void setFireSeconds(int fireSeconds) {
        this.fireSeconds = Math.max(0, fireSeconds);
    }

    public void setApostleRain(boolean apostleRain) {
        this.apostleRain = apostleRain;
    }

    public void applyFirestreamBonus(@Nullable LivingEntity shooter) {
        if (shooter == null) {
            return;
        }
        this.firestreamBonus = true;
        boolean prophet = shooter instanceof IProphet;
        boolean apostle = ApostleSpellHelper.isApostleLike(shooter);
        int difficulty = prophet ? ((IProphet) shooter).prophetDifficultyLevel()
                : apostle ? ApostleSpellHelper.difficulty(shooter) : 0;
        if ((shooter instanceof Player player && CuriosFinder.hasUnholySet(player))
                || ((prophet || apostle) && difficulty >= 2)) {
            this.firestreamEffect = randomFirestreamEffect();
        }
        this.healOwner = shooter instanceof Player || ((prophet || apostle) && difficulty >= 1);
    }

    private MobEffect randomFirestreamEffect() {
        return switch (this.random.nextInt(4)) {
            case 0 -> MobEffects.WEAKNESS;
            case 1 -> MobEffects.HUNGER;
            case 2 -> MobEffects.MOVEMENT_SLOWDOWN;
            default -> GoetyEffects.SAPPED.get();
        };
    }

    @OnlyIn(Dist.CLIENT)
    public List<TrailPosition> getPublicTrailPoints() {
        if (this.trailPositions == null) {
            this.trailPositions = new ArrayList<>();
        }
        return this.trailPositions;
    }

    @Override
    protected ItemStack getPickupItem() {
        return ItemStack.EMPTY;
    }

    @Override
    protected void onHit(HitResult result) {
        if (result.getType() == HitResult.Type.ENTITY) {
            this.onHitEntity((EntityHitResult) result);
            this.level().gameEvent(GameEvent.PROJECTILE_LAND, result.getLocation(),
                    GameEvent.Context.of(this, (BlockState) null));
        } else if (result.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) result;
            this.onHitBlock(blockHit);
            BlockPos pos = blockHit.getBlockPos();
            this.level().gameEvent(GameEvent.PROJECTILE_LAND, pos,
                    GameEvent.Context.of(this, this.level().getBlockState(pos)));
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        if (this.hitEntities.contains(entity.getId())) {
            return false;
        }
        if (entity == this.getOwner() || entity.isSpectator() || !entity.isAlive()) {
            return false;
        }
        return super.canHitEntity(entity);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        this.hitEntities.add(result.getEntity().getId());
        if (this.level().isClientSide) {
            return;
        }
        if (result.getEntity() instanceof LivingEntity living) {
            living.invulnerableTime = 0;
        }
        super.onHitEntity(result);
        result.getEntity().setSecondsOnFire(this.fireSeconds);
    }

    @Override
    protected void doPostHurtEffects(LivingEntity target) {
        if (this.apostleRain) {
            target.invulnerableTime = 0;
        } else {
            super.doPostHurtEffects(target);
        }
        if (this.level().isClientSide || !this.firestreamBonus) {
            return;
        }
        if (this.firestreamEffect != null) {
            target.addEffect(new MobEffectInstance(this.firestreamEffect, FIRESTREAM_EFFECT_TICKS, 0, false, false));
        }
        if (this.healOwner && this.getOwner() instanceof LivingEntity owner && owner.isAlive()) {
            owner.heal(1.0F);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("FireRainTrail", this.hasTrail());
        compound.putInt("FireRainFireSeconds", this.fireSeconds);
        compound.putBoolean("FirestreamBonus", this.firestreamBonus);
        compound.putBoolean("FirestreamHeal", this.healOwner);
        compound.putBoolean("ApostleRain", this.apostleRain);
        if (this.firestreamEffect != null) {
            ResourceLocation id = ForgeRegistries.MOB_EFFECTS.getKey(this.firestreamEffect);
            if (id != null) {
                compound.putString("FirestreamEffect", id.toString());
            }
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setHasTrail(compound.getBoolean("FireRainTrail"));
        if (compound.contains("FireRainFireSeconds")) {
            this.setFireSeconds(compound.getInt("FireRainFireSeconds"));
        }
        this.firestreamBonus = compound.getBoolean("FirestreamBonus");
        this.healOwner = compound.getBoolean("FirestreamHeal");
        this.apostleRain = compound.getBoolean("ApostleRain");
        if (compound.contains("FirestreamEffect")) {
            this.firestreamEffect = ForgeRegistries.MOB_EFFECTS
                    .getValue(new ResourceLocation(compound.getString("FirestreamEffect")));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.handleClientTick();
        } else {
            if (!this.hasTrail()) {
                this.setHasTrail(true);
            }
            if (this.inGround) {
                ++this.stuckTicks;
                if (this.stuckTicks > STUCK_LIFETIME) {
                    this.discard();
                }
            }
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void handleClientTick() {
        if (this.hasTrail() && !this.inGround) {
            List<TrailPosition> points = this.getPublicTrailPoints();
            if (points.isEmpty()) {
                points.add(new TrailPosition(this.position(), 0));
            }
            points.add(0, new TrailPosition(this.position(), 0));
            while (points.size() > MAX_TRAILS) {
                points.remove(points.size() - 1);
            }
        }
    }

    @Override
    public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
        if (this.level().isClientSide && this.trailPositions != null) {
            this.trailPositions.clear();
        }
    }
}
