package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.spells.necromancy.BlackguardSpell;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyawaken.common.entities.ModEntityType;
import com.k1sak1.goetyawaken.common.entities.ally.undead.zombie.ZombieRoyalGuardServant;
import com.k1sak1.goetyawaken.common.world.structures.ModStructureTags;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Mixin(value = BlackguardSpell.class, remap = false)
public abstract class BlackguardSpellMixin {

    @Inject(method = "SpellResult", at = @At("HEAD"), cancellable = true, remap = false)
    private void goetyawaken$spawnRoyalGuard(ServerLevel worldIn, LivingEntity caster, ItemStack staff,
            SpellStat spellStat, CallbackInfo ci) {
        if (!goetyawaken$shouldReplace(worldIn, caster, staff)) {
            return;
        }
        ci.cancel();
        BlackguardSpell spell = (BlackguardSpell) (Object) this;
        spell.commonResult(worldIn, caster);
        int potency = spellStat.getPotency();
        int duration = spellStat.getDuration();
        if (WandUtil.enchantedFocus(caster)) {
            potency += WandUtil.getPotencyLevel(caster);
            duration += WandUtil.getLevels(ModEnchantments.DURATION.get(), caster) + 1;
        }
        if (!spell.isShifting(caster)) {
            if (staff.is(ModItems.NAMELESS_STAFF.get())) {
                Vec3 vec3 = caster.position();
                Direction direction = caster.getDirection();
                double stepX = direction.getStepX();
                double stepZ = direction.getStepZ();
                for (int i1 = -3; i1 <= 3; ++i1) {
                    ZombieRoyalGuardServant summonedentity = new ZombieRoyalGuardServant(
                            ModEntityType.ZOMBIE_ROYAL_GUARD_SERVANT.get(), worldIn);
                    summonedentity.setTrueOwner(caster);
                    Vec3 vec32 = new Vec3(((2 * stepX) + (i1 * stepZ)) + vec3.x(), vec3.y(),
                            ((2 * stepZ) + (i1 * stepX)) + vec3.z());
                    if (!worldIn.noCollision(summonedentity, summonedentity.getBoundingBox().move(vec32))) {
                        vec32 = Vec3.atCenterOf(
                                BlockFinder.SummonRadius(caster.blockPosition(), summonedentity, caster.level()));
                    }
                    summonedentity.setPos(vec32);
                    MobUtil.moveDownToGround(summonedentity);
                    summonedentity.setPersistenceRequired();
                    summonedentity.setLimitedLife(MobUtil.getSummonLifespan(worldIn) * duration);
                    spell.buffSummon(caster, summonedentity, potency);
                    summonedentity.finalizeSpawn(worldIn,
                            caster.level().getCurrentDifficultyAt(caster.blockPosition()),
                            MobSpawnType.MOB_SUMMONED, null, null);
                    summonedentity.setYHeadRot(caster.getYHeadRot());
                    summonedentity.setYRot(caster.getYRot());
                    spell.SummonSap(caster, summonedentity);
                    spell.setTarget(caster, summonedentity);
                    if (worldIn.addFreshEntity(summonedentity)) {
                        worldIn.sendParticles(ModParticleTypes.LICH.get(), summonedentity.getX(),
                                summonedentity.getY(), summonedentity.getZ(), 1, 0, 0, 0, 0.0F);
                        ServerParticleUtil.summonPowerfulUndeadParticles(worldIn, summonedentity);
                        spell.playSound(worldIn, summonedentity, ModSounds.SOUL_EXPLODE.get(),
                                0.25F + (worldIn.random.nextFloat() / 2.0F), 1.0F);
                        spell.playSound(worldIn, summonedentity, SoundEvents.ENDERMAN_TELEPORT,
                                0.25F + (worldIn.random.nextFloat() / 2.0F), 1.0F);
                    }
                    spell.summonAdvancement(caster, summonedentity);
                }
            } else {
                int i = 1;
                if (spell.rightStaff(staff)) {
                    i = 2 + caster.level().random.nextInt(6);
                }
                for (int i1 = 0; i1 < i; ++i1) {
                    ZombieRoyalGuardServant summonedentity = new ZombieRoyalGuardServant(
                            ModEntityType.ZOMBIE_ROYAL_GUARD_SERVANT.get(), worldIn);
                    summonedentity.setTrueOwner(caster);
                    summonedentity.moveTo(
                            BlockFinder.SummonRadius(caster.blockPosition(), summonedentity, worldIn), 0.0F, 0.0F);
                    MobUtil.moveDownToGround(summonedentity);
                    summonedentity.setPersistenceRequired();
                    summonedentity.setLimitedLife(MobUtil.getSummonLifespan(worldIn) * duration);
                    spell.buffSummon(caster, summonedentity, potency);
                    summonedentity.finalizeSpawn(worldIn,
                            caster.level().getCurrentDifficultyAt(caster.blockPosition()),
                            MobSpawnType.MOB_SUMMONED, null, null);
                    spell.SummonSap(caster, summonedentity);
                    spell.setTarget(caster, summonedentity);
                    if (worldIn.addFreshEntity(summonedentity)) {
                        spell.uponSummon(worldIn, caster, staff, summonedentity);
                    }
                    spell.summonAdvancement(caster, summonedentity);
                }
            }
            spell.SummonDown(caster);
            spell.playSound(worldIn, caster, ModSounds.VANGUARD_SUMMON.get());
        }
    }

    @Inject(method = "summonPredicate", at = @At("RETURN"), cancellable = true, remap = false)
    private void goetyawaken$expandSummonPredicate(CallbackInfoReturnable<Predicate<LivingEntity>> cir) {
        Predicate<LivingEntity> original = cir.getReturnValue();
        cir.setReturnValue(livingEntity -> (original != null && original.test(livingEntity))
                || livingEntity instanceof ZombieRoyalGuardServant);
    }

    @Unique
    private static boolean goetyawaken$shouldReplace(ServerLevel worldIn, LivingEntity caster, ItemStack staff) {
        if (staff.is(ModItems.OMINOUS_STAFF.get())) {
            return true;
        }
        if (BlockFinder.findStructure(worldIn, caster, BuiltinStructures.WOODLAND_MANSION)) {
            return true;
        }
        return BlockFinder.findStructure(worldIn, caster, ModStructureTags.OMINOUS_CASTLE);
    }
}
