package com.k1sak1.goetyawaken.common.magic.spells.ill;

import java.util.ArrayList;
import java.util.List;

import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.entities.util.FangVortex;
import com.k1sak1.goetyawaken.common.items.curios.FangArtItem;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public class BitingVortexFocusSpell extends Spell {

    private static final double BASE_START_RADIUS = 10.5D;
    private static final double RADIUS_PER_LEVEL = 1.5D;

    @Override
    public int defaultSoulCost() {
        return Config.BITING_VORTEX_FOCUS_SOUL_COST.get();
    }

    @Override
    public int defaultCastDuration() {
        return Config.BITING_VORTEX_FOCUS_CAST_DURATION.get();
    }

    @Override
    public int defaultSpellCooldown() {
        return Config.BITING_VORTEX_FOCUS_COOLDOWN.get();
    }

    @Override
    public SpellType getSpellType() {
        return SpellType.ILL;
    }

    @Override
    public SoundEvent CastingSound() {
        return ModSounds.MASTER_FANG_TELEGRAPH.get();
    }

    @Override
    public List<Enchantment> acceptedEnchantments() {
        List<Enchantment> list = new ArrayList<>();
        list.add(ModEnchantments.POTENCY.get());
        list.add(ModEnchantments.BURNING.get());
        list.add(ModEnchantments.ABSORB.get());
        list.add(ModEnchantments.DURATION.get());
        list.add(ModEnchantments.RADIUS.get());
        return list;
    }

    @Override
    public void SpellResult(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat) {
        int potency = spellStat.getPotency();
        int duration = spellStat.getDuration();
        int burning = spellStat.getBurning();
        int radius = (int) spellStat.getRadius();
        boolean absorb = false;
        if (WandUtil.enchantedFocus(caster)) {
            potency += WandUtil.getPotencyLevel(caster);
            duration += WandUtil.getLevels(ModEnchantments.DURATION.get(), caster);
            burning += WandUtil.getLevels(ModEnchantments.BURNING.get(), caster);
            radius += WandUtil.getLevels(ModEnchantments.RADIUS.get(), caster);
            absorb = WandUtil.getLevels(ModEnchantments.ABSORB.get(), caster) > 0;
        }
        if (FangArtItem.hasFangArt(caster)) {
            potency += 1;
            radius += 1;
        }
        FangVortex vortex = new FangVortex(worldIn, caster, potency);
        vortex.setDungeonFangs(this.rightStaff(staff));
        vortex.setLifetime(200 + duration * 20);
        vortex.setStartRadius(BASE_START_RADIUS + radius * RADIUS_PER_LEVEL);
        vortex.setBurning(burning);
        vortex.setAbsorb(absorb);
        vortex.setPos(caster.getX(), caster.getY(), caster.getZ());
        vortex.setBaseAngle(worldIn.random.nextFloat() * 360.0F);
        worldIn.addFreshEntity(vortex);
        worldIn.sendParticles(ParticleTypes.CRIT, caster.getX(), caster.getY() + 0.5D, caster.getZ(), 20,
                2.5D, 0.4D, 2.5D, 0.03D);
        this.playSound(worldIn, caster, ModSounds.MASTER_FANG_SUMMON.get(), 1.0F, 1.0F);
    }
}
