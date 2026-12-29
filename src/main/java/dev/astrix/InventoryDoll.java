package dev.astrix;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.screen.PlayerScreenHandler;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;

/** В обычном инвентаре игра сама рисует персонажа, поэтому добавляем его только в остальные окна. */
public final class InventoryDoll {
    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof HandledScreen<?> handled) || screen instanceof CreativeInventoryScreen) return;
            ScreenEvents.afterRender(screen).register((s, context, mouseX, mouseY, delta) -> {
                if (!Config.on("Inventory Doll") || client.player == null) return;
                var handler = handled.getScreenHandler();
                ItemStack item = handler instanceof CraftingScreenHandler || handler instanceof PlayerScreenHandler
                        ? handler.getSlot(0).getStack() : ItemStack.EMPTY;
                if (item.isEmpty()) item = handler.getCursorStack();
                if (screen instanceof InventoryScreen && item.isEmpty()) return;
                int x = 6, y = height / 2 - 50;
                Ui.panel(context, x, y, 56, 100);
                var equip = item.get(DataComponentTypes.EQUIPPABLE);
                EquipmentSlot slot = equip != null ? equip.slot() : EquipmentSlot.MAINHAND;
                ItemStack old = client.player.getEquippedStack(slot);
                // примеряем только на время отрисовки и сразу возвращаем
                if (!item.isEmpty()) client.player.equipStack(slot, item.copy());
                InventoryScreen.drawEntity(context, x + 2, y + 4, x + 54, y + 96, 38, 0.0625f, mouseX, mouseY, client.player);
                if (!item.isEmpty()) client.player.equipStack(slot, old);
            });
        });
    }
}
