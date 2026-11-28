package com.k1sak1.goetyawaken.client.renderer.undead.zombie;

import com.Polarice3.Goety.client.render.ModModelLayer;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.model.ZombieNeoIllagerModel;
import com.k1sak1.goetyawaken.common.entities.ally.undead.zombie.ZombieNeoIllager;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

public class ZombieNeoIllagerRenderer extends MobRenderer<ZombieNeoIllager, ZombieNeoIllagerModel> {
    protected static final ResourceLocation TEXTURE = GoetyAwaken
                    .location("textures/entity/mob/undead/zombie/zombie_neollager.png");
    protected static final ResourceLocation MAGIC = GoetyAwaken
                    .location("textures/entity/mob/undead/zombie/zombie_neollager_magic.png");

    public ZombieNeoIllagerRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn,
                        new ZombieNeoIllagerModel(renderManagerIn.bakeLayer(ModModelLayer.ILLAGER_SERVANT)), 0.5F);
        this.addLayer(new HierarchicalArmorLayer<>(this, renderManagerIn));
        this.addLayer(new ItemInHandLayer<>(this, renderManagerIn.getItemInHandRenderer()));
    }

    protected void scale(ZombieNeoIllager entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
        float f = 0.9375F;
        matrixStackIn.scale(f, f, f);
    }

    protected boolean isShaking(ZombieNeoIllager pEntity) {
        return super.isShaking(pEntity) || pEntity.isUnderWaterConverting();
    }

    @Override
    public ResourceLocation getTextureLocation(ZombieNeoIllager entity) {
        return entity.isMagic() ? MAGIC : TEXTURE;
    }
}