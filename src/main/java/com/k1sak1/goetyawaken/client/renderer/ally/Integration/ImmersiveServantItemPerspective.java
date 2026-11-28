package com.k1sak1.goetyawaken.client.renderer.ally.Integration;

import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import com.k1sak1.goetyawaken.common.entities.ally.Integration.BulwarkServant;
import com.k1sak1.goetyawaken.common.entities.ally.Integration.FusilierServant;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;

@OnlyIn(Dist.CLIENT)
public final class ImmersiveServantItemPerspective {

    private ImmersiveServantItemPerspective() {
    }

    public static boolean applyRailgun(LivingEntity holder, ItemDisplayContext context, PoseStack poseStack) {
        if (!(holder instanceof FusilierServant servant) || !isThirdPerson(context)) {
            return false;
        }
        switch (servant.getArmPose()) {
            case CROSSBOW_HOLD -> {
                poseStack.mulPose(new Quaternionf().rotateXYZ(-0.174533F, -0.261799F, -0.698132F));
                poseStack.translate(0.5D, -2.5D, 0.75D);
            }
            case CELEBRATING -> {
                poseStack.translate(-4.5D, -4.0D, 2.0D);
                poseStack.mulPose(new Quaternionf().rotateY(-1.65806F));
                poseStack.mulPose(new Quaternionf().rotateZ(-0.872665F));
                poseStack.mulPose(new Quaternionf().rotateX(0.349066F));
            }
            default -> {
                poseStack.mulPose(new Quaternionf().rotateXYZ(-0.139626F, 0.0F, 1.91986F));
                poseStack.translate(4.75D, 4.0D, 0.0D);
            }
        }
        return true;
    }

    public static boolean applyChemthrower(LivingEntity holder, ItemDisplayContext context, PoseStack poseStack) {
        if (!(holder instanceof BulwarkServant servant) || !isThirdPerson(context)) {
            return false;
        }
        if (servant.getArmPose() == AbstractIllagerServant.IllagerServantArmPose.CELEBRATING) {
            poseStack.translate(-2.0D, -1.25D, 0.0D);
            poseStack.mulPose(new Quaternionf().rotateY(-1.65806F));
            poseStack.mulPose(new Quaternionf().rotateZ(-0.523599F));
            poseStack.mulPose(new Quaternionf().rotateX(0.349066F));
        } else {
            poseStack.mulPose(new Quaternionf().rotateXYZ(0.0349066F, -0.174533F, -0.174533F));
            poseStack.translate(-0.875D, -0.75D, 0.3D);
        }
        return true;
    }

    private static boolean isThirdPerson(ItemDisplayContext context) {
        return context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
    }
}
