package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.neutral.AbstractZombieVindicator;
import com.k1sak1.goetyawaken.api.IArmorEnhanceable;
import com.k1sak1.goetyawaken.utils.ArmorEnhancementHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(AbstractZombieVindicator.class)
public abstract class AbstractZombieVindicatorMixin implements IArmorEnhanceable {

    @Unique
    private static final EntityDataAccessor<Boolean> DATA_ARMOR_ENHANCEMENT = SynchedEntityData.defineId(AbstractZombieVindicator.class, EntityDataSerializers.BOOLEAN);

    @Unique
    private static final UUID ARMOR_ENHANCEMENT_MODIFIER_UUID = UUID.fromString("91f06d17-c115-4edf-b28d-886ae06ae939");

    @Inject(method = "<init>", at = @At("TAIL"), remap = true)
    private void defineArmorEnhancementData(CallbackInfo ci) {
        ((AbstractZombieVindicator) (Object) this).getEntityData().define(DATA_ARMOR_ENHANCEMENT, false);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"), remap = true)
    private void writeArmorEnhancementData(CompoundTag tag, CallbackInfo ci) {
        ArmorEnhancementHelper.writeToNbt(tag, this);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"), remap = true)
    private void readArmorEnhancementData(CompoundTag tag, CallbackInfo ci) {
        ArmorEnhancementHelper.readFromNbt(tag, this);
    }

    @Override
    @Unique
    public boolean hasArmorEnhancement() {
        return ((AbstractZombieVindicator) (Object) this).getEntityData().get(DATA_ARMOR_ENHANCEMENT);
    }

    @Override
    @Unique
    public void setArmorEnhancement(boolean hasArmorEnhancement) {
        ArmorEnhancementHelper.setArmorEnhancement(((AbstractZombieVindicator) (Object) this), DATA_ARMOR_ENHANCEMENT, ARMOR_ENHANCEMENT_MODIFIER_UUID, hasArmorEnhancement);
    }
}