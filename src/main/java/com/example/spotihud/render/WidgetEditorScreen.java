package com.example.spotihud.render;

import com.example.spotihud.spotify.SpotifyController;
import com.example.spotihud.widget.HudWidget;
import com.example.spotihud.widget.WidgetManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class WidgetEditorScreen extends Screen {
    private final SpotifyController controller;
    private final WidgetManager widgetManager;

    private HudWidget selected = null;
    private boolean dragging = false;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    private Button deleteBtn;
    private Button colorBtn;
    private Button toggleBtn;

    public WidgetEditorScreen(SpotifyController controller, WidgetManager widgetManager) {
        super(Component.literal("Widget Editor"));
        this.controller = controller;
        this.widgetManager = widgetManager;
        if (!widgetManager.getWidgets().isEmpty()) {
            this.selected = widgetManager.getWidgets().get(0);
        }
    }

    @Override
    protected void init() {
        int barY = this.height - 30;
        int centerX = this.width / 2;

        this.addRenderableWidget(Button.builder(Component.literal("+ Spotify"), b -> {
            selected = widgetManager.addWidget(HudWidget.Type.SPOTIFY, centerX - 78, this.height / 2 - 40);
            updateSelectionButtons();
        }).bounds(centerX - 180, barY, 64, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("+ Mini"), b -> {
            selected = widgetManager.addWidget(HudWidget.Type.MINI_BAR, centerX - 60, this.height / 2 - 10);
            updateSelectionButtons();
        }).bounds(centerX - 112, barY, 48, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("+ FPS"), b -> {
            selected = widgetManager.addWidget(HudWidget.Type.FPS, centerX - 33, this.height / 2 + 20);
            updateSelectionButtons();
        }).bounds(centerX - 60, barY, 46, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("+ Saat"), b -> {
            selected = widgetManager.addWidget(HudWidget.Type.CLOCK, centerX + 20, this.height / 2 + 20);
            updateSelectionButtons();
        }).bounds(centerX - 10, barY, 48, 20).build());

        colorBtn = this.addRenderableWidget(Button.builder(Component.literal("Renk"), b -> {
            if (selected != null) widgetManager.cycleColor(selected);
        }).bounds(centerX + 46, barY, 42, 20).build());

        toggleBtn = this.addRenderableWidget(Button.builder(Component.literal("Gizle"), b -> {
            if (selected != null) {
                selected.visible = !selected.visible;
                updateSelectionButtons();
            }
        }).bounds(centerX + 92, barY, 44, 20).build());

        deleteBtn = this.addRenderableWidget(Button.builder(Component.literal("Sil"), b -> {
            if (selected != null) {
                widgetManager.removeWidget(selected);
                selected = widgetManager.getWidgets().isEmpty() ? null : widgetManager.getWidgets().get(0);
                updateSelectionButtons();
            }
        }).bounds(centerX + 140, barY, 36, 20).build());

        updateSelectionButtons();
    }

    private void updateSelectionButtons() {
        boolean hasSel = selected != null;
        if (colorBtn != null) colorBtn.active = hasSel;
        if (deleteBtn != null) deleteBtn.active = hasSel;
        if (toggleBtn != null) {
            toggleBtn.active = hasSel;
            if (hasSel) {
                toggleBtn.setMessage(Component.literal(selected.visible ? "Gizle" : "Goster"));
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (button == 0) {
            HudWidget hit = widgetManager.findAt(mouseX, mouseY);
            selected = hit;
            updateSelectionButtons();
            if (hit != null) {
                dragging = true;
                dragOffsetX = (int) mouseX - hit.x;
                dragOffsetY = (int) mouseY - hit.y;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging && selected != null && button == 0) {
            selected.x = (int) mouseX - dragOffsetX;
            selected.y = (int) mouseY - dragOffsetY;
            selected.clampToScreen(this.width, this.height - 38);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging && button == 0) {
            dragging = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics ctx, int mouseX, int mouseY, float partialTick) {
        ctx.fill(0, 0, this.width, this.height, 0x55000000);
        ctx.drawCenteredString(this.font,
                "Widget Editoru (Surukle & Birak | Kapat: ESC)",
                this.width / 2, 10, 0xF5FFFFFF);

        Minecraft mc = Minecraft.getInstance();
        float progress = controller.getState().getSmoothProgress();

        for (HudWidget w : widgetManager.getWidgets()) {
            SpotifyHudOverlay.renderSingleWidget(mc, ctx, w, controller.getState(), progress);
            if (!w.visible) {
                ctx.fill(w.x, w.y, w.x + w.width, w.y + w.height, 0x88000000);
                ctx.drawCenteredString(this.font, "GIZLI", w.x + w.width / 2, w.y + w.height / 2 - 4, 0xFFFFAA);
            }
            if (w == selected) {
                ctx.renderOutline(w.x - 1, w.y - 1, w.width + 2, w.height + 2, 0xFF1DB954);
            }
        }

        ctx.fill(0, this.height - 36, this.width, this.height, 0xCC101215);
        ctx.fill(0, this.height - 36, this.width, this.height - 35, 0x55FFFFFF);

        super.render(ctx, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
