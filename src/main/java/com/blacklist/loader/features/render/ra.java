/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Quaterniond
 *  org.joml.Quaterniondc
 *  org.joml.Vector3d
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.n;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;

public final class ra {
    public static final int M = 32;
    public static final double U = 0.01890625;
    private final ArrayDeque<c> T = new ArrayDeque();
    private final Quaterniond D = new Quaterniond();
    private final Vector3d I = new Vector3d();
    private final Vector3d n = new Vector3d();
    private String C = "";
    private l b;
    private int w = 16;
    private int i;
    private int k = -1;
    private boolean q;
    private double S;
    private double W;
    private double A = 1.0;
    private double G;
    private double d;
    private double s = 8.0;
    private l Y;
    private double O = 8.0;

    public void clear() {
        this.q = false;
        this.W = 0.0;
        this.S = 0.0;
        this.C = "";
        this.k = -1;
        this.i = 0;
        this.b = null;
        this.Y = null;
        this.O = 8.0;
        this.T.clear();
    }

    public void R(int n2) {
        this.w = Math.clamp((long)n2, 4, 32);
        this.Q();
    }

    public void C(double d2) {
        this.O = Math.clamp(d2, 0.6, 8.0);
    }

    private void Q() {
        int n2 = 1 + (this.w - 4) * 3 / 28;
        while (this.T.size() > n2) {
            this.T.removeLast();
        }
    }

    public void f(List<String> list) {
        String string = list.isEmpty() ? "" : list.getFirst();
        this.e(list, this.C.equals(string) ? this.k : this.k + 1);
    }

    public void e(List<String> list, int n2) {
        String string;
        String string2 = string = list.isEmpty() ? "" : list.getFirst();
        if (this.C.equals(string) && this.k == n2) {
            return;
        }
        if (this.b != null && this.b.I >= 0.00392156862745098) {
            this.T.addFirst(new c(this.b));
        }
        this.Q();
        this.C = string;
        this.k = n2;
        ++this.i;
        this.A = this.i % 2 == 0 ? -1.0 : 1.0;
        this.G = this.A * 0.1;
        this.d = 0.17 + 0.035 * Math.sin((double)this.i * 2.399);
        this.s = Math.min(7.5 + 0.6 * Math.sin((double)this.i * 1.7), this.O);
        this.W = 0.0;
        this.S = 0.0;
        this.q = false;
        this.b = null;
    }

    public List<l> V(double d2, double d3, double d4, Quaterniondc quaterniondc, double d5, double d6, double d7, double d8, double d9, ToDoubleFunction<String> toDoubleFunction) {
        double d10;
        d9 = Math.clamp(d9, 0.0, 0.1);
        this.I.set(d2, d3, d4);
        ArrayList<l> arrayList = new ArrayList<l>(5);
        double d11 = 0.65 + (double)this.w / 32.0 * 0.65;
        Object object;
        java.util.Iterator<c> it = this.T.iterator();
        while (it.hasNext()) {
            c c2 = it.next();
            c2.l += d9;
            if (c2.l >= d11) {
                it.remove();
                continue;
            }
            d10 = com.blacklist.loader.features.render.n.T(c2.l / d11);
            l l5 = c2.y;
            double d12 = l5.I * (1.0 - d10);
            if (!(d12 >= 0.00392156862745098)) continue;
            arrayList.add(this.k(l5, d12, l5.y, c2.l / d11));
        }
        if (this.C.isBlank()) {
            return List.copyOf(arrayList);
        }
        if (!this.q) {
            double d13 = Math.clamp(Math.abs(d5), 0.1, 8.0);
            d10 = Math.clamp(Math.abs(d6), 0.1, 8.0);
            double d14 = 0.7 * Math.clamp(d13 / d10, 0.25, 4.0);
            double d15 = 0.75 + Math.clamp(d8, 0.0, 2.2) * 0.25;
            this.n.set(this.G * d13 * this.s, this.d * d10 * this.s, -this.s).rotate(quaterniondc);
            this.D.set(quaterniondc).rotateXYZ(0.07 * Math.sin((double)this.i * 1.7), this.A * 0.16 * d15, this.A * 0.1 * d15);
            double d16 = 0.098 * this.s / 0.75625 * d7;
            d16 = Math.min(d16, 1.3 * d14 * this.s / (0.01890625 * Math.max(1.0, toDoubleFunction.applyAsDouble(this.C))));
            d16 = Math.min(d16, 0.154 * this.s / 0.75625);
            this.Y = new l(this.C, this.n.x, this.n.y, this.n.z, d16, 1.0, this.D.x, this.D.y, this.D.z, this.D.w, 0.0, 0.0);
            this.q = true;
        }
        this.S = Math.min(1.0, this.S + d9 / 0.28);
        this.W += d9;
        this.b = object = new l(this.C, this.Y.e, this.Y.A, this.Y.C, this.Y.g, com.blacklist.loader.features.render.n.T(this.S), this.Y.z, this.Y.H, this.Y.o, this.Y.S, this.W, 0.0);
        if (((l)object).I >= 0.00392156862745098) {
            arrayList.add(this.k((l)object, ((l)object).I, this.W, 0.0));
        }
        return List.copyOf(arrayList);
    }

    private l k(l l5, double d2, double d3, double d4) {
        return new l(l5.h, this.I.x + l5.e, this.I.y + l5.A, this.I.z + l5.C, l5.g, d2, l5.z, l5.H, l5.o, l5.S, d3, d4);
    }

    public static final class l {
        private final String h;
        private final double e;
        private final double A;
        private final double C;
        private final double g;
        private final double I;
        private final double z;
        private final double H;
        private final double o;
        private final double S;
        private final double y;
        private final double N;

        public l(String string, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9, double d10, double d11, double d12) {
            this.h = string;
            this.e = d2;
            this.A = d3;
            this.C = d4;
            this.g = d5;
            this.I = d6;
            this.z = d7;
            this.H = d8;
            this.o = d9;
            this.S = d10;
            this.y = d11;
            this.N = d12;
        }




        public String Y() {
            return this.h;
        }

        public double r() {
            return this.e;
        }

        public double R() {
            return this.A;
        }

        public double T() {
            return this.C;
        }

        public double L() {
            return this.g;
        }

        public double P() {
            return this.I;
        }

        public double b() {
            return this.z;
        }

        public double N() {
            return this.H;
        }

        public double B() {
            return this.o;
        }

        public double U() {
            return this.S;
        }

        public double A() {
            return this.y;
        }

        public double n() {
            return this.N;
        }
    }

    private static final class c {
        final l y;
        double l;

        c(l l5) {
            this.y = l5;
        }
    }
}

