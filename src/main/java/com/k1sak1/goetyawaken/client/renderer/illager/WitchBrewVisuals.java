package com.k1sak1.goetyawaken.client.renderer.illager;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.model.illager.WitchLargeBrewModel;
import com.k1sak1.goetyawaken.common.entities.ai.towerwitch.TowerWitchBrew;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class WitchBrewVisuals {

    private static final ResourceLocation GLASS_POISON = texture("glass_poison");
    private static final ResourceLocation GLASS_FROST = texture("glass_frost");
    private static final ResourceLocation GLASS_EXPLOSIVE = texture("glass_explosive");
    private static final ResourceLocation GLASS_GENERIC = texture("glass_generic");
    private static final ResourceLocation LIQUID_POISON = texture("liquid_poison");
    private static final ResourceLocation LIQUID_FROST = texture("liquid_frost");
    private static final ResourceLocation LIQUID_EXPLOSIVE = texture("liquid_explosive");
    private static final ResourceLocation LIQUID_TINT = texture("liquid_tint");

    private WitchBrewVisuals() {
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation(GoetyAwaken.MODID, "textures/entity/projectiles/witch_brew/" + name + ".png");
    }

    public static ResourceLocation glass(byte kind) {
        return switch (kind) {
            case TowerWitchBrew.POISON -> GLASS_POISON;
            case TowerWitchBrew.FROST -> GLASS_FROST;
            case TowerWitchBrew.FIRE -> GLASS_EXPLOSIVE;
            default -> GLASS_GENERIC;
        };
    }

    public static ResourceLocation liquid(byte kind) {
        return switch (kind) {
            case TowerWitchBrew.POISON -> LIQUID_POISON;
            case TowerWitchBrew.FROST -> LIQUID_FROST;
            case TowerWitchBrew.FIRE -> LIQUID_EXPLOSIVE;
            default -> LIQUID_TINT;
        };
    }

    public static boolean tinted(byte kind) {
        return kind == TowerWitchBrew.BREW || kind == TowerWitchBrew.CLOUD;
    }

    public static void renderLiquid(WitchLargeBrewModel model, PoseStack poseStack, MultiBufferSource buffer,
            byte kind, int color) {
        boolean tint = tinted(kind);
        float red = 1.0F;
        float green = 1.0F;
        float blue = 1.0F;
        if (tint) {
            float[] bright = brighten(((color >> 16) & 0xFF) / 255.0F, ((color >> 8) & 0xFF) / 255.0F,
                    (color & 0xFF) / 255.0F);
            red = bright[0];
            green = bright[1];
            blue = bright[2];
        }
        ResourceLocation texture = liquid(kind);
        model.renderLiquid(poseStack, buffer.getBuffer(RenderType.entitySolid(texture)), LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, red * 0.55F, green * 0.55F, blue * 0.55F, 1.0F);
        model.renderLiquid(poseStack, buffer.getBuffer(RenderType.entityTranslucentEmissive(texture)),
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, red, green, blue, 1.0F);
    }

    private static float[] brighten(float red, float green, float blue) {
        float max = Math.max(red, Math.max(green, blue));
        if (max < 0.01F) {
            return new float[] { 1.0F, 1.0F, 1.0F };
        }
        float gain = 1.0F + (1.0F / max - 1.0F) * 0.85F;
        return new float[] { Math.min(1.0F, red * gain), Math.min(1.0F, green * gain),
                Math.min(1.0F, blue * gain) };
    }
}
