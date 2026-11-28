package com.k1sak1.goetyawaken.client.renderer;

import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.api.IAncientGlint;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ApostleTextureHelper {
    private static final ResourceLocation U_TSAR_TEXTURE = GoetyAwaken
            .location("textures/entity/mob/illager/apostle/u_tsar_apostle.png");
    private static final ResourceLocation U_TSAR_SECOND_TEXTURE = GoetyAwaken
            .location("textures/entity/mob/illager/apostle/u_tsar_apostle_second.png");
    private static final ResourceLocation U_TSAR_GLOW_TEXTURE = GoetyAwaken
            .location("textures/entity/mob/illager/apostle/u_tsar_apostle_glow.png");
    private static final ResourceLocation U_TSAR_SECOND_GLOW_TEXTURE = GoetyAwaken
            .location("textures/entity/mob/illager/apostle/u_tsar_apostle_second_glow.png");

    private static final Component U_TSAR_NAME = Component.Serializer.fromJson(
            "{\"extra\":[{\"text\":\"\"},{\"bold\":true,\"color\":\"dark_red\",\"text\":\"Ur-Tsar  \"},{\"obfuscated\":true,\"color\":\"gold\",\"text\":\"███\"},{\"bold\":true,\"color\":\"dark_red\",\"text\":\"「The Glorious」\"}],\"text\":\"\"}");
    private static final String U_TSAR_NAME_JSON = U_TSAR_NAME == null ? "" : Component.Serializer.toJson(U_TSAR_NAME);

    private ApostleTextureHelper() {
    }

    public static boolean isUrTsarApostle(Apostle apostle) {
        if (!(apostle instanceof IAncientGlint glint) || !glint.hasAncientGlint()
                || !"ancient".equals(glint.getGlintTextureType())) {
            return false;
        }
        Component customName = apostle.getCustomName();
        return customName != null && U_TSAR_NAME_JSON.equals(Component.Serializer.toJson(customName));
    }

    public static ResourceLocation getTexture(boolean secondPhase) {
        return secondPhase ? U_TSAR_SECOND_TEXTURE : U_TSAR_TEXTURE;
    }

    public static ResourceLocation getGlowTexture(boolean secondPhase) {
        return secondPhase ? U_TSAR_SECOND_GLOW_TEXTURE : U_TSAR_GLOW_TEXTURE;
    }
}
