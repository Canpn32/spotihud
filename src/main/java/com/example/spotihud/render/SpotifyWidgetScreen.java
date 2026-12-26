package com.example.spotihud.render;

import com.example.spotihud.HudTheme;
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
        int cardW = 220;
        int cardH = 88;
        int cardX = (this.width - cardW) / 2;
        int cardY = (this.height - cardH) / 2 - 14;
        int btnY = cardY + cardH + 12;

        this.addRenderableWidget(Button.builder(
                Component.literal("⏮"),
                b -> controller.previousTrack()
        ).bounds(cardX + 24, btnY, 28, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal(controller.getState().isPlaying ? "⏸" : "▶"),
                b -> {
                    controller.togglePlayPause();
                    b.setMessage(Component.literal(controller.getState().isPlaying ? "⏸" : "▶"));
                }
        ).bounds(cardX + 56, btnY, 34, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("⏭"),
                b -> controller.nextTrack()
        ).bounds(cardX + 94, btnY, 28, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Opaklık: " + Math.round(HudTheme.opacity * 100) + "%"),
                b -> {
                    float next = HudTheme.opacity - 0.10f;
                    if (next < 0.10f) {
                        next = 1.0f;
                    }
                    HudTheme.setOpacity(next);
                    b.setMessage(Component.literal("Opaklık: " + Math.round(HudTheme.opacity * 100) + "%"));
                }
        ).bounds(cardX, btnY + 24, 106, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Tema: " + (HudTheme.followTrackTheme ? "Şarkı" : "Sabit")),
                b -> {
                    HudTheme.followTrackTheme = !HudTheme.followTrackTheme;
                    b.setMessage(Component.literal("Tema: " + (HudTheme.followTrackTheme ? "Şarkı" : "Sabit")));
                }
        ).bounds(cardX + 114, btnY + 24, 106, 20).build());
    }

    @Override
    public void render(GuiGraphics ctx, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(ctx);
        int cardW = 220;
        int cardH = 88;
        int cardX = (this.width - cardW) / 2;
        int cardY = (this.height - cardH) / 2 - 14;
        SpotifyHudOverlay.renderCard(ctx, this.minecraft, controller.getState(), cardX, cardY, cardW, cardH);
        super.render(ctx, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
