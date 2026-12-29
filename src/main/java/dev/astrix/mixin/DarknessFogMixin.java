package dev.astrix.mixin;

import dev.astrix.Config;
import net.minecraft.client.render.fog.StatusEffectFogModifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(StatusEffectFogModifier.class)
public class DarknessFogMixin {
    @Inject(method = "shouldApply", at = @At("HEAD"), cancellable = true)
    private void astrix$noFog(CallbackInfoReturnable<Boolean> cir) {
        if (Config.on("No Darkness")) cir.setReturnValue(false);
    }
}
