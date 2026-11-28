package com.k1sak1.goetyawaken.common.entities.ally.Integration;

import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.entities.ally.Doppelganger;
import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant;
import com.Polarice3.Goety.init.ModTags;
import com.k1sak1.goetyawaken.Config;
import com.k1sak1.goetyawaken.common.entities.ally.illager.VizierCloneServant;
import com.k1sak1.goetyawaken.common.entities.ally.undead.zombie.JITBZombieServant;
import com.k1sak1.goetyawaken.common.entities.neutral.AbstractCreeperServant;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ImitatorServantMorphCache {

    private static volatile List<EntityType<?>> cachedTargets;

    private static final Set<Class<?>> EXCLUDED_TYPES = Set.of(
            AbstractCreeperServant.class, VizierCloneServant.class, Doppelganger.class, JITBZombieServant.class);

    private ImitatorServantMorphCache() {
    }

    public static void invalidate() {
        cachedTargets = null;
    }

    public static List<EntityType<?>> getValidTargets(Level level) {
        List<EntityType<?>> targets = cachedTargets;
        if (targets == null) {
            targets = build(level);
            cachedTargets = targets;
        }
        return targets;
    }

    private static List<EntityType<?>> build(Level level) {
        Config.ImitatorServantMorph mode = Config.imitatorServantMorphMode;
        if (mode == null) {
            mode = Config.ImitatorServantMorph.ILLAGER;
        }
        Set<String> custom = toStringSet(Config.imitatorServantCustomEntities);
        Set<String> additional = toStringSet(Config.imitatorServantAdditionalEntities);
        Set<String> excluded = toStringSet(Config.imitatorServantExcludedEntities);
        List<EntityType<?>> targets = new ArrayList<>();
        for (EntityType<?> type : ForgeRegistries.ENTITY_TYPES.getValues()) {
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(type);
            if (id == null || excluded.contains(id.toString())) {
                continue;
            }
            Entity entity;
            try {
                entity = type.create(level);
            } catch (RuntimeException e) {
                continue;
            }
            if (!(entity instanceof Summoned summoned)) {
                continue;
            }
            if (summoned instanceof Enemy || summoned.isHostile()
                    || EXCLUDED_TYPES.stream().anyMatch(clazz -> clazz.isInstance(summoned))) {
                continue;
            }
            boolean allowed;
            switch (mode) {
                case ILLAGER -> allowed = summoned instanceof AbstractIllagerServant;
                case RAIDER -> allowed = summoned instanceof RaiderServant;
                case BOSS -> allowed = type.is(ModTags.EntityTypes.POWERFUL_SERVANTS);
                case ILLAGER_BOSS ->
                    allowed = summoned instanceof AbstractIllagerServant
                            && type.is(ModTags.EntityTypes.POWERFUL_SERVANTS);
                case RAIDER_BOSS ->
                    allowed = summoned instanceof RaiderServant
                            && type.is(ModTags.EntityTypes.POWERFUL_SERVANTS);
                case ALL -> allowed = true;
                case CUSTOM -> allowed = custom.contains(id.toString());
                default -> allowed = false;
            }
            if (allowed || additional.contains(id.toString())) {
                targets.add(type);
            }
        }
        return targets;
    }

    private static Set<String> toStringSet(List<? extends String> source) {
        if (source == null || source.isEmpty()) {
            return Collections.emptySet();
        }
        return new HashSet<>(source);
    }
}
