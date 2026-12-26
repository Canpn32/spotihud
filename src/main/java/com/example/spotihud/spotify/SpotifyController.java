package com.example.spotihud.spotify;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.KeyEvent;

public class SpotifyController {
    private final TrackState state = new TrackState();
    private Robot robot;

    public SpotifyController() {
        try {
            this.robot = new Robot();
        } catch (AWTException ignored) {
            this.robot = null;
        }
    }

    public TrackState getState() {
        return state;
    }

    public void togglePlayPause() {
        state.isPlaying = !state.isPlaying;
        state.lastUpdateNs = System.nanoTime();
        pressMediaKey(KeyEvent.VK_MEDIA_PLAY_PAUSE);
    }

    public void nextTrack() {
        state.positionMs = 0L;
        state.lastUpdateNs = System.nanoTime();
        state.isPlaying = true;
        pressMediaKey(KeyEvent.VK_MEDIA_NEXT_TRACK);
    }

    public void previousTrack() {
        state.positionMs = 0L;
        state.lastUpdateNs = System.nanoTime();
        state.isPlaying = true;
        pressMediaKey(KeyEvent.VK_MEDIA_PREV_TRACK);
    }

    private void pressMediaKey(int keyCode) {
        if (robot == null) {
            return;
        }
        try {
            robot.keyPress(keyCode);
            robot.keyRelease(keyCode);
        } catch (Exception ignored) {
        }
    }
}
