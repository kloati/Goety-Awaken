package com.k1sak1.goetyawaken.common.magic.focus;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class FocusCastState {

    private int postCastCooldown;
    private final Map<Item, Integer> focusCooldowns = new HashMap<>();

    public void tick() {
        if (this.postCastCooldown > 0) {
            --this.postCastCooldown;
        }
        if (!this.focusCooldowns.isEmpty()) {
            Iterator<Map.Entry<Item, Integer>> iterator = this.focusCooldowns.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<Item, Integer> entry = iterator.next();
                if (entry.getValue() <= 1) {
                    iterator.remove();
                } else {
                    entry.setValue(entry.getValue() - 1);
                }
            }
        }
    }

    public int getPostCastCooldown() {
        return this.postCastCooldown;
    }

    public void setPostCastCooldown(int ticks) {
        this.postCastCooldown = Math.max(0, ticks);
    }

    public int getFocusCooldown(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        return this.focusCooldowns.getOrDefault(stack.getItem(), 0);
    }

    public void setFocusCooldown(ItemStack stack, int ticks) {
        if (stack.isEmpty() || ticks <= 0) {
            return;
        }
        this.focusCooldowns.put(stack.getItem(), ticks);
    }

    public void clear() {
        this.postCastCooldown = 0;
        this.focusCooldowns.clear();
    }
}
