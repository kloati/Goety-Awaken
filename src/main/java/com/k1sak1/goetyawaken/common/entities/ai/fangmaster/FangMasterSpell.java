package com.k1sak1.goetyawaken.common.entities.ai.fangmaster;

public enum FangMasterSpell {
    NONE(0, 0, 0, 0, 0),
    RING(1, 33, 18, 160, 0),
    LINE(2, 35, 20, 120, 0),
    FLOWER(3, 32, 12, 160, 0),
    SOW(4, 33, 18, 200, 0),
    HARVEST(5, 33, 18, 200, 0),
    SWORD(6, 35, 20, 100, 0),
    VEX(7, 45, 10, 360, 0),
    SERPENT(8, 73, 58, 240, 0),
    TRIDENT(9, 35, 20, 140, 1),
    SQUARE(10, 33, 18, 160, 1),
    TRIANGLE(11, 33, 18, 180, 2),
    VORTEX(12, 32, 12, 600, 2),
    CONVERGE(13, 32, 12, 200, 2),
    SPIKES(14, 33, 18, 240, 3),
    SHADOW_FANG(15, 35, 20, 60, 0);

    public final int id;
    public final int duration;
    public final int castFrame;
    public final int cooldown;
    public final int unlock;

    FangMasterSpell(int id, int duration, int castFrame, int cooldown, int unlock) {
        this.id = id;
        this.duration = duration;
        this.castFrame = castFrame;
        this.cooldown = cooldown;
        this.unlock = unlock;
    }

    public static FangMasterSpell byId(int id) {
        for (FangMasterSpell spell : values()) {
            if (spell.id == id) {
                return spell;
            }
        }
        return NONE;
    }
}
