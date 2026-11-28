package com.k1sak1.goetyawaken.client.renderer.ally.Integration;

import com.k1sak1.goetyawaken.client.model.ally.Integration.ImmersiveEngineerServantModel;
import com.k1sak1.goetyawaken.common.entities.ally.Integration.BulwarkServant;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BulwarkServantRenderer extends MobRenderer<BulwarkServant, ImmersiveEngineerServantModel<BulwarkServant>> {

    private static final ResourceLocation TEXTURE = new ResourceLocation("immersiveengineering",
            "textures/entity/illager/bulwark.png");

    public BulwarkServantRenderer(EntityRendererProvider.Context context) {
        super(context, new ImmersiveEngineerServantModel<BulwarkServant>(
                ImmersiveEngineerServantModel.createBulwarkLayer().bakeRoot()) {
            @Override
            public void setupAnim(BulwarkServant entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                    float netHeadYaw, float headPitch) {
                super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                boolean isLefthanded = entity.isLeftHanded();
                ModelPart rightArm = this.root().getChild("right_arm");
                ModelPart leftArm = this.root().getChild("left_arm");
                if (entity.isBlocking()) {
                    if (isLefthanded) {
                        rightArm.xRot = rightArm.xRot * 0.5F - 1.11701F;
                        rightArm.yRot = (float) (-Math.PI / 4);
                    } else {
                        leftArm.xRot = leftArm.xRot * 0.5F - 1.11701F;
                        leftArm.yRot = (float) (Math.PI / 4);
                    }
                }
                if (isLefthanded) {
                    leftArm.xRot = -0.523599F;
                } else {
                    rightArm.xRot = -0.523599F;
                }
            }
        }, 0.5F);
        this.model.getHat().visible = true;
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getItemInHandRenderer()));
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    protected void scale(BulwarkServant entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    public ResourceLocation getTextureLocation(BulwarkServant entity) {
        return TEXTURE;
    }
}
