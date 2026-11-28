package com.k1sak1.goetyawaken.client.events;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.utils.ExtraDurabilityHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.IItemDecorator;
import net.minecraftforge.client.event.RegisterItemDecorationsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = GoetyAwaken.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ExtraDurabilityDecorationEvents {
    private static final int BAR_WIDTH = 13;
    private static final int BAR_HEIGHT = 2;
    private static final int BAR_X_OFFSET = 2;
    private static final int BAR_Y_OFFSET = 13;
    private static final int BAR_BACKGROUND_COLOR = 0xFF000000;
    private static final int BAR_COLOR = 0xFF3AA6FF;

    private static final IItemDecorator EXTRA_DURABILITY_DECORATOR = (guiGraphics, font, stack, xOffset, yOffset) -> {
        int extra = ExtraDurabilityHelper.getExtra(stack);
        if (extra <= 0) {
            return false;
        }
        int maxExtra = ExtraDurabilityHelper.getMaxExtra(stack);
        if (maxExtra <= 0) {
            return false;
        }
        int width = Math.max(1, Math.round((float) BAR_WIDTH * (float) extra / (float) maxExtra));
        int x = xOffset + BAR_X_OFFSET;
        int y = yOffset + BAR_Y_OFFSET;
        guiGraphics.fill(RenderType.guiOverlay(), x, y, x + BAR_WIDTH, y + BAR_HEIGHT, BAR_BACKGROUND_COLOR);
        guiGraphics.fill(RenderType.guiOverlay(), x, y, x + width, y + 1, BAR_COLOR);
        return false;
    };

    @SubscribeEvent
    public static void onRegisterItemDecorations(RegisterItemDecorationsEvent event) {
        ForgeRegistries.ITEMS.forEach(item -> event.register(item, EXTRA_DURABILITY_DECORATOR));
    }
}