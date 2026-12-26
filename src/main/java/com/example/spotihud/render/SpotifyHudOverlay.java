package com.example.spotihud.render;

import com.example.spotihud.HudTheme;
import com.example.spotihud.spotify.SpotifyController;
import com.example.spotihud.spotify.TrackState;
import com.example.spotihud.widget.HudWidget;
import com.example.spotihud.widget.WidgetManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class SpotifyHudOverlay implements IGuiOverlay {
    private final SpotifyController controller;
    private final WidgetManager widgetManager;

    public SpotifyHudOverlay(SpotifyController controller) {
        this(controller, null);
    }

    public SpotifyHudOverlay(SpotifyController controller, WidgetManager widgetManager) {
        this.controller = controller;
        this.widgetManager = widgetManager;
    }

    @Override
    public void render(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }
        TrackState s = controller.getState();
        if (widgetManager != null && widgetManager.getWidgets() != null && !widgetManager.getWidgets().isEmpty()) {
            for (HudWidget w : widgetManager.getWidgets()) {
                renderSingleWidget(mc, guiGraphics, w, s, s.getSmoothProgress());
            }
        } else {
            renderCard(guiGraphics, mc, s, 12, 12, 220, 88, s.getSmoothProgress());
        }
    }

    public static void renderSingleWidget(Minecraft mc, GuiGraphics ctx, HudWidget w, TrackState s, float progress) {
        if (w == null || !w.visible) {
            return;
        }
        renderCard(ctx, mc, s, w.x, w.y, Math.max(120, w.width), Math.max(56, w.height), progress);
    }

    public static void renderCard(GuiGraphics ctx, Minecraft mc, TrackState s, int x, int y, int w, int h) {
        renderCard(ctx, mc, s, x, y, w, h, s.getSmoothProgress());
    }

    public static void renderCard(GuiGraphics ctx, Minecraft mc, TrackState s, int x, int y, int w, int h, float progress) {
        float alpha = HudTheme.opacity;
        int panelBase = HudTheme.followTrackTheme ? s.panelRgb : 0x0B0B0E;
        int dominantBase = HudTheme.followTrackTheme ? s.dominantRgb : 0x2A2430;
        int accentBase = HudTheme.followTrackTheme ? s.accentRgb : 0xE06C9F;

        int cardBg = HudTheme.withAlpha(panelBase, alpha);
        int cardBorder = HudTheme.withAlpha(dominantBase, Math.min(1.0f, alpha + 0.10f));
        int coverBg = HudTheme.withAlpha(dominantBase, Math.min(1.0f, alpha + 0.12f));
        int trackBg = HudTheme.withAlpha(0x3A3A40, alpha * 0.85f);
        int trackFill = HudTheme.withAlpha(0xFFFFFF, Math.min(1.0f, alpha + 0.15f));
        int textMain = HudTheme.withAlpha(0xFFFFFF, Math.min(1.0f, alpha + 0.15f));
        int textSub = HudTheme.withAlpha(0xB4B4BE, Math.min(1.0f, alpha + 0.10f));

        RenderSystem.enableBlend();

        ctx.fill(x, y, x + w, y + h, cardBg);
        ctx.renderOutline(x, y, w, h, cardBorder);

        int coverX = x + 12;
        int coverY = y + 10;
        int coverSize = 28;
        ctx.fill(coverX, coverY, coverX + coverSize, coverY + coverSize, coverBg);
        ctx.drawCenteredString(mc.font, "♪", coverX + coverSize / 2, coverY + 10, textMain);

        int eqX = x + w - 34;
        int eqY = y + 14;
        int[] heights = {5, 10, 14, 8, 13, 7, 11};
        for (int i = 0; i < heights.length; i++) {
            float wave = s.isPlaying
                    ? (0.45f + 0.55f * (float) Math.abs(Math.sin(System.nanoTime() / 1.6e8 + i * 0.7)))
                    : 0.35f;
            int barH = Math.max(3, Math.round(heights[i] * wave));
            int bx = eqX + i * 3;
            int by = eqY + (7 - barH / 2);
            int barColor = HudTheme.withAlpha(i % 2 == 0 ? accentBase : dominantBase, Math.min(1.0f, alpha + 0.15f));
            ctx.fill(bx, by, bx + 2, by + barH, barColor);
        }

        int textX = coverX + coverSize + 10;
        int maxTextW = Math.max(40, eqX - textX - 6);
        String title = mc.font.plainSubstrByWidth(s.title, maxTextW);
        String artist = mc.font.plainSubstrByWidth(s.artist, maxTextW);
        ctx.drawString(mc.font, title, textX, y + 11, textMain, false);
        ctx.drawString(mc.font, artist, textX, y + 23, textSub, false);

        int barX = x + 12;
        int barY = y + 46;
        int barW = w - 24;
        int barH = 4;
        ctx.fill(barX, barY, barX + barW, barY + barH, trackBg);
        float clampedProgress = Math.max(0.0f, Math.min(1.0f, progress));
        int filledW = Math.round(barW * clampedProgress);
        if (filledW > 0) {
            ctx.fill(barX, barY, barX + filledW, barY + barH, trackFill);
        }

        int ctrlY = y + 62;
        int centerX = x + w / 2;
        ctx.drawCenteredString(mc.font, "⏮", centerX - 38, ctrlY, textMain);
        ctx.drawCenteredString(mc.font, s.isPlaying ? "⏸" : "▶", centerX, ctrlY, textMain);
        ctx.drawCenteredString(mc.font, "⏭", centerX + 38, ctrlY, textMain);
        ctx.drawCenteredString(mc.font, "◎", x + w - 20, ctrlY, textSub);

        RenderSystem.disableBlend();
    }
}
