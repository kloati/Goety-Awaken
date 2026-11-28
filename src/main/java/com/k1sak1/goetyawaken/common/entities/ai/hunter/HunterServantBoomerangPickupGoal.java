package com.k1sak1.goetyawaken.common.entities.ai.hunter;

import baguchan.hunters_return.item.BoomerangItem;
import com.k1sak1.goetyawaken.common.entities.ally.Integration.HunterServant;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;

import java.util.EnumSet;
import java.util.List;

public class HunterServantBoomerangPickupGoal extends Goal {
    private final HunterServant servant;
    private ItemEntity target;

    public HunterServantBoomerangPickupGoal(HunterServant servant) {
        this.servant = servant;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.servant.getTarget() != null || !this.servant.isAbleToPickUpBoomerang()) {
            return false;
        }
        List<ItemEntity> items = this.servant.level().getEntitiesOfClass(ItemEntity.class,
                this.servant.getBoundingBox().inflate(16.0D),
                itemEntity -> itemEntity.isAlive()
                        && itemEntity.getItem().getItem() instanceof BoomerangItem);
        if (items.isEmpty()) {
            return false;
        }
        items.sort(java.util.Comparator.comparingDouble(this.servant::distanceToSqr));
        this.target = items.get(0);
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.target != null && this.target.isAlive() && this.servant.isAbleToPickUpBoomerang()
                && this.servant.getTarget() == null;
    }

    @Override
    public void start() {
        super.start();
        this.servant.getNavigation().moveTo(this.target, 1.1D);
    }

    @Override
    public void tick() {
        if (this.target == null) {
            return;
        }
        if (this.servant.distanceToSqr(this.target) < 2.25D) {
            this.servant.pickUpBoomerang(this.target);
            return;
        }
        if (this.servant.getNavigation().isDone()) {
            this.servant.getNavigation().moveTo(this.target, 1.1D);
        }
    }

    @Override
    public void stop() {
        super.stop();
        this.target = null;
        this.servant.getNavigation().stop();
    }
}
