package dev.astrix;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

/** Космос: тёмный купол с Млечным Путём из шума, звёзды разной яркости, планета. */
public final class Sky {
    private record Cell(Vec3d a, Vec3d b, Vec3d c, Vec3d d, int color) {}
    private record Star(Vec3d dir, int rgb, float size, double phase) {}
    private static final List<Cell> CELLS = new ArrayList<>();
    private static final List<Star> STARS = new ArrayList<>();
    private static int builtStyle = -1, builtQuality = -1;
    private static final Vec3d BAND = new Vec3d(.55, .5, .67).normalize();
    private static final Vec3d CORE = BAND.crossProduct(new Vec3d(0, 1, 0)).normalize().add(0, .5, 0).normalize();

    private static Vec3d dir(double az, double el) {
        return new Vec3d(Math.cos(el) * Math.cos(az), Math.sin(el), Math.cos(el) * Math.sin(az));
    }

    private static int shade(Vec3d v, int style) {
        double d = v.dotProduct(BAND), band = Math.exp(-d * d / .03);
        double cloud = Noise.fbm(v.x * 5, v.y * 5, v.z * 5), lanes = Noise.fbm(v.x * 11 + 7, v.y * 11, v.z * 11);
        double light = band * Math.max(0, cloud * 2 - .55) * (1 - Math.min(.8, Math.max(0, lanes - .48) * 6));
        double core = band * Math.exp(-v.squaredDistanceTo(CORE) / .25) * (.4 + cloud);
        double red = 3 + light * 75 + core * 110, green = 4 + light * 72 + core * 80, blue = 11 + light * 100 + core * 55;
        if (style == 1) {
            double pink = Math.pow(Math.max(0, Noise.fbm(v.x * 2.2 + 3, v.y * 2.2, v.z * 2.2) - .45) * 2.6, 1.4);
            double teal = Math.pow(Math.max(0, Noise.fbm(v.x * 2.6, v.y * 2.6 + 11, v.z * 2.6) - .48) * 2.6, 1.4);
            double detail = .5 + Noise.fbm(v.x * 9, v.y * 9, v.z * 9);
            red += (pink * 120 + teal * 8) * detail;
            green += (pink * 20 + teal * 80) * detail;
            blue += (pink * 100 + teal * 115) * detail;
        }
        return 0xFF000000 | (int) Math.min(255, red) << 16 | (int) Math.min(255, green) << 8 | (int) Math.min(255, blue);
    }

    private static void build(int style, int quality) {
        builtStyle = style;
        builtQuality = quality;
        CELLS.clear();
        STARS.clear();
        int cols = quality == 0 ? 144 : 96, rows = quality == 0 ? 50 : 34;
        double bottom = -.2, step = (Math.PI / 2 - bottom) / rows, turn = Math.PI * 2 / cols;
        for (int i = 0; i < cols; i++) for (int j = 0; j < rows; j++) {
            double az = i * turn, el = bottom + j * step;
            CELLS.add(new Cell(dir(az, el), dir(az + turn, el), dir(az + turn, el + step), dir(az, el + step),
                    shade(dir(az + turn / 2, el + step / 2), style)));
        }
        Random r = new Random(12);
        int[] temps = {0xFFFFFF, 0xFFFFFF, 0xCFE0FF, 0xAFC8FF, 0xFFF1D6, 0xFFD2A1};
        int total = quality == 0 ? 2200 : 1300;
        while (STARS.size() < total) {
            Vec3d v = new Vec3d(r.nextGaussian(), r.nextGaussian(), r.nextGaussian()).normalize();
            if (STARS.size() % 2 == 0) v = v.subtract(BAND.multiply(v.dotProduct(BAND) * .85)).normalize(); // гуще в полосе
            if (v.y < -.1) continue;
            double bright = Math.pow(r.nextDouble(), 6); // тусклых много, ярких мало
            STARS.add(new Star(v, temps[r.nextInt(temps.length)], (float) (1 + bright * 3), r.nextDouble() * 6));
        }
    }

    public static void render(MinecraftClient mc) {
        int style = Config.opt(Module.SKY_STYLE), quality = Config.opt(Module.SKY_QUALITY);
        if (style != builtStyle || quality != builtQuality) build(style, quality);
        Vec3d eye = mc.player.getCameraPosVec(mc.getRenderTickCounter().getTickProgress(false));
        double dist = mc.options.getViewDistance().getValue() * 16 * 1.5;
        for (Cell c : CELLS) {
            GizmoDrawing.quad(eye.add(c.a().multiply(dist)), eye.add(c.b().multiply(dist)),
                    eye.add(c.c().multiply(dist)), eye.add(c.d().multiply(dist)), DrawStyle.filled(c.color()));
        }
        double t = (System.currentTimeMillis() % 3_600_000) / 1000.0;
        for (Star s : STARS) {
            int alpha = (int) (215 + 40 * Math.sin(t * 1.7 + s.phase() * 5));
            GizmoDrawing.point(eye.add(s.dir().multiply(dist * .97)), alpha << 24 | s.rgb(), s.size());
        }
        if (style == 2) planet(eye, dist * .9);
    }

    /** Шар с тенью и кольцом, собранный из маленьких квадратов. */
    private static void planet(Vec3d eye, double dist) {
        Vec3d n = dir(.8, .55), right = n.crossProduct(new Vec3d(0, 1, 0)).normalize(), up = right.crossProduct(n);
        Vec3d center = eye.add(n.multiply(dist));
        double radius = dist * .11;
        int grid = 26;
        for (int i = -grid; i < grid; i++) for (int j = -grid; j < grid; j++) {
            double x = (i + .5) / grid, y = (j + .5) / grid, rr = x * x + y * y;
            if (rr > 1) continue;
            double light = Math.max(.06, -x * .6 + y * .45 + Math.sqrt(1 - rr) * .65);
            double stripe = .8 + .35 * Noise.fbm(y * 9 + x, x * 1.5, 3);
            double k = Math.min(1, light) * stripe;
            int color = 0xFF000000 | (int) Math.min(255, 215 * k) << 16 | (int) Math.min(255, 170 * k) << 8
                    | (int) Math.min(255, 135 * k);
            double cell = radius / grid;
            Vec3d p = center.add(right.multiply(i * cell)).add(up.multiply(j * cell));
            GizmoDrawing.quad(p, p.add(right.multiply(cell)), p.add(right.multiply(cell)).add(up.multiply(cell)),
                    p.add(up.multiply(cell)), DrawStyle.filled(color));
        }
        for (int k = 0; k < 9; k++) {
            double r = radius * (1.4 + k * .07);
            Vec3d last = null;
            for (int i = 0; i <= 72; i++) {
                double a = Math.PI * 2 * i / 72;
                boolean behind = Math.sin(a) > 0 && Math.abs(Math.cos(a) * r) < radius;
                Vec3d p = center.add(right.multiply(Math.cos(a) * r)).add(up.multiply(Math.sin(a) * r * .28))
                        .subtract(n.multiply(radius * .1));
                if (last != null && !behind) GizmoDrawing.line(last, p, k % 3 == 0 ? 0x50E8D5B7 : 0xA0C9B08A, 2f);
                last = p;
            }
        }
    }
}
