package com.k1sak1.goetyawaken.common.entities.ai.prophet;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.common.entities.util.FireBlastTrap;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.ColorUtil;
import com.k1sak1.goetyawaken.common.particle.SoulStreamParticleOption;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.Prophet;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.RiftEye;
import com.k1sak1.goetyawaken.common.entities.projectiles.SulfurBeam;
import com.k1sak1.goetyawaken.common.entities.util.FireRainEntity;
import com.k1sak1.goetyawaken.common.entities.util.AdvancedLightningTrap;
import com.k1sak1.goetyawaken.common.particle.RingBehavior;
import com.k1sak1.goetyawaken.common.particle.RingParticleData;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class ProphetDeathSequence {

    private static final int EYE_SPAWN_MIN_GAP = 3;
    private static final int EYE_SPAWN_RANDOM_GAP = 3;
    private static final int EYE_CLOSE_STAGGER = 3;
    private static final float EYE_RADIUS_MIN = 3.5F;
    private static final float EYE_RADIUS_MAX = 4.5F;

    private final IProphet prophet;
    private final List<RiftEye> deathEyes = new ArrayList<>();
    private final List<Integer> deathEyeCloseTicks = new ArrayList<>();
    private int deathEyeCount;
    private int deathEyeSpawned;
    private int deathEyeNextSpawnTick;
    private float deathEyeBaseAngle;

    public ProphetDeathSequence(IProphet prophet) {
        this.prophet = prophet;
    }

    private Mob mob() {
        return this.prophet.prophetMob();
    }

    public void start() {
        Mob mob = this.mob();
        this.prophet.prophetStopGoals();
        mob.setTarget(null);
        mob.getNavigation().stop();
        mob.setNoGravity(true);
        mob.stopUsingItem();
        this.prophet.prophetSetAnimation(IProphet.PROPHET_IDLE);
        this.prophet.prophetCaster().resetCombatState();
        mob.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        this.clearOwnedEntities();
    }

    public boolean tick(int deathTime) {
        Mob mob = this.mob();
        if (deathTime == Prophet.DEATH_EYE_SPAWN_TICK) {
            this.deathEyeCount = 3 + mob.getRandom().nextInt(3);
            this.deathEyeSpawned = 0;
            this.deathEyeNextSpawnTick = Prophet.DEATH_EYE_SPAWN_TICK;
            this.deathEyeBaseAngle = mob.getRandom().nextFloat() * ((float) Math.PI * 2.0F);
            this.deathEyes.clear();
            this.deathEyeCloseTicks.clear();
        }
        if (this.deathEyeSpawned < this.deathEyeCount && deathTime >= this.deathEyeNextSpawnTick) {
            this.spawnDeathRiftEye(this.deathEyeSpawned);
            ++this.deathEyeSpawned;
            this.deathEyeNextSpawnTick = deathTime + EYE_SPAWN_MIN_GAP
                    + mob.getRandom().nextInt(EYE_SPAWN_RANDOM_GAP);
        }
        for (int i = 0; i < Prophet.DEATH_HALO_BREAK_TICKS.length; ++i) {
            if (deathTime == Prophet.DEATH_HALO_BREAK_TICKS[i]) {
                this.breakHaloEffects(i);
            }
        }
        if (deathTime == Prophet.DEATH_EYE_OPEN_TICK) {
            mob.playSound(ModSounds.SHOCK_CAST.get(), 1.5F, 0.6F);
        }
        if (deathTime >= Prophet.DEATH_BREAKUP_START_TICK && deathTime <= Prophet.DEATH_EYE_CLOSE_TICK) {
            this.sendDeathEyeFlow(deathTime);
        }
        if (deathTime >= Prophet.DEATH_BREAKUP_START_TICK) {
            this.sendDeathMotes(deathTime);
        }
        if (deathTime >= Prophet.DEATH_EYE_CLOSE_TICK) {
            this.updateDeathEyeClose(deathTime);
        }
        return deathTime >= Prophet.DEATH_TOTAL_TICKS;
    }

    public void finish() {
        for (RiftEye eye : this.deathEyes) {
            if (!eye.isRemoved()) {
                eye.discard();
            }
        }
        this.deathEyes.clear();
        this.deathEyeCloseTicks.clear();
        Mob mob = this.mob();
        mob.playSound(SoundEvents.GENERIC_EXPLODE, 4.0F,
                (1.0F + (mob.getRandom().nextFloat() - mob.getRandom().nextFloat()) * 0.2F) * 0.7F);
        mob.playSound(ModSounds.APOSTLE_DEATH.get(), 5.0F,
                (mob.getRandom().nextFloat() - mob.getRandom().nextFloat()) * 0.2F + 1.0F);
        if (mob.level() instanceof ServerLevel serverLevel) {
            this.deathFinaleBurst(serverLevel);
        }
    }

    private void clearOwnedEntities() {
        Mob mob = this.mob();
        List<Entity> targets = mob.level().getEntities(mob, mob.getBoundingBox().inflate(64.0D),
                this::isOwnedEntity);
        for (Entity entity : targets) {
            entity.discard();
        }
    }

    private boolean isOwnedEntity(Entity entity) {
        Mob mob = this.mob();
        if (entity instanceof IOwned owned) {
            return owned.getTrueOwner() == mob;
        }
        if (entity instanceof SulfurBeam beam) {
            return beam.getOwnerEntity() == mob;
        }
        if (entity instanceof RiftEye eye) {
            return eye.getOwnerEntity() == mob;
        }
        if (entity instanceof FireRainEntity rain) {
            return rain.isOwnedBy(mob);
        }
        if (entity instanceof AdvancedLightningTrap trap) {
            return trap.getOwner() == mob;
        }
        if (entity instanceof FireBlastTrap trap) {
            return trap.getOwner() == mob;
        }
        if (entity instanceof Projectile projectile) {
            return projectile.getOwner() == mob;
        }
        return false;
    }

    private void spawnDeathRiftEye(int index) {
        Mob mob = this.mob();
        if (!(mob.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        float angle = this.deathEyeBaseAngle + index * ((float) Math.PI * 2.0F / this.deathEyeCount)
                + (mob.getRandom().nextFloat() - 0.5F) * 0.35F;
        double distance = EYE_RADIUS_MIN + mob.getRandom().nextDouble() * (EYE_RADIUS_MAX - EYE_RADIUS_MIN);
        double x = mob.getX() + Math.cos(angle) * distance;
        double y = mob.getY() + 0.1D + mob.getRandom().nextDouble() * 5.4D;
        double z = mob.getZ() + Math.sin(angle) * distance;
        RiftEye eye = new RiftEye(ModEntityType.RIFT_EYE.get(), serverLevel);
        eye.setPos(x, y, z);
        eye.setOwner(mob);
        Vec3 toProphet = mob.getEyePosition().subtract(eye.position());
        eye.setFacingDir(toProphet.lengthSqr() < 1.0E-6D ? new Vec3(0.0D, 1.0D, 0.0D) : toProphet);
        eye.setDecorative(true);
        serverLevel.addFreshEntity(eye);
        this.deathEyes.add(eye);
        this.deathEyeCloseTicks.add(Prophet.DEATH_EYE_CLOSE_TICK + index * EYE_CLOSE_STAGGER
                + mob.getRandom().nextInt(3));
    }

    private void breakHaloEffects(int index) {
        Mob mob = this.mob();
        if (mob.level() instanceof ServerLevel serverLevel) {
            Vec3 pos = this.prophet.prophetHaloWorldPos(index, 0.0F);
            Vector3f black = new Vector3f(0.05F, 0.02F, 0.02F);
            Vector3f red = new Vector3f(ColorUtil.DARK_RED.red(), ColorUtil.DARK_RED.green(),
                    ColorUtil.DARK_RED.blue());
            for (int i = 0; i < 12; ++i) {
                serverLevel.sendParticles(new DustParticleOptions(black, 0.8F), pos.x, pos.y, pos.z, 0,
                        (mob.getRandom().nextDouble() - 0.5D) * 0.35D, (mob.getRandom().nextDouble() - 0.5D) * 0.35D,
                        (mob.getRandom().nextDouble() - 0.5D) * 0.35D, 1.0D);
            }
            for (int i = 0; i < 8; ++i) {
                serverLevel.sendParticles(new DustParticleOptions(red, 0.8F), pos.x, pos.y, pos.z, 0,
                        (mob.getRandom().nextDouble() - 0.5D) * 0.35D, (mob.getRandom().nextDouble() - 0.5D) * 0.35D,
                        (mob.getRandom().nextDouble() - 0.5D) * 0.35D, 1.0D);
            }
            serverLevel.sendParticles(ModParticleTypes.CULT_SPELL.get(), pos.x, pos.y, pos.z, 4, 0.25D, 0.25D,
                    0.25D, 0.02D);
        }
        mob.playSound(ModSounds.WALL_DISAPPEAR.get(), 0.8F, 0.8F + 0.15F * index);
    }

    private void sendDeathEyeFlow(int deathTime) {
        Mob mob = this.mob();
        if (!(mob.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        for (int i = this.deathEyes.size() - 1; i >= 0; --i) {
            if (this.deathEyes.get(i).isRemoved()) {
                this.deathEyes.remove(i);
                if (i < this.deathEyeCloseTicks.size()) {
                    this.deathEyeCloseTicks.remove(i);
                }
            }
        }
        List<RiftEye> openEyes = new ArrayList<>();
        for (RiftEye eye : this.deathEyes) {
            if (eye.getStage() == 1) {
                openEyes.add(eye);
            }
        }
        if (openEyes.isEmpty()) {
            return;
        }
        float progress = Prophet.deathBreakupProgress(deathTime);
        int count = 1 + (int) (progress * 2.0F);
        for (int i = 0; i < count; ++i) {
            RiftEye eye = openEyes.get(mob.getRandom().nextInt(openEyes.size()));
            double angle = mob.getRandom().nextDouble() * Math.PI * 2.0D;
            double distance = mob.getRandom().nextDouble() * mob.getBbWidth() * 0.5D;
            double px = mob.getX() + Math.cos(angle) * distance;
            double pz = mob.getZ() + Math.sin(angle) * distance;
            double py = mob.getY() + mob.getRandom().nextDouble() * mob.getBbHeight();
            ColorUtil color = mob.getRandom().nextInt(3) == 0 ? ColorUtil.BLACK : ColorUtil.DARK_RED;
            serverLevel.sendParticles(new SoulStreamParticleOption(color, 10 + (int) (progress * 3.0F), 0.18F,
                    30 + mob.getRandom().nextInt(5), eye.getId()), px, py, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private void sendDeathMotes(int deathTime) {
        Mob mob = this.mob();
        if (!(mob.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        float progress = Prophet.deathBreakupProgress(deathTime);
        int count = 4 + (int) (progress * 12.0F);
        for (int i = 0; i < count; ++i) {
            double angle = mob.getRandom().nextDouble() * Math.PI * 2.0D;
            double distance = mob.getRandom().nextDouble() * mob.getBbWidth() * 0.5D;
            double px = mob.getX() + Math.cos(angle) * distance;
            double pz = mob.getZ() + Math.sin(angle) * distance;
            double py = mob.getY() + mob.getRandom().nextDouble() * mob.getBbHeight();
            Vector3f color = mob.getRandom().nextInt(3) == 0 ? new Vector3f(0.05F, 0.02F, 0.02F)
                    : new Vector3f(ColorUtil.DARK_RED.red(), ColorUtil.DARK_RED.green(),
                            ColorUtil.DARK_RED.blue());
            serverLevel.sendParticles(new DustParticleOptions(color, 0.9F), px, py, pz, 0,
                    (mob.getRandom().nextDouble() - 0.5D) * 0.05D, 0.015D + mob.getRandom().nextDouble() * 0.05D,
                    (mob.getRandom().nextDouble() - 0.5D) * 0.05D, 1.0D);
        }
    }

    private void updateDeathEyeClose(int deathTime) {
        Mob mob = this.mob();
        for (int i = 0; i < this.deathEyes.size() && i < this.deathEyeCloseTicks.size(); ++i) {
            RiftEye eye = this.deathEyes.get(i);
            if (eye.isRemoved() || eye.getStage() >= 2) {
                continue;
            }
            if (deathTime >= this.deathEyeCloseTicks.get(i)) {
                eye.requestClose();
                mob.playSound(ModSounds.WALL_DISAPPEAR.get(), 0.8F, 0.55F + 0.08F * i);
            }
        }
    }

    private void deathFinaleBurst(ServerLevel serverLevel) {
        Mob mob = this.mob();
        double centerY = mob.getY() + mob.getBbHeight() * 0.4D;
        for (int i = 0; i < 160; ++i) {
            float speed = mob.getRandom().nextFloat() * 4.0F;
            float angle = mob.getRandom().nextFloat() * ((float) Math.PI * 2.0F);
            double vx = Mth.cos(angle) * speed;
            double vy = 0.01D + mob.getRandom().nextDouble() * 0.5D;
            double vz = Mth.sin(angle) * speed;
            Vector3f color = mob.getRandom().nextInt(3) == 0 ? new Vector3f(0.05F, 0.02F, 0.02F)
                    : new Vector3f(ColorUtil.DARK_RED.red(), ColorUtil.DARK_RED.green(),
                            ColorUtil.DARK_RED.blue());
            serverLevel.sendParticles(new DustParticleOptions(color, 1.2F), mob.getX() + vx * 0.1D, centerY,
                    mob.getZ() + vz * 0.1D, 0, vx, vy, vz, 1.0D);
        }
        for (int i = 0; i < 60; ++i) {
            float speed = mob.getRandom().nextFloat() * 3.0F;
            float angle = mob.getRandom().nextFloat() * ((float) Math.PI * 2.0F);
            double vx = Mth.cos(angle) * speed;
            double vy = 0.01D + mob.getRandom().nextDouble() * 0.4D;
            double vz = Mth.sin(angle) * speed;
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX() + vx * 0.1D, centerY,
                    mob.getZ() + vz * 0.1D, 0, vx, vy, vz, 0.5D);
        }
        serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, mob.getX(), centerY, mob.getZ(), 0, 0.0D, 0.0D,
                0.0D, 0.0D);
        serverLevel.sendParticles(new RingParticleData(0.0F, Mth.HALF_PI, 50, 1.0F, 0.12F, 0.1F, 0.9F, 60.0F,
                false, RingBehavior.GROW), mob.getX(), mob.getY() + 0.2D, mob.getZ(), 1, 0.0D,
                0.0D, 0.0D, 0.0D);
        serverLevel.sendParticles(new RingParticleData(0.0F, Mth.HALF_PI, 70, 0.65F, 0.06F, 0.06F, 0.75F, 90.0F,
                false, RingBehavior.GROW), mob.getX(), mob.getY() + 0.2D, mob.getZ(), 1, 0.0D,
                0.0D, 0.0D, 0.0D);
    }
}
