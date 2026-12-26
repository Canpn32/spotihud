package com.example.spotihud;

public class HudTheme {
    public enum WidgetShape {
        RECT,
        ROUNDED,
        PILL
    }

    public enum ClockStyle {
        RING_DIGITAL,
        DIGITAL,
        ANALOG,
        COMPACT
    }

    private static final int[] MANUAL_PALETTE = {
            0x38BDF8, // Buz mavisi
            0x4ADE80, // Canlı yeşil
            0xF472B6, // Pembe
            0xFBBF24, // Altın sarısı
            0xA78BFA, // Mor
            0xFB7185, // Mercan
            0xFFFFFF  // Saf beyaz
    };

    public static float opacity = 0.85f;
    public static boolean followTrackTheme = true;
    public static int manualIndex = 0;
    public static int manualAccentRgb = MANUAL_PALETTE[0];
    public static WidgetShape widgetShape = WidgetShape.ROUNDED;
    public static ClockStyle clockStyle = ClockStyle.RING_DIGITAL;

    public static void setOpacity(float value) {
        opacity = clampFloat(value, 0.10f, 1.0f);
    }

    public static void cycleManualColor() {
        manualIndex = (manualIndex + 1) % MANUAL_PALETTE.length;
        manualAccentRgb = MANUAL_PALETTE[manualIndex];
    }

    public static void cycleShape() {
        WidgetShape[] values = WidgetShape.values();
        widgetShape = values[(widgetShape.ordinal() + 1) % values.length];
    }

    public static void cycleClockStyle() {
        ClockStyle[] values = ClockStyle.values();
        clockStyle = values[(clockStyle.ordinal() + 1) % values.length];
    }

    public static int resolveAccentRgb(int trackAccentRgb) {
        if (followTrackTheme && trackAccentRgb != 0) {
            return trackAccentRgb;
        }
        return manualAccentRgb;
    }

    public static int resolvePanelRgb(int trackPanelRgb) {
        if (followTrackTheme && trackPanelRgb != 0) {
            return trackPanelRgb;
        }
        return 0x101116;
    }

    public static int panelBackground() {
        return withAlpha(0x101116, opacity);
    }

    public static int panelBorder() {
        return withAlpha(accentColor(), Math.min(1.0f, opacity + 0.14f));
    }

    public static int primaryText() {
        return withAlpha(0xFFFFFF, Math.min(1.0f, opacity + 0.18f));
    }

    public static int secondaryText() {
        return withAlpha(0xB4B4BE, Math.min(1.0f, opacity + 0.12f));
    }

    public static int accentColor() {
        return withAlpha(manualAccentRgb, Math.min(1.0f, opacity + 0.20f));
    }

    public static int argb(int a, int r, int g, int b) {
        int ca = clamp(a, 0, 255);
        int cr = clamp(r, 0, 255);
        int cg = clamp(g, 0, 255);
        int cb = clamp(b, 0, 255);
        return (ca << 24) | (cr << 16) | (cg << 8) | cb;
    }

    public static int clamp(int value, int min, int max) {
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }

    public static float clampFloat(float value, float min, float max) {
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }

    public static int withAlpha(int rgb, float alpha) {
        float clamped = clampFloat(alpha, 0.0f, 1.0f);
        int a = Math.round(clamped * 255.0f) & 0xFF;
        return (a << 24) | (rgb & 0x00FFFFFF);
    }
}
