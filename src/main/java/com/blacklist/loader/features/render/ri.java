/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.minecraft.util.math.Vec3d;

public final class ri {
    private h o;
    private boolean J;
    private boolean I;
    private Vec3d Z;

    public void clear() {
        this.o = null;
        this.I = false;
        this.J = false;
        this.Z = null;
    }

    public e D(h h2) {
        e e2 = this.g(h2);
        if (h2.m && h2.A && this.J) {
            this.Z = h2.s;
        }
        return e2;
    }

    public e g(h h2) {
        if (this.o == null || this.o.T != h2.T || this.o.W != h2.W || !h2.m || !this.o.m || this.o.s.squaredDistanceTo(h2.s) > 16.0) {
            this.clear();
            this.o = h2;
            return e.J;
        }
        e e2 = e.J;
        if (h2.A) {
            if (this.J && this.I) {
                e2 = new e(f.Y, h2.s);
            }
            this.J = true;
            this.I = false;
            this.Z = null;
        } else if (this.J) {
            if (this.Z != null && h2.s.y > this.Z.y + 0.001) {
                e2 = new e(f.s, this.Z);
            }
            this.I |= this.o.s.squaredDistanceTo(h2.s) > 1.0E-6;
            this.Z = null;
        }
        this.o = h2;
        return e2;
    }

    public static boolean g(String string, f f2) {
        return f2 != f.j && (string.equals("Both") || string.equals(f2 == f.s ? "Jump" : "Land"));
    }

    public static final class h {
        private final Object T;
        private final Object W;
        private final Vec3d s;
        private final boolean A;
        private final boolean m;

        public h(Object object, Object object2, Vec3d vec3d, boolean bl, boolean bl2) {
            this.T = object;
            this.W = object2;
            this.s = vec3d;
            this.A = bl;
            this.m = bl2;
        }




        public Object x() {
            return this.T;
        }

        public Object M() {
            return this.W;
        }

        public Vec3d r() {
            return this.s;
        }

        public boolean d() {
            return this.A;
        }

        public boolean n() {
            return this.m;
        }
    }

    public static final class e {
        private final f n;
        private final Vec3d H;
        public static final e J = new e(f.j, Vec3d.ZERO);

        public e(f f2, Vec3d vec3d) {
            this.n = f2;
            this.H = vec3d;
        }




        public f d() {
            return this.n;
        }

        public Vec3d m() {
            return this.H;
        }
    }

    public static enum f {

        j,
        s,
        Y;

    }
}

