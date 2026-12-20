package dev.dexter.ui;

import net.minecraft.client.gui.DrawContext;

/** Drawing helpers for the translucent "glass" look (stacked translucent fills, rounded corners). */
public final class Glass {
    public static final int ACCENT = 0xFF3D8BFF;
    public static final int ACCENT_DIM = 0x553D8BFF;
    public static final int TEXT = 0xFFEAF2FF;
    public static final int TEXT_DIM = 0xFF8FA3BF;
    private static final int BODY = 0xB00B1220;
    private static final int RIM = 0x44A8C8FF;
    private static final int SHINE = 0x22FFFFFF;

    public static void rounded(DrawContext c, int x, int y, int w, int h, int r, int color) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(Math.max(0, r * r - dy * dy)));
            c.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            c.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
        c.fill(x, y + r, x + w, y + h - r, color);
    }

    /** Glass panel: soft shadow, rim light, translucent body, top shine. */
    public static void panel(DrawContext c, int x, int y, int w, int h, int r) {
        rounded(c, x - 2, y - 1, w + 4, h + 5, r + 2, 0x22000000);
        rounded(c, x - 1, y - 1, w + 2, h + 2, r + 1, RIM);
        rounded(c, x, y, w, h, r, BODY);
        rounded(c, x + 1, y + 1, w - 2, Math.max(2, h / 3), Math.max(0, r - 1), SHINE);
    }

    public static void text(DrawContext c, String s, int x, int y, int color) {
        c.drawText(net.minecraft.client.MinecraftClient.getInstance().textRenderer, s, x, y, color, true);
    }
    public static int width(String s) { return net.minecraft.client.MinecraftClient.getInstance().textRenderer.getWidth(s); }
    public static boolean inside(int mx, int my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }
}
