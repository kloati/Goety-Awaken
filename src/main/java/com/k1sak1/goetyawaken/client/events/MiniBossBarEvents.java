package com.k1sak1.goetyawaken.client.events;

import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.common.entities.hostile.HostileGiantGhast;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.ArchIllusioner;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.FangMaster;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.HostileRampartCaptain.HostileRampartCaptain;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.RubySorcerer;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.TowerWitch;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.Prophet;
import com.k1sak1.goetyawaken.common.entities.hostile.undead.necromancer.ParchedNecromancer;
import com.k1sak1.goetyawaken.common.entities.hostile.undead.necromancer.WraithNecromancer;
import com.k1sak1.goetyawaken.common.network.server.SBossBarPacket;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = GoetyAwaken.MODID, value = Dist.CLIENT)
public class MiniBossBarEvents {

    private static final Map<UUID, Mob> BARS = new HashMap<>();
    private static final Map<Integer, float[]> DUST = new HashMap<>();
    private static final Map<Integer, float[]> PHANTOM = new HashMap<>();
    private static final Map<Integer, float[]> EMBER = new HashMap<>();

    private static final int DUST_TICKS = 45;
    private static final int PHANTOM_TICKS = 26;
    private static final int DUST_MIN_SPAN = 10;
    private static final int EMBER_TICKS = 20;
    private static final int EMBER_MIN_SPAN = 3;
    private static final int NAME_Y = 1;

    private static ResourceLocation tex(String name, String part) {
        return new ResourceLocation(GoetyAwaken.MODID, "textures/gui/miniboss/" + name + "_" + part + ".png");
    }

    private static final ResourceLocation RUBY_FRAME = tex("ruby_sorcerer", "frame");
    private static final ResourceLocation RUBY_FILL = tex("ruby_sorcerer", "fill");
    private static final ResourceLocation RUBY_HURT = tex("ruby_sorcerer", "hurt");
    private static final ResourceLocation RAMPART_FRAME = tex("rampart_captain", "frame");
    private static final ResourceLocation RAMPART_FILL = tex("rampart_captain", "fill");
    private static final ResourceLocation RAMPART_HURT = tex("rampart_captain", "hurt");
    private static final ResourceLocation GHAST_FRAME = tex("giant_ghast", "frame");
    private static final ResourceLocation GHAST_FILL = tex("giant_ghast", "fill");
    private static final ResourceLocation GHAST_HURT = tex("giant_ghast", "hurt");
    private static final ResourceLocation ILLUSIONER_FRAME = tex("arch_illusioner", "frame");
    private static final ResourceLocation ILLUSIONER_FILL = tex("arch_illusioner", "fill");
    private static final ResourceLocation ILLUSIONER_HURT = tex("arch_illusioner", "hurt");
    private static final ResourceLocation WRAITH_FRAME = tex("wraith_necromancer", "frame");
    private static final ResourceLocation WRAITH_FILL = tex("wraith_necromancer", "fill");
    private static final ResourceLocation WRAITH_HURT = tex("wraith_necromancer", "hurt");
    private static final ResourceLocation PARCHED_FRAME = tex("parched_necromancer", "frame");
    private static final ResourceLocation PARCHED_FILL = tex("parched_necromancer", "fill");
    private static final ResourceLocation PARCHED_HURT = tex("parched_necromancer", "hurt");
    private static final ResourceLocation PROPHET_FRAME = tex("prophet", "frame");
    private static final ResourceLocation PROPHET_FILL = tex("prophet", "fill");
    private static final ResourceLocation PROPHET_HURT = tex("prophet", "hurt");
    private static final ResourceLocation PROPHET_AWAKENED_FRAME = tex("prophet_awakened", "frame");
    private static final ResourceLocation PROPHET_AWAKENED_FILL = tex("prophet_awakened", "fill");
    private static final ResourceLocation PROPHET_AWAKENED_HURT = tex("prophet_awakened", "hurt");
    private static final ResourceLocation TOWER_WITCH_FRAME = tex("tower_witch", "frame");
    private static final ResourceLocation TOWER_WITCH_FILL = tex("tower_witch", "fill");
    private static final ResourceLocation TOWER_WITCH_HURT = tex("tower_witch", "hurt");
    private static final ResourceLocation FANG_MASTER_FRAME = tex("fang_master", "frame");
    private static final ResourceLocation FANG_MASTER_FILL = tex("fang_master", "fill");
    private static final ResourceLocation FANG_MASTER_HURT = tex("fang_master", "hurt");

    public static int typeOf(Mob mob) {
        if (mob instanceof RubySorcerer) {
            return SBossBarPacket.RENDER_TYPE_RUBY_SORCERER;
        }
        if (mob instanceof HostileRampartCaptain) {
            return SBossBarPacket.RENDER_TYPE_RAMPART_CAPTAIN;
        }
        if (mob instanceof HostileGiantGhast) {
            return SBossBarPacket.RENDER_TYPE_GIANT_GHAST;
        }
        if (mob instanceof ArchIllusioner) {
            return SBossBarPacket.RENDER_TYPE_ARCH_ILLUSIONER;
        }
        if (mob instanceof WraithNecromancer) {
            return SBossBarPacket.RENDER_TYPE_WRAITH_NECROMANCER;
        }
        if (mob instanceof ParchedNecromancer) {
            return SBossBarPacket.RENDER_TYPE_PARCHED_NECROMANCER;
        }
        if (mob instanceof Prophet) {
            return SBossBarPacket.RENDER_TYPE_PROPHET;
        }
        if (mob instanceof FangMaster) {
            return SBossBarPacket.RENDER_TYPE_FANG_MASTER;
        }
        if (mob instanceof TowerWitch) {
            return SBossBarPacket.RENDER_TYPE_TOWER_WITCH;
        }
        return -1;
    }

    private static boolean isAwakened(Mob mob) {
        return mob instanceof Prophet prophet && prophet.isSecondPhase();
    }

    private static void smoothScrollFill(ResourceLocation fill) {
        Minecraft.getInstance().getTextureManager().getTexture(fill).setFilter(true, false);
    }

    private static ResourceLocation frameOf(int type, boolean awakened) {
        switch (type) {
            case SBossBarPacket.RENDER_TYPE_RUBY_SORCERER: return RUBY_FRAME;
            case SBossBarPacket.RENDER_TYPE_RAMPART_CAPTAIN: return RAMPART_FRAME;
            case SBossBarPacket.RENDER_TYPE_GIANT_GHAST: return GHAST_FRAME;
            case SBossBarPacket.RENDER_TYPE_ARCH_ILLUSIONER: return ILLUSIONER_FRAME;
            case SBossBarPacket.RENDER_TYPE_WRAITH_NECROMANCER: return WRAITH_FRAME;
            case SBossBarPacket.RENDER_TYPE_PROPHET: return awakened ? PROPHET_AWAKENED_FRAME : PROPHET_FRAME;
            case SBossBarPacket.RENDER_TYPE_FANG_MASTER: return FANG_MASTER_FRAME;
            case SBossBarPacket.RENDER_TYPE_TOWER_WITCH: return TOWER_WITCH_FRAME;
            default: return PARCHED_FRAME;
        }
    }

    private static ResourceLocation fillOf(int type, boolean awakened) {
        switch (type) {
            case SBossBarPacket.RENDER_TYPE_RUBY_SORCERER: return RUBY_FILL;
            case SBossBarPacket.RENDER_TYPE_RAMPART_CAPTAIN: return RAMPART_FILL;
            case SBossBarPacket.RENDER_TYPE_GIANT_GHAST: return GHAST_FILL;
            case SBossBarPacket.RENDER_TYPE_ARCH_ILLUSIONER: return ILLUSIONER_FILL;
            case SBossBarPacket.RENDER_TYPE_WRAITH_NECROMANCER: return WRAITH_FILL;
            case SBossBarPacket.RENDER_TYPE_PROPHET: return awakened ? PROPHET_AWAKENED_FILL : PROPHET_FILL;
            case SBossBarPacket.RENDER_TYPE_FANG_MASTER: return FANG_MASTER_FILL;
            case SBossBarPacket.RENDER_TYPE_TOWER_WITCH: return TOWER_WITCH_FILL;
            default: return PARCHED_FILL;
        }
    }

    private static ResourceLocation hurtOf(int type, boolean awakened) {
        switch (type) {
            case SBossBarPacket.RENDER_TYPE_RUBY_SORCERER: return RUBY_HURT;
            case SBossBarPacket.RENDER_TYPE_RAMPART_CAPTAIN: return RAMPART_HURT;
            case SBossBarPacket.RENDER_TYPE_GIANT_GHAST: return GHAST_HURT;
            case SBossBarPacket.RENDER_TYPE_ARCH_ILLUSIONER: return ILLUSIONER_HURT;
            case SBossBarPacket.RENDER_TYPE_WRAITH_NECROMANCER: return WRAITH_HURT;
            case SBossBarPacket.RENDER_TYPE_PROPHET: return awakened ? PROPHET_AWAKENED_HURT : PROPHET_HURT;
            case SBossBarPacket.RENDER_TYPE_FANG_MASTER: return FANG_MASTER_HURT;
            case SBossBarPacket.RENDER_TYPE_TOWER_WITCH: return TOWER_WITCH_HURT;
            default: return PARCHED_HURT;
        }
    }

    private static int[] topsOf(int type) {
        switch (type) {
            case SBossBarPacket.RENDER_TYPE_RUBY_SORCERER: return MiniBossBarLayout.RUBY_SORCERER_TOP;
            case SBossBarPacket.RENDER_TYPE_RAMPART_CAPTAIN: return MiniBossBarLayout.RAMPART_CAPTAIN_TOP;
            case SBossBarPacket.RENDER_TYPE_GIANT_GHAST: return MiniBossBarLayout.GIANT_GHAST_TOP;
            case SBossBarPacket.RENDER_TYPE_ARCH_ILLUSIONER: return MiniBossBarLayout.ARCH_ILLUSIONER_TOP;
            case SBossBarPacket.RENDER_TYPE_WRAITH_NECROMANCER: return MiniBossBarLayout.WRAITH_NECROMANCER_TOP;
            case SBossBarPacket.RENDER_TYPE_PROPHET: return MiniBossBarLayout.PROPHET_TOP;
            case SBossBarPacket.RENDER_TYPE_FANG_MASTER: return MiniBossBarLayout.FANG_MASTER_TOP;
            case SBossBarPacket.RENDER_TYPE_TOWER_WITCH: return MiniBossBarLayout.TOWER_WITCH_TOP;
            default: return MiniBossBarLayout.PARCHED_NECROMANCER_TOP;
        }
    }

    private static int[] bottomsOf(int type) {
        switch (type) {
            case SBossBarPacket.RENDER_TYPE_RUBY_SORCERER: return MiniBossBarLayout.RUBY_SORCERER_BOTTOM;
            case SBossBarPacket.RENDER_TYPE_RAMPART_CAPTAIN: return MiniBossBarLayout.RAMPART_CAPTAIN_BOTTOM;
            case SBossBarPacket.RENDER_TYPE_GIANT_GHAST: return MiniBossBarLayout.GIANT_GHAST_BOTTOM;
            case SBossBarPacket.RENDER_TYPE_ARCH_ILLUSIONER: return MiniBossBarLayout.ARCH_ILLUSIONER_BOTTOM;
            case SBossBarPacket.RENDER_TYPE_WRAITH_NECROMANCER: return MiniBossBarLayout.WRAITH_NECROMANCER_BOTTOM;
            case SBossBarPacket.RENDER_TYPE_PROPHET: return MiniBossBarLayout.PROPHET_BOTTOM;
            case SBossBarPacket.RENDER_TYPE_FANG_MASTER: return MiniBossBarLayout.FANG_MASTER_BOTTOM;
            case SBossBarPacket.RENDER_TYPE_TOWER_WITCH: return MiniBossBarLayout.TOWER_WITCH_BOTTOM;
            default: return MiniBossBarLayout.PARCHED_NECROMANCER_BOTTOM;
        }
    }

    private static void cleanInvalidEntries() {
        BARS.entrySet().removeIf(e -> e.getValue() == null || e.getValue().isRemoved());
        DUST.keySet().removeIf(id -> BARS.values().stream().noneMatch(m -> m.getId() == id));
        PHANTOM.keySet().removeIf(id -> BARS.values().stream().noneMatch(m -> m.getId() == id));
        EMBER.keySet().removeIf(id -> BARS.values().stream().noneMatch(m -> m.getId() == id));
    }

    public static boolean isBossBarEnabled(int type) {
        switch (type) {
            case SBossBarPacket.RENDER_TYPE_RUBY_SORCERER: return Config.rubySorcererBossBar;
            case SBossBarPacket.RENDER_TYPE_RAMPART_CAPTAIN: return Config.rampartCaptainBossBar;
            case SBossBarPacket.RENDER_TYPE_GIANT_GHAST: return Config.giantGhastBossBar;
            case SBossBarPacket.RENDER_TYPE_ARCH_ILLUSIONER: return Config.archIllusionerBossBar;
            case SBossBarPacket.RENDER_TYPE_WRAITH_NECROMANCER: return Config.wraithNecromancerBossBar;
            case SBossBarPacket.RENDER_TYPE_PARCHED_NECROMANCER: return Config.parchedNecromancerBossBar;
            case SBossBarPacket.RENDER_TYPE_PROPHET: return Config.prophetBossBar;
            case SBossBarPacket.RENDER_TYPE_FANG_MASTER: return Config.fangMasterBossBar;
            case SBossBarPacket.RENDER_TYPE_TOWER_WITCH: return Config.towerWitchBossBar;
            default: return true;
        }
    }

    public static void addMiniBossBar(UUID id, Mob mob) {
        if (!isBossBarEnabled(typeOf(mob))) {
            return;
        }
        BARS.put(id, mob);
    }

    public static void removeMiniBossBar(UUID id, Mob mob) {
        BARS.remove(id, mob);
        DUST.remove(mob.getId());
        PHANTOM.remove(mob.getId());
        EMBER.remove(mob.getId());
    }

    public static void clearAll() {
        BARS.clear();
        DUST.clear();
        PHANTOM.clear();
    }

    @SubscribeEvent
    public static void renderMiniBossBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
        cleanInvalidEntries();
        Mob boss = BARS.get(event.getBossEvent().getId());
        if (boss == null) {
            return;
        }
        int type = typeOf(boss);
        if (type < 0) {
            return;
        }
        if (!isBossBarEnabled(type)) {
            return;
        }
        event.setCanceled(true);
        Minecraft minecraft = Minecraft.getInstance();
        int scaledWidth = minecraft.getWindow().getGuiScaledWidth();
        int originX = scaledWidth / 2 - MiniBossBarLayout.CANVAS_W / 2;
        int originY = event.getY();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        drawBar(event.getGuiGraphics(), originX, originY, boss, type, event.getPartialTick());
        Component name = boss.getDisplayName();
        event.getGuiGraphics().drawString(minecraft.font, name,
                scaledWidth / 2 - minecraft.font.width(name) / 2,
                originY + NAME_Y, 16777215);
        if (event.getY() >= minecraft.getWindow().getGuiScaledHeight() / 3) {
            return;
        }
        event.setIncrement(MiniBossBarLayout.CANVAS_H + 1);
    }

    private static void drawBar(GuiGraphics guiGraphics, int originX, int originY, Mob boss, int type,
            float partialTick) {
        float maxHealth = boss.getMaxHealth();
        float percent = maxHealth > 0.0F ? boss.getHealth() / maxHealth : 0.0F;
        if (percent < 0.0F) {
            percent = 0.0F;
        }
        if (percent > 1.0F) {
            percent = 1.0F;
        }
        int barStart = 0;
        int barEnd = MiniBossBarLayout.BAR_W - 1;
        if (type == SBossBarPacket.RENDER_TYPE_FANG_MASTER) {
            barStart = MiniBossBarLayout.FANG_MASTER_BAR_START;
            barEnd = MiniBossBarLayout.FANG_MASTER_BAR_END;
        } else if (type == SBossBarPacket.RENDER_TYPE_TOWER_WITCH) {
            barStart = MiniBossBarLayout.TOWER_WITCH_BAR_START;
            barEnd = MiniBossBarLayout.TOWER_WITCH_BAR_END;
        }
        int barWidth = barEnd - barStart + 1;
        int lit = barStart + Math.round(percent * barWidth);
        int state;
        if (percent <= 0.25F) {
            state = 3;
        } else if (percent <= 0.5F) {
            state = 2;
        } else if (percent <= 0.75F) {
            state = 1;
        } else {
            state = 0;
        }
        float scroll = 0.30F + (3 - state) * 0.16F;
        float uScroll = (float) ((boss.tickCount + (double) partialTick) * scroll % MiniBossBarLayout.FILL_TEX_W);
        boolean awakened = isAwakened(boss);
        boolean transforming = boss instanceof Prophet prophet && prophet.isTransforming();
        boolean hurt = boss.hurtTime >= 5 || transforming;
        int shakeX = 0;
        int shakeY = 0;
        if (hurt && type == SBossBarPacket.RENDER_TYPE_ARCH_ILLUSIONER) {
            float[] fx = PHANTOM.get(boss.getId());
            float amplitude = fx != null ? fx[2] : 1.0F;
            float angle = boss.getRandom().nextFloat() * 6.2831855F;
            shakeX = Math.round((float) Math.cos(angle) * amplitude);
            shakeY = Math.round((float) Math.sin(angle) * amplitude);
        }
        int[] tops = topsOf(type);
        int[] bottoms = bottomsOf(type);
        int bandTop = MiniBossBarLayout.CANVAS_H;
        int bandBottom = 0;
        for (int x = barStart; x <= barEnd; x++) {
            if (bottoms[x] < tops[x]) {
                continue;
            }
            bandTop = Math.min(bandTop, tops[x]);
            bandBottom = Math.max(bandBottom, bottoms[x]);
        }

        if (type == SBossBarPacket.RENDER_TYPE_PARCHED_NECROMANCER) {
            updateDust(boss, percent);
        }
        if (type == SBossBarPacket.RENDER_TYPE_ARCH_ILLUSIONER) {
            updatePhantom(boss, percent, maxHealth);
        }
        if (type == SBossBarPacket.RENDER_TYPE_PROPHET) {
            updateEmber(boss, percent);
        }

        ResourceLocation fill = fillOf(type, awakened);
        smoothScrollFill(fill);
        int litRow = state * MiniBossBarLayout.FILL_STRIP;
        int baseX = originX + MiniBossBarLayout.SX;
        int x = barStart;
        while (x < lit) {
            int top = tops[x];
            int bottom = bottoms[x];
            if (bottom < top) {
                x++;
                continue;
            }
            int runEnd = x + 1;
            while (runEnd < lit && tops[runEnd] == top && bottoms[runEnd] == bottom) {
                runEnd++;
            }
            float u = (uScroll + x) % MiniBossBarLayout.FILL_TEX_W;
            int width = Math.min(runEnd - x, MiniBossBarLayout.FILL_TEX_W - (int) u);
            guiGraphics.blit(fill, baseX + x, originY + top + shakeY, width, bottom - top + 1,
                    u, (float) litRow,
                    width, MiniBossBarLayout.FILL_STRIP,
                    MiniBossBarLayout.FILL_TEX_W, MiniBossBarLayout.FILL_TEX_H);
            x += width;
        }

        if (hurt && lit > barStart) {
            RandomSource random = boss.getRandom();
            int sh = random.nextInt(16);
            int dm = random.nextInt(MiniBossBarLayout.FILL_TEX_H);
            guiGraphics.blit(hurtOf(type, awakened), baseX + barStart, originY + bandTop + shakeY,
                    lit - barStart, bandBottom - bandTop + 1,
                    (float) sh, (float) dm, lit - barStart, MiniBossBarLayout.FILL_TEX_H,
                    MiniBossBarLayout.FILL_TEX_W, MiniBossBarLayout.FILL_TEX_H);
        }

        if (type == SBossBarPacket.RENDER_TYPE_ARCH_ILLUSIONER) {
            drawPhantom(guiGraphics, originX, originY, frameOf(type, awakened), boss.getId());
        }

        guiGraphics.blit(frameOf(type, awakened), originX + shakeX, originY + shakeY, 0, 0,
                MiniBossBarLayout.CANVAS_W, MiniBossBarLayout.CANVAS_H,
                MiniBossBarLayout.CANVAS_W, MiniBossBarLayout.CANVAS_H);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        if (type == SBossBarPacket.RENDER_TYPE_PARCHED_NECROMANCER) {
            drawLostSand(guiGraphics, originX, originY, tops, bottoms, bandBottom, boss.getId());
        }
        if (type == SBossBarPacket.RENDER_TYPE_PROPHET) {
            drawLostEmbers(guiGraphics, originX, originY, tops, bottoms, boss);
        }
    }

    private static void updateDust(Mob boss, float percent) {
        float[] data = DUST.get(boss.getId());
        if (data == null) {
            DUST.put(boss.getId(), new float[] { percent, -1.0F, percent });
            return;
        }
        if (percent < data[0] - 0.0001F) {
            data[1] = 0.0F;
            data[2] = data[0];
        }
        data[0] = percent;
        if (data[1] >= 0.0F) {
            data[1] += 1.0F;
            if (data[1] > DUST_TICKS) {
                data[1] = -1.0F;
            }
        }
    }

    private static void drawLostSand(GuiGraphics guiGraphics, int originX, int originY, int[] tops, int[] bottoms,
            int bandBottom, int entityId) {
        float[] data = DUST.get(entityId);
        if (data == null || data[1] < 0.0F) {
            return;
        }
        float progress = data[1] / (float) DUST_TICKS;
        float eased = progress * progress;
        int toX = Math.round(data[2] * MiniBossBarLayout.BAR_W);
        int fromX = Math.round(data[0] * MiniBossBarLayout.BAR_W);
        if (toX - fromX < DUST_MIN_SPAN) {
            fromX = Math.max(0, toX - DUST_MIN_SPAN);
        }
        if (toX <= fromX) {
            return;
        }
        int alpha = (int) ((1.0F - 0.92F * progress) * 255.0F);
        if (alpha <= 6) {
            return;
        }
        RandomSource random = RandomSource.create(entityId * 131L);
        for (int i = 0; i < 46; i++) {
            int x = fromX + random.nextInt(Math.max(1, toX - fromX));
            if (x < 0 || x >= MiniBossBarLayout.BAR_W) {
                continue;
            }
            int top = tops[x];
            int bottom = bottoms[x];
            if (bottom < top) {
                continue;
            }
            int startY = originY + bottom - random.nextInt(Math.max(1, bottom - top + 1));
            int fall = (int) (eased * (10.0F + random.nextFloat() * 16.0F));
            int sway = (int) (eased * (random.nextFloat() * 6.0F - 3.0F));
            float shade = 0.82F + random.nextFloat() * 0.18F;
            int r = (int) (255.0F * shade);
            int g = (int) (246.0F * shade);
            int b = (int) (208.0F * shade);
            int colour = (alpha << 24) | (r << 16) | (g << 8) | b;
            int px = originX + MiniBossBarLayout.SX + x + sway;
            int py = startY + fall;
            int size = random.nextFloat() < 0.30F ? 2 : 1;
            guiGraphics.fill(px, py, px + size, py + size, colour);
        }
    }

    private static void updateEmber(Mob boss, float percent) {
        float[] data = EMBER.get(boss.getId());
        if (data == null) {
            EMBER.put(boss.getId(), new float[] { percent, -1.0F, percent });
            return;
        }
        if (percent < data[0] - 0.0001F) {
            data[1] = boss.tickCount;
            data[2] = data[0];
        }
        data[0] = percent;
    }

    private static int emberColour(int level, int alpha) {
        int r;
        int g;
        int b;
        switch (level) {
            case 0:
                r = 255;
                g = 243;
                b = 196;
                break;
            case 1:
                r = 255;
                g = 190;
                b = 46;
                break;
            case 2:
                r = 255;
                g = 108;
                b = 0;
                break;
            default:
                r = 143;
                g = 24;
                b = 34;
                break;
        }
        return (alpha << 24) | (r << 16) | (g << 8) | b;
    }

    private static void drawLostEmbers(GuiGraphics guiGraphics, int originX, int originY, int[] tops, int[] bottoms,
            Mob boss) {
        float[] data = EMBER.get(boss.getId());
        if (data == null || data[1] < 0.0F) {
            return;
        }
        float progress = (boss.tickCount - data[1]) / (float) EMBER_TICKS;
        if (progress > 1.0F) {
            return;
        }
        float eased = 1.0F - (1.0F - progress) * (1.0F - progress);
        int toX = Math.round(data[2] * MiniBossBarLayout.BAR_W);
        int fromX = Math.round(data[0] * MiniBossBarLayout.BAR_W);
        if (toX < fromX) {
            int swap = toX;
            toX = fromX;
            fromX = swap;
        }
        if (toX - fromX < EMBER_MIN_SPAN) {
            fromX = Math.max(0, toX - EMBER_MIN_SPAN);
        }
        if (toX <= fromX) {
            return;
        }
        int alpha = (int) ((1.0F - 0.86F * progress) * 255.0F);
        if (alpha <= 6) {
            return;
        }
        RandomSource random = RandomSource.create(boss.getId() * 977L + boss.tickCount);
        int span = toX - fromX;
        int swayLimit = Math.max(0, Math.min(3, span / 3));
        int ignite = (int) (alpha * Math.max(0.0F, 1.0F - progress * 3.2F));
        if (ignite > 8) {
            int shrink = (int) (eased * 4.0F);
            int top = tops[Math.max(0, Math.min(MiniBossBarLayout.BAR_W - 1, fromX))];
            int bottom = bottoms[Math.max(0, Math.min(MiniBossBarLayout.BAR_W - 1, fromX))];
            for (int y = top + shrink; y <= bottom; y++) {
                int depth = bottom - y;
                int level = depth <= 1 ? 0 : (depth <= 3 ? 1 : (depth <= 5 ? 2 : 3));
                guiGraphics.fill(originX + MiniBossBarLayout.SX + fromX, originY + y,
                        originX + MiniBossBarLayout.SX + toX, originY + y + 1,
                        emberColour(level, (int) (ignite * 0.72F)));
            }
            int tongues = Math.min(16, Math.max(2, span / 3));
            for (int i = 0; i < tongues; i++) {
                int x = fromX + (int) ((i + 0.5F) * span / tongues) + random.nextInt(3) - 1;
                if (x < 0 || x >= MiniBossBarLayout.BAR_W) {
                    continue;
                }
                int t = tops[x];
                int b = bottoms[x];
                if (b < t) {
                    continue;
                }
                int base = Math.max(t, t + shrink - random.nextInt(2));
                int width = Math.min(span, random.nextInt(3) == 0 ? 3 : 2);
                guiGraphics.fill(originX + MiniBossBarLayout.SX + x, originY + base,
                        originX + MiniBossBarLayout.SX + x + width, originY + b + 1,
                        emberColour(2, ignite));
                guiGraphics.fill(originX + MiniBossBarLayout.SX + x, originY + base,
                        originX + MiniBossBarLayout.SX + x + 1, originY + b + 1,
                        emberColour(random.nextInt(2), ignite));
            }
        }
        int count = Math.min(56, 10 + span * 3);
        for (int i = 0; i < count; i++) {
            int x = fromX + random.nextInt(Math.max(1, span));
            if (x < 0 || x >= MiniBossBarLayout.BAR_W) {
                continue;
            }
            int top = tops[x];
            int bottom = bottoms[x];
            if (bottom < top) {
                continue;
            }
            int startY = originY + bottom - random.nextInt(Math.max(1, bottom - top + 1));
            float life = 0.30F + 0.70F * random.nextFloat();
            int rise = (int) (eased * life * (12.0F + random.nextFloat() * 15.0F));
            int sway = swayLimit == 0 ? 0 : random.nextInt(swayLimit * 2 + 1) - swayLimit;
            float heat = random.nextFloat();
            int level = heat < 0.32F ? 1 : (heat < 0.60F ? 2 : (heat < 0.85F ? 0 : 3));
            int localAlpha = (int) (alpha * (0.45F + 0.55F * life));
            if (localAlpha <= 6) {
                continue;
            }
            int px = originX + MiniBossBarLayout.SX + x + sway;
            int py = startY - rise;
            int size = random.nextFloat() < 0.28F || rise > 14 ? 2 : 1;
            size = Math.min(size, span);
            guiGraphics.fill(px, py, px + size, py + size, emberColour(level, localAlpha));
        }
        int cut = Math.max(0, Math.min(MiniBossBarLayout.BAR_W - 1, fromX));
        int edgeAlpha = (int) (alpha * (1.0F - progress) * 0.9F);
        if (edgeAlpha > 6) {
            int top = tops[cut];
            int bottom = bottoms[cut];
            if (bottom >= top) {
                guiGraphics.fill(originX + MiniBossBarLayout.SX + cut, originY + top - 1,
                        originX + MiniBossBarLayout.SX + cut + 1, originY + bottom + 1,
                        emberColour(0, edgeAlpha));
                for (int i = 0; i < 6; i++) {
                    int lx = originX + MiniBossBarLayout.SX + cut + random.nextInt(3) - 1;
                    int ly = originY + top - (int) (eased * (1.0F + random.nextFloat() * 8.0F));
                    guiGraphics.fill(lx, ly, lx + 1, ly + 1, emberColour(random.nextInt(3), edgeAlpha));
                }
            }
        }
    }

    private static void updatePhantom(Mob boss, float percent, float maxHealth) {
        float health = percent * maxHealth;
        float[] data = PHANTOM.get(boss.getId());
        if (data == null) {
            PHANTOM.put(boss.getId(), new float[] { 1.0F, health, 1.0F, 12.0F, 0.0F });
            return;
        }
        if (health < data[1] - 0.01F) {
            float damage = data[1] - health;
            float severity = maxHealth > 0.0F ? damage / maxHealth : 0.0F;
            data[2] = Math.min(6.0F, 1.0F + Math.round(severity * 30.0F));
            data[3] = Math.min(64.0F, 12.0F + severity * 70.0F);
            data[4] = boss.getRandom().nextFloat() * 6.2831855F;
            data[0] = 0.0F;
        }
        data[1] = health;
        if (data[0] < 1.0F) {
            data[0] = Math.min(1.0F, data[0] + 1.0F / PHANTOM_TICKS);
        }
    }

    private static void drawPhantom(GuiGraphics guiGraphics, int originX, int originY, ResourceLocation frame,
            int entityId) {
        float[] data = PHANTOM.get(entityId);
        if (data == null || data[0] >= 1.0F) {
            return;
        }
        float progress = data[0];
        float eased = 1.0F - (1.0F - progress) * (1.0F - progress);
        float distance = eased * data[3];
        float alpha = 0.42F * (1.0F - progress);
        if (alpha <= 0.01F) {
            return;
        }
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
        for (int i = 0; i < 4; i++) {
            float angle = data[4] + i * 1.5707964F;
            int dx = Math.round((float) Math.cos(angle) * distance);
            int dy = Math.round((float) Math.sin(angle) * distance);
            guiGraphics.blit(frame, originX + dx, originY + dy, 0, 0,
                    MiniBossBarLayout.CANVAS_W, MiniBossBarLayout.CANVAS_H,
                    MiniBossBarLayout.CANVAS_W, MiniBossBarLayout.CANVAS_H);
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }
}
