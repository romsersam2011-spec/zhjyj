package dev.astrix.mixin;

import dev.astrix.Config;
import dev.astrix.FreeLook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;

@Mixin(Entity.class)
public class LookMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void astrix$freeLook(double dx, double dy, CallbackInfo ci) {
        if (!FreeLook.active || (Object) this != MinecraftClient.getInstance().player) return;
        FreeLook.yaw += (float) dx * .15f;
        FreeLook.pitch = Math.max(-90, Math.min(90, FreeLook.pitch + (float) dy * .15f));
        ci.cancel();
    }
}
