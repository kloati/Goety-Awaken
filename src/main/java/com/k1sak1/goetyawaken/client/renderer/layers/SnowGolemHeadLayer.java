package com.k1sak1.goetyawaken.client.renderer.layers;

import com.k1sak1.goetyawaken.common.blocks.ModBlocks;
import com.k1sak1.goetyawaken.common.entities.ally.SnowGolemServant;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.SnowGolemModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

public class SnowGolemHeadLayer
        extends RenderLayer<SnowGolemServant, SnowGolemModel<SnowGolemServant>> {
    private final BlockRenderDispatcher blockRenderer;

    public SnowGolemHeadLayer(RenderLayerParent<SnowGolemServant, SnowGolemModel<SnowGolemServant>> parent,
            BlockRenderDispatcher blockRenderer) {
        super(parent);
        this.blockRenderer = blockRenderer;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, SnowGolemServant golem,
            float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw,
            float headPitch) {
        BlockState state = this.getHeadBlockState(golem);
        if (state == null) {
            return;
        }
        boolean glowing = Minecraft.getInstance().shouldEntityAppearGlowing(golem) && golem.isInvisible();
        if (golem.isInvisible() && !glowing) {
            return;
        }
        poseStack.pushPose();
        this.getParentModel().getHead().translateAndRotate(poseStack);
        poseStack.translate(0.0F, -0.34375F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.scale(0.625F, -0.625F, -0.625F);
        int overlay = LivingEntityRenderer.getOverlayCoords(golem, 0.0F);
        if (glowing) {
            BakedModel model = this.blockRenderer.getBlockModel(state);
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            this.blockRenderer.getModelRenderer().renderModel(poseStack.last(),
                    buffer.getBuffer(RenderType.outline(TextureAtlas.LOCATION_BLOCKS)), state, model, 0.0F, 0.0F,
                    0.0F, packedLight, overlay);
        } else {
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            this.blockRenderer.renderSingleBlock(state, poseStack, buffer, packedLight, overlay);
        }
        poseStack.popPose();
    }

    private BlockState getHeadBlockState(SnowGolemServant golem) {
        return switch (golem.getHeadType()) {
            case SnowGolemServant.HEAD_PUMPKIN -> Blocks.CARVED_PUMPKIN.defaultBlockState();
            case SnowGolemServant.HEAD_MELON -> (golem.getShootTicks() > 0
                    ? ModBlocks.CARVED_MELON_SHOOT.get()
                    : ModBlocks.CARVED_MELON.get()).defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
            case SnowGolemServant.HEAD_ICE -> Blocks.ICE.defaultBlockState();
            case SnowGolemServant.HEAD_PACKED_ICE -> Blocks.PACKED_ICE.defaultBlockState();
            case SnowGolemServant.HEAD_BLUE_ICE -> Blocks.BLUE_ICE.defaultBlockState();
            default -> null;
        };
    }
}
