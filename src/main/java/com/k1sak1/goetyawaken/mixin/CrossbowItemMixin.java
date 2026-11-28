package com.k1sak1.goetyawaken.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.k1sak1.goetyawaken.common.items.HarpCrossbowItem;
import com.k1sak1.goetyawaken.common.items.SlicerCrossbowItem;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CrossbowItem.class)
public class CrossbowItemMixin {

    @Inject(method = "getChargeDuration", at = @At("RETURN"), cancellable = true)
    private static void goetyawaken$slicerChargeTime(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (stack.getItem() instanceof SlicerCrossbowItem) {
            cir.setReturnValue((int) (cir.getReturnValue() * 0.6F));
        }
    }

    @Inject(method = "getArrow", at = @At("RETURN"), cancellable = true)
    private static void goetyawaken$slicerPierce(Level level, LivingEntity shooter, ItemStack crossbow, ItemStack ammo, CallbackInfoReturnable<AbstractArrow> cir) {
        if (crossbow.getItem() instanceof SlicerCrossbowItem) {
            AbstractArrow arrow = cir.getReturnValue();
            arrow.setPierceLevel((byte) (arrow.getPierceLevel() + 1));
        }
    }

    @Inject(method = "shootProjectile", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private static void goetyawaken$harpCrossbowFan(Level pLevel, LivingEntity pShooter, InteractionHand pHand, ItemStack pCrossbowStack, ItemStack pAmmoStack, float pSoundPitch, boolean pIsCreativeMode, float pVelocity, float pInaccuracy, float pProjectileAngle, CallbackInfo ci, @Local Projectile projectile) {
        if (!(pCrossbowStack.getItem() instanceof HarpCrossbowItem) || pShooter instanceof Player || pProjectileAngle != 0.0F) {
            return;
        }
        int multishotLevel = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.MULTISHOT, pCrossbowStack);
        int totalArrows = 5 + multishotLevel * 2;
        float[] angles = calculateHarpAngles(totalArrows);
        for (float angle : angles) {
            if (angle == 0.0F) {
                continue;
            }
            if (projectile instanceof AbstractArrow arrow) {
                AbstractArrow extra = createHarpArrow(pLevel, arrow, pShooter, pAmmoStack);
                shootHarpProjectile(extra, arrow, pShooter, angle);
                pLevel.addFreshEntity(extra);
            } else if (projectile instanceof FireworkRocketEntity) {
                FireworkRocketEntity extra = new FireworkRocketEntity(pLevel, pAmmoStack, pShooter, pShooter.getX(), pShooter.getEyeY() - 0.15D, pShooter.getZ(), true);
                shootHarpProjectile(extra, projectile, pShooter, angle);
                pLevel.addFreshEntity(extra);
            }
        }
    }

    private static float[] calculateHarpAngles(int arrowCount) {
        float[] angles = new float[arrowCount];
        if (arrowCount == 1) {
            angles[0] = 0.0F;
        } else {
            float angleStep = arrowCount > 5 ? 7.5F : 15.0F;
            int centerIndex = arrowCount / 2;
            for (int i = 0; i < arrowCount; i++) {
                angles[i] = (i - centerIndex) * angleStep;
            }
        }
        return angles;
    }

    private static AbstractArrow createHarpArrow(Level level, AbstractArrow template, LivingEntity shooter, ItemStack ammo) {
        ArrowItem arrowitem = (ArrowItem) (ammo.getItem() instanceof ArrowItem ? ammo.getItem() : Items.ARROW);
        AbstractArrow arrow = arrowitem.createArrow(level, ammo, shooter);
        arrow.setCritArrow(template.isCritArrow());
        arrow.setSoundEvent(SoundEvents.CROSSBOW_HIT);
        arrow.setShotFromCrossbow(true);
        arrow.setPierceLevel(template.getPierceLevel());
        arrow.pickup = template.pickup;
        return arrow;
    }

    private static void shootHarpProjectile(Projectile extra, Projectile main, LivingEntity shooter, float angle) {
        Vec3 motion = main.getDeltaMovement();
        Vec3 direction = motion.yRot((float) Math.toRadians(angle)).normalize();
        extra.shoot(direction.x, direction.y, direction.z, (float) motion.length(), 0.0F);
    }
}