package dev.astrix;

import java.util.Random;
import net.minecraft.client.gui.DrawContext;

/** Анимированные фоны, нарисованные прямоугольниками, без картинок. */
public final class Background {
    private static int[] cells;
    private static int cellsW, cellsH, cellsStyle;

    /** Полоса Млечного Пути из шума; считается один раз на размер окна. */
    private static void milkyWay(DrawContext c, int w, int h, int style) {
        int size = 3, cw = w / size + 1, ch = h / size + 1;
        if (cells == null || cw != cellsW || ch != cellsH || style != cellsStyle) {
            cellsW = cw; cellsH = ch; cellsStyle = style;
            cells = new int[cw * ch];
            for (int i = 0; i < cw; i++) for (int j = 0; j < ch; j++) {
                double u = i / (double) cw, v = j / (double) ch;
                double d = (v - .75 + u * .5) / .17;
                double band = Math.exp(-d * d), cloud = Noise.fbm(u * 9, v * 6, 1), lanes = Noise.fbm(u * 22, v * 16, 5);
                double light = band * Math.max(0, cloud * 1.8 - .4) * (lanes > .55 ? .35 : 1);
                int red = (int) (light * 150), green = (int) (light * 130), blue = (int) (light * 170);
                if (style == 1) {
                    double pink = Math.max(0, Noise.fbm(u * 4, v * 3, 9) - .45) * 2;
                    double teal = Math.max(0, Noise.fbm(u * 3, v * 3, 17) - .5) * 2;
                    red += (int) (pink * 130); green += (int) (teal * 90); blue += (int) (pink * 100 + teal * 120);
                }
                int alpha = Math.min(235, Math.max(red, Math.max(green, blue)) * 2);
                cells[i + j * cw] = alpha << 24 | Math.min(255, red + 40) << 16 | Math.min(255, green + 40) << 8
                        | Math.min(255, blue + 60);
            }
        }
        for (int i = 0; i < cw; i++) for (int j = 0; j < ch; j++) {
            int color = cells[i + j * cw];
            if (color >>> 24 > 8) c.fill(i * size, j * size, i * size + size, j * size + size, color);
        }
    }

    public static void render(DrawContext c) {
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        long t = System.currentTimeMillis() % 3_600_000;
        int style = Config.opt(Module.BG_STYLE);
        int[][] sky = {{0xFF02030A, 0xFF11153A}, {0xFF12041F, 0xFF2B0F45}, {0xFF020B14, 0xFF06281F},
                {0xFF1B1040, 0xFFE2663A}, {0xFF000000, 0xFF021A06}, {0xFF050414, 0xFF1A0B2E}};
        c.fillGradient(0, 0, w, h, sky[style][0], sky[style][1]);
        Random r = new Random(42);
        if (style == 0 || style == 1) milkyWay(c, w, h, style);
        if (style == 2) { // волны сияния
            for (int x = 0; x < w; x += 4) {
                int y = (int) (h * .3 + Math.sin(x * .02 + t * .001) * 22 + Math.sin(x * .007 - t * .0006) * 30);
                c.fillGradient(x, y - 50, x + 4, y, 0x0022C55E, 0x6022C55E);
                c.fillGradient(x, y, x + 4, y + 25, 0x6022C55E, 0x0022D3EE);
            }
        }
        if (style == 4) { // падающие столбцы
            for (int x = 2; x < w; x += 9) {
                int speed = 30 + r.nextInt(70);
                int head = (int) ((t * speed / 1000 + r.nextInt(2000)) % (h + 90));
                c.fillGradient(x, head - 70, x + 2, head, 0x0022C55E, 0xC022C55E);
                c.fill(x, head, x + 2, head + 3, 0xFFCCFFCC);
            }
            return;
        }
        if (style == 5) { // пульсирующее солнце с лучами и планетой
            int cx = w * 3 / 4, cy = h / 3, sun = 26 + (int) (3 * Math.sin(t * .002));
            for (int i = 0; i < 16; i++) {
                double a = Math.PI / 8 * i + t * .0002, len = sun * (1.8 + .4 * Math.sin(t * .003 + i));
                for (int d = sun; d < len; d += 2)
                    c.fill(cx + (int) (Math.cos(a) * d), cy + (int) (Math.sin(a) * d),
                            cx + (int) (Math.cos(a) * d) + 2, cy + (int) (Math.sin(a) * d) + 2, 0x60FFB347);
            }
            for (int k = 3; k >= 0; k--) {
                int size = sun + k * 6;
                for (int dy = -size; dy <= size; dy++) {
                    int half = (int) Math.sqrt(size * size - dy * dy);
                    c.fill(cx - half, cy + dy, cx + half, cy + dy + 1, k == 0 ? 0xFFFFD166 : 0x22FF8C42);
                }
            }
            int px = cx + (int) (Math.cos(t * .0004) * 90), py = cy + (int) (Math.sin(t * .0004) * 35);
            Ui.round(c, px - 6, py - 6, 12, 12, 0xFF60A5FA);
        }
        for (int i = 0; i < 180; i++) { // мерцающие звёзды, медленно плывут
            int size = r.nextInt(12) == 0 ? 2 : 1;
            int x = (int) ((r.nextInt(w) + t / (size == 2 ? 90 : 220)) % w), y = r.nextInt(h);
            int alpha = (int) (150 + 100 * Math.sin(t * .002 + i));
            c.fill(x, y, x + size, y + size, alpha << 24 | 0xFFFFFF);
        }
        if (style == 0) { // падающая звезда раз в 4 секунды
            float p = (t % 4000) / 700f;
            if (p < 1) {
                Random s = new Random(t / 4000);
                int x = s.nextInt(w) + (int) (p * 120), y = s.nextInt(h / 2 + 1) + (int) (p * 60);
                for (int i = 0; i < 20; i++)
                    c.fill(x - i * 2, y - i, x - i * 2 + 2, y - i + 1, (255 - i * 12) << 24 | 0xFFFFFF);
            }
        }
    }
}
