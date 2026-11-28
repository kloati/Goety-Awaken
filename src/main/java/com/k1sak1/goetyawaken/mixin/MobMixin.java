package com.k1sak1.goetyawaken.mixin;

import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.api.IArmorEnhanceable;
import com.k1sak1.goetyawaken.common.items.CatacombsReliquaryItem;
import com.k1sak1.goetyawaken.utils.ArmorEnhancementHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class MobMixin {

    @Inject(method = "canHoldItem", at = @At("HEAD"), cancellable = true, remap = true)
    private void blockEnhancedArmorPickup(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (blockArmorEquip((Mob) (Object) this, stack)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "setItemSlot", at = @At("HEAD"), cancellable = true, remap = true)
    private void blockEnhancedArmorEquip(EquipmentSlot slot, ItemStack stack, CallbackInfo ci) {
        if (slot.getType() == EquipmentSlot.Type.ARMOR && blockArmorEquip((Mob) (Object) this, stack)) {
            ci.cancel();
        }
    }

    @Inject(method = "isSunBurnTick", at = @At("HEAD"), cancellable = true, remap = true)
    private void checkSunBurnImmunity(CallbackInfoReturnable<Boolean> cir) {
        Mob self = (Mob) (Object) this;
        if (CatacombsReliquaryItem.isFireImmune(self)) {
            cir.setReturnValue(false);
            return;
        }
        if (Config.enableArmorEnhancement && self instanceof IArmorEnhanceable enhanced
                && enhanced.hasArmorEnhancement()) {
            cir.setReturnValue(false);
        }
    }

    private static boolean blockArmorEquip(Mob mob, ItemStack stack) {
        if (!Config.enableArmorEnhancement || stack.isEmpty() || !(mob instanceof IArmorEnhanceable enhanced)) {
            return false;
        }
        if (ArmorEnhancementHelper.isBanner(stack)) {
            return false;
        }
        EquipmentSlot slot = Mob.getEquipmentSlotForItem(stack);
        return slot.getType() == EquipmentSlot.Type.ARMOR && enhanced.hasArmorEnhancement();
    }
}
