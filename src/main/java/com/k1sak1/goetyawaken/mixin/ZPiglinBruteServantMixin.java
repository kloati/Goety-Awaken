package com.k1sak1.goetyawaken.mixin;

import com.Polarice3.Goety.common.entities.neutral.ZPiglinServant;
import com.k1sak1.goetyawaken.common.entities.ai.apostle.ApostlePiglinHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.Polarice3.Goety.common.entities.neutral.ZPiglinBruteServant")
public class ZPiglinBruteServantMixin {

    @Inject(method = "finalizeSpawn", at = @At("TAIL"))
    private void applyMonolithEquipment(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType reason, SpawnGroupData spawnData, CompoundTag dataTag,
            CallbackInfoReturnable<SpawnGroupData> cir) {
        ApostlePiglinHelper.applyEquipment((ZPiglinServant) (Object) this);
    }
}
