package com.k1sak1.goetyawaken.common.magic.spells.geo;

import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.entities.projectiles.MushroomScatterBomb;
import com.k1sak1.goetyawaken.common.entities.projectiles.NewScatterBomb;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class ScatterBombSpell extends Spell {

    @Override
    public int defaultSoulCost() {
        return Config.SCATTER_BOMB_FOCUS_SOUL_COST.get();
    }

    @Override
    public int defaultCastDuration() {
        return Config.SCATTER_BOMB_FOCUS_CAST_DURATION.get();
    }

    @Override
    public int defaultSpellCooldown() {
        return Config.SCATTER_BOMB_FOCUS_COOLDOWN.get();
    }

    @Override
    public SpellType getSpellType() {
        return SpellType.GEOMANCY;
    }

    @Override
    public SoundEvent CastingSound() {
        return ModSounds.REDSTONE_MONSTROSITY_BELCH.get();
    }

    @Override
    public List<Enchantment> acceptedEnchantments() {
        List<Enchantment> list = new ArrayList<>();
        list.add(ModEnchantments.POTENCY.get());
        list.add(ModEnchantments.RADIUS.get());
        return list;
    }

    @Override
    public void SpellResult(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat) {
        int potency = spellStat.getPotency();
        int radius = (int) spellStat.getRadius();
        if (WandUtil.enchantedFocus(caster)) {
            potency += WandUtil.getLevels(ModEnchantments.POTENCY.get(), caster);
            radius += WandUtil.getLevels(ModEnchantments.RADIUS.get(), caster);
        }
        float extraDamage = (float) (potency * Config.scatterBombPotencyDamage) * WandUtil.damageMultiply();
        float extraRadius = (float) (radius * Config.scatterBombPotencyRadius);
        int count = this.rightStaff(staff) ? 8 : 4;
        boolean mushroom = this.typeStaff(staff, SpellType.WILD);
        Vec3 targetVec = caster.position().add(caster.getLookAngle().scale(10));
        for (int i = 0; i < count; i++) {
            NewScatterBomb bomb = mushroom ? new MushroomScatterBomb(caster, worldIn)
                    : new NewScatterBomb(caster, worldIn);
            bomb.setExtraDamage(extraDamage);
            bomb.setExtraRadius(extraRadius);
            if (bomb instanceof MushroomScatterBomb mushroomBomb) {
                mushroomBomb.setAcidPoolDamage((float) (Config.mushroomScatterBombAcidBaseDamage
                        + potency * Config.mushroomScatterBombAcidPotencyDamage));
            }
            double d1 = targetVec.x - caster.getX();
            double d2 = targetVec.y - bomb.getY();
            double d3 = targetVec.z - caster.getZ();
            double d4 = Math.sqrt(d1 * d1 + d3 * d3);
            this.shoot(worldIn, bomb, d1, d2 + d4, d3, 1.0F, 30);
            worldIn.addFreshEntity(bomb);
        }
        this.playSound(worldIn, caster, ModSounds.REDSTONE_MONSTROSITY_GROWL.get(), 0.5F, 0.9F);
        this.playSound(worldIn, caster, 1.0F, 1.0F);
    }

    private void shoot(ServerLevel worldIn, NewScatterBomb bomb, double xPower, double yPower, double zPower,
            float velocity, float inaccuracy) {
        Vec3 vec3 = (new Vec3(xPower, yPower, zPower)).normalize().add(
                worldIn.getRandom().triangle(0.0D, 0.0172275D * (double) inaccuracy),
                worldIn.getRandom().triangle(0.0D, 0.0172275D * 5),
                worldIn.getRandom().triangle(0.0D, 0.0172275D * (double) inaccuracy))
                .scale((double) velocity);
        bomb.setDeltaMovement(vec3);
        double d0 = vec3.horizontalDistance();
        bomb.setYRot((float) (Mth.atan2(vec3.x, vec3.z) * (double) (180F / (float) Math.PI)));
        bomb.setXRot((float) (Mth.atan2(vec3.y, d0) * (double) (180F / (float) Math.PI)));
        bomb.yRotO = bomb.getYRot();
        bomb.xRotO = bomb.getXRot();
    }
}
