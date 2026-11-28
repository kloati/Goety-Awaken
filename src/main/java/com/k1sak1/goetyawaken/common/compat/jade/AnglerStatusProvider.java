package com.k1sak1.goetyawaken.common.compat.jade;

import com.k1sak1.goetyawaken.common.entities.ai.angler.AnglerState;
import com.k1sak1.goetyawaken.common.entities.ally.illager.AnglerServant;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public class AnglerStatusProvider implements IEntityComponentProvider {
    @Override
    public ResourceLocation getUid() {
        return GAJadePlugin.ANGLER_STATUS;
    }

    @Override
    public int getDefaultPriority() {
        return 4600;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        if (!(accessor.getEntity() instanceof AnglerServant angler)) {
            return;
        }
        tooltip.add(Component.translatable("goetyawaken.jade.angler.title").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("goetyawaken.jade.angler.state",
                Component.translatable(angler.state().key())));
        tooltip.add(Component.translatable("goetyawaken.jade.angler.catch", angler.catchCountView(),
                angler.freeSlotsView()));
        if (angler.reason() != AnglerState.Reason.NONE) {
            tooltip.add(Component.translatable("gui.goetyawaken.angler.reason",
                    Component.translatable(angler.reason().key())).withStyle(ChatFormatting.GRAY));
        }
    }
}
