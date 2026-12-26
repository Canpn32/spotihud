package com.example.spotihud.render;

import com.example.spotihud.spotify.SpotifyController;
import com.example.spotihud.spotify.TrackState;
import com.example.spotihud.widget.HudWidget;
import com.example.spotihud.widget.WidgetManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class SpotifyHudOverlay implements IGuiOverlay {
    private static final DateTimeFormatter CLOCK_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private final SpotifyController controller;
    private final WidgetManager widgetManager;
    private float animatedProgress = 0f;

    public SpotifyHudOverlay(SpotifyController controller, WidgetManager widgetManager) {
        this.controller = controller;
        this.widgetManager = widgetManager;
    }

    @Override
    public void render(ForgeGui gui, GuiGraphics ctx, float partialTick, int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        if (mc.screen instanceof WidgetEditorScreen) return;

        TrackState s = controller.getState();
        float target = s.getSmoothProgress();
        float delta = Math.min(1f, Math.max(0.05f, partialTick * 0.25f));
        animatedProgress += (target - animatedProgress) * delta;

        for (HudWidget w : widgetManager.getWidgets()) {
            if (!w.visible) continue;
            renderSingleWidget(mc, ctx, w, s, animatedProgress);
        }
    }

    public static void renderSingleWidget(Minecraft mc, GuiGraphics ctx, HudWidget w, TrackState s, float progress) {
        int x = w.x;
        int y = w.y;
        int width = w.width;
        int height = w.height;

        ctx.fill(x, y, x + width, y + height, 0xB8121417);
        ctx.renderOutline(x, y, width, height, 0x44FFFFFF);
        ctx.fill(x, y, x + 3, y + height, w.accentColor);

        switch (w.type) {
            case SPOTIFY -> {
                String statusIcon = s.isPlaying ? "\u25B6 " : "\u275A\u275A ";
                String title = trimToWidth(mc, statusIcon + s.title, width - 14);
                String artist = trimToWidth(mc, s.artist, width - 14);

                ctx.drawString(mc.font, title, x + 8, y + 6, 0xF5FFFFFF, false);
                ctx.drawString(mc.font, artist, x + 8, y + 16, 0xB8B8C2, false);

                int barX = x + 8;
                int barY = y + height - 6;
                int barW = width - 16;
                ctx.fill(barX, barY, barX + barW, barY + 2, 0x33FFFFFF);
                int fillW = Math.round(barW * progress);
                if (fillW > 0) {
                    ctx.fill(barX, barY, barX + fillW, barY + 2, w.accentColor);
                }
            }
            case MINI_BAR -> {
                String icon = s.isPlaying ? "\u25B6 " : "\u275A\u275A ";
                String text = trimToWidth(mc, icon + s.title, width - 12);
                ctx.drawString(mc.font, text, x + 7, y + (height - 8) / 2, 0xF5FFFFFF, false);
                int fillW = Math.round((width - 4) * progress);
                if (fillW > 0) {
                    ctx.fill(x + 3, y + height - 2, x + 3 + fillW, y + height - 1, w.accentColor);
                }
            }
            case FPS -> {
                String fpsText = "FPS: " + mc.getFps();
                ctx.drawString(mc.font, fpsText, x + 8, y + (height - 8) / 2, 0xF5FFFFFF, false);
            }
            case CLOCK -> {
                String timeText = LocalTime.now().format(CLOCK_FMT);
                ctx.drawString(mc.font, timeText, x + 10, y + (height - 8) / 2, 0xF5FFFFFF, false);
            }
        }
    }

    private static String trimToWidth(Minecraft mc, String text, int maxWidth) {
        if (mc.font.width(text) <= maxWidth) return text;
        String ellipsis = "...";
        int avail = Math.max(0, maxWidth - mc.font.width(ellipsis));
        return mc.font.plainSubstrByWidth(text, avail) + ellipsis;
    }
}
