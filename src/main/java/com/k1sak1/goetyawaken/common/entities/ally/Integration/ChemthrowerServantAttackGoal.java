package com.k1sak1.goetyawaken.common.entities.ally.Integration;

import blusunrize.immersiveengineering.common.entities.ChemthrowerShotEntity;
import blusunrize.immersiveengineering.common.items.ChemthrowerItem;
import blusunrize.immersiveengineering.common.register.IEFluids;
import blusunrize.immersiveengineering.common.util.IESounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.fluids.FluidStack;

public class ChemthrowerServantAttackGoal<T extends BulwarkServant> extends ShieldCombatGoal<T> {

    private int counter = -1;
    private final FluidStack fluidStack = new FluidStack(IEFluids.ETHANOL.getStill(), 1000);

    public ChemthrowerServantAttackGoal(T mob, float attackRadius) {
        super(mob, attackRadius, new ShieldCombatGoal.IntRange(120, 180), new ShieldCombatGoal.IntRange(0, 1));
    }

    @Override
    protected boolean isHoldingWeapon() {
        return this.mob.isHolding(stack -> stack.getItem() instanceof ChemthrowerItem);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.combatState == ShieldCombatState.ATTACK && !this.mob.isAiming()) {
            this.mob.setAiming(true);
        }
        if (this.combatState != ShieldCombatState.ATTACK && this.mob.isAiming()) {
            this.mob.setAiming(false);
        }
    }

    @Override
    protected boolean performAttack() {
        ++this.counter;
        Vec3 lookAngle = this.mob.getLookAngle();
        int split = 8;
        boolean isGas = this.fluidStack.getFluid().is(Tags.Fluids.GASEOUS);
        float scatter = isGas ? 0.25F : 0.15F;
        float range = isGas ? 0.5F : 1.0F;
        RandomSource random = this.mob.getRandom();
        for (int i = 0; i < split; ++i) {
            Vec3 vecDir = lookAngle.add(random.nextGaussian() * (double) scatter,
                    random.nextGaussian() * (double) scatter, random.nextGaussian() * (double) scatter);
            ChemthrowerShotEntity chem = new ChemthrowerShotEntity(this.mob.level(), this.mob, vecDir.x * 0.25D,
                    vecDir.y * 0.25D, vecDir.z * 0.25D, this.fluidStack);
            chem.setDeltaMovement(this.mob.getDeltaMovement().add(vecDir.scale((double) range)));
            chem.setRemainingFireTicks(10);
            if (!this.mob.level().isClientSide) {
                this.mob.level().addFreshEntity(chem);
            }
        }
        if (this.counter % 4 == 0) {
            this.mob.level().playSound(null, this.mob.getX(), this.mob.getY(), this.mob.getZ(),
                    IESounds.sprayFire.get(), SoundSource.PLAYERS, 0.5F, 1.5F);
        }
        if (this.counter >= 40) {
            this.counter = 0;
            return true;
        }
        return false;
    }
}
