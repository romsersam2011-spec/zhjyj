package dev.astrix;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Панель брони: предмет, прочность и полоска. */
public final class Armor {
    public static int width = 58, height = 82;

    public static void render(DrawContext c, MinecraftClient mc, boolean preview) {
        List<ItemStack> items = new ArrayList<>();
        for (var slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            var stack = mc.player.getEquippedStack(slot);
            if (!stack.isEmpty()) items.add(stack);
        }
        if (items.isEmpty()) {
            if (!preview) return;
            items = List.of(new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_CHESTPLATE),
                    new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.DIAMOND_BOOTS));
        }
        boolean row = Config.opt(Module.ARMOR_LAYOUT) == 1;
        int cw = row ? 30 : 58, ch = row ? 32 : 20;
        width = row ? items.size() * (cw + 2) - 2 : cw;
        height = row ? ch : items.size() * (ch + 2) - 2;
        int[] at = Layout.place(c, "armor", width, height, (c.getScaledWindowWidth() - width - 4), (c.getScaledWindowHeight() * 3 / 4 - height / 2));
        int x = at[0], y = at[1];
        for (var stack : items) {
            Ui.panel(c, x, y, cw, ch, Config.color(Module.ARMOR_COLOR));
            int ix = row ? x + 7 : x + 3, iy = y + 2;
            c.drawItem(stack, ix, iy);
            if (stack.isDamageable()) {
                int max = stack.getMaxDamage(), left = max - stack.getDamage();
                float part = left / (float) max;
                int color = part > .6f ? 0xFF22C55E : part > .3f ? 0xFFF59E0B : 0xFFEF4444;
                String text = Config.opt(Module.ARMOR_TEXT) == 1 ? Math.round(part * 100) + "%" : "" + left;
                if (row) c.drawCenteredTextWithShadow(mc.textRenderer, text, x + cw / 2, y + 20, color);
                else c.drawTextWithShadow(mc.textRenderer, text, x + 23, y + 6, color);
                c.fill(x + 3, y + ch - 3, x + 3 + (int) ((cw - 6) * part), y + ch - 1, color);
            }
            if (row) x += cw + 2; else y += ch + 2;
        }
    }
}
