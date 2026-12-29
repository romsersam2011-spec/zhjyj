package dev.astrix;

import net.minecraft.client.gui.DrawContext;

public final class Ui {
    public static void round(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 3, y, x + w - 3, y + 1, color);
        c.fill(x + 1, y + 1, x + w - 1, y + 3, color);
        c.fill(x, y + 3, x + w, y + h - 3, color);
        c.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, color);
        c.fill(x + 3, y + h - 1, x + w - 3, y + h, color);
    }
    public static int alpha() {
        int[] a = {0x30, 0x80, 0xF0, 0};
        return Config.on("Panel Style") ? a[Config.opt(Module.PANEL_ALPHA)] : 0xD0;
    }
    public static void panel(DrawContext c, int x, int y, int w, int h) { panel(c, x, y, w, h, Config.color()); }
    public static void panel(DrawContext c, int x, int y, int w, int h, int accent) {
        int a = alpha();
        round(c, x, y, w, h, a << 24 | 0x0E0E14);
        c.fill(x + 4, y, x + w - 4, y + 1, accent);
    }
}
