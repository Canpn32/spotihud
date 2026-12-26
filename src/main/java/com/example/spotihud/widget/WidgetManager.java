package com.example.spotihud.widget;

import java.util.ArrayList;
import java.util.List;

public class WidgetManager {
    private final List<HudWidget> widgets = new ArrayList<>();
    private int nextId = 1;

    public WidgetManager() {
        addWidget(HudWidget.Type.SPOTIFY, 10, 10);
    }

    public List<HudWidget> getWidgets() {
        return widgets;
    }

    public HudWidget addWidget(HudWidget.Type type, int x, int y) {
        HudWidget w = new HudWidget(nextId++, type, x, y);
        widgets.add(w);
        return w;
    }

    public void removeWidget(HudWidget widget) {
        if (widget != null) {
            widgets.remove(widget);
        }
    }

    public HudWidget findAt(double mouseX, double mouseY) {
        for (int i = widgets.size() - 1; i >= 0; i--) {
            HudWidget w = widgets.get(i);
            if (w.contains(mouseX, mouseY)) {
                return w;
            }
        }
        return null;
    }

    public void cycleColor(HudWidget w) {
        int[] palette = {
                0xFF1DB954,
                0xFF38BDF8,
                0xFFF59E0B,
                0xFFEF4444,
                0xFFA855F7
        };
        for (int i = 0; i < palette.length; i++) {
            if (w.accentColor == palette[i]) {
                w.accentColor = palette[(i + 1) % palette.length];
                return;
            }
        }
        w.accentColor = palette[0];
    }
}
