package dev.astrix;

/** Плавный шум для туманностей. */
public final class Noise {
    private static double hash(int x, int y, int z) {
        int h = x * 374761393 + y * 668265263 + z * 1440662683;
        h = (h ^ h >>> 13) * 1274126177;
        return ((h ^ h >>> 16) & 0xFFFF) / 65535.0;
    }

    private static double mix(double a, double b, double t) { return a + (b - a) * t; }

    private static double value(double x, double y, double z) {
        int ix = (int) Math.floor(x), iy = (int) Math.floor(y), iz = (int) Math.floor(z);
        double fx = x - ix, fy = y - iy, fz = z - iz;
        fx *= fx * (3 - 2 * fx);
        fy *= fy * (3 - 2 * fy);
        fz *= fz * (3 - 2 * fz);
        double low = mix(mix(hash(ix, iy, iz), hash(ix + 1, iy, iz), fx),
                mix(hash(ix, iy + 1, iz), hash(ix + 1, iy + 1, iz), fx), fy);
        double high = mix(mix(hash(ix, iy, iz + 1), hash(ix + 1, iy, iz + 1), fx),
                mix(hash(ix, iy + 1, iz + 1), hash(ix + 1, iy + 1, iz + 1), fx), fy);
        return mix(low, high, fz);
    }

    public static double fbm(double x, double y, double z) {
        double sum = 0, amp = .5;
        for (int i = 0; i < 4; i++) {
            sum += value(x, y, z) * amp;
            x *= 2.03;
            y *= 2.03;
            z *= 2.03;
            amp *= .5;
        }
        return sum / .9375;
    }
}
