package com.k1sak1.goetyawaken.mixin.client;

import blusunrize.immersiveengineering.client.models.obj.callback.item.RailgunCallbacks;
import com.k1sak1.goetyawaken.client.renderer.ally.Integration.ImmersiveServantItemPerspective;
import com.k1sak1.goetyawaken.utils.annotation.RequiresModPresent;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@RequiresModPresent("immersiveengineering")
@Mixin(value = RailgunCallbacks.class, remap = false)
public class RailgunCallbacksMixin {

    @Inject(
            method = "handlePerspective(Lblusunrize/immersiveengineering/client/models/obj/callback/item/RailgunCallbacks$Key;"
                    + "Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemDisplayContext;"
                    + "Lcom/mojang/blaze3d/vertex/PoseStack;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void goetyawaken$servantItemPerspective(RailgunCallbacks.Key key, LivingEntity holder,
            ItemDisplayContext context, PoseStack poseStack, CallbackInfo callbackInfo) {
        if (ImmersiveServantItemPerspective.applyRailgun(holder, context, poseStack)) {
            callbackInfo.cancel();
        }
    }
}
