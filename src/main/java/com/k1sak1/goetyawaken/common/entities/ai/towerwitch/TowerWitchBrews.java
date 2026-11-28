package com.k1sak1.goetyawaken.common.entities.ai.towerwitch;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.effects.brew.BrewEffect;
import com.Polarice3.Goety.common.effects.brew.BrewEffectInstance;
import com.Polarice3.Goety.common.effects.brew.LaunchBrewEffect;
import com.Polarice3.Goety.common.effects.brew.PurifyBrewEffect;
import com.Polarice3.Goety.common.effects.brew.StripBrewEffect;
import com.Polarice3.Goety.common.effects.brew.TransposeBrewEffect;
import com.Polarice3.Goety.common.effects.brew.block.CombustBlockEffect;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.BrewUtils;
import com.Polarice3.Goety.utils.EffectsUtil;
import com.k1sak1.goetyawaken.config.AttributesConfig;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameRules;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public final class TowerWitchBrews {

    public static final int POISON_COLOR = 0xA101D7;
    public static final int FROST_COLOR = 0xB2D8FF;
    public static final int FIRE_COLOR = 0xFF331E;

    private static final int CLOUD_MIN_LEVEL = 5;
    private static final int BREW_EFFECT_COUNT = 13;
    private static final int PURIFY_DEBUFF_COLOR = 3692632;
    private static final int DRINK_BASE = 10;
    private static final int DRINK_HEALTH = 60;
    private static final int DRINK_FIRE_BURNING = 45;
    private static final int DRINK_FIRE_RECENT = 20;
    private static final int DRINK_WATER_UNDER = 40;
    private static final int DRINK_WATER_EYES = 15;
    private static final int DRINK_PURIFY_COUNT = 20;
    private static final int DRINK_PURIFY_LEVEL = 10;
    private static final int DRINK_PURIFY_DURATION_CAP = 20;
    private static final int DRINK_SPEED_FAR = 40;
    private static final int DRINK_FALL_RECENT = 40;
    private static final int DRINK_STRENGTH = 40;
    private static final EquipmentSlot[] ARMOR_SLOTS = { EquipmentSlot.HEAD, EquipmentSlot.CHEST,
            EquipmentSlot.LEGS, EquipmentSlot.FEET };
    private static final byte[] VOLLEY_POOL = {
            TowerWitchBrew.POISON, TowerWitchBrew.FROST, TowerWitchBrew.FIRE,
            TowerWitchBrew.BREW, TowerWitchBrew.CLOUD
    };

    private TowerWitchBrews() {
    }

    public static TowerWitchBrew volleyBottle(ITowerWitch witch, List<Byte> used, int shots) {
        RandomSource random = witch.towerWitchMob().getRandom();
        int level = witch.towerWitchDifficulty();
        boolean cloud = shots >= 4 && witch.towerWitchCloudAllowed() && level >= CLOUD_MIN_LEVEL
                && !used.contains(TowerWitchBrew.CLOUD);
        List<Byte> candidates = new ArrayList<>();
        List<Integer> weights = new ArrayList<>();
        for (byte kind : VOLLEY_POOL) {
            if (kind == TowerWitchBrew.CLOUD) {
                if (cloud) {
                    candidates.add(kind);
                    weights.add(1);
                }
                continue;
            }
            if (used.contains(kind)) {
                continue;
            }
            candidates.add(kind);
            weights.add(3);
        }
        if (candidates.isEmpty()) {
            candidates.add(TowerWitchBrew.POISON);
            weights.add(1);
        }
        byte kind = weighted(random, candidates, weights);
        used.add(kind);
        return build(witch, kind, (byte) 0);
    }

    public static TowerWitchBrew specialBottle(ITowerWitch witch) {
        RandomSource random = witch.towerWitchMob().getRandom();
        int level = witch.towerWitchDifficulty();
        boolean cloud = witch.towerWitchCloudAllowed() && level >= CLOUD_MIN_LEVEL;
        List<Byte> candidates = new ArrayList<>();
        List<Integer> weights = new ArrayList<>();
        for (byte kind : VOLLEY_POOL) {
            if (kind == TowerWitchBrew.CLOUD) {
                if (cloud) {
                    candidates.add(kind);
                    weights.add(1);
                }
                continue;
            }
            candidates.add(kind);
            weights.add(3);
        }
        return build(witch, weighted(random, candidates, weights), (byte) 1);
    }

    private static <T> T weighted(RandomSource random, List<T> candidates, List<Integer> weights) {
        int total = 0;
        for (int weight : weights) {
            total += weight;
        }
        int roll = random.nextInt(total);
        for (int i = 0; i < candidates.size(); i++) {
            roll -= weights.get(i);
            if (roll < 0) {
                return candidates.get(i);
            }
        }
        return candidates.get(0);
    }

    public static TowerWitchBrew build(ITowerWitch witch, byte kind, byte giant) {
        RandomSource random = witch.towerWitchMob().getRandom();
        int level = witch.towerWitchDifficulty();
        boolean undead = isUndeadTarget(witch);
        Payload data = payload(kind, level, random, undead);
        List<MobEffectInstance> effects = new ArrayList<>(data.effects);
        List<BrewEffectInstance> brews = new ArrayList<>();
        byte resultKind = kind;
        if (kind == TowerWitchBrew.BREW) {
            addSecondEffect(witch, level, random, effects, brews, undead);
            if (brews.isEmpty() && random.nextFloat() < advancedChance(level)) {
                addAdvancedBrew(witch, level, random, effects, brews);
            }
        } else if (kind == TowerWitchBrew.CLOUD
                && random.nextFloat() < advancedChance(level)) {
            addAdvancedBrew(witch, level, random, effects, brews);
            if (!brews.isEmpty()) {
                resultKind = TowerWitchBrew.BREW;
            }
        }
        return new TowerWitchBrew(resultKind, giant, color(resultKind, effects, brews), effects, brews);
    }

    private static Payload payload(byte kind, int level, RandomSource random, boolean undead) {
        return switch (kind) {
            case TowerWitchBrew.POISON, TowerWitchBrew.FROST, TowerWitchBrew.FIRE -> new Payload(List.of());
            case TowerWitchBrew.CLOUD -> new Payload(List.of(cloudEffect(level, random)));
            default -> new Payload(List.of(brewEffect(level, random, null, undead)));
        };
    }

    private static void addSecondEffect(ITowerWitch witch, int level, RandomSource random,
            List<MobEffectInstance> effects, List<BrewEffectInstance> brews, boolean undead) {
        if (level <= 3) {
            return;
        }
        float chance = Math.min(1.0F, 0.5F + 0.25F * (level - 4));
        if (random.nextFloat() >= chance) {
            return;
        }
        if (random.nextBoolean()) {
            MobEffect exclude = effects.isEmpty() ? null : effects.get(0).getEffect();
            effects.add(brewEffect(level, random, exclude, undead));
        } else {
            addAdvancedBrew(witch, level, random, effects, brews);
        }
    }

    private static void addAdvancedBrew(ITowerWitch witch, int level, RandomSource random,
            List<MobEffectInstance> effects, List<BrewEffectInstance> brews) {
        if (!brews.isEmpty()) {
            return;
        }
        BrewEffect effect = advancedEffect(witch, level, random);
        if (effect == null) {
            return;
        }
        if (effects.size() >= 2) {
            effects.remove(effects.size() - 1);
        }
        brews.add(new BrewEffectInstance(effect, 1));
    }

    private static float advancedChance(int level) {
        return Math.min(0.50F, 0.20F + 0.05F * level);
    }

    private static MobEffectInstance brewEffect(int level, RandomSource random, @Nullable MobEffect exclude,
            boolean undead) {
        int roll = random.nextInt(BREW_EFFECT_COUNT);
        if (brewEffectType(roll, undead) == exclude) {
            roll = (roll + 1 + random.nextInt(BREW_EFFECT_COUNT - 1)) % BREW_EFFECT_COUNT;
        }
        return scaled(brewEffectType(roll, undead), brewEffectDuration(roll), level);
    }

    private static MobEffect brewEffectType(int roll, boolean undead) {
        return switch (roll) {
            case 0 -> MobEffects.MOVEMENT_SLOWDOWN;
            case 1 -> MobEffects.POISON;
            case 2 -> MobEffects.WEAKNESS;
            case 3 -> GoetyEffects.FREEZING.get();
            case 4 -> GoetyEffects.FLAMMABLE.get();
            case 5 -> GoetyEffects.TRIPPING.get();
            case 6 -> undead ? MobEffects.HEAL : MobEffects.HARM;
            case 7 -> MobEffects.WITHER;
            case 8 -> MobEffects.CONFUSION;
            case 9 -> MobEffects.HUNGER;
            case 10 -> GoetyEffects.CURSED.get();
            case 11 -> GoetyEffects.ACID_VENOM.get();
            default -> GoetyEffects.SOUL_BURN.get();
        };
    }

    private static int brewEffectDuration(int roll) {
        return switch (roll) {
            case 0 -> 100;
            case 1 -> 100;
            case 2 -> 120;
            case 3 -> 80;
            case 4 -> 400;
            case 5 -> 80;
            case 6 -> 1;
            case 7 -> 100;
            case 8 -> 120;
            case 9 -> 400;
            case 10 -> 400;
            case 11 -> 400;
            default -> 80;
        };
    }

    private static MobEffectInstance cloudEffect(int level, RandomSource random) {
        int roll = level >= 4 ? random.nextInt(5) : random.nextInt(4);
        switch (roll) {
            case 0:
                return scaled(MobEffects.MOVEMENT_SLOWDOWN, 100, level);
            case 1:
                return scaled(MobEffects.WEAKNESS, 120, level);
            case 2:
                return scaled(GoetyEffects.FREEZING.get(), 80, level);
            case 3:
                return scaled(MobEffects.POISON, 100, level);
            default:
                return scaled(MobEffects.WITHER, 100, level);
        }
    }

    public static MobEffectInstance scaled(MobEffect effect, int baseDuration, int level) {
        return new MobEffectInstance(effect, scaledDuration(baseDuration, level), scaledAmplifier(level));
    }

    public static MobEffectInstance scaledHidden(MobEffect effect, int baseDuration, int level) {
        return new MobEffectInstance(effect, scaledDuration(baseDuration, level), scaledAmplifier(level), false, false,
                false);
    }

    public static int scaledDuration(int baseDuration, int level) {
        return Math.max(baseDuration, Math.round(baseDuration * (1.0F + 0.10F * level)));
    }

    public static int scaledAmplifier(int level) {
        return level >= 3 ? 1 : 0;
    }

    private static int color(byte kind, List<MobEffectInstance> effects, List<BrewEffectInstance> brews) {
        return switch (kind) {
            case TowerWitchBrew.POISON -> POISON_COLOR;
            case TowerWitchBrew.FROST -> FROST_COLOR;
            case TowerWitchBrew.FIRE -> FIRE_COLOR;
            default -> {
                int mixed = BrewUtils.getColor(effects, brews);
                yield mixed == 0 ? 0xFFFFFF : mixed;
            }
        };
    }

    private static BrewEffect advancedEffect(ITowerWitch witch, int level, RandomSource random) {
        List<BrewEffect> effects = new ArrayList<>();
        List<Integer> weights = new ArrayList<>();
        effects.add(new LaunchBrewEffect());
        weights.add(1);
        effects.add(new TransposeBrewEffect());
        weights.add(1);
        LivingEntity target = witch.towerWitchMob().getTarget();
        if (target != null && needsPurify(target)) {
            effects.add(new PurifyBrewEffect("purify_buff", 0, 0, MobEffectCategory.HARMFUL, 3623498, false));
            weights.add(3);
        }
        if (level >= 5 && target != null && hasArmor(target)) {
            effects.add(new StripBrewEffect(0, 0));
            weights.add(3);
        }
        Mob mob = witch.towerWitchMob();
        if (mob.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            effects.add(new CombustBlockEffect(0, 0));
            weights.add(1);
        }
        return weighted(random, effects, weights);
    }

    private static boolean isUndeadTarget(ITowerWitch witch) {
        LivingEntity target = witch.towerWitchMob().getTarget();
        return target != null && target.getMobType() == MobType.UNDEAD;
    }

    private static boolean needsPurify(LivingEntity target) {
        int buffs = 0;
        for (MobEffectInstance effect : target.getActiveEffects()) {
            if (effect.getEffect().isBeneficial()) {
                if (++buffs > 2 || effect.getDuration() < 0 || effect.getDuration() > 600) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hasArmor(LivingEntity target) {
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            if (!target.getItemBySlot(slot).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public static DrinkChoice drink(ITowerWitch witch) {
        Mob mob = witch.towerWitchMob();
        List<TowerWitchDrink> candidates = new ArrayList<>();
        List<Integer> weights = new ArrayList<>();
        for (TowerWitchDrink drink : TowerWitchDrink.values()) {
            int weight = drinkWeight(witch, mob, drink);
            if (weight <= 0) {
                continue;
            }
            candidates.add(drink);
            weights.add(weight);
        }
        if (candidates.isEmpty()) {
            return null;
        }
        return drinkChoice(witch, weighted(mob.getRandom(), candidates, weights));
    }

    private static int drinkWeight(ITowerWitch witch, Mob mob, TowerWitchDrink drink) {
        if (witch.towerWitchCaster().drinkZero(drink.ordinal()) > 0) {
            return 0;
        }
        float healthRatio = mob.getMaxHealth() > 0.0F ? mob.getHealth() / mob.getMaxHealth() : 0.0F;
        boolean cursed = mob.hasEffect(GoetyEffects.CURSED.get());
        return switch (drink) {
            case REGENERATION -> mob.getHealth() >= mob.getMaxHealth() || cursed
                    || mob.hasEffect(MobEffects.REGENERATION) ? 0
                            : DRINK_BASE + Math.round(DRINK_HEALTH * (1.0F - healthRatio));
            case HEAL -> mob.getHealth() >= mob.getMaxHealth() || cursed ? 0
                    : DRINK_BASE + Math.round(DRINK_HEALTH * (1.0F - healthRatio));
            case FIRE_RESISTANCE -> {
                if (mob.hasEffect(MobEffects.FIRE_RESISTANCE)) {
                    yield 0;
                }
                boolean burning = mob.isOnFire();
                boolean recent = witch.towerWitchCaster().fireDamageTimer() > 0;
                yield burning || recent ? DRINK_BASE + (burning ? DRINK_FIRE_BURNING : 0)
                        + (recent ? DRINK_FIRE_RECENT : 0) : 0;
            }
            case WATER_BREATHING -> !mob.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)
                    || mob.hasEffect(MobEffects.WATER_BREATHING) ? 0
                            : DRINK_BASE + (mob.isUnderWater() ? DRINK_WATER_UNDER : DRINK_WATER_EYES);
            case PURIFY -> {
                int count = 0;
                int levels = 0;
                int duration = 0;
                for (MobEffectInstance effect : mob.getActiveEffects()) {
                    if (!isPurifiable(effect.getEffect())) {
                        continue;
                    }
                    count++;
                    levels += effect.getAmplifier();
                    duration += effect.getDuration();
                }
                yield count <= 0 ? 0 : DRINK_BASE + DRINK_PURIFY_COUNT * count + DRINK_PURIFY_LEVEL * levels
                        + Math.min(DRINK_PURIFY_DURATION_CAP, duration / 60);
            }
            case SPEED -> {
                if (mob.hasEffect(MobEffects.MOVEMENT_SPEED)) {
                    yield 0;
                }
                LivingEntity target = mob.getTarget();
                boolean far = target != null && target.isAlive() && mob.distanceTo(target) > 12.0F;
                yield DRINK_BASE + (far ? DRINK_SPEED_FAR : 0);
            }
            case SLOW_FALLING -> mob.hasEffect(MobEffects.SLOW_FALLING) ? 0
                    : DRINK_BASE + (witch.towerWitchCaster().fallDamageTimer() > 0 ? DRINK_FALL_RECENT : 0);
            case STRENGTH -> {
                if (witch.towerWitchDifficulty() < 3 || mob.hasEffect(MobEffects.DAMAGE_BOOST)) {
                    yield 0;
                }
                double threshold = AttributesConfig.TowerWitchDamage.get();
                double attack = mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
                yield attack < threshold && threshold > 0.0D
                        ? DRINK_BASE + Math.round(DRINK_STRENGTH * (float) (1.0D - attack / threshold))
                        : DRINK_BASE;
            }
        };
    }

    private static DrinkChoice drinkChoice(ITowerWitch witch, TowerWitchDrink drink) {
        int level = witch.towerWitchDifficulty();
        return switch (drink) {
            case REGENERATION -> new DrinkChoice(scaled(MobEffects.REGENERATION, 600, level), drink);
            case HEAL -> new DrinkChoice(new MobEffectInstance(MobEffects.HEAL, scaledDuration(1, level),
                    level >= 3 ? 2 : 1), drink);
            case FIRE_RESISTANCE -> new DrinkChoice(scaled(MobEffects.FIRE_RESISTANCE, 1200, level), drink);
            case WATER_BREATHING -> new DrinkChoice(scaled(MobEffects.WATER_BREATHING, 1200, level), drink);
            case PURIFY -> new DrinkChoice(new BrewEffectInstance(new PurifyBrewEffect("purify_debuff", 0, 0,
                    MobEffectCategory.BENEFICIAL, PURIFY_DEBUFF_COLOR, true), 1), drink);
            case SPEED -> new DrinkChoice(scaled(MobEffects.MOVEMENT_SPEED, 600, level), drink);
            case SLOW_FALLING -> new DrinkChoice(scaled(MobEffects.SLOW_FALLING, 1200, level), drink);
            case STRENGTH -> new DrinkChoice(scaled(MobEffects.DAMAGE_BOOST, 600, level), drink);
        };
    }

    private static boolean isPurifiable(MobEffect type) {
        return !type.isBeneficial() && type.getCurativeItems().size() > 0
                && !EffectsUtil.is(type, ModTags.Effects.UNPURIFIABLE);
    }

    public static final class Payload {
        public final List<MobEffectInstance> effects;

        Payload(List<MobEffectInstance> effects) {
            this.effects = effects;
        }
    }

    public static final class DrinkChoice {
        public final MobEffectInstance effect;
        public final BrewEffectInstance brew;
        public final TowerWitchDrink type;

        DrinkChoice(MobEffectInstance effect, TowerWitchDrink type) {
            this.effect = effect;
            this.brew = null;
            this.type = type;
        }

        DrinkChoice(BrewEffectInstance brew, TowerWitchDrink type) {
            this.effect = null;
            this.brew = brew;
            this.type = type;
        }

        public int color() {
            if (this.effect == null) {
                return this.brew.getEffect().getColor();
            }
            if (this.brew == null) {
                return this.effect.getEffect().getColor();
            }
            int mixed = BrewUtils.getColor(List.of(this.effect), List.of(this.brew));
            return mixed == 0 ? this.effect.getEffect().getColor() : mixed;
        }
    }
}
