package com.k1sak1.goetyawaken.client.renderer.block;

import com.Polarice3.Goety.client.render.ModRenderType;
import com.Polarice3.Goety.client.render.model.ApostleModel;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.common.blocks.ApostleStatueBlock;
import com.k1sak1.goetyawaken.common.blocks.entity.ApostleStatueBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class ApostleStatueRenderer implements BlockEntityRenderer<ApostleStatueBlockEntity> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/mob/illager/apostle/apostle_statue.png");
    private static final ResourceLocation TEXTURE_SECOND = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/mob/illager/apostle/apostle_statue_second.png");
    private static final ResourceLocation GLOW = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/mob/illager/apostle/apostle_statue_glow.png");

    private final ApostleModel<?> model;

    public ApostleStatueRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new ApostleModel<>(context.bakeLayer(ModBlockLayer.APOSTLE_STATUE));
    }

    @Override
    public void render(ApostleStatueBlockEntity blockEntity, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        Direction facing = blockEntity.getBlockState().getValue(ApostleStatueBlock.FACING);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        this.model.hat.visible = false;
        this.model.arms.visible = true;
        this.model.leftArm.visible = false;
        this.model.rightArm.visible = false;
        this.model.clothes.visible = true;
        this.model.hat2.visible = !blockEntity.isSecondPhase();
        this.model.getHead().getChild("nose").visible = !blockEntity.isSecondPhase();
        this.model.halo.visible = true;
        this.model.halo1.zRot = (blockEntity.tickCount + partialTick) * 0.01F;
        this.model.young = false;
        this.model.riding = false;
        this.model.attackTime = 0.0F;

        boolean secondPhase = blockEntity.isSecondPhase();
        ResourceLocation texture = secondPhase ? TEXTURE_SECOND : TEXTURE;
        VertexConsumer bodyConsumer = buffer.getBuffer(RenderType.entityCutoutNoCullZOffset(texture));
        this.model.renderToBuffer(poseStack, bodyConsumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);

        if (secondPhase) {
            VertexConsumer glowConsumer = buffer.getBuffer(ModRenderType.wraith(GLOW));
            this.model.renderToBuffer(poseStack, glowConsumer, 15728640, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F,
                    0.15F);
        }

        poseStack.popPose();
    }
}
