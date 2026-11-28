package com.k1sak1.goetyawaken.common.blocks.entity;

import com.k1sak1.goetyawaken.common.blocks.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ThreatBannerBlockEntity extends BlockEntity {

    private static final String TAG_BANNER = "Banner";
    private ItemStack banner = ItemStack.EMPTY;

    public ThreatBannerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.THREAT_BANNER.get(), pos, state);
    }

    public ItemStack getBannerStack() {
        return this.banner;
    }

    public void setBannerStack(ItemStack stack) {
        this.banner = stack.copy();
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!this.banner.isEmpty()) {
            tag.put(TAG_BANNER, this.banner.save(new CompoundTag()));
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.banner = ItemStack.of(tag.getCompound(TAG_BANNER));
    }

    @Override
    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
