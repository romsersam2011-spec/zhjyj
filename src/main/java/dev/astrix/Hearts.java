package dev.astrix;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Ниже 30% здоровья: хардкорные трясущиеся сердца. */
public final class Hearts {
    public static boolean render(DrawContext c) {
        var p = MinecraftClient.getInstance().player;
        if (p == null || !Config.on("Low HP Hearts") || p.getHealth() >= p.getMaxHealth() * .3f) return false;
        int hp = (int) Math.ceil(p.getHealth()), count = (int) Math.ceil(p.getMaxHealth() / 2);
        int gold = (int) Math.ceil(p.getAbsorptionAmount() / 2);
        for (int i = 0; i < count + gold; i++) {
            int x = c.getScaledWindowWidth() / 2 - 91 + i % 10 * 8;
            int y = c.getScaledWindowHeight() - 39 - i / 10 * 10 + (int) (Math.random() * 4) - 2;
            draw(c, "container_hardcore", x, y);
            if (i >= count) draw(c, "absorbing_hardcore_full", x, y);
            else if (i * 2 + 1 < hp) draw(c, "hardcore_full", x, y);
            else if (i * 2 + 1 == hp) draw(c, "hardcore_half", x, y);
        }
        return true;
    }

    private static void draw(DrawContext c, String name, int x, int y) {
        c.drawGuiTexture(RenderPipelines.GUI_TEXTURED, Identifier.ofVanilla("hud/heart/" + name), x, y, 9, 9);
    }
}
