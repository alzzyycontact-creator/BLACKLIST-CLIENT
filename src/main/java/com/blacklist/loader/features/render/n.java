/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.b7;
import com.blacklist.loader.features.render.b_;

public final class n {
    public static double T(double d2) {
        d2 = Math.clamp(d2, 0.0, 1.0);
        return d2 * d2 * (3.0 - 2.0 * d2);
    }

    public static void q(b_ b_2, b7 b72, double d2) {
        b_2.q += d2;
        b_2.x += d2;
        switch (b_2.L) {
            case H: {
                b_2.j = n.T(b_2.x / b72.W);
                if (!(b_2.x >= b72.W)) break;
                b_2.L = b_.g.x;
                b_2.x = 0.0;
                break;
            }
            case x: {
                b_2.j = 1.0;
                if (!(b_2.q >= b_2.h)) break;
                b_2.j();
                break;
            }
            case q: {
                b_2.j = b_2.t * (1.0 - n.T(b_2.x / b72.m));
                if (!(b_2.x >= b72.m)) break;
                b_2.j = 0.0;
                b_2.L = b_.g.a;
                b_2.T = false;
                break;
            }
            case a: {
                b_2.j = 0.0;
            }
        }
        double d3 = switch (b72.o) {
            default -> throw new MatchException(null, null);
            case W -> 0.0;
            case l -> 0.45;
            case z -> 1.0;
            case p -> 0.8;
            case M -> 2.0;
        };
        double d4 = b_2.q * b_2.E * b72.a * (b72.o == b7.f.p ? 0.5 : 1.0) + b_2.V;
        b_2.G = Math.sin(d4) * b72.B * d3;
        b_2.J = Math.sin(d4 * 0.63) * b72.B * d3 * 0.35;
        b_2.P = Math.cos(d4 * 0.77) * b72.B * d3 * 0.25;
        b_2.r = Math.sin(d4 * 0.7) * Math.toRadians(b72.b) * d3;
        double d5 = b72.o == b7.f.p ? 0.045 : 0.012;
        b_2.X = (0.7 + 0.3 * b_2.j) * (1.0 + Math.sin(d4 * 0.65) * d5 * d3);
        if (b72.o != b7.f.W) {
            b_2.G -= (1.0 - b_2.j) * 0.12;
        }
    }

    private n() {
    }
}

