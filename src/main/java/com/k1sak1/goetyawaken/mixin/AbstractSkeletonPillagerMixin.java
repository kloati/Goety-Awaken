package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.neutral.AbstractSkeletonPillager;
import com.k1sak1.goetyawaken.api.IArmorEnhanceable;
import com.k1sak1.goetyawaken.utils.ArmorEnhancementHelper;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(AbstractSkeletonPillager.class)
public abstract class AbstractSkeletonPillagerMixin implements IArmorEnhanceable {

    @Unique
    private static final EntityDataAccessor<Boolean> DATA_ARMOR_ENHANCEMENT = SynchedEntityData.defineId(AbstractSkeletonPillager.class, EntityDataSerializers.BOOLEAN);

    @Unique
    private static final UUID ARMOR_ENHANCEMENT_MODIFIER_UUID = UUID.fromString("5638a391-967d-4007-950b-c2891e3fdfd4");

    @Inject(method = "defineSynchedData", at = @At("TAIL"), remap = true)
    private void defineArmorEnhancementData(CallbackInfo ci) {
        ((AbstractSkeletonPillager) (Object) this).getEntityData().define(DATA_ARMOR_ENHANCEMENT, false);
    }

    @Override
    @Unique
    public boolean hasArmorEnhancement() {
        return ((AbstractSkeletonPillager) (Object) this).getEntityData().get(DATA_ARMOR_ENHANCEMENT);
    }

    @Override
    @Unique
    public void setArmorEnhancement(boolean hasArmorEnhancement) {
        ArmorEnhancementHelper.setArmorEnhancement(((AbstractSkeletonPillager) (Object) this), DATA_ARMOR_ENHANCEMENT, ARMOR_ENHANCEMENT_MODIFIER_UUID, hasArmorEnhancement);
    }
}
