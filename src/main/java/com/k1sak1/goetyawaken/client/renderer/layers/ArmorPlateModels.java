package com.k1sak1.goetyawaken.client.renderer.layers;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;

import java.util.HashMap;
import java.util.Map;

public final class ArmorPlateModels {

    private static final Map<ModelLayerLocation, LayerDefinition> DEFINITIONS = new HashMap<>();
    private static final Map<ModelLayerLocation, ModelPart> HOLDERS = new HashMap<>();

    private ArmorPlateModels() {
    }

    public static synchronized void register(ModelLayerLocation layer, LayerDefinition definition) {
        DEFINITIONS.put(layer, definition);
    }

    public static ModelPart root(ModelLayerLocation layer) {
        ModelPart root = HOLDERS.get(layer);
        if (root == null) {
            LayerDefinition definition = DEFINITIONS.get(layer);
            if (definition == null) {
                return null;
            }
            root = definition.bakeRoot();
            HOLDERS.put(layer, root);
        }
        return root;
    }
}