package com.k1sak1.goetyawaken.common.entities.ally.Integration;

import blusunrize.immersiveengineering.api.tool.BulletHandler;
import blusunrize.immersiveengineering.common.items.BulletItem;
import blusunrize.immersiveengineering.common.items.RevolverItem;
import blusunrize.immersiveengineering.common.util.IESounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public class RevolverServantAttackGoal<T extends CommandoServant> extends ShieldCombatGoal<T> {

    private int bulletCount = 0;
    private int maxBullets;

    public RevolverServantAttackGoal(T mob, float attackRadius, int maxBullets) {
        super(mob, attackRadius, new ShieldCombatGoal.IntRange(120, 180), new ShieldCombatGoal.IntRange(20, 40));
        this.maxBullets = maxBullets;
    }

    public void setMaxBullets(int maxBullets) {
        this.maxBullets = maxBullets;
    }

    @Override
    protected boolean isHoldingWeapon() {
        return this.mob.isHolding(stack -> stack.getItem() instanceof RevolverItem);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.combatState == ShieldCombatState.STRAFE && this.bulletCount > 0
                && this.mob.tickCount % 20 == 0 && --this.bulletCount == 0) {
            this.mob.level().playSound(null, this.mob.getX(), this.mob.getY(), this.mob.getZ(),
                    IESounds.revolverReload.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        if (this.combatState == ShieldCombatState.ATTACK && !this.mob.isAiming()) {
            this.mob.setAiming(true);
        }
        if (this.combatState != ShieldCombatState.ATTACK && this.mob.isAiming()) {
            this.mob.setAiming(false);
        }
    }

    @Override
    protected boolean performAttack() {
        ItemStack revolver = this.mob.getItemInHand(InteractionHand.MAIN_HAND);
        ItemStack bulletStack = this.mob.getRevolverAmmo();
        BulletHandler.IBullet bulletType = ((BulletItem) bulletStack.getItem()).getType();
        RevolverItem.fireProjectile(this.mob.level(), this.mob, revolver, bulletType, bulletStack);
        ++this.bulletCount;
        return this.bulletCount >= this.maxBullets;
    }
}
