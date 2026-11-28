package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.magic.spells.FangSpell;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.common.items.curios.FangArtItem;
import com.k1sak1.goetyawaken.common.magic.FangArtFangs;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FangSpell.class)
public class FangSpellMixin {

    @Redirect(method = "SpellResult", at = @At(value = "INVOKE", target = "Lcom/Polarice3/Goety/utils/WandUtil;spawnFangLine(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/phys/Vec3;IIZI)V"), remap = false)
    private void goetyawaken$spawnFangArtColumns(LivingEntity caster, Vec3 target, int potency, int burning,
            boolean absorb, int soulEater) {
        if (caster instanceof Player player && FangArtItem.hasFangArt(player)) {
            FangSpell spell = (FangSpell) (Object) this;
            int range = WandUtil.getStats(caster, spell).getRange() + WandUtil.getRangeLevel(caster);
            FangArtFangs.spawnColumns(caster, target, range, potency, burning, absorb, soulEater);
        } else {
            WandUtil.spawnFangLine(caster, target, potency, burning, absorb, soulEater);
        }
    }
}
