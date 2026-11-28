package com.k1sak1.goetyawaken.common.entities.ai.towerwitch;

public enum TowerWitchDrink {

    REGENERATION(100),
    HEAL(300),
    FIRE_RESISTANCE(40),
    WATER_BREATHING(40),
    PURIFY(40),
    SPEED(40),
    SLOW_FALLING(40),
    STRENGTH(40);

    public final int zeroTicks;

    TowerWitchDrink(int zeroTicks) {
        this.zeroTicks = zeroTicks;
    }
}
