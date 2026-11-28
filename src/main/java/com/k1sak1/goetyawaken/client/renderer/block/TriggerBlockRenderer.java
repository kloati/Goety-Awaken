package com.k1sak1.goetyawaken.client.renderer.block;

import com.k1sak1.goetyawaken.common.blocks.entity.AbstractPlayerTriggerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TriggerBlockRenderer<T extends AbstractPlayerTriggerBlockEntity> implements BlockEntityRenderer<T> {

    public TriggerBlockRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(T blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
            int packedLight, int packedOverlay) {
        Player player = Minecraft.getInstance().player;
        if (player == null || !player.isCreative()) {
            return;
        }
        BlockState state = blockEntity.getBlockState();
        BakedModel model = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(state);
        VertexConsumer consumer = buffer.getBuffer(RenderType.translucent());
        PoseStack.Pose pose = poseStack.last();
        RandomSource random = RandomSource.create();
        for (Direction direction : Direction.values()) {
            float shade = direction.getAxis() == Direction.Axis.Y
                    ? (direction == Direction.UP ? 1.0F : 0.5F)
                    : (direction.getAxis() == Direction.Axis.Z ? 0.8F : 0.6F);
            for (BakedQuad quad : model.getQuads(state, direction, random)) {
                consumer.putBulkData(pose, quad, shade, shade, shade, packedLight, packedOverlay);
            }
        }
        for (BakedQuad quad : model.getQuads(state, null, random)) {
            consumer.putBulkData(pose, quad, 1.0F, 1.0F, 1.0F, packedLight, packedOverlay);
        }
    }
}
