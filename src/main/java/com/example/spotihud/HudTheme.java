package com.example.spotihud;

public class HudTheme {
    public enum WidgetShape {
        RECT,
        ROUNDED,
        PILL
    }

    public enum ClockStyle {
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
    public static ClockStyle clockStyle = ClockStyle.ANALOG;

    public static void setOpacity(float value) {
        if (value < 0.10f) {
            opacity = 0.10f;
        } else if (value > 1.0f) {
            opacity = 1.0f;
        } else {
            opacity = value;
        }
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

    public static int withAlpha(int rgb, float alpha) {
        float clamped = Math.max(0.0f, Math.min(1.0f, alpha));
        int a = Math.round(clamped * 255.0f) & 0xFF;
        return (a << 24) | (rgb & 0x00FFFFFF);
    }
}
