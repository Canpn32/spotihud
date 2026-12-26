package com.example.spotihud;

public class HudTheme {
    public static float opacity = 0.85f;
    public static boolean followTrackTheme = true;

    public static void setOpacity(float value) {
        if (value < 0.10f) {
            opacity = 0.10f;
        } else if (value > 1.0f) {
            opacity = 1.0f;
        } else {
            opacity = value;
        }
    }

    public static int withAlpha(int rgb, float alpha) {
        float clamped = Math.max(0.0f, Math.min(1.0f, alpha));
        int a = Math.round(clamped * 255.0f) & 0xFF;
        return (a << 24) | (rgb & 0x00FFFFFF);
    }
}
