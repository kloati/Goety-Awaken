package com.k1sak1.goetyawaken.common.mobenchant;

import com.Polarice3.Goety.init.ModAttributes;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.ForgeMod;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public enum MobEnchantType {
    PROTECTION("protection", 32767),
    TOUGH("tough", 32767, createToughModifiers()),
    HEALTH_BOOST("health_boost", 32767, createHealthBoostModifiers()),
    SPEEDY("speedy", 32767, createSpeedyModifiers()),
    STRONG("strong", 32767, createStrongModifiers()),
    THORN("thorn", 32767),
    RESURRECTION_AURA("resurrection_aura", 1),
    MULTISHOT("multishot", 255),
    HUGE("huge", 255, createHugeModifiers()),
    FAST_ATTACK("fast_attack", 10),
    DEFLECT("deflect", 3),
    POISON("poison", 3),
    SOUL_STEAL("soul_steal", 255),
    CRITICAL_HIT("critical_hit", 3),
    FIRE_ASPECT("fire_aspect", 10),
    REGENERATION("regeneration", 10),
    HEAVY("heavy", 255, MobEnchantCategory.CURSE, createHeavyModifiers()),
    FRAGILE("fragile", 255, MobEnchantCategory.CURSE, createFragileModifiers()),
    WEAK("weak", 255, MobEnchantCategory.CURSE, createWeakModifiers()),
    SLUGGISH("sluggish", 255, MobEnchantCategory.CURSE, createSluggishModifiers()),
    VULNERABLE("vulnerable", 255, MobEnchantCategory.CURSE),
    ARCANE_FRAIL("arcane_frail", 255, MobEnchantCategory.CURSE),
    WITHERING("withering", 255, MobEnchantCategory.CURSE),
    CONDUCTIVE("conductive", 255, MobEnchantCategory.CURSE),
    SOUL_DRAIN("soul_drain", 255, MobEnchantCategory.CURSE, createSoulDrainModifiers()),
    EXPOSED("exposed", 1, MobEnchantCategory.CURSE),
    FLAMMABLE("flammable", 255, MobEnchantCategory.CURSE);

    private final String name;
    private final int maxLevel;
    private final MobEnchantCategory category;
    private final AttributeModifierInfo[] attributeModifiers;

    MobEnchantType(String name, int maxLevel) {
        this(name, maxLevel, MobEnchantCategory.BENEFICIAL, null);
    }

    MobEnchantType(String name, int maxLevel, AttributeModifierInfo[] modifiers) {
        this(name, maxLevel, MobEnchantCategory.BENEFICIAL, modifiers);
    }

    MobEnchantType(String name, int maxLevel, MobEnchantCategory category) {
        this(name, maxLevel, category, null);
    }

    MobEnchantType(String name, int maxLevel, MobEnchantCategory category, AttributeModifierInfo[] modifiers) {
        this.name = name;
        this.maxLevel = maxLevel;
        this.category = category;
        this.attributeModifiers = modifiers;
    }

    public String getName() {
        return name;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    public MobEnchantCategory getCategory() {
        return category;
    }

    public boolean isCurse() {
        return category == MobEnchantCategory.CURSE;
    }

    public AttributeModifierInfo[] getAttributeModifiers() {
        return attributeModifiers;
    }

    public boolean hasAttributeModifiers() {
        return attributeModifiers != null && attributeModifiers.length > 0;
    }

    private static AttributeModifierInfo[] createToughModifiers() {
        return new AttributeModifierInfo[] {
                new AttributeModifierInfo(
                        "mobenchant-tough-armor",
                        Attributes.ARMOR,
                        4.0,
                        AttributeModifier.Operation.ADDITION),
                new AttributeModifierInfo(
                        "mobenchant-tough-toughness",
                        Attributes.ARMOR_TOUGHNESS,
                        1.0,
                        AttributeModifier.Operation.ADDITION)
        };
    }

    private static AttributeModifierInfo[] createHealthBoostModifiers() {
        return new AttributeModifierInfo[] {
                new AttributeModifierInfo(
                        "mobenchant-health-boost",
                        Attributes.MAX_HEALTH,
                        2.0,
                        AttributeModifier.Operation.ADDITION,
                        true)
        };
    }

    private static AttributeModifierInfo[] createSpeedyModifiers() {
        return new AttributeModifierInfo[] {
                new AttributeModifierInfo(
                        "mobenchant-speedy",
                        Attributes.MOVEMENT_SPEED,
                        0.02,
                        AttributeModifier.Operation.ADDITION)
        };
    }

    private static AttributeModifierInfo[] createStrongModifiers() {
        return new AttributeModifierInfo[] {
                new AttributeModifierInfo(
                        "mobenchant-strong",
                        Attributes.ATTACK_DAMAGE,
                        1.0,
                        AttributeModifier.Operation.ADDITION)
        };
    }

    private static AttributeModifierInfo[] createHugeModifiers() {
        return new AttributeModifierInfo[] {
                new AttributeModifierInfo(
                        "mobenchant-huge-health",
                        Attributes.MAX_HEALTH,
                        0.1,
                        AttributeModifier.Operation.MULTIPLY_TOTAL,
                        true)
        };
    }

    private static AttributeModifierInfo[] createHeavyModifiers() {
        return new AttributeModifierInfo[] {
                new AttributeModifierInfo(
                        "mobenchant-curse-heavy-gravity",
                        ForgeMod.ENTITY_GRAVITY::get,
                        0.025,
                        AttributeModifier.Operation.ADDITION),
                new AttributeModifierInfo(
                        "mobenchant-curse-heavy-speed",
                        Attributes.MOVEMENT_SPEED,
                        -0.02,
                        AttributeModifier.Operation.ADDITION),
                new AttributeModifierInfo(
                        "mobenchant-curse-heavy-step",
                        ForgeMod.STEP_HEIGHT_ADDITION::get,
                        -0.15,
                        AttributeModifier.Operation.ADDITION)
        };
    }

    private static AttributeModifierInfo[] createFragileModifiers() {
        return new AttributeModifierInfo[] {
                new AttributeModifierInfo(
                        "mobenchant-curse-fragile-armor",
                        Attributes.ARMOR,
                        -0.15,
                        AttributeModifier.Operation.MULTIPLY_TOTAL),
                new AttributeModifierInfo(
                        "mobenchant-curse-fragile-toughness",
                        Attributes.ARMOR_TOUGHNESS,
                        -0.5,
                        AttributeModifier.Operation.ADDITION)
        };
    }

    private static AttributeModifierInfo[] createWeakModifiers() {
        return new AttributeModifierInfo[] {
                new AttributeModifierInfo(
                        "mobenchant-curse-weak-damage",
                        Attributes.ATTACK_DAMAGE,
                        -0.15,
                        AttributeModifier.Operation.MULTIPLY_TOTAL)
        };
    }

    private static AttributeModifierInfo[] createSluggishModifiers() {
        return new AttributeModifierInfo[] {
                new AttributeModifierInfo(
                        "mobenchant-curse-sluggish-attack-speed",
                        Attributes.ATTACK_SPEED,
                        -0.20,
                        AttributeModifier.Operation.MULTIPLY_TOTAL),
                new AttributeModifierInfo(
                        "mobenchant-curse-sluggish-knockback",
                        Attributes.ATTACK_KNOCKBACK,
                        -0.2,
                        AttributeModifier.Operation.ADDITION)
        };
    }

    private static AttributeModifierInfo[] createSoulDrainModifiers() {
        return new AttributeModifierInfo[] {
                new AttributeModifierInfo(
                        "mobenchant-curse-soul-drain-discount",
                        ModAttributes.SOUL_DISCOUNT::get,
                        -0.1,
                        AttributeModifier.Operation.ADDITION)
        };
    }

    public static MobEnchantType byName(String name) {
        for (MobEnchantType type : values()) {
            if (type.name.equalsIgnoreCase(name)) {
                return type;
            }
        }
        return null;
    }

    public static List<MobEnchantType> byCategory(MobEnchantCategory category) {
        List<MobEnchantType> result = new ArrayList<>();
        for (MobEnchantType type : values()) {
            if (type.category == category) {
                result.add(type);
            }
        }
        return result;
    }

    public static class AttributeModifierInfo {
        private final String baseUuid;
        private final Attribute attribute;
        private final Supplier<Attribute> attributeSupplier;
        private final double baseAmount;
        private final AttributeModifier.Operation operation;
        private final boolean healsEntity;

        public AttributeModifierInfo(String baseUuid, Attribute attribute, double baseAmount,
                AttributeModifier.Operation operation) {
            this(baseUuid, attribute, null, baseAmount, operation, false);
        }

        public AttributeModifierInfo(String baseUuid, Attribute attribute, double baseAmount,
                AttributeModifier.Operation operation, boolean healsEntity) {
            this(baseUuid, attribute, null, baseAmount, operation, healsEntity);
        }

        public AttributeModifierInfo(String baseUuid, Supplier<Attribute> attribute, double baseAmount,
                AttributeModifier.Operation operation) {
            this(baseUuid, null, attribute, baseAmount, operation, false);
        }

        private AttributeModifierInfo(String baseUuid, Attribute attribute, Supplier<Attribute> attributeSupplier,
                double baseAmount, AttributeModifier.Operation operation, boolean healsEntity) {
            this.baseUuid = baseUuid;
            this.attribute = attribute;
            this.attributeSupplier = attributeSupplier;
            this.baseAmount = baseAmount;
            this.operation = operation;
            this.healsEntity = healsEntity;
        }

        public String getBaseUuid() {
            return baseUuid;
        }

        public Attribute getAttribute() {
            return attribute != null ? attribute : attributeSupplier.get();
        }

        public double getBaseAmount() {
            return baseAmount;
        }

        public AttributeModifier.Operation getOperation() {
            return operation;
        }

        public boolean shouldHealEntity() {
            return healsEntity;
        }

        public double getAmountForLevel(int level) {
            return baseAmount * level;
        }

        public UUID getUuid() {
            return UUID.nameUUIDFromBytes(baseUuid.getBytes());
        }
    }
}