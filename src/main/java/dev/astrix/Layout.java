package dev.astrix;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;

/** Позиции всех панелей HUD: в тысячных долях свободного места. */
public final class Layout {
    public static final Map<String, int[]> BOXES = new LinkedHashMap<>();

    public static int[] place(DrawContext c, String key, int w, int h, int defX, int defY) {
        int freeW = Math.max(0, c.getScaledWindowWidth() - w), freeH = Math.max(0, c.getScaledWindowHeight() - h);
        int sx = Config.num(key + ".x", -1), sy = Config.num(key + ".y", -1);
        int x = sx < 0 ? Math.min(freeW, defX) : freeW * sx / 1000;
        int y = sy < 0 ? Math.min(freeH, defY) : freeH * sy / 1000;
        int[] box = {x, y, w, h};
        BOXES.put(key, box);
        return box;
    }
}
