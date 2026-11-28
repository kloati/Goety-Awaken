package com.k1sak1.goetyawaken.client.renderer;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.ModModelLayer;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.CrusherModel;
import com.Polarice3.Goety.common.entities.ally.illager.CrusherServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.model.CrusherArmorModel;
import com.k1sak1.goetyawaken.client.model.ModCrusherModel;
import com.k1sak1.goetyawaken.client.renderer.layers.ArmorPlateLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ModCrusherServantRenderer<T extends CrusherServant> extends MobRenderer<T, CrusherModel<T>> {
    protected static final ResourceLocation TEXTURE = Goety.location("textures/entity/servants/illager/crusher.png");
    protected static final ResourceLocation STORM = Goety.location("textures/entity/servants/illager/crusher_storm.png");
    protected static final ResourceLocation ORIGINAL = Goety.location("textures/entity/illagers/crusher.png");
    protected static final ResourceLocation ORIGINAL_STORM = Goety.location("textures/entity/illagers/crusher_storm.png");
    protected static final ResourceLocation ARMOR_TEXTURE = GoetyAwaken.location("textures/entity/mob/illager/armored_illager/armored_crusher.png");
    protected static final ResourceLocation ARMOR_STORM_TEXTURE = GoetyAwaken.location("textures/entity/mob/illager/armored_illager/armored_crusher_storm.png");

    public ModCrusherServantRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModCrusherModel<>(renderManagerIn.bakeLayer(ModModelLayer.CRUSHER)), 0.5F);
        this.addLayer(new ArmorPlateLayer<>(this, CrusherArmorModel.LAYER_LOCATION,
                entity -> entity.isStorm() ? ARMOR_STORM_TEXTURE : ARMOR_TEXTURE, baseRoot(this)));
        this.addLayer(new HierarchicalArmorLayer<>(this, renderManagerIn));
    }

    private static <E extends net.minecraft.world.entity.LivingEntity, EM extends net.minecraft.client.model.EntityModel<E>> java.util.List<ArmorPlateLayer.NamedPart> baseRoot(net.minecraft.client.renderer.entity.RenderLayerParent<E, EM> renderer) {
        return ArmorPlateLayer.basePartsOf(renderer.getModel());
    }
    protected void scale(T entity, PoseStack matrixStackIn, float partialTickTime) {
        float f = entity.isStorm() ? 1.25F : 0.9375F;
        matrixStackIn.scale(f, f, f);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        if (entity.isHostile() || !MobsConfig.CrusherServantTexture.get()) {
            return entity.isStorm() ? ORIGINAL_STORM : ORIGINAL;
        }
        return entity.isStorm() ? STORM : TEXTURE;
    }
}
