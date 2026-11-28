package com.k1sak1.goetyawaken.client.renderer.layers;

import com.k1sak1.goetyawaken.api.IArmorEnhanceable;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class ArmorPlateLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {

    public static final boolean ENABLE_ARMOR_PLATES = true;
    public static final String PLATE_PREFIX = "plate_";

    private final ModelLayerLocation layer;
    private final Function<T, ResourceLocation> plateTexture;
    private final List<NamedPart> baseRoots;
    private Map<String, ModelPart> baseByName;
    private List<ModelPart> baseFlat;
    private long liveStamp = -1L;
    private ModelPart[] cachedPlateJoints;

    public ArmorPlateLayer(RenderLayerParent<T, M> parent, ModelLayerLocation layer, ResourceLocation plateTexture, List<NamedPart> baseRoots) {
        this(parent, layer, entity -> plateTexture, baseRoots);
    }

    public ArmorPlateLayer(RenderLayerParent<T, M> parent, ModelLayerLocation layer, Function<T, ResourceLocation> plateTexture, List<NamedPart> baseRoots) {
        super(parent);
        this.layer = layer;
        this.plateTexture = plateTexture;
        this.baseRoots = baseRoots;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!ENABLE_ARMOR_PLATES || !(entity instanceof IArmorEnhanceable enhanceable) || !enhanceable.hasArmorEnhancement()) {
            return;
        }
        ModelPart plateRoot = ArmorPlateModels.root(this.layer);
        if (plateRoot == null || this.baseRoots.isEmpty()) {
            return;
        }
        baseIndex();
        plateRoot.visible = true;
        for (Map.Entry<String, ModelPart> entry : this.baseByName.entrySet()) {
            ModelPart joint = findPlateJoint(plateRoot, entry.getKey());
            if (joint == null) {
                continue;
            }
            copyJoint(entry.getValue(), joint);
        }
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutoutNoCullZOffset(this.plateTexture.apply(entity)));
        plateRoot.render(poseStack, vertexConsumer, packedLight,
                LivingEntityRenderer.getOverlayCoords(entity, 0.0F), 1.0F, 1.0F, 1.0F, 1.0F);
    }

    private ModelPart findPlateJoint(ModelPart plateRoot, String name) {
        ModelPart direct = plateRoot.hasChild(PLATE_PREFIX + name) ? plateRoot.getChild(PLATE_PREFIX + name) : null;
        if (direct != null) {
            return direct;
        }
        return findChild(plateRoot, PLATE_PREFIX + name);
    }


    private void baseIndex() {
        ModelPart stamp = this.baseRoots.get(0).part();
        long stampId = stamp == null ? -1L : System.identityHashCode(stamp);
        if (this.baseByName != null && this.liveStamp == stampId) {
            return;
        }
        this.liveStamp = stampId;
        this.baseByName = new LinkedHashMap<>();
        this.baseFlat = new ArrayList<>();
        for (NamedPart named : this.baseRoots) {
            ModelPart part = named.part();
            if (part == null) {
                continue;
            }
            this.baseFlat.add(part);
            if (named.name() != null) {
                this.baseByName.putIfAbsent(named.name(), part);
            }
            for (ModelPart sub : part.getAllParts().toList()) {
                this.baseFlat.add(sub);
            }
            for (String name : CHILD_NAMES) {
                ModelPart child = findChild(part, name);
                if (child != null) {
                    this.baseByName.putIfAbsent(name, child);
                    this.baseFlat.add(child);
                }
            }
        }
    }

    public static List<NamedPart> basePartsOf(EntityModel<?> model) {
        List<NamedPart> parts = new ArrayList<>();
        if (model == null) {
            return parts;
        }
        if (model instanceof HierarchicalModel<?> hierarchical) {
            parts.add(new NamedPart(null, hierarchical.root()));
            return parts;
        }
        if (model instanceof HumanoidModel<?> humanoid) {
            parts.add(new NamedPart("head", humanoid.head));
            parts.add(new NamedPart("body", humanoid.body));
            parts.add(new NamedPart("right_arm", humanoid.rightArm));
            parts.add(new NamedPart("left_arm", humanoid.leftArm));
            parts.add(new NamedPart("right_leg", humanoid.rightLeg));
            parts.add(new NamedPart("left_leg", humanoid.leftLeg));
            return parts;
        }
        if (model instanceof HeadedModel headed) {
            parts.add(new NamedPart("head", headed.getHead()));
        }
        return parts;
    }

    private static ModelPart findChild(ModelPart root, String name) {
        if (root == null) {
            return null;
        }
        if (root.hasChild(name)) {
            return root.getChild(name);
        }
        for (String candidate : CHILD_NAMES) {
            if (root.hasChild(candidate)) {
                ModelPart nested = findChild(root.getChild(candidate), name);
                if (nested != null) {
                    return nested;
                }
            }
        }
        return null;
    }

    private static void copyJoint(ModelPart source, ModelPart target) {
        target.x = source.x;
        target.y = source.y;
        target.z = source.z;
        target.xRot = source.xRot;
        target.yRot = source.yRot;
        target.zRot = source.zRot;
        target.xScale = source.xScale;
        target.yScale = source.yScale;
        target.zScale = source.zScale;
        target.visible = source.visible;
    }

    public record NamedPart(String name, ModelPart part) {
    }

    private static final String[] CHILD_NAMES = {
            "head", "hat", "nose", "nose2", "face", "body", "clothes", "collar", "jacket", "coat", "cape",
            "arms", "arms_rotation", "arms_mirror", "arms_flipped",
            "left_arm", "right_arm", "left_leg", "right_leg",
            "head_armor", "helmet", "headwear", "mirrored", "hammer", "handle", "head2", "all",
            "left_shoulder", "right_shoulder", "chef_hat", "apron",
            "helmet_crest", "wing_left", "wing_right", "brim", "back_pack",
            "strap_left", "strap_right", "guard", "plate_left", "plate_right"
    };
}