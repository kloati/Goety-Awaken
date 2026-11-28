package com.k1sak1.goetyawaken.common.container;

import javax.annotation.Nullable;

import com.k1sak1.goetyawaken.common.container.slot.AnglerInventorySlot;
import com.k1sak1.goetyawaken.common.container.slot.AnglerRodSlot;
import com.k1sak1.goetyawaken.common.container.slot.WaystoneSlot;
import com.k1sak1.goetyawaken.common.entities.ai.angler.AnglerStorage;
import com.k1sak1.goetyawaken.common.entities.ally.illager.AnglerServant;
import com.k1sak1.goetyawaken.init.ModContainerTypes;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class AnglerPanelMenu extends AbstractContainerMenu {
    public static final int BUTTON_TOGGLE_FISHING = 0;
    public static final int BUTTON_TOGGLE_BOAT = 1;
    public static final int BUTTON_UNBIND_CATCH = 10;
    public static final int BUTTON_UNBIND_TOOL = 11;
    public static final int BUTTON_BIND_CATCH = 12;
    public static final int BUTTON_BIND_TOOL = 13;
    public static final int BUTTON_FORCE_HAUL = 20;
    public static final int BIND_SLOT_CATCH = 0;
    public static final int BIND_SLOT_TOOL = 1;
    public static final int SERVANT_SLOTS = 27;
    public static final int TOTAL_SLOTS = 63;

    private static final int CATCH_X = 12;
    private static final int CATCH_Y = 64;
    private static final int SERVANT_X = 12;
    private static final int SERVANT_Y = 117;
    private static final int ROD_X = 92;
    private static final int ROD_Y = 117;
    private static final int BIND_X = 180;
    private static final int BIND_CATCH_Y = 77;
    private static final int BIND_TOOL_Y = 107;
    private static final int PLAYER_X = 89;
    private static final int PLAYER_Y = 216;
    private static final int HOTBAR_Y = 274;

    @Nullable
    private final AnglerServant angler;

    public AnglerPanelMenu(int id, Inventory inventory, @Nullable AnglerServant angler) {
        super(ModContainerTypes.ANGLER_PANEL.get(), id);
        this.angler = angler;
        Container catchBox = angler != null ? angler.getCatchBox() : new SimpleContainer(AnglerStorage.CATCH_SLOTS);
        Container servantInventory = angler != null ? angler.getInventory() : new SimpleContainer(8);
        Container bindSlots = angler != null ? angler.getBindSlots() : new SimpleContainer(2);
        for (int row = 0; row < 2; ++row) {
            for (int i = 0; i < 8; ++i) {
                int index = i + row * 8;
                int x = CATCH_X + i * 18;
                int y = CATCH_Y + row * 18;
                this.addSlot(angler != null ? new AnglerInventorySlot(angler, catchBox, index, x, y)
                        : new Slot(catchBox, index, x, y));
            }
        }
        for (int row = 0; row < 2; ++row) {
            for (int i = 0; i < 4; ++i) {
                int index = i + row * 4;
                int x = SERVANT_X + i * 18;
                int y = SERVANT_Y + row * 18;
                this.addSlot(angler != null ? new AnglerInventorySlot(angler, servantInventory, index, x, y)
                        : new Slot(servantInventory, index, x, y));
            }
        }
        this.addSlot(angler != null ? new AnglerRodSlot(angler, ROD_X, ROD_Y)
                : new Slot(new SimpleContainer(1), 0, ROD_X, ROD_Y));
        this.addSlot(new WaystoneSlot(bindSlots, BIND_SLOT_CATCH, BIND_X, BIND_CATCH_Y));
        this.addSlot(new WaystoneSlot(bindSlots, BIND_SLOT_TOOL, BIND_X, BIND_TOOL_Y));
        for (int row = 0; row < 3; ++row) {
            for (int i = 0; i < 9; ++i) {
                this.addSlot(new Slot(inventory, i + row * 9 + 9, PLAYER_X + i * 18, PLAYER_Y + row * 18));
            }
        }
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(inventory, i, PLAYER_X + i * 18, HOTBAR_Y));
        }
    }

    public AnglerPanelMenu(int id, Inventory inventory, FriendlyByteBuf data) {
        this(id, inventory, resolve(inventory, data));
    }

    @Nullable
    private static AnglerServant resolve(Inventory inventory, FriendlyByteBuf data) {
        if (data == null) {
            return null;
        }
        int entityId = data.readVarInt();
        if (inventory.player.level().getEntity(entityId) instanceof AnglerServant angler) {
            return angler;
        }
        return null;
    }

    @Nullable
    public AnglerServant anglerView() {
        return this.angler;
    }

    public boolean isFishingEnabled() {
        return this.angler == null || this.angler.isFishingEnabled();
    }

    public boolean isBoatEnabled() {
        return this.angler == null || this.angler.isBoatEnabled();
    }

    public boolean canForceHaul() {
        return this.angler != null && !this.angler.isRemoved();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (this.angler == null || !this.stillValid(player)) {
            return false;
        }
        switch (id) {
            case BUTTON_TOGGLE_FISHING:
                this.angler.setFishingEnabled(!this.angler.isFishingEnabled());
                return true;
            case BUTTON_TOGGLE_BOAT:
                this.angler.setBoatEnabled(!this.angler.isBoatEnabled());
                return true;
            case BUTTON_BIND_CATCH:
                return this.bind(player, true);
            case BUTTON_BIND_TOOL:
                return this.bind(player, false);
            case BUTTON_UNBIND_CATCH:
                return this.unbind(true);
            case BUTTON_UNBIND_TOOL:
                return this.unbind(false);
            case BUTTON_FORCE_HAUL:
                if (this.angler.getTrueOwner() != player) {
                    return false;
                }
                this.angler.requestHaul();
                return true;
            default:
                return false;
        }
    }

    private boolean bind(Player player, boolean catchStorage) {
        ItemStack stone = this.angler.getBindSlots().getItem(catchStorage ? BIND_SLOT_CATCH : BIND_SLOT_TOOL);
        if (stone.isEmpty()) {
            stone = AnglerServant.findHeldWaystone(player);
        }
        if (stone.isEmpty()) {
            this.angler.notice("info.goetyawaken.angler.bind_need_stone");
            return false;
        }
        this.angler.bindFromWaystone(stone, catchStorage);
        return true;
    }

    private boolean unbind(boolean catchStorage) {
        boolean hadBinding = catchStorage ? this.angler.getDumpChestPos() != null
                : this.angler.getChestPos() != null;
        if (!hadBinding) {
            return false;
        }
        this.angler.unbindStorage(catchStorage);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack result = stack.copy();
        if (index < SERVANT_SLOTS) {
            if (!this.moveItemStackTo(stack, SERVANT_SLOTS, TOTAL_SLOTS, true)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, 24, SERVANT_SLOTS, false)
                && !this.moveItemStackTo(stack, 0, 24, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.angler != null && this.angler.isAlive() && !this.angler.isRemoved()
                && player.level() == this.angler.level() && player.distanceToSqr(this.angler) <= 256.0D;
    }
}