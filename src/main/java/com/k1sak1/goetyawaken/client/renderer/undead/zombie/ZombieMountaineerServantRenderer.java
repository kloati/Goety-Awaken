package com.k1sak1.goetyawaken.client.renderer.undead.zombie;

import com.Polarice3.Goety.client.render.ModModelLayer;
import com.Polarice3.Goety.client.render.model.VillagerArmorModel;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.model.ModZombieMountaineerModel;
import com.k1sak1.goetyawaken.client.model.ZombieMountaineerArmorModel;
import com.k1sak1.goetyawaken.client.model.ZombieMountaineerModel;
import com.k1sak1.goetyawaken.client.renderer.layers.ArmorPlateLayer;
import com.k1sak1.goetyawaken.common.entities.ally.undead.zombie.ZombieMountaineerServant;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

public class ZombieMountaineerServantRenderer<T extends ZombieMountaineerServant>
        extends HumanoidMobRenderer<T, ZombieMountaineerModel<T>> {
    protected static final ResourceLocation TEXTURE = GoetyAwaken
            .location("textures/entity/mob/undead/zombie/zombie_mountaineer.png");
    protected static final ResourceLocation HOSTILE_TEXTURE = GoetyAwaken
            .location("textures/entity/mob/undead/zombie/zombie_mountaineer_hostile.png");
    protected static final ResourceLocation ARMOR_TEXTURE = GoetyAwaken
            .location("textures/entity/mob/illager/armored_illager/armored_zombie_mountaineer.png");
    protected static final ResourceLocation ARMOR_HOSTILE_TEXTURE = GoetyAwaken
            .location("textures/entity/mob/illager/armored_illager/armored_zombie_mountaineer_hostile.png");

    public ZombieMountaineerServantRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModZombieMountaineerModel<>(
                renderManagerIn.bakeLayer(ZombieMountaineerModel.LAYER_LOCATION)),
                0.5F);
        this.addLayer(new ArmorPlateLayer<>(this, ZombieMountaineerArmorModel.LAYER_LOCATION,
                entity -> entity.isHostile() ? ARMOR_HOSTILE_TEXTURE : ARMOR_TEXTURE, baseRoot(this)));
        this.addLayer(new HumanoidArmorLayer<>(this,
                new VillagerArmorModel<>(renderManagerIn.bakeLayer(ModModelLayer.VILLAGER_ARMOR_INNER)),
                new VillagerArmorModel<>(renderManagerIn.bakeLayer(ModModelLayer.VILLAGER_ARMOR_OUTER)),
                renderManagerIn.getModelManager()));
        this.addLayer(new ItemInHandLayer<>(this, renderManagerIn.getItemInHandRenderer()));
    }

    private static <E extends net.minecraft.world.entity.LivingEntity, EM extends net.minecraft.client.model.EntityModel<E>> java.util.List<ArmorPlateLayer.NamedPart> baseRoot(net.minecraft.client.renderer.entity.RenderLayerParent<E, EM> renderer) {
        return ArmorPlateLayer.basePartsOf(renderer.getModel());
    }
    protected void scale(T entity, PoseStack matrixStackIn, float partialTickTime) {
        float f = 0.9375F;
        matrixStackIn.scale(f, f, f);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        if (entity.isHostile()) {
            return HOSTILE_TEXTURE;
        } else {
            return TEXTURE;
        }
    }
}
