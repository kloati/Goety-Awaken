package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.ally.illager.Neollager;
import com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ally.undead.zombie.ZombieNeoIllager;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Neollager.class)
public abstract class NeollagerMixin extends RaiderServant {

    protected NeollagerMixin(EntityType<? extends Owned> type, Level worldIn) {
        super(type, worldIn);
    }

    @Override
    public void die(DamageSource pCause) {
        Neollager neollager = (Neollager) (Object) this;
        if (!neollager.level().isClientSide) {
            if (neollager.getIdol() == null && neollager.getTrueOwner() != null
                    && CuriosFinder.hasNamelessSet(neollager.getTrueOwner())) {
                ZombieNeoIllager servant = neollager.convertTo(
                        ModEntityType.ZOMBIE_NEO_ILLAGER_SERVANT.get(), true);
                if (servant != null) {
                    servant.setTrueOwner(neollager.getTrueOwner());
                    servant.setMagic(neollager.isMagic());
                    net.minecraftforge.event.ForgeEventFactory.onLivingConvert(neollager, servant);
                    if (!neollager.isSilent()) {
                        neollager.level().levelEvent(null, 1026, neollager.blockPosition(), 0);
                    }
                }
            }
        }
        super.die(pCause);
    }
}
