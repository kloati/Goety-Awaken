package com.k1sak1.goetyawaken.common.entities.ai.cursechanter;

import com.Polarice3.Goety.common.entities.ai.AvoidTargetGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;

public class CursechanterKiteGoal<T extends PathfinderMob & ICursechanter> extends AvoidTargetGoal<LivingEntity> {

    private final T enchanter;

    public CursechanterKiteGoal(T enchanter) {
        super(enchanter, LivingEntity.class, 7.0F, 1.0D, 1.0D);
        this.enchanter = enchanter;
    }

    @Override
    public boolean canUse() {
        return super.canUse()
                && this.enchanter.getTarget() != null
                && this.enchanter.distanceTo(this.enchanter.getTarget()) > (float) ICursechanter.MELEE_RANGE;
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse()
                && this.enchanter.getTarget() != null
                && this.enchanter.distanceTo(this.enchanter.getTarget()) > (float) ICursechanter.MELEE_RANGE;
    }
}
