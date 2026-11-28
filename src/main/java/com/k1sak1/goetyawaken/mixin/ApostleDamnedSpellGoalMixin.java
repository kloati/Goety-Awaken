package com.k1sak1.goetyawaken.mixin;

import com.k1sak1.goetyawaken.common.entities.ai.apostle.ApostleSpellHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;
import java.util.function.Predicate;

@Mixin(targets = "com.Polarice3.Goety.common.entities.boss.Apostle$DamnedSpellGoal")
public class ApostleDamnedSpellGoalMixin {

    @Redirect(method = "canUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;", ordinal = 0))
    private <T extends Entity> List<T> goetyawaken$ignoreConvertedMalghasts(Level level, Class<T> entityClass,
            AABB area, Predicate<? super T> predicate) {
        List<T> found = level.getEntitiesOfClass(entityClass, area, predicate);
        found.removeIf(entity -> entity.getPersistentData()
                .getBoolean(ApostleSpellHelper.CONVERTED_MALGHAST_TAG));
        return found;
    }
}
