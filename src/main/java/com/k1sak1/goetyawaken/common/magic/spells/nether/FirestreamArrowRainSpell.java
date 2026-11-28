package com.k1sak1.goetyawaken.common.magic.spells.nether;

import java.util.ArrayList;
import java.util.List;

import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.Prophet;
import com.k1sak1.goetyawaken.common.entities.util.FireRainEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.Vec3;

public class FirestreamArrowRainSpell extends Spell {

    public static final double BASE_RADIUS = 3.5D;
    public static final int BASE_DURATION = 140;
    public static final int BASE_RANGE = 32;
    public static final int BASE_FIRE_SECONDS = 4;
    public static final double STAFF_RADIUS_BONUS = 1.0D;
    public static final float STAFF_DAMAGE_BONUS = 1.0F;
    public static final int STAFF_DURATION_BONUS = 80;
    public static final double RADIUS_PER_LEVEL = 0.5D;
    public static final int DURATION_PER_LEVEL = 40;
    public static final int FIRE_SECONDS_PER_LEVEL = 1;

    @Override
    public SpellStat defaultStats() {
        return super.defaultStats().setRange(BASE_RANGE).setRadius(BASE_RADIUS).setDuration(BASE_DURATION);
    }

    @Override
    public int defaultSoulCost() {
        return Config.FIRESTREAM_ARROW_RAIN_FOCUS_SOUL_COST.get();
    }

    @Override
    public int defaultCastDuration() {
        return Config.FIRESTREAM_ARROW_RAIN_FOCUS_CAST_DURATION.get();
    }

    @Override
    public int defaultSpellCooldown() {
        return Config.FIRESTREAM_ARROW_RAIN_FOCUS_COOLDOWN.get();
    }

    @Override
    public SoundEvent CastingSound(LivingEntity caster) {
        return ModSounds.APOSTLE_CAST_SPELL.get();
    }

    @Override
    public SpellType getSpellType() {
        return SpellType.NETHER;
    }

    @Override
    public List<Enchantment> acceptedEnchantments() {
        List<Enchantment> list = new ArrayList<>();
        list.add(ModEnchantments.RADIUS.get());
        list.add(ModEnchantments.RANGE.get());
        list.add(ModEnchantments.DURATION.get());
        list.add(ModEnchantments.POTENCY.get());
        list.add(ModEnchantments.BURNING.get());
        return list;
    }

    @Override
    public void SpellResult(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat) {
        int range = spellStat.getRange();
        double radius = spellStat.getRadius();
        int duration = spellStat.getDuration();
        int burning = spellStat.getBurning();
        float damage = (float) Config.firestreamArrowRainBaseDamage
                + spellStat.getPotency() * (float) Config.firestreamArrowRainPotencyDamage;
        int fireSeconds = BASE_FIRE_SECONDS + burning;
        int arrowBonus = spellStat.getPotency();
        if (WandUtil.enchantedFocus(caster)) {
            range += WandUtil.getRangeLevel(caster);
            radius += WandUtil.getLevels(ModEnchantments.RADIUS.get(), caster) * RADIUS_PER_LEVEL;
            duration += WandUtil.getLevels(ModEnchantments.DURATION.get(), caster) * DURATION_PER_LEVEL;
            damage += WandUtil.getPotencyLevel(caster) * (float) Config.firestreamArrowRainPotencyDamage;
            fireSeconds += WandUtil.getLevels(ModEnchantments.BURNING.get(), caster) * FIRE_SECONDS_PER_LEVEL;
            arrowBonus += WandUtil.getLevels(ModEnchantments.POTENCY.get(), caster);
        }
        if (this.rightStaff(staff)) {
            radius += STAFF_RADIUS_BONUS;
            damage += STAFF_DAMAGE_BONUS;
            duration += STAFF_DURATION_BONUS;
        }
        Vec3 hit = this.rayTrace(worldIn, caster, range, 3.0D).getLocation();
        BlockPos ground = Prophet.findGround(worldIn, hit.x, hit.y + 1.0D, hit.z);
        FireRainEntity rain = new FireRainEntity(ModEntityType.FIRE_RAIN.get(), worldIn);
        rain.setup(ground.getX() + 0.5D, ground.getY(), ground.getZ() + 0.5D, (float) radius, duration,
                damage * WandUtil.damageMultiply(), caster);
        rain.setArrowFireSeconds(fireSeconds);
        rain.setArrowBonus(arrowBonus);
        worldIn.addFreshEntity(rain);
        this.playSound(worldIn, caster, ModSounds.APOSTLE_CAST_SPELL.get(), 2.0F, 0.9F);
    }
}
