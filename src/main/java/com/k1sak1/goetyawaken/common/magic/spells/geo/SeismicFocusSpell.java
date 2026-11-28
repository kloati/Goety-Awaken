package com.k1sak1.goetyawaken.common.magic.spells.geo;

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
import com.k1sak1.goetyawaken.common.entities.ally.SeismicMonolith;
import com.k1sak1.goetyawaken.utils.ElementUtil;
import com.k1sak1.goetyawaken.utils.SeismicElement;
import com.k1sak1.goetyawaken.common.items.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class SeismicFocusSpell extends Spell {

    @Override
    public int defaultSoulCost() {
        return Config.SEISMIC_FOCUS_SOUL_COST.get();
    }

    @Override
    public int defaultCastDuration() {
        return Config.SEISMIC_FOCUS_CAST_DURATION.get();
    }

    @Override
    public int defaultSpellCooldown() {
        return Config.SEISMIC_FOCUS_COOLDOWN.get();
    }

    @Override
    public SpellType getSpellType() {
        return SpellType.GEOMANCY;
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
        list.add(ModEnchantments.BURNING.get());
        list.add(ModEnchantments.DURATION.get());
        list.add(ModEnchantments.VELOCITY.get());
        list.add(ModEnchantments.RANGE.get());
        return list;
    }

    public static float waveSpeed(int velocityLevel) {
        return SeismicMonolith.waveSpeed(velocityLevel);
    }

    @Override
    public void SpellResult(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat) {
        int potency = spellStat.getPotency();
        int radiusLevel = (int) spellStat.getRadius();
        int durationLevel = spellStat.getDuration();
        int burning = spellStat.getBurning();
        int velocityLevel = (int) spellStat.getVelocity();
        int range = spellStat.getRange() + 16;
        if (WandUtil.enchantedFocus(caster)) {
            potency += WandUtil.getPotencyLevel(caster);
            radiusLevel += WandUtil.getLevels(ModEnchantments.RADIUS.get(), caster);
            durationLevel += WandUtil.getLevels(ModEnchantments.DURATION.get(), caster);
            burning += WandUtil.getLevels(ModEnchantments.BURNING.get(), caster);
            velocityLevel += WandUtil.getLevels(ModEnchantments.VELOCITY.get(), caster);
            range += WandUtil.getRangeLevel(caster) * 2;
        }
        boolean geoStaff = this.typeStaff(staff, SpellType.GEOMANCY);
        if (geoStaff) {
            potency += 2;
            radiusLevel += 2;
            durationLevel += 2;
        }

        SpellType staffType = staff.getItem() instanceof IWand wand ? wand.getSpellType() : null;
        SeismicElement element = SeismicElement.fromSpellType(staffType);
        if (element == SeismicElement.NONE) {
            element = ElementUtil.environmentElement(worldIn, caster);
        }
        boolean potato = staff.is(ModItems.POTATO_STAFF.get());
        boolean wildPower = CuriosFinder.hasWildRobe(caster);

        HitResult rayTraceResult = this.rayTrace(worldIn, caster, range, 3);
        LivingEntity target = this.getTarget(caster, range);
        BlockPos hitPos = null;
        if (target != null) {
            hitPos = target.blockPosition();
        } else if (rayTraceResult instanceof BlockHitResult blockHitResult) {
            hitPos = blockHitResult.getBlockPos();
        }
        if (hitPos == null) {
            return;
        }
        BlockPos placement = hitPos.above();
        Vec3 vec3 = Vec3.atBottomCenterOf(placement);

        SeismicMonolith monolith = new SeismicMonolith(ModEntityType.SEISMIC_MONOLITH.get(), worldIn);
        monolith.setTrueOwner(caster);
        monolith.setElement(element);
        monolith.setUpgraded(wildPower, potato);
        monolith.setWaveData(potency * (float) Config.seismicPotencyDamage, radiusLevel, durationLevel,
                burning, velocityLevel);
        monolith.setLifeTicks((SeismicMonolith.LIFE_SECONDS
                + durationLevel * SeismicMonolith.LIFE_SECONDS_PER_DURATION_LEVEL) * 20);
        monolith.setPos(vec3.x(), vec3.y(), vec3.z());
        monolith.finalizeSpawn(worldIn, worldIn.getCurrentDifficultyAt(placement), MobSpawnType.MOB_SUMMONED, null,
                null);
        if (monolith.isRemoved()) {
            return;
        }
        if (!worldIn.addFreshEntity(monolith)) {
            return;
        }
        worldIn.playSound(null, placement, ModSounds.WALL_ERUPT.get(), SoundSource.PLAYERS, 1.2F, 0.9F);
        this.playSound(worldIn, caster, ModSounds.RUMBLE.get(), 0.8F, 1.0F);
    }
}