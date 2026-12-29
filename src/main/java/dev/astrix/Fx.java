package dev.astrix;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

/** Собственные эффекты: светящиеся фигуры вместо частиц игры. */
public final class Fx {
    // фигуры 0..5 совпадают со списком в настройках
    private static final int STAR = 0, ORB = 1, DIAMOND = 2, RING = 3, HEART = 4, SNOW = 5, WAVE = 6, SPIRAL = 7, BEAM = 8, ANGEL = 9, NINJA = 10, BUTTERFLY = 11, BOLT = 12, PETAL = 13, SLASH = 14, SPARK = 15, FLASH = 16, FOOT = 17, RIBBON = 18;
    private record P(int shape, Vec3d pos, Vec3d speed, double gravity, double size, int color, long born, int life) {}
    private static final List<P> LIST = new ArrayList<>();
    private static Vec3d eye;

    private static void add(int shape, Vec3d pos, Vec3d speed, double gravity, double size, int color, int life, int delay) {
        if (LIST.size() > 500) LIST.remove(0);
        LIST.add(new P(shape, pos, speed, gravity, size, color, System.currentTimeMillis() + delay, life));
    }

    /** Номер в настройках -> номер фигуры. */
    private static int id(int option) { return option < 6 ? option : BUTTERFLY + option - 6; }

    private static Vec3d random(double spread) {
        return new Vec3d(Math.random() - .5, Math.random() - .5, Math.random() - .5).multiply(spread * 2);
    }

    public static void hit(LivingEntity e) {
        int count = Integer.parseInt(Module.HIT_COUNT.values()[Config.opt(Module.HIT_COUNT)]);
        Vec3d center = new Vec3d(e.getX(), e.getY() + e.getHeight() * .6, e.getZ());
        for (int i = 0; i < count; i++) {
            add(id(Config.opt(Module.HIT_TYPE)), center, random(2.5), -3, .05 + Math.random() * .06,
                    Config.color(Module.HIT_COLOR), 500 + (int) (Math.random() * 500), 0);
        }
    }

    public static void impact(LivingEntity e, Vec3d from) {
        Vec3d mid = new Vec3d(e.getX(), e.getY() + e.getHeight() * .6, e.getZ());
        Vec3d at = mid.add(from.subtract(mid).normalize().multiply(e.getWidth() * .7));
        int style = Config.opt(Module.IMPACT_STYLE), color = Config.color(Module.HIT_COLOR);
        if (style == 0 || style == 3) add(SLASH, at, Vec3d.ZERO, 0, .7, color, 260, 0);
        if (style == 1 || style == 3) for (int i = 0; i < 22; i++)
            add(SPARK, at, random(4), -12, .03, i % 3 == 0 ? 0xFFFFFFFF : 0xFFFFC86B, 250 + (int) (Math.random() * 300), 0);
        if (style >= 2) add(FLASH, at, Vec3d.ZERO, 0, .3, color, 220, 0);
    }

    private static void flatQuad(Vec3d a, Vec3d b, Vec3d c, Vec3d d, int color) {
        quad(a, b, c, d, color);
        quad(d, c, b, a, color);
    }

    public static void footprint(Vec3d pos, float yawDeg, boolean left, int color) {
        double yaw = Math.toRadians(yawDeg), side = left ? .14 : -.14;
        add(FOOT, pos.add(Math.cos(yaw) * side, .02, Math.sin(yaw) * side),
                new Vec3d(-Math.sin(yaw), 0, Math.cos(yaw)), 0, 1, color, 4000, 0);
    }

    public static void ribbon(Vec3d pos, Vec3d previous, int color) {
        add(RIBBON, pos, previous.subtract(pos), 0, .5, color, 900, 0);
    }

    public static void trail(ClientPlayerEntity p, int age) {
        int shape = id(Config.opt(Module.TRAIL_TYPE)), color = Config.color(Module.TRAIL_COLOR);
        Vec3d base = new Vec3d(p.getX(), p.getY() + .1, p.getZ());
        switch (Config.opt(Module.TRAIL_SHAPE)) {
            case 1 -> {
                double yaw = Math.toRadians(p.getYaw()), side = age % 4 == 0 ? .2 : -.2;
                add(shape, base.add(Math.cos(yaw) * side, 0, Math.sin(yaw) * side), Vec3d.ZERO, 0, .09, color, 1800, 0);
            }
            case 2 -> {
                for (int i = 0; i < 2; i++) {
                    double a = age * .5 + Math.PI * i;
                    add(shape, base.add(Math.cos(a) * .6, (age % 20) * .05, Math.sin(a) * .6), Vec3d.ZERO, 0, .07, color, 700, 0);
                }
            }
            default -> add(shape, base.add(random(.25)), new Vec3d(0, .35, 0), 0, .07, color, 900, 0);
        }
    }

    public static void jump(double x, double y, double z) {
        Vec3d pos = new Vec3d(x, y, z);
        double size = 1 + .5 * Config.opt(Module.JUMP_SIZE);
        int color = Config.color(Module.JUMP_COLOR), style = Config.opt(Module.JUMP_STYLE);
        add(style == 2 ? SPIRAL : WAVE, pos, Vec3d.ZERO, 0, size, color, 700, 0);
        if (style == 1) add(WAVE, pos, Vec3d.ZERO, 0, size * .8, color, 700, 180);
    }

    public static void kill(LivingEntity e) {
        Vec3d feet = new Vec3d(e.getX(), e.getY() + .05, e.getZ()), mid = feet.add(0, e.getHeight() * .6, 0);
        int color = Config.color();
        switch (Config.opt(Module.KILL_STYLE)) {
            case 1 -> {
                add(BEAM, feet, Vec3d.ZERO, 0, .45, color, 1600, 0);
                for (int i = 0; i < 30; i++) add(ORB, feet.add(random(.6)), new Vec3d(0, 1 + Math.random() * 2, 0), 0,
                        .05, color, 1500, i * 20);
            }
            case 2 -> {
                for (int i = 0; i < 24; i++) add(ORB, mid.add(Math.sin(i * .5) * .3, 0, Math.cos(i * .5) * .3),
                        new Vec3d(0, 1.4, 0), 0, i == 0 ? .3 : .16 - i * .005, color, 1800, i * 45);
            }
            case 3 -> {
                for (int i = 0; i < 25; i++) add(HEART, mid.add(random(.4)), random(.8).add(0, .9, 0), 0,
                        .1 + Math.random() * .1, 0xFFFF6B9A, 1600, i * 25);
            }
            case 4 -> {
                for (int i = 0; i < 4; i++) add(WAVE, feet, Vec3d.ZERO, 0, 2.5 + i * .4, color, 900, i * 130);
            }
            case 5 -> { // душа превращается в ангела и улетает
                add(ANGEL, mid, Vec3d.ZERO, 0, 1, 0xFFFFFFFF, 2600, 0);
                add(WAVE, feet, Vec3d.ZERO, 0, 1.6, 0xFFFDE68A, 900, 0);
            }
            case 6 -> add(NINJA, mid, Vec3d.ZERO, 0, 1, color, 1200, 0);
            default -> {
                for (int i = 0; i < 60; i++) add(STAR, mid, random(4).add(0, 2, 0), -6, .08 + Math.random() * .1,
                        color, 1000 + (int) (Math.random() * 600), 0);
                add(WAVE, feet, Vec3d.ZERO, 0, 2.2, color, 800, 0);
            }
        }
    }

    private static int alpha(int color, double a) {
        return (int) (Math.max(0, Math.min(1, a)) * 255) << 24 | color & 0xFFFFFF;
    }

    private static void quad(Vec3d a, Vec3d b, Vec3d c, Vec3d d, int color) {
        GizmoDrawing.quad(a, b, c, d, DrawStyle.filled(color));
    }

    /** Точка фигуры, повёрнутой лицом к камере. */
    private static Vec3d face(Vec3d pos, double x, double y) {
        Vec3d n = pos.subtract(eye).normalize(), right = n.crossProduct(new Vec3d(0, 1, 0)).normalize();
        return pos.add(right.multiply(x)).add(right.crossProduct(n).multiply(y));
    }

    private static void disc(Vec3d pos, double r, int color) {
        for (int i = 0; i < 6; i++) {
            double a = Math.PI / 3 * i, b = a + Math.PI / 6, c = a + Math.PI / 3;
            quad(pos, face(pos, Math.cos(a) * r, Math.sin(a) * r), face(pos, Math.cos(b) * r, Math.sin(b) * r),
                    face(pos, Math.cos(c) * r, Math.sin(c) * r), color);
        }
    }

    private static void glow(Vec3d pos, double r, int color, double a) {
        disc(pos, r * 2.4, alpha(color, a * .12));
        disc(pos, r * 1.4, alpha(color, a * .28));
        disc(pos, r * .6, alpha(color, a));
    }

    private static void shape(int shape, Vec3d p, double r, int color, double a, double spin) {
        switch (shape) {
            case STAR -> {
                disc(p, r, alpha(color, a * .2));
                for (int i = 0; i < 4; i++) {
                    double d = spin + Math.PI / 2 * i;
                    quad(p, face(p, Math.cos(d - .8) * r * .3, Math.sin(d - .8) * r * .3),
                            face(p, Math.cos(d) * r * 1.7, Math.sin(d) * r * 1.7),
                            face(p, Math.cos(d + .8) * r * .3, Math.sin(d + .8) * r * .3), alpha(color, a));
                }
            }
            case DIAMOND -> quad(face(p, 0, r * 1.5), face(p, r, 0), face(p, 0, -r * 1.5), face(p, -r, 0), alpha(color, a));
            case RING, SNOW -> {
                for (int i = 0; i < (shape == RING ? 14 : 3); i++) {
                    double d = shape == RING ? Math.PI / 7 * i : Math.PI / 3 * i + spin;
                    double e = shape == RING ? d + Math.PI / 7 : d + Math.PI;
                    GizmoDrawing.line(face(p, Math.cos(d) * r * 1.3, Math.sin(d) * r * 1.3),
                            face(p, Math.cos(e) * r * 1.3, Math.sin(e) * r * 1.3), alpha(color, a), 2.5f);
                }
            }
            case HEART -> {
                for (int i = 0; i < 8; i++) {
                    Vec3d[] v = new Vec3d[3];
                    for (int k = 0; k < 3; k++) {
                        double u = (i * 2 + k) * Math.PI / 8, s = Math.sin(u);
                        double y = 13 * Math.cos(u) - 5 * Math.cos(2 * u) - 2 * Math.cos(3 * u) - Math.cos(4 * u);
                        v[k] = face(p, s * s * s * r * 1.4, y * r / 11);
                    }
                    quad(p, v[0], v[1], v[2], alpha(color, a));
                }
            }
            case BUTTERFLY -> {
                double open = .35 + .65 * Math.abs(Math.sin(spin * 4)); // взмах крыльев
                for (int side = -1; side <= 1; side += 2) {
                    double w = side * open * r;
                    poly(p, alpha(color, a * .9), 0, 0, w * 1.4, r * 1.5, w * 2, r * .7, w * 1.1, 0);
                    poly(p, alpha(color, a * .6), 0, 0, w * 1.2, -r * .1, w * 1.3, -r, w * .4, -r * .8);
                }
                stroke(p, 0, r * .6, 0, -r * .6, alpha(0xFFFFFF, a), 2f);
            }
            case BOLT -> {
                double[] zig = {0, 2, -.6, .2, .3, .3, -.4, -2};
                for (int i = 0; i + 3 < zig.length; i += 2) {
                    stroke(p, zig[i] * r, zig[i + 1] * r, zig[i + 2] * r, zig[i + 3] * r, alpha(color, a * .5), 7f);
                    stroke(p, zig[i] * r, zig[i + 1] * r, zig[i + 2] * r, zig[i + 3] * r, alpha(0xFFFFFF, a), 2f);
                }
            }
            case PETAL -> {
                double c = Math.cos(spin) * r * 1.6, s = Math.sin(spin) * r * 1.6;
                poly(p, alpha(color, a * .85), c, s, -s * .55, c * .55, -c, -s, s * .55, -c * .55);
            }
            default -> glow(p, r, color, a);
        }
    }

    private static Vec3d flat(Vec3d c, double r, double angle, double lift) {
        return c.add(Math.cos(angle) * r, lift, Math.sin(angle) * r);
    }

    /** Плоское кольцо с мягким следом внутри. */
    private static void wave(Vec3d c, double r, int color, double a) {
        for (int i = 0; i < 40; i++) {
            double from = Math.PI * 2 * i / 40, to = Math.PI * 2 * (i + 1) / 40;
            GizmoDrawing.line(flat(c, r, from, 0), flat(c, r, to, 0), alpha(color, a), 3f);
            for (int k = 0; k < 3; k++) {
                double outer = r * (1 - k * .09), inner = r * (1 - (k + 1) * .09);
                quad(flat(c, inner, from, 0), flat(c, outer, from, 0), flat(c, outer, to, 0), flat(c, inner, to, 0),
                        alpha(color, a * (.45 - k * .14)));
            }
        }
    }

    public static void render(MinecraftClient mc) {
        float tick = mc.getRenderTickCounter().getTickProgress(false);
        eye = mc.player.getCameraPosVec(tick);
        long now = System.currentTimeMillis();
        LIST.removeIf(p -> now - p.born() > p.life());
        for (P p : LIST) {
            if (now < p.born()) continue;
            double s = (now - p.born()) / 1000.0, done = (now - p.born()) / (double) p.life(), fade = 1 - done * done;
            Vec3d at = p.shape() >= FOOT ? p.pos() : p.pos().add(p.speed().multiply(s)).add(0, p.gravity() * s * s / 2, 0);
            if (p.shape() == FOOT) {
                Vec3d f = p.speed(), r = new Vec3d(-f.z, 0, f.x).multiply(.09);
                for (double[] part : new double[][]{{-.17, -.07}, {-.02, .18}}) { // пятка и носок
                    Vec3d a = at.add(f.multiply(part[0])), b = at.add(f.multiply(part[1]));
                    flatQuad(a.subtract(r), a.add(r), b.add(r), b.subtract(r), alpha(p.color(), fade * .75));
                }
            } else if (p.shape() == RIBBON) {
                Vec3d prev = at.add(p.speed()), up = new Vec3d(0, p.size() * fade, 0);
                flatQuad(at, prev, prev.add(up), at.add(up), alpha(p.color(), fade * .5));
                GizmoDrawing.line(at.add(up), prev.add(up), alpha(p.color(), fade), 3f);
            } else if (p.shape() == SPARK) {
                Vec3d speed = p.speed().add(0, p.gravity() * s, 0);
                GizmoDrawing.line(at, at.subtract(speed.multiply(.06)), alpha(p.color(), fade), 2.5f);
            } else if (p.shape() == SLASH) {
                for (int i = 0; i < (int) (20 * Math.min(1, done * 2.5)); i++) {
                    double u = i / 20.0 - .5, v = (i + 1) / 20.0 - .5;
                    stroke(at, u * p.size() * 1.8, -u * p.size() + (.25 - u * u) * .8, v * p.size() * 1.8,
                            -v * p.size() + (.25 - v * v) * .8, alpha(i % 5 < 2 ? p.color() : 0xFFFFFF, fade), (float) (9 * (1 - 2 * Math.abs(u)) + 1));
                }
            } else if (p.shape() == FLASH) glow(at, p.size() * (.4 + done), p.color(), 1 - done);
            else if (p.shape() == WAVE) wave(at, p.size() * (1 - Math.pow(1 - done, 3)), p.color(), 1 - done);
            else if (p.shape() == SPIRAL) {
                for (int i = 0; i < 90; i++) {
                    double r = p.size() * done * i / 90, next = p.size() * done * (i + 1) / 90;
                    GizmoDrawing.line(flat(at, r, i * .2 + s * 6, 0), flat(at, next, (i + 1) * .2 + s * 6, 0),
                            alpha(p.color(), fade), 3f);
                }
            } else if (p.shape() == BEAM) beam(at, p.size() * fade, p.color(), fade);
            else if (p.shape() == ANGEL) angel(at.add(0, done * 3, 0), Math.min(1, done * 5) * fade, s);
            else if (p.shape() == NINJA) ninja(at, done, p.color());
            else shape(p.shape(), at, p.size(), p.color(), fade, s * 3);
        }
        target(mc, tick);
        var d = Combat.death();
        if (d != null && Config.on("Death Point")) deathMarker(new Vec3d(d.getX() + .5, d.getY(), d.getZ() + .5));
    }

    /** Метка видна сквозь стены; далёкая рисуется ближе, но в ту же сторону. */
    private static void deathMarker(Vec3d pos) {
        Vec3d away = pos.subtract(eye);
        double dist = away.length(), shown = Math.min(dist, 48);
        Vec3d at = dist > 48 ? eye.add(away.multiply(48 / dist)) : pos;
        float size = Float.parseFloat(Module.DEATH_SIZE.values()[Config.opt(Module.DEATH_SIZE)]);
        int color = Config.color(Module.DEATH_COLOR);
        GizmoDrawing.line(at, new Vec3d(at.x, Math.max(at.y, eye.y) + 320, at.z), alpha(color, .9), 5f * size).ignoreOcclusion();
        double bob = .15 * Math.sin((System.currentTimeMillis() % 6283) / 300.0);
        Vec3d top = at.add(0, 2.2 + bob, 0), up = top.add(0, .6 * size, 0), down = top.add(0, -.6 * size, 0);
        Vec3d side = new Vec3d(-away.z, 0, away.x).normalize().multiply(.4 * size);
        GizmoDrawing.quad(up, top.add(side), down, top.subtract(side), DrawStyle.filled(alpha(color, .8))).ignoreOcclusion();
        // подпись растёт с расстоянием, чтобы читалась издалека
        float scale = (float) Math.max(.5, shown * .06) * size;
        GizmoDrawing.blockLabel(Config.deathName(), BlockPos.ofFloored(up.add(0, .4 + shown * .02, 0)), 0, color, scale)
                .ignoreOcclusion();
    }

    // координаты фигур: x вправо, y вверх, относительно центра, лицом к камере
    private static void poly(Vec3d p, int color, double... v) {
        quad(face(p, v[0], v[1]), face(p, v[2], v[3]), face(p, v[4], v[5]), face(p, v[6], v[7]), color);
    }

    private static void stroke(Vec3d p, double x1, double y1, double x2, double y2, int color, float width) {
        GizmoDrawing.line(face(p, x1, y1), face(p, x2, y2), color, width);
    }

    private static void angel(Vec3d p, double a, double time) {
        glow(p, .45, 0xFFFDE68A, a * .35);
        double flap = .18 * Math.sin(time * 9);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 4; i++) { // перья крыла
                double tipX = side * (1.05 - i * .12), tipY = .45 + flap - i * .22;
                poly(p, alpha(i % 2 == 0 ? 0xFFFFFF : 0xDDE8FF, a * .9), side * .1, .15 - i * .08,
                        side * .55, .42 + flap * .6 - i * .15, tipX, tipY, side * .45, .02 - i * .13);
            }
        }
        poly(p, alpha(0xF8FAFC, a), -.12, .18, .12, .18, .3, -.55, -.3, -.55); // одеяние
        poly(p, alpha(0xFDE68A, a), -.3, -.5, .3, -.5, .3, -.57, -.3, -.57);
        disc(face(p, 0, .34), .15, alpha(0xFFE0C2, a));
        for (int i = 0; i < 16; i++) { // нимб
            double u = Math.PI / 8 * i, w = Math.PI / 8 * (i + 1);
            stroke(p, Math.cos(u) * .2, .6 + Math.sin(u) * .06, Math.cos(w) * .2, .6 + Math.sin(w) * .06,
                    alpha(0xFFD54A, a), 3f);
        }
    }

    private static void ninja(Vec3d p, double done, int color) {
        double a = Math.min(1, Math.min(done * 6, (1 - done) * 4));
        double dash = Math.max(0, Math.min(1, (done - .3) / .25)); // выскакивает, замахивается, проносится
        double x = -1.3 + 2.6 * dash * dash * (3 - 2 * dash);
        Vec3d body = face(p, x, 0);
        int cloth = alpha(0x1E1B2E, a), accent = alpha(color, a);
        poly(body, cloth, -.2, .2, .2, .2, .16, -.35, -.16, -.35);
        poly(body, cloth, -.16, -.35, -.02, -.35, -.14, -.75, -.3, -.72);
        poly(body, cloth, .02, -.35, .16, -.35, .3, -.72, .15, -.75);
        disc(face(body, 0, .38), .19, cloth);
        poly(body, alpha(0xFFD7B5, a), -.13, .43, .13, .43, .13, .36, -.13, .36); // прорезь маски
        stroke(body, -.07, .395, -.03, .395, alpha(0x111111, a), 3f);
        stroke(body, .03, .395, .07, .395, alpha(0x111111, a), 3f);
        double wind = .05 * Math.sin(done * 40);
        poly(body, accent, -.1, .22, -.6, .34 + wind, -.55, .2 + wind, -.1, .14); // шарф
        poly(body, accent, -.17, -.08, .17, -.08, .17, -.15, -.17, -.15);
        double swing = 2.2 - 3 * dash; // катана
        stroke(body, .18, 0, .18 + Math.cos(swing) * .8, Math.sin(swing) * .8, alpha(0xE2E8F0, a), 4f);
        if (done > .42 && done < .75) { // след удара
            double slash = 1 - Math.abs(done - .55) / .2;
            stroke(p, -.8, .7, .8, -.6, alpha(0xFFFFFF, slash), 7f);
            stroke(p, -.6, .72, .9, -.4, alpha(color, slash * .8), 4f);
        }
    }

    private static void beam(Vec3d base, double width, int color, double a) {
        Vec3d n = base.subtract(eye), side = new Vec3d(-n.z, 0, n.x).normalize();
        for (int i = 0; i < 3; i++) {
            Vec3d half = side.multiply(width * (1 - i * .35));
            quad(base.subtract(half), base.add(half), base.add(half).add(0, 14, 0), base.subtract(half).add(0, 14, 0),
                    alpha(color, a * (.15 + i * .2)));
        }
    }

    private static void target(MinecraftClient mc, float tick) {
        LivingEntity t = Hud.lookTarget(mc);
        if (!Config.on("Target Ring") || t == null) return;
        Vec3d feet = t.getLerpedPos(tick);
        double r = t.getWidth() * .5 + .35, h = t.getHeight(), time = (System.currentTimeMillis() % 3_600_000) / 1000.0;
        int color = Config.color(Module.RING_COLOR);
        switch (Config.opt(Module.RING_STYLE)) {
            case 1 -> {
                for (int i = 0; i < 8; i++) glow(flat(feet, r * .7, time * 1.5 + i * Math.PI / 4, h + .3), .05, color, 1);
            }
            case 2, 4 -> {
                boolean atom = Config.opt(Module.RING_STYLE) == 4;
                for (int i = 0; i < 3; i++) for (int k = 0; k < 14; k++) {
                    double a = time * 3 - k * .12 + i * Math.PI * 2 / 3;
                    double y = atom ? h * .5 + Math.sin(a + i * 2.1) * r : h * (.25 + .25 * i);
                    glow(flat(feet, r, a, y), .06 * (1 - k / 16.0), color, 1 - k / 14.0);
                }
            }
            case 3 -> {
                for (int i = 0; i < 40; i++) {
                    double lat = Math.asin(-1 + 2 * (i + .5) / 40), a = i * 2.4 + time;
                    glow(flat(feet, r * 1.3 * Math.cos(lat), a, h * (.5 + .55 * Math.sin(lat))), .03, color, .9);
                }
            }
            default -> { // кольцо ходит вверх и вниз, за ним шлейф
                double y = h * (.5 + .5 * Math.sin(time * 2.5)), tail = -Math.cos(time * 2.5) * h * .25;
                for (int i = 0; i < 36; i++) {
                    double from = Math.PI * 2 * i / 36, to = Math.PI * 2 * (i + 1) / 36;
                    GizmoDrawing.line(flat(feet, r, from, y), flat(feet, r, to, y), color, 3f);
                    for (int k = 0; k < 4; k++) {
                        double low = y + tail * k / 4, high = y + tail * (k + 1) / 4;
                        quad(flat(feet, r, from, low), flat(feet, r, to, low), flat(feet, r, to, high),
                                flat(feet, r, from, high), alpha(color, .4 - k * .1));
                    }
                }
            }
        }
    }
}
