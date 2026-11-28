package com.k1sak1.goetyawaken.common.entities.ai.towerwitch;

import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.client.particles.CircleExplodeParticleOption;
import com.Polarice3.Goety.client.particles.FoggyCloudParticleOption;
import com.Polarice3.Goety.client.particles.SphereExplodeParticleOption;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ai.aura.AuraEffect;
import com.k1sak1.goetyawaken.common.entities.ai.aura.IAuraUser;
import com.k1sak1.goetyawaken.common.entities.ally.CorruptedSlime;
import com.k1sak1.goetyawaken.common.entities.projectiles.WitchLargeBrew;
import com.k1sak1.goetyawaken.common.entities.projectiles.WitchPotionPool;
import com.k1sak1.goetyawaken.common.entities.util.RitualCircle;
import com.k1sak1.goetyawaken.common.entities.util.AuraCircle;
import com.k1sak1.goetyawaken.init.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class TowerWitchCaster implements IAuraUser {

    public static final int ANIM_IDLE = 0;
    public static final int ANIM_IDLE2 = 1;
    public static final int ANIM_WALK = 2;
    public static final int ANIM_THROW = 3;
    public static final int ANIM_THROW_GIANT = 4;
    public static final int ANIM_DRINK = 5;
    public static final int ANIM_SUMMON = 6;

    private static final int SHOT_LENGTH = 24;
    private static final int THROW_SOUND_LEAD = 4;
    private static final int THROW_EVENT = 12;
    private static final int GIANT_EVENT = 24;
    private static final int DRINK_EVENT = 19;
    private static final int DRINK_COOLDOWN = 100;
    private static final int DRINK_COOLDOWN_MIN = 40;
    private static final int SUMMON_EVENT = 13;

    private static final double PROJECTILE_GRAVITY = 0.03D;
    private static final double PROJECTILE_DRAG = 0.99D;
    private static final double THROW_SPEED = 1.05D;
    private static final double MIN_THROW_SPEED = 0.55D;
    private static final double AIM_SPREAD = 1.0D;
    private static final int CURSE_DURATION = 100;

    private static final UUID DRINK_SPEED_UUID = UUID.fromString("5CD17E52-A79A-43D3-A529-90FDE04B181E");
    private static final AttributeModifier DRINK_SPEED = new AttributeModifier(DRINK_SPEED_UUID,
            "Tower witch drinking penalty", -0.25D, AttributeModifier.Operation.ADDITION);

    private static final float[][] DETONATE = {
            { 0.0F, 0.0F, 0.0F, 0.0F, 0.0F },
            { 2.0F, 1.5F, 0.6F, 1.0F, 80.0F },
            { 3.0F, 2.0F, 1.2F, 1.0F, 100.0F },
            { 4.0F, 2.5F, 1.8F, 1.5F, 120.0F },
            { 5.0F, 3.0F, 2.4F, 1.5F, 140.0F }
    };

    private final ITowerWitch witch;
    private final int[] cooldowns = new int[TowerWitchSpell.values().length];
    private final int[] drinkZero = new int[TowerWitchDrink.values().length];
    private final List<TowerWitchSpell> bag = new ArrayList<>();
    private final List<TowerWitchBrew> volleyBrews = new ArrayList<>();
    private TowerWitchSpell pending;
    private TowerWitchSpell casting;
    private TowerWitchBrew currentBrew;
    private TowerWitchBrews.DrinkChoice drink;
    private boolean drinkApplied;
    private int castTick;
    private int shotCount;
    private int shotIndex = -1;
    private boolean firedShot;
    private int globalCooldown;
    private int idleTimer;
    private int fallDamageTimer;
    private int fireDamageTimer;
    private AuraCircle aura;
    private List<AuraEffect> curseEffects;
    private final List<RitualCircle> poolCircles = new ArrayList<>();

    public TowerWitchCaster(ITowerWitch witch) {
        this.witch = witch;
    }

    public boolean isCasting() {
        return this.casting != null;
    }

    public TowerWitchSpell castingSpell() {
        return this.casting;
    }

    public int fallDamageTimer() {
        return this.fallDamageTimer;
    }

    public void onFallDamage() {
        this.fallDamageTimer = 600;
    }

    public int fireDamageTimer() {
        return this.fireDamageTimer;
    }

    public void onFireDamage() {
        this.fireDamageTimer = 600;
    }

    public int drinkZero(int index) {
        return this.drinkZero[index];
    }

    public boolean canStart() {
        Mob mob = this.witch.towerWitchMob();
        if (this.casting != null || this.globalCooldown > 0) {
            return false;
        }
        LivingEntity target = mob.getTarget();
        boolean hasTarget = target != null && target.isAlive();
        List<CorruptedSlime> slimes = hasTarget ? this.ownedSlimes(mob) : List.of();
        if (hasTarget && this.ready(TowerWitchSpell.DETONATE) && slimes.size() >= 4) {
            this.pending = TowerWitchSpell.DETONATE;
            return true;
        }
        if (!hasTarget) {
            if (this.drinkReady()) {
                this.pending = TowerWitchSpell.DRINK;
                return true;
            }
            this.pending = null;
            return false;
        }
        if (this.ready(TowerWitchSpell.SUMMON) && slimes.size() < 4
                && !this.nearestPools(mob, 16.0D, 1).isEmpty()) {
            this.pending = TowerWitchSpell.SUMMON;
            return true;
        }
        double distance = target.distanceTo(mob);
        if (this.bag.isEmpty()) {
            this.refillBag();
        }
        int guard = this.bag.size();
        while (guard-- > 0 && !this.bag.isEmpty()) {
            TowerWitchSpell spell = this.bag.remove(0);
            if (!this.ready(spell) || !spell.inRange(distance)) {
                continue;
            }
            if (spell == TowerWitchSpell.DRINK && !this.drinkReady()) {
                continue;
            }
            this.pending = spell;
            return true;
        }
        this.pending = null;
        return false;
    }

    private boolean drinkReady() {
        return this.ready(TowerWitchSpell.DRINK) && TowerWitchBrews.drink(this.witch) != null;
    }

    public void begin() {
        if (this.pending == null) {
            return;
        }
        Mob mob = this.witch.towerWitchMob();
        TowerWitchSpell spell = this.pending;
        this.pending = null;
        int level = this.witch.towerWitchDifficulty();
        this.casting = spell;
        this.castTick = 0;
        this.shotIndex = -1;
        this.firedShot = false;
        this.currentBrew = null;
        this.drink = null;
        this.drinkApplied = false;
        this.volleyBrews.clear();
        if (spell == TowerWitchSpell.DRINK) {
            this.drink = TowerWitchBrews.drink(this.witch);
            if (this.drink == null) {
                this.casting = null;
                return;
            }
            this.cooldowns[spell.ordinal()] = this.drinkCooldown(level);
        } else {
            this.cooldowns[spell.ordinal()] = this.scaleCooldown(spell.cooldown(), level);
        }
        switch (spell) {
            case VOLLEY -> {
                this.shotCount = level >= 2 ? 4 : 3;
                List<Byte> used = new ArrayList<>();
                for (int i = 0; i < this.shotCount; i++) {
                    this.volleyBrews.add(TowerWitchBrews.volleyBottle(this.witch, used, this.shotCount));
                }
            }
            case BREW -> {
                this.shotCount = 1;
                this.currentBrew = TowerWitchBrews.specialBottle(this.witch);
            }
            default -> this.shotCount = 1;
        }
        this.witch.towerWitchSetAnim(spell.anim());
        this.witch.towerWitchBumpAnimSeq();
        if (spell == TowerWitchSpell.SUMMON) {
            this.spawnPoolRings(mob);
        }
    }

    private void spawnPoolRings(Mob mob) {
        this.clearPoolRings();
        for (WitchPotionPool pool : this.nearestPools(mob, 16.0D, 2)) {
            RitualCircle ring = new RitualCircle(mob.level());
            ring.setPos(pool.getX(), pool.getY(), pool.getZ());
            ring.setOwner(mob);
            ring.setColor(pool.getColor());
            ring.setAlpha(0.55F);
            ring.setScale(Math.max(0.08F, pool.radius() * 0.106F));
            ring.setExpandTicks(8);
            ring.setLifespan(34);
            mob.level().addFreshEntity(ring);
            this.poolCircles.add(ring);
        }
    }

    private void clearPoolRings() {
        for (RitualCircle ring : this.poolCircles) {
            ring.discard();
        }
        this.poolCircles.clear();
    }

    @Override
    public LivingEntity auraMob() {
        return this.witch.towerWitchMob();
    }

    @Override
    public AuraCircle auraCircle() {
        return this.aura;
    }

    @Override
    public void setAuraCircle(AuraCircle circle) {
        this.aura = circle;
    }

    @Override
    public int auraColor() {
        return AuraCircle.COLOR;
    }

    @Override
    public List<AuraEffect> auraEnemyEffects() {
        if (this.witch.towerWitchDifficulty() < 1) {
            return List.of();
        }
        if (this.curseEffects == null) {
            this.curseEffects = List.of(new AuraEffect(GoetyEffects.CURSED.get(), CURSE_DURATION, 0, false, false));
        }
        return this.curseEffects;
    }

    private int duration(TowerWitchSpell spell) {
        return switch (spell) {
            case VOLLEY -> this.shotCount * SHOT_LENGTH + 1;
            case BREW, DRINK -> 40;
            case SUMMON, DETONATE -> 30;
        };
    }

    public void abort() {
        if (this.casting != null) {
            this.stop();
        }
    }

    public void tick() {
        Mob mob = this.witch.towerWitchMob();
        this.tickAura();
        for (int i = 0; i < this.cooldowns.length; i++) {
            if (this.cooldowns[i] > 0) {
                this.cooldowns[i]--;
            }
        }
        if (this.globalCooldown > 0) {
            this.globalCooldown--;
        }
        if (this.fallDamageTimer > 0) {
            this.fallDamageTimer--;
        }
        if (this.fireDamageTimer > 0) {
            this.fireDamageTimer--;
        }
        for (int i = 0; i < this.drinkZero.length; i++) {
            if (this.drinkZero[i] > 0) {
                this.drinkZero[i]--;
            }
        }
        if (this.casting == null) {
            this.tickIdleAnim(mob);
            return;
        }
        switch (this.casting) {
            case VOLLEY -> this.tickThrowing();
            case BREW -> this.tickBrew(mob);
            case DRINK -> this.tickDrink(mob);
            case SUMMON -> this.tickSummon(mob);
            case DETONATE -> this.tickDetonate(mob);
        }
        if (this.casting != null && this.castTick >= this.duration(this.casting)) {
            this.stop();
        }
        this.castTick++;
    }

    private void tickThrowing() {
        int shot = this.castTick / SHOT_LENGTH;
        int phase = this.castTick % SHOT_LENGTH;
        if (shot >= this.shotCount) {
            return;
        }
        if (shot != this.shotIndex) {
            this.shotIndex = shot;
            this.firedShot = false;
            this.witch.towerWitchBumpAnimSeq();
            this.witch.towerWitchSetAnim(ANIM_THROW);
            TowerWitchBrew brew = this.volleyBrews.get(shot);
            this.witch.towerWitchSetBottle(brew.kind, brew.giant, brew.color);
        }
        if (phase == THROW_EVENT - THROW_SOUND_LEAD) {
            this.playThrowSound(false);
        }
        if (phase == THROW_EVENT && !this.firedShot) {
            this.firedShot = true;
            this.throwBottle(this.volleyBrews.get(shot));
        }
        if (phase == 20) {
            this.witch.towerWitchSetBottle(TowerWitchBrew.NONE, (byte) 0, 0);
        }
    }

    private void tickBrew(Mob mob) {
        if (this.castTick == 0 && this.currentBrew != null) {
            this.witch.towerWitchSetBottle(this.currentBrew.kind, (byte) 1, this.currentBrew.color);
        }
        if (this.castTick == GIANT_EVENT - THROW_SOUND_LEAD) {
            this.playThrowSound(true);
        }
        if (this.castTick == GIANT_EVENT && this.currentBrew != null) {
            this.throwBottle(this.currentBrew);
        }
        if (this.castTick == GIANT_EVENT + 2) {
            this.witch.towerWitchSetBottle(TowerWitchBrew.NONE, (byte) 0, 0);
        }
    }

    private void tickDrink(Mob mob) {
        if (this.castTick == 0) {
            AttributeInstance speed = mob.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) {
                speed.removeModifier(DRINK_SPEED);
                speed.addTransientModifier(DRINK_SPEED);
            }
            this.witch.towerWitchSetBottle(TowerWitchBrew.BREW, (byte) 0,
                    this.drink != null ? this.drink.color() : 0xFFFFFF);
            this.play(mob, ModSounds.TOWER_WITCH_DRINK.get(), 1.0F, 1.0F);
        }
        if (this.castTick >= DRINK_EVENT && !this.drinkApplied && this.drink != null) {
            this.drinkApplied = true;
            this.drinkZero[this.drink.type.ordinal()] = this.scaleCooldown(this.drink.type.zeroTicks,
                    this.witch.towerWitchDifficulty());
            if (this.drink.effect != null) {
                mob.addEffect(new MobEffectInstance(this.drink.effect));
            }
            if (this.drink.brew != null) {
                this.drink.brew.getEffect().applyInstantenousEffect(mob, mob, mob,
                        this.drink.brew.getAmplifier(), 1.0D);
            }
        }
        if (this.castTick == 36) {
            this.witch.towerWitchSetBottle(TowerWitchBrew.NONE, (byte) 0, 0);
        }
    }

    private void tickSummon(Mob mob) {
        if (mob.level() instanceof ServerLevel server && this.castTick < SUMMON_EVENT) {
            this.summonWindUp(server, mob);
        }
        if (this.castTick == SUMMON_EVENT) {
            this.summon(mob);
            this.play(mob, ModSounds.TOWER_WITCH_SUMMON.get(), 1.0F, 1.0F);
            if (mob.level() instanceof ServerLevel server) {
                this.summonBurst(server, mob);
            }
        }
    }

    private void summonWindUp(ServerLevel server, Mob mob) {
        for (WitchPotionPool pool : this.nearestPools(mob, 16.0D, 2)) {
            ColorUtil color = new ColorUtil(pool.getColor());
            double base = this.castTick * 0.55D + pool.getId() * 0.7D;
            double radius = 0.35D + 0.05D * (this.castTick % 10);
            for (int i = 0; i < 3; i++) {
                double angle = base + i * 2.0943951D;
                server.sendParticles(
                        new net.minecraft.core.particles.DustParticleOptions(
                                new org.joml.Vector3f(color.red(), color.green(), color.blue()), 1.3F),
                        pool.getX() + Math.cos(angle) * radius, pool.getY() + 0.15D + 0.18D * i,
                        pool.getZ() + Math.sin(angle) * radius, 1, 0.0D, 0.35D, 0.0D, 0.0D);
            }
            server.sendParticles(ParticleTypes.WITCH, pool.getX(), pool.getY() + 0.35D, pool.getZ(), 2,
                    0.3D, 0.25D, 0.3D, 0.02D);
        }
    }

    private void summonBurst(ServerLevel server, Mob mob) {
        for (WitchPotionPool pool : this.nearestPools(mob, 16.0D, 2)) {
            ColorUtil color = new ColorUtil(pool.getColor());
            float radius = Math.max(1.0F, pool.radius());
            server.sendParticles(new SphereExplodeParticleOption(color.red(), color.green(), color.blue(),
                    radius * 1.4F, 1), pool.getX(), pool.getY() + 0.3D, pool.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            server.sendParticles(new FoggyCloudParticleOption(color, radius * 1.1F, 1),
                    pool.getX(), pool.getY() + 0.35D, pool.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            server.sendParticles(ParticleTypes.WITCH, pool.getX(), pool.getY() + 0.4D, pool.getZ(),
                    28, radius * 0.25D, 0.45D, radius * 0.25D, 0.06D);
        }
    }

    private void tickDetonate(Mob mob) {
        if (this.castTick == 0) {
            this.play(mob, ModSounds.TOWER_WITCH_ATTACK.get(), 1.0F, 0.8F);
        }
        if (this.castTick == SUMMON_EVENT) {
            this.detonate(mob);
            this.play(mob, ModSounds.TOWER_WITCH_SUMMON.get(), 1.0F, 1.0F);
        }
    }

    private void stop() {
        Mob mob = this.witch.towerWitchMob();
        this.casting = null;
        this.currentBrew = null;
        this.drink = null;
        this.drinkApplied = false;
        this.shotIndex = -1;
        this.witch.towerWitchSetBottle(TowerWitchBrew.NONE, (byte) 0, 0);
        this.witch.towerWitchSetAnim(this.witch.towerWitchIdleAlert() ? ANIM_IDLE2 : ANIM_IDLE);
        this.witch.towerWitchBumpAnimSeq();
        this.idleTimer = 80 + mob.getRandom().nextInt(101);
        this.globalCooldown = 20;
        this.clearPoolRings();
        AttributeInstance speed = mob.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.removeModifier(DRINK_SPEED);
        }
    }

    private void tickIdleAnim(Mob mob) {
        boolean moving = mob.getDeltaMovement().horizontalDistanceSqr() > 0.0004D;
        int anim = this.witch.towerWitchAnim();
        if (moving) {
            if (anim != ANIM_WALK) {
                this.setIdleAnim(ANIM_WALK);
            }
            this.idleTimer = 60 + mob.getRandom().nextInt(81);
            return;
        }
        if (anim == ANIM_WALK) {
            this.setIdleAnim(this.pickIdle(mob));
            this.idleTimer = 80 + mob.getRandom().nextInt(101);
            return;
        }
        if (this.idleTimer > 0) {
            this.idleTimer--;
            return;
        }
        this.setIdleAnim(this.pickIdle(mob));
        this.idleTimer = 80 + mob.getRandom().nextInt(101);
    }

    private int pickIdle(Mob mob) {
        if (this.witch.towerWitchIdleAlert()) {
            return ANIM_IDLE2;
        }
        return mob.getRandom().nextFloat() < 0.40F ? ANIM_IDLE2 : ANIM_IDLE;
    }

    private void setIdleAnim(int anim) {
        if (this.witch.towerWitchAnim() == anim) {
            return;
        }
        this.witch.towerWitchSetAnim(anim);
        this.witch.towerWitchBumpAnimSeq();
    }

    private void throwBottle(TowerWitchBrew brew) {
        Mob mob = this.witch.towerWitchMob();
        if (!(mob.level() instanceof ServerLevel server)) {
            return;
        }
        WitchLargeBrew projectile = new WitchLargeBrew(ModEntityType.WITCH_LARGE_BREW.get(), server);
        projectile.setOwner(mob);
        projectile.setBrew(brew);
        Vec3 start = this.handPosition(mob, brew.giant != 0);
        Arc arc = solveArc(start, this.spreadAim(mob), THROW_SPEED, true);
        projectile.moveTo(start.x, start.y, start.z, yawOf(arc.dir()), pitchOf(arc.dir()));
        projectile.shoot(arc.dir().x, arc.dir().y, arc.dir().z, (float) arc.speed(), 0.0F);
        server.addFreshEntity(projectile);
    }

    private Vec3 handPosition(Mob mob, boolean giant) {
        float yaw = mob.yBodyRot * ((float) Math.PI / 180.0F);
        float scale = ITowerWitch.TOWER_WITCH_SCALE;
        double side = (giant ? -0.159D : 0.0D) * scale;
        double forward = (giant ? 1.633D : 1.130D) * scale;
        double up = (giant ? 1.292D : 0.878D) * scale;
        return mob.position()
                .add(-Mth.sin(yaw) * forward, up, Mth.cos(yaw) * forward)
                .add(Mth.cos(yaw) * side, 0.0D, Mth.sin(yaw) * side);
    }

    private Vec3 aimPoint(Mob mob) {
        LivingEntity target = mob.getTarget();
        if (target != null) {
            return target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
        }
        return mob.getEyePosition().add(mob.getLookAngle().scale(10.0D));
    }

    private Vec3 spreadAim(Mob mob) {
        Vec3 aim = this.aimPoint(mob);
        if (mob.getTarget() == null) {
            return aim;
        }
        double angle = mob.getRandom().nextDouble() * Math.PI * 2.0D;
        double distance = Math.sqrt(mob.getRandom().nextDouble()) * AIM_SPREAD;
        return aim.add(Math.cos(angle) * distance, 0.0D, Math.sin(angle) * distance);
    }

    private record Arc(Vec3 dir, double speed) {
    }

    private record Sample(Vec3 dir, double speed, double apex, double miss) {
    }

    private static Arc solveArc(Vec3 start, Vec3 target, double speed, boolean highest) {
        double dx = target.x - start.x;
        double dz = target.z - start.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        if (horizontal < 0.05D) {
            Vec3 delta = target.subtract(start);
            Vec3 dir = delta.lengthSqr() < 1.0E-6D ? new Vec3(0.0D, 1.0D, 0.0D) : delta.normalize();
            return new Arc(dir, speed);
        }
        double fx = dx / horizontal;
        double fz = dz / horizontal;
        Sample best = null;
        Sample fallback = null;
        double minSpeed = highest ? MIN_THROW_SPEED : speed;
        for (double angle = -30.0D; angle <= 80.0D; angle += 2.0D) {
            double rad = Math.toRadians(angle);
            double cos = Math.cos(rad);
            Vec3 dir = new Vec3(fx * cos, Math.sin(rad), fz * cos);
            for (double candidate = speed; candidate >= minSpeed - 1.0E-4D; candidate -= 0.05D) {
                Sample sample = sampleArc(start, target, dir, candidate);
                if (sample == null) {
                    continue;
                }
                if (fallback == null || sample.miss() < fallback.miss()) {
                    fallback = sample;
                }
                if (sample.miss() <= 0.9D) {
                    if (best == null || (highest ? sample.apex() > best.apex() : sample.apex() < best.apex())) {
                        best = sample;
                    }
                    break;
                }
            }
        }
        Sample chosen = best != null ? best : fallback;
        if (chosen != null) {
            return new Arc(chosen.dir(), chosen.speed());
        }
        return new Arc(new Vec3(fx, 0.25D, fz).normalize(), speed);
    }

    private static Sample sampleArc(Vec3 start, Vec3 target, Vec3 dir, double speed) {
        double vx = dir.x * speed;
        double vy = dir.y * speed;
        double vz = dir.z * speed;
        double px = start.x;
        double py = start.y;
        double pz = start.z;
        double apex = py;
        for (int tick = 0; tick < 200; tick++) {
            double prevY = py;
            px += vx;
            py += vy;
            pz += vz;
            vx *= PROJECTILE_DRAG;
            vy = vy * PROJECTILE_DRAG - PROJECTILE_GRAVITY;
            vz *= PROJECTILE_DRAG;
            apex = Math.max(apex, py);
            if (py <= target.y && prevY > target.y) {
                return new Sample(dir, speed, apex, Math.hypot(px - target.x, pz - target.z));
            }
            if (py < target.y - 8.0D) {
                return null;
            }
        }
        return null;
    }

    private static float yawOf(Vec3 dir) {
        return (float) (Mth.atan2(-dir.x, dir.z) * (180.0D / Math.PI));
    }

    private static float pitchOf(Vec3 dir) {
        return (float) (-Mth.atan2(dir.y, Math.sqrt(dir.x * dir.x + dir.z * dir.z)) * (180.0D / Math.PI));
    }

    private void summon(Mob mob) {
        if (!(mob.level() instanceof ServerLevel server)) {
            return;
        }
        List<WitchPotionPool> pools = this.nearestPools(mob, 16.0D, 2);
        if (pools.isEmpty()) {
            return;
        }
        int level = this.witch.towerWitchDifficulty();
        float attack = 4.0F * this.witch.towerWitchMultiplier();
        for (WitchPotionPool pool : pools) {
            int count = this.slimeCount(level, mob);
            int size = this.slimeSize(pool.radius(), level);
            for (int i = 0; i < count; i++) {
                CorruptedSlime slime = ModEntityType.CORRUPTED_SLIME.get().create(server);
                if (slime == null) {
                    continue;
                }
                double dx = pool.getX() + (mob.getRandom().nextDouble() - 0.5D) * 0.8D;
                double dz = pool.getZ() + (mob.getRandom().nextDouble() - 0.5D) * 0.8D;
                slime.moveTo(dx, pool.getY() + 0.2D, dz, mob.getRandom().nextFloat() * 360.0F, 0.0F);
                slime.setSize(size, true);
                slime.setTrueOwner(mob);
                slime.setLimitedLife(1200);
                MobUtil.setBaseAttributes(slime.getAttribute(Attributes.ATTACK_DAMAGE), attack);
                slime.finalizeSpawn(server, server.getCurrentDifficultyAt(pool.blockPosition()),
                        MobSpawnType.MOB_SUMMONED, null, null);
                if (mob.getTarget() != null) {
                    slime.setTarget(mob.getTarget());
                }
                server.addFreshEntity(slime);
                server.sendParticles(ParticleTypes.FLAME, slime.getX(), slime.getY() + 0.5D, slime.getZ(), 8,
                        0.3D, 0.3D, 0.3D, 0.02D);
            }
        }
    }

    private int slimeCount(int level, Mob mob) {
        if (level <= 1) {
            return 1;
        }
        if (level >= 6) {
            return 2;
        }
        float chance = level <= 3 ? 1.0F / 3.0F : 2.0F / 3.0F;
        return mob.getRandom().nextFloat() < chance ? 2 : 1;
    }

    private int slimeSize(float radius, int level) {
        int tier = radius >= 3.5F ? 4 : (radius >= 2.5F ? 3 : 2);
        return Mth.clamp(tier + level / 3, 1, 4);
    }

    private void detonate(Mob mob) {
        if (!(mob.level() instanceof ServerLevel server)) {
            return;
        }
        float mult = this.witch.towerWitchMultiplier();
        List<CorruptedSlime> slimes = this.ownedSlimes(mob);
        for (CorruptedSlime slime : slimes) {
            int size = Mth.clamp(slime.getSize(), 1, 4);
            float[] row = DETONATE[size];
            float radius = row[1];
            for (LivingEntity living : server.getEntitiesOfClass(LivingEntity.class,
                    slime.getBoundingBox().inflate(radius))) {
                if (living == mob || MobUtil.areAllies(mob, living)) {
                    continue;
                }
                double distance = living.distanceTo(slime);
                if (distance > radius) {
                    continue;
                }
                float damage = row[0] * mult * (float) (1.0D - 0.5D * distance / radius);
                living.hurt(ModDamageSource.acid(slime, mob), damage);
            }
            ColorUtil color = new ColorUtil(TowerWitchBrews.POISON_COLOR);
            float burst = radius * 1.2F;
            server.playSound(null, slime.getX(), slime.getY(), slime.getZ(), ModSounds.BREW_POOL_ACID.get(),
                    SoundSource.HOSTILE, 1.0F, 1.0F);
            server.sendParticles(new SphereExplodeParticleOption(color.red(), color.green(), color.blue(), burst, 1),
                    slime.getX(), slime.getY() + size * 0.25D, slime.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            server.sendParticles(new CircleExplodeParticleOption(color.red(), color.green(), color.blue(), burst, 1),
                    slime.getX(), slime.getY() + 0.1D, slime.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            server.sendParticles(new FoggyCloudParticleOption(color, burst * 0.6F, 1),
                    slime.getX(), slime.getY() + 0.4D, slime.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            server.sendParticles(ParticleTypes.WITCH, slime.getX(), slime.getY() + 0.5D, slime.getZ(),
                    32, radius * 0.4D, 0.5D, radius * 0.4D, 0.08D);
            server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, slime.getX(), slime.getY() + 0.4D, slime.getZ(),
                    10, radius * 0.25D, 0.3D, radius * 0.25D, 0.01D);
            WitchPotionPool residue = new WitchPotionPool(ModEntityType.WITCH_POTION_POOL.get(), server);
            residue.setSubType(WitchPotionPool.RESIDUE);
            residue.setPos(slime.getX(), slime.getY(), slime.getZ());
            residue.setOwner(mob);
            residue.setRadius(row[2]);
            residue.setDamage(row[3] * mult);
            residue.setInvTime(-1);
            residue.setDuration((int) row[4]);
            residue.setColor(TowerWitchBrews.POISON_COLOR);
            residue.setSoundEvent(ModSounds.BREW_POOL_ACID.get());
            residue.setExplodeEffect(false);
            server.addFreshEntity(residue);
            slime.discard();
        }
    }

    public List<CorruptedSlime> ownedSlimes(Mob mob) {
        return mob.level().getEntitiesOfClass(CorruptedSlime.class, mob.getBoundingBox().inflate(128.0D),
                slime -> slime.isAlive() && slime.getTrueOwner() == mob);
    }

    public List<WitchPotionPool> nearestPools(Mob mob, double range, int limit) {
        List<WitchPotionPool> pools = mob.level().getEntitiesOfClass(WitchPotionPool.class,
                mob.getBoundingBox().inflate(range),
                pool -> pool.getSubType() != WitchPotionPool.RESIDUE && pool.getOwner() == mob);
        pools.sort((a, b) -> Double.compare(a.distanceToSqr(mob), b.distanceToSqr(mob)));
        if (pools.size() > limit) {
            return new ArrayList<>(pools.subList(0, limit));
        }
        return pools;
    }

    private boolean ready(TowerWitchSpell spell) {
        return this.cooldowns[spell.ordinal()] <= 0;
    }

    private int scaleCooldown(int cooldown, int level) {
        return Math.max(1, (int) (cooldown * (1.0F - 0.05F * level)));
    }

    private int drinkCooldown(int level) {
        return Math.max(DRINK_COOLDOWN_MIN, Math.round(DRINK_COOLDOWN * (1.0F - 0.10F * level)));
    }

    private void refillBag() {
        this.bag.clear();
        this.bag.add(TowerWitchSpell.VOLLEY);
        this.bag.add(TowerWitchSpell.BREW);
        if (this.drinkReady()) {
            this.bag.add(TowerWitchSpell.DRINK);
        }
        Collections.shuffle(this.bag, new java.util.Random(this.witch.towerWitchMob().getRandom().nextLong()));
    }

    private void playThrowSound(boolean giant) {
        Mob mob = this.witch.towerWitchMob();
        this.play(mob, giant ? ModSounds.TOWER_WITCH_ATTACK.get() : ModSounds.TOWER_WITCH_THROW.get(), 1.0F, 1.0F);
    }

    private void play(Mob mob, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        mob.level().playSound(null, mob.getX(), mob.getY(), mob.getZ(), sound, SoundSource.HOSTILE, volume, pitch);
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        CompoundTag data = new CompoundTag();
        for (int i = 0; i < this.cooldowns.length; i++) {
            data.putInt("Cd" + i, this.cooldowns[i]);
        }
        data.putInt("Global", this.globalCooldown);
        data.putInt("Fall", this.fallDamageTimer);
        data.putInt("Fire", this.fireDamageTimer);
        for (int i = 0; i < this.drinkZero.length; i++) {
            data.putInt("Drink" + i, this.drinkZero[i]);
        }
        tag.put("TowerWitchCaster", data);
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        if (!tag.contains("TowerWitchCaster")) {
            return;
        }
        CompoundTag data = tag.getCompound("TowerWitchCaster");
        for (int i = 0; i < this.cooldowns.length; i++) {
            this.cooldowns[i] = data.getInt("Cd" + i);
        }
        this.globalCooldown = data.getInt("Global");
        this.fallDamageTimer = data.getInt("Fall");
        this.fireDamageTimer = data.getInt("Fire");
        for (int i = 0; i < this.drinkZero.length; i++) {
            this.drinkZero[i] = data.getInt("Drink" + i);
        }
    }
}
