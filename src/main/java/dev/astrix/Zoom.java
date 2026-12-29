package dev.astrix;

import net.minecraft.client.MinecraftClient;

public final class Zoom {
    private static float current = 1, extra = 0;
    private static long last;

    private static boolean held() {
        return Config.on("Zoom") && Astrix.zoomKey.isPressed() && MinecraftClient.getInstance().currentScreen == null;
    }

    /** Во сколько раз приблизить сейчас (плавно). */
    public static float factor() {
        long now = System.currentTimeMillis();
        float step = Math.min(1, (now - last) / 90f);
        last = now;
        if (!held()) extra = 0;
        float goal = held() ? Math.max(1.5f, 2 * (Config.opt(Module.ZOOM_LEVEL) + 1) + extra) : 1;
        current += (goal - current) * step;
        return current;
    }

    public static boolean scroll(double amount) {
        if (!held()) return false;
        extra = (float) Math.max(-6, Math.min(12, extra + amount));
        return true;
    }
}
