package com.k1sak1.goetyawaken.common.entities.ai.apostle;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.init.ModSounds;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ally.illager.ApostleServant;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.Prophet;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.RiftEye;
import com.k1sak1.goetyawaken.common.entities.projectiles.FireRainArrow;
import com.k1sak1.goetyawaken.common.entities.util.FireRainEntity;
import com.k1sak1.goetyawaken.common.entities.util.FireRainFireballEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class ApostleSpellHelper {

    public static final String CONVERTED_MALGHAST_TAG = "GoetyAwakenConvertedMalghast";

    private ApostleSpellHelper() {
    }

    public static boolean isApostleLike(LivingEntity entity) {
        return entity instanceof Apostle || entity instanceof ApostleServant;
    }

    public static boolean isSecondPhase(LivingEntity entity) {
        if (entity instanceof Apostle apostle) {
            return apostle.isSecondPhase();
        }
        if (entity instanceof ApostleServant servant) {
            return servant.isSecondPhase();
        }
        return false;
    }

    public static int difficulty(LivingEntity entity) {
        return entity instanceof com.k1sak1.goetyawaken.common.entities.ai.IDifficultyLevel difficulty ? difficulty
                .difficultyLevel() : 0;
    }

    public static void castFirestreamRain(LivingEntity mob, LivingEntity target) {
        if (!(mob.level() instanceof ServerLevel serverLevel) || target == null) {
            return;
        }
        int difficulty = difficulty(mob);
        float radius = 3.0F + 0.3F * difficulty;
        int duration = (6 + difficulty) * 20;
        float atkScale = mob.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE)
                ? (float) (mob.getAttributeValue(Attributes.ATTACK_DAMAGE) / 4.0D)
                : 1.0F;
        float missileDamage = (3.0F + 0.75F * difficulty) * atkScale;
        BlockPos ground = Prophet.findGround(serverLevel, target.getX(), target.getY() + 1.0D, target.getZ());
        FireRainEntity rain;
        if (isSecondPhase(mob)) {
            rain = new FireRainEntity(ModEntityType.FIRE_RAIN.get(), serverLevel);
        } else {
            rain = new FireRainFireballEntity(ModEntityType.FIRE_RAIN_FIREBALL.get(), serverLevel);
        }
        rain.setup(ground.getX() + 0.5D, ground.getY(), ground.getZ() + 0.5D, radius, duration, missileDamage, mob);
        serverLevel.addFreshEntity(rain);
        mob.playSound(ModSounds.APOSTLE_CAST_SPELL.get(), 2.0F, 0.9F);
    }

    public static void castRiftEyeWave(LivingEntity mob, LivingEntity target) {
        if (!(mob.level() instanceof ServerLevel serverLevel) || target == null) {
            return;
        }
        BlockPos ground = Prophet.findGround(serverLevel, target.getX(), target.getY() + 1.0D, target.getZ());
        RiftEye eye = new RiftEye(ModEntityType.RIFT_EYE.get(), serverLevel);
        eye.setPos(ground.getX() + 0.5D, ground.getY() + 0.05D, ground.getZ() + 0.5D);
        eye.setOwner(mob);
        eye.setFacingDir(new Vec3(0.0D, 1.0D, 0.0D));
        serverLevel.addFreshEntity(eye);
        mob.playSound(ModSounds.WALL_SPAWN.get(), 1.5F, 0.7F);
    }

    public static void applyTitleEffect(FireRainArrow arrow, LivingEntity owner) {
        MobEffect arrowEffect = null;
        boolean secondPhase = false;
        ApostleServant servant = owner instanceof ApostleServant s ? s : null;
        if (owner instanceof Apostle apostle) {
            arrowEffect = apostle.getArrowEffect();
            secondPhase = apostle.isSecondPhase();
        } else if (servant != null) {
            arrowEffect = servant.getArrowEffect();
            secondPhase = servant.isSecondPhase();
        }
        if (arrowEffect == null) {
            return;
        }
        MobEffect effect = arrowEffect;
        int amp = secondPhase && arrowEffect != MobEffects.HARM ? 1 : 0;
        if (servant != null && servant.getTitleNumber() == 1 && servant.isApostleUpgraded()) {
            amp = 3;
        }
        LivingEntity target = owner instanceof Mob mob ? mob.getTarget() : null;
        if (target != null && arrowEffect == MobEffects.HARM && target.isInvertedHealAndHarm()) {
            effect = MobEffects.HEAL;
        }
        if (secondPhase) {
            if (arrowEffect == MobEffects.POISON) {
                effect = GoetyEffects.ACID_VENOM.get();
            }
            if (arrowEffect == MobEffects.DARKNESS) {
                effect = MobEffects.BLINDNESS;
            }
        }
        arrow.addEffect(new MobEffectInstance(effect, effect.isInstantenous() ? 1 : 200, amp));
    }
}
