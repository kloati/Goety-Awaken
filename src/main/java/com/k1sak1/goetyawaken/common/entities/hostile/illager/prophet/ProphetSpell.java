package com.k1sak1.goetyawaken.common.entities.hostile.illager.prophet;

public enum ProphetSpell {
    SUMMON(111, 600),
    FIRE_RAIN(57, 250),
    LIGHTNING_TRAP(57, 250),
    RIFT_EYE_WAVE(57, 250),
    BLAST_FIRE(70, 200),
    BEAM(200, 800);

    private final int durationTicks;
    private final int cooldownTicks;

    ProphetSpell(int durationTicks, int cooldownTicks) {
        this.durationTicks = durationTicks;
        this.cooldownTicks = cooldownTicks;
    }

    public int getDurationTicks() {
        return this.durationTicks;
    }

    public int getCooldownTicks() {
        return this.cooldownTicks;
    }
}
