package dev.astrix.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.astrix.Config;
import dev.astrix.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @org.spongepowered.asm.mixin.Unique
    private static float value(Module.Opt o) {
        return Float.parseFloat(o.values()[Config.opt(o)]);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void astrix$before(CallbackInfo ci, @Local(argsOnly = true) MatrixStack matrices,
                               @Local(argsOnly = true) Hand hand) {
        matrices.push();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        if (Config.on("View Model")) {
            float arm = (mc.player.getMainArm() == Arm.RIGHT) == (hand == Hand.MAIN_HAND) ? 1 : -1;
            float size = value(Module.VM_SCALE);
            matrices.translate((.56f + value(Module.VM_X)) * arm, -.52f + value(Module.VM_Y), -.72f + value(Module.VM_Z));
            matrices.scale(size, size, size);
            matrices.translate(-.56f * arm, .52f, .72f);
        }
        if (hand != Hand.MAIN_HAND || !Config.on("Swing Animation")) return;
        float swing = mc.player.getHandSwingProgress(mc.getRenderTickCounter().getTickProgress(false));
        if (swing <= 0) return;
        float s = (float) Math.sin(swing * Math.PI) * (.5f + .5f * Config.opt(Module.SWING_POWER));
        float side = mc.player.getMainArm() == Arm.RIGHT ? 1 : -1;
        matrices.translate(.56f * side, -.52f, -.72f); // крутим вокруг руки
        switch (Config.opt(Module.SWING_STYLE)) {
            case 1 -> matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-360 * swing));
            case 2 -> matrices.translate(0, .05f * s, -.45f * s);
            case 3 -> {
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(45 * s * side));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(45 * s * side));
            }
            case 4 -> matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(70 * s * side));
            case 5 -> {
                matrices.translate(0, .25f * s, 0);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-100 * s));
            }
            case 6 -> {
                matrices.translate(-.35f * s * side, 0, 0);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(70 * s * side));
            }
            case 7 -> matrices.scale(1 + .35f * s, 1 + .35f * s, 1 + .35f * s);
            default -> matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-60 * s));
        }
        matrices.translate(-.56f * side, .52f, .72f);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void astrix$after(CallbackInfo ci, @Local(argsOnly = true) MatrixStack matrices) {
        matrices.pop();
    }
}
