package com.k1sak1.goetyawaken.client.model;

import com.Polarice3.Goety.client.render.animation.RoyalGuardAnimations;
import com.k1sak1.goetyawaken.common.entities.ally.illager.RoyalguardServant;
import com.k1sak1.goetyawaken.common.entities.ally.undead.zombie.ZombieRoyalGuardServant;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.HostileRoyalguard;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RoyalguardModel<T extends LivingEntity> extends HierarchicalModel<T> implements HeadedModel {

    private final ModelPart root;
    private final ModelPart shield;
    private final ModelPart head;

    public RoyalguardModel(ModelPart root) {
        this.root = root;
        ModelPart guard = root.getChild("guard");
        ModelPart body = guard.getChild("body");
        ModelPart leftArm = body.getChild("left_arm");
        this.shield = leftArm.getChild("shield");
        this.head = body.getChild("head");
    }

    public static LayerDefinition createBodyLayer() {
        return com.Polarice3.Goety.client.render.model.RoyalGuardModel.createBodyLayer();
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
            float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        if (!entity.isDeadOrDying()) {
            this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
            this.head.xRot = headPitch * Mth.DEG_TO_RAD;
        }
        if (entity instanceof RoyalguardServant servant) {
            animateStates(servant.idleAnimationState, servant.standAnimationState, servant.attackAnimationState,
                    servant.celebrationAnimationState, ageInTicks);
            this.shield.visible = servant.hasShield() && !servant.isShieldHidden();
        } else if (entity instanceof HostileRoyalguard hostile) {
            animateStates(hostile.idleAnimationState, hostile.standAnimationState, hostile.attackAnimationState,
                    hostile.celebrationAnimationState, ageInTicks);
            this.shield.visible = hostile.hasShield() && !hostile.isShieldHidden();
        } else if (entity instanceof ZombieRoyalGuardServant zombie) {
            animateStates(zombie.idleAnimationState, zombie.standAnimationState, zombie.attackAnimationState, null,
                    ageInTicks);
            this.shield.visible = zombie.hasShield() && !zombie.isShieldHidden();
        } else {
            this.shield.visible = false;
        }
        this.animateWalk(RoyalGuardAnimations.WALK, limbSwing, limbSwingAmount, 1.5F, 2.5F);
    }

    private void animateStates(AnimationState idle, AnimationState stand, AnimationState attack,
            AnimationState celebration, float ageInTicks) {
        this.animate(stand, RoyalGuardAnimations.STAND, ageInTicks);
        this.animate(attack, RoyalGuardAnimations.ATTACK, ageInTicks);
        if (celebration != null && celebration.isStarted()) {
            this.animate(celebration, RoyalGuardAnimations.IDLE, ageInTicks);
        } else {
            this.animate(idle, RoyalGuardAnimations.IDLE, ageInTicks);
        }
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public ModelPart getHead() {
        return this.head;
    }
}
