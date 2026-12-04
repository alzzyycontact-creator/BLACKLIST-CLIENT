/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Matrix3f
 *  org.joml.Matrix3fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.gz;
import com.blacklist.loader.features.render.w3;
import com.blacklist.loader.features.render.we;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class h {
    public static final double z = 1.7;
    public static final double k = 0.85;
    public static final double n = 1.85;
    public static final double H = 1.02;
    public static final f W = new f(new Vec3d(1.0, 0.0, 0.0), new Vec3d(0.0, 1.0, 0.0), new Vec3d(0.0, 0.0, 1.0));

    public static double C(double d2) {
        return w3.N((d2 - 0.85) / 1.0);
    }

    public static Vec3d E(w3 w32, double d2) {
        double d3 = Math.sin(Math.max(0.0, d2 - 1.85) * 2.4) * 0.045;
        return w32.P.add(0.0, 2.75 + d3, 0.0);
    }

    public static f m(Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, Vec3d vec3d4) {
        Vec3d vec3d5;
        Vec3d vec3d6 = vec3d2.subtract(vec3d);
        if (vec3d6.lengthSquared() < 1.0E-10) {
            vec3d6 = vec3d3.crossProduct(vec3d4);
        }
        if (vec3d6.lengthSquared() < 1.0E-10) {
            vec3d6 = h.W.X;
        }
        if ((vec3d5 = vec3d3.subtract((vec3d6 = vec3d6.normalize()).multiply(vec3d3.dotProduct(vec3d6)))).lengthSquared() < 1.0E-10) {
            vec3d5 = vec3d4.crossProduct(vec3d6);
        }
        if (vec3d5.lengthSquared() < 1.0E-10) {
            Vec3d vec3d7 = Math.abs(vec3d6.y) < 0.9 ? new Vec3d(0.0, 1.0, 0.0) : new Vec3d(0.0, 0.0, 1.0);
            vec3d5 = vec3d7.crossProduct(vec3d6);
        }
        vec3d5 = vec3d5.normalize();
        return new f(vec3d5, vec3d6.crossProduct(vec3d5).normalize(), vec3d6);
    }

    public static v Q(w3 w32, double d2, f f2, int n2) {
        gz.r r10 = we.BODY.get(n2);
        Vec3d vec3d = h.E(w32, d2).add(f2.X.multiply(n2 < 3 ? 0.035 : -0.035));
        return new v(h.k(vec3d, f2, r10.U()), h.k(vec3d, f2, r10.e()));
    }

    private static Vec3d k(Vec3d vec3d, f f2, Vec3d vec3d2) {
        return vec3d.add(f2.B.multiply(vec3d2.x * 1.02)).add(f2.z.multiply(-vec3d2.z * 1.02));
    }

    private static Quaternionf P(f f2) {
        Vec3d vec3d = f2.B.multiply(-1.0);
        Vec3d vec3d2 = f2.z;
        Vec3d vec3d3 = f2.X.multiply(-1.0);
        return new Quaternionf().setFromNormalized((Matrix3fc)new Matrix3f().setColumn(0, (Vector3fc)new Vector3f((float)vec3d.x, (float)vec3d.y, (float)vec3d.z)).setColumn(1, (Vector3fc)new Vector3f((float)vec3d2.x, (float)vec3d2.y, (float)vec3d2.z)).setColumn(2, (Vector3fc)new Vector3f((float)vec3d3.x, (float)vec3d3.y, (float)vec3d3.z)));
    }

    public static w3.n u(w3 w32, int n2, double d2, f f2) {
        double d3 = h.C(d2);
        double d4 = 1.7 * w3.N(d2 / 0.85);
        double d5 = w3.t(n2, w32.x) / 16.0 * 0.9375;
        double d6 = (24.0 - w3.V[n2][1]) / 16.0 * 0.9375;
        Vec3d vec3d = w32.P.add(0.0, 1.05 + d4, 0.0).add(f2.B.multiply(d5)).add(f2.z.multiply(d6 - 1.05));
        v v2 = h.Q(w32, d2, f2, n2);
        double d7 = n2 < 2 ? 0.5 : (w32.x && (n2 == 2 || n2 == 3) ? 0.1875 : 0.25);
        double d8 = n2 == 0 ? 0.5 : 0.75;
        double d9 = n2 == 0 ? 0.5 : 0.25;
        double d10 = n2 == 1 ? 0.22 : 0.18;
        Vec3d vec3d2 = new Vec3d(d10 / (d7 * 0.9375), v2.N() / (d8 * 0.9375), 0.14 / (d9 * 0.9375));
        gz.r r10 = we.BODY.get(n2);
        Vec3d vec3d3 = r10.e().subtract(r10.U()).normalize();
        double d11 = Math.atan2(-vec3d3.x, vec3d3.z);
        Quaternionf quaternionf = h.P(f2).rotateZ((float)(d11 * d3));
        Vec3d vec3d4 = vec3d.lerp(v2.X(), d3).add(f2.X.multiply(Math.sin(d3 * Math.PI) * 0.18 * (double)(n2 < 3 ? 1 : -1)));
        double d12 = w3.N((4.6 - d2) / 0.75);
        return new w3.n(vec3d4, 0.0, 0.0, 0.0, 1.0, d12, 0.0, false, (Quaternionfc)quaternionf, new Vec3d(1.0, 1.0, 1.0).lerp(vec3d2, d3));
    }

    private h() {
    }

    public static final class f {
        private final Vec3d B;
        private final Vec3d z;
        private final Vec3d X;

        public f(Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3) {
            this.B = vec3d;
            this.z = vec3d2;
            this.X = vec3d3;
        }




        public Vec3d I() {
            return this.B;
        }

        public Vec3d e() {
            return this.z;
        }

        public Vec3d J() {
            return this.X;
        }
    }

    public static final class v {
        private final Vec3d D;
        private final Vec3d g;

        public v(Vec3d vec3d, Vec3d vec3d2) {
            this.D = vec3d;
            this.g = vec3d2;
        }

        public Vec3d X() {
            return this.D.lerp(this.g, 0.5);
        }

        public Vec3d t() {
            return this.g.subtract(this.D).normalize();
        }

        public double N() {
            return this.D.distanceTo(this.g);
        }




        public Vec3d J() {
            return this.D;
        }

        public Vec3d r() {
            return this.g;
        }
    }
}

