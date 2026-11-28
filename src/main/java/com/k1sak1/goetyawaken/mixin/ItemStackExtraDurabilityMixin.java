package com.k1sak1.goetyawaken.mixin;

import com.k1sak1.goetyawaken.utils.ExtraDurabilityHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class ItemStackExtraDurabilityMixin {

    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int goetyawaken$absorbExtraDurabilityOnHurt(int pAmount) {
        if (pAmount <= 0) {
            return pAmount;
        }
        ItemStack stack = (ItemStack) (Object) this;
        if (ExtraDurabilityHelper.getExtra(stack) <= 0) {
            return pAmount;
        }
        if (!stack.isDamageableItem()) {
            return pAmount;
        }
        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.UNBREAKING, stack) > 0) {
            return pAmount;
        }
        int absorbed = ExtraDurabilityHelper.consumeExtra(stack, pAmount);
        return pAmount - absorbed;
    }

    @ModifyArg(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;setDamageValue(I)V"), index = 0)
    private int goetyawaken$absorbExtraDurabilityOnSetDamage(int pNewDamageValue) {
        ItemStack stack = (ItemStack) (Object) this;
        int oldDamageValue = stack.getDamageValue();
        int amount = pNewDamageValue - oldDamageValue;
        if (amount <= 0) {
            return pNewDamageValue;
        }
        int absorbed = ExtraDurabilityHelper.consumeExtra(stack, amount);
        return oldDamageValue + (amount - absorbed);
    }

    @Inject(method = "hurt", at = @At("RETURN"), cancellable = true)
    private void goetyawaken$fixHurtResult(int pAmount, RandomSource pRandom, ServerPlayer pPlayer,
            CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()) {
            return;
        }
        ItemStack stack = (ItemStack) (Object) this;
        int maxDamage = stack.getMaxDamage();
        if (maxDamage > 0 && stack.getDamageValue() < maxDamage) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "inventoryTick", at = @At("HEAD"))
    private void goetyawaken$slowSelfRepair(Level pLevel, Entity pEntity, int pSlot, boolean pSelected,
            CallbackInfo ci) {
        if (pLevel.isClientSide) {
            return;
        }
        if (pLevel.getGameTime() % 20L != 0L) {
            return;
        }
        ItemStack stack = (ItemStack) (Object) this;
        if (!stack.isDamageableItem() || !stack.isDamaged()) {
            return;
        }
        int extra = ExtraDurabilityHelper.getExtra(stack);
        if (extra <= 0) {
            return;
        }
        stack.setDamageValue(stack.getDamageValue() - 1);
        ExtraDurabilityHelper.setExtra(stack, extra - 1);
    }
}