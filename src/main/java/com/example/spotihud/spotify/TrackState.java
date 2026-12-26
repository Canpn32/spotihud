package com.example.spotihud.spotify;

public class TrackState {
    public String title = "";
    public String artist = "";
    public boolean isPlaying = false;
    public long progressMs = 0L;
    public long durationMs = 0L;
    public long lastUpdateNs = System.nanoTime();

    // Albüm/parça renk paleti (0xRRGGBB formatında)
    public int dominantRgb = 0x5C1A24;
    public int accentRgb = 0xD97706;
    public int panelRgb = 0x161114;
}
