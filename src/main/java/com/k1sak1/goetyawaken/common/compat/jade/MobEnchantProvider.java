package com.k1sak1.goetyawaken.common.compat.jade;

import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantCapability;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantCategory;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantEventHandler;
import com.k1sak1.goetyawaken.common.mobenchant.MobEnchantType;
import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public class MobEnchantProvider implements IEntityComponentProvider {

    @Override
    public ResourceLocation getUid() {
        return GAJadePlugin.MOB_ENCHANT;
    }

    @Override
    public int getDefaultPriority() {
        return 4500;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        if (!(accessor.getEntity() instanceof LivingEntity living)) {
            return;
        }
        MobEnchantCapability cap = MobEnchantEventHandler.getCapability(living);
        if (cap == null || !cap.hasMobEnchantment()) {
            return;
        }
        MutableComponent title = Component.translatable("goetyawaken.jade.mob_enchant.title")
                .withStyle(ChatFormatting.DARK_PURPLE);
        tooltip.add(title);
        appendEntries(tooltip, cap, MobEnchantCategory.BENEFICIAL);
        appendEntries(tooltip, cap, MobEnchantCategory.CURSE);
    }

    private static void appendEntries(ITooltip tooltip, MobEnchantCapability cap, MobEnchantCategory category) {
        for (MobEnchantType type : MobEnchantType.byCategory(category)) {
            int level = cap.getMobEnchantLevel(type);
            if (level <= 0) {
                continue;
            }
            MutableComponent name = Component.translatable("goetyawaken.mobenchant." + type.getName() + ".name");
            if (type.isCurse()) {
                name = name.withStyle(ChatFormatting.RED);
            }
            tooltip.add(name.copy()
                    .append(" ")
                    .append(levelComponent(level, type.isCurse() ? ChatFormatting.RED : ChatFormatting.GOLD)));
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
