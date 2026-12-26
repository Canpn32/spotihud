package com.example.spotihud.widget;

import com.example.spotihud.HudTheme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class HudEditScreen extends Screen {
    private final MusicHudWidget widget;
    private boolean dragging = false;
    private int dragOffsetX;
    private int dragOffsetY;

    public HudEditScreen(MusicHudWidget widget) {
        super(Component.literal("SpotiHUD Konum Duzenleyici"));
        this.widget = widget;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        widget.render(graphics, this.font);

        int wx = widget.getX();
        int wy = widget.getY();
        int ww = widget.getWidth();
        int wh = widget.getHeight();
        int highlight = HudTheme.accentColor();

        graphics.fill(wx - 1, wy - 1, wx + ww + 1, wy, highlight);
        graphics.fill(wx - 1, wy + wh, wx + ww + 1, wy + wh + 1, highlight);
        graphics.fill(wx - 1, wy, wx, wy + wh, highlight);
        graphics.fill(wx + ww, wy, wx + ww + 1, wy + wh, highlight);

        graphics.drawCenteredString(this.font, "HUD'u surukleyerek konumlandir (ESC ile cik)", this.width / 2, 16, HudTheme.primaryText());
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isOverWidget(mouseX, mouseY)) {
            dragging = true;
            dragOffsetX = (int) mouseX - widget.getX();
            dragOffsetY = (int) mouseY - widget.getY();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging && button == 0) {
            int newX = HudTheme.clamp((int) mouseX - dragOffsetX, 0, Math.max(0, this.width - widget.getWidth()));
            int newY = HudTheme.clamp((int) mouseY - dragOffsetY, 0, Math.max(0, this.height - widget.getHeight()));
            widget.setPosition(newX, newY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && dragging) {
            dragging = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private boolean isOverWidget(double mx, double my) {
        return mx >= widget.getX() && mx <= widget.getX() + widget.getWidth()
                && my >= widget.getY() && my <= widget.getY() + widget.getHeight();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
