package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.common.items.magic.DarkWand;
import com.k1sak1.goetyawaken.common.items.magic.TransfigurationFocus;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DarkWand.class)
public class DarkWandMixin {

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void goetyawaken$clearMorphTargets(Level level, Player player, InteractionHand hand,
            CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if (!player.isCrouching() && !player.isShiftKeyDown()) {
            return;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof IWand)) {
            return;
        }
        ItemStack focus = IWand.getFocus(stack);
        if (focus.getItem() instanceof TransfigurationFocus) {
            TransfigurationFocus.clearTargets(focus, player, level);
            player.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
            cir.setReturnValue(InteractionResultHolder.sidedSuccess(stack, level.isClientSide()));
        }
    }
}
