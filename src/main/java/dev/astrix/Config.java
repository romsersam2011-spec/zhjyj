package dev.astrix;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    public static final int[] COLORS = {0xA78BFA, 0xFF6B81, 0x60A5FA, 0x6EE7B7, 0xFDBA74, 0xF472B6, 0xF4F4F5, 0xDBEAFE, 0xFCE7F3, 0xD4D4D8};
    /** Второй цвет градиента для каждой темы. */
    private static final int[] SECOND = {0xF0ABFC, 0xFFB199, 0x67E8F9, 0xA7F3D0, 0xFDE68A, 0xC084FC, 0xB8B8C4, 0x93C5FD, 0xF9A8D4, 0xFFFFFF};
    private static final Properties P = new Properties();
    private static final Path DIR = FabricLoader.getInstance().getConfigDir();
    private static final Path ACTIVE = DIR.resolve("astrix-profile.txt");
    private static int profile = 1;
    private static Path FILE = file(1);

    private static Path file(int n) { return DIR.resolve(n == 1 ? "astrix.properties" : "astrix-" + n + ".properties"); }
    public static int profile() { return profile; }

    /** Переключает на следующий профиль; новый профиль начинается с копии текущего. */
    public static void nextProfile() {
        save();
        Properties keep = new Properties();
        for (String k : P.stringPropertyNames()) if (k.startsWith("old.")) keep.setProperty(k, P.getProperty(k));
        profile = profile % 3 + 1;
        FILE = file(profile);
        if (Files.exists(FILE)) { P.clear(); read(); }
        P.stringPropertyNames().stream().filter(k -> k.startsWith("old.")).toList().forEach(P::remove);
        P.putAll(keep);
        save();
        try { Files.writeString(ACTIVE, "" + profile); }
        catch (IOException e) { System.err.println("ASTRIX: profile save failed: " + e); }
    }

    public static void load() {
        try { if (Files.exists(ACTIVE)) profile = Math.max(1, Math.min(3, Integer.parseInt(Files.readString(ACTIVE).trim()))); }
        catch (IOException | NumberFormatException e) { profile = 1; }
        FILE = file(profile);
        read();
    }
    private static void read() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) { P.load(r); }
        catch (IOException e) { System.err.println("ASTRIX: config read failed: " + e); }
    }
    private static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) { P.store(w, "ASTRIX VISUALS"); }
        catch (IOException e) { System.err.println("ASTRIX: config save failed: " + e); }
    }
    public static String text(String key, String def) { return P.getProperty(key, def); }
    public static void setText(String key, String value) { P.setProperty(key, value); save(); }
    public static String deathName() {
        String name = text("death.name", "Смерть").trim();
        return name.isEmpty() ? "Смерть" : name;
    }
    public static void set(String key, int value) { P.setProperty(key, "" + value); save(); }
    public static int num(String key, int def) {
        try { return Integer.parseInt(P.getProperty(key, "" + def)); }
        catch (NumberFormatException e) { return def; }
    }
    private static final java.util.Set<String> DEFAULT_OFF = java.util.Set.of(
            "FullBright", "Space Sky", "Free Look", "Clear Water", "View Model", "Time Changer", "No Weather", "Hit Sound", "No Hurt Cam", "No Fire", "No Darkness", "No Nausea", "No Clouds", "No Entity Shadows", "No VSync", "Fast Biomes", "Near Entities");
    public static boolean on(String name) {
        return Boolean.parseBoolean(P.getProperty(name, "" + !DEFAULT_OFF.contains(name)));
    }
    public static void toggle(String name) { P.setProperty(name, "" + !on(name)); save(); }
    public static int opt(Module.Opt o) { return Math.floorMod(num(o.key(), o.def()), o.values().length); }
    public static void cycle(Module.Opt o, int step) {
        P.setProperty(o.key(), "" + Math.floorMod(opt(o) + step, o.values().length)); save();
    }
    public static int colorIndex() { return Math.floorMod(num("color", 0), COLORS.length); }
    public static void setColor(int i) { P.setProperty("color", "" + i); save(); }
    public static int color() { return gradient(colorIndex()); }
    /** Мягкий перелив между двумя цветами темы. */
    private static int gradient(int i) {
        double k = .5 + .5 * Math.sin(System.currentTimeMillis() % 6283185 / 700.0);
        int a = COLORS[i], b = SECOND[i], out = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int x = a >> shift & 255, y = b >> shift & 255;
            out |= (int) (x + (y - x) * k) << shift;
        }
        return out;
    }
    /** Свой цвет функции: 0 = общий, 9 = радуга. */
    public static int color(Module.Opt o) {
        int i = opt(o);
        if (i == 0) return color();
        if (i == 9) return 0xFF000000 | java.awt.Color.HSBtoRGB(System.currentTimeMillis() % 4000 / 4000f, .7f, 1f);
        if (i == 7) return 0xFFFFFFFF;
        if (i == 8) return 0xFF22D3EE;
        return gradient(i >= 10 ? i - 4 : i - 1);
    }
}
