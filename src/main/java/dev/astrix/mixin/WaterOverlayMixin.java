package dev.astrix.mixin;

import dev.astrix.Config;
import dev.astrix.FreeLook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;

@Mixin(InGameOverlayRenderer.class)
public class WaterOverlayMixin {
    @Inject(method = "renderUnderwaterOverlay", at = @At("HEAD"), cancellable = true)
    private static void astrix$clear(CallbackInfo ci) {
        if (Config.on("Clear Water")) ci.cancel();
    }
}
