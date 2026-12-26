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

    public float getSmoothProgress() {
        if (durationMs <= 0L) {
            return 0.0f;
        }
        long effectivePos = positionMs;
        if (isPlaying) {
            long elapsedMs = (System.nanoTime() - lastUpdateNs) / 1_000_000L;
            if (elapsedMs > 0L) {
                effectivePos += elapsedMs;
            }
        }
        float ratio = (float) effectivePos / (float) durationMs;
        if (ratio < 0.0f) {
            return 0.0f;
        }
        if (ratio > 1.0f) {
            return 1.0f;
        }
        return ratio;
    }
}
