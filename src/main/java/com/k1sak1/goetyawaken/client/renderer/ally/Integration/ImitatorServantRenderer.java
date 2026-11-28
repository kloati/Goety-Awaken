package com.k1sak1.goetyawaken.client.renderer.ally.Integration;

import com.Polarice3.Goety.client.render.ModModelLayer;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.IllagerServantModel;
import com.k1sak1.goetyawaken.common.entities.ally.Integration.ImitatorServant;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ImitatorServantRenderer
        extends MobRenderer<ImitatorServant, IllagerServantModel<ImitatorServant>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("imitator",
            "textures/entity/illager/imitator.png");

    public ImitatorServantRenderer(EntityRendererProvider.Context context) {
        super(context, new IllagerServantModel<>(context.bakeLayer(ModModelLayer.ILLAGER_SERVANT)), 0.5F);
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
        this.addLayer(new ItemInHandLayer<ImitatorServant, IllagerServantModel<ImitatorServant>>(this,
                context.getItemInHandRenderer()) {
            @Override
            public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                    ImitatorServant entity, float limbSwing, float limbSwingAmount, float partialTicks,
                    float ageInTicks, float netHeadYaw, float headPitch) {
                if (entity.isCastingSpell() || entity.isAggressive()) {
                    super.render(poseStack, buffer, packedLight, entity, limbSwing, limbSwingAmount, partialTicks,
                            ageInTicks, netHeadYaw, headPitch);
                }
            }
        });
        this.addLayer(new ImitatorServantEyesLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(ImitatorServant entity) {
        return TEXTURE;
    }
}
