package com.k1sak1.goetyawaken.client.renderer;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.ModModelLayer;
import com.Polarice3.Goety.client.render.model.VillagerArmorModel;
import com.Polarice3.Goety.client.render.model.VillagerServantModel;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieVindicatorServant;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.model.ModZombieVindicatorModel;
import com.k1sak1.goetyawaken.client.model.ZombieVindicatorArmorModel;
import com.k1sak1.goetyawaken.client.renderer.layers.ArmorPlateLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

public class ModZombieVindicatorRenderer extends HumanoidMobRenderer<ZombieVindicatorServant, VillagerServantModel<ZombieVindicatorServant>> {
    protected static final ResourceLocation TEXTURE = Goety.location("textures/entity/servants/zombie/zombie_vindicator.png");
    protected static final ResourceLocation HOSTILE = Goety.location("textures/entity/servants/zombie/zombie_vindicator_hostile.png");
    protected static final ResourceLocation ARMOR_TEXTURE = GoetyAwaken.location("textures/entity/mob/illager/armored_illager/armored_zombie_vindicator.png");
    protected static final ResourceLocation ARMOR_HOSTILE_TEXTURE = GoetyAwaken.location("textures/entity/mob/illager/armored_illager/armored_zombie_vindicator_hostile.png");

    public ModZombieVindicatorRenderer(EntityRendererProvider.Context entityRendererManager) {
        super(entityRendererManager, new ModZombieVindicatorModel<>(entityRendererManager.bakeLayer(ModModelLayer.ZOMBIE_VILLAGER_SERVANT)), 0.5F);
        this.addLayer(new ArmorPlateLayer<>(this, ZombieVindicatorArmorModel.LAYER_LOCATION,
                entity -> entity.isHostile() ? ARMOR_HOSTILE_TEXTURE : ARMOR_TEXTURE, baseRoot(this)));
        this.addLayer(new HumanoidArmorLayer<>(this, new VillagerArmorModel<>(entityRendererManager.bakeLayer(ModModelLayer.VILLAGER_ARMOR_INNER)), new VillagerArmorModel<>(entityRendererManager.bakeLayer(ModModelLayer.VILLAGER_ARMOR_OUTER)), entityRendererManager.getModelManager()));
        this.addLayer(new ItemInHandLayer<>(this, entityRendererManager.getItemInHandRenderer()));
    }

    private static <E extends net.minecraft.world.entity.LivingEntity, EM extends net.minecraft.client.model.EntityModel<E>> java.util.List<ArmorPlateLayer.NamedPart> baseRoot(net.minecraft.client.renderer.entity.RenderLayerParent<E, EM> renderer) {
        return ArmorPlateLayer.basePartsOf(renderer.getModel());
    }
    protected void scale(ZombieVindicatorServant entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
        float f = 0.9375F;
        matrixStackIn.scale(f, f, f);
    }

    protected boolean isShaking(ZombieVindicatorServant p_116561_) {
        return super.isShaking(p_116561_) || p_116561_.isConverting();
    }

    @Override
    public ResourceLocation getTextureLocation(ZombieVindicatorServant entity) {
        return entity.isHostile() ? HOSTILE : TEXTURE;
    }
}
