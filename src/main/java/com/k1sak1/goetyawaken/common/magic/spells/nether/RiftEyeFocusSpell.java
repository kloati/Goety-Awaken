package com.k1sak1.goetyawaken.common.magic.spells.nether;

import java.util.ArrayList;
import java.util.List;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.magic.EverChargeSpell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.utils.SEHelper;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet.RiftEye;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.Vec3;

public class RiftEyeFocusSpell extends EverChargeSpell {

    @Override
    public int defaultSoulCost() {
        return Config.RIFT_EYE_FOCUS_SOUL_COST.get();
    }

    @Override
    public int defaultCastUp() {
        return Config.RIFT_EYE_FOCUS_CAST_DURATION.get();
    }

    @Override
    public int defaultSpellCooldown() {
        return Config.RIFT_EYE_FOCUS_COOLDOWN.get();
    }

    @Override
    public boolean hasCustomCooldown(LivingEntity caster, ItemStack staff, ItemStack focus, int cooldown) {
        return true;
    }

    @Override
    public int shotsNumber(LivingEntity caster, ItemStack staff) {
        return 0;
    }

    @Override
    public SoundEvent CastingSound(LivingEntity caster) {
        return com.Polarice3.Goety.init.ModSounds.WALL_SPAWN.get();
    }

    @Override
    public SpellType getSpellType() {
        return SpellType.NETHER;
    }

    @Override
    public List<Enchantment> acceptedEnchantments() {
        List<Enchantment> list = new ArrayList<>();
        list.add(ModEnchantments.POTENCY.get());
        list.add(ModEnchantments.BURNING.get());
        return list;
    }

    @Override
    public void startSpell(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat) {
        if (!(caster instanceof Player player)) {
            return;
        }
        staff.getOrCreateTag().putInt(IWand.SECONDS, 0);
        RiftEye existing = findEye(worldIn, caster);
        if (existing != null) {
            ItemStack oldFocus = IWand.getFocus(staff);
            if (existing.hasEnteredBeam() && !oldFocus.isEmpty()) {
                SEHelper.addCooldown(player, oldFocus.getItem(), this.spellCooldown(caster));
            }
            existing.discard();
        }
        float beamDamage = (float) Config.riftEyeFocusBeamBaseDamage
                + WandUtil.getPotencyLevel(caster) * (float) Config.riftEyeFocusBeamPotencyDamage;
        int burning = WandUtil.getLevels(ModEnchantments.BURNING.get(), caster);
        RiftEye eye = new RiftEye(ModEntityType.RIFT_EYE.get(), worldIn);
        eye.setFocusMode(this.castUp(caster, staff), beamDamage, burning);
        eye.setOwner(caster);
        ItemStack focus = IWand.getFocus(staff);
        if (!focus.isEmpty()) {
            eye.setCooldownOnEnd(focus.getItem(), this.spellCooldown(caster));
        }
        Vec3 look = caster.getViewVector(1.0F);
        Vec3 pos = caster.getEyePosition().add(look.scale(RiftEye.FOCUS_EYE_FORWARD)).add(0.0D,
                RiftEye.FOCUS_EYE_VERTICAL, 0.0D);
        eye.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        eye.setFacingDir(look);
        worldIn.addFreshEntity(eye);
    }

    @Override
    public void stopSpell(ServerLevel worldIn, LivingEntity caster, ItemStack staff, ItemStack focus, int castTime,
            SpellStat spellStat) {
        RiftEye eye = findEye(worldIn, caster);
        if (eye == null) {
            return;
        }
        if (castTime < this.castUp(caster, staff)) {
            eye.discard();
            return;
        }
        eye.requestClose();
        if (!eye.hasAppliedCooldown() && caster instanceof Player player && !focus.isEmpty()) {
            SEHelper.addCooldown(player, focus.getItem(), this.spellCooldown(caster));
        }
    }

    private static RiftEye findEye(ServerLevel level, LivingEntity caster) {
        return level.getEntitiesOfClass(RiftEye.class, caster.getBoundingBox().inflate(8.0D),
                eye -> eye.isFocusMode() && eye.getOwnerEntity() == caster).stream().findFirst().orElse(null);
    }
}
