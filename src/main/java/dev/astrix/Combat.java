package dev.astrix;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;

/** Счётчики боя, компас и точка смерти. */
public final class Combat {
    private static int combo;
    private static double distance;
    private static long lastHit;
    static BlockPos death() {
        int y = Config.num("death.y", Integer.MIN_VALUE);
        var world = MinecraftClient.getInstance().world;
        if (world != null && !Config.text("death.dim", "").isEmpty()
                && !Config.text("death.dim", "").equals(world.getRegistryKey().getValue().toString())) return null;
        return y == Integer.MIN_VALUE ? null : new BlockPos(Config.num("death.x", 0), y, Config.num("death.z", 0));
    }
    private static boolean wasAttack;
    private static boolean wasDead;
    private static int alive;

    public static void hit(PlayerEntity player, LivingEntity target) {
        long now = System.currentTimeMillis();
        combo = now - lastHit < 3000 ? combo + 1 : 1;
        lastHit = now;
        var eye = player.getEyePos();
        var box = target.getBoundingBox();
        double dx = Math.max(0, Math.max(box.minX - eye.x, eye.x - box.maxX));
        double dy = Math.max(0, Math.max(box.minY - eye.y, eye.y - box.maxY));
        double dz = Math.max(0, Math.max(box.minZ - eye.z, eye.z - box.maxZ));
        distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public static void tick(MinecraftClient mc) {
        // комбо сбрасывается, если прошло 3 секунды или ударили тебя
        if (System.currentTimeMillis() - lastHit > 3000 || mc.player.hurtTime > 0) combo = 0;
        boolean attack = mc.currentScreen == null && mc.options.attackKey.isPressed();
        if (attack && !wasAttack && !(mc.targetedEntity instanceof LivingEntity)) combo = 0; // промах
        wasAttack = attack;
        boolean dead = mc.player.isDead();
        if (dead && !wasDead) {
            var at = mc.player.getBlockPos();
            Config.set("death.x", at.getX());
            Config.set("death.y", at.getY());
            Config.set("death.z", at.getZ());
            Config.setText("death.dim", mc.world.getRegistryKey().getValue().toString());
        }
        wasDead = dead;
        alive = dead ? 0 : alive + 1;
        BlockPos point = death();
        // дошёл до места: метка пропадает (не раньше 3 секунд после возрождения)
        if (point != null && alive > 60 && point.getSquaredDistance(mc.player.getBlockPos()) <= 9)
            Config.set("death.y", Integer.MIN_VALUE);
    }

    public static void render(DrawContext c, MinecraftClient mc, boolean preview) {
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        if (Config.on("Combat Stats")) {
            var inv = mc.player.getInventory();
            int totems = 0, potions = 0;
            for (int i = 0; i < inv.size(); i++) {
                var s = inv.getStack(i);
                if (s.isOf(Items.TOTEM_OF_UNDYING)) totems += s.getCount();
                if (s.isOf(Items.POTION) || s.isOf(Items.SPLASH_POTION) || s.isOf(Items.LINGERING_POTION)) potions += s.getCount();
            }
            List<String> lines = List.of("Комбо: " + combo, String.format("Дистанция: %.2f", distance),
                    "Тотемы: " + totems, "Зелья: " + potions);
            panel(c, mc, "combat", lines, w - 110, h / 3, Config.color(Module.COMBAT_COLOR));
        }
        if (Config.on("Compass")) {
            String[] sides = {"Юг", "Юго-запад", "Запад", "Северо-запад", "Север", "Северо-восток", "Восток", "Юго-восток"};
            float yaw = ((mc.player.getYaw() % 360) + 360) % 360;
            String text = sides[Math.round(yaw / 45) % 8] + "  " + (int) yaw + "°";
            panel(c, mc, "compass", List.of(text), w / 2 - 45, 26, Config.color());
        }
        BlockPos death = death();
        if (Config.on("Death Point") && (death != null || preview)) {
            String text = death == null ? Config.deathName() + ": 0 64 0" : Config.deathName() + ": " + death.getX() + " " + death.getY() + " "
                    + death.getZ() + " (" + (int) Math.sqrt(death.getSquaredDistance(mc.player.getBlockPos())) + " м) "
                    + arrow(mc, death);
            panel(c, mc, "death", new ArrayList<>(List.of(text)), 4, h - 40, Config.color(Module.DEATH_COLOR));
        }
    }

    /** Стрелка: куда повернуться, чтобы идти к точке. */
    private static String arrow(MinecraftClient mc, BlockPos to) {
        double yaw = Math.toDegrees(Math.atan2(-(to.getX() + .5 - mc.player.getX()), to.getZ() + .5 - mc.player.getZ()));
        double turn = ((yaw - mc.player.getYaw()) % 360 + 360) % 360;
        String[] arrows = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};
        return arrows[(int) Math.round(turn / 45) % 8];
    }

    private static void panel(DrawContext c, MinecraftClient mc, String key, List<String> lines,
                              int defX, int defY, int color) {
        int w = 60;
        for (String s : lines) w = Math.max(w, mc.textRenderer.getWidth(s) + 14);
        int h = lines.size() * 11 + 6;
        int[] at = Layout.place(c, key, w, h, defX, defY);
        Ui.panel(c, at[0], at[1], w, h, color);
        for (int i = 0; i < lines.size(); i++)
            c.drawTextWithShadow(mc.textRenderer, lines.get(i), at[0] + 7, at[1] + 5 + i * 11, -1);
    }
}
