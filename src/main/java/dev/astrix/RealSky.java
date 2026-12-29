package dev.astrix;

import java.util.Random;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

/** Небо по времени суток: градиент, закат, плывущие облака, солнце и звёзды. */
public final class RealSky {
    private static final int COLS = 120, ROWS = 36;
    private static final Vec3d[][] GRID = new Vec3d[COLS + 1][ROWS + 1];
    private static final int[][] COLOR = new int[COLS][ROWS];
    private static final Vec3d[] STARS = new Vec3d[700];
    private static long built;
    static {
        for (int i = 0; i <= COLS; i++) for (int j = 0; j <= ROWS; j++) {
            double az = Math.PI * 2 * i / COLS, el = -.15 + (Math.PI / 2 + .15) * j / ROWS;
            GRID[i][j] = new Vec3d(Math.cos(el) * Math.cos(az), Math.sin(el), Math.cos(el) * Math.sin(az));
        }
        Random r = new Random(5);
        for (int i = 0; i < STARS.length; i++)
            STARS[i] = new Vec3d(r.nextGaussian(), Math.abs(r.nextGaussian()), r.nextGaussian()).normalize();
    }

    private static double clamp(double v) { return Math.max(0, Math.min(1, v)); }
    private static double mix(double a, double b, double t) { return a + (b - a) * t; }

    public static void render(MinecraftClient mc) {
        double angle = (mc.world.getTimeOfDay() % 24000) / 24000.0 * Math.PI * 2;
        Vec3d sun = new Vec3d(Math.cos(angle), Math.sin(angle), .15).normalize();
        double day = clamp(sun.y * 3 + .4), dusk = clamp(1 - Math.abs(sun.y) * 3);
        long now = System.currentTimeMillis();
        if (now - built > 400) {
            built = now;
            double t = (now % 3_600_000) / 1000.0;
            for (int i = 0; i < COLS; i++) for (int j = 0; j < ROWS; j++) {
                Vec3d v = GRID[i][j];
                double up = Math.pow(clamp(v.y), .55), near = Math.pow(clamp((v.dotProduct(sun) + 1) / 2), 4);
                double warm = dusk * near * (1 - up);
                double u = v.x / (Math.abs(v.y) + .18), w = v.z / (Math.abs(v.y) + .18);
                double cloud = clamp((Noise.fbm(u * 1.4 + t * .012, w * 1.4, 2) - .5) * 3.5) * clamp(v.y * 6);
                double light = mix(.6, 1.15, Noise.fbm(u * 4 + t * .03, w * 4, 7));
                double[] day1 = {175, 208, 245}, day2 = {55, 112, 215}, night1 = {20, 27, 52}, night2 = {3, 5, 16};
                double[] glow = {255, 128, 60}, white = {242, 244, 250}, dark = {32, 36, 55};
                int color = 0xFF000000;
                for (int k = 0; k < 3; k++) {
                    double base = mix(mix(night1[k], night2[k], up), mix(day1[k], day2[k], up), day);
                    base = mix(base, glow[k], warm);
                    double puff = mix(mix(dark[k], white[k], day), glow[k], dusk * near * .8) * light;
                    color |= (int) Math.min(255, mix(base, puff, cloud * .92)) << (16 - k * 8);
                }
                COLOR[i][j] = color;
            }
        }
        Vec3d eye = mc.player.getCameraPosVec(mc.getRenderTickCounter().getTickProgress(false));
        double dist = mc.options.getViewDistance().getValue() * 16 * 1.5;
        for (int i = 0; i < COLS; i++) for (int j = 0; j < ROWS; j++)
            GizmoDrawing.quad(eye.add(GRID[i][j].multiply(dist)), eye.add(GRID[i + 1][j].multiply(dist)),
                    eye.add(GRID[i + 1][j + 1].multiply(dist)), eye.add(GRID[i][j + 1].multiply(dist)), DrawStyle.filled(COLOR[i][j]));
        if (day < .6) {
            int a = (int) (230 * (1 - day / .6));
            for (Vec3d s : STARS) GizmoDrawing.point(eye.add(s.multiply(dist * .98)), a << 24 | 0xFFFFFF, 1.5f);
        }
        Vec3d body = sun.y > -.1 ? sun : sun.multiply(-1);
        int tint = sun.y <= -.1 ? 0xDDE6FF : dusk > .3 ? 0xFFB060 : 0xFFF4C0;
        Vec3d at = eye.add(body.multiply(dist * .96));
        GizmoDrawing.point(at, 0x30000000 | tint, 60f);
        GizmoDrawing.point(at, 0x70000000 | tint, 34f);
        GizmoDrawing.point(at, 0xFF000000 | tint, 20f);
    }
}
