package com.k1sak1.goetyawaken.utils;

import com.Polarice3.Goety.api.magic.SpellType;

public enum SeismicElement {
    NONE("", 0xFFE899),
    STORM("storm", 0xC8BDFD),
    WIND("wind", 0xD4F4C0),
    NETHER("nether", 0xFFB97A),
    FROST("ice", 0x9FE4FF),
    ABYSS("abyss", 0xC5EDFF),
    NECRO("necro", 0xDAC5E8),
    WILD("wild", 0xE1FFAE),
    VOID("void", 0xB79BE8),
    ILL("ominous", 0xFBB0AB);

    private static final SeismicElement[] BY_ID = values();

    private final String suffix;
    private final int color;

    SeismicElement(String suffix, int color) {
        this.suffix = suffix;
        this.color = color;
    }

    public String getSuffix() {
        return this.suffix;
    }

    public int getColor() {
        return this.color;
    }

    public float red() {
        return (this.color >> 16 & 0xFF) / 255.0F;
    }

    public float green() {
        return (this.color >> 8 & 0xFF) / 255.0F;
    }

    public float blue() {
        return (this.color & 0xFF) / 255.0F;
    }

    public static SeismicElement byId(int id) {
        if (id < 0 || id >= BY_ID.length) {
            return NONE;
        }
        return BY_ID[id];
    }

    public static SeismicElement fromSpellType(SpellType spellType) {
        if (spellType == null) {
            return NONE;
        }
        return switch (spellType) {
            case STORM -> STORM;
            case WIND -> WIND;
            case NETHER -> NETHER;
            case FROST -> FROST;
            case ABYSS -> ABYSS;
            case NECROMANCY -> NECRO;
            case WILD -> WILD;
            case VOID -> VOID;
            case ILL -> ILL;
            default -> NONE;
        };
    }
}
