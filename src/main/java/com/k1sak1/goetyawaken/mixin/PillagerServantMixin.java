package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.ally.illager.PillagerServant;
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

@Mixin(PillagerServant.class)
public abstract class PillagerServantMixin implements IArmorEnhanceable {

    @Unique
    private static final EntityDataAccessor<Boolean> DATA_ARMOR_ENHANCEMENT = SynchedEntityData.defineId(PillagerServant.class, EntityDataSerializers.BOOLEAN);

    @Unique
    private static final UUID ARMOR_ENHANCEMENT_MODIFIER_UUID = UUID.fromString("dc83b6ac-c6a2-40fa-ae5d-8f1325518112");

    @Inject(method = "defineSynchedData", at = @At("TAIL"), remap = true)
    private void defineArmorEnhancementData(CallbackInfo ci) {
        ((PillagerServant) (Object) this).getEntityData().define(DATA_ARMOR_ENHANCEMENT, false);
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
        return ((PillagerServant) (Object) this).getEntityData().get(DATA_ARMOR_ENHANCEMENT);
    }

    @Override
    @Unique
    public void setArmorEnhancement(boolean hasArmorEnhancement) {
        ArmorEnhancementHelper.setArmorEnhancement(((PillagerServant) (Object) this), DATA_ARMOR_ENHANCEMENT, ARMOR_ENHANCEMENT_MODIFIER_UUID, hasArmorEnhancement);
    }
}
