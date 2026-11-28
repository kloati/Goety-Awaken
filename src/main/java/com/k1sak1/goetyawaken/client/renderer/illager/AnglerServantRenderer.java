package com.k1sak1.goetyawaken.client.renderer.illager;

import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.ClientEventHandler;
import com.k1sak1.goetyawaken.client.model.illager.AnglerServantModel;
import com.k1sak1.goetyawaken.common.entities.ally.illager.AnglerServant;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class AnglerServantRenderer extends MobRenderer<AnglerServant, AnglerServantModel<AnglerServant>> {
    protected static final ResourceLocation TEXTURE = GoetyAwaken
            .location("textures/entity/mob/illager/angler/angler_servant.png");

    public AnglerServantRenderer(EntityRendererProvider.Context context) {
        super(context, new AnglerServantModel<>(context.bakeLayer(ClientEventHandler.ANGLER_SERVANT_LAYER)), 0.5F);
        this.addLayer(new AnglerArmsItemLayer<>(this, context.getItemInHandRenderer()));
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
    }

    @Override
    public void render(AnglerServant entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    protected void scale(AnglerServant entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    public ResourceLocation getTextureLocation(AnglerServant entity) {
        return TEXTURE;
    }

    public static class AnglerArmsItemLayer<T extends AnglerServant, M extends AnglerServantModel<T>>
            extends RenderLayer<T, M> {
        private final ItemInHandRenderer itemInHandRenderer;

        public AnglerArmsItemLayer(RenderLayerParent<T, M> parent, ItemInHandRenderer itemInHandRenderer) {
            super(parent);
            this.itemInHandRenderer = itemInHandRenderer;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing,
                float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            ItemStack stack = entity.getItemBySlot(EquipmentSlot.MAINHAND);
            if (stack.isEmpty()) {
                return;
            }
            poseStack.pushPose();
            this.getParentModel().translateToHand(entity.getMainArm(), poseStack);
            poseStack.mulPose(Axis.XP.rotationDegrees(
                    -this.getParentModel().getArmsXRot() * (180.0F / (float) Math.PI)));
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            this.itemInHandRenderer.renderItem(entity, stack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, false,
                    poseStack, buffer, packedLight);
            poseStack.popPose();
        }
    }
}
