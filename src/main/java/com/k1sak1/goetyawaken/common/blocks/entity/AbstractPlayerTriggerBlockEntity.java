package com.k1sak1.goetyawaken.common.blocks.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public abstract class AbstractPlayerTriggerBlockEntity extends BlockEntity {

    private static final int CHECK_INTERVAL = 20;
    private static final double TRIGGER_RADIUS = 8.0D;
    private int tickCounter;

    protected AbstractPlayerTriggerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state,
            AbstractPlayerTriggerBlockEntity blockEntity) {
        if (level instanceof ServerLevel serverLevel && ++blockEntity.tickCounter >= CHECK_INTERVAL) {
            blockEntity.tickCounter = 0;
            blockEntity.checkForPlayers(serverLevel, pos);
        }
    }

    private void checkForPlayers(ServerLevel level, BlockPos pos) {
        AABB area = new AABB(pos.getX() - TRIGGER_RADIUS, pos.getY() - TRIGGER_RADIUS, pos.getZ() - TRIGGER_RADIUS,
                pos.getX() + TRIGGER_RADIUS, pos.getY() + TRIGGER_RADIUS, pos.getZ() + TRIGGER_RADIUS);
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, area)) {
            if (!player.isCreative() && !player.isSpectator()
                    && pos.distToCenterSqr(player.position()) <= TRIGGER_RADIUS * TRIGGER_RADIUS) {
                level.destroyBlock(pos, false);
                this.onPlayerTriggered(level, player, pos);
                return;
            }
        }
    }

    protected abstract void onPlayerTriggered(ServerLevel level, ServerPlayer player, BlockPos pos);

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        tag.putInt("tickCounter", this.tickCounter);
        return tag;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.tickCounter = tag.getInt("tickCounter");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("tickCounter", this.tickCounter);
    }
}
