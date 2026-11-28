package com.k1sak1.goetyawaken.utils;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public final class ExtraDurabilityHelper {
    public static final String EXTRA_DURABILITY_KEY = "GoetyAwakenExtraDurability";
    private static final int INT_TAG_TYPE = 3;

    private ExtraDurabilityHelper() {
    }

    public static int getExtra(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(EXTRA_DURABILITY_KEY, INT_TAG_TYPE)) {
            return 0;
        }
        return Math.max(0, tag.getInt(EXTRA_DURABILITY_KEY));
    }

    public static int getMaxExtra(ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageableItem()) {
            return 0;
        }
        return stack.getMaxDamage();
    }

    public static boolean hasExtra(ItemStack stack) {
        return getExtra(stack) > 0;
    }

    public static void setExtra(ItemStack stack, int value) {
        if (stack.isEmpty()) {
            return;
        }
        int max = getMaxExtra(stack);
        if (max <= 0) {
            return;
        }
        int clamped = Mth.clamp(value, 0, max);
        if (clamped <= 0) {
            removeExtra(stack);
            return;
        }
        stack.getOrCreateTag().putInt(EXTRA_DURABILITY_KEY, clamped);
    }

    public static void removeExtra(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return;
        }
        tag.remove(EXTRA_DURABILITY_KEY);
        if (tag.isEmpty()) {
            stack.setTag(null);
        }
    }

    public static int addExtra(ItemStack stack, int amount) {
        if (amount <= 0) {
            return 0;
        }
        int max = getMaxExtra(stack);
        if (max <= 0) {
            return 0;
        }
        int current = getExtra(stack);
        if (current >= max) {
            return 0;
        }
        int added = Math.min(amount, max - current);
        setExtra(stack, current + added);
        return added;
    }

    public static int consumeExtra(ItemStack stack, int amount) {
        if (amount <= 0) {
            return 0;
        }
        int current = getExtra(stack);
        if (current <= 0) {
            return 0;
        }
        int consumed = Math.min(current, amount);
        setExtra(stack, current - consumed);
        return consumed;
    }

    public static int getRepairAmount(ItemStack stack) {
        return Math.max(stack.getMaxDamage() / 50, 5);
    }

    public static boolean isRepairModeItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.isDamaged() && stack.isRepairable()) {
            return true;
        }
        return stack.isDamageableItem() && getExtra(stack) < getMaxExtra(stack);
    }
}