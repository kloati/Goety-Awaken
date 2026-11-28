package com.k1sak1.goetyawaken.client.renderer;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.ModModelLayer;
import com.Polarice3.Goety.client.render.model.SkeletonVillagerModel;
import com.Polarice3.Goety.client.render.model.VillagerArmorModel;
import com.Polarice3.Goety.common.entities.neutral.AbstractSkeletonPillager;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.model.ModSkeletonPillagerModel;
import com.k1sak1.goetyawaken.client.model.SkeletonPillagerArmorModel;
import com.k1sak1.goetyawaken.client.renderer.layers.ArmorPlateLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

public class ModSkeletonPillagerRenderer extends HumanoidMobRenderer<AbstractSkeletonPillager, SkeletonVillagerModel<AbstractSkeletonPillager>> {
    protected static final ResourceLocation TEXTURE = Goety.location("textures/entity/servants/skeleton/skeleton_pillager.png");
    protected static final ResourceLocation ARMOR_TEXTURE = GoetyAwaken.location("textures/entity/mob/illager/armored_illager/armored_skeleton_pillager.png");
    protected static final ResourceLocation ARMOR_HOSTILE_TEXTURE = GoetyAwaken.location("textures/entity/mob/illager/armored_illager/armored_skeleton_pillager_hostile.png");

    public ModSkeletonPillagerRenderer(EntityRendererProvider.Context entityRendererManager) {
        super(entityRendererManager, new ModSkeletonPillagerModel<>(entityRendererManager.bakeLayer(ModModelLayer.SKELETON_VILLAGER_SERVANT)), 0.5F);
        this.addLayer(new ArmorPlateLayer<>(this, SkeletonPillagerArmorModel.LAYER_LOCATION,
                entity -> entity.isHostile() ? ARMOR_HOSTILE_TEXTURE : ARMOR_TEXTURE, baseRoot(this)));
        this.addLayer(new HumanoidArmorLayer<>(this, new VillagerArmorModel<>(entityRendererManager.bakeLayer(ModModelLayer.VILLAGER_ARMOR_INNER)), new VillagerArmorModel<>(entityRendererManager.bakeLayer(ModModelLayer.VILLAGER_ARMOR_OUTER)), entityRendererManager.getModelManager()));
        this.addLayer(new ItemInHandLayer<>(this, entityRendererManager.getItemInHandRenderer()));
    }

    private static <E extends net.minecraft.world.entity.LivingEntity, EM extends net.minecraft.client.model.EntityModel<E>> java.util.List<ArmorPlateLayer.NamedPart> baseRoot(net.minecraft.client.renderer.entity.RenderLayerParent<E, EM> renderer) {
        return ArmorPlateLayer.basePartsOf(renderer.getModel());
    }
    protected void scale(AbstractSkeletonPillager entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
        float f = 0.9375F;
        matrixStackIn.scale(f, f, f);
    }

    @Override
    public ResourceLocation getTextureLocation(AbstractSkeletonPillager entity) {
        return TEXTURE;
    }
}
