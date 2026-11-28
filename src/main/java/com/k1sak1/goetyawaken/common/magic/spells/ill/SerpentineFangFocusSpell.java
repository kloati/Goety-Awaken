package com.k1sak1.goetyawaken.common.magic.spells.ill;

import java.util.ArrayList;
import java.util.List;

import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.entities.util.FangSerpent;
import com.k1sak1.goetyawaken.common.items.curios.FangArtItem;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.Vec3;

public class SerpentineFangFocusSpell extends Spell {

    private static final int RETARGET_RANGE = 32;

    @Override
    public int defaultSoulCost() {
        return Config.SERPENTINE_FANG_FOCUS_SOUL_COST.get();
    }

    @Override
    public int defaultCastDuration() {
        return Config.SERPENTINE_FANG_FOCUS_CAST_DURATION.get();
    }

    @Override
    public int defaultSpellCooldown() {
        return Config.SERPENTINE_FANG_FOCUS_COOLDOWN.get();
    }

    @Override
    public SpellType getSpellType() {
        return SpellType.ILL;
    }

    @Override
    public SoundEvent CastingSound() {
        return ModSounds.MASTER_FANG_SUMMON.get();
    }

    @Override
    public SpellStat defaultStats() {
        return super.defaultStats().setRange(RETARGET_RANGE);
    }

    @Override
    public List<Enchantment> acceptedEnchantments() {
        List<Enchantment> list = new ArrayList<>();
        list.add(ModEnchantments.POTENCY.get());
        list.add(ModEnchantments.BURNING.get());
        list.add(ModEnchantments.ABSORB.get());
        list.add(ModEnchantments.DURATION.get());
        list.add(ModEnchantments.RANGE.get());
        return list;
    }

    @Override
    public void SpellResult(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat) {
        int potency = spellStat.getPotency();
        int duration = spellStat.getDuration();
        int burning = spellStat.getBurning();
        int range = spellStat.getRange();
        boolean absorb = false;
        if (WandUtil.enchantedFocus(caster)) {
            potency += WandUtil.getPotencyLevel(caster);
            duration += WandUtil.getLevels(ModEnchantments.DURATION.get(), caster);
            burning += WandUtil.getLevels(ModEnchantments.BURNING.get(), caster);
            range += WandUtil.getRangeLevel(caster);
            absorb = WandUtil.getLevels(ModEnchantments.ABSORB.get(), caster) > 0;
        }
        boolean fangArt = FangArtItem.hasFangArt(caster);
        int count = 1;
        if (caster.hasEffect(MobEffects.BAD_OMEN)) {
            count++;
        }
        if (hasGrandRobeOrTurban(caster)) {
            count++;
        }
        if (fangArt) {
            count++;
        }
        count = Math.min(fangArt ? 4 : 3, count);
        int lifetime = 160 + duration * 40;
        int slowDuration = 30 + duration * 10;
        boolean dungeonFangs = this.rightStaff(staff);
        LivingEntity target = FangSerpent.selectTarget(caster, range);
        Vec3 position = target != null ? target.position() : FangSerpent.selectPosition(caster, range);
        float start = (float) (worldIn.random.nextDouble() * Math.PI * 2.0D);
        for (int i = 0; i < count; i++) {
            double angle = start + i * (Math.PI * 2.0D / count);
            FangSerpent serpent = new FangSerpent(worldIn, caster, potency, potency);
            serpent.setDungeonFangs(dungeonFangs);
            serpent.setLifetime(lifetime);
            serpent.setBurning(burning);
            serpent.setAbsorb(absorb);
            serpent.setTrapSlowDuration(slowDuration);
            serpent.setRetargetRange(range);
            if (target != null) {
                serpent.setTrackedTarget(target);
            } else {
                serpent.setTrackedPosition(position);
            }
            serpent.setPos(caster.getX() + Math.cos(angle) * 1.6D, caster.getY(),
                    caster.getZ() + Math.sin(angle) * 1.6D);
            float yaw = (float) Math.toDegrees(angle);
            serpent.setYRot(yaw);
            serpent.yRotO = yaw;
            serpent.setDelayTicks(i * 8);
            worldIn.addFreshEntity(serpent);
        }
        worldIn.sendParticles(ParticleTypes.CRIT, caster.getX(), caster.getY() + 0.8D, caster.getZ(), 12,
                0.8D, 0.2D, 0.8D, 0.02D);
        this.playSound(worldIn, caster, ModSounds.MASTER_FANG_SUMMON.get(), 1.0F, 1.0F);
    }

    private static boolean hasGrandRobeOrTurban(LivingEntity caster) {
        return CuriosFinder.hasCurio(caster, com.Polarice3.Goety.common.items.ModItems.GRAND_ROBE.get())
                || CuriosFinder.hasCurio(caster, com.Polarice3.Goety.common.items.ModItems.GRAND_TURBAN.get());
    }
}
