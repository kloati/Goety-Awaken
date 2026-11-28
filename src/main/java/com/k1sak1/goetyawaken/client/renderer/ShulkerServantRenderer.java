package com.k1sak1.goetyawaken.client.renderer;

import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.ClientEventHandler;
import com.k1sak1.goetyawaken.client.model.ShulkerServantModel;
import com.k1sak1.goetyawaken.client.renderer.layers.ShulkerServantHeadLayer;
import com.k1sak1.goetyawaken.common.entities.ally.ShulkerServant;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Arrays;

public class ShulkerServantRenderer extends MobRenderer<ShulkerServant, ShulkerServantModel> {
    public static final ResourceLocation SHULKER_SERVANT_TEXTURE = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/mob/golem/shulker/shulker_servant.png");
    private static final ResourceLocation[] TEXTURE_LOCATIONS = Arrays.stream(DyeColor.values())
            .map(color -> new ResourceLocation(GoetyAwaken.MODID,
                    "textures/entity/mob/golem/shulker/shulker_servant_" + color.getName() + ".png"))
            .toArray(ResourceLocation[]::new);
    private static final int RAINBOW_STEP_TICKS = 25;

    public ShulkerServantRenderer(EntityRendererProvider.Context context) {
        super(context, new ShulkerServantModel(context.bakeLayer(ClientEventHandler.SHULKER_SERVANT_LAYER)), 0.0F);
        this.addLayer(new ShulkerServantHeadLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(ShulkerServant entity) {
        return getTextureFor(entity);
    }

    public static ResourceLocation getTextureFor(ShulkerServant entity) {
        return entity.isRainbow() ? TEXTURE_LOCATIONS[DyeColor.WHITE.getId()]
                : getTextureLocation(entity.getColor());
    }

    public static float[] rainbowColor(ShulkerServant entity, float ageInTicks) {
        int count = DyeColor.values().length;
        int index = (int) (ageInTicks / RAINBOW_STEP_TICKS) + entity.getId();
        int current = Math.floorMod(index, count);
        int next = (current + 1) % count;
        float progress = (ageInTicks % RAINBOW_STEP_TICKS) / RAINBOW_STEP_TICKS;
        float[] from = DyeColor.byId(current).getTextureDiffuseColors();
        float[] to = DyeColor.byId(next).getTextureDiffuseColors();
        return new float[] { Mth.lerp(progress, from[0], to[0]), Mth.lerp(progress, from[1], to[1]),
                Mth.lerp(progress, from[2], to[2]) };
    }

    public static ResourceLocation getTextureLocation(@Nullable DyeColor color) {
        return color == null ? SHULKER_SERVANT_TEXTURE : TEXTURE_LOCATIONS[color.getId()];
    }

    @Override
    protected void setupRotations(ShulkerServant pEntityLiving, PoseStack pPoseStack, float pAgeInTicks,
            float pRotationYaw, float pPartialTicks) {
        super.setupRotations(pEntityLiving, pPoseStack, pAgeInTicks, pRotationYaw + 180.0F, pPartialTicks);
        pPoseStack.translate(0.0D, 0.5D, 0.0D);
        pPoseStack.mulPose(pEntityLiving.getAttachFace().getOpposite().getRotation());
        pPoseStack.translate(0.0D, -0.5D, 0.0D);
    }

    @Override
    public boolean shouldRender(ShulkerServant pLivingEntity, net.minecraft.client.renderer.culling.Frustum pCamera,
            double pCamX, double pCamY, double pCamZ) {
        return super.shouldRender(pLivingEntity, pCamera, pCamX, pCamY, pCamZ) ? true
                : pLivingEntity.getRenderPosition(0.0F).filter((p_174374_) -> {
                    EntityType<?> entitytype = pLivingEntity.getType();
                    float f = entitytype.getHeight() / 2.0F;
                    float f1 = entitytype.getWidth() / 2.0F;
                    Vec3 vec3 = Vec3.atBottomCenterOf(pLivingEntity.blockPosition());
                    return pCamera.isVisible((new net.minecraft.world.phys.AABB(p_174374_.x, p_174374_.y + (double) f,
                            p_174374_.z, vec3.x, vec3.y + (double) f, vec3.z))
                            .inflate((double) f1, (double) f, (double) f1));
                }).isPresent();
    }

    @Override
    public Vec3 getRenderOffset(ShulkerServant pEntity, float pPartialTicks) {
        return pEntity.getRenderPosition(pPartialTicks).orElse(super.getRenderOffset(pEntity, pPartialTicks));
    }
}