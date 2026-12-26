package com.example.spotihud.widget;

public class HudWidget {
    public final String id;
    public int x;
    public int y;
    public int width;
    public int height;
    public boolean visible = true;

    public HudTheme theme = HudTheme.OBSIDIAN_GLASS;
    public float opacity = 0.88f;
    public boolean followCoverColors = true;

    public Integer customBgRgb = null;
    public Integer customAccentRgb = null;
    public Integer customTitleRgb = null;
    public Integer customSubtitleRgb = null;

    private int liveDominantRgb = 0x5C1A24;
    private int liveAccentRgb = 0xD97706;
    private int livePanelRgb = 0x161114;

    public HudWidget(String id, int x, int y, int width, int height) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public void syncTrackColors(int dominantRgb, int accentRgb, int panelRgb) {
        this.liveDominantRgb = dominantRgb;
        this.liveAccentRgb = accentRgb;
        this.livePanelRgb = panelRgb;
    }

    public int getEffectiveBgColor() {
        if (customBgRgb != null) return HudTheme.withAlpha(customBgRgb, opacity);
        int rgb = followCoverColors ? livePanelRgb : theme.baseBgRgb;
        return HudTheme.withAlpha(rgb, opacity);
    }

    public int getEffectiveAccentColor() {
        if (customAccentRgb != null) return HudTheme.withAlpha(customAccentRgb, Math.min(1.0f, opacity + 0.12f));
        int rgb = followCoverColors ? liveAccentRgb : theme.baseAccentRgb;
        return HudTheme.withAlpha(rgb, Math.min(1.0f, opacity + 0.12f));
    }

    public int getEffectiveCoverTintColor() {
        int rgb = followCoverColors ? liveDominantRgb : theme.baseBgRgb;
        return HudTheme.withAlpha(rgb, Math.min(1.0f, opacity + 0.08f));
    }

    public int getBgColor() {
        return getEffectiveBgColor();
    }

    public int getBorderColor() {
        return HudTheme.withAlpha(theme.baseBorderRgb, opacity * 0.75f);
    }

    public int getTitleColor() {
        int rgb = (customTitleRgb != null) ? customTitleRgb : theme.baseTitleRgb;
        return HudTheme.withAlpha(rgb, Math.min(1.0f, opacity + 0.1f));
    }

    public int getSubtitleColor() {
        int rgb = (customSubtitleRgb != null) ? customSubtitleRgb : theme.baseSubtitleRgb;
        return HudTheme.withAlpha(rgb, opacity * 0.9f);
    }

    public int getAccentColor() {
        return getEffectiveAccentColor();
    }

    public void cycleTheme() {
        HudTheme[] values = HudTheme.values();
        theme = values[(theme.ordinal() + 1) % values.length];
    }

    public void adjustOpacity(float delta) {
        opacity = Math.max(0.15f, Math.min(1.0f, opacity + delta));
    }
}
