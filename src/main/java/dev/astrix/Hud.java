package dev.astrix;

import java.util.ArrayDeque;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.lwjgl.glfw.GLFW;

public final class Hud {
    private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    private static final long START = System.currentTimeMillis();
    private static boolean wasDown;
    private static float shownHp = 1;

    /** Живое существо под прицелом, не за стеной. */
    public static LivingEntity lookTarget(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return null;
        double range = Double.parseDouble(Module.TARGET_RANGE.values()[Config.opt(Module.TARGET_RANGE)]);
        Vec3d eye = mc.player.getCameraPosVec(1);
        Vec3d end = eye.add(mc.player.getRotationVec(1).multiply(range));
        var block = mc.world.raycast(new RaycastContext(eye, end, RaycastContext.ShapeType.VISUAL,
                RaycastContext.FluidHandling.NONE, mc.player));
        double best = block.getType() == HitResult.Type.MISS ? range * range : eye.squaredDistanceTo(block.getPos());
        LivingEntity found = null;
        for (var e : mc.world.getEntities()) {
            if (e == mc.player || !(e instanceof LivingEntity l) || e instanceof ArmorStandEntity
                    || e.isInvisible() || !l.isAlive()) continue;
            var hit = e.getBoundingBox().raycast(eye, end);
            if (hit.isPresent() && eye.squaredDistanceTo(hit.get()) < best) {
                best = eye.squaredDistanceTo(hit.get());
                found = l;
            }
        }
        return found;
    }

    public static void render(DrawContext c, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        clicks(mc);
        Layout.BOXES.clear();
        boolean edit = mc.currentScreen instanceof HudEditScreen;
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        if (Config.on("Crosshair")) crosshair(c, mc, w / 2, h / 2);
        if (Config.on("Hit Marker")) marker(c, w / 2, h / 2);
        if (Config.on("Top HUD")) top(c, mc, w);
        if (Config.on("FPS")) chip(c, mc, "fps", mc.getCurrentFps() + " FPS", 4, 4);
        if (Config.on("Ping") && mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) chip(c, mc, "ping", entry.getLatency() + " ms", 60, 4);
        }
        if (Config.on("Biome")) mc.world.getBiome(mc.player.getBlockPos()).getKey()
                .ifPresent(k -> chip(c, mc, "biome", k.getValue().getPath(), w - 110, 4));
        if (Config.on("Keystrokes")) keys(c, mc, h);
        Notifications.render(c, mc, edit);
        Combat.render(c, mc, edit);
        if (Config.on("Target HUD")) {
            LivingEntity t = edit ? mc.player : lookTarget(mc);
            if (t != null) {
                int[] at = Layout.place(c, "target", 130, 44, w / 2 + 20, h / 2 + 12);
                target(c, mc, t, at[0], at[1]);
            }
        }
        if (Config.on("Armor Status")) Armor.render(c, mc, edit);
        if (Config.on("Potion Status")) Effects.render(c, mc, edit);
        if (Config.on("Session Timer")) {
            long s = (System.currentTimeMillis() - START) / 1000;
            String time = String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
            int tw = mc.textRenderer.getWidth(time) + 10;
            int[] at = Layout.place(c, "timer", tw, 16, 4, h - 20);
            Ui.panel(c, at[0], at[1], tw, 16);
            c.drawTextWithShadow(mc.textRenderer, time, at[0] + 5, at[1] + 4, -1);
        }
    }

    private static float barPos;
    private static long barTime;

    public static void hotbar(DrawContext c, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.player.isSpectator() || mc.options.hudHidden || !Config.on("Hotbar Glow")) return;
        long now = System.currentTimeMillis();
        float step = Math.min(1, (now - barTime) / 60f);
        barTime = now;
        barPos += (mc.player.getInventory().getSelectedSlot() - barPos) * step;
        int x = c.getScaledWindowWidth() / 2 - 91 + Math.round(barPos * 20), y = c.getScaledWindowHeight() - 22;
        int color = Config.color(Module.BAR_COLOR), rgb = color & 0xFFFFFF;
        c.fillGradient(x, y - 6, x + 22, y, rgb, 0x70000000 | rgb);
        c.fill(x + 1, y + 1, x + 21, y + 21, 0x40000000 | rgb);
        c.fill(x, y, x + 22, y + 1, color);
        c.fill(x, y + 21, x + 22, y + 22, color);
        c.fill(x, y + 1, x + 1, y + 21, color);
        c.fill(x + 21, y + 1, x + 22, y + 21, color);
    }

    private static void chip(DrawContext c, MinecraftClient mc, String key, String text, int x, int y) {
        int w = mc.textRenderer.getWidth(text) + 12;
        int[] at = Layout.place(c, key, w, 16, x, y);
        Ui.panel(c, at[0], at[1], w, 16);
        c.drawTextWithShadow(mc.textRenderer, text, at[0] + 6, at[1] + 4, -1);
    }

    /** Замкнутая фигура из отрезков; inner < 1 даёт звезду. */
    private static void shape(DrawContext c, int x, int y, int r, int points, double inner, int color) {
        int px = x, py = y - r;
        for (int i = 1; i <= points; i++) {
            double a = Math.PI * 2 * i / points - Math.PI / 2, len = i % 2 == 1 ? r * inner : r;
            int nx = x + (int) Math.round(Math.cos(a) * len), ny = y + (int) Math.round(Math.sin(a) * len);
            line(c, px, py, nx, ny, color);
            px = nx;
            py = ny;
        }
    }

    private static void line(DrawContext c, int x1, int y1, int x2, int y2, int color) {
        int n = Math.max(1, Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1)));
        for (int i = 0; i <= n; i++) {
            int x = x1 + Math.round((x2 - x1) * i / (float) n), y = y1 + Math.round((y2 - y1) * i / (float) n);
            c.fill(x, y, x + 1, y + 1, color);
        }
    }

    private static void ring(DrawContext c, int x, int y, int r, int color) {
        for (int i = 0; i < 48; i++) {
            double a = Math.PI * 2 * i / 48;
            int px = x + (int) Math.round(Math.cos(a) * r), py = y + (int) Math.round(Math.sin(a) * r);
            c.fill(px, py, px + 1, py + 1, color);
        }
    }

    private static void crosshair(DrawContext c, MinecraftClient mc, int x, int y) {
        if (!mc.options.getPerspective().isFirstPerson()) return;
        int color = Config.color(Module.CROSS_COLOR);
        int s = 3 + 2 * Config.opt(Module.CROSS_SIZE), g = 2 * Config.opt(Module.CROSS_GAP);
        if (Config.opt(Module.CROSS_DYNAMIC) == 0 && mc.player.getVelocity().horizontalLengthSquared() > .005) g += 2;
        int style = Config.opt(Module.CROSS_STYLE);
        switch (style) {
            case 1 -> c.fill(x - s / 4 - 1, y - s / 4 - 1, x + s / 4 + 1, y + s / 4 + 1, color);
            case 2 -> ring(c, x, y, s + g / 2, color);
            case 3 -> {
                int r = s / 2 + g / 2 + 1;
                line(c, x - r, y - r, x + r, y - r, color); line(c, x - r, y + r, x + r, y + r, color);
                line(c, x - r, y - r, x - r, y + r, color); line(c, x + r, y - r, x + r, y + r, color);
            }
            case 4 -> {
                for (int sx : new int[]{-1, 1}) for (int sy : new int[]{-1, 1})
                    line(c, x + sx * (g / 2 + 1), y + sy * (g / 2 + 1), x + sx * (g / 2 + s), y + sy * (g / 2 + s), color);
            }
            case 8 -> shape(c, x, y, s / 2 + g / 2 + 2, 4, 1, color);
            case 9 -> shape(c, x, y, s / 2 + g / 2 + 3, 3, 1, color);
            case 10 -> shape(c, x, y, s + g / 2 + 1, 10, .45, color);
            case 11 -> {
                for (int i = 0; i < 6; i++) {
                    double a = Math.PI / 3 * i;
                    line(c, x, y, x + (int) Math.round(Math.cos(a) * s), y + (int) Math.round(Math.sin(a) * s), color);
                }
            }
            case 6 -> { line(c, x, y, x - s, y + s, color); line(c, x, y, x + s, y + s, color); }
            default -> {
                line(c, x - g - s, y, x - g - 1, y, color); line(c, x + g + 1, y, x + g + s, y, color);
                line(c, x, y + g + 1, x, y + g + s, color);
                if (style != 5) line(c, x, y - g - s, x, y - g - 1, color);
                if (style == 7) c.fill(x, y, x + 1, y + 1, -1);
            }
        }
    }

    private static void marker(DrawContext c, int x, int y) {
        float t = (System.currentTimeMillis() - Astrix.lastHit) / 300f;
        if (t >= 1) return;
        int tint = Config.opt(Module.MARKER_COLOR) == 0 ? 0xFFFFFF : Config.color(Module.MARKER_COLOR) & 0xFFFFFF;
        int color = ((int) (255 * (1 - t)) << 24) | tint;
        int r = 5 + (int) (7 * t);
        switch (Config.opt(Module.MARKER_STYLE)) {
            case 1 -> ring(c, x, y, r + 3, color);
            case 2 -> {
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i + .4;
                    line(c, x + (int) (Math.cos(a) * r), y + (int) (Math.sin(a) * r),
                            x + (int) (Math.cos(a) * (r + 4)), y + (int) (Math.sin(a) * (r + 4)), color);
                }
            }
            case 3 -> {
                line(c, x - r, y, x, y - r, color); line(c, x, y - r, x + r, y, color);
                line(c, x + r, y, x, y + r, color); line(c, x, y + r, x - r, y, color);
            }
            default -> {
                for (int sx : new int[]{-1, 1}) for (int sy : new int[]{-1, 1})
                    line(c, x + sx * r, y + sy * r, x + sx * (r + 4), y + sy * (r + 4), color);
            }
        }
    }

    private static void target(DrawContext c, MinecraftClient mc, LivingEntity t, int x, int y) {
        float hp = t.getHealth(), max = Math.max(1, t.getMaxHealth());
        float part = Math.min(1, hp / max);
        shownHp += (part - shownHp) * .12f; // плавная полоска
        String name = t.getName().getString();
        String text = String.format("%.1f / %.0f ❤", hp, max);
        int hpColor = part > .6f ? 0xFF22C55E : part > .3f ? 0xFFF59E0B : 0xFFEF4444;
        int style = Config.opt(Module.TARGET_STYLE);
        int w = Math.max(style == 1 ? 90 : 130, mc.textRenderer.getWidth(name) + 16);
        if (style == 2) {
            c.drawTextWithShadow(mc.textRenderer, name + "  " + text, x, y, hpColor);
            return;
        }
        int height = style == 0 ? 44 : 26;
        Ui.panel(c, x, y, w, height, Config.color(Module.TARGET_COLOR));
        c.drawTextWithShadow(mc.textRenderer, name, x + 7, y + 6, -1);
        if (style == 0) c.drawTextWithShadow(mc.textRenderer, text + "   броня " + t.getArmor(), x + 7, y + 19, 0xFFCCCCCC);
        int by = y + height - 9, bw = w - 14;
        c.fill(x + 7, by, x + 7 + bw, by + 4, 0xFF33333D);
        c.fill(x + 7, by, x + 7 + (int) (bw * Math.min(1, shownHp)), by + 4, hpColor);
    }

    private static void clicks(MinecraftClient mc) {
        long now = System.currentTimeMillis();
        boolean down = mc.currentScreen == null && GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), 0) == 1;
        if (down && !wasDown) CLICKS.add(now);
        wasDown = down;
        while (!CLICKS.isEmpty() && now - CLICKS.peek() > 1000) CLICKS.poll();
    }

    private static void top(DrawContext c, MinecraftClient mc, int screen) {
        StringBuilder s = new StringBuilder("ASTRIX");
        if (Config.on("CPS")) s.append("  |  ").append(CLICKS.size()).append(" CPS");
        var pos = mc.player.getBlockPos();
        if (Config.on("XYZ")) s.append("  |  ").append(pos.getX()).append(' ').append(pos.getY()).append(' ').append(pos.getZ());
        int w = mc.textRenderer.getWidth(s.toString()) + 14;
        int[] at = Layout.place(c, "top", w, 17, (screen - w) / 2, 4);
        Ui.panel(c, at[0], at[1], w, 17, Config.color(Module.TOP_COLOR));
        c.drawTextWithShadow(mc.textRenderer, s.toString(), at[0] + 7, at[1] + 5, -1);
    }

    private static void key(DrawContext c, MinecraftClient mc, KeyBinding k, String label, int x, int y, int w) {
        Ui.round(c, x, y, w, 20, k.isPressed() ? Config.color(Module.KEYS_COLOR) : Ui.alpha() << 24 | 0x101018);
        c.drawCenteredTextWithShadow(mc.textRenderer, label, x + w / 2, y + 6, -1);
    }

    private static void keys(DrawContext c, MinecraftClient mc, int screenH) {
        var o = mc.options;
        int[] at = Layout.place(c, "keys", 64, 64, 6, screenH / 2);
        int x = at[0], y = at[1];
        key(c, mc, o.forwardKey, "W", x + 22, y, 20);
        key(c, mc, o.leftKey, "A", x, y + 22, 20);
        key(c, mc, o.backKey, "S", x + 22, y + 22, 20);
        key(c, mc, o.rightKey, "D", x + 44, y + 22, 20);
        key(c, mc, o.jumpKey, "SPACE", x, y + 44, 64);
    }
}
