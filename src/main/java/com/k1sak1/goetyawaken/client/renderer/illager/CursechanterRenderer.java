package com.k1sak1.goetyawaken.client.renderer.illager;

import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.ClientEventHandler;
import com.k1sak1.goetyawaken.client.model.illager.CursechanterModel;
import com.k1sak1.goetyawaken.common.entities.ai.cursechanter.ICursechanter;
import com.k1sak1.goetyawaken.common.entities.ally.illager.CursechanterServant;
import com.k1sak1.goetyawaken.common.entities.ally.undead.BoundCursechanter;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

public class CursechanterRenderer<T extends Mob> extends MobRenderer<T, CursechanterModel<T>> {
    private static final ResourceLocation TEXTURE = GoetyAwaken
            .location("textures/entity/mob/illager/cursechanter/cursechanter.png");
    private static final ResourceLocation SERVANT_TEXTURE = GoetyAwaken
            .location("textures/entity/mob/illager/cursechanter/cursechanter_servant.png");
    private static final ResourceLocation BOUND_TEXTURE = GoetyAwaken
            .location("textures/entity/mob/illager/cursechanter/bound_cursechanter.png");
    private static final ResourceLocation BOUND_CASTING_TEXTURE = GoetyAwaken
            .location("textures/entity/mob/illager/cursechanter/bound_cursechanter_casting.png");

    public CursechanterRenderer(EntityRendererProvider.Context context) {
        super(context, new CursechanterModel<>(context.bakeLayer(ClientEventHandler.CURSECHANTER_LAYER)), 0.5F);
        this.addLayer(new CursechanterGlowLayer<>(this));
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()) {
            @Override
            public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, T entity,
                    float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                    float netHeadYaw, float headPitch) {
                if (entity instanceof ICursechanter cursechanter && !cursechanter.isCrossedArmsAnimation()) {
                    super.render(poseStack, bufferSource, packedLight, entity, limbSwing, limbSwingAmount,
                            partialTicks, ageInTicks, netHeadYaw, headPitch);
                }
            }
        });
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        if (entity instanceof BoundCursechanter bound) {
            return bound.isCasting() ? BOUND_CASTING_TEXTURE : BOUND_TEXTURE;
        }
        if (entity instanceof CursechanterServant servant) {
            return servant.isHostile() ? TEXTURE : SERVANT_TEXTURE;
        }
        return TEXTURE;
    }
}
