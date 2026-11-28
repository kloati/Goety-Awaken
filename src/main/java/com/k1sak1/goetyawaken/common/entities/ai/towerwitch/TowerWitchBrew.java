package com.k1sak1.goetyawaken.common.entities.ai.towerwitch;

import com.Polarice3.Goety.common.effects.brew.BrewEffectInstance;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.List;

public final class TowerWitchBrew {

    public static final byte NONE = 0;
    public static final byte POISON = 1;
    public static final byte FROST = 2;
    public static final byte FIRE = 3;
    public static final byte BREW = 4;
    public static final byte CLOUD = 5;

    public final byte kind;
    public final byte giant;
    public final int color;
    public final List<MobEffectInstance> effects;
    public final List<BrewEffectInstance> brews;

    public TowerWitchBrew(byte kind, byte giant, int color, List<MobEffectInstance> effects,
            List<BrewEffectInstance> brews) {
        this.kind = kind;
        this.giant = giant;
        this.color = color;
        this.effects = List.copyOf(effects);
        this.brews = List.copyOf(brews);
    }

    public static TowerWitchBrew of(byte kind, byte giant, int color) {
        return new TowerWitchBrew(kind, giant, color, List.of(), List.of());
    }

    public boolean isAdvanced() {
        return !this.brews.isEmpty();
    }
}
