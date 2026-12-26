package com.example.spotihud.render;

import com.example.spotihud.HudTheme;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class HudRenderer {
    public void drawPanel(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, HudTheme.panelBackground());
        int border = HudTheme.panelBorder();
        graphics.fill(x, y, x + width, y + 1, border);
        graphics.fill(x, y + height - 1, x + width, y + height, border);
        graphics.fill(x, y, x + 1, y + height, border);
        graphics.fill(x + width - 1, y, x + width, y + height, border);
    }

    public void drawCoverPlaceholder(GuiGraphics graphics, int x, int y, int size, ResourceLocation coverTexture) {
        if (coverTexture != null) {
            RenderSystem.setShaderTexture(0, coverTexture);
            graphics.blit(coverTexture, x, y, 0, 0, size, size, size, size);
        } else {
            graphics.fill(x, y, x + size, y + size, HudTheme.argb(220, 32, 36, 46));
        }
    }

    public void drawTrackInfo(GuiGraphics graphics, Font font, int x, int y, int maxWidth, String title, String artist) {
        String safeTitle = font.plainSubstrByWidth(title != null ? title : "", maxWidth);
        String safeArtist = font.plainSubstrByWidth(artist != null ? artist : "", maxWidth);
        graphics.drawString(font, safeTitle, x, y, HudTheme.primaryText(), true);
        graphics.drawString(font, safeArtist, x, y + font.lineHeight + 2, HudTheme.secondaryText(), false);
    }

    public void drawAudioBars(GuiGraphics graphics, int x, int y, int width, int height, float[] bars) {
        if (bars == null || bars.length == 0) return;
        int gap = 2;
        int totalGap = gap * (bars.length - 1);
        int barWidth = Math.max(1, (width - totalGap) / bars.length);
        int accent = HudTheme.accentColor();

        for (int i = 0; i < bars.length; i++) {
            int barX = x + i * (barWidth + gap);
            int activeHeight = Math.max(1, Math.round(HudTheme.clampFloat(bars[i], 0.0f, 1.0f) * height));
            int barY = y + (height - activeHeight);
            graphics.fill(barX, barY, barX + barWidth, y + height, accent);
        }
    }
}
