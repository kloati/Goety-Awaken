package com.k1sak1.goetyawaken.common.blocks.entity;

import com.k1sak1.goetyawaken.common.blocks.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import org.jetbrains.annotations.Nullable;

public class ApostleStatueBlockEntity extends BlockEntity {
    public int tickCount;
    private boolean secondPhase;

    public ApostleStatueBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.APOSTLE_STATUE.get(), pos, state);
    }

    public boolean isSecondPhase() {
        return this.secondPhase;
    }

    public void togglePhase() {
        this.secondPhase = !this.secondPhase;
        this.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ApostleStatueBlockEntity blockEntity) {
        blockEntity.tickCount++;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("SecondPhase", this.secondPhase);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.secondPhase = tag.getBoolean("SecondPhase");
    }

    @Override
    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public AABB getRenderBoundingBox() {
        return INFINITE_EXTENT_AABB;
    }
}
