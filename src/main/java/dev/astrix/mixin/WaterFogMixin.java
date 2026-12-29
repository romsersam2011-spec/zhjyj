package dev.astrix.mixin;

import dev.astrix.Config;
import dev.astrix.FreeLook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.client.render.fog.WaterFogModifier;

@Mixin(WaterFogModifier.class)
public class WaterFogMixin {
    @Inject(method = "shouldApply", at = @At("HEAD"), cancellable = true)
    private void astrix$clear(CallbackInfoReturnable<Boolean> cir) {
        if (Config.on("Clear Water")) cir.setReturnValue(false);
    }
}
