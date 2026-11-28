package com.k1sak1.goetyawaken.common.magic.construct;

import com.Polarice3.Goety.api.magic.IMold;
import com.k1sak1.goetyawaken.common.blocks.ModBlocks;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ally.SnowGolemServant;
import com.k1sak1.goetyawaken.config.AttributesConfig;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

public class SnowGolemMold implements IMold {
    private static final ResourceLocation EARTHMOBS_CARVED_MELON = new ResourceLocation("earthmobsmod",
            "carved_melon");

    @Override
    public boolean isStructureValid(Level level, BlockPos blockPos) {
        return this.findLowerBody(level, blockPos) != null;
    }

    @Override
    public boolean spawnServant(Player player, ItemStack stack, Level level, BlockPos blockPos) {
        if (level.isClientSide) {
            return false;
        }
        BlockPos lower = this.findLowerBody(level, blockPos);
        if (lower == null) {
            return false;
        }
        if (!this.conditionsMet(level, player)) {
            player.displayClientMessage(Component.translatable("info.goety.summon.limit"), true);
            return false;
        }
        BlockPos upper = lower.above();
        BlockPos headPos = upper.above();
        BlockState bodyState = level.getBlockState(lower);
        int body = bodyState.is(Blocks.POWDER_SNOW)
                ? SnowGolemServant.BODY_POWDER
                : SnowGolemServant.BODY_SNOW;
        int head = this.getHeadType(level.getBlockState(headPos));
        SnowGolemServant golem = ModEntityType.SNOW_GOLEM_SERVANT.get().create(level);
        if (golem == null) {
            return false;
        }
        golem.setTrueOwner(player);
        golem.finalizeSpawn((ServerLevelAccessor) level,
                level.getCurrentDifficultyAt(golem.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
        golem.setBodyType(body);
        golem.setHeadType(head);
        golem.moveTo(lower.getX() + 0.5D, lower.getY() + 0.05D, lower.getZ() + 0.5D, 0.0F, 0.0F);
        golem.setHealth(AttributesConfig.SnowGolemServantHealth.get().floatValue());
        if (level.addFreshEntity(golem)) {
            this.removeBlocks(level, lower);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.SUMMONED_ENTITY.trigger(serverPlayer, golem);
            }
            return true;
        }
        return false;
    }

    private boolean conditionsMet(Level level, LivingEntity owner) {
        int count = 0;
        if (level instanceof ServerLevel serverLevel) {
            for (Entity entity : serverLevel.getAllEntities()) {
                if (entity instanceof SnowGolemServant servant
                        && servant.getTrueOwner() == owner
                        && servant.isAlive()) {
                    ++count;
                }
            }
        }
        return count < com.k1sak1.goetyawaken.Config.snowGolemServantLimit;
    }

    private BlockPos findLowerBody(Level level, BlockPos blockPos) {
        if (this.isStructure(level, blockPos)) {
            return blockPos;
        }
        BlockPos below = blockPos.below();
        if (this.isStructure(level, below)) {
            return below;
        }
        return null;
    }

    private boolean isStructure(Level level, BlockPos lower) {
        BlockPos upper = lower.above();
        BlockPos headPos = upper.above();
        BlockState lowerState = level.getBlockState(lower);
        BlockState upperState = level.getBlockState(upper);
        BlockState headState = level.getBlockState(headPos);
        if (!this.isBodyBlock(lowerState) || !upperState.is(lowerState.getBlock())) {
            return false;
        }
        int head = this.getHeadType(headState);
        if (head == SnowGolemServant.HEAD_NONE) {
            return false;
        }
        if (lowerState.is(Blocks.SNOW_BLOCK) && head == SnowGolemServant.HEAD_PUMPKIN) {
            return false;
        }
        return true;
    }

    private boolean isBodyBlock(BlockState state) {
        return state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.POWDER_SNOW);
    }

    private int getHeadType(BlockState state) {
        if (state.is(ModBlocks.CARVED_MELON.get())
                || EARTHMOBS_CARVED_MELON.equals(ForgeRegistries.BLOCKS.getKey(state.getBlock()))) {
            return SnowGolemServant.HEAD_MELON;
        }
        if (state.getBlock() instanceof CarvedPumpkinBlock) {
            return SnowGolemServant.HEAD_PUMPKIN;
        }
        if (state.is(Blocks.ICE)) {
            return SnowGolemServant.HEAD_ICE;
        }
        if (state.is(Blocks.PACKED_ICE)) {
            return SnowGolemServant.HEAD_PACKED_ICE;
        }
        if (state.is(Blocks.BLUE_ICE)) {
            return SnowGolemServant.HEAD_BLUE_ICE;
        }
        return SnowGolemServant.HEAD_NONE;
    }

    private void removeBlocks(Level level, BlockPos lower) {
        this.removeBlock(level, lower);
        this.removeBlock(level, lower.above());
        this.removeBlock(level, lower.above(2));
    }

    private void removeBlock(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!state.isAir()) {
            level.levelEvent(2001, pos, Block.getId(state));
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
    }
}
