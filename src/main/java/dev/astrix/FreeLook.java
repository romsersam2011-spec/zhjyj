package dev.astrix;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;

/** Камера крутится вокруг игрока, а сам игрок не поворачивается. */
public final class FreeLook {
    public static KeyBinding key;
    public static boolean active;
    public static float yaw, pitch;
    private static Perspective before;

    public static void tick(MinecraftClient mc) {
        boolean want = Config.on("Free Look") && key.isPressed() && mc.currentScreen == null;
        if (want && !active) {
            before = mc.options.getPerspective();
            yaw = mc.player.getYaw();
            pitch = mc.player.getPitch();
            mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        } else if (!want && active) mc.options.setPerspective(before);
        active = want;
    }
}
