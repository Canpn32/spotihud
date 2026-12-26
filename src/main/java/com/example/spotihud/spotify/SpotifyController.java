package com.example.spotihud.spotify;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SpotifyController {
    private static final String API_BASE = "https://api.spotify.com/v1/me/player";
    private final TrackState state = new TrackState();
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4))
            .build();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "SpotiHUD-Worker");
        t.setDaemon(true);
        return t;
    });

    private volatile String accessToken = System.getenv("SPOTIFY_ACCESS_TOKEN");

    public void startPolling() {
        scheduler.scheduleAtFixedRate(this::pollPlayerState, 0L, 2L, TimeUnit.SECONDS);
    }

    public TrackState getState() {
        return state;
    }

    public void setAccessToken(String token) {
        this.accessToken = token;
    }

    private void pollPlayerState() {
        String token = this.accessToken;
        if (token == null || token.isBlank()) {
            state.title = "Token Gerekli";
            state.artist = "SPOTIFY_ACCESS_TOKEN ayarla";
            state.isPlaying = false;
            return;
        }

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(API_BASE))
                .header("Authorization", "Bearer " + token)
                .timeout(Duration.ofSeconds(4))
                .GET()
                .build();

        http.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenAccept(res -> {
                    if (res.statusCode() == 200) {
                        parseMinimalJson(res.body());
                    } else if (res.statusCode() == 204) {
                        state.isPlaying = false;
                        state.title = "Aktif Oynatim Yok";
                        state.artist = "Spotify'da bir sarki baslat";
                    }
                })
                .exceptionally(ex -> null);
    }

    private void parseMinimalJson(String json) {
        String itemTitle = extractJsonString(json, "\"name\"");
        String artistName = extractFirstArtist(json);
        boolean playing = json.contains("\"is_playing\" : true") || json.contains("\"is_playing\":true");
        long progress = extractJsonLong(json, "\"progress_ms\"", state.progressMs);
        long duration = extractJsonLong(json, "\"duration_ms\"", state.durationMs);

        if (itemTitle != null) state.title = itemTitle;
        if (artistName != null) state.artist = artistName;
        state.isPlaying = playing;
        state.progressMs = progress;
        state.durationMs = Math.max(1L, duration);
        state.lastUpdateNs = System.nanoTime();
    }

    public CompletableFuture<Void> togglePlayPause() {
        String endpoint = state.isPlaying ? "/pause" : "/play";
        return sendPlaybackCommand(endpoint, "PUT")
                .thenRun(() -> {
                    state.isPlaying = !state.isPlaying;
                    state.lastUpdateNs = System.nanoTime();
                });
    }

    public CompletableFuture<Void> nextTrack() {
        return sendPlaybackCommand("/next", "POST").thenRun(this::pollPlayerState);
    }

    public CompletableFuture<Void> previousTrack() {
        return sendPlaybackCommand("/previous", "POST").thenRun(this::pollPlayerState);
    }

    private CompletableFuture<Void> sendPlaybackCommand(String path, String method) {
        String token = this.accessToken;
        if (token == null || token.isBlank()) return CompletableFuture.completedFuture(null);

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(API_BASE + path))
                .header("Authorization", "Bearer " + token)
                .timeout(Duration.ofSeconds(4))
                .method(method, HttpRequest.BodyPublishers.noBody())
                .build();

        return http.sendAsync(req, HttpResponse.BodyHandlers.discarding())
                .thenApply(r -> null);
    }

    private static String extractJsonString(String src, String key) {
        int idx = src.indexOf(key);
        if (idx == -1) return null;
        int colon = src.indexOf(':', idx + key.length());
        if (colon == -1) return null;
        int q1 = src.indexOf('"', colon + 1);
        if (q1 == -1) return null;
        int q2 = src.indexOf('"', q1 + 1);
        if (q2 == -1) return null;
        return src.substring(q1 + 1, q2);
    }

    private static String extractFirstArtist(String src) {
        int artistsIdx = src.indexOf("\"artists\"");
        if (artistsIdx == -1) return null;
        String sub = src.substring(artistsIdx);
        return extractJsonString(sub, "\"name\"");
    }

    private static long extractJsonLong(String src, String key, long fallback) {
        int idx = src.indexOf(key);
        if (idx == -1) return fallback;
        int colon = src.indexOf(':', idx + key.length());
        if (colon == -1) return fallback;
        int start = colon + 1;
        while (start < src.length() && !Character.isDigit(src.charAt(start))) start++;
        int end = start;
        while (end < src.length() && Character.isDigit(src.charAt(end))) end++;
        if (start >= end) return fallback;
        try {
            return Long.parseLong(src.substring(start, end));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
