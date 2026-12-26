package com.example.spotihud.render;

import com.example.spotihud.HudTheme;
import com.example.spotihud.spotify.SpotifyController;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SpotifyWidgetScreen extends Screen {
    private final SpotifyController controller;

    private int cardX;
    private int cardY;
    private final int cardW = 240;
    private final int cardH = 88;
    private Button playPauseButton;

    public SpotifyWidgetScreen(SpotifyController controller) {
        super(Component.literal("Spotify Widget"));
        this.controller = controller;
    }

    private void refreshPlayLabel() {
        if (playPauseButton != null) {
            playPauseButton.setMessage(Component.literal(controller.getState().isPlaying ? "⏸" : "▶"));
        }
    }

    @Override
    protected void init() {
        this.cardX = (this.width - this.cardW) / 2;
        this.cardY = (this.height - this.cardH) / 2 - 14;
        int btnY = this.cardY + this.cardH + 10;

        this.addRenderableWidget(Button.builder(
                Component.literal("⏮"),
                b -> {
                    controller.previousTrack();
                    refreshPlayLabel();
                }
        ).bounds(this.cardX + 34, btnY, 28, 20).build());

        this.playPauseButton = this.addRenderableWidget(Button.builder(
                Component.literal(controller.getState().isPlaying ? "⏸" : "▶"),
                b -> {
                    controller.togglePlayPause();
                    refreshPlayLabel();
                }
        ).bounds(this.cardX + 66, btnY, 34, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("⏭"),
                b -> {
                    controller.nextTrack();
                    refreshPlayLabel();
                }
        ).bounds(this.cardX + 104, btnY, 28, 20).build());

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
        ).bounds(this.cardX, btnY + 24, 116, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Tema: " + (HudTheme.followTrackTheme ? "Şarkı" : "Sabit")),
                b -> {
                    HudTheme.followTrackTheme = !HudTheme.followTrackTheme;
                    b.setMessage(Component.literal("Tema: " + (HudTheme.followTrackTheme ? "Şarkı" : "Sabit")));
                }
        ).bounds(this.cardX + 124, btnY + 24, 116, 20).build());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int ctrlY = this.cardY + 62;
            int centerX = this.cardX + this.cardW / 2;

            if (mouseY >= ctrlY - 4 && mouseY <= ctrlY + 14) {
                if (Math.abs(mouseX - (centerX - 38)) <= 12) {
                    controller.previousTrack();
                    refreshPlayLabel();
                    return true;
                }
                if (Math.abs(mouseX - centerX) <= 12) {
                    controller.togglePlayPause();
                    refreshPlayLabel();
                    return true;
                }
                if (Math.abs(mouseX - (centerX + 38)) <= 12) {
                    controller.nextTrack();
                    refreshPlayLabel();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics ctx, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(ctx);
        this.cardX = (this.width - this.cardW) / 2;
        this.cardY = (this.height - this.cardH) / 2 - 14;
        refreshPlayLabel();
        SpotifyHudOverlay.renderCard(ctx, this.minecraft, controller.getState(), this.cardX, this.cardY, this.cardW, this.cardH);
        super.render(ctx, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
