package com.example.spotihud.render;

import com.example.spotihud.HudTheme;
import com.example.spotihud.spotify.TrackState;
import com.example.spotihud.widget.HudWidget;
import com.mojang.blaze3d.systems.RenderSystem;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class StandardHudWidgets {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    public enum Kind {
        FPS,
        CLOCK,
        MINI,
        DAYTIME,
        UNKNOWN
    }

    private static String extractWidgetKey(HudWidget w) {
        if (w == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        try {
            if (w.type != null) {
                sb.append(String.valueOf(w.type)).append(" ");
            }
        } catch (Throwable ignored) {
        }
        try {
            sb.append(String.valueOf(w.id)).append(" ");
        } catch (Throwable ignored) {
        }
        return sb.toString().toLowerCase(Locale.ROOT);
    }

    public static Kind resolveKind(HudWidget w) {
        String raw = extractWidgetKey(w);
        if (raw.isEmpty()) {
            return Kind.UNKNOWN;
        }
        if (raw.contains("fps")) {
            return Kind.FPS;
        }
        if (raw.contains("clock") || raw.contains("saat") || raw.contains("time")) {
            return Kind.CLOCK;
        }
        if (raw.contains("mini")) {
            return Kind.MINI;
        }
        if (raw.contains("day") || raw.contains("gün") || raw.contains("gun")) {
            return Kind.DAYTIME;
        }
        return Kind.UNKNOWN;
    }

    public static boolean isStandardWidget(HudWidget w) {
        return resolveKind(w) != Kind.UNKNOWN;
    }

    public static void render(Minecraft mc, GuiGraphics ctx, HudWidget w, TrackState state) {
        if (w == null) {
            return;
        }
        Kind kind = resolveKind(w);
        if (kind == Kind.UNKNOWN) {
            return;
        }

        int x = w.x;
        int y = w.y;
        int width = Math.max(48, w.width);
        int height = Math.max(18, w.height);

        float alpha = HudTheme.opacity;
        int bgColor = HudTheme.withAlpha(0x101116, alpha);
        int borderColor = HudTheme.withAlpha(0x3A3D4A, Math.min(1.0f, alpha + 0.12f));
        int labelColor = HudTheme.withAlpha(0xA6ABB8, Math.min(1.0f, alpha + 0.12f));
        int valueColor = HudTheme.withAlpha(0xFFFFFF, Math.min(1.0f, alpha + 0.18f));
        int accentColor = HudTheme.withAlpha(0x4ADE80, Math.min(1.0f, alpha + 0.18f));

        RenderSystem.enableBlend();
        ctx.fill(x, y, x + width, y + height, bgColor);
        ctx.renderOutline(x, y, width, height, borderColor);

        int padX = Math.max(5, width / 14);
        int textY = y + Math.max(2, (height - mc.font.lineHeight) / 2);

        switch (kind) {
            case FPS -> {
                ctx.drawString(mc.font, "FPS", x + padX, textY, labelColor, false);
                String fpsText = String.valueOf(mc.getFps());
                int rightW = mc.font.width(fpsText);
                ctx.drawString(mc.font, fpsText, x + width - padX - rightW, textY, accentColor, false);
            }
            case CLOCK -> {
                ctx.drawString(mc.font, "SAAT", x + padX, textY, labelColor, false);
                String now = LocalTime.now().format(TIME_FMT);
                int rightW = mc.font.width(now);
                ctx.drawString(mc.font, now, x + width - padX - rightW, textY, valueColor, false);
            }
            case MINI -> {
                String icon = (state != null && state.isPlaying) ? "▶ " : "⏸ ";
                String title = (state != null && state.title != null && !state.title.isBlank())
                        ? state.title
                        : "Müzik";
                String clipped = mc.font.plainSubstrByWidth(icon + title, Math.max(16, width - padX * 2));
                ctx.drawString(mc.font, clipped, x + padX, textY, valueColor, false);
            }
            case DAYTIME -> {
                long dayTime = (mc.level != null) ? (mc.level.getDayTime() % 24000L) : 1000L;
                long dayNum = (mc.level != null) ? (mc.level.getDayTime() / 24000L + 1L) : 1L;
                String text = "G" + dayNum + " · " + getPhaseLabel(dayTime);
                String clipped = mc.font.plainSubstrByWidth(text, Math.max(16, width - padX * 2));
                ctx.drawString(mc.font, clipped, x + padX, textY, valueColor, false);
            }
            default -> {
            }
        }

        RenderSystem.disableBlend();
    }

    private static String getPhaseLabel(long dayTime) {
        if (dayTime < 6000L) {
            return "Sabah";
        }
        if (dayTime < 12000L) {
            return "Öğle";
        }
        if (dayTime < 13800L) {
            return "Akşam";
        }
        return "Gece";
    }
}
