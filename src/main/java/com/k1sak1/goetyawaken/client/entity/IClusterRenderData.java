package com.k1sak1.goetyawaken.client.entity;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.Map;

public interface IClusterRenderData {

    Map<RenderType, Map<BlockPos, BlockState>> getRenderLayers();

    Map<BlockPos, BlockState> getAnimatedBlocks();

    @Nullable
    String getRenderCacheKey();

    BlockAndTintGetter getBlockGetter();

    float getFadeAmount(float partialTicks);
}
