package com.k1sak1.goetyawaken.common.entities.ai.towerwitch;

public enum TowerWitchSpell {

    VOLLEY(200, 18.0D),
    BREW(260, 20.0D),
    SUMMON(200, 0.0D),
    DETONATE(160, 0.0D),
    DRINK(0, 0.0D);

    private final int cooldown;
    private final double maxRange;

    TowerWitchSpell(int cooldown, double maxRange) {
        this.cooldown = cooldown;
        this.maxRange = maxRange;
    }

    public int cooldown() {
        return this.cooldown;
    }

    public boolean inRange(double distance) {
        return this.maxRange <= 0.0D || distance <= this.maxRange;
    }

    public int anim() {
        return switch (this) {
            case VOLLEY -> TowerWitchCaster.ANIM_THROW;
            case BREW -> TowerWitchCaster.ANIM_THROW_GIANT;
            case DRINK -> TowerWitchCaster.ANIM_DRINK;
            case SUMMON, DETONATE -> TowerWitchCaster.ANIM_SUMMON;
        };
    }
}
