package com.k1sak1.goetyawaken.client.screen.widget;

import java.util.function.BooleanSupplier;

import com.k1sak1.goetyawaken.GoetyAwaken;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class AnglerWidgets {
    public static final ResourceLocation TEXTURE = GoetyAwaken
            .location("textures/gui/container/angler_panel.png");
    public static final int TEXTURE_WIDTH = 512;
    public static final int TEXTURE_HEIGHT = 320;
    public static final int PANEL_WIDTH = 340;
    public static final int PANEL_HEIGHT = 296;

    public static final int TOGGLE_U = 344;
    public static final int TOGGLE_V = 4;
    public static final int TOGGLE_STEP = 22;
    public static final int TOGGLE_SIZE = 20;
    public static final int ACTION_U = 344;
    public static final int ACTION_V = 30;
    public static final int ACTION_STEP = 30;
    public static final int ACTION_WIDTH = 28;
    public static final int ACTION_HEIGHT = 18;
    public static final int CROSS_U = 344;
    public static final int CROSS_V = 54;
    public static final int CROSS_STEP = 18;
    public static final int CROSS_SIZE = 14;
    public static final int ICON_U = 344;
    public static final int ICON_V = 74;
    public static final int ICON_STEP = 18;
    public static final int ICON_SIZE = 16;

    private AnglerWidgets() {
    }

    public static void drawPanel(GuiGraphics graphics, int x, int y) {
        blitRegion(graphics, x, y, 0, 0, PANEL_WIDTH, PANEL_HEIGHT);
    }


    public static void drawToggle(GuiGraphics graphics, int x, int y, boolean on, boolean hovered) {
        int row = on ? hovered ? 1 : 0 : hovered ? 3 : 2;
        blitRegion(graphics, x, y, TOGGLE_U + row * TOGGLE_STEP, TOGGLE_V, TOGGLE_SIZE, TOGGLE_SIZE);
    }

    public static void drawCross(GuiGraphics graphics, int x, int y, boolean hovered, boolean active) {
        int state = !active ? 2 : hovered ? 1 : 0;
        blitRegion(graphics, x, y, CROSS_U + state * CROSS_STEP, CROSS_V, CROSS_SIZE, CROSS_SIZE);
    }

    public static void drawAction(GuiGraphics graphics, int x, int y, int width, int height, int state) {
        blitRegion(graphics, x, y, ACTION_U + state * ACTION_STEP, ACTION_V, width, height);
    }

    public static void drawSmall(GuiGraphics graphics, int x, int y, int index) {
        blitRegion(graphics, x, y, ICON_U + index * ICON_STEP, ICON_V, ICON_SIZE, ICON_SIZE);
    }

    private static void blitRegion(GuiGraphics graphics, int x, int y, int u, int v, int width, int height) {
        graphics.blit(TEXTURE, x, y, 0, (float) u, (float) v, width, height, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    public static class Toggle extends AbstractButton {
        private final ItemStack icon;
        private final BooleanSupplier state;

        public Toggle(int x, int y, ItemStack icon, BooleanSupplier state, Runnable action) {
            super(x, y, TOGGLE_SIZE, TOGGLE_SIZE, Component.empty());
            this.icon = icon;
            this.state = state;
            this.action = action;
        }

        private final Runnable action;

        @Override
        public void onPress() {
            this.action.run();
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            drawToggle(graphics, this.getX(), this.getY(), this.state.getAsBoolean(), this.isHoveredOrFocused());
            graphics.renderItem(this.icon, this.getX() + 2, this.getY() + 2);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
        }
    }

    public static class Cross extends AbstractButton {
        private final Runnable action;

        public Cross(int x, int y, Runnable action) {
            super(x, y, CROSS_SIZE, CROSS_SIZE, Component.empty());
            this.action = action;
        }

        @Override
        public void onPress() {
            this.action.run();
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            drawCross(graphics, this.getX(), this.getY(), this.isHoveredOrFocused(), this.active);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
        }
    }

    public static class TextButton extends AbstractButton {
        private final Runnable action;
        private final BooleanSupplier enabled;

        public TextButton(int x, int y, int width, int height, Component message, Runnable action,
                BooleanSupplier enabled) {
            super(x, y, width, height, message);
            this.action = action;
            this.enabled = enabled;
        }

        @Override
        public void onPress() {
            this.action.run();
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            boolean usable = this.enabled.getAsBoolean();
            int state = !usable ? 3 : this.isHoveredOrFocused() ? (this.isFocused() ? 2 : 1) : 0;
            drawAction(graphics, this.getX(), this.getY(), this.width, this.height, state);
            graphics.drawCenteredString(net.minecraft.client.Minecraft.getInstance().font, this.getMessage(),
                    this.getX() + this.width / 2, this.getY() + (this.height - 8) / 2,
                    usable ? 0xE8E0D0 : 0x8A7A68);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
        }
    }
}