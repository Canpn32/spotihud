package com.example.spotihud.widget;

public enum HudTheme {
    OBSIDIAN_GLASS("Obsidian Glass", 0x10131A, 0x2E3648, 0xF8FAFC, 0x94A3B8, 0xA855F7),
    SYNTH_NEON("Synth Neon", 0x120B1E, 0x3B1D5E, 0xFDF4FF, 0xC084FC, 0xEC4899),
    EMERALD_PULSE("Emerald Pulse", 0x0B1613, 0x1E3F35, 0xECFDF5, 0x6EE7B7, 0x10B981),
    SOLAR_AMBER("Solar Amber", 0x19120B, 0x452F18, 0xFFFBEB, 0xFCD34D, 0xF97316);

    public final String displayName;
    public final int baseBgRgb;
    public final int baseBorderRgb;
    public final int baseTitleRgb;
    public final int baseSubtitleRgb;
    public final int baseAccentRgb;

    HudTheme(String displayName, int baseBgRgb, int baseBorderRgb,
             int baseTitleRgb, int baseSubtitleRgb, int baseAccentRgb) {
        this.displayName = displayName;
        this.baseBgRgb = baseBgRgb;
        this.baseBorderRgb = baseBorderRgb;
        this.baseTitleRgb = baseTitleRgb;
        this.baseSubtitleRgb = baseSubtitleRgb;
        this.baseAccentRgb = baseAccentRgb;
    }

    public static int withAlpha(int rgb, float alpha) {
        float clamped = Math.max(0.05f, Math.min(1.0f, alpha));
        int a = Math.round(clamped * 255.0f) & 0xFF;
        return (a << 24) | (rgb & 0x00FFFFFF);
    }
}
