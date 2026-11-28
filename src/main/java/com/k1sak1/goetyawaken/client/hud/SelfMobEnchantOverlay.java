package com.k1sak1.goetyawaken.client.hud;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantCapability;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantCategory;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantEventHandler;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class SelfMobEnchantOverlay implements IGuiOverlay {

    private static final int LINE_HEIGHT = 10;

    @Override
    public void render(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {
        if (!Config.showSelfMobEnchantHud) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.options.hideGui || minecraft.options.renderDebug) {
            return;
        }
        if (!(player.getMainHandItem().getItem() instanceof IWand)) {
            return;
        }
        MobEnchantCapability capability = MobEnchantEventHandler.getCapability(player);
        if (capability == null || !capability.hasMobEnchantment()) {
            return;
        }

        Font font = minecraft.font;
        int x = Config.selfMobEnchantHudX;
        int y = Config.selfMobEnchantHudY;
        guiGraphics.drawString(font,
                Component.translatable("goetyawaken.hud.self_mob_enchant.title")
                        .withStyle(ChatFormatting.DARK_PURPLE),
                x, y, 0xFFFFFF);
        y += LINE_HEIGHT;
        y = renderCategory(guiGraphics, font, minecraft.level, capability, MobEnchantCategory.BENEFICIAL, x, y);
        renderCategory(guiGraphics, font, minecraft.level, capability, MobEnchantCategory.CURSE, x, y);
    }

    private static int renderCategory(GuiGraphics guiGraphics, Font font, Level world,
            MobEnchantCapability capability, MobEnchantCategory category, int x, int y) {
        for (MobEnchantType type : MobEnchantType.byCategory(category)) {
            int level = capability.getMobEnchantLevel(type);
            if (level <= 0) {
                continue;
            }
            ChatFormatting color = type.isCurse() ? ChatFormatting.RED : ChatFormatting.GOLD;
            MutableComponent line = Component
                    .translatable("goetyawaken.mobenchant." + type.getName() + ".name")
                    .withStyle(color)
                    .append(" ")
                    .append(levelComponent(level, color));
            appendTemporary(line, world, capability, type);
            guiGraphics.drawString(font, line, x, y, 0xFFFFFF);
            y += LINE_HEIGHT;
        }
        return y;
    }

    private static void appendTemporary(MutableComponent line, Level level,
            MobEnchantCapability capability, MobEnchantType type) {
        int ownerId = capability.getEnchantOwnerEntityId(type);
        if (ownerId == -1) {
            return;
        }
        line.append(" ").append(Component.translatable("goetyawaken.hud.self_mob_enchant.temporary")
                .withStyle(ChatFormatting.GRAY));
        Entity owner = level == null ? null : level.getEntity(ownerId);
        if (owner instanceof LivingEntity living && living.isAlive()) {
            line.append(" ").append(Component
                    .translatable("goetyawaken.hud.self_mob_enchant.source", living.getDisplayName())
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    private static Component levelComponent(int level, ChatFormatting color) {
        String key = "enchantment.level." + level;
        if (Language.getInstance().has(key)) {
            return Component.translatable(key).withStyle(color);
        }
        return Component.literal(String.valueOf(level)).withStyle(color);
    }
}
