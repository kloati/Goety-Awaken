package com.k1sak1.goetyawaken.client.renderer;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.model.ModVindicatorModel;
import com.k1sak1.goetyawaken.client.model.VindicatorArmorModel;
import com.k1sak1.goetyawaken.client.renderer.layers.ArmorPlateLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Vindicator;

import java.util.List;

public class ModVindicatorRenderer<T extends Vindicator> extends MobRenderer<T, IllagerModel<T>> {
    protected static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/illager/vindicator.png");
    protected static final ResourceLocation ARMOR_TEXTURE = GoetyAwaken.location("textures/entity/mob/illager/armored_illager/armored_vindicator_hostile.png");

    public ModVindicatorRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModVindicatorModel<>(renderManagerIn.bakeLayer(ModelLayers.VINDICATOR)), 0.5F);
        this.addLayer(new ArmorPlateLayer<>(this, VindicatorArmorModel.LAYER_LOCATION, ARMOR_TEXTURE, baseRoot(this)));
        this.addLayer(new CustomHeadLayer<>(this, renderManagerIn.getModelSet(), renderManagerIn.getItemInHandRenderer()));
        this.addLayer(new ItemInHandLayer<T, IllagerModel<T>>(this, renderManagerIn.getItemInHandRenderer()) {
            public void render(PoseStack matrixStackIn, MultiBufferSource bufferIn, int packedLightIn, T illager, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
                if (illager.isAggressive()) {
                    super.render(matrixStackIn, bufferIn, packedLightIn, illager, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
                }
            }
        });
    }

    private static <E extends LivingEntity, EM extends EntityModel<E>> List<ArmorPlateLayer.NamedPart> baseRoot(RenderLayerParent<E, EM> renderer) {
        return ArmorPlateLayer.basePartsOf(renderer.getModel());
    }

    protected void scale(T entity, PoseStack matrixStackIn, float partialTickTime) {
        float f = 0.9375F;
        matrixStackIn.scale(f, f, f);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return TEXTURE;
    }
}