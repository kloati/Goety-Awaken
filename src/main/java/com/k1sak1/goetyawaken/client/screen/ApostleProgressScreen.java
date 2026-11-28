package com.k1sak1.goetyawaken.client.screen;

import com.k1sak1.goetyawaken.common.network.ModNetwork;
import com.k1sak1.goetyawaken.common.network.client.SApostleProgressSyncPacket;
import com.k1sak1.goetyawaken.common.network.server.CApostleUpgradeSelectPacket;
import com.k1sak1.goetyawaken.common.upgrades.ApostleUpgradeData;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

public class ApostleProgressScreen extends Screen {
    private static final ResourceLocation TEXTURE = new ResourceLocation("goetyawaken",
            "textures/gui/apostle_progress.png");
    private static final int TEX_SIZE = 256;

    private static final int ROW_COUNT = 12;
    private static final int ROW_HEIGHT = 56;
    private static final int ROW_BORDER = 3;
    private static final int DESC_MAX_LINES = 4;
    private static final long HOLD_DURATION_NANOS = 3_000_000_000L;

    private static final int PANEL_MARGIN = 4;
    private static final int PANEL_BORDER = 6;
    private static final int TITLE_HEIGHT = 24;

    private final int entityId;
    private final ApostleUpgradeData data;
    private final double[] targets;
    private int scrollOffset = 0;
    private int visibleRows;
    private int holdRow = -1;
    private long holdStartNanos = 0L;
    private boolean promoted = false;

    public ApostleProgressScreen(SApostleProgressSyncPacket packet) {
        super(Component.translatable("screen.goetyawaken.apostle_progress.title", packet.getEntityName()));
        this.entityId = packet.getEntityId();
        this.data = ApostleUpgradeData.loadNBT(packet.getDataTag());
        this.targets = packet.getTargets();
    }

    @Override
    protected void init() {
        super.init();
        this.visibleRows = Math.max(1, (listBottom() - listTop()) / ROW_HEIGHT);
        this.scrollOffset = Mth.clamp(this.scrollOffset, 0, Math.max(0, ROW_COUNT - this.visibleRows));
        this.holdRow = -1;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (this.holdRow >= 0) {
            return true;
        }
        int maxScroll = Math.max(0, ROW_COUNT - this.visibleRows);
        this.scrollOffset = Mth.clamp(this.scrollOffset - (int) delta, 0, maxScroll);
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && !this.promoted) {
            int row = rowAt(mouseX, mouseY);
            if (row >= 0 && isAchieved(row)) {
                this.holdRow = row;
                this.holdStartNanos = System.nanoTime();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            this.holdRow = -1;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(gui);
        drawPanel(gui);
        drawTitleBar(gui);
        double holdProgress = updateHoldProgress(mouseX, mouseY);
        drawScrollBar(gui);
        int listX = listX();
        int listW = listW();
        int listTop = listTop();
        int hoverRow = -1;
        for (int i = 0; i < this.visibleRows; i++) {
            int row = i + this.scrollOffset;
            if (row >= ROW_COUNT) {
                break;
            }
            int rowY = listTop + i * ROW_HEIGHT;
            if (rowY + ROW_HEIGHT > listBottom()) {
                break;
            }
            renderRow(gui, row, listX, rowY, listW, holdProgress);
            if (this.holdRow < 0 && isAchieved(row)
                    && isMouseIn(mouseX, mouseY, listX, rowY, listW, ROW_HEIGHT)) {
                hoverRow = row;
            }
        }
        if (hoverRow >= 0) {
            gui.renderTooltip(this.font,
                    Component.translatable("tooltip.goetyawaken.apostle_progress.hold_to_promote"), mouseX, mouseY);
        }
    }

    private int panelX() {
        return PANEL_MARGIN;
    }

    private int panelY() {
        return PANEL_MARGIN;
    }

    private int panelW() {
        return this.width - PANEL_MARGIN * 2;
    }

    private int panelH() {
        return this.height - PANEL_MARGIN * 2;
    }

    private int innerX() {
        return panelX() + PANEL_BORDER;
    }

    private int innerY() {
        return panelY() + PANEL_BORDER;
    }

    private int innerW() {
        return panelW() - PANEL_BORDER * 2;
    }

    private int listX() {
        return innerX() + 4;
    }

    private int listRight() {
        return innerX() + innerW() - 10;
    }

    private int listW() {
        return listRight() - listX();
    }

    private int listTop() {
        return innerY() + TITLE_HEIGHT + 3;
    }

    private int listBottom() {
        return panelY() + panelH() - PANEL_BORDER;
    }

    private void blit(GuiGraphics gui, int x, int y, int w, int h, int u, int v, int uw, int vh) {
        gui.blit(TEXTURE, x, y, w, h, u, v, uw, vh, TEX_SIZE, TEX_SIZE);
    }

    private void blitTiled(GuiGraphics gui, int x, int y, int width, int height, int u, int v, int tileW,
            int tileH) {
        for (int ty = 0; ty < height; ty += tileH) {
            int th = Math.min(tileH, height - ty);
            for (int tx = 0; tx < width; tx += tileW) {
                int tw = Math.min(tileW, width - tx);
                gui.blit(TEXTURE, x + tx, y + ty, tw, th, u, v, tw, th, TEX_SIZE, TEX_SIZE);
            }
        }
    }

    private void drawPanel(GuiGraphics gui) {
        int x = panelX();
        int y = panelY();
        int w = panelW();
        int h = panelH();
        blit(gui, x, y, 6, 6, 0, 0, 6, 6);
        blit(gui, x + w - 6, y, 6, 6, 6, 0, 6, 6);
        blit(gui, x, y + h - 6, 6, 6, 12, 0, 6, 6);
        blit(gui, x + w - 6, y + h - 6, 6, 6, 18, 0, 6, 6);
        blit(gui, x + 6, y, w - 12, 6, 24, 0, 1, 6);
        blit(gui, x + 6, y + h - 6, w - 12, 6, 25, 0, 1, 6);
        blit(gui, x, y + 6, 6, h - 12, 26, 0, 6, 1);
        blit(gui, x + w - 6, y + 6, 6, h - 12, 32, 0, 6, 1);
        blitTiled(gui, x + 6, y + 6, w - 12, h - 12, 38, 0, 32, 32);
    }

    private void drawTitleBar(GuiGraphics gui) {
        int x = innerX();
        int y = innerY();
        int w = innerW();
        gui.fill(x, y, x + w, y + TITLE_HEIGHT, 0x78000000);
        gui.fill(x, y + TITLE_HEIGHT, x + w, y + TITLE_HEIGHT + 1, 0xFF966E2C);
        gui.fill(x, y + TITLE_HEIGHT + 1, x + w, y + TITLE_HEIGHT + 2, 0xFF1A100A);
        int centerX = x + w / 2;
        int titleWidth = this.font.width(this.title);
        blit(gui, centerX - titleWidth / 2 - 24, y + 3, 18, 18, 72, 0, 18, 18);
        gui.drawString(this.font, this.title, centerX - titleWidth / 2, y + 8, 0xFFECD696);
        blit(gui, x + 8, y + 8, 8, 8, 96, 0, 8, 8);
        blit(gui, x + w - 16, y + 8, 8, 8, 108, 0, 8, 8);
    }

    private void drawScrollBar(GuiGraphics gui) {
        int maxScroll = Math.max(0, ROW_COUNT - this.visibleRows);
        if (maxScroll <= 0) {
            return;
        }
        int x = this.innerX() + this.innerW() - 6;
        int top = listTop();
        int bottom = listBottom();
        gui.fill(x, top, x + 5, bottom, 0xFF050403);
        gui.fill(x + 1, top + 1, x + 4, bottom - 1, 0xFF2C1913);
        int trackH = bottom - top;
        int thumbH = Math.max(16, trackH * this.visibleRows / ROW_COUNT);
        int thumbY = top + this.scrollOffset * (trackH - thumbH) / maxScroll;
        blit(gui, x - 1, thumbY, 5, thumbH, 7, 80, 5, 16);
    }

    private double updateHoldProgress(double mouseX, double mouseY) {
        if (this.holdRow < 0 || this.promoted) {
            return -1.0;
        }
        int titleNumber = this.holdRow;
        int rowWidth = listW();
        int i = titleNumber - this.scrollOffset;
        int rowY = listTop() + i * ROW_HEIGHT;
        if (i < 0 || i >= this.visibleRows || rowY + ROW_HEIGHT > listBottom()
                || !isMouseIn(mouseX, mouseY, listX(), rowY, rowWidth, ROW_HEIGHT)) {
            this.holdRow = -1;
            return -1.0;
        }
        double progress = (System.nanoTime() - this.holdStartNanos) / (double) HOLD_DURATION_NANOS;
        if (progress >= 1.0) {
            this.promoted = true;
            this.holdRow = -1;
            ModNetwork.sendToServer(new CApostleUpgradeSelectPacket(this.entityId, titleNumber));
            this.onClose();
            return -1.0;
        }
        return progress;
    }

    private void renderRow(GuiGraphics gui, int row, int x, int rowY, int width, double holdProgress) {
        boolean achieved = isAchieved(row);
        boolean holding = row == this.holdRow && holdProgress >= 0.0;
        drawRowFrame(gui, x, rowY, width, ROW_HEIGHT, achieved);

        int progressAreaWidth = Math.min(Math.max(width / 3, 90), 160);
        int textAreaWidth = Math.max(width - progressAreaWidth - 8, 60);

        String title = Component.translatable("title.goety." + row).getString().trim();
        if (achieved) {
            title = title + " " + Component.translatable("gui.goetyawaken.apostle_progress.selectable").getString();
        }
        gui.drawString(this.font, trimText(title, textAreaWidth), x + 6, rowY + 5,
                achieved ? 0xFFFFD700 : 0xFFEBE8E2);

        List<String> descLines = wrapText(descFor(row), textAreaWidth);
        for (int line = 0; line < descLines.size(); line++) {
            gui.drawString(this.font, descLines.get(line), x + 6, rowY + 17 + line * 9,
                    achieved ? 0xFFD6D4B6 : 0xFF9E9A92);
        }

        int barX = x + width - progressAreaWidth + 2;
        int barW = progressAreaWidth - 4;
        if (hasSecondaryCondition(row)) {
            double firstValue = currentFor(row);
            double firstTarget = targetFor(row);
            double secondValue = secondaryCurrent(row);
            double secondTarget = secondaryTarget(row);
            boolean firstMet = firstTarget > 0 && firstValue >= firstTarget;
            boolean secondMet = secondTarget > 0 && secondValue >= secondTarget;
            gui.drawString(this.font,
                    trimText(formatValue(firstValue) + " / " + formatValue(firstTarget), barW),
                    barX, rowY + 6, firstMet ? 0xFFFFE080 : 0xFFC0BCB2);
            drawBar(gui, barX, rowY + 17, barW,
                    firstTarget <= 0 ? 0.0 : Math.min(1.0, firstValue / firstTarget), firstMet);
            gui.drawString(this.font,
                    trimText(formatValue(secondValue) + " / " + formatValue(secondTarget), barW),
                    barX, rowY + 27, secondMet ? 0xFFFFE080 : 0xFFC0BCB2);
            drawBar(gui, barX, rowY + 38, barW,
                    secondTarget <= 0 ? 0.0 : Math.min(1.0, secondValue / secondTarget), secondMet);
        } else {
            double current = currentFor(row);
            double target = targetFor(row);
            gui.drawString(this.font, trimText(formatValue(current) + " / " + formatValue(target), barW),
                    barX, rowY + 6, achieved ? 0xFFFFE080 : 0xFFC0BCB2);
            drawBar(gui, barX, rowY + 20, barW, target <= 0 ? 0.0 : Math.min(1.0, current / target), achieved);
        }

        if (holding) {
            gui.fill(x + ROW_BORDER, rowY + ROW_BORDER, x + width - ROW_BORDER, rowY + ROW_HEIGHT - ROW_BORDER,
                    0x2EFFD700);
            int barY = rowY + ROW_HEIGHT - 4;
            gui.fill(x, barY, x + width, rowY + ROW_HEIGHT, 0xFF1A100A);
            int filled = (int) (width * holdProgress);
            if (filled > 0) {
                gui.fill(x, barY, x + filled, rowY + ROW_HEIGHT, 0xFFFFD700);
            }
        }
    }

    private void drawRowFrame(GuiGraphics gui, int x, int y, int w, int h, boolean gold) {
        if (gold) {
            blit(gui, x, y, 3, 3, 56, 40, 3, 3);
            blit(gui, x + w - 3, y, 3, 3, 59, 40, 3, 3);
            blit(gui, x, y + h - 3, 3, 3, 62, 40, 3, 3);
            blit(gui, x + w - 3, y + h - 3, 3, 3, 65, 40, 3, 3);
            blit(gui, x + 3, y, w - 6, 3, 68, 40, 1, 3);
            blit(gui, x + 3, y + h - 3, w - 6, 3, 69, 40, 1, 3);
            blit(gui, x, y + 3, 3, h - 6, 70, 40, 3, 1);
            blit(gui, x + w - 3, y + 3, 3, h - 6, 73, 40, 3, 1);
            blitTiled(gui, x + 3, y + 3, w - 6, h - 6, 76, 40, 32, 32);
        } else {
            blit(gui, x, y, 3, 3, 0, 40, 3, 3);
            blit(gui, x + w - 3, y, 3, 3, 3, 40, 3, 3);
            blit(gui, x, y + h - 3, 3, 3, 6, 40, 3, 3);
            blit(gui, x + w - 3, y + h - 3, 3, 3, 9, 40, 3, 3);
            blit(gui, x + 3, y, w - 6, 3, 12, 40, 1, 3);
            blit(gui, x + 3, y + h - 3, w - 6, 3, 13, 40, 1, 3);
            blit(gui, x, y + 3, 3, h - 6, 14, 40, 3, 1);
            blit(gui, x + w - 3, y + 3, 3, h - 6, 17, 40, 3, 1);
            blitTiled(gui, x + 3, y + 3, w - 6, h - 6, 20, 40, 32, 32);
        }
    }

    private void drawBar(GuiGraphics gui, int barX, int barY, int barW, double ratio, boolean met) {
        blit(gui, barX, barY, barW, 8, 0, 80, 1, 8);
        int filled = (int) (barW * ratio);
        if (filled > 0) {
            blit(gui, barX, barY, filled, 8, met ? 2 : 1, 80, 1, 8);
        }
    }

    private int rowAt(double mouseX, double mouseY) {
        int listX = listX();
        int listW = listW();
        int listTop = listTop();
        if (mouseX < listX || mouseX > listX + listW || mouseY < listTop) {
            return -1;
        }
        int i = (int) ((mouseY - listTop) / ROW_HEIGHT);
        if (i < 0 || i >= this.visibleRows) {
            return -1;
        }
        int rowY = listTop + i * ROW_HEIGHT;
        if (rowY + ROW_HEIGHT > listBottom()) {
            return -1;
        }
        int row = i + this.scrollOffset;
        return row < ROW_COUNT ? row : -1;
    }

    private boolean isMouseIn(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    private String descFor(int row) {
        return switch (row) {
            case 3 -> Component.translatable("gui.goetyawaken.apostle_progress.condition.3",
                    formatValue(this.targets[3]), formatValue(this.targets[4])).getString();
            case 4 -> Component.translatable("gui.goetyawaken.apostle_progress.condition.4",
                    formatValue(this.targets[5]), formatValue(this.targets[6])).getString();
            case 5 -> Component.translatable("gui.goetyawaken.apostle_progress.condition.5",
                    formatValue(this.targets[7]), formatValue(this.targets[8])).getString();
            default -> Component.translatable("gui.goetyawaken.apostle_progress.condition." + row,
                    formatValue(targetFor(row))).getString();
        };
    }

    private List<String> wrapText(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        String remaining = text.trim();
        while (!remaining.isEmpty() && lines.size() < DESC_MAX_LINES) {
            if (this.font.width(remaining) <= maxWidth) {
                lines.add(remaining);
                break;
            }
            int fit = remaining.length();
            while (fit > 0 && this.font.width(remaining.substring(0, fit)) > maxWidth) {
                fit--;
            }
            if (fit <= 0) {
                break;
            }
            int space = remaining.lastIndexOf(' ', fit);
            int cut = space > 0 ? space : fit;
            lines.add(remaining.substring(0, cut).trim());
            remaining = remaining.substring(cut).trim();
        }
        return lines;
    }

    private String trimText(String text, int maxWidth) {
        if (this.font.width(text) <= maxWidth) {
            return text;
        }
        String result = text;
        while (this.font.width(result) > maxWidth && !result.isEmpty()) {
            result = result.substring(0, result.length() - 1);
        }
        return result + "...";
    }

    private double currentFor(int row) {
        return switch (row) {
            case 0 -> this.data.getHealAmount();
            case 1 -> this.data.getDamageDealt();
            case 2 -> this.data.getBlightKills();
            case 3 -> this.data.getWitherDamage();
            case 4 -> this.data.getWardenDamage();
            case 5 -> this.data.getPositiveEffects();
            case 6 -> this.data.getBlazeKills();
            case 7 -> this.data.getTradingProgress();
            case 8 -> this.data.getFrozenDamage();
            case 9 -> this.data.getSwiftTicks();
            case 10 -> this.data.getCultistFollowers();
            case 11 -> this.data.getVillagerKills();
            default -> 0;
        };
    }

    private double targetFor(int row) {
        return switch (row) {
            case 0 -> this.targets[0];
            case 1 -> this.targets[1];
            case 2 -> this.targets[2];
            case 3 -> this.targets[3];
            case 4 -> this.targets[5];
            case 5 -> this.targets[7];
            case 6 -> this.targets[9];
            case 7 -> this.targets[10];
            case 8 -> this.targets[11];
            case 9 -> this.targets[12];
            case 10 -> this.targets[13];
            case 11 -> this.targets[14];
            default -> 1;
        };
    }

    private boolean isAchieved(int row) {
        return switch (row) {
            case 3 -> this.data.getWitherDamage() >= this.targets[3]
                    && this.data.getWitherKills() >= this.targets[4];
            case 4 -> this.data.getWardenDamage() >= this.targets[5]
                    && this.data.getWardenKills() >= this.targets[6];
            case 5 -> this.data.getPositiveEffects() >= this.targets[7]
                    || this.data.getNegativeEffects() >= this.targets[8];
            default -> currentFor(row) >= targetFor(row);
        };
    }

    private boolean hasSecondaryCondition(int row) {
        return row == 3 || row == 4 || row == 5;
    }

    private double secondaryCurrent(int row) {
        return switch (row) {
            case 3 -> this.data.getWitherKills();
            case 4 -> this.data.getWardenKills();
            case 5 -> this.data.getNegativeEffects();
            default -> 0;
        };
    }

    private double secondaryTarget(int row) {
        return switch (row) {
            case 3 -> this.targets[4];
            case 4 -> this.targets[6];
            case 5 -> this.targets[8];
            default -> 0;
        };
    }

    private String formatValue(double value) {
        if (value >= 1.0E7) {
            return String.format("%.1fM", value / 1.0E6);
        }
        if (value >= 1.0E4) {
            return String.format("%.1fk", value / 1000.0);
        }
        return String.format("%.0f", value);
    }
}
