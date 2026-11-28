package com.k1sak1.goetyawaken.common.items;

import com.k1sak1.goetyawaken.common.entities.util.FangTrap;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class FangEssenceItem extends Item {

    private static final int PLACE_COOLDOWN = 80;
    private static final float TRAP_EXTRA_DAMAGE = 2.0F;

    public FangEssenceItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.RARE));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        if (!canPlaceAt(level, pos)) {
            return InteractionResult.PASS;
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            FangTrap trap = new FangTrap(level, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
            trap.setOwner(player);
            float yaw = player.getYRot();
            trap.setYRot(yaw);
            trap.yRotO = yaw;
            trap.setExtraDamage(TRAP_EXTRA_DAMAGE);
            trap.setCloseAtAge(FangTrap.LIFETIME);
            level.addFreshEntity(trap);
            player.getCooldowns().addCooldown(this, PLACE_COOLDOWN);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static boolean canPlaceAt(Level level, BlockPos pos) {
        if (!level.isEmptyBlock(pos)) {
            return false;
        }
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("info.goetyawaken.fang_essence.trap").withStyle(ChatFormatting.GRAY));
    }
}
