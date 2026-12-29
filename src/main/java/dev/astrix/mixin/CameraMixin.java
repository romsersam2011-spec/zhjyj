package dev.astrix.mixin;

import dev.astrix.Config;
import dev.astrix.FreeLook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.client.render.Camera;

@Mixin(Camera.class)
public class CameraMixin {
    @ModifyVariable(method = "setRotation", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float astrix$yaw(float yaw) { return FreeLook.active ? FreeLook.yaw : yaw; }

    @ModifyVariable(method = "setRotation", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float astrix$pitch(float pitch) { return FreeLook.active ? FreeLook.pitch : pitch; }
}
