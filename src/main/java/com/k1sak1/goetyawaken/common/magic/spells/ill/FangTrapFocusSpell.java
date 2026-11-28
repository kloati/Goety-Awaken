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
import com.k1sak1.goetyawaken.common.entities.util.FangTrap;
import com.k1sak1.goetyawaken.common.items.curios.FangArtItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public class FangTrapFocusSpell extends Spell {

    private static final double INNER_RADIUS = 3.3D;
    private static final double OUTER_RADIUS = 5.0D;

    @Override
    public int defaultSoulCost() {
        return Config.FANG_TRAP_FOCUS_SOUL_COST.get();
    }

    @Override
    public int defaultCastDuration() {
        return Config.FANG_TRAP_FOCUS_CAST_DURATION.get();
    }

    @Override
    public int defaultSpellCooldown() {
        return Config.FANG_TRAP_FOCUS_COOLDOWN.get();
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
        return list;
    }

    @Override
    public void SpellResult(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat) {
        int potency = spellStat.getPotency();
        int duration = spellStat.getDuration();
        int burning = spellStat.getBurning();
        boolean absorb = false;
        if (WandUtil.enchantedFocus(caster)) {
            potency += WandUtil.getPotencyLevel(caster);
            duration += WandUtil.getLevels(ModEnchantments.DURATION.get(), caster);
            burning += WandUtil.getLevels(ModEnchantments.BURNING.get(), caster);
            absorb = WandUtil.getLevels(ModEnchantments.ABSORB.get(), caster) > 0;
        }
        int slowDuration = 30 + duration * 10;
        int count = this.rightStaff(staff) ? 8 : 4 + worldIn.random.nextInt(5);
        double start = worldIn.random.nextDouble() * Math.PI * 2.0D;
        spawnRing(worldIn, caster, count, start, INNER_RADIUS, potency, burning, absorb, slowDuration);
        if (FangArtItem.hasFangArt(caster)) {
            spawnRing(worldIn, caster, count, start, OUTER_RADIUS, potency, burning, absorb, slowDuration);
        }
        worldIn.sendParticles(ParticleTypes.CRIT, caster.getX(), caster.getY() + 0.5D, caster.getZ(), 16,
                1.5D, 0.3D, 1.5D, 0.02D);
        this.playSound(worldIn, caster, ModSounds.MASTER_FANG_SUMMON.get(), 1.0F, 1.0F);
    }

    private static void spawnRing(ServerLevel level, LivingEntity caster, int count, double start, double radius,
            int potency, int burning, boolean absorb, int slowDuration) {
        for (int i = 0; i < count; i++) {
            double angle = start + i * (Math.PI * 2.0D / count);
            double x = caster.getX() + Math.cos(angle) * radius;
            double z = caster.getZ() + Math.sin(angle) * radius;
            BlockPos ground = groundAt(level, x, z, caster.getY());
            if (ground == null) {
                continue;
            }
            FangTrap trap = new FangTrap(level, x, ground.getY(), z);
            trap.setOwner(caster);
            trap.setExtraDamage(potency * 2);
            trap.setBurning(burning);
            trap.setAbsorb(absorb);
            trap.setSlowDuration(slowDuration);
            float yaw = (float) Math.toDegrees(angle) - 90.0F;
            trap.setYRot(yaw);
            trap.yRotO = yaw;
            level.addFreshEntity(trap);
        }
    }

    private static BlockPos groundAt(ServerLevel level, double x, double z, double refY) {
        BlockPos.MutableBlockPos pos = BlockPos.containing(x, refY + 2.0D, z).mutable();
        for (int i = 0; i < 10; i++) {
            BlockPos below = pos.below();
            if (level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
                return pos.immutable();
            }
            pos.move(0, -1, 0);
        }
        return null;
    }
}
