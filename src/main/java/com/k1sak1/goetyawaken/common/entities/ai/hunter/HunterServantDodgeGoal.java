package com.k1sak1.goetyawaken.common.entities.ai.hunter;

import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.common.entities.ally.Integration.HunterServant;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

public class HunterServantDodgeGoal extends Goal {
    private final HunterServant servant;
    @Nullable
    private List<Projectile> toAvoid;
    private int cooldownTime;
    private int dodgeTime;
    private boolean dodgeDirection;

    public HunterServantDodgeGoal(HunterServant servant) {
        this.servant = servant;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!(this.servant.getMainHandItem().getItem() instanceof BowItem)) {
            return false;
        }
        if (--this.cooldownTime < 0) {
            if (this.servant.getTarget() != null) {
                this.toAvoid = this.servant.level().getEntitiesOfClass(Projectile.class,
                        this.servant.getBoundingBox().inflate(10.0D, 5.0D, 10.0D), this::shouldAvoid);
                return !this.toAvoid.isEmpty();
            }
            this.cooldownTime = 20 + this.servant.getRandom().nextInt(2) * 10;
        }
        return false;
    }

    private boolean shouldAvoid(Projectile projectile) {
        Entity owner = projectile.getOwner();
        return owner != this.servant && (owner == null || !MobUtil.areAllies(this.servant, owner));
    }

    @Override
    public boolean canContinueToUse() {
        return this.dodgeTime > 0;
    }

    @Override
    public void start() {
        super.start();
        this.dodgeTime = 20;
        this.dodgeDirection = this.servant.getRandom().nextBoolean();
    }

    @Override
    public void tick() {
        super.tick();
        --this.dodgeTime;
        if (this.servant.getMoveControl() instanceof HunterServantDodgeMoveControl dodgeMoveControl) {
            dodgeMoveControl.dodge(0.0F, this.dodgeDirection ? 0.8F : -0.8F);
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void stop() {
        super.stop();
        this.cooldownTime = 40 + this.servant.getRandom().nextInt(2) * 20;
        this.servant.setXxa(0.0F);
    }
}
