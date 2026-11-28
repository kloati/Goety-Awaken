package com.k1sak1.goetyawaken.common.entities.ai.aura;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.util.AuraCircle;
import com.k1sak1.goetyawaken.common.entities.util.RitualCircle;

import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.raid.Raider;

import javax.annotation.Nullable;
import java.util.List;

public interface IAuraUser {

    LivingEntity auraMob();

    @Nullable
    AuraCircle auraCircle();

    void setAuraCircle(@Nullable AuraCircle circle);

    int auraColor();

    default int auraStyle() {
        return RitualCircle.STYLE_DEFAULT;
    }

    default float auraRadius() {
        return AuraCircle.RADIUS;
    }

    default List<AuraEffect> auraAllyEffects() {
        return List.of();
    }

    default List<AuraEffect> auraEnemyEffects() {
        return List.of();
    }

    default boolean auraUserIsHostile(LivingEntity user) {
        return !(user instanceof IOwned summoned) || summoned.isHostile();
    }

    default void tickAura() {
        LivingEntity user = this.auraMob();
        if (user == null || user.level().isClientSide || !user.isAlive()) {
            return;
        }
        AuraCircle circle = this.auraCircle();
        if (circle == null || !circle.isAlive()) {
            circle = user.level().getEntitiesOfClass(AuraCircle.class, user.getBoundingBox().inflate(8.0D),
                    c -> c.getOwner() == user).stream().findFirst().orElse(null);
            if (circle == null) {
                circle = new AuraCircle(ModEntityType.AURA_CIRCLE.get(), user.level());
                circle.setOwner(user);
                circle.setPos(user.getX(), user.getY(), user.getZ());
                circle.setColor(this.auraColor());
                circle.setStyle(this.auraStyle());
                user.level().addFreshEntity(circle);
            }
            this.setAuraCircle(circle);
        }
        circle.setColor(this.auraColor());
        circle.setStyle(this.auraStyle());
        List<AuraEffect> allyEffects = this.auraAllyEffects();
        List<AuraEffect> enemyEffects = this.auraEnemyEffects();
        if (allyEffects.isEmpty() && enemyEffects.isEmpty()) {
            return;
        }
        float radius = this.auraRadius();
        for (LivingEntity target : user.level().getEntitiesOfClass(LivingEntity.class,
                user.getBoundingBox().inflate(radius))) {
            double dx = target.getX() - user.getX();
            double dz = target.getZ() - user.getZ();
            if (dx * dx + dz * dz > radius * radius) {
                continue;
            }
            boolean allied = target == user || MobUtil.areAllies(user, target);
            if (!allied && this.auraUserIsHostile(user)) {
                allied = MobUtil.illagerAllies(user, target) || this.raiderAllies(user, target);
            }
            if (allied) {
                this.applyAuraEffects(target, allyEffects);
            } else if (target.isAffectedByPotions()) {
                this.applyAuraEffects(target, enemyEffects);
            }
        }
    }

    default boolean raiderAllies(LivingEntity self, LivingEntity target) {
        if (!(target instanceof Raider) && !target.getType().is(EntityTypeTags.RAIDERS)) {
            return false;
        }
        if (target.getTeam() != null && self.isAlliedTo(target.getTeam())) {
            return true;
        }
        if (target instanceof IOwned owned) {
            if (owned.getTrueOwner() != null) {
                return self.isAlliedTo(owned.getTrueOwner());
            }
            if (!owned.isHostile()) {
                return target.isAlliedTo(self);
            }
        }
        return self.getTeam() == null && target.getTeam() == null;
    }

    default void applyAuraEffects(LivingEntity target, List<AuraEffect> effects) {
        for (AuraEffect effect : effects) {
            MobEffectInstance existing = target.getEffect(effect.effect());
            if (existing != null) {
                int amplifier = existing.getAmplifier();
                if (amplifier > effect.amplifier()
                        || (amplifier == effect.amplifier() && existing.getDuration() >= effect.duration())) {
                    continue;
                }
            }
            target.addEffect(effect.createInstance());
        }
    }
}
