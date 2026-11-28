package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.curios.SingleStackItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.List;

@Mixin(SingleStackItem.class)
public class SingleStackItemMixin {

    @Inject(method = "appendHoverText", at = @At("RETURN"))
    private void goetyawaken$onAppendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> tooltip,
            TooltipFlag flagIn, CallbackInfo ci) {
        if (stack.is(ModItems.RING_OF_FORCE.get())) {
            tooltip.add(Component.translatable("info.goetyawaken.ring_of_force").withStyle(ChatFormatting.BLUE));
        }
    }
}
