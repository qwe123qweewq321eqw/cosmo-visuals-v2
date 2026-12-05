package dev.cosmo.visuals.fx;

import net.minecraft.core.particles.ParticleOptions;

import java.util.concurrent.ThreadLocalRandom;

/** Particle shapes. Every method only calls Fx.spawn, so the budget always applies. */
public final class Shapes {
    private Shapes() {}

    /** flat ring on the XZ plane */
    public static void ring(double cx, double cy, double cz, double r, int n, int style, float t0, float size, double vy) {
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * i / n;
            ParticleOptions p = Fx.particle(style, t0 + (float) i / n, size);
            Fx.spawn(p, cx + Math.cos(a) * r, cy, cz + Math.sin(a) * r, 0.0, vy, 0.0);
        }
    }

    /** ball of particles flying outwards */
    public static void burst(double cx, double cy, double cz, int count, double speed, int style, float size) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        for (int i = 0; i < count; i++) {
            double theta = rnd.nextDouble() * Math.PI * 2.0;
            double cosPhi = rnd.nextDouble() * 2.0 - 1.0;
            double sinPhi = Math.sqrt(1.0 - cosPhi * cosPhi);
            double s = speed * (0.6 + rnd.nextDouble() * 0.4);
            Fx.spawn(Fx.particle(style, rnd.nextFloat(), size), cx, cy, cz,
                    sinPhi * Math.cos(theta) * s, cosPhi * s, sinPhi * Math.sin(theta) * s);
        }
    }

    /** five-point star that faces the viewer (yaw = viewer yaw in degrees) */
    public static void star(double cx, double cy, double cz, double outer, int style, float size, float yawDeg) {
        double inner = outer * 0.42;
        double yaw = Math.toRadians(yawDeg);
        double rx = -Math.cos(yaw), rz = -Math.sin(yaw);
        int perEdge = 5;
        for (int v = 0; v < 10; v++) {
            double a1 = Math.PI / 2 + Math.PI * 2.0 * v / 10.0;
            double a2 = Math.PI / 2 + Math.PI * 2.0 * (v + 1) / 10.0;
            double r1 = (v % 2 == 0) ? outer : inner;
            double r2 = ((v + 1) % 2 == 0) ? outer : inner;
            double x1 = Math.cos(a1) * r1, y1 = Math.sin(a1) * r1;
            double x2 = Math.cos(a2) * r2, y2 = Math.sin(a2) * r2;
            for (int k = 0; k < perEdge; k++) {
                double f = k / (double) perEdge;
                double lx = x1 + (x2 - x1) * f;
                double ly = y1 + (y2 - y1) * f;
                Fx.spawn(Fx.particle(style, (v * perEdge + k) / 50.0f, size),
                        cx + rx * lx, cy + ly, cz + rz * lx, lx * 0.01, ly * 0.01, 0.0);
            }
        }
    }

    /** heart that faces the viewer */
    public static void heart(double cx, double cy, double cz, double scale, int style, float size, float yawDeg) {
        double yaw = Math.toRadians(yawDeg);
        double rx = -Math.cos(yaw), rz = -Math.sin(yaw);
        int n = 30;
        for (int i = 0; i < n; i++) {
            double t = Math.PI * 2.0 * i / n;
            double hx = 16.0 * Math.pow(Math.sin(t), 3);
            double hy = 13.0 * Math.cos(t) - 5.0 * Math.cos(2 * t) - 2.0 * Math.cos(3 * t) - Math.cos(4 * t);
            double lx = hx / 18.0 * scale;
            double ly = hy / 18.0 * scale;
            Fx.spawn(Fx.particle(style, (float) i / n, size),
                    cx + rx * lx, cy + ly, cz + rz * lx, 0.0, 0.01, 0.0);
        }
    }

    /** jagged vertical bolt from above down to (cx, cy, cz) */
    public static void lightning(double cx, double cy, double cz, double height, int style, float size) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        double x = cx, z = cz;
        double step = 0.28;
        int segs = (int) (height / step);
        for (int k = 0; k <= segs; k++) {
            double y = cy + height - k * step;
            x += (rnd.nextDouble() - 0.5) * 0.35;
            z += (rnd.nextDouble() - 0.5) * 0.35;
            // pull the bolt back to the target as it gets closer
            double pull = 1.0 - (double) k / segs;
            x = cx + (x - cx) * (0.6 + 0.4 * pull);
            z = cz + (z - cz) * (0.6 + 0.4 * pull);
            Fx.spawn(Fx.particle(style, k / (float) Math.max(1, segs), size), x, y, z, 0.0, 0.0, 0.0);
        }
    }

    /** one helix point pair at the given progress (0..1) */
    public static void helixStep(double cx, double cy, double cz, double r, double height,
                                 double turns, double progress, int style, float size) {
        double a = progress * turns * Math.PI * 2.0;
        double y = cy + progress * height;
        for (int k = 0; k < 2; k++) {
            double ang = a + k * Math.PI;
            Fx.spawn(Fx.particle(style, (float) progress + k * 0.5f, size),
                    cx + Math.cos(ang) * r, y, cz + Math.sin(ang) * r, 0.0, 0.0, 0.0);
        }
    }
}
