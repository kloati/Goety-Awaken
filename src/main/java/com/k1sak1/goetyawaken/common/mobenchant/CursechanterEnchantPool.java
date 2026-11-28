package com.k1sak1.goetyawaken.common.mobenchant;

import com.Polarice3.Goety.api.entities.IOwned;
import com.k1sak1.goetyawaken.config.AttributesConfig;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.Weight;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CursechanterEnchantPool {

    private static final Pattern ENCHANT_ENTRY_PATTERN = Pattern.compile("\\[\\s*([a-zA-Z_]+)\\s*,\\s*(\\d+)\\s*\\]");

    private static Map<MobEnchantType, Integer> cachedEnchants;
    private static List<MobEnchantType> cachedTypes;
    private static List<? extends String> cachedConfigSource;

    private static Map<MobEnchantType, Integer> getConfiguredEnchants() {
        List<? extends String> source = AttributesConfig.CursechanterEnchants.get();
        if (cachedEnchants != null && source != null && source.equals(cachedConfigSource)) {
            return cachedEnchants;
        }
        Map<MobEnchantType, Integer> result = new EnumMap<>(MobEnchantType.class);
        if (source != null) {
            for (String entry : source) {
                Matcher matcher = ENCHANT_ENTRY_PATTERN.matcher(entry);
                if (matcher.matches()) {
                    MobEnchantType type = MobEnchantType.byName(matcher.group(1));
                    if (type != null && !type.isCurse()) {
                        result.put(type, Mth.clamp(Integer.parseInt(matcher.group(2)), 0, type.getMaxLevel()));
                    }
                }
            }
        }
        List<MobEnchantType> types = new ArrayList<>();
        for (Map.Entry<MobEnchantType, Integer> entry : result.entrySet()) {
            if (entry.getValue() > 0) {
                types.add(entry.getKey());
            }
        }
        cachedEnchants = result;
        cachedTypes = types;
        cachedConfigSource = source == null ? null : new ArrayList<>(source);
        return result;
    }

    public static int getMaxLevel(MobEnchantType type) {
        return getConfiguredEnchants().getOrDefault(type, 0);
    }

    private static List<MobEnchantType> getConfiguredTypes() {
        getConfiguredEnchants();
        return cachedTypes;
    }

    public static List<MobEnchantType> getAvailableTypes(LivingEntity target) {
        List<MobEnchantType> result = new ArrayList<>();
        MobEnchantCapability cap = MobEnchantEventHandler.getCapability(target);
        for (MobEnchantType type : getConfiguredTypes()) {
            if (cap != null && cap.getMobEnchantLevel(type) > 0) {
                continue;
            }
            if (!isAllowedForTarget(target, type)) {
                continue;
            }
            result.add(type);
        }
        return result;
    }

    public static boolean canEnchant(LivingEntity target) {
        return !isLifespanLimited(target) && !getAvailableTypes(target).isEmpty() && !isMaxedOut(target);
    }

    public static boolean isLifespanLimited(LivingEntity target) {
        return target instanceof IOwned owned && owned.isLimitedLife();
    }

    public static boolean isMaxedOut(LivingEntity target) {
        MobEnchantCapability cap = MobEnchantEventHandler.getCapability(target);
        if (cap == null) {
            return false;
        }
        int count = 0;
        int totalLevel = 0;
        for (var entry : cap.getMobEnchants().entrySet()) {
            int level = entry.getValue();
            if (level > 0) {
                count++;
                totalLevel += level;
            }
        }
        return count >= AttributesConfig.CursechanterMaxEnchantsPerEntity.get()
                || totalLevel >= AttributesConfig.CursechanterMaxTotalEnchantLevels.get();
    }

    public static EnchantResult pickEnchant(LivingEntity target, RandomSource random) {
        MobEnchantCapability cap = MobEnchantEventHandler.getCapability(target);
        List<EnchantEntry> entries = new ArrayList<>();
        for (MobEnchantType type : getConfiguredTypes()) {
            int maxLevel = getMaxLevel(type);
            if (cap != null && cap.getMobEnchantLevel(type) > 0) {
                continue;
            }
            if (!isAllowedForTarget(target, type)) {
                continue;
            }
            for (int level = 1; level <= maxLevel; level++) {
                entries.add(new EnchantEntry(type, level, maxLevel - level + 1));
            }
        }
        Optional<EnchantEntry> optional = WeightedRandom.getRandomItem(random, entries);
        return optional.map(entry -> new EnchantResult(entry.type, entry.level)).orElse(null);
    }

    private static boolean isAllowedForTarget(LivingEntity target, MobEnchantType type) {
        if (type == MobEnchantType.MULTISHOT) {
            return isRangedAttacker(target);
        }
        if (type == MobEnchantType.FAST_ATTACK) {
            return !(target instanceof Player);
        }
        return true;
    }

    private static boolean isRangedAttacker(LivingEntity target) {
        return target instanceof RangedAttackMob;
    }

    private static class EnchantEntry implements WeightedEntry {
        final MobEnchantType type;
        final int level;
        private final int weight;

        EnchantEntry(MobEnchantType type, int level, int weight) {
            this.type = type;
            this.level = level;
            this.weight = weight;
        }

        @Override
        public Weight getWeight() {
            return Weight.of(this.weight);
        }
    }

    public record EnchantResult(MobEnchantType type, int level) {
    }
}
