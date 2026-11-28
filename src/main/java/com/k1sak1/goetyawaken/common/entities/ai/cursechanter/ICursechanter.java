package com.k1sak1.goetyawaken.common.entities.ai.cursechanter;

import com.Polarice3.Goety.api.entities.IAnimated;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.common.particle.SoulStreamParticleOption;
import com.k1sak1.goetyawaken.common.entities.projectiles.CursechanterPage;
import com.k1sak1.goetyawaken.common.mobenchant.CursechanterCursePool;
import com.k1sak1.goetyawaken.common.mobenchant.CursechanterEnchantPool;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantCapability;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantEventHandler;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantType;
import com.k1sak1.goetyawaken.common.network.server.SEnchantLinkPacket;
import com.k1sak1.goetyawaken.config.AttributesConfig;
import com.k1sak1.goetyawaken.init.ModSounds;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public interface ICursechanter extends IAnimated, RangedAttackMob {

    String IDLE = "idle";
    String ATTACK = "attack";
    String RANGE_ATTACK = "range_attack";
    String CELEBRATE = "celebrate";
    String CAST_ENCHANT = "cast_enchant";
    String CAST_CURSE = "cast_curse";

    int ANIMATION_IDLE = 0;
    int ANIMATION_ATTACK = 1;
    int ANIMATION_RANGE_ATTACK = 2;
    int ANIMATION_CELEBRATE = 3;
    int ANIMATION_CAST_ENCHANT = 4;
    int ANIMATION_CAST_CURSE = 5;

    int BUFF_CAST_TICKS = 84;
    int BUFF_APPLY_TICK = 37;
    int CURSE_CAST_TICKS = 94;
    int CURSE_APPLY_TICK = 60;
    int RANGED_CAST_TICKS = 36;
    int RANGED_APPLY_TICK = 13;
    int ENCHANT_COOLDOWN = 800;
    int CURSE_COOLDOWN = 400;
    int RANGED_COOLDOWN = 60;
    float RANGED_BASE_DAMAGE = 4.0F;
    int MELEE_END_TICKS = 21;
    int MELEE_HIT_TICK = 11;
    int TEMP_TICKS = 20;
    int BUFF_SEARCH_RANGE = 16;
    int CURSE_RANGE = 16;
    int LINK_RANGE = 32;
    double RANGED_RANGE = 16.0D;
    double MOVEMENT_SPEED = 0.35D;
    double MELEE_RANGE = 2.2D;

    Mob cursechanter();

    void setCasting(boolean casting);

    boolean isCasting();

    EntityDataAccessor<Integer> getAnimationDataAccessor();

    AnimationState getIdleAnimationState();

    AnimationState getAttackAnimationState();

    AnimationState getRangeAttackAnimationState();

    AnimationState getCelebrateAnimationState();

    AnimationState getCastEnchantAnimationState();

    AnimationState getCastCurseAnimationState();

    List<UUID> getBuffedTargets();

    int getEnchantCool();

    void setEnchantCool(int cool);

    int getCurseCool();

    void setCurseCool(int cool);

    int getRangedCool();

    void setRangedCool(int cool);

    boolean isAlliedTarget(LivingEntity entity);

    @Override
    default int getAnimationState(String animation) {
        if (IDLE.equals(animation)) {
            return ANIMATION_IDLE;
        }
        if (ATTACK.equals(animation)) {
            return ANIMATION_ATTACK;
        }
        if (RANGE_ATTACK.equals(animation)) {
            return ANIMATION_RANGE_ATTACK;
        }
        if (CELEBRATE.equals(animation)) {
            return ANIMATION_CELEBRATE;
        }
        if (CAST_ENCHANT.equals(animation)) {
            return ANIMATION_CAST_ENCHANT;
        }
        if (CAST_CURSE.equals(animation)) {
            return ANIMATION_CAST_CURSE;
        }
        return ANIMATION_IDLE;
    }

    @Override
    default List<AnimationState> getAllAnimations() {
        List<AnimationState> list = new ArrayList<>();
        list.add(getIdleAnimationState());
        list.add(getAttackAnimationState());
        list.add(getRangeAttackAnimationState());
        list.add(getCelebrateAnimationState());
        list.add(getCastEnchantAnimationState());
        list.add(getCastCurseAnimationState());
        return list;
    }

    @Override
    default void setAnimationState(int id) {
        cursechanter().getEntityData().set(getAnimationDataAccessor(), id);
    }

    @Override
    default int getCurrentAnimation() {
        return cursechanter().getEntityData().get(getAnimationDataAccessor());
    }

    default void handleAnimationUpdate(EntityDataAccessor<?> key) {
        if (!getAnimationDataAccessor().equals(key) || !cursechanter().level().isClientSide) {
            return;
        }
        List<AnimationState> states = getAllAnimations();
        int id = getCurrentAnimation();
        if (id >= 0 && id < states.size()) {
            AnimationState state = states.get(id);
            if (id == ANIMATION_IDLE) {
                state.startIfStopped(cursechanter().tickCount);
            } else {
                state.start(cursechanter().tickCount);
            }
            stopMostAnimation(state);
        }
    }

    default void clientAnimationTick() {
        if (!cursechanter().level().isClientSide) {
            return;
        }
        getIdleAnimationState().animateWhen(
                isCurrentAnimation(IDLE) && !cursechanter().walkAnimation.isMoving(),
                cursechanter().tickCount);
    }

    default void serverAnimationTick() {
        if (cursechanter().level().isClientSide) {
            return;
        }
        if (isCelebratingNow()) {
            if (getCurrentAnimation() == ANIMATION_IDLE) {
                setAnimationState(ANIMATION_CELEBRATE);
            }
        } else if (getCurrentAnimation() == ANIMATION_CELEBRATE) {
            setAnimationState(ANIMATION_IDLE);
        }
    }

    default void cursechanterTick() {
        if (cursechanter().level().isClientSide) {
            return;
        }
        if (getEnchantCool() > 0) {
            setEnchantCool(getEnchantCool() - 1);
        }
        if (getCurseCool() > 0) {
            setCurseCool(getCurseCool() - 1);
        }
        if (getRangedCool() > 0) {
            setRangedCool(getRangedCool() - 1);
        }
        if (cursechanter().level() instanceof ServerLevel serverLevel) {
            Iterator<UUID> iterator = getBuffedTargets().iterator();
            while (iterator.hasNext()) {
                Entity entity = serverLevel.getEntity(iterator.next());
                if (!(entity instanceof LivingEntity living)
                        || !living.isAlive()
                        || living.distanceToSqr(cursechanter()) > (double) LINK_RANGE * LINK_RANGE) {
                    iterator.remove();
                }
            }
        }
    }

    default boolean isCelebratingNow() {
        return cursechanter() instanceof Raider raider && raider.isCelebrating();
    }

    default boolean isPerformingAction() {
        return getCurrentAnimation() != ANIMATION_IDLE;
    }

    default boolean isCrossedArmsAnimation() {
        int animation = getCurrentAnimation();
        return animation == ANIMATION_IDLE || animation == ANIMATION_ATTACK;
    }

    default int getMaxBuffedTargets() {
        return AttributesConfig.CursechanterMaxLinkedTargets.get();
    }

    default boolean isExcludedTarget(LivingEntity target) {
        return Config.CURSECHANTER_EXCLUDED_ENTITIES.get()
                .contains(EntityType.getKey(target.getType()).toString());
    }

    default boolean canBuff(LivingEntity target) {
        if (target == null || target == cursechanter() || target.isRemoved() || !target.isAlive()) {
            return false;
        }
        if (isExcludedTarget(target) || !isAlliedTarget(target)) {
            return false;
        }
        if (!cursechanter().hasLineOfSight(target)) {
            return false;
        }
        if (cursechanter().distanceToSqr(target) > (double) BUFF_SEARCH_RANGE * BUFF_SEARCH_RANGE) {
            return false;
        }
        return CursechanterEnchantPool.canEnchant(target);
    }

    default boolean canCurse(LivingEntity target) {
        if (target == null || target == cursechanter() || target.isRemoved() || !target.isAlive()) {
            return false;
        }
        if (isExcludedTarget(target) || isAlliedTarget(target)) {
            return false;
        }
        if (!cursechanter().hasLineOfSight(target)) {
            return false;
        }
        if (cursechanter().distanceToSqr(target) > (double) CURSE_RANGE * CURSE_RANGE) {
            return false;
        }
        return CursechanterCursePool.canCurse(target);
    }

    default LivingEntity findBuffTarget() {
        List<LivingEntity> candidates = cursechanter().level().getEntitiesOfClass(LivingEntity.class,
                cursechanter().getBoundingBox().inflate(BUFF_SEARCH_RANGE, 4.0D, BUFF_SEARCH_RANGE),
                this::canBuff);
        if (candidates.isEmpty()) {
            return null;
        }
        List<LivingEntity> unenchanted = candidates.stream()
                .filter(living -> {
                    MobEnchantCapability cap = MobEnchantEventHandler.getCapability(living);
                    return cap == null || !cap.hasMobEnchantment();
                })
                .toList();
        List<LivingEntity> pool = unenchanted.isEmpty() ? candidates : unenchanted;
        return pool.get(cursechanter().getRandom().nextInt(pool.size()));
    }

    default LivingEntity findCurseTarget() {
        LivingEntity target = cursechanter().getTarget();
        return canCurse(target) ? target : null;
    }

    default void spawnBuffRunes(LivingEntity target) {
        if (!(cursechanter().level() instanceof ServerLevel serverLevel)) {
            return;
        }
        double y = target.getY() + 0.2D;
        for (int i = 0; i < 12; i++) {
            double angle = Math.PI * 2.0D * i / 12.0D;
            serverLevel.sendParticles(ModParticleTypes.RISING_ENCHANT.get(),
                    target.getX() + Math.cos(angle) * 0.85D, y,
                    target.getZ() + Math.sin(angle) * 0.85D,
                    0, 0.25F, 0.5F, 1.0F, 0.5D);
        }
    }

    default void spawnCurseRunes(LivingEntity target) {
        if (!(cursechanter().level() instanceof ServerLevel serverLevel)) {
            return;
        }
        double y = target.getY() + 0.2D;
        for (int i = 0; i < 12; i++) {
            double angle = Math.PI * 2.0D * i / 12.0D;
            serverLevel.sendParticles(ModParticleTypes.RISING_ENCHANT.get(),
                    target.getX() + Math.cos(angle) * 0.85D, y,
                    target.getZ() + Math.sin(angle) * 0.85D,
                    0, 0.9F, 0.12F, 0.15F, 0.5D);
        }
    }

    default Vec3 curseBandOrigin() {
        Mob mob = cursechanter();
        float yaw = mob.yBodyRot * Mth.DEG_TO_RAD;
        double forwardX = -Mth.sin(yaw);
        double forwardZ = Mth.cos(yaw);
        double sideX = -Mth.cos(yaw);
        double sideZ = -Mth.sin(yaw);
        return new Vec3(
                mob.getX() + forwardX * 0.5D + sideX * 0.3D,
                mob.getY() + mob.getBbHeight() * 0.65D,
                mob.getZ() + forwardZ * 0.5D + sideZ * 0.3D);
    }

    default void spawnCurseBands(LivingEntity target) {
        if (!(cursechanter().level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Vec3 origin = curseBandOrigin();
        for (int i = 0; i < 8; i++) {
            double startX = origin.x + (cursechanter().getRandom().nextDouble() - 0.5D) * 0.16D;
            double startY = origin.y + (cursechanter().getRandom().nextDouble() - 0.5D) * 0.16D;
            double startZ = origin.z + (cursechanter().getRandom().nextDouble() - 0.5D) * 0.16D;
            int width = 3 + cursechanter().getRandom().nextInt(3);
            float height = 0.1F + cursechanter().getRandom().nextFloat() * 0.08F;
            int life = 10 + cursechanter().getRandom().nextInt(4);
            serverLevel.sendParticles(
                    new SoulStreamParticleOption(0.06F, 0.03F, 0.09F, width, height, life, target.getId()),
                    startX, startY, startZ, 0, 0.0D, 0.0D, 0.0D, 0.5D);
        }
    }

    default void applyBuff(LivingEntity target) {
        if (cursechanter().level().isClientSide) {
            return;
        }
        CursechanterEnchantPool.EnchantResult result = CursechanterEnchantPool.pickEnchant(target,
                cursechanter().getRandom());
        if (result == null) {
            return;
        }
        MobEnchantCapability cap = MobEnchantEventHandler.getOrCreateCapability(target);
        if (cap == null) {
            return;
        }
        MobEnchantEventHandler.applyEnchantment(target, result.type(), result.level());
        cap.setTemporaryTicks(result.type(), TEMP_TICKS, cursechanter().getUUID());
        cap.setEnchanterUUID(cursechanter().getUUID());
        getBuffedTargets().add(target.getUUID());
        spawnBuffRunes(target);
        cursechanter().playSound(ModSounds.CURSECHANTER_BEAM_SPAWN.get(), 1.0F, 1.0F);
        GoetyAwaken.network.sentToTrackingEntityAndPlayer(target,
                new SEnchantLinkPacket(target.getId(), result.type().getName(), cursechanter().getId(),
                        cursechanter().level().getGameTime()));
    }

    default void applyCurse(LivingEntity target) {
        if (cursechanter().level().isClientSide) {
            return;
        }
        CursechanterCursePool.CurseResult result = CursechanterCursePool.pickCurse(target,
                cursechanter().getRandom());
        if (result == null) {
            return;
        }
        MobEnchantCapability cap = MobEnchantEventHandler.getOrCreateCapability(target);
        if (cap == null) {
            return;
        }
        MobEnchantEventHandler.applyEnchantment(target, result.type(), result.level());
        cap.setTemporaryTicks(result.type(), TEMP_TICKS, cursechanter().getUUID());
        cap.setEnchanterUUID(cursechanter().getUUID());
        spawnCurseRunes(target);
        spawnCurseBands(target);
        cursechanter().playSound(ModSounds.CURSECHANTER_BEAM_SPAWN.get(), 1.0F, 0.8F);
        GoetyAwaken.network.sentToTrackingEntityAndPlayer(target,
                new SEnchantLinkPacket(target.getId(), result.type().getName(), cursechanter().getId(),
                        cursechanter().level().getGameTime()));
    }

    @Override
    default void performRangedAttack(LivingEntity target, float velocity) {
        Mob mob = cursechanter();
        float bodyYaw = mob.yBodyRot * Mth.DEG_TO_RAD;
        double forwardX = -Mth.sin(bodyYaw);
        double forwardZ = Mth.cos(bodyYaw);
        Vec3 origin = new Vec3(
                mob.getX() + forwardX * 0.98D,
                mob.getY() + 1.543D,
                mob.getZ() + forwardZ * 0.98D);
        Vec3 targetPos = new Vec3(target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ());
        Vec3 direction = targetPos.subtract(origin);
        if (direction.lengthSqr() < 1.0E-6D) {
            return;
        }
        direction = direction.normalize();
        double speed = velocity * 0.5D;
        for (int i = -1; i <= 1; i++) {
            Vec3 shot = direction.yRot((float) i * 10.0F * Mth.DEG_TO_RAD);
            CursechanterPage page = new CursechanterPage(mob.level(), mob, 0.0D, 0.0D, 0.0D);
            page.setPos(origin.x, origin.y, origin.z);
            page.setDeltaMovement(shot.x * speed, shot.y * speed, shot.z * speed);
            mob.level().addFreshEntity(page);
        }
        mob.playSound(ModSounds.CURSECHANTER_THROW_BOOK.get(), 1.0F, 1.2F);
    }
}
