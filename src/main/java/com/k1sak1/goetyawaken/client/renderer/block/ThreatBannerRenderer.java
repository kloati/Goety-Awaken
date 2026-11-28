package com.k1sak1.goetyawaken.client.renderer.block;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.common.blocks.ThreatBannerBlock;
import com.k1sak1.goetyawaken.common.blocks.ThreatBannerWallBlock;
import com.k1sak1.goetyawaken.common.blocks.entity.ThreatBannerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ThreatBannerRenderer implements BlockEntityRenderer<ThreatBannerBlockEntity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(GoetyAwaken.MODID, "threat_banner"), "main");
    private static final ResourceLocation TEXTURE = new ResourceLocation(GoetyAwaken.MODID,
            "entity/banner/threat_banner");
    private final ModelPart flag;
    private final ModelPart pole;
    private final ModelPart bar;
    private final Material material = new Material(Sheets.BANNER_SHEET, TEXTURE);

    public ThreatBannerRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart root = context.bakeLayer(LAYER_LOCATION);
        this.flag = root.getChild("flag");
        this.pole = root.getChild("pole");
        this.bar = root.getChild("bar");
    }

    @Override
    public void render(ThreatBannerBlockEntity blockEntity, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight, int packedOverlay) {
        float scale = 0.6666667F;
        boolean noLevel = blockEntity.getLevel() == null;
        poseStack.pushPose();
        long gameTime;
        if (noLevel) {
            gameTime = 0L;
            poseStack.translate(0.5F, 0.5F, 0.5F);
            this.pole.visible = true;
        } else {
            gameTime = blockEntity.getLevel().getGameTime();
            BlockState state = blockEntity.getBlockState();
            if (state.getBlock() instanceof ThreatBannerBlock) {
                poseStack.translate(0.5F, 0.5F, 0.5F);
                float rotation = -RotationSegment.convertToDegrees(state.getValue(ThreatBannerBlock.ROTATION));
                poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
                this.pole.visible = true;
            } else {
                poseStack.translate(0.5F, -0.16666667F, 0.5F);
                float rotation = -state.getValue(ThreatBannerWallBlock.FACING).toYRot();
                poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
                poseStack.translate(0.0F, -0.3125F, -0.4375F);
                this.pole.visible = false;
            }
        }

        poseStack.pushPose();
        poseStack.scale(scale, -scale, -scale);
        VertexConsumer vertexConsumer = this.material.buffer(buffer, RenderType::entitySolid);
        this.pole.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        this.bar.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        BlockPos pos = blockEntity.getBlockPos();
        float sway = ((float) Math.floorMod((long) (pos.getX() * 7 + pos.getY() * 9 + pos.getZ() * 13) + gameTime,
                100L) + partialTick) / 100.0F;
        this.flag.xRot = (-0.0125F + 0.01F * Mth.cos((float) Math.PI * 2F * sway)) * (float) Math.PI;
        this.flag.y = -32.0F;
        this.flag.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        poseStack.popPose();
        poseStack.popPose();
    }
}
