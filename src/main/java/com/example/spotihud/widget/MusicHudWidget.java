package com.example.spotihud.widget;

import com.example.spotihud.render.AudioLevelState;
import com.example.spotihud.render.HudRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class MusicHudWidget {
    private int x;
    private int y;
    private final int width = 180;
    private final int height = 44;
    private boolean visible = true;

    private String trackTitle = "Parca Bekleniyor";
    private String artistName = "SpotiHUD";
    private ResourceLocation coverTexture;

    private final HudRenderer renderer = new HudRenderer();
    private final AudioLevelState audioState = new AudioLevelState(10);

    public MusicHudWidget(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void setTrack(String title, String artist, ResourceLocation coverTexture) {
        this.trackTitle = title;
        this.artistName = artist;
        this.coverTexture = coverTexture;
    }

    public void tick(float[] rawAudioBars, float dtSeconds) {
        audioState.update(rawAudioBars, dtSeconds);
    }

    public void render(GuiGraphics graphics, Font font) {
        if (!visible) return;

        renderer.drawPanel(graphics, x, y, width, height);

        int padding = 6;
        int coverSize = height - (padding * 2);
        int coverX = x + padding;
        int coverY = y + padding;
        renderer.drawCoverPlaceholder(graphics, coverX, coverY, coverSize, coverTexture);

        int textX = coverX + coverSize + 8;
        int textWidth = Math.max(20, (x + width - padding) - textX);
        renderer.drawTrackInfo(graphics, font, textX, y + padding, textWidth, trackTitle, artistName);

        int meterY = y + height - padding - 6;
        renderer.drawAudioBars(graphics, textX, meterY, textWidth, 6, audioState.getBars());
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }
}
