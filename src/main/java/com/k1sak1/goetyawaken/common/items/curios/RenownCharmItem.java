package com.k1sak1.goetyawaken.common.items.curios;

import com.Polarice3.Goety.api.items.curios.IActivatable;
import com.Polarice3.Goety.common.items.curios.SingleStackItem;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import top.theillusivec4.curios.api.SlotContext;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Locale;

public class RenownCharmItem extends SingleStackItem implements IActivatable {

    private static final String STORED_EFFECT = "StoredEffect";

    public RenownCharmItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
    }

    @Override
    public void activate(Level level, Player player, ItemStack itemStack) {
        if (!itemStack.is(this)) {
            return;
        }
        MobEffectInstance playerEffect = player.getEffect(MobEffects.HERO_OF_THE_VILLAGE);
        if (playerEffect == null) {
            return;
        }
        MobEffectInstance storedEffect = getStoredEffect(itemStack);
        if (storedEffect == null) {
            setStoredEffect(itemStack, playerEffect);
        } else {
            storedEffect.update(playerEffect);
            setStoredEffect(itemStack, storedEffect);
        }
        player.removeEffect(MobEffects.HERO_OF_THE_VILLAGE);
        level.playSound(null, player, SoundEvents.BOTTLE_FILL_DRAGONBREATH, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (itemStack.is(this)) {
            MobEffectInstance storedEffect = getStoredEffect(itemStack);
            if (storedEffect != null) {
                player.addEffect(storedEffect);
                level.playSound(null, player, SoundEvents.RESPAWN_ANCHOR_DEPLETE.get(), SoundSource.PLAYERS, 1.0F,
                        1.0F);
                clearStoredEffect(itemStack);
                return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide());
            }
        }
        return super.use(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("info.goetyawaken.renown_charm", getActivateKeyName())
                .withStyle(ChatFormatting.BLUE));
        tooltip.add(Component.translatable("info.goetyawaken.renown_charm.release").withStyle(ChatFormatting.BLUE));
        MobEffectInstance storedEffect = getStoredEffect(stack);
        if (storedEffect != null) {
            tooltip.add(Component.translatable("info.goetyawaken.renown_charm.stored",
                    storedEffect.getAmplifier() + 1, formatDuration(storedEffect.getDuration()))
                    .withStyle(ChatFormatting.DARK_AQUA));
        }
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return false;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return oldStack.getItem() != newStack.getItem();
    }

    @Nullable
    public static MobEffectInstance getStoredEffect(ItemStack stack) {
        if (stack.hasTag() && stack.getTag().contains(STORED_EFFECT, CompoundTag.TAG_COMPOUND)) {
            return MobEffectInstance.load(stack.getTag().getCompound(STORED_EFFECT));
        }
        return null;
    }

    public static boolean hasStoredEffect(ItemStack stack) {
        return stack.hasTag() && stack.getTag().contains(STORED_EFFECT, CompoundTag.TAG_COMPOUND);
    }

    private static void setStoredEffect(ItemStack stack, MobEffectInstance effect) {
        stack.getOrCreateTag().put(STORED_EFFECT, effect.save(new CompoundTag()));
    }

    private static void clearStoredEffect(ItemStack stack) {
        if (stack.hasTag()) {
            stack.getTag().remove(STORED_EFFECT);
        }
    }

    private static String getActivateKeyName() {
        String keyName = DistExecutor.unsafeCallWhenOn(Dist.CLIENT, () -> () -> {
            if (com.Polarice3.Goety.init.ModKeybindings.useCurios() != null) {
                return com.Polarice3.Goety.init.ModKeybindings.useCurios().getTranslatedKeyMessage().getString();
            }
            return "G";
        });
        return keyName != null ? keyName : "G";
    }

    private static String formatDuration(int duration) {
        if (duration < 0) {
            return "∞";
        }
        int seconds = duration / 20;
        return String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
    }
}
