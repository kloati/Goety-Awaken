package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.common.entities.hostile.servants.Inferno;
import com.Polarice3.Goety.common.entities.hostile.servants.Malghast;
import com.Polarice3.Goety.common.entities.util.SummonCircle;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.ApostleSpellHelper;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.IApostle;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "com.Polarice3.Goety.common.entities.boss.Apostle$RangedSummonSpellGoal")
public class ApostleRangedSummonSpellGoalMixin {

    @WrapOperation(method = "castSpell", at = @At(value = "NEW", target = "com/Polarice3/Goety/common/entities/util/SummonCircle"), remap = false)
    private SummonCircle goetyawaken$replaceInfernoWithMalghast(Level level, BlockPos pos, Entity entity,
            boolean flagA, boolean flagB, LivingEntity owner, Operation<SummonCircle> original) {
        SummonCircle circle = original.call(level, pos, entity, flagA, flagB, owner);
        if (!Config.apostleMalghastChanceScaling || !(owner instanceof Apostle apostle)
                || !(entity instanceof Inferno inferno)) {
            return circle;
        }
        IApostle focusCaster = (IApostle) apostle;
        if (!focusCaster.apostleSecondPhase()) {
            return circle;
        }
        float chance = Math.min(0.85F, 0.25F + 0.075F * focusCaster.difficultyLevel());
        if (level.random.nextFloat() >= chance) {
            return circle;
        }
        Malghast malghast = new Malghast(ModEntityType.MALGHAST.get(), level);
        malghast.moveTo(inferno.getX(), inferno.getY(), inferno.getZ(), inferno.getYRot(), inferno.getXRot());
        malghast.setTrueOwner(owner);
        malghast.setLimitedLife(inferno.hasLifespan() ? inferno.getLifespan()
                : 60 * (90 + level.random.nextInt(180)));
        malghast.getPersistentData().putBoolean(ApostleSpellHelper.CONVERTED_MALGHAST_TAG, true);
        circle.noPos = false;
        circle.entity = malghast;
        return circle;
    }
}
