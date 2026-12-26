package com.example.spotihud.render;

import com.example.spotihud.HudTheme;
import com.example.spotihud.spotify.SpotifyController;
import com.example.spotihud.spotify.TrackState;
import com.example.spotihud.widget.HudWidget;
import com.example.spotihud.widget.WidgetManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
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

    public static boolean isMusicWidget(HudWidget w) {
        if (w == null) {
            return false;
        }
        String t = "";
        try {
            if (w.type != null) {
                t = String.valueOf(w.type).toLowerCase(Locale.ROOT);
            }
        } catch (Throwable ignored) {
        }
        if (t.isEmpty()) {
            t = String.valueOf(w.id).toLowerCase(Locale.ROOT);
        }
        return t.equals("spotify") || t.equals("music") || t.equals("muzik") || t.equals("müzik")
                || t.contains("spotify") || t.contains("music") || t.contains("muzik") || t.contains("müzik");
    }

    @Override
    public void render(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }
        // Editör ekranı açıksa çakışma olmaması için overlay'i burada atla (veya kendi ekranın çizsin)
        if (mc.screen instanceof WidgetEditorScreen) {
            return;
        }

        TrackState s = controller.getState();
        if (widgetManager != null && widgetManager.getWidgets() != null && !widgetManager.getWidgets().isEmpty()) {
            boolean renderedAnyMusic = false;
            for (HudWidget w : widgetManager.getWidgets()) {
                if (isMusicWidget(w)) {
                    w.visible = true;
                    renderSingleWidget(mc, guiGraphics, w, s, s.getSmoothProgress());
                    renderedAnyMusic = true;
                }
            }
            // Widget listesinde müzik widget'ı tanımlıysa ama görünmez/eklenmemişse varsayılan köşede göster
            if (!renderedAnyMusic) {
                renderCard(guiGraphics, mc, s, 12, 12, 240, 88, s.getSmoothProgress());
            }
        } else {
            renderCard(guiGraphics, mc, s, 12, 12, 240, 88, s.getSmoothProgress());
        }
    }

    public static void renderSingleWidget(Minecraft mc, GuiGraphics ctx, HudWidget w, TrackState s, float progress) {
        if (w == null) {
            return;
        }
        int drawW = Math.max(160, w.width);
        int drawH = Math.max(72, w.height);
        renderCard(ctx, mc, s, w.x, w.y, drawW, drawH, progress);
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

        // Ana kart gövdesi ve çerçeve
        ctx.fill(x, y, x + w, y + h, cardBg);
        ctx.renderOutline(x, y, w, h, cardBorder);

        // Sol: Kapak alanı (gerçek albüm kapağı dokusu gelene kadar renkli kutu + nota)
        int coverX = x + 12;
        int coverY = y + 10;
        int coverSize = 28;
        ctx.fill(coverX, coverY, coverX + coverSize, coverY + coverSize, coverBg);
        ctx.drawCenteredString(mc.font, "♪", coverX + coverSize / 2, coverY + 10, textMain);

        // Sağ üst: Ekolayzır çubukları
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

        // Şarkı başlığı ve sağdan sola kayan sanatçı adı
        int textX = coverX + coverSize + 10;
        int maxTextW = Math.max(48, eqX - textX - 8);
        String safeTitle = s.title != null ? s.title : "Şarkı Bekleniyor";
        String safeArtist = s.artist != null ? s.artist : "Spotify";

        ctx.drawString(mc.font, mc.font.plainSubstrByWidth(safeTitle, maxTextW), textX, y + 11, textMain, false);
        drawScrollingArtist(ctx, mc.font, safeArtist, textX, y + 23, maxTextW, textSub);

        // Kontrol simgeleri (ilerleme çubuğunun üzerinde, kart içinde)
        int ctrlY = y + h - 22;
        int centerX = x + w / 2;
        ctx.drawCenteredString(mc.font, "⏮", centerX - 38, ctrlY, textMain);
        ctx.drawCenteredString(mc.font, s.isPlaying ? "⏸" : "▶", centerX, ctrlY, textMain);
        ctx.drawCenteredString(mc.font, "⏭", centerX + 38, ctrlY, textMain);
        ctx.drawCenteredString(mc.font, "◎", x + w - 20, ctrlY, textSub);

        // İlerleme çubuğu
        int barX = x + 12;
        int barY = y + h - 10;
        int barW = w - 24;
        int barH = 4;
        ctx.fill(barX, barY, barX + barW, barY + barH, trackBg);
        float clampedProgress = Math.max(0.0f, Math.min(1.0f, progress));
        int filledW = Math.round(barW * clampedProgress);
        if (filledW > 0) {
            ctx.fill(barX, barY, barX + filledW, barY + barH, trackFill);
        }

        RenderSystem.disableBlend();
    }

    private static void drawScrollingArtist(GuiGraphics ctx, Font font, String artist, int x, int y, int maxWidth, int color) {
        int textW = font.width(artist);
        if (textW <= maxWidth) {
            ctx.drawString(font, artist, x, y, color, false);
            return;
        }
        String gap = "    •    ";
        String loopText = artist + gap;
        int loopW = font.width(loopText);
        if (loopW <= 0) {
            ctx.drawString(font, artist, x, y, color, false);
            return;
        }
        double elapsedSec = (System.nanoTime() % 1_000_000_000_000L) / 1_000_000_000.0;
        int offset = (int) ((elapsedSec * 22.0) % loopW);

        ctx.enableScissor(x, y - 1, x + maxWidth, y + font.lineHeight + 1);
        ctx.drawString(font, loopText, x - offset, y, color, false);
        ctx.drawString(font, loopText, x - offset + loopW, y, color, false);
        ctx.disableScissor();
    }
}
