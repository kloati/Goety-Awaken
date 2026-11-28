package com.k1sak1.goetyawaken.common.storage.container;

import com.k1sak1.goetyawaken.common.blocks.entity.SoulBlastFurnaceBlockEntity;
import com.k1sak1.goetyawaken.init.ModContainerTypes;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

public class SoulBlastFurnaceMenu extends AbstractFurnaceMenu {
    public SoulBlastFurnaceMenu(int pContainerId, Inventory pPlayerInventory) {
        super(ModContainerTypes.SOUL_BLAST_FURNACE.get(), RecipeType.BLASTING, RecipeBookType.BLAST_FURNACE,
                pContainerId, pPlayerInventory);
    }

    public SoulBlastFurnaceMenu(int pContainerId, Inventory pPlayerInventory, Container pContainer, ContainerData pData) {
        super(ModContainerTypes.SOUL_BLAST_FURNACE.get(), RecipeType.BLASTING, RecipeBookType.BLAST_FURNACE,
                pContainerId, pPlayerInventory, pContainer, pData);
    }

    @Override
    protected boolean isFuel(ItemStack pStack) {
        return SoulBlastFurnaceBlockEntity.isSoulSource(pStack);
    }
}
