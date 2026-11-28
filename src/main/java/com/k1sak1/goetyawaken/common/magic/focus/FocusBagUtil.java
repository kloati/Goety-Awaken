package com.k1sak1.goetyawaken.common.magic.focus;

import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.projectiles.FlyingItem;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

public final class FocusBagUtil {

    private FocusBagUtil() {
    }

    public static boolean isEmpty(IItemHandler bag) {
        for (int i = 0; i < bag.getSlots(); i++) {
            if (!bag.getStackInSlot(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public static ItemStack createDrop(IItemHandler bag) {
        ItemStack drop = new ItemStack(ModItems.FOCUS_BAG.get());
        FocusBagItemHandler handler = FocusBagItemHandler.get(drop);
        for (int i = 0; i < bag.getSlots() && i + 1 < handler.getSlots(); i++) {
            ItemStack stack = bag.getStackInSlot(i);
            if (!stack.isEmpty()) {
                handler.setStackInSlot(i + 1, stack.copy());
            }
        }
        return drop;
    }

    public static void clear(IItemHandler bag) {
        for (int i = 0; i < bag.getSlots(); i++) {
            bag.extractItem(i, Integer.MAX_VALUE, false);
        }
    }

    public static void dropToOwner(Entity entity, LivingEntity owner, ItemStack stack) {
        if (owner != null) {
            FlyingItem flyingItem = new FlyingItem(ModEntityType.FLYING_ITEM.get(), entity.level(),
                    entity.getX(), entity.getY() + 1.0D, entity.getZ());
            flyingItem.setOwner(owner);
            flyingItem.setItem(stack);
            flyingItem.setParticle(ParticleTypes.SOUL);
            flyingItem.setSecondsCool(30);
            entity.level().addFreshEntity(flyingItem);
        } else {
            ItemEntity itemEntity = entity.spawnAtLocation(stack);
            if (itemEntity != null) {
                itemEntity.setExtendedLifetime();
            }
        }
    }
}
