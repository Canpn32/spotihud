package com.example.spotihud.spotify;

public class TrackState {
    public String title = "Spotify Bagli Degil";
    public String artist = "Calan parca yok";
    public boolean isPlaying = false;
    public long progressMs = 0;
    public long durationMs = 1;
    public long lastUpdateNs = System.nanoTime();

    public float getSmoothProgress() {
        if (durationMs <= 0) return 0f;
        long current = progressMs;
        if (isPlaying) {
            long elapsedMs = (System.nanoTime() - lastUpdateNs) / 1_000_000L;
            current += Math.max(0L, elapsedMs);
        }
        return Math.min(1f, Math.max(0f, (float) current / (float) durationMs));
    }
}
