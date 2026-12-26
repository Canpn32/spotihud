package com.example.spotihud;

public final class HudTheme {
    public static float opacity = 0.85f;
    public static boolean followTrackTheme = true;

    private HudTheme() {}

    public static void setOpacity(float value) {
        opacity = clampFloat(value, 0.10f, 1.0f);
    }

    public static int withAlpha(int rgb, float alpha) {
        int a = Math.round(clampFloat(alpha, 0.0f, 1.0f) * 255.0f);
        return ((a & 0xFF) << 24) | (rgb & 0x00FFFFFF);
    }

    public static int argb(int alpha, int red, int green, int blue) {
        return ((clamp(alpha, 0, 255) & 0xFF) << 24)
                | ((clamp(red, 0, 255) & 0xFF) << 16)
                | ((clamp(green, 0, 255) & 0xFF) << 8)
                | (clamp(blue, 0, 255) & 0xFF);
    }

    public static int panelBackground() {
        return argb(195, 16, 18, 24);
    }

    public static int panelBorder() {
        return argb(220, 46, 52, 66);
    }

    public static int accentColor() {
        return argb(255, 30, 215, 96);
    }

    public static int primaryText() {
        return argb(255, 242, 245, 250);
    }

    public static int secondaryText() {
        return argb(220, 175, 184, 200);
    }

    public static int lerpColor(int colorA, int colorB, float t) {
        float clamped = clampFloat(t, 0.0f, 1.0f);
        int aA = (colorA >>> 24) & 0xFF, aB = (colorB >>> 24) & 0xFF;
        int rA = (colorA >>> 16) & 0xFF, rB = (colorB >>> 16) & 0xFF;
        int gA = (colorA >>> 8) & 0xFF,  gB = (colorB >>> 8) & 0xFF;
        int bA = colorA & 0xFF,         bB = colorB & 0xFF;

        return argb(
                Math.round(aA + (aB - aA) * clamped),
                Math.round(rA + (rB - rA) * clamped),
                Math.round(gA + (gB - gA) * clamped),
                Math.round(bA + (bB - bA) * clamped)
        );
    }

    public static int clamp(int val, int min, int max) {
        return Math.max(min, Math.min(max, val));
    }

    public static float clampFloat(float val, float min, float max) {
        return Math.max(min, Math.min(max, val));
    }
}
