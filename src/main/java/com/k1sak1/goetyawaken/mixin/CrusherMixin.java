package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.hostile.illagers.Crusher;
import com.k1sak1.goetyawaken.api.IArmorEnhanceable;
import com.k1sak1.goetyawaken.utils.ArmorEnhancementHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(Crusher.class)
public abstract class CrusherMixin implements IArmorEnhanceable {

    @Unique
    private static final EntityDataAccessor<Boolean> DATA_ARMOR_ENHANCEMENT = SynchedEntityData.defineId(Crusher.class,
            EntityDataSerializers.BOOLEAN);

    @Unique
    private static final UUID ARMOR_ENHANCEMENT_MODIFIER_UUID = UUID.fromString("24b5ae64-f829-42e0-ad88-2dd3c95c8223");

    @Inject(method = "defineSynchedData", at = @At("TAIL"), remap = true)
    private void defineArmorEnhancementData(CallbackInfo ci) {
        ((Crusher) (Object) this).getEntityData().define(DATA_ARMOR_ENHANCEMENT, false);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"), remap = true)
    private void writeArmorEnhancementData(CompoundTag tag, CallbackInfo ci) {
        ArmorEnhancementHelper.writeToNbt(tag, this);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"), remap = true)
    private void readArmorEnhancementData(CompoundTag tag, CallbackInfo ci) {
        ArmorEnhancementHelper.readFromNbt(tag, this);
    }

    @Inject(method = "finalizeSpawn", at = @At("TAIL"), remap = true)
    private void enhanceOnSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
            SpawnGroupData spawnData, CompoundTag tag, CallbackInfoReturnable<SpawnGroupData> cir) {
        ArmorEnhancementHelper.tryEnhanceOnSpawn(((Crusher) (Object) this), difficulty);
    }

    @Override
    @Unique
    public boolean hasArmorEnhancement() {
        return ((Crusher) (Object) this).getEntityData().get(DATA_ARMOR_ENHANCEMENT);
    }

    @Override
    @Unique
    public void setArmorEnhancement(boolean hasArmorEnhancement) {
        ArmorEnhancementHelper.setArmorEnhancement(((Crusher) (Object) this), DATA_ARMOR_ENHANCEMENT,
                ARMOR_ENHANCEMENT_MODIFIER_UUID, hasArmorEnhancement);
    }
}