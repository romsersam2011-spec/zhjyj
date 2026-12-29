package dev.astrix;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Своё главное меню; настройки и остальное доступны через обычное. */
public class TitleMenu extends Screen {
    private static boolean vanilla;

    public TitleMenu() { super(Text.literal("ASTRIX")); }

    public static void replaceVanilla(MinecraftClient mc) {
        if (!vanilla && Config.on("Astrix Main Menu") && mc.currentScreen instanceof TitleScreen
                && mc.getOverlay() == null) mc.setScreen(new TitleMenu());
    }

    private void button(String label, int row, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
                .dimensions(width / 2 - 90, height / 2 - 20 + row * 24, 180, 20).build());
    }

    @Override
    protected void init() {
        button("Одиночная игра", 0, () -> client.setScreen(new SelectWorldScreen(this)));
        button("Сетевая игра", 1, () -> client.setScreen(new MultiplayerScreen(this)));
        button("Обычное меню и настройки", 2, () -> {
            vanilla = true;
            client.setScreen(new TitleScreen());
        });
        button("Выйти из игры", 3, () -> client.scheduleStop());
    }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float delta) {
        Background.render(c);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.getMatrices().pushMatrix();
        c.getMatrices().translate(width / 2f, height / 2f - 70);
        c.getMatrices().scale(4, 4);
        c.drawCenteredTextWithShadow(textRenderer, "ASTRIX", 0, 0, Config.color());
        c.getMatrices().popMatrix();
        c.drawCenteredTextWithShadow(textRenderer, "V I S U A L S", width / 2, height / 2 - 34, 0xFFBBBBCC);
        Doll.flat(c, width / 2 - 150, height / 2 - 20, mx, my);
        super.render(c, mx, my, delta);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
