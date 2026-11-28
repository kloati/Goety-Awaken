package com.k1sak1.goetyawaken.client.renderer;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.model.ModPillagerModel;
import com.k1sak1.goetyawaken.client.model.PillagerArmorModel;
import com.k1sak1.goetyawaken.client.renderer.layers.ArmorPlateLayer;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Pillager;

public class ModPillagerRenderer extends IllagerRenderer<Pillager> {
    protected static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/illager/pillager.png");
    protected static final ResourceLocation ARMOR_TEXTURE = GoetyAwaken.location("textures/entity/mob/illager/armored_illager/armored_pillager_hostile.png");

    public ModPillagerRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModPillagerModel<>(renderManagerIn.bakeLayer(ModelLayers.PILLAGER)), 0.5F);
        this.addLayer(new ArmorPlateLayer<>(this, PillagerArmorModel.LAYER_LOCATION, ARMOR_TEXTURE, baseRoot(this)));
        this.addLayer(new ItemInHandLayer<>(this, renderManagerIn.getItemInHandRenderer()));
    }

    private static <E extends net.minecraft.world.entity.LivingEntity, EM extends net.minecraft.client.model.EntityModel<E>> java.util.List<ArmorPlateLayer.NamedPart> baseRoot(net.minecraft.client.renderer.entity.RenderLayerParent<E, EM> renderer) {
        return ArmorPlateLayer.basePartsOf(renderer.getModel());
    }
    @Override
    public ResourceLocation getTextureLocation(Pillager entity) {
        return TEXTURE;
    }
}
