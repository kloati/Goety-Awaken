package com.k1sak1.goetyawaken.client.renderer;

public final class DecalTint {

    private DecalTint() {
    }

    public static float[] of(int color) {
        float red = ((color >> 16) & 0xFF) / 255.0F;
        float green = ((color >> 8) & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;
        float max = Math.max(red, Math.max(green, blue));
        if (max < 0.01F) {
            return new float[] { 1.0F, 1.0F, 1.0F };
        }
        float gain = 1.0F / max;
        return new float[] { red * gain, green * gain, blue * gain };
    }
}
