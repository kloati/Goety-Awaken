package com.k1sak1.goetyawaken.common.entities.projectiles;

import com.Polarice3.Goety.common.entities.projectiles.AcidPool;
import com.Polarice3.Goety.utils.MobUtil;
import com.k1sak1.goetyawaken.init.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class VenomAcidPool extends AcidPool {
    private static final int VENOM_DURATION = 100;
    private static final int VENOM_INTERVAL = 10;

    public VenomAcidPool(EntityType<?> entityTypeIn, Level worldIn) {
        super(entityTypeIn, worldIn);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || this.tickCount % VENOM_INTERVAL != 0) {
            return;
        }
        for (LivingEntity livingEntity : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox())) {
            if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(livingEntity)) {
                continue;
            }
            if (this.owner != null && (livingEntity == this.owner || MobUtil.areAllies(this.owner, livingEntity))) {
                continue;
            }
            livingEntity.addEffect(
                    new MobEffectInstance(ModEffects.POTENT_VENOM.get(), VENOM_DURATION, 0, false, false, false));
        }
    }
}
