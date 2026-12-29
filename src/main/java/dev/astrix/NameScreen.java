package dev.astrix;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Ввод названия метки смерти. */
public class NameScreen extends Screen {
    public NameScreen() { super(Text.literal("Название метки")); }

    @Override
    protected void init() {
        TextFieldWidget field = new TextFieldWidget(textRenderer, width / 2 - 90, height / 2 - 12, 180, 20,
                Text.literal("Название"));
        field.setMaxLength(24);
        field.setText(Config.deathName());
        field.setChangedListener(s -> Config.setText("death.name", s));
        addDrawableChild(field);
        setInitialFocus(field);
        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close())
                .dimensions(width / 2 - 50, height / 2 + 16, 100, 20).build());
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.drawCenteredTextWithShadow(textRenderer, "Название метки", width / 2, height / 2 - 30, -1);
        super.render(c, mx, my, delta);
    }

    @Override
    public void close() { client.setScreen(new MenuScreen()); }
}
