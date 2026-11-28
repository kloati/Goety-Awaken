package com.k1sak1.goetyawaken.common.items;

import com.Polarice3.Goety.common.items.revive.ReviveServantItem;
import com.k1sak1.goetyawaken.common.blocks.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ThreatBanner extends StandingAndWallBlockItem {

    public ThreatBanner() {
        super(ModBlocks.THREAT_BANNER.get(), ModBlocks.WALL_THREAT_BANNER.get(), new Item.Properties()
                .stacksTo(1)
                .setNoRepair()
                .rarity(Rarity.UNCOMMON), Direction.DOWN);
    }

    @Override
    public String getDescriptionId() {
        return "item.goetyawaken.threat_banner";
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip,
            @NotNull TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        if (level == null) {
            return;
        }
        Entity entity = ReviveServantItem.getSummon(stack, level);
        if (entity == null) {
            return;
        }
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains("owner_name")) {
            tooltip.add(Component.translatable("tooltip.goety.arcaPlayer").withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(tag.getString("owner_name")).withStyle(ChatFormatting.GRAY)));
        }
        if (entity.getCustomName() != null) {
            tooltip.add(Component.translatable("tooltip.goety.customName").withStyle(ChatFormatting.GRAY)
                    .append(Component.literal("").append(entity.getCustomName()).withStyle(ChatFormatting.GRAY)));
        }
    }

    @Override
    public @NotNull InteractionResult interactLivingEntity(@NotNull ItemStack stack, @NotNull Player player,
            @NotNull LivingEntity target, @NotNull InteractionHand hand) {
        Level level = player.getCommandSenderWorld();
        if (!(target instanceof com.Polarice3.Goety.common.entities.ally.illager.MountaineerServant mountaineerServant)) {
            return super.interactLivingEntity(stack, player, target, hand);
        }

        if (mountaineerServant.getTrueOwner() != player) {
            return super.interactLivingEntity(stack, player, target, hand);
        }

        Entity entity = ReviveServantItem.getSummon(stack, level);

        if (entity != null) {
            if (entity instanceof com.k1sak1.goetyawaken.common.entities.ally.illager.RampartCaptain rampartCaptain) {
                if (rampartCaptain.getTrueOwner() == player) {
                    if (!player.level().isClientSide) {
                        Map<EquipmentSlot, ItemStack> savedEquipment = new EnumMap<>(EquipmentSlot.class);
                        for (EquipmentSlot slot : EquipmentSlot.values()) {
                            ItemStack equipment = mountaineerServant.getItemBySlot(slot);
                            if (!equipment.isEmpty()) {
                                savedEquipment.put(slot, equipment.copy());
                            }
                        }

                        rampartCaptain.setHealth(rampartCaptain.getMaxHealth());
                        rampartCaptain.setPos(target.getX(), target.getY(), target.getZ());
                        rampartCaptain.lookAt(EntityAnchorArgument.Anchor.EYES, player.position());
                        if (level.addFreshEntity(rampartCaptain)) {
                            for (Map.Entry<EquipmentSlot, ItemStack> entry : savedEquipment.entrySet()) {
                                EquipmentSlot slot = entry.getKey();
                                ItemStack equipment = entry.getValue();
                                if (slot == EquipmentSlot.MAINHAND) {
                                    if (!isUnenchantedIronIceAxe(equipment)) {
                                        rampartCaptain.setItemSlot(slot, equipment);
                                    }
                                } else {
                                    rampartCaptain.setItemSlot(slot, equipment);
                                }
                            }

                            if (level instanceof ServerLevel serverLevel) {
                                for (int i = 0; i < 8; ++i) {
                                    com.Polarice3.Goety.utils.ServerParticleUtil.addParticlesAroundSelf(
                                            serverLevel, ParticleTypes.CLOUD, rampartCaptain);
                                    com.Polarice3.Goety.utils.ServerParticleUtil.addParticlesAroundSelf(
                                            serverLevel, ParticleTypes.MYCELIUM, rampartCaptain);
                                }
                            }
                            rampartCaptain.playSound(com.k1sak1.goetyawaken.init.ModSounds.RAMPART_CAPTAIN_MUMBLE.get(),
                                    1.0F, 1.0F);
                            target.discard();
                            player.swing(hand);
                            if (!player.getAbilities().instabuild) {
                                stack.shrink(1);
                            }
                        }

                        return InteractionResult.CONSUME;
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }

        return super.interactLivingEntity(stack, player, target, hand);
    }

    private boolean isUnenchantedIronIceAxe(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof com.Polarice3.Goety.common.items.equipment.IceAxeItem iceAxe) {
            if (iceAxe.getTier() == net.minecraft.world.item.Tiers.IRON) {
                return !stack.isEnchanted();
            }
        }
        return false;
    }
}
