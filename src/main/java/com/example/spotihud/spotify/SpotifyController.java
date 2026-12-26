package com.example.spotihud.spotify;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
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

        Thread poller = new Thread(() -> {
            String lastTitle = "";
            while (true) {
                try {
                    String winTitle = readSpotifyWindowTitle();
                    if (winTitle != null && !winTitle.isBlank() && !winTitle.equalsIgnoreCase("Spotify")) {
                        String parsedTitle = winTitle;
                        String parsedArtist = "Spotify";

                        if (winTitle.contains(" - ")) {
                            String[] parts = winTitle.split(" - ", 2);
                            parsedTitle = parts[1].trim();
                            parsedArtist = parts[0].trim();
                        }

                        if (!parsedTitle.equals(lastTitle)) {
                            lastTitle = parsedTitle;
                            state.title = parsedTitle;
                            state.artist = parsedArtist;
                            state.positionMs = 0L;
                            state.lastUpdateNs = System.nanoTime();
                            CoverColorExtractor.applyColorsForTrack(state, state.title, state.artist);
                        }
                    }
                    Thread.sleep(1500L);
                } catch (InterruptedException ignored) {
                    break;
                } catch (Exception ignored) {
                }
            }
        }, "SpotiHud-Poller");
        poller.setDaemon(true);
        poller.start();
    }

    private String readSpotifyWindowTitle() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (!os.contains("win")) {
            return null;
        }
        try {
            String cmd = "[Console]::OutputEncoding = [System.Text.Encoding]::UTF8; " +
                    "(Get-Process Spotify -ErrorAction SilentlyContinue | " +
                    "Where-Object { $_.MainWindowTitle -ne '' } | " +
                    "Select-Object -First 1 -ExpandProperty MainWindowTitle)";
            Process p = new ProcessBuilder(
                    "powershell.exe",
                    "-NoProfile",
                    "-ExecutionPolicy",
                    "Bypass",
                    "-Command",
                    cmd
            ).start();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String line = reader.readLine();
                return line != null ? line.trim() : null;
            }
        } catch (Exception ignored) {
            return null;
        }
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
