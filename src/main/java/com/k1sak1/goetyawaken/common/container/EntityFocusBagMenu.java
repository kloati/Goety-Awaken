package com.k1sak1.goetyawaken.common.container;

import com.k1sak1.goetyawaken.common.magic.focus.FocusBagHolder;
import com.k1sak1.goetyawaken.init.ModContainerTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

public class EntityFocusBagMenu extends AbstractContainerMenu {

    public static final int FOCUS_SLOTS = 10;

    private final Entity entity;

    public EntityFocusBagMenu(int containerId, Inventory playerInventory, Entity entity) {
        this(containerId, playerInventory, entity,
                entity instanceof FocusBagHolder holder ? holder.getFocusBag() : new ItemStackHandler(FOCUS_SLOTS));
    }

    public EntityFocusBagMenu(int containerId, Inventory playerInventory, FriendlyByteBuf data) {
        this(containerId, playerInventory, resolveEntity(playerInventory, data));
    }

    private EntityFocusBagMenu(int containerId, Inventory playerInventory, Entity entity, IItemHandler handler) {
        super(ModContainerTypes.ENTITY_FOCUS_BAG.get(), containerId);
        this.entity = entity;
        for (int i = 0; i < 5; i++) {
            this.addSlot(new SlotItemHandler(handler, i, 44 + i * 18, 25));
        }
        for (int i = 0; i < 5; i++) {
            this.addSlot(new SlotItemHandler(handler, 5 + i, 44 + i * 18, 43));
        }
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }
        for (int i = 0; i < 9; i++) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }

    private static Entity resolveEntity(Inventory playerInventory, FriendlyByteBuf data) {
        if (data == null) {
            return null;
        }
        int entityId = data.readVarInt();
        Entity entity = playerInventory.player.level().getEntity(entityId);
        return entity instanceof FocusBagHolder ? entity : null;
    }

    public Entity getEntity() {
        return this.entity;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            itemstack = slotStack.copy();
            if (index < FOCUS_SLOTS) {
                if (!this.moveItemStackTo(slotStack, FOCUS_SLOTS, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(slotStack, 0, FOCUS_SLOTS, false)) {
                return ItemStack.EMPTY;
            }
            if (slotStack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return itemstack;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.entity != null && this.entity.isAlive() && !this.entity.isRemoved()
                && player.level() == this.entity.level()
                && player.distanceToSqr(this.entity) <= 256.0D;
    }
}
