package com.k1sak1.goetyawaken.utils;

import com.k1sak1.goetyawaken.client.animation.EmergingUndeadAnimations;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

@OnlyIn(Dist.CLIENT)
public final class ModelPartResolver {

    private static final Map<EntityModel<?>, Map<String, ModelPart>> CACHE = new WeakHashMap<>();

    private ModelPartResolver() {
    }

    public static Map<String, ModelPart> resolve(EntityModel<?> model) {
        Map<String, ModelPart> cached = CACHE.get(model);
        if (cached != null) {
            return cached;
        }
        Map<String, ModelPart> index;
        try {
            index = buildIndex(model);
        } catch (Exception exception) {
            index = Collections.emptyMap();
        }
        CACHE.put(model, index);
        return index;
    }

    private static Map<String, ModelPart> buildIndex(EntityModel<?> model) {
        Set<String> names = new HashSet<>(EmergingUndeadAnimations.EMERGE.boneAnimations().keySet());
        names.remove("all");
        List<ModelPart> origins = collectOrigins(model);
        Set<ModelPart> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Map<String, ModelPart> index = new HashMap<>();
        for (ModelPart origin : origins) {
            if (origin == null || !visited.add(origin)) {
                continue;
            }
            origin.getAllParts().forEach(part -> {
                for (String name : names) {
                    if (!index.containsKey(name) && part.hasChild(name)) {
                        index.put(name, part.getChild(name));
                    }
                }
            });
        }
        return index;
    }

    private static List<ModelPart> collectOrigins(EntityModel<?> model) {
        List<ModelPart> origins = new ArrayList<>();
        if (model instanceof HierarchicalModel<?> hierarchical) {
            origins.add(hierarchical.root());
        }
        Class<?> type = model.getClass();
        while (type != null && type != Object.class) {
            for (Field field : type.getDeclaredFields()) {
                if (!ModelPart.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object value = field.get(model);
                    if (value instanceof ModelPart part) {
                        origins.add(part);
                    }
                } catch (Exception ignored) {
                }
            }
            type = type.getSuperclass();
        }
        return origins;
    }
}
