package com.k1sak1.goetyawaken.common.magic.spells.wind;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.projectiles.TyphoonEntity;
import com.k1sak1.goetyawaken.utils.ElementUtil;
import com.k1sak1.goetyawaken.utils.SeismicElement;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.ArrayList;
import java.util.List;

public class OblivionGaleSpell extends Spell {

    @Override
    public int defaultSoulCost() {
        return Config.OBLIVION_GALE_FOCUS_SOUL_COST.get();
    }

    @Override
    public int defaultCastDuration() {
        return Config.OBLIVION_GALE_FOCUS_CAST_DURATION.get();
    }

    @Override
    public int defaultSpellCooldown() {
        return Config.OBLIVION_GALE_FOCUS_COOLDOWN.get();
    }

    @Override
    public SpellType getSpellType() {
        return SpellType.WIND;
    }

    @Override
    public SoundEvent CastingSound() {
        return ModSounds.PREPARE_SPELL.get();
    }

    @Override
    public List<Enchantment> acceptedEnchantments() {
        List<Enchantment> list = new ArrayList<>();
        list.add(ModEnchantments.POTENCY.get());
        list.add(ModEnchantments.RADIUS.get());
        list.add(ModEnchantments.DURATION.get());
        list.add(ModEnchantments.BURNING.get());
        return list;
    }

    @Override
    public void SpellResult(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat) {
        int potency = spellStat.getPotency();
        int durationLevel = spellStat.getDuration();
        int burning = spellStat.getBurning();
        double radius = TyphoonEntity.BASE_RADIUS;
        int life = TyphoonEntity.BASE_LIFE;
        if (WandUtil.enchantedFocus(caster)) {
            potency += WandUtil.getPotencyLevel(caster);
            durationLevel += WandUtil.getLevels(ModEnchantments.DURATION.get(), caster);
            radius += WandUtil.getLevels(ModEnchantments.RADIUS.get(), caster) * 2.0D;
            burning += WandUtil.getLevels(ModEnchantments.BURNING.get(), caster);
        }
        if (this.typeStaff(staff, SpellType.WIND)) {
            radius += 6.0D;
            life += 100;
            potency += 2;
        }
        boolean wildPower = CuriosFinder.hasWildRobe(caster);
        SpellType staffType = staff.getItem() instanceof IWand wand ? wand.getSpellType() : null;
        SeismicElement element = SeismicElement.fromSpellType(staffType);
        if (element == SeismicElement.NONE) {
            element = ElementUtil.environmentElement(worldIn, caster);
        }
        float damage = (float) (Config.OBLIVION_GALE_DAMAGE.get()
                + potency * Config.OBLIVION_GALE_POTENCY_DAMAGE.get()) * WandUtil.damageMultiply();
        float burst = damage * 2.0F;
        BlockPos placement = caster.blockPosition();
        boolean water = caster.isInWater() || worldIn.getFluidState(placement).is(FluidTags.WATER);
        TyphoonEntity typhoon = new TyphoonEntity(ModEntityType.TYPHOON.get(), worldIn);
        typhoon.setTrueOwner(caster);
        typhoon.setElement(element);
        typhoon.setStormRadius((float) radius);
        typhoon.setCalmRadius((float) (radius * TyphoonEntity.CALM_RATIO));
        typhoon.setLifeTicks(life + durationLevel * 40);
        typhoon.setDamage(damage);
        typhoon.setBurstDamage(burst);
        typhoon.setWildPower(wildPower);
        typhoon.setBurningLevel(burning);
        typhoon.setWaterForm(water);
        typhoon.setPos(placement.getX() + 0.5D, placement.getY() + 0.1D, placement.getZ() + 0.5D);
        worldIn.addFreshEntity(typhoon);
    }
}
