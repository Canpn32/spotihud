package com.example.spotihud.spotify;

import java.awt.image.BufferedImage;

public final class CoverColorExtractor {
    private CoverColorExtractor() {}

    public static void applyColorsForTrack(TrackState state, String title, String artist) {
        if (state == null) return;
        String seedKey = ((title != null ? title : "") + "|" + (artist != null ? artist : "")).trim();
        if (seedKey.isEmpty() || seedKey.equals("|")) {
            state.dominantRgb = 0x2B2124;
            state.accentRgb = 0xC27838;
            state.panelRgb = 0x121012;
            return;
        }

        int hash = fnv1a32(seedKey);
        float baseHue = ((hash & 0xFFFF) / 65535.0f) * 360.0f;
        float sat = 0.62f + (((hash >>> 16) & 0xFF) / 255.0f) * 0.25f;
        float val = 0.42f + (((hash >>> 24) & 0xFF) / 255.0f) * 0.22f;

        int dom = hsbToRgb(baseHue, sat, val);
        int acc = hsbToRgb((baseHue + 28.0f) % 360.0f, Math.min(0.95f, sat + 0.10f), Math.min(0.92f, val + 0.28f));
        int pan = hsbToRgb(baseHue, Math.min(0.75f, sat * 0.70f), 0.11f);

        state.dominantRgb = dom;
        state.accentRgb = acc;
        state.panelRgb = pan;
    }

    public static int[] extractFromImage(BufferedImage image, int fallbackDom, int fallbackAcc) {
        if (image == null || image.getWidth() <= 0 || image.getHeight() <= 0) {
            return new int[]{fallbackDom, fallbackAcc};
        }

        long rSum = 0, gSum = 0, bSum = 0;
        int count = 0;
        int bestSatRgb = fallbackAcc;
        float bestScore = -1.0f;

        int stepX = Math.max(1, image.getWidth() / 32);
        int stepY = Math.max(1, image.getHeight() / 32);

        for (int y = 0; y < image.getHeight(); y += stepY) {
            for (int x = 0; x < image.getWidth(); x += stepX) {
                int argb = image.getRGB(x, y);
                int alpha = (argb >>> 24) & 0xFF;
                if (alpha < 32) continue;

                int r = (argb >>> 16) & 0xFF;
                int g = (argb >>> 8) & 0xFF;
                int b = argb & 0xFF;

                rSum += r;
                gSum += g;
                bSum += b;
                count++;

                float[] hsv = rgbToHsv(r, g, b);
                float score = hsv[1] * 0.7f + (1.0f - Math.abs(hsv[2] - 0.65f)) * 0.3f;
                if (score > bestScore && hsv[1] > 0.25f) {
                    bestScore = score;
                    bestSatRgb = (r << 16) | (g << 8) | b;
                }
            }
        }

        if (count == 0) {
            return new int[]{fallbackDom, fallbackAcc};
        }

        int avgR = (int) (rSum / count);
        int avgG = (int) (gSum / count);
        int avgB = (int) (bSum / count);
        int avgRgb = (avgR << 16) | (avgG << 8) | avgB;

        return new int[]{avgRgb, bestSatRgb};
    }

    private static int fnv1a32(String s) {
        int h = 0x811c9dc5;
        for (int i = 0; i < s.length(); i++) {
            h ^= s.charAt(i);
            h *= 0x01000193;
        }
        return h;
    }

    private static int hsbToRgb(float hueDeg, float sat, float val) {
        float h = ((hueDeg % 360.0f) + 360.0f) % 360.0f / 60.0f;
        int i = (int) Math.floor(h);
        float f = h - i;
        float p = val * (1.0f - sat);
        float q = val * (1.0f - sat * f);
        float t = val * (1.0f - sat * (1.0f - f));

        float r, g, b;
        switch (i % 6) {
            case 0 -> { r = val; g = t; b = p; }
            case 1 -> { r = q; g = val; b = p; }
            case 2 -> { r = p; g = val; b = t; }
            case 3 -> { r = p; g = q; b = val; }
            case 4 -> { r = t; g = p; b = val; }
            default -> { r = val; g = p; b = q; }
        }

        int ri = Math.max(0, Math.min(255, Math.round(r * 255.0f)));
        int gi = Math.max(0, Math.min(255, Math.round(g * 255.0f)));
        int bi = Math.max(0, Math.min(255, Math.round(b * 255.0f)));
        return (ri << 16) | (gi << 8) | bi;
    }

    private static float[] rgbToHsv(int r, int g, int b) {
        float rf = r / 255.0f;
        float gf = g / 255.0f;
        float bf = b / 255.0f;
        float max = Math.max(rf, Math.max(gf, bf));
        float min = Math.min(rf, Math.min(gf, bf));
        float delta = max - min;
        float sat = (max == 0.0f) ? 0.0f : (delta / max);
        float hue = 0.0f;
        if (delta != 0.0f) {
            if (max == rf) hue = 60.0f * (((gf - bf) / delta) % 6.0f);
            else if (max == gf) hue = 60.0f * (((bf - rf) / delta) + 2.0f);
            else hue = 60.0f * (((rf - gf) / delta) + 4.0f);
        }
        if (hue < 0.0f) hue += 360.0f;
        return new float[]{hue, sat, max};
    }
}

