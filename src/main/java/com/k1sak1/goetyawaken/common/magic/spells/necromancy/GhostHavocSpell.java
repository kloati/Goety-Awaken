package com.k1sak1.goetyawaken.common.magic.spells.necromancy;

import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.magic.DarkWand;
import com.Polarice3.Goety.common.magic.ChargingSpell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.EffectsUtil;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.neutral.BlastingWraith;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;

import java.util.ArrayList;
import java.util.List;

public class GhostHavocSpell extends ChargingSpell {
    private Entity cachedTarget;

    @Override
    public int defaultSoulCost() {
        return Config.GHOST_HAVOC_FOCUS_SOUL_COST.get();
    }

    @Override
    public int defaultCastUp() {
        return Config.GHOST_HAVOC_FOCUS_CAST_UP.get();
    }

    @Override
    public int defaultSpellCooldown() {
        return Config.GHOST_HAVOC_FOCUS_SPELL_COOLDOWN.get();
    }

    @Override
    public int Cooldown() {
        return 20;
    }

    @Override
    public int Cooldown(LivingEntity caster, ItemStack staff, int shots) {
        return this.rightStaff(staff) ? 15 : 20;
    }

    @Override
    public SoundEvent CastingSound(LivingEntity caster) {
        return ModSounds.WRAITH_AMBIENT.get();
    }

    @Override
    public SpellType getSpellType() {
        return SpellType.NECROMANCY;
    }

    @Override
    public int shotsNumber(LivingEntity caster, ItemStack staff) {
        return 100;
    }

    @Override
    public List<Enchantment> acceptedEnchantments() {
        List<Enchantment> list = new ArrayList<>();
        list.add(ModEnchantments.POTENCY.get());
        list.add(ModEnchantments.RADIUS.get());
        return list;
    }

    @Override
    public void startSpell(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat) {
        cachedTarget = this.getTarget(caster);
        if (cachedTarget == null) {
            this.refreshCachedTarget(worldIn, caster);
        }
    }

    @Override
    public void stopSpell(ServerLevel worldIn, LivingEntity caster, ItemStack staff, ItemStack focus, int castTime,
            SpellStat spellStat) {
        cachedTarget = null;
    }

    private void refreshCachedTarget(ServerLevel worldIn, LivingEntity caster) {
        LivingEntity lookedTarget = this.getTarget(caster);
        if (lookedTarget != null && lookedTarget.isAlive() && !MobUtil.areAllies(caster, lookedTarget)) {
            cachedTarget = lookedTarget;
            return;
        }
        if (cachedTarget != null && cachedTarget.isAlive() && !(cachedTarget instanceof Marker)) {
            return;
        }
        HitResult hitResult = this.rayTrace(worldIn, caster, 32, 3.0D);
        Vec3 aimPos;
        if (hitResult instanceof BlockHitResult blockHitResult) {
            aimPos = blockHitResult.getLocation();
        } else {
            aimPos = caster.getEyePosition().add(caster.getLookAngle().scale(32.0D));
        }
        if (cachedTarget instanceof Marker marker) {
            marker.setPos(aimPos.x, aimPos.y, aimPos.z);
        } else {
            Marker marker = new Marker(EntityType.MARKER, worldIn);
            marker.setPos(aimPos.x, aimPos.y, aimPos.z);
            worldIn.addFreshEntity(marker);
            cachedTarget = marker;
        }
    }

    @Override
    public void SpellResult(ServerLevel worldIn, LivingEntity caster, ItemStack staff, SpellStat spellStat) {
        int potency = spellStat.getPotency();
        double radius = spellStat.getRadius();
        if (WandUtil.enchantedFocus(caster)) {
            potency += WandUtil.getPotencyLevel(caster);
            radius += WandUtil.getLevels(ModEnchantments.RADIUS.get(), caster);
        }
        if (this.rightStaff(staff)) {
            potency += 2;
        }
        if (!this.isShifting(caster)) {
            this.refreshCachedTarget(worldIn, caster);
            Entity target = cachedTarget;
            if (target == null || !target.isAlive()) {
                return;
            }
            BlastingWraith wraith = new BlastingWraith(ModEntityType.BLASTING_WRAITH.get(), worldIn);
            wraith.setVariant(this.determineVariant(worldIn, caster, staff));
            wraith.setTrueOwner(caster);
            Vec3 spawnPos = this.getSpawnPosition(caster, worldIn);
            wraith.moveTo(spawnPos);
            wraith.setExplosionPower(2.0F + (float) radius);
            Vec3 targetPos = target instanceof LivingEntity living
                    ? new Vec3(living.getX(), living.getY() + living.getBbHeight() * 0.5D, living.getZ())
                    : target.position();
            Vec3 direction = targetPos.subtract(spawnPos);
            if (direction.lengthSqr() < 0.001D) {
                direction = caster.getLookAngle();
            }
            wraith.setChargeDirection(direction.normalize());
            wraith.setTracking(true);
            wraith.setTrackingTarget(target);
            wraith.finalizeSpawn(worldIn, worldIn.getCurrentDifficultyAt(caster.blockPosition()),
                    MobSpawnType.MOB_SUMMONED, null, null);
            if (potency > 0) {
                int boost = Mth.clamp(potency - 1, 0, 10);
                wraith.addEffect(new MobEffectInstance(GoetyEffects.BUFF.get(), EffectsUtil.infiniteEffect(), boost,
                        false, false));
                var damageAttr = wraith.getAttribute(Attributes.ATTACK_DAMAGE);
                if (damageAttr != null) {
                    damageAttr.setBaseValue(damageAttr.getBaseValue() + potency);
                }
                var healthAttr = wraith.getAttribute(Attributes.MAX_HEALTH);
                if (healthAttr != null) {
                    healthAttr.setBaseValue(healthAttr.getBaseValue() + potency * 2.0D);
                    wraith.setHealth(wraith.getMaxHealth());
                }
            }
            if (worldIn.addFreshEntity(wraith)) {
                this.playSound(worldIn, caster, ModSounds.WRAITH_AMBIENT.get());
            }
        }
    }

    private Vec3 getSpawnPosition(LivingEntity caster, ServerLevel worldIn) {
        float angle = worldIn.random.nextFloat() * Mth.TWO_PI;
        double dist = 2.0D + worldIn.random.nextDouble() * 2.0D;
        return caster.position().add(Math.cos(angle) * dist, 0.5D, Math.sin(angle) * dist);
    }

    private BlastingWraith.Variant determineVariant(ServerLevel worldIn, LivingEntity caster, ItemStack staff) {
        SpellType staffType = null;
        if (staff.getItem() instanceof DarkWand darkWand) {
            staffType = darkWand.getSpellType();
        }
        boolean inSwamp = worldIn.getBiome(caster.blockPosition()).is(Tags.Biomes.IS_SWAMP);
        boolean inEnd = worldIn.dimension() == Level.END
                || worldIn.getBiome(caster.blockPosition()).is(BiomeTags.IS_END);
        boolean inNether = worldIn.dimension() == Level.NETHER
                || worldIn.getBiome(caster.blockPosition()).is(BiomeTags.IS_NETHER);
        if (staffType == SpellType.WILD || inSwamp) {
            return BlastingWraith.Variant.WILD;
        }
        if (staffType == SpellType.VOID || inEnd) {
            return BlastingWraith.Variant.VOID;
        }
        if (staff.is(ModItems.NAMELESS_STAFF.get())) {
            return BlastingWraith.Variant.NAMELESS;
        }
        if ((staffType == SpellType.NETHER || inNether) && CuriosFinder.hasUnholySet(caster)) {
            return BlastingWraith.Variant.NETHER;
        }
        return BlastingWraith.Variant.NECROMANCER;
    }
}
