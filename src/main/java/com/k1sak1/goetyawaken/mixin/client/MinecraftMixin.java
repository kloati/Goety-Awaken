package com.k1sak1.goetyawaken.mixin.client;

import com.k1sak1.goetyawaken.common.items.magic.TransfigurationFocus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftMixin {

    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void goetyawaken$transfigurationGlow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || !(entity instanceof LivingEntity living)) {
            return;
        }
        ItemStack focus = TransfigurationFocus.getActiveStack(player);
        if (focus.getItem() instanceof TransfigurationFocus
                && TransfigurationFocus.getTargetsClient(player.level(), focus).contains(living)) {
            cir.setReturnValue(true);
        }
    }
}
