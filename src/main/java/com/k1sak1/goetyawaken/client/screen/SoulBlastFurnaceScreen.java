package com.k1sak1.goetyawaken.client.screen;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.common.storage.container.SoulBlastFurnaceMenu;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.recipebook.BlastingRecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SoulBlastFurnaceScreen extends AbstractFurnaceScreen<SoulBlastFurnaceMenu> {
    private static final ResourceLocation TEXTURE = GoetyAwaken
            .location("textures/gui/container/soul_blast_furnace.png");

    public SoulBlastFurnaceScreen(SoulBlastFurnaceMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, new BlastingRecipeBookComponent(), pPlayerInventory, pTitle, TEXTURE);
    }
}
