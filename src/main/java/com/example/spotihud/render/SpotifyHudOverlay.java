package com.example.spotihud.render;

import com.example.spotihud.HudTheme;
import com.example.spotihud.spotify.SpotifyController;
import com.example.spotihud.spotify.TrackState;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class SpotifyHudOverlay {
    private final SpotifyController controller;

    public SpotifyHudOverlay(SpotifyController controller) {
        this.controller = controller;
    }

    public IGuiOverlay createOverlay() {
        return (gui, partialTick, screenWidth, screenHeight) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) {
                return;
            }
            renderCard(gui, mc, controller.getState(), 12, 12, 220, 88);
        };
    }

    public static void renderCard(GuiGraphics ctx, Minecraft mc, TrackState s, int x, int y, int w, int h) {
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

        // Ana kart gövdesi ve ince çerçeve
        ctx.fill(x, y, x + w, y + h, cardBg);
        ctx.renderOutline(x, y, w, h, cardBorder);

        // Sol: Kapak alanı (28x28)
        int coverX = x + 12;
        int coverY = y + 10;
        int coverSize = 28;
        ctx.fill(coverX, coverY, coverX + coverSize, coverY + coverSize, coverBg);
        ctx.drawCenteredString(mc.font, "♪", coverX + coverSize / 2, coverY + 10, textMain);

        // Sağ üst: Dikey ekolayzır çubukları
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

        // Başlık ve sanatçı
        int textX = coverX + coverSize + 10;
        int maxTextW = Math.max(40, eqX - textX - 6);
        String title = mc.font.plainSubstrByWidth(s.title, maxTextW);
        String artist = mc.font.plainSubstrByWidth(s.artist, maxTextW);
        ctx.drawString(mc.font, title, textX, y + 11, textMain, false);
        ctx.drawString(mc.font, artist, textX, y + 23, textSub, false);

        // İlerleme çubuğu
        int barX = x + 12;
        int barY = y + 46;
        int barW = w - 24;
        int barH = 4;
        ctx.fill(barX, barY, barX + barW, barY + barH, trackBg);
        int filledW = Math.round(barW * s.getSmoothProgress());
        if (filledW > 0) {
            ctx.fill(barX, barY, barX + filledW, barY + barH, trackFill);
        }

        // Alt kontrol simgeleri (Önceki, Oynat/Duraklat, Sonraki, Çıkış/Cihaz)
        int ctrlY = y + 62;
        int centerX = x + w / 2;
        ctx.drawCenteredString(mc.font, "⏮", centerX - 38, ctrlY, textMain);
        ctx.drawCenteredString(mc.font, s.isPlaying ? "⏸" : "▶", centerX, ctrlY, textMain);
        ctx.drawCenteredString(mc.font, "⏭", centerX + 38, ctrlY, textMain);
        ctx.drawCenteredString(mc.font, "◎", x + w - 20, ctrlY, textSub);

        RenderSystem.disableBlend();
    }
}
