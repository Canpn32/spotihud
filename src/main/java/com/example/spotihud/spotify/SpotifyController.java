package com.example.spotihud.spotify;

import java.util.Locale;

public class SpotifyController {
    private static final int VK_MEDIA_NEXT_TRACK = 0xB0;
    private static final int VK_MEDIA_PREV_TRACK = 0xB1;
    private static final int VK_MEDIA_PLAY_PAUSE = 0xB3;

    private final TrackState state = new TrackState();
    private volatile boolean pollingStarted = false;

    public TrackState getState() {
        return state;
    }

    public void startPolling() {
        if (pollingStarted) {
            return;
        }
        pollingStarted = true;
        state.lastUpdateNs = System.nanoTime();
    }

    public void togglePlayPause() {
        state.isPlaying = !state.isPlaying;
        state.lastUpdateNs = System.nanoTime();
        sendWindowsMediaKey(VK_MEDIA_PLAY_PAUSE);
    }

    public void nextTrack() {
        state.positionMs = 0L;
        state.lastUpdateNs = System.nanoTime();
        state.isPlaying = true;
        sendWindowsMediaKey(VK_MEDIA_NEXT_TRACK);
    }

    public void previousTrack() {
        state.positionMs = 0L;
        state.lastUpdateNs = System.nanoTime();
        state.isPlaying = true;
        sendWindowsMediaKey(VK_MEDIA_PREV_TRACK);
    }

    private void sendWindowsMediaKey(int vkCode) {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (!os.contains("win")) {
            return;
        }
        String psScript =
                "$sig = '[DllImport(\"user32.dll\")] public static extern void keybd_event(byte bVk, byte bScan, uint dwFlags, UIntPtr dwExtraInfo);'; " +
                "$tp = Add-Type -MemberDefinition $sig -Name 'WinMediaKey' -Namespace 'SpotiHud' -PassThru; " +
                "$tp::keybd_event(" + vkCode + ", 0, 0, [UIntPtr]::Zero); " +
                "$tp::keybd_event(" + vkCode + ", 0, 2, [UIntPtr]::Zero);";

        Thread t = new Thread(() -> {
            try {
                new ProcessBuilder("powershell.exe", "-NoProfile", "-ExecutionPolicy", "Bypass", "-Command", psScript)
                        .redirectErrorStream(true)
                        .start();
            } catch (Exception ignored) {
            }
        }, "SpotiHud-MediaKey");
        t.setDaemon(true);
        t.start();
    }
}
