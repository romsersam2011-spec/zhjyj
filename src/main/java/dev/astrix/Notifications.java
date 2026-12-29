package dev.astrix;

import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;

/** Всплывающие предупреждения; каждое показывается один раз, пока проблема не исчезнет. */
public final class Notifications {
    private record Note(String text, long until) {}
    private static final List<Note> NOTES = new ArrayList<>();
    private static Set<String> active = new HashSet<>();

    public static void tick(MinecraftClient mc) {
        Map<String, String> now = new LinkedHashMap<>();
        for (var slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            var s = mc.player.getEquippedStack(slot);
            if (s.isDamageable() && s.getMaxDamage() - s.getDamage() <= s.getMaxDamage() / 10)
                now.put("a" + slot, "Почти сломалось: " + s.getName().getString());
        }
        for (var e : mc.player.getStatusEffects()) {
            if (e.shouldShowIcon() && !e.isInfinite() && e.getDuration() < 200) {
                String name = e.getEffectType().value().getName().getString();
                now.put("e" + name, "Заканчивается: " + name);
            }
        }
        if (Config.on("Notifications")) now.forEach((key, text) -> {
            if (!active.contains(key)) NOTES.add(new Note(text, System.currentTimeMillis() + 3000));
        });
        active = new HashSet<>(now.keySet());
    }

    public static void render(DrawContext c, MinecraftClient mc, boolean preview) {
        NOTES.removeIf(n -> n.until() < System.currentTimeMillis());
        if (!Config.on("Notifications")) return;
        List<String> lines = new ArrayList<>(NOTES.stream().map(Note::text).toList());
        if (preview && lines.isEmpty()) lines.add("Пример уведомления");
        if (lines.isEmpty()) return;
        int w = 100;
        for (String s : lines) w = Math.max(w, mc.textRenderer.getWidth(s) + 16);
        int[] at = Layout.place(c, "notes", w, lines.size() * 20 - 2, c.getScaledWindowWidth() - w - 4, 30);
        int y = at[1];
        for (String s : lines) {
            Ui.panel(c, at[0], y, w, 18, 0xFFF59E0B);
            c.drawTextWithShadow(mc.textRenderer, s, at[0] + 8, y + 5, -1);
            y += 20;
        }
    }
}
