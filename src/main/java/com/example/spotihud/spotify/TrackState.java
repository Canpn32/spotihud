package com.example.spotihud.spotify;

public class TrackState {
    public String title = "Şarkı Bekleniyor";
    public String artist = "Spotify";
    public boolean isPlaying = false;
    public long positionMs = 0L;
    public long durationMs = 0L;
    public long lastUpdateNs = System.nanoTime();

    public int dominantRgb = 0x2B2124;
    public int accentRgb = 0xC27838;
    public int panelRgb = 0x121012;

    public long getEffectivePositionMs() {
        long effectivePos = Math.max(0L, positionMs);
        if (isPlaying) {
            long elapsedMs = Math.max(0L, (System.nanoTime() - lastUpdateNs) / 1_000_000L);
            effectivePos += elapsedMs;
        }
        if (durationMs > 0L && effectivePos > durationMs) {
            return durationMs;
        }
        return effectivePos;
    }

    public float getSmoothProgress() {
        if (durationMs <= 0L) {
            return 0.0f;
        }
        float ratio = (float) getEffectivePositionMs() / (float) durationMs;
        if (ratio < 0.0f) {
            return 0.0f;
        }
        if (ratio > 1.0f) {
            return 1.0f;
        }
        return ratio;
    }

    public String getFormattedTime() {
        if (durationMs <= 0L) {
            return "";
        }
        return formatMs(getEffectivePositionMs()) + " / " + formatMs(durationMs);
    }

    private static String formatMs(long ms) {
        long totalSeconds = Math.max(0L, ms / 1000L);
        long minutes = totalSeconds / 60L;
        long seconds = totalSeconds % 60L;
        return String.format("%d:%02d", minutes, seconds);
    }
}
