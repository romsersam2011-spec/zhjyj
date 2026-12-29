package dev.astrix;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Перетаскивание панелей эффектов и брони мышкой. */
public class HudEditScreen extends Screen {
    /** Прямоугольник панели на экране; key: префикс настроек позиции. */
    private record Box(String key, int x, int y, int w, int h) {
        boolean has(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }
    private Box[] boxes = new Box[0];
    private Box dragged;
    private int grabX, grabY;

    public HudEditScreen() { super(Text.literal("Расположение")); }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        boxes = Layout.BOXES.entrySet().stream().map(e -> new Box(e.getKey(),
                e.getValue()[0], e.getValue()[1], e.getValue()[2], e.getValue()[3])).toArray(Box[]::new);
        int color = Config.color();
        for (Box b : boxes) {
            int r = b.x() + b.w(), bottom = b.y() + b.h();
            c.fill(b.x() - 2, b.y() - 2, r + 2, b.y() - 1, color);
            c.fill(b.x() - 2, bottom + 1, r + 2, bottom + 2, color);
            c.fill(b.x() - 2, b.y() - 1, b.x() - 1, bottom + 1, color);
            c.fill(r + 1, b.y() - 1, r + 2, bottom + 1, color);
        }
        c.drawCenteredTextWithShadow(textRenderer, "Тяни панели мышкой. Esc: выйти", width / 2, 30, -1);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) for (Box b : boxes) {
            if (b.has(click.x(), click.y())) {
                dragged = b;
                grabX = (int) click.x() - b.x();
                grabY = (int) click.y() - b.y();
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragged == null) return super.mouseDragged(click, offsetX, offsetY);
        int freeW = Math.max(1, width - dragged.w()), freeH = Math.max(1, height - dragged.h());
        int nx = Math.max(0, Math.min(freeW, (int) click.x() - grabX));
        int ny = Math.max(0, Math.min(freeH, (int) click.y() - grabY));
        Config.set(dragged.key() + ".x", (nx * 1000 + freeW / 2) / freeW);
        Config.set(dragged.key() + ".y", (ny * 1000 + freeH / 2) / freeH);
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragged = null;
        return super.mouseReleased(click);
    }

    @Override
    public boolean shouldPause() { return false; }
}
