package com.example.spotihud.spotify;

public class TrackState {
    public long positionMs = 0L;
    public long durationMs = 0L;

    public float getSmoothProgress() {
        if (durationMs <= 0L) {
            return 0.0f;
        }
        float ratio = (float) positionMs / (float) durationMs;
        if (ratio < 0.0f) {
            return 0.0f;
        }
        if (ratio > 1.0f) {
            return 1.0f;
        }
        return ratio;
    }
}
