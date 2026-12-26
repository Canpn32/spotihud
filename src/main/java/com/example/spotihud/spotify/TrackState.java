package com.example.spotihud.spotify;

public class TrackState {
    public String title = "";
    public String artist = "";
    public boolean isPlaying = false;
    public long progressMs = 0L;
    public long durationMs = 0L;
    public long lastUpdateNs = System.nanoTime();

    public int dominantRgb = 0x5C1A24;
    public int accentRgb = 0xD97706;
    public int panelRgb = 0x161114;

    public float getSmoothProgress() {
        if (durationMs <= 0L) {
            return 0.0f;
        }
        long current = progressMs;
        if (isPlaying && lastUpdateNs > 0L) {
            long elapsedMs = Math.max(0L, (System.nanoTime() - lastUpdateNs) / 1_000_000L);
            current = Math.min(durationMs, progressMs + elapsedMs);
        }
        float ratio = (float) current / (float) durationMs;
        return Math.max(0.0f, Math.min(1.0f, ratio));
    }
}
