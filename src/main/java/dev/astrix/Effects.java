package dev.astrix;

import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Панель эффектов зелий: иконка, таймер, полоска остатка. */
public final class Effects {
    private record Row(String key, Identifier icon, String name, int ticks, boolean infinite, int color) {}

    /** Самая большая длительность каждого эффекта: от неё считается полоска. */
    private static final Map<String, Integer> MAX = new HashMap<>();
    public static int width = 130, height = 30;

    private static List<Row> rows(MinecraftClient mc, boolean preview) {
        List<Row> list = new ArrayList<>();
        for (var e : mc.player.getStatusEffects()) {
            var key = e.getEffectType().getKey().orElse(null);
            if (key == null || !e.shouldShowIcon()) continue;
            Identifier id = key.getValue();
            String name = e.getEffectType().value().getName().getString();
            if (e.getAmplifier() > 0) name += " " + (e.getAmplifier() + 1);
            list.add(new Row(id.toString(), Identifier.of(id.getNamespace(), "mob_effect/" + id.getPath()),
                    name, e.getDuration(), e.isInfinite(),
                    0xFF000000 | e.getEffectType().value().getColor()));
        }
        MAX.keySet().retainAll(list.stream().map(Row::key).toList());
        if (list.isEmpty() && preview) { // пример, чтобы было что двигать
            list.add(new Row("p1", Identifier.ofVanilla("mob_effect/speed"), "Скорость 2", 1800, false, 0xFF33EBFF));
            list.add(new Row("p2", Identifier.ofVanilla("mob_effect/strength"), "Сила", 160, false, 0xFFFFC700));
        }
        list.sort(Comparator.comparingInt(Row::ticks));
        return list;
    }

    public static void render(DrawContext c, MinecraftClient mc, boolean preview) {
        List<Row> list = rows(mc, preview);
        if (list.isEmpty()) return;
        boolean compact = Config.opt(Module.FX_STYLE) == 1;
        int rowH = compact ? 18 : 28;
        width = compact ? 100 : 130;
        for (Row r : list) {
            int need = mc.textRenderer.getWidth(compact ? time(r) : r.name()) + (compact ? 34 : 36);
            if (!compact) need += mc.textRenderer.getWidth(time(r)) + 8;
            width = Math.max(width, need);
        }
        if (compact) width = 66;
        height = list.size() * (rowH + 2) - 2;
        int[] at = Layout.place(c, "fx", width, height, 10, (c.getScaledWindowHeight() / 7));
        int x = at[0], y = at[1];
        for (Row r : list) {
            int max = MAX.merge(r.key(), r.ticks(), Math::max);
            float left = r.infinite() ? 1 : Math.min(1, r.ticks() / (float) Math.max(1, max));
            boolean ending = !r.infinite() && r.ticks() < 200;
            int timeColor = ending && System.currentTimeMillis() / 300 % 2 == 0 ? 0xFFEF4444 : 0xFFDDDDEE;
            Ui.panel(c, x, y, width, rowH, Config.color(Module.FX_COLOR));
            int size = compact ? 14 : 18;
            c.drawGuiTexture(RenderPipelines.GUI_TEXTURED, r.icon(), x + 5, y + (rowH - size) / 2 - (compact ? 0 : 1), size, size);
            if (compact) {
                c.drawTextWithShadow(mc.textRenderer, time(r), x + 24, y + 5, timeColor);
            } else {
                c.drawTextWithShadow(mc.textRenderer, r.name(), x + 28, y + 8, -1);
                c.drawTextWithShadow(mc.textRenderer, time(r), x + width - 7 - mc.textRenderer.getWidth(time(r)), y + 8, timeColor);
            }
            c.fill(x + 4, y + rowH - 3, x + 4 + (int) ((width - 8) * left), y + rowH - 1, r.color());
            y += rowH + 2;
        }
    }

    private static String time(Row r) {
        if (r.infinite()) return "∞";
        int s = r.ticks() / 20;
        return String.format("%d:%02d", s / 60, s % 60);
    }
}
