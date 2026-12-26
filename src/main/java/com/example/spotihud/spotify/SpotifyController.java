package com.example.spotihud.spotify;

import com.sun.jna.Native;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SpotifyController {
    private final TrackState state = new TrackState();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "SpotiHUD-Worker");
        t.setDaemon(true);
        return t;
    });

    private String lastRawTitle = "";

    public void startPolling() {
        scheduler.scheduleAtFixedRate(this::pollLocalMedia, 0L, 2L, TimeUnit.SECONDS);
    }

    public TrackState getState() {
        return state;
    }

    public void setAccessToken(String token) {
        // Token gerekmez
    }

    private void pollLocalMedia() {
        try {
            String windowTitle = readActiveWindowTitle();
            if (windowTitle == null || windowTitle.isBlank()) {
                return;
            }

            String lower = windowTitle.toLowerCase();
            // Minecraft ve Forge pencerelerini medya başlığı olarak alma
            if (lower.contains("minecraft") || lower.contains("forge") || lower.contains("optifine")) {
                return;
            }

            if (windowTitle.equals(lastRawTitle)) {
                return;
            }
            lastRawTitle = windowTitle;

            String cleaned = windowTitle
                    .replace(" - Spotify", "")
                    .replace(" - YouTube Music", "")
                    .replace(" - YouTube", "")
                    .replace(" - Google Chrome", "")
                    .replace(" - Microsoft Edge", "")
                    .replace(" - Mozilla Firefox", "")
                    .replace(" - Brave", "")
                    .replace(" - Opera", "")
                    .trim();

            String[] parts = cleaned.split("\\s[-–—]\\s", 2);
            if (parts.length == 2) {
                state.title = parts[1].trim();
                state.artist = parts[0].trim();
            } else {
                state.title = cleaned;
                state.artist = "Yerel Medya";
            }

            state.isPlaying = true;
            state.lastUpdateNs = System.nanoTime();
        } catch (Throwable ignored) {
            state.isPlaying = false;
        }
    }

    private String readActiveWindowTitle() {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (!os.contains("win")) {
            return null;
        }
        HWND hwnd = User32.INSTANCE.GetForegroundWindow();
        if (hwnd == null) {
            return null;
        }
        char[] buffer = new char[512];
        int len = User32.INSTANCE.GetWindowText(hwnd, buffer, buffer.length);
        if (len <= 0) {
            return null;
        }
        return Native.toString(buffer);
    }

    public CompletableFuture<Void> togglePlayPause() {
        state.isPlaying = !state.isPlaying;
        state.lastUpdateNs = System.nanoTime();
        return CompletableFuture.completedFuture(null);
    }

    public CompletableFuture<Void> nextTrack() {
        return CompletableFuture.completedFuture(null);
    }

    public CompletableFuture<Void> previousTrack() {
        return CompletableFuture.completedFuture(null);
    }
}
