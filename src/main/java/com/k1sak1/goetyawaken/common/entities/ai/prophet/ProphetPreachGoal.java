package com.k1sak1.goetyawaken.common.entities.ai.prophet;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.client.particles.WindGatherParticleOption;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.illager.Neollager;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import com.k1sak1.goetyawaken.common.entities.ally.illager.ProphetServant;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class ProphetPreachGoal extends Goal {

    private static final int PREACH_DURATION = 900;
    private static final int COOLDOWN = 24000;
    private static final int COOLDOWN_INTERRUPTED = 12000;
    private static final int MAX_LISTENERS = 12;
    private static final double RECRUIT_RADIUS = 32.0D;
    private static final double MAIN_LISTENER_RADIUS = 16.0D;
    private static final double OWNER_RADIUS = 32.0D;
    private static final double APPROACH_DISTANCE = 3.0D;
    private static final double GATHER_DISTANCE = 3.0D;
    private static final int APPROACH_TIMEOUT = 200;
    private static final int ANIMATION_IDLE_TICKS = 40;
    private static final int SPELL_ANIMATION_TICKS = 57;
    private static final int SUMMON_ANIMATION_TICKS = 111;
    private static final int PRAY_ANIMATION_TICKS = 40;
    private static final double FULL_SUCCEED_CHANCE = 0.7D;
    private static final double RING_HEIGHT = 16.0D;
    private static final float RING_RADIUS = 4.0F;
    private static final DustParticleOptions DARK_RED_DUST =
            new DustParticleOptions(new Vector3f(0.5F, 0.02F, 0.02F), 1.0F);

    private final ProphetServant prophet;
    private final List<LivingEntity> listeners = new ArrayList<>();
    private final Map<LivingEntity, Integer> heardTicks = new IdentityHashMap<>();
    @Nullable
    private LivingEntity mainListener;
    private int approachTicks;
    private int preachTicks;
    private int animationTicksLeft;
    private int idleTicksLeft;
    private int nextScanTick;
    private boolean sermonStarted;
    private boolean completed;

    public ProphetPreachGoal(ProphetServant prophet) {
        this.prophet = prophet;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.isAvailable() || this.prophet.tickCount < this.nextScanTick) {
            return false;
        }
        this.nextScanTick = this.prophet.tickCount + 20;
        LivingEntity candidate = this.findNearestListener(RECRUIT_RADIUS);
        if (candidate == null) {
            return false;
        }
        this.mainListener = candidate;
        return this.canReach(candidate);
    }

    @Override
    public boolean canContinueToUse() {
        if (this.mainListener == null || this.prophet.isRemoved() || !this.prophet.isAlive()) {
            return false;
        }
        return this.isAvailable();
    }

    private boolean isAvailable() {
        LivingEntity owner = this.prophet.getTrueOwner();
        if (owner == null) {
            return false;
        }
        if (this.prophet.distanceToSqr(owner) > OWNER_RADIUS * OWNER_RADIUS || this.prophet.preachCooldown() > 0) {
            return false;
        }
        if (this.prophet.getTradingPlayer() != null || this.prophet.isAggressive()) {
            return false;
        }
        if (this.prophet.getTarget() != null || this.prophet.hurtTime > 0) {
            return false;
        }
        return !this.prophet.isTransforming();
    }

    @Override
    public void start() {
        this.listeners.clear();
        this.heardTicks.clear();
        this.approachTicks = 0;
        this.preachTicks = 0;
        this.animationTicksLeft = 0;
        this.idleTicksLeft = ANIMATION_IDLE_TICKS;
        this.sermonStarted = false;
        this.completed = false;
        this.lookAtMainListener();
        if (this.mainListener != null) {
            this.prophet.getNavigation().moveTo(this.mainListener, 0.7D);
        }
    }

    @Override
    public void tick() {
        if (this.sermonStarted) {
            this.tickSermon();
        } else {
            this.tickApproach();
        }
    }

    private void tickApproach() {
        if (this.mainListener == null || !this.isEligible(this.mainListener)) {
            this.stop();
            return;
        }
        this.lookAtMainListener();
        if (this.prophet.distanceToSqr(this.mainListener) <= APPROACH_DISTANCE * APPROACH_DISTANCE) {
            this.beginSermon();
            return;
        }
        if (++this.approachTicks % 20 == 0) {
            this.prophet.getNavigation().moveTo(this.mainListener, 0.7D);
        }
        if (this.approachTicks > APPROACH_TIMEOUT) {
            this.stop();
        }
    }

    private void beginSermon() {
        this.sermonStarted = true;
        this.prophet.setPreaching(true);
        this.prophet.getNavigation().stop();
        this.prophet.prophetSetAnimation(IProphet.PROPHET_IDLE);
        this.prophet.playSound(com.k1sak1.goetyawaken.init.ModSounds.PROPHET_IDLE.get(), 1.2F, 0.9F);
        this.addListener(this.mainListener);
        this.recruitListeners();
    }

    private void tickSermon() {
        ++this.preachTicks;
        this.lookAtMainListener();
        this.updateListeners();
        this.updateMainListener();
        if (this.mainListener == null) {
            this.stop();
            return;
        }
        if (this.preachTicks % 10 == 0) {
            this.recruitListeners();
        }
        this.spawnAuraParticles();
        this.tickAnimation();
        if (this.preachTicks >= PREACH_DURATION) {
            this.completed = true;
            this.resolve();
            this.stop();
        }
    }

    private void tickAnimation() {
        if (this.animationTicksLeft > 0) {
            if (--this.animationTicksLeft == 0) {
                this.prophet.prophetSetAnimation(IProphet.PROPHET_IDLE);
            }
            return;
        }
        if (--this.idleTicksLeft <= 0) {
            this.playRandomAnimation();
        }
    }

    private void playRandomAnimation() {
        switch (this.prophet.getRandom().nextInt(3)) {
            case 0 -> {
                this.prophet.prophetSetAnimation(IProphet.PROPHET_SPELL);
                this.prophet.playSound(ModSounds.APOSTLE_CAST_SPELL.get(), 1.0F, 0.9F);
                this.animationTicksLeft = SPELL_ANIMATION_TICKS;
            }
            case 1 -> {
                this.prophet.prophetSetAnimation(IProphet.PROPHET_PRAY);
                this.prophet.playSound(com.k1sak1.goetyawaken.init.ModSounds.PROPHET_IDLE.get(), 1.2F, 0.9F);
                this.animationTicksLeft = PRAY_ANIMATION_TICKS;
            }
            default -> {
                this.prophet.prophetSetAnimation(IProphet.PROPHET_SUMMON);
                this.prophet.playSound(ModSounds.APOSTLE_CAST_SPELL.get(), 1.0F, 0.75F);
                this.animationTicksLeft = SUMMON_ANIMATION_TICKS;
            }
        }
        this.idleTicksLeft = ANIMATION_IDLE_TICKS;
    }

    private void updateListeners() {
        Iterator<LivingEntity> iterator = this.listeners.iterator();
        while (iterator.hasNext()) {
            LivingEntity listener = iterator.next();
            if (!this.isListenerValid(listener)) {
                iterator.remove();
                this.heardTicks.remove(listener);
                continue;
            }
            this.heardTicks.merge(listener, 1, Integer::sum);
            Mob mob = (Mob) listener;
            if (this.prophet.distanceToSqr(listener) > GATHER_DISTANCE * GATHER_DISTANCE) {
                if (mob.getNavigation().isDone() || mob.tickCount % 10 == 0) {
                    mob.getNavigation().moveTo(this.prophet, 1.0D);
                }
            } else {
                mob.getNavigation().stop();
            }
            mob.getLookControl().setLookAt(this.prophet, 30.0F, 30.0F);
        }
    }

    private void updateMainListener() {
        if (this.mainListener != null && this.listeners.contains(this.mainListener)) {
            return;
        }
        this.mainListener = null;
        double nearestDistance = MAIN_LISTENER_RADIUS * MAIN_LISTENER_RADIUS;
        for (LivingEntity listener : this.listeners) {
            double distance = this.prophet.distanceToSqr(listener);
            if (distance <= nearestDistance) {
                nearestDistance = distance;
                this.mainListener = listener;
            }
        }
    }

    private boolean isListenerValid(LivingEntity listener) {
        if (!listener.isAlive() || listener.isRemoved() || listener.hurtTime > 0) {
            return false;
        }
        if (!this.isEligible(listener)) {
            return false;
        }
        return this.prophet.distanceToSqr(listener) <= RECRUIT_RADIUS * RECRUIT_RADIUS;
    }

    private boolean isEligible(LivingEntity entity) {
        if (entity == this.prophet || entity == this.prophet.getTrueOwner() || entity.isBaby()) {
            return false;
        }
        if (entity instanceof Villager || entity instanceof WanderingTrader) {
            return true;
        }
        if (entity instanceof Neollager neollager) {
            return MobUtil.areAllies(this.prophet, neollager) && !neollager.isTraining();
        }
        return false;
    }

    private void recruitListeners() {
        if (this.listeners.size() >= MAX_LISTENERS) {
            return;
        }
        List<LivingEntity> candidates = this.prophet.level().getEntitiesOfClass(LivingEntity.class,
                this.prophet.getBoundingBox().inflate(RECRUIT_RADIUS), this::isEligible);
        for (LivingEntity candidate : candidates) {
            if (this.listeners.size() >= MAX_LISTENERS) {
                break;
            }
            if (this.listeners.contains(candidate)) {
                continue;
            }
            this.addListener(candidate);
            ((Mob) candidate).getLookControl().setLookAt(this.prophet);
        }
    }

    private void addListener(@Nullable LivingEntity listener) {
        if (listener == null || this.listeners.contains(listener)) {
            return;
        }
        this.listeners.add(listener);
        this.heardTicks.put(listener, 0);
    }

    private void spawnAuraParticles() {
        if (!(this.prophet.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        ParticleOptions cloud = (ParticleOptions) ModParticleTypes.SPELL_CLOUD.get();
        Vec3 sky = this.prophet.position().add(0.0D, RING_HEIGHT, 0.0D);
        ServerParticleUtil.addReverseVisualAuraParticles(serverLevel, cloud, sky, RING_RADIUS / 2.0F);
        ServerParticleUtil.addVisibleAuraParticles(serverLevel, cloud, sky, RING_RADIUS);
        this.spawnProphetWind(serverLevel);
        for (LivingEntity listener : this.listeners) {
            this.spawnListenerAura(serverLevel, listener);
        }
    }

    private void spawnProphetWind(ServerLevel serverLevel) {
        for (int i = 0; i < 2; ++i) {
            double angle = serverLevel.getRandom().nextDouble() * Math.PI * 2.0D;
            double distance = 1.5D + serverLevel.getRandom().nextDouble() * 1.5D;
            double x = this.prophet.getX() + Math.cos(angle) * distance;
            double z = this.prophet.getZ() + Math.sin(angle) * distance;
            double y = this.prophet.getY() + 0.2D
                    + serverLevel.getRandom().nextDouble() * this.prophet.getBbHeight();
            ColorUtil color = serverLevel.getRandom().nextInt(3) == 0 ? ColorUtil.BLACK : ColorUtil.DARK_RED;
            serverLevel.sendParticles(new WindGatherParticleOption(color, 4, 0.15F, 40, this.prophet.getId()),
                    x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private void spawnListenerAura(ServerLevel serverLevel, LivingEntity listener) {
        double ringAngle = listener.tickCount * 0.25D + listener.getId() * 0.7D;
        double x = listener.getX() + Math.cos(ringAngle) * 0.55D;
        double z = listener.getZ() + Math.sin(ringAngle) * 0.55D;
        serverLevel.sendParticles(DARK_RED_DUST, x, listener.getY() + 0.15D, z, 1, 0.0D, 0.01D, 0.0D, 0.0D);
        serverLevel.sendParticles(ParticleTypes.SMOKE, listener.getRandomX(0.45D),
                listener.getY() + 0.2D + listener.getRandom().nextDouble() * listener.getBbHeight(),
                listener.getRandomZ(0.45D), 1, 0.0D, 0.02D, 0.0D, 0.01D);
        if (listener.tickCount % 5 == 0) {
            serverLevel.sendParticles(ParticleTypes.CRIMSON_SPORE, listener.getRandomX(0.5D),
                    listener.getY() + 0.5D + listener.getRandom().nextDouble() * 0.8D,
                    listener.getRandomZ(0.5D), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private void resolve() {
        if (!(this.prophet.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        LivingEntity owner = this.prophet.getTrueOwner();
        if (owner == null) {
            return;
        }
        Player player = owner instanceof Player playerOwner ? playerOwner : null;
        for (LivingEntity listener : new ArrayList<>(this.listeners)) {
            if (!listener.isAlive() || listener.isRemoved()) {
                continue;
            }
            int heard = Math.min(PREACH_DURATION, this.heardTicks.getOrDefault(listener, 0));
            double failChance = 1.0D - FULL_SUCCEED_CHANCE * ((double) heard / (double) PREACH_DURATION);
            if (this.prophet.getRandom().nextDouble() < failChance) {
                continue;
            }
            EntityType conversion = this.pickConversion(listener);
            if (conversion == null) {
                continue;
            }
            Entity converted = MobUtil.convertTo(listener, conversion, false, player);
            if (converted instanceof IOwned owned) {
                owned.setTrueOwner(owner);
            }
            if (converted instanceof Mob mob) {
                mob.setYRot(listener.getYRot());
                mob.setYHeadRot(listener.getYHeadRot());
                mob.spawnAnim();
                serverLevel.playSound(null, mob.getX(), mob.getY(), mob.getZ(),
                        SoundEvents.ZOMBIE_VILLAGER_CURE, mob.getSoundSource(), 1.0F, 1.0F);
            }
        }
    }

    @Nullable
    private EntityType pickConversion(LivingEntity listener) {
        if (listener instanceof WanderingTrader) {
            return this.pick(ModEntityType.MAVERICK_SERVANT.get(), ModEntityType.REPROBATE_SERVANT.get(),
                    ModEntityType.HERETIC_SERVANT.get());
        }
        if (listener instanceof Neollager neollager && neollager.isMagic()) {
            return this.pick(ModEntityType.HERETIC_SERVANT.get(), ModEntityType.WARLOCK_SERVANT.get(),
                    ModEntityType.WITCH_SERVANT.get(), ModEntityType.MAVERICK_SERVANT.get(),
                    ModEntityType.REPROBATE_SERVANT.get());
        }
        if (listener instanceof Villager || listener instanceof Neollager) {
            return this.pick(ModEntityType.WARLOCK_SERVANT.get(), ModEntityType.WITCH_SERVANT.get(),
                    ModEntityType.HERETIC_SERVANT.get());
        }
        return null;
    }

    private EntityType pick(EntityType... types) {
        return types[this.prophet.getRandom().nextInt(types.length)];
    }

    @Nullable
    private LivingEntity findNearestListener(double radius) {
        List<LivingEntity> candidates = this.prophet.level().getEntitiesOfClass(LivingEntity.class,
                this.prophet.getBoundingBox().inflate(radius), this::isEligible);
        LivingEntity nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (LivingEntity candidate : candidates) {
            double distance = this.prophet.distanceToSqr(candidate);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = candidate;
            }
        }
        return nearest;
    }

    private boolean canReach(LivingEntity listener) {
        var path = this.prophet.getNavigation().createPath(listener, 1);
        return path != null && path.canReach();
    }

    private void lookAtMainListener() {
        if (this.mainListener != null) {
            this.prophet.getLookControl().setLookAt(this.mainListener);
        }
    }

    @Override
    public void stop() {
        if (this.sermonStarted) {
            this.prophet.setPreaching(false);
            this.prophet.setPreachCooldown(this.completed ? COOLDOWN : COOLDOWN_INTERRUPTED);
            this.prophet.prophetResetAnimationToIdle();
        }
        this.listeners.clear();
        this.heardTicks.clear();
        this.mainListener = null;
        this.animationTicksLeft = 0;
        this.idleTicksLeft = ANIMATION_IDLE_TICKS;
        this.sermonStarted = false;
        this.completed = false;
    }
}
