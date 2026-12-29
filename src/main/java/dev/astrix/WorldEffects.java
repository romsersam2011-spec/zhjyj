package dev.astrix;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

/** Обводка блока и космос на небе, нарисованные линиями и точками в мире. */
public final class WorldEffects {
    public static void register() {
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.world == null || mc.player == null) return;
            if (Config.on("Block Outline") && !mc.options.hudHidden) outline(mc);
            if (Config.on("Space Sky") && mc.world.getRegistryKey() == net.minecraft.world.World.OVERWORLD) {
                if (Config.opt(Module.SKY_STYLE) == 3) RealSky.render(mc);
                else Sky.render(mc);
            }
            Fx.render(mc);
        });
    }

    private static void outline(MinecraftClient mc) {
        if (!(mc.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        var pos = hit.getBlockPos();
        var shape = mc.world.getBlockState(pos).getOutlineShape(mc.world, pos);
        if (shape.isEmpty()) return;
        Box box = shape.getBoundingBox().offset(pos).expand(.003);
        int color = Config.color(Module.OUTLINE_COLOR), fill = 0x40000000 | color & 0xFFFFFF;
        DrawStyle style = switch (Config.opt(Module.OUTLINE_STYLE)) {
            case 1 -> DrawStyle.stroked(color, 2.5f);
            case 2 -> DrawStyle.stroked(color, 6f);
            default -> DrawStyle.filledAndStroked(color, 2.5f, fill);
        };
        GizmoDrawing.box(box, style);
    }
}
