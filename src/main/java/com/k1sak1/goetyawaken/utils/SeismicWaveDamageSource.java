package com.k1sak1.goetyawaken.utils;

import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.Holder;

import javax.annotation.Nullable;

public class SeismicWaveDamageSource extends DamageSource {

    private static final String[] VARIANTS = { "buried", "crushed", "swallowed" };

    public SeismicWaveDamageSource(Holder<DamageType> type, @Nullable Entity directEntity,
            @Nullable Entity causingEntity) {
        super(type, directEntity, causingEntity);
    }

    @Override
    public Component getLocalizedDeathMessage(LivingEntity victim) {
        int index = Math.abs(victim.getUUID().hashCode()) % VARIANTS.length;
        String base = "death.attack." + this.type().msgId() + "." + VARIANTS[index];
        LivingEntity killer = victim.getKillCredit();
        if (killer != null) {
            return Component.translatable(base + ".player", victim.getDisplayName(), killer.getDisplayName());
        }
        return Component.translatable(base, victim.getDisplayName());
    }
}