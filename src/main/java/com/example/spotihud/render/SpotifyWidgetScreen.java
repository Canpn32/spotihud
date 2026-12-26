package com.example.spotihud.render;

import com.example.spotihud.spotify.SpotifyController;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SpotifyWidgetScreen extends Screen {
    private final SpotifyController controller;

    public SpotifyWidgetScreen(SpotifyController controller) {
        super(Component.literal("Spotify Widget"));
        this.controller = controller;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        this.addRenderableWidget(Button.builder(Component.literal("\u25C0 Onceki"), b -> controller.previousTrack())
                .bounds(centerX - 108, centerY, 68, 20).build());

        String playLabel = controller.getState().isPlaying ? "\u275A\u275A Duraklat" : "\u25B6 Cal";
        this.addRenderableWidget(Button.builder(Component.literal(playLabel), b ->
                controller.togglePlayPause().thenRun(() -> {
                    if (this.minecraft != null) {
                        this.minecraft.execute(() -> b.setMessage(
                                Component.literal(controller.getState().isPlaying ? "\u275A\u275A Duraklat" : "\u25B6 Cal")));
                    }
                })
        ).bounds(centerX - 34, centerY, 68, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Sonraki \u25B6"), b -> controller.nextTrack())
                .bounds(centerX + 40, centerY, 68, 20).build());
    }

    @Override
    public void render(GuiGraphics ctx, int mouseX, int mouseY, float partialTick) {
        int panelW = 240;
        int panelH = 86;
        int x = (this.width - panelW) / 2;
        int y = (this.height - panelH) / 2 - 22;

        ctx.fill(x, y, x + panelW, y + panelH, 0xCC101215);
        ctx.renderOutline(x, y, panelW, panelH, 0x551DB954);

        ctx.drawCenteredString(this.font, controller.getState().title, this.width / 2, y + 12, 0xFFFFFF);
        ctx.drawCenteredString(this.font, controller.getState().artist, this.width / 2, y + 25, 0xB8B8C2);

        super.render(ctx, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
