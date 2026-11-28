package com.k1sak1.goetyawaken.common.ritual;

import com.Polarice3.Goety.common.crafting.RitualRecipe;
import com.Polarice3.Goety.common.ritual.SummonRitual;
import com.k1sak1.goetyawaken.common.entities.util.SummonProphetServant;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class SummonProphetServantRitual extends SummonRitual {

    public SummonProphetServantRitual(RitualRecipe recipe) {
        super(recipe, true, true);
    }

    @Override
    public void spawnEntity(Player castingPlayer, Entity entity, Level world) {
        if (entity instanceof SummonProphetServant summonProphetServant) {
            summonProphetServant.setOwner(castingPlayer);
        }
        super.spawnEntity(castingPlayer, entity, world);
    }
}
