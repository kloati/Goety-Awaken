package com.k1sak1.goetyawaken.common.entities.ai.aura;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public record AuraEffect(MobEffect effect, int duration, int amplifier, boolean ambient, boolean visible) {

    public MobEffectInstance createInstance() {
        return new MobEffectInstance(this.effect, this.duration, this.amplifier, this.ambient, this.visible);
    }
}
