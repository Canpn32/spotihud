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
import net.minecraft.client.multiplayer.PlayerInfo;

public class StandardHudWidgets {
    private static final DateTimeFormatter HM_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter HMS_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public enum Kind {
        FPS,
        CLOCK,
        MINI,
        DAYTIME,
        PING,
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
        if (raw.contains("ping") || raw.contains("ms")) {
            return Kind.PING;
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
        int trackPanel = state != null ? state.panelRgb : 0x101116;
        int trackAccent = state != null ? state.accentRgb : 0x38BDF8;

        int panelBase = HudTheme.resolvePanelRgb(trackPanel);
        int accentBase = HudTheme.resolveAccentRgb(trackAccent);

        int bgColor = HudTheme.withAlpha(panelBase, alpha);
        int borderColor = HudTheme.withAlpha(accentBase, Math.min(1.0f, alpha + 0.14f));
        int labelColor = HudTheme.withAlpha(0xC4C9D4, Math.min(1.0f, alpha + 0.12f));
        int valueColor = HudTheme.withAlpha(0xFFFFFF, Math.min(1.0f, alpha + 0.18f));
        int accentColor = HudTheme.withAlpha(accentBase, Math.min(1.0f, alpha + 0.20f));

        RenderSystem.enableBlend();
        drawContainer(ctx, x, y, width, height, HudTheme.widgetShape, bgColor, borderColor);

        int padX = Math.max(6, width / 12);
        int textY = y + Math.max(2, (height - mc.font.lineHeight) / 2);

        switch (kind) {
            case FPS -> {
                int fps = mc.getFps();
                float ratio = Math.min(1.0f, Math.max(0.08f, fps / 144.0f));
                int meterW = Math.max(12, Math.min(28, width / 4));
                int meterH = Math.max(4, height - 10);
                int meterX = x + padX;
                int meterY = y + (height - meterH) / 2;

                ctx.fill(meterX, meterY, meterX + meterW, meterY + meterH, HudTheme.withAlpha(0x282C38, alpha));
                ctx.fill(meterX, meterY, meterX + Math.round(meterW * ratio), meterY + meterH, accentColor);

                String fpsText = fps + " FPS";
                int rightX = meterX + meterW + 6;
                String clipped = mc.font.plainSubstrByWidth(fpsText, Math.max(12, (x + width - padX) - rightX));
                ctx.drawString(mc.font, clipped, rightX, textY, valueColor, false);
            }
            case CLOCK -> renderClockWidget(mc, ctx, x, y, width, height, valueColor, labelColor, accentColor);
            case MINI -> {
                boolean playing = state != null && state.isPlaying;
                int badgeColor = playing
                        ? HudTheme.withAlpha(0x4ADE80, Math.min(1.0f, alpha + 0.20f))
                        : HudTheme.withAlpha(0xFBBF24, Math.min(1.0f, alpha + 0.20f));
                ctx.fill(x + padX, textY + 1, x + padX + 3, textY + mc.font.lineHeight - 1, badgeColor);

                String title = (state != null && state.title != null && !state.title.isBlank())
                        ? state.title
                        : "Müzik";
                String label = (playing ? "▶ " : "⏸ ") + title;
                int tx = x + padX + 7;
                String clipped = mc.font.plainSubstrByWidth(label, Math.max(14, (x + width - padX) - tx));
                ctx.drawString(mc.font, clipped, tx, textY, valueColor, false);

                if (state != null) {
                    float p = Math.max(0.0f, Math.min(1.0f, state.getSmoothProgress()));
                    int lineY = y + height - 3;
                    int lineW = Math.max(10, width - padX * 2);
                    ctx.fill(x + padX, lineY, x + padX + lineW, lineY + 1, HudTheme.withAlpha(0x3A3F4E, alpha));
                    ctx.fill(x + padX, lineY, x + padX + Math.round(lineW * p), lineY + 1, accentColor);
                }
            }
            case DAYTIME -> {
                long dayTime = (mc.level != null) ? (mc.level.getDayTime() % 24000L) : 1000L;
                long dayNum = (mc.level != null) ? (mc.level.getDayTime() / 24000L + 1L) : 1L;
                String phase = getPhaseLabel(dayTime);
                int sunColor = getPhaseColor(dayTime, alpha);

                ctx.fill(x + padX, textY + 2, x + padX + 5, textY + 7, sunColor);
                String text = "Gün " + dayNum + " · " + phase;
                int tx = x + padX + 9;
                String clipped = mc.font.plainSubstrByWidth(text, Math.max(16, (x + width - padX) - tx));
                ctx.drawString(mc.font, clipped, tx, textY, valueColor, false);
            }
            case PING -> {
                String pingLabel = resolvePingText(mc);
                int bars = resolveSignalBars(mc);

                ctx.drawString(mc.font, pingLabel, x + padX, textY, valueColor, false);

                int barW = 2;
                int gap = 2;
                int totalBarsW = 4 * barW + 3 * gap;
                int bxStart = x + width - padX - totalBarsW;
                int byBase = y + height - 5;
                for (int i = 0; i < 4; i++) {
                    int bh = 3 + i * 2;
                    int bx = bxStart + i * (barW + gap);
                    int c = (i < bars)
                            ? accentColor
                            : HudTheme.withAlpha(0x3A3F4E, alpha * 0.7f);
                    ctx.fill(bx, byBase - bh, bx + barW, byBase, c);
                }
            }
            default -> {
            }
        }

        RenderSystem.disableBlend();
    }

    private static void renderClockWidget(
            Minecraft mc,
            GuiGraphics ctx,
            int x,
            int y,
            int width,
            int height,
            int valueColor,
            int labelColor,
            int accentColor
    ) {
        LocalTime now = LocalTime.now();
        HudTheme.ClockStyle style = HudTheme.clockStyle;

        if (style == HudTheme.ClockStyle.RING_DIGITAL) {
            int radius = Math.max(10, Math.min(width, height) / 2 - 3);
            int cx = x + radius + 6;
            int cy = y + height / 2;

            int activeSegments = Math.max(1, (int) Math.round((now.getSecond() / 60.0) * 60.0));
            for (int i = 0; i < 60; i++) {
                double angle = Math.toRadians(i * 6.0 - 90.0);
                int sx = cx + (int) Math.round(Math.cos(angle) * radius);
                int sy = cy + (int) Math.round(Math.sin(angle) * radius);
                int segColor = (i < activeSegments)
                        ? accentColor
                        : HudTheme.withAlpha(0x3F4454, HudTheme.opacity * 0.65f);
                ctx.fill(sx - 1, sy - 1, sx + 1, sy + 1, segColor);
            }

            String timeStr = now.format(HM_FMT);
            int boxW = Math.max(mc.font.width(timeStr) + 8, radius * 2 - 4);
            int boxH = mc.font.lineHeight + 4;
            int boxX = cx - boxW / 2;
            int boxY = cy - boxH / 2;
            ctx.fill(boxX, boxY, boxX + boxW, boxY + boxH, HudTheme.withAlpha(0x090A0E, 0.92f));
            ctx.renderOutline(boxX, boxY, boxW, boxH, accentColor);

            int tx = boxX + (boxW - mc.font.width(timeStr)) / 2;
            int ty = boxY + (boxH - mc.font.lineHeight) / 2;
            ctx.drawString(mc.font, timeStr, tx, ty, valueColor, false);

            int infoX = cx + radius + 8;
            if (x + width - infoX > 18) {
                String secStr = String.format("%02ds", now.getSecond());
                String clipped = mc.font.plainSubstrByWidth(secStr, (x + width - 6) - infoX);
                ctx.drawString(mc.font, clipped, infoX, y + (height - mc.font.lineHeight) / 2, labelColor, false);
            }
            return;
        }

        if (style == HudTheme.ClockStyle.ANALOG) {
            int radius = Math.max(7, Math.min(height / 2 - 3, 14));
            int cx = x + radius + 7;
            int cy = y + height / 2;

            ctx.renderOutline(cx - radius, cy - radius, radius * 2, radius * 2, accentColor);
            double hourAngle = Math.toRadians(((now.getHour() % 12) + now.getMinute() / 60.0) * 30.0 - 90.0);
            double minAngle = Math.toRadians((now.getMinute() + now.getSecond() / 60.0) * 6.0 - 90.0);

            int hx = cx + (int) Math.round(Math.cos(hourAngle) * (radius * 0.52));
            int hy = cy + (int) Math.round(Math.sin(hourAngle) * (radius * 0.52));
            int mx = cx + (int) Math.round(Math.cos(minAngle) * (radius * 0.78));
            int my = cy + (int) Math.round(Math.sin(minAngle) * (radius * 0.78));

            drawPixelLine(ctx, cx, cy, hx, hy, valueColor);
            drawPixelLine(ctx, cx, cy, mx, my, accentColor);
            ctx.fill(cx - 1, cy - 1, cx + 1, cy + 1, valueColor);

            String timeStr = now.format(HM_FMT);
            int textX = cx + radius + 7;
            int maxW = Math.max(12, (x + width - 5) - textX);
            String clipped = mc.font.plainSubstrByWidth(timeStr, maxW);
            int ty = y + (height - mc.font.lineHeight) / 2;
            ctx.drawString(mc.font, clipped, textX, ty, valueColor, false);
        } else if (style == HudTheme.ClockStyle.DIGITAL) {
            String timeStr = now.format(HMS_FMT);
            String clipped = mc.font.plainSubstrByWidth(timeStr, Math.max(16, width - 12));
            int tx = x + (width - mc.font.width(clipped)) / 2;
            int ty = y + (height - mc.font.lineHeight) / 2;
            ctx.drawString(mc.font, clipped, tx, ty, accentColor, false);
        } else {
            String timeStr = now.format(HM_FMT);
            String clipped = mc.font.plainSubstrByWidth(timeStr, Math.max(16, width - 10));
            int tx = x + (width - mc.font.width(clipped)) / 2;
            int ty = y + (height - mc.font.lineHeight) / 2;
            ctx.drawString(mc.font, clipped, tx, ty, labelColor, false);
        }
    }

    private static void drawPixelLine(GuiGraphics ctx, int x0, int y0, int x1, int y1, int color) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;

        while (true) {
            ctx.fill(x0, y0, x0 + 1, y0 + 1, color);
            if (x0 == x1 && y0 == y1) {
                break;
            }
            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x0 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y0 += sy;
            }
        }
    }

    private static void drawContainer(
            GuiGraphics ctx,
            int x,
            int y,
            int width,
            int height,
            HudTheme.WidgetShape shape,
            int bgColor,
            int borderColor
    ) {
        if (shape == HudTheme.WidgetShape.PILL) {
            int inset = Math.min(3, height / 5);
            ctx.fill(x + inset, y, x + width - inset, y + height, bgColor);
            ctx.fill(x, y + inset, x + inset, y + height - inset, bgColor);
            ctx.fill(x + width - inset, y + inset, x + width, y + height - inset, bgColor);
            ctx.renderOutline(x + inset, y, width - inset * 2, height, borderColor);
        } else if (shape == HudTheme.WidgetShape.ROUNDED) {
            ctx.fill(x + 1, y, x + width - 1, y + height, bgColor);
            ctx.fill(x, y + 1, x + 1, y + height - 1, bgColor);
            ctx.fill(x + width - 1, y + 1, x + width, y + height - 1, bgColor);
            ctx.renderOutline(x + 1, y, width - 2, height, borderColor);
        } else {
            ctx.fill(x, y, x + width, y + height, bgColor);
            ctx.renderOutline(x, y, width, height, borderColor);
        }
    }

    private static String resolvePingText(Minecraft mc) {
        if (mc.isLocalServer() || mc.getCurrentServer() == null) {
            return "SP";
        }
        if (mc.player != null && mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null && info.getLatency() > 0) {
                return info.getLatency() + "ms";
            }
        }
        return "--ms";
    }

    private static int resolveSignalBars(Minecraft mc) {
        if (mc.isLocalServer() || mc.getCurrentServer() == null) {
            return 4;
        }
        if (mc.player != null && mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null && info.getLatency() > 0) {
                int ms = info.getLatency();
                if (ms < 60) return 4;
                if (ms < 120) return 3;
                if (ms < 220) return 2;
                return 1;
            }
        }
        return 2;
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

    private static int getPhaseColor(long dayTime, float alpha) {
        int rgb;
        if (dayTime < 6000L) {
            rgb = 0x38BDF8;
        } else if (dayTime < 12000L) {
            rgb = 0xFACC15;
        } else if (dayTime < 13800L) {
            rgb = 0xFB923C;
        } else {
            rgb = 0x818CF8;
        }
        return HudTheme.withAlpha(rgb, Math.min(1.0f, alpha + 0.20f));
    }
}
