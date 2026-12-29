package dev.astrix.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.astrix.Background;
import dev.astrix.Config;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class ScreenMixin {
    @Inject(method = "renderPanoramaBackground", at = @At("HEAD"), cancellable = true)
    private void astrix$background(CallbackInfo ci, @Local(argsOnly = true) DrawContext context) {
        if (!Config.on("Background")) return;
        Background.render(context);
        ci.cancel();
    }
}
