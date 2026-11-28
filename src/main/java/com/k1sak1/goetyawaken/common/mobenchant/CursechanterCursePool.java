package com.k1sak1.goetyawaken.common.mobenchant;

import com.k1sak1.goetyawaken.config.AttributesConfig;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class CursechanterCursePool {

    private static final Map<MobEnchantType, Integer> CURSE_CAPS = new EnumMap<>(MobEnchantType.class);

    static {
        CURSE_CAPS.put(MobEnchantType.HEAVY, 3);
        CURSE_CAPS.put(MobEnchantType.FRAGILE, 3);
        CURSE_CAPS.put(MobEnchantType.WEAK, 3);
        CURSE_CAPS.put(MobEnchantType.SLUGGISH, 3);
        CURSE_CAPS.put(MobEnchantType.VULNERABLE, 5);
        CURSE_CAPS.put(MobEnchantType.ARCANE_FRAIL, 5);
        CURSE_CAPS.put(MobEnchantType.WITHERING, 3);
        CURSE_CAPS.put(MobEnchantType.SOUL_DRAIN, 5);
        CURSE_CAPS.put(MobEnchantType.EXPOSED, 1);
        CURSE_CAPS.put(MobEnchantType.FLAMMABLE, 3);
    }

    public static int getMaxLevel(MobEnchantType type) {
        return CURSE_CAPS.getOrDefault(type, 0);
    }

    public static boolean isSupported(MobEnchantType type) {
        return CURSE_CAPS.containsKey(type);
    }

    public static boolean canCurse(LivingEntity target) {
        return !CursechanterEnchantPool.isLifespanLimited(target)
                && !isMaxedOut(target)
                && !getAvailableTypes(target).isEmpty();
    }

    public static boolean isMaxedOut(LivingEntity target) {
        MobEnchantCapability cap = MobEnchantEventHandler.getCapability(target);
        if (cap == null) {
            return false;
        }
        int count = 0;
        int totalLevel = 0;
        for (MobEnchantType type : MobEnchantType.values()) {
            if (!type.isCurse()) {
                continue;
            }
            int level = cap.getMobEnchantLevel(type);
            if (level > 0) {
                count++;
                totalLevel += level;
            }
        }
        return count >= AttributesConfig.CursechanterMaxCursesPerEntity.get()
                || totalLevel >= AttributesConfig.CursechanterMaxTotalCurseLevels.get();
    }

    public static List<MobEnchantType> getAvailableTypes(LivingEntity target) {
        List<MobEnchantType> result = new ArrayList<>();
        MobEnchantCapability cap = MobEnchantEventHandler.getCapability(target);
        for (Map.Entry<MobEnchantType, Integer> entry : CURSE_CAPS.entrySet()) {
            MobEnchantType type = entry.getKey();
            if (!isAllowedForTarget(target, type)) {
                continue;
            }
            if (cap == null) {
                result.add(type);
                continue;
            }
            int currentLevel = cap.getMobEnchantLevel(type);
            if (currentLevel >= entry.getValue()) {
                continue;
            }
            if (currentLevel > 0 && cap.getTemporaryTicks(type) <= 0) {
                continue;
            }
            result.add(type);
        }
        return result;
    }

    public static CurseResult pickCurse(LivingEntity target, RandomSource random) {
        List<MobEnchantType> available = getAvailableTypes(target);
        if (available.isEmpty()) {
            return null;
        }
        MobEnchantType type = available.get(random.nextInt(available.size()));
        MobEnchantCapability cap = MobEnchantEventHandler.getCapability(target);
        int currentLevel = cap == null ? 0 : cap.getMobEnchantLevel(type);
        int nextLevel = Math.min(currentLevel + 1, getMaxLevel(type));
        if (nextLevel <= currentLevel) {
            return null;
        }
        return new CurseResult(type, nextLevel);
    }

    private static boolean isAllowedForTarget(LivingEntity target, MobEnchantType type) {
        if (type == MobEnchantType.SOUL_DRAIN) {
            return target instanceof Player;
        }
        return true;
    }

    public record CurseResult(MobEnchantType type, int level) {
    }
}
