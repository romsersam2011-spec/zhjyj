package dev.astrix;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Фигурка из скина для главного меню: там нет мира, поэтому рисуем по частям. */
public final class Doll {
    private static final Identifier SKIN = Identifier.ofVanilla("textures/entity/player/wide/steve.png");

    private static void part(DrawContext c, int x, int y, int u, int v, int w, int h) {
        c.drawTexture(RenderPipelines.GUI_TEXTURED, SKIN, x, y, u, v, w * 4, h * 4, w, h, 64, 64);
    }

    public static void flat(DrawContext c, int x, int y, int mx, int my) {
        float dx = Math.max(-1, Math.min(1, (mx - x) / 150f)), dy = Math.max(-1, Math.min(1, (my - y) / 120f));
        part(c, x - 16, y + 16, 20, 20, 8, 12);
        part(c, x - 32, y + 16, 44, 20, 4, 12);
        part(c, x + 16, y + 16, 36, 52, 4, 12);
        part(c, x - 16, y + 64, 4, 20, 4, 12);
        part(c, x, y + 64, 20, 52, 4, 12);
        c.getMatrices().pushMatrix();
        c.getMatrices().translate(x + dx * 5, y + dy * 4);
        c.getMatrices().rotate(dx * dy * .25f);
        part(c, -16, -16, 8, 8, 8, 8);
        part(c, -16, -16, 40, 8, 8, 8);
        c.getMatrices().popMatrix();
    }
}
