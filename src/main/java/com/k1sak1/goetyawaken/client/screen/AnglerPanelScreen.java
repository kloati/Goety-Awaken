package com.k1sak1.goetyawaken.client.screen;

import java.util.Locale;

import javax.annotation.Nullable;

import com.k1sak1.goetyawaken.client.screen.widget.AnglerWidgets;
import com.k1sak1.goetyawaken.common.container.AnglerPanelMenu;
import com.k1sak1.goetyawaken.common.entities.ally.illager.AnglerServant;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AnglerPanelScreen extends AbstractContainerScreen<AnglerPanelMenu> {
    private static final int TITLE_X = 10;
    private static final int TITLE_Y = 10;
    private static final int STATE_X = 10;
    private static final int STATE_Y = 20;
    private static final int REASON_X = 10;
    private static final int REASON_Y = 30;
    private static final int FISH_X = 188;
    private static final int FISH_Y = 20;
    private static final int CATCH_X = 206;
    private static final int CATCH_Y = 20;
    private static final int FREE_X = 206;
    private static final int FREE_Y = 30;
    private static final int HAUL_X = 296;
    private static final int HAUL_Y = 15;
    private static final int HAUL_W = 28;
    private static final int HAUL_H = 18;
    private static final int BOX_LABEL_X = 12;
    private static final int BOX_LABEL_Y = 54;
    private static final int INV_LABEL_X = 12;
    private static final int INV_LABEL_Y = 107;
    private static final int ROD_LABEL_X = 92;
    private static final int ROD_LABEL_Y = 107;
    private static final int CFG_LABEL_X = 12;
    private static final int CFG_LABEL_Y = 160;
    private static final int TOGGLE_A_X = 12;
    private static final int TOGGLE_B_X = 86;
    private static final int TOGGLE_Y = 170;
    private static final int TOGGLE_TEXT_A_X = 36;
    private static final int TOGGLE_TEXT_B_X = 110;
    private static final int TOGGLE_TEXT_Y = 176;
    private static final int CHEST_X = 180;
    private static final int CHEST_Y = 55;
    private static final int STORE_LABEL_X = 198;
    private static final int STORE_LABEL_Y = 58;
    private static final int STORE_NAME_X = 202;
    private static final int STORE_ROW_Y = 74;
    private static final int STORE_ROW2_Y = 104;
    private static final int STORE_STATUS_X = 202;
    private static final int STORE_STATUS_Y = 88;
    private static final int STORE_STATUS2_Y = 118;
    private static final int STORE_STATUS_WIDTH = 86;
    private static final int BIND_BTN_X = 292;
    private static final int BIND_BTN_W = 28;
    private static final int BIND_BTN_H = 18;
    private static final int BIND_BTN_Y = 80;
    private static final int BIND_BTN2_Y = 110;
    private static final int CROSS_X = 322;
    private static final int CROSS_Y = 80;
    private static final int CROSS2_Y = 110;
    private static final int PLAYER_LABEL_X = 89;
    private static final int PLAYER_LABEL_Y = 204;
    private static final int COLOR_TITLE = 0xFFE2A0;
    private static final int COLOR_TEXT = 0xE8E0D0;
    private static final int COLOR_DIM = 0xA89884;
    private static final int COLOR_OK = 0x96DC96;

    public AnglerPanelScreen(AnglerPanelMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = AnglerWidgets.PANEL_WIDTH;
        this.imageHeight = AnglerWidgets.PANEL_HEIGHT;
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = TITLE_X;
        this.titleLabelY = TITLE_Y;
        this.inventoryLabelX = PLAYER_LABEL_X;
        this.inventoryLabelY = PLAYER_LABEL_Y;
        AnglerWidgets.Toggle fishing = new AnglerWidgets.Toggle(this.leftPos + TOGGLE_A_X, this.topPos + TOGGLE_Y,
                new ItemStack(Items.FISHING_ROD), this.menu::isFishingEnabled,
                () -> this.press(AnglerPanelMenu.BUTTON_TOGGLE_FISHING));
        fishing.setTooltip(Tooltip.create(Component.translatable("gui.goetyawaken.angler.opt.fishing.desc")));
        this.addRenderableWidget(fishing);
        AnglerWidgets.Toggle boat = new AnglerWidgets.Toggle(this.leftPos + TOGGLE_B_X, this.topPos + TOGGLE_Y,
                new ItemStack(Items.OAK_BOAT), this.menu::isBoatEnabled,
                () -> this.press(AnglerPanelMenu.BUTTON_TOGGLE_BOAT));
        boat.setTooltip(Tooltip.create(Component.translatable("gui.goetyawaken.angler.opt.boat.desc")));
        this.addRenderableWidget(boat);

        AnglerWidgets.TextButton catchBind = new AnglerWidgets.TextButton(this.leftPos + BIND_BTN_X,
                this.topPos + BIND_BTN_Y, BIND_BTN_W, BIND_BTN_H,
                Component.translatable("gui.goetyawaken.angler.bind"),
                () -> this.press(AnglerPanelMenu.BUTTON_BIND_CATCH), () -> true);
        catchBind.setTooltip(Tooltip.create(Component.translatable("gui.goetyawaken.angler.bind.desc")
                .append("\n").append(Component.translatable("gui.goetyawaken.angler.store.catch.hint"))));
        this.addRenderableWidget(catchBind);
        AnglerWidgets.TextButton toolBind = new AnglerWidgets.TextButton(this.leftPos + BIND_BTN_X,
                this.topPos + BIND_BTN2_Y, BIND_BTN_W, BIND_BTN_H,
                Component.translatable("gui.goetyawaken.angler.bind"),
                () -> this.press(AnglerPanelMenu.BUTTON_BIND_TOOL), () -> true);
        toolBind.setTooltip(Tooltip.create(Component.translatable("gui.goetyawaken.angler.bind.desc")
                .append("\n").append(Component.translatable("gui.goetyawaken.angler.store.tool.hint"))));
        this.addRenderableWidget(toolBind);
        AnglerWidgets.Cross catchCross = new AnglerWidgets.Cross(this.leftPos + CROSS_X, this.topPos + CROSS_Y,
                () -> this.press(AnglerPanelMenu.BUTTON_UNBIND_CATCH));
        catchCross.setTooltip(Tooltip.create(Component.translatable("gui.goetyawaken.angler.unbind.desc")));
        this.addRenderableWidget(catchCross);
        AnglerWidgets.Cross toolCross = new AnglerWidgets.Cross(this.leftPos + CROSS_X, this.topPos + CROSS2_Y,
                () -> this.press(AnglerPanelMenu.BUTTON_UNBIND_TOOL));
        toolCross.setTooltip(Tooltip.create(Component.translatable("gui.goetyawaken.angler.unbind.desc")));
        this.addRenderableWidget(toolCross);
        AnglerWidgets.TextButton haul = new AnglerWidgets.TextButton(this.leftPos + HAUL_X, this.topPos + HAUL_Y,
                HAUL_W, HAUL_H, Component.translatable("gui.goetyawaken.angler.haul"),
                () -> this.press(AnglerPanelMenu.BUTTON_FORCE_HAUL), () -> true);
        haul.setTooltip(Tooltip.create(Component.translatable("gui.goetyawaken.angler.haul.desc")));
        this.addRenderableWidget(haul);
    }

    @Override
    public void containerTick() {
        super.containerTick();
        if (this.minecraft != null && this.minecraft.player != null
                && !this.menu.stillValid(this.minecraft.player)) {
            this.onClose();
        }
    }

    private void press(int id) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        }
    }

    @Nullable
    private AnglerServant angler() {
        return this.menu.anglerView();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        AnglerWidgets.drawPanel(graphics, this.leftPos, this.topPos);
        graphics.renderItem(new ItemStack(Items.COD), this.leftPos + FISH_X, this.topPos + FISH_Y);
        graphics.renderItem(new ItemStack(Items.CHEST), this.leftPos + CHEST_X, this.topPos + CHEST_Y);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        AnglerServant angler = this.angler();
        graphics.drawString(this.font, this.title, TITLE_X, TITLE_Y, COLOR_TITLE, false);
        Component state = angler == null ? Component.translatable("gui.goetyawaken.angler.state.disabled")
                : Component.translatable("gui.goetyawaken.angler.state."
                        + angler.state().name().toLowerCase(Locale.ROOT));
        graphics.drawString(this.font,
                Component.translatable("gui.goetyawaken.angler.state", state), STATE_X, STATE_Y, COLOR_TEXT, false);
        Component reason = angler == null ? Component.empty() : Component.translatable(angler.reason().key());
        graphics.drawString(this.font,
                Component.translatable("gui.goetyawaken.angler.reason", reason), REASON_X, REASON_Y, COLOR_DIM, false);
        int catches = angler == null ? 0 : angler.catchCountView();
        int free = angler == null ? 0 : angler.freeSlotsView();
        graphics.drawString(this.font,
                Component.translatable("gui.goetyawaken.angler.catch", catches), CATCH_X, CATCH_Y, COLOR_TEXT, false);
        graphics.drawString(this.font,
                Component.translatable("gui.goetyawaken.angler.free", free), FREE_X, FREE_Y, COLOR_TEXT, false);
        graphics.drawString(this.font, Component.translatable("gui.goetyawaken.angler.box"), BOX_LABEL_X, BOX_LABEL_Y,
                COLOR_TITLE, false);
        graphics.drawString(this.font, Component.translatable("gui.goetyawaken.angler.inv"), INV_LABEL_X, INV_LABEL_Y,
                COLOR_TITLE, false);
        graphics.drawString(this.font, Component.translatable("gui.goetyawaken.angler.rod"), ROD_LABEL_X, ROD_LABEL_Y,
                COLOR_TITLE, false);
        graphics.drawString(this.font, this.playerInventoryTitle, PLAYER_LABEL_X, PLAYER_LABEL_Y, COLOR_DIM, false);
        graphics.drawString(this.font, Component.translatable("gui.goetyawaken.angler.cfg"), CFG_LABEL_X, CFG_LABEL_Y,
                COLOR_TITLE, false);
        graphics.drawString(this.font, Component.translatable("gui.goetyawaken.angler.opt.fishing"), TOGGLE_TEXT_A_X,
                TOGGLE_TEXT_Y, COLOR_TEXT, false);
        graphics.drawString(this.font, Component.translatable("gui.goetyawaken.angler.opt.boat"), TOGGLE_TEXT_B_X,
                TOGGLE_TEXT_Y, COLOR_TEXT, false);
        graphics.drawString(this.font, Component.translatable("gui.goetyawaken.angler.store"), STORE_LABEL_X,
                STORE_LABEL_Y, COLOR_TITLE, false);
        graphics.drawString(this.font, Component.translatable("gui.goetyawaken.angler.store.catch"), STORE_NAME_X,
                STORE_ROW_Y, COLOR_TEXT, false);
        graphics.drawString(this.font, Component.translatable("gui.goetyawaken.angler.store.tool"), STORE_NAME_X,
                STORE_ROW2_Y, COLOR_TEXT, false);
        BlockPos catchStore = angler == null ? null : angler.catchStoreView();
        BlockPos toolStore = angler == null ? null : angler.toolStoreView();
        this.drawClipped(graphics, storeText(catchStore), STORE_STATUS_Y, catchStore == null ? COLOR_DIM : COLOR_OK);
        this.drawClipped(graphics, storeText(toolStore), STORE_STATUS2_Y, toolStore == null ? COLOR_DIM : COLOR_OK);
    }

    private void drawClipped(GuiGraphics graphics, Component text, int y, int color) {
        String value = text.getString();
        String clipped = this.font.plainSubstrByWidth(value, STORE_STATUS_WIDTH);
        if (!clipped.equals(value)) {
            clipped = this.font.plainSubstrByWidth(value, STORE_STATUS_WIDTH - 6) + "..";
        }
        graphics.drawString(this.font, clipped, STORE_STATUS_X, y, color, false);
    }

    private Component storeText(@Nullable BlockPos pos) {
        if (pos == null) {
            return Component.translatable("gui.goetyawaken.angler.unbound");
        }
        return Component.translatable("gui.goetyawaken.angler.bound", pos.getX(), pos.getY(), pos.getZ());
    }
}