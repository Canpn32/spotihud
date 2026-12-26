package com.example.spotihud.render;

import com.example.spotihud.HudTheme;

public class AudioLevelState {
    private final float[] smoothedBars;
    private float masterLevel;

    public AudioLevelState(int barCount) {
        this.smoothedBars = new float[Math.max(1, barCount)];
    }

    public void update(float[] rawTargets, float dtSeconds) {
        float speed = HudTheme.clampFloat(dtSeconds * 12.0f, 0.05f, 1.0f);
        float sum = 0.0f;

        for (int i = 0; i < smoothedBars.length; i++) {
            float target = (rawTargets != null && i < rawTargets.length)
                    ? HudTheme.clampFloat(rawTargets[i], 0.0f, 1.0f)
                    : 0.0f;
            smoothedBars[i] += (target - smoothedBars[i]) * speed;
            sum += smoothedBars[i];
        }

        float avg = sum / smoothedBars.length;
        this.masterLevel += (avg - this.masterLevel) * speed;
    }

    public float[] getBars() {
        return smoothedBars;
    }

    public float getMasterLevel() {
        return masterLevel;
    }
}
