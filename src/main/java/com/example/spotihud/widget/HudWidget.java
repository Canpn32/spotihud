package com.example.spotihud.widget;

public class HudWidget {
    public enum Type {
        SPOTIFY("Spotify Player", 156, 36),
        MINI_BAR("Mini Bar", 120, 20),
        FPS("FPS Sayaci", 66, 18),
        CLOCK("Saat", 62, 18);

        public final String displayName;
        public final int defaultWidth;
        public final int defaultHeight;

        Type(String displayName, int defaultWidth, int defaultHeight) {
            this.displayName = displayName;
            this.defaultWidth = defaultWidth;
            this.defaultHeight = defaultHeight;
        }
    }

    public final int id;
    public Type type;
    public int x;
    public int y;
    public int width;
    public int height;
    public boolean visible = true;
    public int accentColor = 0xFF1DB954;

    public HudWidget(int id, Type type, int x, int y) {
        this.id = id;
        this.type = type;
        this.x = x;
        this.y = y;
        this.width = type.defaultWidth;
        this.height = type.defaultHeight;
    }

    public boolean contains(double mouseX, double mouseY) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    public void clampToScreen(int screenWidth, int screenHeight) {
        this.x = Math.max(2, Math.min(this.x, Math.max(2, screenWidth - this.width - 2)));
        this.y = Math.max(2, Math.min(this.y, Math.max(2, screenHeight - this.height - 2)));
    }
}
