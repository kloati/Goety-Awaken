package com.k1sak1.goetyawaken.common.entities.ai.fangmaster;

import com.k1sak1.goetyawaken.common.entities.util.FangVortex;

public final class FangMasterCircles {

    public record Style(int color, float scale, float alpha, int expandTicks, int extraLifespan,
            boolean follow, float spinSpeed, boolean atTarget) {
    }

    private FangMasterCircles() {
    }

    public static Style forSpell(FangMasterSpell spell) {
        return switch (spell) {
            case FLOWER -> new Style(0xFFB347, 0.43F, 0.68F, 10, -2, false, 0.6F, true);
            case VORTEX -> new Style(0xE08440, 1.27F, 0.68F, 24, FangVortex.DEFAULT_LIFETIME, false, 2.2F, false);
            case CONVERGE -> new Style(0xFFE08A, 0.74F, 0.68F, 12, 4, false, 0.9F, true);
            default -> null;
        };
    }
}
