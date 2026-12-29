package dev.astrix.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.astrix.Zoom;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    private void astrix$zoomScroll(CallbackInfo ci, @Local(argsOnly = true, ordinal = 1) double vertical) {
        if (Zoom.scroll(vertical)) ci.cancel();
    }
}
