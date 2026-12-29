package dev.astrix;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.SimpleOption;

/** Меняет настройки графики и возвращает прежние при выключении. */
public final class Optimizer {
    public static void apply(MinecraftClient mc) {
        var o = mc.options;
        swap("No Clouds", o.getCloudRenderMode(), CloudRenderMode.OFF,
                v -> v.ordinal(), i -> CloudRenderMode.values()[i]);
        swap("No Entity Shadows", o.getEntityShadows(), false, v -> v ? 1 : 0, i -> i == 1);
        swap("No VSync", o.getEnableVsync(), false, v -> v ? 1 : 0, i -> i == 1);
        swap("Fast Biomes", o.getBiomeBlendRadius(), 0, v -> v, i -> i);
        swap("Near Entities", o.getEntityDistanceScaling(), 0.5,
                v -> (int) Math.round(v * 100), i -> i / 100.0);
        swap("No Hurt Cam", o.getDamageTiltStrength(), 0.0,
                v -> (int) Math.round(v * 100), i -> i / 100.0);
        swap("No Darkness", o.getDarknessEffectScale(), 0.0,
                v -> (int) Math.round(v * 100), i -> i / 100.0);
        swap("No Nausea", o.getDistortionEffectScale(), 0.0,
                v -> (int) Math.round(v * 100), i -> i / 100.0);
        o.write();
    }

    private static <T> void swap(String name, SimpleOption<T> option, T fast,
                                 java.util.function.ToIntFunction<T> save, java.util.function.IntFunction<T> load) {
        String key = "old." + name;
        int old = Config.num(key, -1);
        if (Config.on(name) && old < 0) {
            Config.set(key, save.applyAsInt(option.getValue()));
            option.setValue(fast);
        } else if (!Config.on(name) && old >= 0) {
            option.setValue(load.apply(old));
            Config.set(key, -1);
        }
    }
}
