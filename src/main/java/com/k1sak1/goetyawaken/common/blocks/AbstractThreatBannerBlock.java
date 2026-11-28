package com.k1sak1.goetyawaken.common.blocks;

import com.k1sak1.goetyawaken.common.blocks.entity.ThreatBannerBlockEntity;
import com.k1sak1.goetyawaken.common.items.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractThreatBannerBlock extends AbstractBannerBlock {

    protected AbstractThreatBannerBlock(BlockBehaviour.Properties properties) {
        super(DyeColor.RED, properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ThreatBannerBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (level.getBlockEntity(pos) instanceof ThreatBannerBlockEntity banner) {
            banner.setBannerStack(stack.copy());
            if (!level.isClientSide) {
                level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return getBannerStack(level.getBlockEntity(pos));
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = new ArrayList<>(1);
        drops.add(getBannerStack(params.getOptionalParameter(LootContextParams.BLOCK_ENTITY)));
        return drops;
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && player.isCreative()) {
            Block.popResource(level, pos, getBannerStack(level.getBlockEntity(pos)));
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    protected static ItemStack getBannerStack(@Nullable BlockEntity blockEntity) {
        if (blockEntity instanceof ThreatBannerBlockEntity banner) {
            ItemStack stack = banner.getBannerStack();
            if (!stack.isEmpty()) {
                return stack.copy();
            }
        }
        return new ItemStack(ModItems.THREAT_BANNER.get());
    }
}
