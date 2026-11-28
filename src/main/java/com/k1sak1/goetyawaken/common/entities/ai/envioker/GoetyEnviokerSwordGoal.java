package com.k1sak1.goetyawaken.common.entities.ai.envioker;

import com.Polarice3.Goety.common.entities.hostile.illagers.Envioker;
import com.Polarice3.Goety.common.entities.projectiles.SwordProjectile;
import com.k1sak1.goetyawaken.Config;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.SpellcasterIllager.IllagerSpell;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;

public class GoetyEnviokerSwordGoal extends Goal {
    private final Envioker envioker;
    private int attackWarmupDelay;
    private int nextAttackTickCount;

    public GoetyEnviokerSwordGoal(Envioker envioker) {
        this.envioker = envioker;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.envioker.getTarget();
        if (!Config.allowEnviokerSword || target == null || !target.isAlive()) {
            return false;
        }
        if (this.envioker.isCastingSpell() || this.envioker.tickCount < this.nextAttackTickCount) {
            return false;
        }
        if (!(this.envioker.getMainHandItem().getItem() instanceof SwordItem)) {
            return false;
        }
        if (!this.envioker.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
            return false;
        }
        return this.envioker.hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.envioker.getTarget();
        return target != null && target.isAlive() && this.attackWarmupDelay > 0;
    }

    @Override
    public void start() {
        this.attackWarmupDelay = 20;
        this.nextAttackTickCount = this.envioker.tickCount + 20;
        this.envioker.spellCastingTickCount = 20;
        this.envioker.setIsCastingSpell(IllagerSpell.WOLOLO);
    }

    @Override
    public void tick() {
        --this.attackWarmupDelay;
        if (this.attackWarmupDelay == 0) {
            this.performSpellCasting();
            this.envioker.playSound(SoundEvents.EVOKER_CAST_SPELL, 1.0F, 1.0F);
        }
    }

    @Override
    public void stop() {
        this.envioker.spellCastingTickCount = 0;
        this.envioker.setIsCastingSpell(IllagerSpell.NONE);
    }

    private void performSpellCasting() {
        LivingEntity target = this.envioker.getTarget();
        if (target == null || !this.envioker.getSensing().hasLineOfSight(target)) {
            return;
        }
        SwordProjectile swordProjectile = new SwordProjectile(this.envioker, this.envioker.level(),
                this.envioker.getMainHandItem());
        double d0 = target.getX() - this.envioker.getX();
        double d1 = target.getY(0.3333333333333333D) - swordProjectile.getY();
        double d2 = target.getZ() - this.envioker.getZ();
        double d3 = Mth.sqrt((float) (d0 * d0 + d2 * d2));
        swordProjectile.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        swordProjectile.shoot(d0, d1 + d3 * 0.2D, d2, 1.6F, 1.0F);
        this.envioker.level().addFreshEntity(swordProjectile);
        if (!this.envioker.isSilent()) {
            this.envioker.playSound(SoundEvents.DROWNED_SHOOT, 1.0F, 1.0F);
        }
    }
}
