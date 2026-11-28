package com.k1sak1.goetyawaken.utils;

import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.api.IArmorEnhanceable;
import com.k1sak1.goetyawaken.common.items.armor.IllagerArmorSetItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.UUID;

public final class ArmorEnhancementHelper {

    public static final String NBT_KEY = "ArmorEnhancement";

    private ArmorEnhancementHelper() {
    }

    public static void writeToNbt(CompoundTag tag, IArmorEnhanceable entity) {
        tag.putBoolean(NBT_KEY, entity.hasArmorEnhancement());
    }

    public static void readFromNbt(CompoundTag tag, IArmorEnhanceable entity) {
        if (tag.contains(NBT_KEY)) {
            entity.setArmorEnhancement(tag.getBoolean(NBT_KEY));
        }
    }

    public static void setArmorEnhancement(LivingEntity entity, EntityDataAccessor<Boolean> accessor, UUID modifierId,
            boolean value) {
        entity.getEntityData().set(accessor, value);
        AttributeInstance armor = entity.getAttribute(Attributes.ARMOR);
        AttributeInstance toughness = entity.getAttribute(Attributes.ARMOR_TOUGHNESS);
        if (armor != null && toughness != null) {
            if (value) {
                if (armor.getModifier(modifierId) == null) {
                    armor.addPermanentModifier(new AttributeModifier(modifierId, NBT_KEY, Config.armorEnhancementArmor,
                            AttributeModifier.Operation.ADDITION));
                }
                if (toughness.getModifier(modifierId) == null) {
                    toughness.addPermanentModifier(new AttributeModifier(modifierId, NBT_KEY,
                            Config.armorEnhancementToughness, AttributeModifier.Operation.ADDITION));
                }
            } else {
                armor.removeModifier(modifierId);
                toughness.removeModifier(modifierId);
            }
        }
        if (value && Config.enableArmorEnhancement && !entity.level().isClientSide) {
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                if (slot.getType() == EquipmentSlot.Type.ARMOR) {
                    ItemStack stack = entity.getItemBySlot(slot);
                    if (!stack.isEmpty() && !isBanner(stack)) {
                        entity.spawnAtLocation(stack);
                        entity.setItemSlot(slot, ItemStack.EMPTY);
                    }
                }
            }
        }
    }

    public static void replaceWeapon(Mob mob, IllagerArmorSetItem.Type type) {
        ItemStack mainhand = mob.getMainHandItem();
        if (mainhand.isEmpty() || type.isDefaultWeapon(mainhand)) {
            ItemStack newWeapon = type.weapon();
            if (mainhand.isEnchanted()) {
                EnchantmentHelper.setEnchantments(EnchantmentHelper.getEnchantments(mainhand), newWeapon);
            }
            mob.setItemSlot(EquipmentSlot.MAINHAND, newWeapon);
            mob.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        }
    }

    public static boolean isBanner(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ItemTags.BANNERS);
    }

    public static void tryEnhanceOnSpawn(Mob mob, DifficultyInstance difficulty) {
        if (!Config.hostileArmorEnhancementSpawn
                || difficulty == null
                || !(mob instanceof IArmorEnhanceable enhanced)
                || enhanced.hasArmorEnhancement()) {
            return;
        }
        float regionalDifficulty = difficulty.getSpecialMultiplier() * 6.75F;
        float chance = Math.min(regionalDifficulty * 0.06F, 0.35F);
        if (mob.getRandom().nextFloat() >= chance) {
            return;
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() == EquipmentSlot.Type.ARMOR) {
                ItemStack stack = mob.getItemBySlot(slot);
                if (stack.isEmpty() || isBanner(stack)) {
                    continue;
                }
                mob.setItemSlot(slot, ItemStack.EMPTY);
            }
        }
        enhanced.setArmorEnhancement(true);
        for (IllagerArmorSetItem.Type type : IllagerArmorSetItem.Type.values()) {
            if (type.isTarget(mob)) {
                if (type.replaceWeapon()) {
                    replaceWeapon(mob, type);
                }
                break;
            }
        }
    }
}