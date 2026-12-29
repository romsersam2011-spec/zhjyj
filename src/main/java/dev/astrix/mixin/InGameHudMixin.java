package dev.astrix.mixin;

import dev.astrix.Config;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderNauseaOverlay", at = @At("HEAD"), cancellable = true)
    private void astrix$noNausea(CallbackInfo ci) {
        if (Config.on("No Nausea")) ci.cancel();
    }

    @Inject(method = "renderVignetteOverlay", at = @At("HEAD"), cancellable = true)
    private void astrix$noVignette(CallbackInfo ci) {
        if (Config.on("No Darkness")) ci.cancel();
    }
}
