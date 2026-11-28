package com.k1sak1.goetyawaken.common.items.curios;

import com.Polarice3.Goety.common.items.curios.SingleStackItem;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.k1sak1.goetyawaken.common.items.ModItems;
import com.k1sak1.goetyawaken.init.ModAttributeRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class JellyRibbonItem extends SingleStackItem {

    public JellyRibbonItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext slotContext, UUID uuid,
            ItemStack stack) {
        Multimap<Attribute, AttributeModifier> map = HashMultimap.create();
        map.put(ModAttributeRegistry.SPELL_BOUNCE.get(),
                new AttributeModifier(uuid, "Jelly Ribbon Spell Bounce", 3.0D,
                        AttributeModifier.Operation.ADDITION));
        return map;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, worldIn, tooltip, flagIn);
        tooltip.add(Component.translatable("info.goetyawaken.jelly_ribbon.bounce").withStyle(ChatFormatting.BLUE));
        tooltip.add(Component.translatable("info.goetyawaken.jelly_ribbon.impact").withStyle(ChatFormatting.BLUE));
        tooltip.add(Component.translatable("info.goetyawaken.jelly_ribbon.jump").withStyle(ChatFormatting.BLUE));
        tooltip.add(Component.translatable("info.goetyawaken.jelly_ribbon.servant").withStyle(ChatFormatting.BLUE));
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        if (!(slotContext.entity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        MobEffectInstance current = player.getEffect(MobEffects.JUMP);
        if (current == null || (current.getAmplifier() == 0 && current.getDuration() < 40)) {
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 60, 0, false, false, false));
        }
    }

    @Override
    public List<Component> getAttributesTooltip(List<Component> tooltips, ItemStack stack) {
        if (tooltips.isEmpty()) {
            return tooltips;
        }
        List<Component> result = new ArrayList<>();
        boolean titleReplaced = false;
        for (Component component : tooltips) {
            if (component.getContents() instanceof TranslatableContents contents
                    && contents.getKey() != null
                    && contents.getKey().startsWith("curios.modifiers.")) {
                if (titleReplaced) {
                    break;
                }
                titleReplaced = true;
                result.add(Component.translatable("curios.modifiers.curio").withStyle(component.getStyle()));
                continue;
            }
            result.add(component);
        }
        return result;
    }

    public static boolean hasJellyRibbon(LivingEntity entity) {
        return CuriosFinder.hasCurio(entity, ModItems.JELLY_RIBBON.get());
    }
}
