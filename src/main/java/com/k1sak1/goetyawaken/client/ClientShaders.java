package com.k1sak1.goetyawaken.client;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.utils.SulfurBeamRender;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;

@Mod.EventBusSubscriber(modid = GoetyAwaken.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientShaders {

    public static ShaderInstance RENDERTYPE_ENCHANT_BEAM;
    public static ShaderInstance RENDERTYPE_GLINT_AURA;
    public static ShaderInstance RENDERTYPE_SULFUR_BEAM;

    @SubscribeEvent
    public static void onRegisterShaders(RegisterShadersEvent event) {
        RENDERTYPE_ENCHANT_BEAM = null;
        RENDERTYPE_GLINT_AURA = null;
        RENDERTYPE_SULFUR_BEAM = null;
        SulfurBeamRender.resetCachedRenderTypes();
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    GoetyAwaken.location("rendertype_enchant_beam"), DefaultVertexFormat.NEW_ENTITY),
                    shader -> RENDERTYPE_ENCHANT_BEAM = shader);
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    GoetyAwaken.location("rendertype_glint_aura"), DefaultVertexFormat.NEW_ENTITY),
                    shader -> RENDERTYPE_GLINT_AURA = shader);
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    GoetyAwaken.location("rendertype_sulfur_beam"), DefaultVertexFormat.NEW_ENTITY),
                    shader -> RENDERTYPE_SULFUR_BEAM = shader);
        } catch (IOException e) {
            GoetyAwaken.LOGGER.error("Failed to load goetyawaken shader", e);
        }
    }
}
