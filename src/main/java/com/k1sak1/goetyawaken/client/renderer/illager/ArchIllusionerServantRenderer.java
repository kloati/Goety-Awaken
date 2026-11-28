package com.k1sak1.goetyawaken.client.renderer.illager;

import com.Polarice3.Goety.api.magic.SpellPoses;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.utils.ModelPartPose;
import com.Polarice3.Goety.utils.ModelSnapshot;
import com.Polarice3.Goety.utils.ModelUtil;
import com.k1sak1.goetyawaken.GoetyAwaken;
import com.k1sak1.goetyawaken.client.ClientEventHandler;
import com.k1sak1.goetyawaken.client.renderer.ModRenderTypes;
import com.k1sak1.goetyawaken.common.entities.ally.illager.ArchIllusionerServant;
import com.k1sak1.goetyawaken.client.model.illager.IllusionerServantModel;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.properties.Property;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@OnlyIn(Dist.CLIENT)
public class ArchIllusionerServantRenderer
        extends MobRenderer<ArchIllusionerServant, IllusionerServantModel<ArchIllusionerServant>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/mob/illager/arch_illusioner/arch_illusioner_servant.png");
    private static final ResourceLocation HOSTILE_TEXTURE = new ResourceLocation(GoetyAwaken.MODID,
            "textures/entity/mob/illager/arch_illusioner/arch_illusioner.png");

    private static final RenderType AFTERIMAGE_RENDER_TYPE = ModRenderTypes.entityTranslucentNoDepth(TEXTURE);

    private static final float SNAPSHOT_INTERVAL = 4.0F;
    private static final float SNAPSHOT_LIFESPAN = 6.0F;

    private final IllusionerServantModel<ArchIllusionerServant> shadowModel;
    private final PlayerModel<ArchIllusionerServant> widePlayerModel;
    private final PlayerModel<ArchIllusionerServant> slimPlayerModel;
    private final RenderLayerParent<ArchIllusionerServant, PlayerModel<ArchIllusionerServant>> playerLayerParent;
    private final ItemInHandLayer<ArchIllusionerServant, PlayerModel<ArchIllusionerServant>> playerItemLayer;
    private final HumanoidArmorLayer<ArchIllusionerServant, PlayerModel<ArchIllusionerServant>, HumanoidModel<ArchIllusionerServant>> playerArmorLayer;
    private final Map<UUID, DisguiseSkin> disguiseSkins = new HashMap<>();
    private PlayerModel<ArchIllusionerServant> activePlayerModel;

    public ArchIllusionerServantRenderer(EntityRendererProvider.Context context) {
        super(context, new IllusionerServantModel<>(context.bakeLayer(IllusionerServantModel.LAYER_LOCATION)),
                0.5F);
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
        this.addLayer(
                new ItemInHandLayer<ArchIllusionerServant, IllusionerServantModel<ArchIllusionerServant>>(this,
                        context.getItemInHandRenderer()) {
                    public void render(PoseStack p_114989_, MultiBufferSource p_114990_, int p_114991_,
                            ArchIllusionerServant p_114992_,
                            float p_114993_, float p_114994_, float p_114995_, float p_114996_, float p_114997_,
                            float p_114998_) {
                        if (p_114992_.isCastingSpell() || p_114992_.isAggressive()) {
                            super.render(p_114989_, p_114990_, p_114991_, p_114992_, p_114993_, p_114994_, p_114995_,
                                    p_114996_,
                                    p_114997_, p_114998_);
                        }
                    }
                });
        this.model.getHat().visible = true;
        this.shadowModel = new IllusionerServantModel<>(
                context.bakeLayer(ClientEventHandler.ARCH_ILLUSIONER_SERVANT_SHADOW_LAYER));

        this.widePlayerModel = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false);
        this.slimPlayerModel = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        this.activePlayerModel = this.widePlayerModel;
        this.playerLayerParent = new RenderLayerParent<>() {
            @Override
            public PlayerModel<ArchIllusionerServant> getModel() {
                return ArchIllusionerServantRenderer.this.activePlayerModel;
            }

            @Override
            public ResourceLocation getTextureLocation(ArchIllusionerServant entity) {
                return ArchIllusionerServantRenderer.this.getTextureLocation(entity);
            }
        };
        this.playerItemLayer = new ItemInHandLayer<>(this.playerLayerParent, context.getItemInHandRenderer());
        this.playerArmorLayer = new HumanoidArmorLayer<>(this.playerLayerParent,
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
                context.getModelManager());
    }

    @Override
    public ResourceLocation getTextureLocation(ArchIllusionerServant entity) {
        if (entity.isDisguised()) {
            return this.resolveDisguiseSkin(entity).texture;
        }
        if (entity.isHostile()) {
            return HOSTILE_TEXTURE;
        }
        return TEXTURE;
    }

    @Override
    public void render(ArchIllusionerServant entity, float entityYaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        if (entity.isDisguised()) {
            this.renderDisguised(entity, partialTicks, poseStack, buffer, packedLight);
            return;
        }
        if (entity.isInvisible()) {
            Vec3[] avec3 = entity.getIllusionOffsets(partialTicks);
            float f = this.getBob(entity, partialTicks);

            for (int i = 0; i < avec3.length; ++i) {
                poseStack.pushPose();
                poseStack.translate(avec3[i].x + (double) Mth.cos((float) i + f * 0.5F) * 0.025D,
                        avec3[i].y + (double) Mth.cos((float) i + f * 0.75F) * 0.0125D,
                        avec3[i].z + (double) Mth.cos((float) i + f * 0.7F) * 0.025D);
                super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
                poseStack.popPose();
            }
        } else {
            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        }

        if (entity.isAlive()) {
            double currentX = Mth.lerp(partialTicks, entity.xo, entity.getX());
            double currentY = Mth.lerp(partialTicks, entity.yo, entity.getY());
            double currentZ = Mth.lerp(partialTicks, entity.zo, entity.getZ());
            float currentTick = getBob(entity, partialTicks);

            if (entity.trailSnapshots.isEmpty() || currentTick - entity.lastTrailTick > SNAPSHOT_INTERVAL) {
                if (entity.shouldAddTrailSnapshot()) {
                    Map<String, ModelPartPose> snapshot = ModelUtil.saveModelSnapshot(
                            this.getModel().allPartNames,
                            this.getModel()::getAnyDescendantWithName);
                    entity.trailSnapshots.add(0, Pair.of(
                            new Vec3(currentX, currentY, currentZ),
                            new ModelSnapshot(
                                    0,
                                    Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot),
                                    currentTick,
                                    snapshot)));
                    entity.lastTrailTick = currentTick;
                }

                entity.trailSnapshots.removeIf(p -> currentTick - p.getSecond().timestamp() > SNAPSHOT_LIFESPAN);

                while (entity.trailSnapshots.size() > 32) {
                    entity.trailSnapshots.remove(entity.trailSnapshots.size() - 1);
                }
            }

            for (int i = 0; i < entity.trailSnapshots.size(); i++) {
                poseStack.pushPose();

                Vec3 trailPos = entity.trailSnapshots.get(i).getFirst();
                ModelSnapshot snapshot = entity.trailSnapshots.get(i).getSecond();

                ModelUtil.loadPoseFromSnapshot(snapshot.poses(), this.shadowModel::getAnyDescendantWithName);

                poseStack.translate(trailPos.x - currentX, trailPos.y - currentY, trailPos.z - currentZ);

                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - snapshot.yRot()));

                poseStack.scale(-1.0F, -1.0F, 1.0F);

                this.scale(entity, poseStack, partialTicks);
                poseStack.translate(0.0F, -1.5F, 0.0F);

                float modelAlpha = (1
                        - Mth.clamp(currentTick - snapshot.timestamp(), 0, SNAPSHOT_LIFESPAN) / SNAPSHOT_LIFESPAN)
                        * 0.35F;

                if (modelAlpha > 0) {
                    VertexConsumer vertexConsumer = buffer.getBuffer(AFTERIMAGE_RENDER_TYPE);
                    this.shadowModel.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY,
                            1.0F, 1.0F, 1.0F, modelAlpha);
                }

                poseStack.popPose();
            }
        }
    }

    private void renderDisguised(ArchIllusionerServant entity, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        DisguiseSkin skin = this.resolveDisguiseSkin(entity);
        this.activePlayerModel = skin.slim ? this.slimPlayerModel : this.widePlayerModel;

        if (entity.isInvisible()) {
            Vec3[] offsets = entity.getIllusionOffsets(partialTicks);
            float bob = this.getBob(entity, partialTicks);
            for (int i = 0; i < offsets.length; ++i) {
                poseStack.pushPose();
                poseStack.translate(offsets[i].x + (double) Mth.cos((float) i + bob * 0.5F) * 0.025D,
                        offsets[i].y + (double) Mth.cos((float) i + bob * 0.75F) * 0.0125D,
                        offsets[i].z + (double) Mth.cos((float) i + bob * 0.7F) * 0.025D);
                this.renderPlayer(entity, partialTicks, poseStack, buffer, packedLight, skin.texture);
                poseStack.popPose();
            }
        } else {
            this.renderPlayer(entity, partialTicks, poseStack, buffer, packedLight, skin.texture);
        }
    }

    private void renderPlayer(ArchIllusionerServant entity, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight, ResourceLocation texture) {
        PlayerModel<ArchIllusionerServant> model = this.activePlayerModel;
        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float headYaw = Mth.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot) - bodyYaw;
        float headPitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        float bob = this.getBob(entity, partialTicks);
        float limbSwing = entity.walkAnimation.position(partialTicks);
        float limbSwingAmount = Mth.clamp(entity.walkAnimation.speed(partialTicks), 0.0F, 1.0F);

        model.crouching = entity.isCrouching();
        model.riding = entity.isPassenger();
        model.young = false;
        model.leftArmPose = HumanoidModel.ArmPose.EMPTY;
        model.rightArmPose = HumanoidModel.ArmPose.EMPTY;
        if (entity.isCastingSpell()) {
            if (entity.getMainArm() == HumanoidArm.RIGHT) {
                model.rightArmPose = SpellPoses.SPELL;
            } else {
                model.leftArmPose = SpellPoses.SPELL;
            }
        } else if (entity.getMainHandItem().getItem() instanceof BowItem && entity.isAggressive()) {
            if (entity.getMainArm() == HumanoidArm.RIGHT) {
                model.rightArmPose = HumanoidModel.ArmPose.BOW_AND_ARROW;
            } else {
                model.leftArmPose = HumanoidModel.ArmPose.BOW_AND_ARROW;
            }
        }
        model.attackTime = entity.getAttackAnim(partialTicks);
        model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
        model.setupAnim(entity, limbSwing, limbSwingAmount, bob, headYaw, headPitch);

        poseStack.pushPose();
        this.setupRotations(entity, poseStack, bob, bodyYaw, partialTicks);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        this.scale(entity, poseStack, partialTicks);
        poseStack.translate(0.0F, -1.501F, 0.0F);

        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityTranslucent(texture));
        int overlay = getOverlayCoords(entity, 0.0F);
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, overlay, 1.0F, 1.0F, 1.0F, 1.0F);

        this.playerArmorLayer.render(poseStack, buffer, packedLight, entity, limbSwing, limbSwingAmount,
                partialTicks, bob, headYaw, headPitch);
        this.playerItemLayer.render(poseStack, buffer, packedLight, entity, limbSwing, limbSwingAmount,
                partialTicks, bob, headYaw, headPitch);

        poseStack.popPose();
    }

    private DisguiseSkin resolveDisguiseSkin(ArchIllusionerServant entity) {
        String name = entity.getDisguiseName();
        String id = entity.getDisguiseId();
        String textures = entity.getDisguiseTextures();
        String key = name + "|" + id + "|" + textures;
        DisguiseSkin cached = this.disguiseSkins.get(entity.getUUID());
        if (cached != null && cached.key.equals(key)) {
            return cached;
        }

        UUID uuid = UUIDUtil.getOrCreatePlayerUUID(new GameProfile(null, name));
        if (!id.isEmpty()) {
            try {
                uuid = UUID.fromString(id);
            } catch (IllegalArgumentException ignored) {
            }
        }
        GameProfile profile = new GameProfile(uuid, name);
        if (!textures.isEmpty()) {
            profile.getProperties().put("textures", new Property("textures", textures));
        }
        SkinManager skinManager = Minecraft.getInstance().getSkinManager();
        Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> information = skinManager
                .getInsecureSkinInformation(profile);
        MinecraftProfileTexture skin = information.get(MinecraftProfileTexture.Type.SKIN);
        boolean slim = skin != null ? "slim".equals(skin.getMetadata("model"))
                : "slim".equals(DefaultPlayerSkin.getSkinModelName(uuid));

        DisguiseSkin result = new DisguiseSkin(key, skinManager.getInsecureSkinLocation(profile), slim);
        this.disguiseSkins.put(entity.getUUID(), result);
        return result;
    }

    private static final class DisguiseSkin {
        private final String key;
        private final ResourceLocation texture;
        private final boolean slim;

        private DisguiseSkin(String key, ResourceLocation texture, boolean slim) {
            this.key = key;
            this.texture = texture;
            this.slim = slim;
        }
    }

    @Override
    protected boolean isBodyVisible(ArchIllusionerServant entity) {
        return true;
    }
}
