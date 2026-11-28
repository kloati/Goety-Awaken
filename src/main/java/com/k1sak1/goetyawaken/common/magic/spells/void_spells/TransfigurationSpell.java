package com.k1sak1.goetyawaken.common.magic.spells.void_spells;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.spells.void_spells.BlinkSpell;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.items.magic.TransfigurationFocus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityTeleportEvent;
import net.minecraftforge.event.ForgeEventFactory;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class TransfigurationSpell extends Spell {

    @Override
    public int defaultSoulCost() {
        return Config.TRANSFIGURATION_FOCUS_SOUL_COST.get();
    }

    @Override
    public int defaultCastDuration() {
        return Config.TRANSFIGURATION_FOCUS_CAST_DURATION.get();
    }

    @Override
    public int defaultSpellCooldown() {
        return Config.TRANSFIGURATION_FOCUS_COOLDOWN.get();
    }

    @Nullable
    @Override
    public SoundEvent CastingSound() {
        return ModSounds.VOID_PREPARE_SPELL.get();
    }

    @Override
    public SpellType getSpellType() {
        return SpellType.VOID;
    }

    @Override
    public SpellStat defaultStats() {
        return super.defaultStats().setRange(Config.TRANSFIGURATION_FOCUS_BASE_RANGE.get());
    }

    @Override
    public List<Enchantment> acceptedEnchantments() {
        List<Enchantment> list = new ArrayList<>();
        list.add(ModEnchantments.RANGE.get());
        return list;
    }

    @Override
    public void SpellResult(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat) {
        ItemStack focus = staff.getItem() instanceof IWand ? IWand.getFocus(staff) : ItemStack.EMPTY;

        if (this.isShifting(caster)) {
            if (focus.getItem() instanceof TransfigurationFocus && caster instanceof Player player) {
                TransfigurationFocus.clearTargets(focus, player, worldIn);
            }
            return;
        }

        int range = spellStat.getRange();
        if (WandUtil.enchantedFocus(caster)) {
            range += WandUtil.getRangeLevel(caster);
        }

        List<LivingEntity> targets = new ArrayList<>();
        if (focus.getItem() instanceof TransfigurationFocus) {
            for (LivingEntity living : TransfigurationFocus.getTargets(worldIn, focus)) {
                if (living.level() == worldIn) {
                    targets.add(living);
                }
            }
        }

        LivingEntity first = targets.size() > 0 ? targets.get(0) : null;
        LivingEntity second = targets.size() > 1 ? targets.get(1) : null;
        if (first == null && second != null) {
            first = second;
            second = null;
        }

        if (second != null && swapPositions(worldIn, first, second)) {
            return;
        }
        if (first != null && swapPositions(worldIn, caster, first)) {
            return;
        }
        if (first == null) {
            LivingEntity aimed = this.getTarget(caster, range);
            if (aimed != null && aimed != caster && swapPositions(worldIn, caster, aimed)) {
                return;
            }
        }

        teleportToLook(worldIn, caster, range);
    }

    private static void teleportToLook(ServerLevel level, LivingEntity caster, int range) {
        Vec3 destination = BlinkSpell.findTeleportLocation(level, caster, range);
        BlockPos safePos = BlockFinder.SummonPosition(caster, BlockPos.containing(destination));
        EntityTeleportEvent.EnderEntity event = ForgeEventFactory.onEnderTeleport(caster, safePos.getX(),
                safePos.getY(), safePos.getZ());
        if (event.isCanceled()) {
            return;
        }
        caster.stopRiding();
        caster.teleportTo(event.getTargetX(), event.getTargetY(), event.getTargetZ());
        caster.resetFallDistance();
        level.broadcastEntityEvent(caster, (byte) 46);
        level.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.ENDERMAN_TELEPORT,
                SoundSource.PLAYERS, 2.0F, 1.0F);
    }

    public static boolean swapPositions(ServerLevel level, LivingEntity first, LivingEntity second) {
        if (first == null || second == null || first == second) {
            return false;
        }
        if (first.level() != level || second.level() != level) {
            return false;
        }
        if (!first.isAlive() || !second.isAlive()) {
            return false;
        }

        Vec3 posFirst = first.position();
        Vec3 posSecond = second.position();
        float yRotFirst = first.getYRot();
        float yRotSecond = second.getYRot();
        Entity vehicleFirst = first.getVehicle();
        Entity vehicleSecond = second.getVehicle();

        EntityTeleportEvent.EnderEntity eventFirst = ForgeEventFactory.onEnderTeleport(first, posSecond.x, posSecond.y,
                posSecond.z);
        if (eventFirst.isCanceled()) {
            return false;
        }
        EntityTeleportEvent.EnderEntity eventSecond = ForgeEventFactory.onEnderTeleport(second, posFirst.x, posFirst.y,
                posFirst.z);
        if (eventSecond.isCanceled()) {
            return false;
        }

        first.stopRiding();
        second.stopRiding();

        moveEntity(level, first, eventFirst.getTargetX(), eventFirst.getTargetY(), eventFirst.getTargetZ(), yRotSecond);
        moveEntity(level, second, eventSecond.getTargetX(), eventSecond.getTargetY(), eventSecond.getTargetZ(),
                yRotFirst);

        if (vehicleSecond != null && vehicleSecond != first && !vehicleSecond.isRemoved()) {
            first.startRiding(vehicleSecond, true);
        }
        if (vehicleFirst != null && vehicleFirst != second && !vehicleFirst.isRemoved()) {
            second.startRiding(vehicleFirst, true);
        }
        return true;
    }

    private static void moveEntity(ServerLevel level, LivingEntity entity, double x, double y, double z, float yRot) {
        double fromX = entity.getX();
        double fromY = entity.getY();
        double fromZ = entity.getZ();

        entity.setDeltaMovement(Vec3.ZERO);
        entity.setYRot(yRot);
        entity.resetFallDistance();
        entity.teleportTo(x, y, z);

        level.broadcastEntityEvent(entity, (byte) 46);
        level.sendParticles(ParticleTypes.PORTAL, fromX, fromY + 1.0D, fromZ, 32, 0.3D, 0.6D, 0.3D, 0.05D);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, x, y + 1.0D, z, 32, 0.3D, 0.6D, 0.3D, 0.05D);
        level.playSound(null, fromX, fromY, fromZ, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 0.8F);
        level.playSound(null, x, y, z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.2F);
    }
}
