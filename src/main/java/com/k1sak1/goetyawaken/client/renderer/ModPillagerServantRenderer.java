package com.k1sak1.goetyawaken.client.renderer;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.ModModelLayer;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.IllagerServantModel;
import com.Polarice3.Goety.common.entities.ally.illager.PillagerServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.model.ModPillagerServantModel;
import com.k1sak1.goetyawaken.client.model.PillagerServantArmorModel;
import com.k1sak1.goetyawaken.client.renderer.layers.ArmorPlateLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

public class ModPillagerServantRenderer<T extends PillagerServant> extends MobRenderer<T, IllagerServantModel<T>> {
    protected static final ResourceLocation TEXTURE = Goety.location("textures/entity/servants/illager/pillager.png");
    protected static final ResourceLocation ORIGINAL = new ResourceLocation("textures/entity/illager/pillager.png");
    protected static final ResourceLocation ARMOR_TEXTURE = GoetyAwaken.location("textures/entity/mob/illager/armored_illager/armored_pillager.png");

    public ModPillagerServantRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModPillagerServantModel<>(renderManagerIn.bakeLayer(ModModelLayer.ILLAGER_SERVANT)), 0.5F);
        this.addLayer(new ArmorPlateLayer<>(this, PillagerServantArmorModel.LAYER_LOCATION, ARMOR_TEXTURE, baseRoot(this)));
        this.addLayer(new HierarchicalArmorLayer<>(this, renderManagerIn));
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
        if (entity.isHostile() || !MobsConfig.PillagerServantTexture.get()) {
            return ORIGINAL;
        }
        return TEXTURE;
    }
}
