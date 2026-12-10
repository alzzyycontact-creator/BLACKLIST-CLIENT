/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.render.effect.weapon;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.TrailGeometry;
import com.blacklist.render.effect.weapon.WeaponTrailHistory;
import java.util.List;
import net.minecraft.util.math.Vec3d;

public final class WeaponTrailGeometry {
    public static Frame prepare(List<WeaponTrailHistory.Sample> list, double d, Parameters parameters) {
        if (list.size() < 2 || d - list.getLast().time() >= parameters.duration) {
            return Frame.EMPTY;
        }
        int n = parameters.smoothing ? Math.clamp((long)parameters.subdivisions, 1, 4) : 1;
        Mesh mesh = new Mesh(list.size() * n * 12);
        Mesh mesh2 = new Mesh(list.size() * n * 20 + list.size() * 4);
        for (int i = 1; i < list.size(); ++i) {
            int n2;
            WeaponTrailHistory.Sample sample = list.get(i - 1);
            WeaponTrailHistory.Sample sample2 = list.get(i);
            if (sample.stroke() != sample2.stroke() || sample.tip().squaredDistanceTo(sample2.tip()) < 1.0E-9) continue;
            WeaponTrailHistory.Sample sample3 = i > 1 && list.get(i - 2).stroke() == sample.stroke() ? list.get(i - 2) : sample;
            WeaponTrailHistory.Sample sample4 = i + 1 < list.size() && list.get(i + 1).stroke() == sample.stroke() ? list.get(i + 1) : sample2;
            for (n2 = i - 1; n2 > 0 && list.get(n2 - 1).stroke() == sample.stroke(); --n2) {
            }
            int n3 = i;
            while (n3 + 1 < list.size() && list.get(n3 + 1).stroke() == sample.stroke()) {
                ++n3;
            }
            Section section = WeaponTrailGeometry.z(sample3, sample, sample2, sample4, 0.0, i - 1 - n2, n3 - n2, d, parameters);
            for (int j = 1; j <= n; ++j) {
                double d2 = (double)j / (double)n;
                Section section2 = WeaponTrailGeometry.z(sample3, sample, sample2, sample4, d2, (double)(i - 1 - n2) + d2, n3 - n2, d, parameters);
                WeaponTrailGeometry.R(mesh, mesh2, section, section2, parameters, (double)sample.serial() + (double)(sample2.serial() - sample.serial()) * d2);
                section = section2;
            }
            if (!parameters.sparks || sample2.serial() % 7L != 0L || i <= 1) continue;
            WeaponTrailGeometry.i(mesh2, sample, sample2, d, parameters);
        }
        return new Frame(mesh, mesh2);
    }

    private static Section z(WeaponTrailHistory.Sample sample, WeaponTrailHistory.Sample sample2, WeaponTrailHistory.Sample sample3, WeaponTrailHistory.Sample sample4, double d, double d2, int n, double d3, Parameters parameters) {
        Vec3d vec3d = parameters.smoothing ? TrailGeometry.interpolate(sample.tip(), sample2.tip(), sample3.tip(), sample4.tip(), d) : sample2.tip().lerp(sample3.tip(), d);
        Vec3d vec3d2 = parameters.smoothing ? TrailGeometry.interpolate(sample.root(), sample2.root(), sample3.root(), sample4.root(), d) : sample2.root().lerp(sample3.root(), d);
        Vec3d vec3d3 = vec3d2.subtract(vec3d);
        double d4 = vec3d3.length();
        vec3d3 = d4 < 1.0E-8 ? new Vec3d(0.0, -1.0, 0.0) : vec3d3.multiply(1.0 / d4);
        double d5 = Math.clamp((d3 - (sample2.time() + (sample3.time() - sample2.time()) * d)) / parameters.duration, 0.0, 1.0);
        double d6 = Math.clamp(d2 / Math.max(1.0, (double)n * 0.2), 0.0, 1.0);
        d6 = d6 * d6 * (3.0 - 2.0 * d6);
        double d7 = Math.pow(1.0 - d5, 1.65) * d6;
        double d8 = d4 * parameters.width * (0.78 + 0.22 * Math.cos(d5 * 3.0)) * Math.sqrt(d7);
        if (parameters.style.equals("Void")) {
            d8 *= 0.7 + 0.3 * (1.0 - d5);
        }
        int n2 = ColorUtil.mix(parameters.secondary, parameters.primary, 1.0 - d5 * 0.8);
        if (parameters.style.equals("Prismatic")) {
            int n3 = ColorUtil.hsv((float)((0.53 + d5 * 0.35 + d3 * 0.08) % 1.0), 0.5f, 1.0f);
            n2 = ColorUtil.mix(n2, n3, 0.45);
        }
        return new Section(vec3d, vec3d3, d8, n2, d7 * parameters.intensity);
    }

    private static void R(Mesh mesh, Mesh mesh2, Section section, Section section2, Parameters parameters, double d) {
        if (section.width < 1.0E-7 && section2.width < 1.0E-7) {
            return;
        }
        boolean bl = parameters.style.equals("Void");
        int n = bl ? ColorUtil.mix(section.color, -16317420, 0.95) : section.color;
        int n2 = bl ? ColorUtil.mix(section2.color, -16317420, 0.95) : section2.color;
        WeaponTrailGeometry.x(mesh, section, section2, 1.0, 0.8, n, n2, 0.0, bl ? 0.68 : 0.09);
        WeaponTrailGeometry.x(mesh, section, section2, 0.8, 0.12, n, n2, bl ? 0.68 : 0.09, bl ? 0.85 : 0.32);
        WeaponTrailGeometry.x(mesh, section, section2, 0.12, 0.0, n, n2, bl ? 0.85 : 0.32, 0.05);
        double d2 = parameters.style.equals("Prismatic") ? 0.009 : 0.014;
        WeaponTrailGeometry.C(mesh2, section, section2, 0.0, d2, ColorUtil.mix(section.color, -1, 0.72), ColorUtil.mix(section2.color, -1, 0.72), 0.92);
        WeaponTrailGeometry.C(mesh2, section, section2, 0.56, d2 * 0.46, section.color, section2.color, 0.34);
        if (bl) {
            WeaponTrailGeometry.C(mesh2, section, section2, 0.95, d2 * 0.65, section.color, section2.color, 0.7);
        }
        if (parameters.style.equals("Prismatic")) {
            double d3 = Math.sin(d * 1.3);
            double d4 = Math.max(0.0, d3) * Math.max(0.0, d3);
            WeaponTrailGeometry.C(mesh2, section, section2, 0.84, d2 * 0.5, ColorUtil.mix(section.color, parameters.secondary, 0.7), ColorUtil.mix(section2.color, parameters.secondary, 0.7), 0.48 * d4);
        }
        if (parameters.halo) {
            WeaponTrailGeometry.C(mesh2, section, section2, 0.0, d2 * 4.5, section.color, section2.color, 0.085);
            WeaponTrailGeometry.C(mesh2, section, section2, 0.0, d2 * 2.5, section.color, section2.color, 0.13);
        }
    }

    private static void x(Mesh mesh, Section section, Section section2, double d, double d2, int n, int n2, double d3, double d4) {
        WeaponTrailGeometry.i(mesh, section.at(d), section2.at(d), section2.at(d2), section.at(d2), ColorUtil.fade(n, section.opacity * d3), ColorUtil.fade(n2, section2.opacity * d3), ColorUtil.fade(n2, section2.opacity * d4), ColorUtil.fade(n, section.opacity * d4));
    }

    private static void C(Mesh mesh, Section section, Section section2, double d, double d2, int n, int n2, double d3) {
        Vec3d vec3d = section.at(d);
        Vec3d vec3d2 = section2.at(d);
        Vec3d vec3d3 = section.axis.multiply(d2 * Math.sqrt(Math.max(0.0, section.opacity)) * 0.5);
        Vec3d vec3d4 = section2.axis.multiply(d2 * Math.sqrt(Math.max(0.0, section2.opacity)) * 0.5);
        int n3 = ColorUtil.fade(n, section.opacity * d3);
        int n4 = ColorUtil.fade(n2, section2.opacity * d3);
        WeaponTrailGeometry.i(mesh, vec3d.add(vec3d3), vec3d2.add(vec3d4), vec3d2.subtract(vec3d4), vec3d.subtract(vec3d3), n3, n4, n4, n3);
    }

    private static void i(Mesh mesh, WeaponTrailHistory.Sample sample, WeaponTrailHistory.Sample sample2, double d, Parameters parameters) {
        double d2 = d - sample2.time();
        double d3 = Math.min(0.3, parameters.duration * 1.2);
        if (d2 < 0.0 || d2 >= d3) {
            return;
        }
        Vec3d vec3d = sample2.tip().subtract(sample.tip());
        if (vec3d.lengthSquared() < 1.0E-4) {
            return;
        }
        Vec3d vec3d2 = sample2.root().subtract(sample2.tip()).normalize();
        double d4 = (sample2.serial() & 1L) == 0L ? -1.0 : 1.0;
        Vec3d vec3d3 = vec3d.normalize().multiply(0.3).add(vec3d2.crossProduct(new Vec3d(0.0, 0.0, 1.0)).multiply(d4 * 0.25));
        Vec3d vec3d4 = sample2.tip().add(vec3d3.multiply(d2)).add(0.0, -0.18 * d2 * d2, 0.0);
        Vec3d vec3d5 = vec3d4.subtract(vec3d3.multiply(0.035));
        Vec3d vec3d6 = new Vec3d(-vec3d3.y, vec3d3.x, 0.0).normalize().multiply(0.0025 * (1.0 - d2 / d3));
        int n = ColorUtil.fade(ColorUtil.mix(parameters.primary, -1, 0.55), (1.0 - d2 / d3) * parameters.intensity * 0.8);
        WeaponTrailGeometry.i(mesh, vec3d4.add(vec3d6), vec3d5.add(vec3d6), vec3d5.subtract(vec3d6), vec3d4.subtract(vec3d6), n, 0, 0, n);
    }

    private static void i(Mesh mesh, Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, Vec3d vec3d4, int n, int n2, int n3, int n4) {
        mesh.g(vec3d, n);
        mesh.g(vec3d2, n2);
        mesh.g(vec3d3, n3);
        mesh.g(vec3d4, n4);
    }

    private WeaponTrailGeometry() {
    }

    public record Parameters(String style, double duration, double width, double intensity, int primary, int secondary, boolean halo, boolean sparks, boolean smoothing, int subdivisions) {
    }

    public record Frame(Mesh body, Mesh light) {
        public static final Frame EMPTY = new Frame(new Mesh(0), new Mesh(0));

        public int vertices() {
            return this.body.size() + this.light.size();
        }
    }

    public static final class Mesh {
        private final float[] C;
        private final int[] I;
        private int e;

        private Mesh(int n) {
            this.C = new float[n * 3];
            this.I = new int[n];
        }

        public int size() {
            return this.e;
        }

        public boolean isEmpty() {
            return this.e == 0;
        }

        public float x(int n) {
            return this.C[n * 3];
        }

        public float y(int n) {
            return this.C[n * 3 + 1];
        }

        public float z(int n) {
            return this.C[n * 3 + 2];
        }

        public int color(int n) {
            return this.I[n];
        }

        private void g(Vec3d vec3d, int n) {
            this.C[this.e * 3] = (float)vec3d.x;
            this.C[this.e * 3 + 1] = (float)vec3d.y;
            this.C[this.e * 3 + 2] = (float)vec3d.z;
            this.I[this.e++] = n;
        }
    }

    private record Section(Vec3d tip, Vec3d axis, double width, int color, double opacity) {
        Vec3d at(double d) {
            return this.tip.add(this.axis.multiply(this.width * d));
        }
    }
}

