package com.k1sak1.goetyawaken.common.items.magic;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.common.items.magic.MagicFocus;
import com.Polarice3.Goety.init.ModAttributes;
import com.Polarice3.Goety.utils.EntityFinder;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.magic.spells.void_spells.TransfigurationSpell;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TransfigurationFocus extends MagicFocus {

    public static final String TARGETS = "MorphTargets";
    public static final String TARGET_IDS = "MorphTargetIds";
    public static final int MAX_TARGETS = 2;
    private static final int MAX_SELECTION_RANGE = 128;

    public TransfigurationFocus() {
        super(new TransfigurationSpell());
    }

    public static ItemStack getActiveStack(LivingEntity entity) {
        ItemStack wand = com.Polarice3.Goety.utils.WandUtil.findWand(entity);
        if (wand.getItem() instanceof IWand) {
            ItemStack focus = IWand.getFocus(wand);
            if (focus.getItem() instanceof TransfigurationFocus) {
                return focus;
            }
        }
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = entity.getItemInHand(hand);
            if (held.getItem() instanceof TransfigurationFocus) {
                return held;
            }
        }
        return ItemStack.EMPTY;
    }

    public static ItemStack getSelectionStack(LivingEntity entity) {
        ItemStack main = entity.getMainHandItem();
        if (main.getItem() instanceof IWand) {
            ItemStack focus = IWand.getFocus(main);
            if (focus.getItem() instanceof TransfigurationFocus) {
                return focus;
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean canSelect(LivingEntity selector, LivingEntity target) {
        return target != selector && !(target instanceof Player) && !target.isSpectator() && target.isAlive()
                && target.isPickable();
    }

    public static int getSelectionRange(LivingEntity holder) {
        int range = Config.TRANSFIGURATION_FOCUS_BASE_RANGE.get() + ModAttributes.getRange(holder);
        if (WandUtil.enchantedFocus(holder)) {
            range += WandUtil.getRangeLevel(holder);
        }
        return Mth.clamp(range, 1, MAX_SELECTION_RANGE);
    }

    public static void toggleTarget(ItemStack focus, Player player, LivingEntity target) {
        List<UUID> uuids = getTargetUUIDs(focus);
        if (uuids.contains(target.getUUID())) {
            removeTarget(focus, target);
            feedback(player, "item.goetyawaken.transfiguration_focus.unmarked", ChatFormatting.YELLOW);
        } else if (uuids.size() >= MAX_TARGETS) {
            feedback(player, "item.goetyawaken.transfiguration_focus.full", ChatFormatting.RED);
        } else {
            addTarget(focus, target);
            feedback(player, "item.goetyawaken.transfiguration_focus.marked", ChatFormatting.AQUA);
        }
        player.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
    }

    public static void clearTargets(ItemStack focus, Player player, Level level) {
        CompoundTag tag = focus.getTag();
        if (tag != null && tag.contains(TARGETS)) {
            tag.remove(TARGETS);
            tag.remove(TARGET_IDS);
            if (level != null && !level.isClientSide) {
                feedback(player, "item.goetyawaken.transfiguration_focus.cleared", ChatFormatting.YELLOW);
                player.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
            }
        }
    }

    private static void feedback(Player player, String key, ChatFormatting color) {
        if (player != null && !player.level().isClientSide) {
            player.displayClientMessage(Component.translatable(key).withStyle(color), true);
        }
    }

    public static boolean hasTargets(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(TARGETS);
    }

    public static List<UUID> getTargetUUIDs(ItemStack stack) {
        List<UUID> list = new ArrayList<>();
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(TARGETS)) {
            ListTag listTag = tag.getList(TARGETS, 8);
            for (int i = 0; i < listTag.size(); ++i) {
                try {
                    list.add(UUID.fromString(listTag.getString(i)));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return list;
    }

    public static List<LivingEntity> getTargets(Level level, ItemStack stack) {
        List<LivingEntity> list = new ArrayList<>();
        for (UUID uuid : getTargetUUIDs(stack)) {
            LivingEntity living = EntityFinder.getLivingEntityByUuiD(level, uuid);
            if (living != null && !living.isRemoved() && !living.isDeadOrDying()) {
                list.add(living);
            }
        }
        return list;
    }

    public static List<LivingEntity> getTargetsClient(Level level, ItemStack stack) {
        List<LivingEntity> list = new ArrayList<>();
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(TARGET_IDS)) {
            ListTag listTag = tag.getList(TARGET_IDS, 3);
            for (int i = 0; i < listTag.size(); ++i) {
                Entity entity = level.getEntity(listTag.getInt(i));
                if (entity instanceof LivingEntity living) {
                    list.add(living);
                }
            }
        }
        return list;
    }

    public static void addTarget(ItemStack stack, LivingEntity target) {
        CompoundTag tag = stack.getOrCreateTag();
        ListTag uuids = tag.contains(TARGETS) ? tag.getList(TARGETS, 8) : new ListTag();
        ListTag ids = tag.contains(TARGET_IDS) ? tag.getList(TARGET_IDS, 3) : new ListTag();
        uuids.add(StringTag.valueOf(target.getUUID().toString()));
        ids.add(IntTag.valueOf(target.getId()));
        tag.put(TARGETS, uuids);
        tag.put(TARGET_IDS, ids);
    }

    public static void removeTarget(ItemStack stack, LivingEntity target) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TARGETS)) {
            return;
        }
        ListTag uuids = tag.getList(TARGETS, 8);
        ListTag ids = tag.getList(TARGET_IDS, 3);
        for (int i = uuids.size() - 1; i >= 0; --i) {
            if (target.getUUID().toString().equals(uuids.getString(i))) {
                uuids.remove(i);
                if (i < ids.size()) {
                    ids.remove(i);
                }
            }
        }
        if (uuids.isEmpty()) {
            tag.remove(TARGETS);
            tag.remove(TARGET_IDS);
        } else {
            tag.put(TARGETS, uuids);
            tag.put(TARGET_IDS, ids);
        }
    }

    private static void pruneTargets(ItemStack stack, Level level) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TARGETS)) {
            return;
        }
        ListTag uuids = tag.getList(TARGETS, 8);
        ListTag ids = tag.getList(TARGET_IDS, 3);
        for (int i = uuids.size() - 1; i >= 0; --i) {
            LivingEntity living = null;
            try {
                living = EntityFinder.getLivingEntityByUuiD(level, UUID.fromString(uuids.getString(i)));
            } catch (IllegalArgumentException ignored) {
            }
            if (living == null || living.isRemoved() || living.isDeadOrDying()) {
                uuids.remove(i);
                if (i < ids.size()) {
                    ids.remove(i);
                }
            }
        }
        if (uuids.isEmpty()) {
            tag.remove(TARGETS);
            tag.remove(TARGET_IDS);
        } else {
            tag.put(TARGETS, uuids);
            tag.put(TARGET_IDS, ids);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide && hasTargets(stack)) {
            pruneTargets(stack, level);
        }
        super.inventoryTick(stack, level, entity, slot, selected);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() || player.isCrouching()) {
            clearTargets(stack, player, level);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return hasTargets(stack);
    }

    @Override
    public void addInformationAfterShift(List<Component> tooltip) {
        super.addInformationAfterShift(tooltip);
        for (String key : new String[] {
                "item.goetyawaken.transfiguration_focus.desc.mark",
                "item.goetyawaken.transfiguration_focus.desc.cast",
                "item.goetyawaken.transfiguration_focus.desc.aim" }) {
            tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        if (!hasTargets(stack)) {
            tooltip.add(Component.translatable("item.goetyawaken.transfiguration_focus.unmarked")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }
        tooltip.add(Component.translatable("item.goetyawaken.transfiguration_focus.marked_count",
                getTargetUUIDs(stack).size(), MAX_TARGETS).withStyle(ChatFormatting.DARK_PURPLE));
        if (level != null) {
            for (LivingEntity living : getTargetsClient(level, stack)) {
                tooltip.add(Component.translatable("item.goetyawaken.transfiguration_focus.marked")
                        .append(" ")
                        .append(living.getCustomName() != null ? living.getCustomName() : living.getDisplayName())
                        .withStyle(ChatFormatting.AQUA));
            }
        }
    }
}
