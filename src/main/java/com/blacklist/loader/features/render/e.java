/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.bf;
import com.blacklist.loader.features.render.j;
import com.blacklist.render.BlacklistLog;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;

public final class e {
    public static final double L = 0.14;
    private static final j S = new j(0.0f, 0.0f);
    private float G;
    private float B;
    private float Q;
    private double M = Double.NaN;

    public void clear() {
        this.Q = 0.0f;
        this.B = 0.0f;
        this.G = 0.0f;
        this.M = Double.NaN;
    }

    public j z(com.blacklist.loader.features.render.j.p p2, double d2) {
        if (p2.T == 2) {
            this.M = Double.NaN;
            this.G = p2.f;
            this.B = bf.J(this.G);
            return new j(this.G, this.B);
        }
        if (p2.C && this.B > 0.0f) {
            this.M = d2;
            this.Q = this.B;
            BlacklistLog.debug((String)"SwordModels", (String)"Watch inspect interrupted at phase {}, releasing over {}s", (Object[])new Object[]{String.format("%.2f", Float.valueOf(this.G)), 0.14});
        }
        this.B = 0.0f;
        if (!Double.isFinite(this.M) || !Double.isFinite(d2)) {
            return S;
        }
        float f2 = (float)Math.clamp((d2 - this.M) / 0.14, 0.0, 1.0);
        if (f2 >= 1.0f || d2 < this.M) {
            this.M = Double.NaN;
            return S;
        }
        float f3 = 1.0f - f2 * f2 * (3.0f - 2.0f * f2);
        return new j(this.G, this.Q * f3);
    }

    public static final class j {
        private final float U;
        private final float u;

        public j(float f2, float f3) {
            this.U = f2;
            this.u = f3;
        }




        public float b() {
            return this.U;
        }

        public float c() {
            return this.u;
        }
    }
}

