/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.KnifeKind
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.KnifeKind;

public final class j {
    private static final double a = 0.5;
    private Object e;
    private KnifeKind v;
    private n nV = com.blacklist.loader.features.render.j.n.T;
    private double w;
    private double O = Double.NaN;
    private double C;
    private final p Z = new p();

    public n Z() {
        return this.nV;
    }

    public void clear() {
        this.e = null;
        this.v = null;
        this.O = Double.NaN;
        this.nV = com.blacklist.loader.features.render.j.n.T;
    }

    public void G() {
        if (this.e != null) {
            this.nV = com.blacklist.loader.features.render.j.n.y;
        }
    }

    public boolean s(double d2, double d3) {
        if (this.e == null || this.nV != com.blacklist.loader.features.render.j.n.T) {
            return false;
        }
        this.nV = com.blacklist.loader.features.render.j.n.j;
        this.w = d2;
        this.C = this.v.inspectSeconds / (this.v.inspectTempo * Math.clamp(Double.isFinite(d3) ? d3 : 2.0, 0.5, 2.0));
        return true;
    }

    public p b(Object object, KnifeKind knifeKind, double d2, float f2, boolean bl) {
        boolean bl2 = this.Z.T == 2;
        this.Z.s();
        if (object == null) {
            this.clear();
            return this.Z;
        }
        if (!Double.isFinite(d2)) {
            d2 = 0.0;
        }
        if (object != this.e || knifeKind != this.v) {
            bl2 = false;
            this.e = object;
            this.v = knifeKind;
            this.nV = com.blacklist.loader.features.render.j.n.O;
            this.w = d2;
        } else if (Double.isFinite(this.O) && (d2 < this.O || d2 - this.O > 0.500001)) {
            bl2 = false;
            this.nV = com.blacklist.loader.features.render.j.n.T;
        }
        this.O = d2;
        f2 = Float.isFinite(f2) ? Math.clamp(f2, 0.0f, 1.0f) : 0.0f;
        boolean bl3 = this.Z.C = bl2 && (this.nV == com.blacklist.loader.features.render.j.n.y || f2 > 0.0f);
        if (f2 > 0.0f) {
            this.nV = com.blacklist.loader.features.render.j.n.y;
        } else if (this.nV == com.blacklist.loader.features.render.j.n.y) {
            this.nV = com.blacklist.loader.features.render.j.n.T;
        }
        if (this.nV == com.blacklist.loader.features.render.j.n.O) {
            float f3 = (float)Math.clamp((d2 - this.w) / this.v.equipSeconds, 0.0, 1.0);
            this.Z.T = 1;
            this.Z.f = f3;
            if (f3 >= 1.0f) {
                this.nV = com.blacklist.loader.features.render.j.n.T;
            }
        } else if (this.nV == com.blacklist.loader.features.render.j.n.j) {
            float f4 = (float)Math.clamp((d2 - this.w) / this.C, 0.0, 1.0);
            this.Z.T = 2;
            this.Z.f = f4;
            if (f4 >= 1.0f) {
                this.nV = com.blacklist.loader.features.render.j.n.T;
                this.Z.s();
            }
        } else if (this.nV == com.blacklist.loader.features.render.j.n.y) {
            this.Z.T = 3;
            this.Z.f = f2;
        }
        if (bl && this.nV == com.blacklist.loader.features.render.j.n.T) {
            this.Z.X += 0.003f * (float)Math.sin(d2 * 1.8);
        }
        return this.Z;
    }

    public static enum n {

        O,
        T,
        j,
        y;

    }

    public static final class p {
        public float X;
        public float f;
        public int T;
        public boolean C;

        private void s() {
            this.f = 0.0f;
            this.X = 0.0f;
            this.T = 0;
            this.C = false;
        }
    }
}

