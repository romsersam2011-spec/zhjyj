package dev.astrix.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.astrix.Zoom;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameRenderer.class)
public class ZoomMixin {
    @ModifyReturnValue(method = "getFov", at = @At("RETURN"))
    private float astrix$zoom(float fov) {
        return fov / Zoom.factor();
    }
}
